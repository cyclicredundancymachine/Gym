package com.petegym.companion.ai

import android.content.Context
import android.net.Uri
import android.os.Looper
import java.time.Instant
import java.util.Base64
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlinx.serialization.json.*

/** Blocking network API: call from a worker; the browser callback must launch on the main thread. */
class ChatGptClient(context: Context) {
    private val vault = ProtectedCredentials(context.applicationContext)
    private val transport = OpenAiTransport()
    private val identity = OpenAiIdentity(transport)
    private val active = AtomicReference<RequestCancellation?>(null)
    private val signIn = AtomicReference<LoopbackAuthorization?>(null)
    private val signInCancellation = AtomicReference<RequestCancellation?>(null)
    private val signingOut = AtomicBoolean(false)
    @Volatile private var cached: CredentialState? = null
    @Volatile private var storageError: String? = null

    init {
        try { vault.locked { readState() } }
        catch (e: ChatGptException) { storageError = e.message }
    }

    /** Local session state only; no network, refresh, or assertion of current account eligibility. */
    fun status(): AuthStatus {
        storageError?.let { return AuthStatus(false, it) }
        val registration = cached?.registration
        val tokens = registration?.tokens
        if (tokens == null) return AuthStatus(false, "Not connected")
        if (tokens.expiresAt <= now() && tokens.refresh == null) return AuthStatus(false, "ChatGPT sign-in expired. Continue with ChatGPT again.")
        val plan = PLAN_SCOPE in tokens.scopes && "resource.invoke" in tokens.scopes
        val account = registration.email?.let { " ($it)" }.orEmpty()
        return AuthStatus(true, if (plan) "ChatGPT connected$account" else "ChatGPT signed in$account; plan usage is not enabled", plan)
    }

    internal fun beginSignIn(awaitExchangeReady: (RequestCancellation) -> Unit,
                             openBrowser: (Uri) -> Unit): AuthStatus = operation(5 * 60_000L) { cancellation ->
        signInCancellation.set(cancellation)
        try {
        val original = vault.locked { readState() }
        val registration = original.registration
        LoopbackAuthorization(cancellation).use { attempt ->
            signIn.set(attempt)
            try {
                cancellation.check()
                val uri = Uri.parse(OPENAI_AUTHORIZE).buildUpon()
                    .appendQueryParameter("client_id", registration?.clientId ?: "dynamic_agent_client")
                    .appendQueryParameter("ext_agent_host_id", original.hostId)
                    .appendQueryParameter("response_type", "code")
                    .appendQueryParameter("redirect_uri", attempt.redirectUri)
                    .appendQueryParameter("scope", REQUESTED_SCOPES)
                    .appendQueryParameter("resource", OPENAI_RESOURCE)
                    .appendQueryParameter("state", attempt.state)
                    .appendQueryParameter("nonce", attempt.nonce)
                    .appendQueryParameter("code_challenge_method", "S256")
                    .appendQueryParameter("code_challenge", attempt.challenge)
                if (registration == null) uri.appendQueryParameter("agent_name_hint", "Gym Companion")
                registration?.tokens?.id?.let { uri.appendQueryParameter("id_token_hint", it) }
                registration?.email?.let { uri.appendQueryParameter("login_hint", it) }
                // This attempt is an explicit request to enable plan use after a prior identity-only grant.
                if (registration?.tokens?.let { PLAN_SCOPE !in it.scopes } == true) uri.appendQueryParameter("prompt", "consent")
                openBrowser(uri.build())
                val callback = attempt.await(registration?.clientId)
                cancellation.check()
                // Keep the issued registration after an invalid code, without treating it as verified identity.
                if (registration == null) vault.locked {
                    cancellation.check()
                    val current = readState()
                    checkSameRegistration(current, original)
                    saveState(CredentialState(original.hostId, Registration(callback.clientId, null, null, null)))
                }
                // Browser time can outlast Android's background-network grace. Keep the code
                // in this attempt's memory and exchange it once after the app is resumed/online.
                awaitExchangeReady(cancellation)
                cancellation.check()
                val response = transport.json(OPENAI_TOKEN, cancellation, mapOf(
                    "grant_type" to "authorization_code", "client_id" to callback.clientId,
                    "code" to callback.code, "code_verifier" to attempt.verifier,
                    "redirect_uri" to attempt.redirectUri, "resource" to OPENAI_RESOURCE))
                val tokens = parseTokenSet(response, null, requireId = true)
                val verified = identity.verify(checkNotNull(tokens.id), callback.clientId, attempt.nonce, tokens.access, cancellation)
                if (registration?.subject != null && verified.subject != registration.subject) {
                    throw ChatGptException("ChatGPT returned a different account. Existing account credentials were preserved.", code = "account_mismatch")
                }
                vault.locked {
                    cancellation.check()
                    val current = readState()
                    if (current.hostId != original.hostId || current.registration?.clientId != callback.clientId ||
                        current.registration?.subject?.let { it != verified.subject } == true) {
                        throw ChatGptException("The selected ChatGPT registration changed. Start sign-in again.")
                    }
                    saveState(CredentialState(original.hostId,
                        Registration(callback.clientId, verified.subject, verified.email, tokens)))
                }
                status()
            } finally { signIn.compareAndSet(attempt, null) }
        }
        } finally { signInCancellation.compareAndSet(cancellation, null) }
    }

    fun cancelSignIn() { signInCancellation.get()?.cancel(); signIn.get()?.cancel() }

    /** Also used when the user leaves a request screen; never retries or changes the billing route. */
    fun cancelRequests() { active.get()?.cancel(); signIn.get()?.cancel() }

    /** Local tokens are cleared even if remote revocation fails; the returned label reports that case. */
    fun signOut(): AuthStatus {
        requireWorker()
        if (!signingOut.compareAndSet(false, true)) throw ChatGptException("ChatGPT sign-out is already in progress.")
        cancelRequests()
        var confirmed = false
        var hadTokens = false
        try {
            vault.locked {
                val state = readState()
                val registration = state.registration
                val tokens = registration?.tokens
                hadTokens = tokens != null
                try {
                    if (tokens?.refresh != null && registration != null) {
                        // At most two attempts for network/5xx failure; no inference is retried.
                        for (attempt in 0..1) {
                            val cancellation = RequestCancellation(35_000)
                            try {
                                val endpoint = identity.metadata(cancellation).revocationEndpoint
                                transport.revoke(endpoint, mapOf("token" to tokens.refresh,
                                    "token_type_hint" to "refresh_token", "client_id" to registration.clientId), cancellation)
                                confirmed = true
                                break
                            } catch (e: ChatGptException) {
                                if (attempt == 1 || (e.code != "transport_error" && e.httpStatus?.let { it >= 500 } != true)) break
                                Thread.sleep(250)
                            } finally { cancellation.finish() }
                        }
                    }
                } finally {
                    saveState(CredentialState(state.hostId, registration?.let { Registration(it.clientId, it.subject, it.email, null) }))
                }
            }
            return AuthStatus(false, if (!hadTokens || confirmed) "Signed out of ChatGPT" else
                "Signed out locally. Remote revocation was not confirmed; disconnect the app in ChatGPT settings.")
        } catch (e: ChatGptException) { throw e }
        catch (_: Exception) { throw ChatGptException("ChatGPT sign-out could not finish. Check the connection status before continuing.") }
        finally { signingOut.set(false) }
    }

    fun models(): List<AiModel> = operation(75_000) { cancellation ->
        val credential = authorized(cancellation)
        try {
            val response = transport.json("$OPENAI_RESOURCE/models", cancellation, bearer = credential.tokens!!.access)
            val list = response["models"] as? JsonArray ?: throw ChatGptException("ChatGPT did not return its supported model catalog.")
            val models = list.mapNotNull { item ->
                val model = item as? JsonObject ?: return@mapNotNull null
                if (model.string("visibility") != "list") return@mapNotNull null
                AiModel(model.required("slug"), model.required("display_name"))
            }.distinctBy { it.id }
            if (models.isEmpty()) throw ChatGptException("No available ChatGPT models were listed for this account.")
            models
        } catch (e: ChatGptException) { handleDisconnection(e, credential); throw e }
    }

    fun analyze(model: String, imageDataUrls: List<String>, prompt: String, schema: JsonObject,
        isCurrent: () -> Boolean = { true }): String = operation(180_000) { cancellation ->
        // Registration happens before this check so cancellation during image preparation
        // cannot be lost in the gap before a network operation exists.
        if (!isCurrent()) { cancellation.cancel(); cancellation.check() }
        val body = buildAnalysisRequest(model, imageDataUrls, prompt, schema)
        val credential = authorized(cancellation)
        try { transport.analyze(body, credential.tokens!!.access, cancellation) }
        catch (e: ChatGptException) { handleDisconnection(e, credential); throw e }
    }

    fun plan(model: String, prompt: String, schema: JsonObject): String = operation(180_000) { cancellation ->
        val body = buildPlanningRequest(model, prompt, schema)
        val credential = authorized(cancellation)
        try { transport.analyze(body, credential.tokens!!.access, cancellation) }
        catch (e: ChatGptException) { handleDisconnection(e, credential); throw e }
    }

    private fun authorized(cancellation: RequestCancellation): Registration = vault.locked {
        cancellation.check()
        val state = readState()
        val registration = state.registration ?: throw ChatGptException("Continue with ChatGPT before using AI.")
        val tokens = registration.tokens ?: throw ChatGptException("Continue with ChatGPT before using AI.")
        if (PLAN_SCOPE !in tokens.scopes || "resource.invoke" !in tokens.scopes) {
            throw ChatGptException("ChatGPT plan usage is not enabled. Continue with ChatGPT to authorize plan usage.", code = "plan_scope_missing")
        }
        val currentTime = now()
        val refreshTime = maxOf(tokens.expiresAt - 60, tokens.earliestRefreshAt)
        if (currentTime < refreshTime && currentTime < tokens.expiresAt) return@locked registration
        if (currentTime < tokens.earliestRefreshAt) throw ChatGptException("ChatGPT authorization cannot refresh yet. Try again later.")
        val refresh = tokens.refresh ?: throw ChatGptException("ChatGPT sign-in expired. Continue with ChatGPT again.")
        try {
            val response = transport.json(OPENAI_TOKEN, cancellation, mapOf("grant_type" to "refresh_token",
                "client_id" to registration.clientId, "refresh_token" to refresh, "resource" to OPENAI_RESOURCE))
            val updated = parseTokenSet(response, tokens, requireId = false)
            val verified = response.string("id_token")?.let {
                identity.verify(it, registration.clientId, null, updated.access, cancellation)
            }
            if (verified != null && verified.subject != registration.subject) throw ChatGptException("The refreshed ChatGPT account did not match the selected account.", code = "account_mismatch")
            cancellation.check()
            val replacement = Registration(registration.clientId, registration.subject, verified?.email ?: registration.email, updated)
            saveState(CredentialState(state.hostId, replacement))
            if (PLAN_SCOPE !in updated.scopes || "resource.invoke" !in updated.scopes) throw ChatGptException("ChatGPT plan usage is no longer authorized. Continue with ChatGPT again.", code = "plan_scope_missing")
            replacement
        } catch (e: ChatGptException) {
            if (e.code in unusableRefreshCodes || e.code == "account_mismatch") {
                saveState(CredentialState(state.hostId, Registration(registration.clientId, registration.subject, registration.email, null)))
            }
            throw e
        }
    }

    private fun handleDisconnection(error: ChatGptException, used: Registration) {
        // A bare 401/admission failure can be temporary or a grant/config problem. Clear only confirmed terminal failures.
        if (error.code !in unusableRefreshCodes) return
        vault.locked {
            val state = readState()
            val current = state.registration
            if (current?.clientId == used.clientId && current.tokens?.access == used.tokens?.access) {
                saveState(CredentialState(state.hostId, Registration(current.clientId, current.subject, current.email, null)))
            }
        }
    }

    private fun readState(): CredentialState = vault.read().also { cached = it; storageError = null }
    private fun saveState(state: CredentialState) { vault.write(state); cached = state; storageError = null }

    private fun checkSameRegistration(current: CredentialState, original: CredentialState) {
        if (current.hostId != original.hostId || current.registration?.clientId != original.registration?.clientId) {
            throw ChatGptException("The ChatGPT registration changed. Start sign-in again.")
        }
    }

    private fun <T> operation(timeout: Long, block: (RequestCancellation) -> T): T {
        requireWorker()
        val cancellation = RequestCancellation(timeout)
        if (signingOut.get() || !active.compareAndSet(null, cancellation)) throw ChatGptException("Wait for the current ChatGPT request to finish.")
        try {
            if (signingOut.get()) cancellation.cancel()
            cancellation.check()
            return block(cancellation).also { cancellation.check() }
        } catch (e: ChatGptException) { throw e }
        catch (_: Exception) { cancellation.check(); throw ChatGptException("The ChatGPT operation could not finish. Try again.") }
        finally { cancellation.finish(); active.compareAndSet(cancellation, null) }
    }

    private fun requireWorker() {
        check(Looper.myLooper() != Looper.getMainLooper()) { "ChatGPT network operations must run on a worker thread." }
    }

    companion object {
        private fun now() = System.currentTimeMillis() / 1000
        private val unusableRefreshCodes = setOf("invalid_grant", "invalid_refresh_token", "token_expired", "refresh_token_expired", "refresh_token_invalidated", "refresh_token_reused")
    }
}

internal fun parseTokenSet(response: JsonObject, previous: TokenSet?, requireId: Boolean): TokenSet {
    if (!response.required("token_type").equals("Bearer", true)) throw ChatGptException("OpenAI returned an unsupported token type.")
    val access = response.required("access_token")
    val id = response.string("id_token") ?: previous?.id
    if (requireId && id.isNullOrBlank()) throw ChatGptException("OpenAI did not return an identity token.")
    val seconds = response.number("expires_in")?.takeIf { it in 1..604800 }
        ?: throw ChatGptException("OpenAI did not return valid token expiry information.")
    val scopeValue = response.string("scope")
    val scopes = scopeValue?.split(Regex("\\s+"))?.filter { it.isNotBlank() }?.toSet()
        ?: previous?.scopes ?: throw ChatGptException("OpenAI did not return its granted permissions.")
    val refresh = response.string("refresh_token")?.takeIf { it.isNotBlank() }
    // This flow rotates on every successful refresh; never keep using the spent refresh token.
    if (previous != null && refresh == null) throw ChatGptException("OpenAI did not return the replacement refresh token. Continue with ChatGPT again.", code = "invalid_refresh_token")
    val earliest = response.number("earliest_refresh_at") ?: response.string("earliest_refresh_at")?.let {
        it.toLongOrNull() ?: runCatching { Instant.parse(it).epochSecond }.getOrNull()
    } ?: 0
    return TokenSet(access, refresh, id, scopes, System.currentTimeMillis() / 1000 + seconds, earliest)
}

internal fun buildAnalysisRequest(model: String, images: List<String>, prompt: String, schema: JsonObject): JsonObject {
    if (!model.matches(Regex("[A-Za-z0-9][A-Za-z0-9._:/-]{0,199}"))) throw ChatGptException("Choose an available ChatGPT model.")
    if (prompt.isBlank() || prompt.length > 100_000) throw ChatGptException("The equipment analysis prompt is missing or too large.")
    if (images.isEmpty() || images.size > 10 || images.sumOf { it.length.toLong() } > 24L * 1024 * 1024) {
        throw ChatGptException("Analyze one to ten photos at a time, up to 24 MB after encoding.")
    }
    for (image in images) {
        val comma = image.indexOf(',')
        if (comma < 0 || image.substring(0, comma) !in setOf("data:image/jpeg;base64", "data:image/png;base64", "data:image/webp;base64") ||
            runCatching { Base64.getDecoder().decode(image.substring(comma + 1)).isNotEmpty() }.getOrDefault(false).not()) {
            throw ChatGptException("An analysis photo was not a valid JPEG, PNG, or WebP data URL.")
        }
    }
    if (schema.string("type") != "object") throw ChatGptException("The equipment proposal schema must describe an object.")
    return buildJsonObject {
        put("model", model); put("store", false); put("stream", true)
        putJsonArray("input") { addJsonObject {
            put("role", "user"); putJsonArray("content") {
                addJsonObject { put("type", "input_text"); put("text", prompt) }
                images.forEach { image -> addJsonObject { put("type", "input_image"); put("image_url", image); put("detail", "auto") } }
            }
        } }
        putJsonObject("text") { putJsonObject("format") {
            put("type", "json_schema"); put("name", "equipment_review"); put("strict", true); put("schema", schema)
        } }
    }
}

internal fun buildPlanningRequest(model: String, prompt: String, schema: JsonObject): JsonObject {
    if (!model.matches(Regex("[A-Za-z0-9][A-Za-z0-9._:/-]{0,199}")) || prompt.isBlank() || prompt.length > 100_000 || schema.string("type") != "object")
        throw ChatGptException("Choose an available model and a valid workout request.")
    return buildJsonObject {
        put("model", model); put("store", false); put("stream", true)
        putJsonArray("input") { addJsonObject {
            put("role", "user"); putJsonArray("content") { addJsonObject { put("type", "input_text"); put("text", prompt) } }
        } }
        putJsonObject("text") { putJsonObject("format") {
            put("type", "json_schema"); put("name", "workout_proposal"); put("strict", true); put("schema", schema)
        } }
    }
}
