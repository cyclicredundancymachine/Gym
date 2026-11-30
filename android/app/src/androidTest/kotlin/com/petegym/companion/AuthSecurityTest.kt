package com.petegym.companion

import android.content.Context
import android.content.ContextWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.RSASSASigner
import com.nimbusds.jose.jwk.JWKSet
import com.nimbusds.jose.jwk.RSAKey
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import com.petegym.companion.ai.*
import java.io.File
import java.net.Socket
import java.net.URI
import java.security.KeyStore
import java.security.MessageDigest
import java.util.Base64
import java.util.Date
import java.util.UUID
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** AI-01/AI-12–16: synthetic credentials and loopback only; never contacts OpenAI or the user's account. */
@RunWith(AndroidJUnit4::class)
class AuthSecurityTest {
    private val redirect = "http://127.0.0.1:54321/auth/callback"
    private val clientId = "oaiapp_synthetic_test_client"
    private val currentTime = 1_800_000_000L

    @Test fun callbackRequiresFreshStateExactAddressAndIssuedRegistration() {
        val valid = "/auth/callback?code=synthetic-code&state=fresh-state&client_id=$clientId"
        assertEquals(clientId, parseAuthorizationCallback(valid, redirect, "fresh-state", null).clientId)
        rejected { parseAuthorizationCallback(valid, redirect, "wrong-state", null) }
        rejected { parseAuthorizationCallback(valid + "&state=fresh-state", redirect, "fresh-state", null) }
        rejected { parseAuthorizationCallback(valid.replace(clientId, "dynamic_agent_client"), redirect, "fresh-state", null) }
        rejected { parseAuthorizationCallback("/auth/callback?code=c&state=fresh-state", redirect, "fresh-state", null) }
        rejected { parseAuthorizationCallback(valid, redirect, "fresh-state", "oaiapp_another_client") }
        rejected { parseAuthorizationCallback("http://localhost:54321$valid", redirect, "fresh-state", null) }
        rejected { parseAuthorizationCallback("http://127.0.0.1:54322$valid", redirect, "fresh-state", null) }
        rejected { parseAuthorizationCallback(valid.replace("/auth/callback", "/callback"), redirect, "fresh-state", null) }
        rejected { parseAuthorizationCallback(valid.replace("/auth/callback", "/auth/unused/../callback"), redirect, "fresh-state", null) }
        rejected { parseAuthorizationCallback(valid + "#fragment", redirect, "fresh-state", null) }
        val denied = rejected { parseAuthorizationCallback("/auth/callback?state=fresh-state&error=access_denied&code=ignored", redirect, "fresh-state", null) }
        assertEquals("access_denied", denied.code)
        assertNull(rejected { parseAuthorizationCallback("/auth/callback?state=wrong&error=access_denied", redirect, "fresh-state", null) }.code)
        assertEquals(clientId, parseAuthorizationCallback("/auth/callback?state=s&code=c", redirect, "s", clientId).clientId)
    }

    @Test fun loopbackReceivesOneCallbackAndDoesNotEchoItsSecrets() {
        val executor = Executors.newSingleThreadExecutor()
        val cancellation = RequestCancellation(10_000)
        LoopbackAuthorization(cancellation).use { listener ->
            try {
                val address = URI(listener.redirectUri)
                assertEquals("127.0.0.1", address.host)
                assertEquals(43, listener.verifier.length)
                assertNotEquals(listener.state, listener.nonce)
                val expectedChallenge = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    MessageDigest.getInstance("SHA-256").digest(listener.verifier.toByteArray(Charsets.US_ASCII)))
                assertEquals(expectedChallenge, listener.challenge)
                val result = executor.submit<AuthorizationCallback> { listener.await(null) }
                Socket(address.host, address.port).use { socket ->
                    socket.soTimeout = 5000
                    val request = "GET /auth/callback?code=synthetic-private-code&state=${listener.state}&client_id=$clientId HTTP/1.1\r\nHost: 127.0.0.1:${address.port}\r\n\r\n"
                    socket.getOutputStream().apply { write(request.toByteArray(Charsets.US_ASCII)); flush() }
                    val response = socket.getInputStream().bufferedReader().readText()
                    assertTrue(response.startsWith("HTTP/1.1 200"))
                    assertTrue(response.contains("Cache-Control: no-store"))
                    assertFalse(response.contains("synthetic-private-code"))
                    assertFalse(response.contains(listener.state))
                }
                assertEquals("synthetic-private-code", result.get(5, TimeUnit.SECONDS).code)
            } finally { executor.shutdownNow() }
        }
    }

    @Test fun cancellationStopsTheWaitingLoopbackListener() {
        val executor = Executors.newSingleThreadExecutor()
        val listener = LoopbackAuthorization(RequestCancellation(30_000))
        try {
            val result = executor.submit<AuthorizationCallback> { listener.await(null) }
            listener.cancel()
            try { result.get(3, TimeUnit.SECONDS); fail("Cancelled listener returned a callback") }
            catch (_: ExecutionException) { /* cancellation or closed socket is expected */ }
        } finally { listener.close(); executor.shutdownNow() }
    }

    @Test fun jwtRequiresTrustedSignatureIssuerAudienceTimeAndNonce() {
        val key = signingKey
        val trusted = JWKSet(key.toPublicJWK())
        val token = signed(key)
        assertEquals("synthetic-subject", verifyIdToken(token, clientId, "nonce", "access", trusted, currentTime).subject)
        rejected { verifyIdToken(token, clientId, "wrong", "access", trusted, currentTime) }
        rejected { verifyIdToken(token, "oaiapp_wrong_client", "nonce", "access", trusted, currentTime) }
        rejected { verifyIdToken(token, clientId, "nonce", "access", trusted, currentTime + 4000) }
        rejected { verifyIdToken(signed(key, issuer = "https://attacker.invalid"), clientId, "nonce", "access", trusted, currentTime) }
        rejected { verifyIdToken(signed(key, issued = currentTime + 60), clientId, "nonce", "access", trusted, currentTime) }
        rejected { verifyIdToken(signed(key, nonce = "different"), clientId, "nonce", "access", trusted, currentTime) }
        val wrongKey = RSAKeyGenerator(2048).keyID("synthetic-key").generate()
        rejected { verifyIdToken(signed(wrongKey), clientId, "nonce", "access", trusted, currentTime) }
        val parts = token.split('.').toMutableList()
        parts[1] = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"sub\":\"tampered\"}".toByteArray())
        rejected { verifyIdToken(parts.joinToString("."), clientId, "nonce", "access", trusted, currentTime) }
    }

    @Test fun jwtValidatesAuthorizedPartyAndAccessTokenBinding() {
        val key = signingKey
        val trusted = JWKSet(key.toPublicJWK())
        rejected { verifyIdToken(signed(key, audience = listOf(clientId, "another")), clientId, "nonce", "access", trusted, currentTime) }
        assertEquals("synthetic-subject", verifyIdToken(signed(key, audience = listOf(clientId, "another"), azp = clientId), clientId, "nonce", "access", trusted, currentTime).subject)
        rejected { verifyIdToken(signed(key, azp = "another"), clientId, "nonce", "access", trusted, currentTime) }
        val hash = Base64.getUrlEncoder().withoutPadding().encodeToString(MessageDigest.getInstance("SHA-256").digest("access".toByteArray()).copyOfRange(0, 16))
        assertEquals("synthetic-subject", verifyIdToken(signed(key, atHash = hash), clientId, "nonce", "access", trusted, currentTime).subject)
        rejected { verifyIdToken(signed(key, atHash = hash), clientId, "nonce", "wrong-access", trusted, currentTime) }
    }

    @Test fun streamRequiresCompletedTerminalOutputAndRejectsPartialRefusedAndFailed() {
        val result = buildJsonObject { put("machines", JsonArray(emptyList())) }.toString()
        assertEquals(result, readCompletedResponse(completed(result).reader()))
        rejected { readCompletedResponse("data: {\"type\":\"response.output_text.delta\",\"delta\":\"{}\"}\n\n".reader()) }
        rejected { readCompletedResponse("data: [DONE]\n\n".reader()) }
        rejected { readCompletedResponse(completed(result).trimEnd().reader()) }
        rejected { readCompletedResponse(completed(result, status = "incomplete").reader()) }
        rejected { readCompletedResponse(completed(result, partType = "refusal").reader()) }
        rejected { readCompletedResponse(completed("not json").reader()) }
        rejected { readCompletedResponse("data: {\"type\":\"response.incomplete\"}\n\n".reader()) }
        val failure = rejected { readCompletedResponse("data: {\"type\":\"response.failed\",\"response\":{\"error\":{\"code\":\"subscription_sharing_usage_limit_exceeded\"}}}\n\n".reader()) }
        assertEquals("subscription_sharing_usage_limit_exceeded", failure.code)
        assertFalse(failure.message!!.contains("access"))
    }

    @Test fun requestUsesOnlyPublicResponsesImageAndStrictSchemaContract() {
        val schema = buildJsonObject { put("type", "object"); putJsonObject("properties") {}; put("additionalProperties", false); putJsonArray("required") {} }
        val body = buildAnalysisRequest("entitled-model", listOf("data:image/jpeg;base64,AQID"), "Analyze synthetic fixture", schema)
        assertEquals(JsonPrimitive(false), body["store"])
        assertEquals(JsonPrimitive(true), body["stream"])
        assertEquals(JsonPrimitive(true), body["text"]!!.jsonObject["format"]!!.jsonObject["strict"])
        assertEquals(schema, body["text"]!!.jsonObject["format"]!!.jsonObject["schema"])
        assertFalse(body.containsKey("previous_response_id"))
        assertFalse(body.containsKey("conversation"))
        rejected { buildAnalysisRequest("entitled-model", listOf("https://example.invalid/image.jpg"), "Analyze", schema) }
        rejected { buildAnalysisRequest("entitled-model", emptyList(), "Analyze", schema) }
    }

    @Test fun cancelledImagePreparationCannotStartANewRequestOrReachAuthorization() = isolatedContext { context, _ ->
        val client = ChatGptClient(context)
        val worker = Executors.newSingleThreadExecutor()
        try {
            val error = worker.submit<ChatGptException> {
                rejected { client.analyze("invalid model", emptyList(), "", com.petegym.companion.core.PhotoDomain.analysisSchema,
                    isCurrent = { false }) }
            }.get(5, TimeUnit.SECONDS)
            // Cancellation wins even before request validation; the isolated account has no grant.
            assertEquals("cancelled", error.code)
        } finally { worker.shutdownNow() }
    }

    @Test fun refreshRequiresReplacementAndKeepsServerGrantedScopes() {
        val previous = TokenSet("old-access", "old-refresh", "old-id", setOf(PLAN_SCOPE), currentTime, 0)
        fun response(replacement: Boolean) = buildJsonObject {
            put("access_token", "synthetic-access"); put("token_type", "Bearer"); put("expires_in", 3600)
            if (replacement) put("refresh_token", "synthetic-replacement")
            put("scope", "openid email")
        }
        val updated = parseTokenSet(response(true), previous, false)
        assertEquals("synthetic-replacement", updated.refresh)
        assertEquals(setOf("openid", "email"), updated.scopes)
        assertFalse(PLAN_SCOPE in updated.scopes)
        assertEquals("invalid_refresh_token", rejected { parseTokenSet(response(false), previous, false) }.code)
    }

    @Test fun protectedStorageReopensCiphertextAndRejectsTamperingWithoutOverwritingIt() = isolatedContext { context, directory ->
        val vault = ProtectedCredentials(context)
        val initial = vault.locked { vault.read() }
        val tokens = TokenSet("synthetic-private-access", "synthetic-private-refresh", "synthetic-private-id", setOf(PLAN_SCOPE), currentTime, 0)
        val state = CredentialState(initial.hostId, Registration(clientId, "synthetic-subject", null, tokens))
        vault.locked { vault.write(state) }
        val file = File(directory, "chatgpt-credentials.v1")
        val ciphertext = file.readBytes()
        assertFalse(ciphertext.toString(Charsets.ISO_8859_1).contains("synthetic-private"))
        assertEquals("synthetic-private-refresh", ProtectedCredentials(context).locked { ProtectedCredentials(context).read().registration!!.tokens!!.refresh })
        vault.locked { vault.write(state) }
        assertFalse(ciphertext.contentEquals(file.readBytes()))
        val corrupt = file.readBytes().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
        file.writeBytes(corrupt)
        assertEquals("credential_storage_unavailable", rejected { vault.locked { vault.read() } }.code)
        assertTrue(corrupt.contentEquals(file.readBytes()))
    }

    private fun rejected(block: () -> Any?): ChatGptException {
        try { block() } catch (e: ChatGptException) { return e }
        throw AssertionError("Expected rejection")
    }

    private fun signed(key: RSAKey, issuer: String = OPENAI_ISSUER, nonce: String = "nonce", issued: Long = currentTime,
                       audience: List<String> = listOf(clientId), azp: String? = null, atHash: String? = null): String {
        val claims = JWTClaimsSet.Builder().issuer(issuer).subject("synthetic-subject").audience(audience)
            .issueTime(Date(issued * 1000)).expirationTime(Date((currentTime + 3600) * 1000)).claim("nonce", nonce)
        azp?.let { claims.claim("azp", it) }; atHash?.let { claims.claim("at_hash", it) }
        return SignedJWT(JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.keyID).build(), claims.build()).apply { sign(RSASSASigner(key)) }.serialize()
    }

    private fun completed(text: String, status: String = "completed", partType: String = "output_text"): String {
        val obj = buildJsonObject {
            put("type", "response.completed"); putJsonObject("response") {
                put("status", status); putJsonArray("output") { addJsonObject {
                    put("type", "message"); put("role", "assistant"); put("status", "completed")
                    putJsonArray("content") { addJsonObject { put("type", partType); put("text", text) } }
                } }
            }
        }
        return "event: response.completed\ndata: $obj\n\n"
    }

    private fun isolatedContext(block: (Context, File) -> Unit) {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(base.cacheDir, "auth-security-${UUID.randomUUID()}").apply { check(mkdirs()) }
        val testPackage = "${base.packageName}.authsecurity.${UUID.randomUUID()}"
        val context = object : ContextWrapper(base) {
            override fun getApplicationContext(): Context = this
            override fun getNoBackupFilesDir(): File = directory
            override fun getPackageName(): String = testPackage
        }
        try { block(context, directory) }
        finally {
            directory.walkBottomUp().forEach { it.delete() }
            KeyStore.getInstance("AndroidKeyStore").apply { load(null); deleteEntry("$testPackage.chatgpt.credentials.v1") }
        }
    }

    companion object { private val signingKey by lazy { RSAKeyGenerator(2048).keyID("synthetic-key").generate() } }
}
