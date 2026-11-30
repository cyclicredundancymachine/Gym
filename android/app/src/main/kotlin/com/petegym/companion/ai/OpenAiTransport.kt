package com.petegym.companion.ai

import android.system.ErrnoException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.serialization.json.*

internal class RequestCancellation(timeoutMillis: Long) {
    private val cancelled = AtomicBoolean(false)
    private val timedOut = AtomicBoolean(false)
    private val deadline = System.nanoTime() + timeoutMillis * 1_000_000
    private val connections = ConcurrentHashMap.newKeySet<HttpURLConnection>()
    private val timeout = timer.schedule({
        timedOut.set(true)
        connections.forEach { it.disconnect() }
    }, timeoutMillis, TimeUnit.MILLISECONDS)
    fun check() {
        if (cancelled.get() || Thread.currentThread().isInterrupted) throw ChatGptException("ChatGPT request cancelled.", code = "cancelled")
        if (timedOut.get() || System.nanoTime() >= deadline) throw ChatGptException("ChatGPT request timed out. Try again.", code = "timeout")
    }
    fun attach(connection: HttpURLConnection) { connections.add(connection); try { check() } catch (e: Exception) { connection.disconnect(); throw e } }
    fun detach(connection: HttpURLConnection) { connections.remove(connection) }
    fun cancel() { cancelled.set(true); connections.forEach { it.disconnect() } }
    fun finish() { timeout.cancel(false) }
    companion object {
        private val timer = Executors.newSingleThreadScheduledExecutor { runnable ->
            Thread(runnable, "ChatGPT-timeouts").apply { isDaemon = true }
        }
    }
}

internal class OpenAiTransport {
    fun json(url: String, cancellation: RequestCancellation, form: Map<String, String>? = null,
             bearer: String? = null): JsonObject = connection(url, cancellation, form?.let { formEncode(it) },
        if (form != null) "application/x-www-form-urlencoded" else null, bearer) { conn ->
        val text = boundedRead(conn.inputStream, 1024 * 1024, cancellation)
        try { aiJson.parseToJsonElement(text).jsonObject }
        catch (_: Exception) { throw ChatGptException("OpenAI returned an invalid response.") }
    }

    fun revoke(url: String, form: Map<String, String>, cancellation: RequestCancellation) {
        connection(url, cancellation, formEncode(form), "application/x-www-form-urlencoded") { conn ->
            boundedRead(conn.inputStream, 65536, cancellation)
        }
    }

    fun analyze(body: JsonObject, bearer: String, cancellation: RequestCancellation): String =
        connection("https://api.openai.com/v1/responses", cancellation,
            body.toString().toByteArray(Charsets.UTF_8), "application/json", bearer, true) { conn ->
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                try { readResponseStream(reader, conn.contentType, cancellation::check) }
                catch (e: ChatGptException) { throw ChatGptException(e.message ?: "AI response failed.",
                    conn.responseCode, e.code, requestId(conn), e.responseShape) }
            }
        }

    private fun <T> connection(url: String, cancellation: RequestCancellation, body: ByteArray? = null,
                               contentType: String? = null, bearer: String? = null, stream: Boolean = false,
                               block: (HttpURLConnection) -> T): T {
        val target = URL(url)
        if (target.protocol != "https" || target.host !in setOf("auth.openai.com", "api.openai.com") ||
            target.port !in setOf(-1, 443) || target.userInfo != null || target.ref != null) {
            throw ChatGptException("Unsupported OpenAI endpoint.")
        }
        val route = when {
            target.host == "auth.openai.com" && target.path == "/api/accounts/oauth/token" -> "TOKEN"
            target.host == "auth.openai.com" && target.path == "/.well-known/openid-configuration" -> "DISCOVERY"
            target.host == "auth.openai.com" && target.path == "/.well-known/jwks.json" -> "JWKS"
            target.host == "auth.openai.com" && target.path == "/api/accounts/oauth/revoke" -> "REVOKE"
            target.host == "api.openai.com" && target.path == "/v1/responses" -> "RESPONSES"
            target.host == "api.openai.com" && target.path == "/v1/models" -> "MODELS"
            else -> "OPENAI"
        }
        var stage = "open"
        var opened: HttpURLConnection? = null
        try {
            cancellation.check()
            val conn = target.openConnection() as HttpURLConnection
            opened = conn
            cancellation.attach(conn)
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.useCaches = false
            conn.setRequestProperty("Accept", if (stream) "text/event-stream" else "application/json")
            bearer?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                conn.requestMethod = "POST"; conn.doOutput = true
                conn.setRequestProperty("Content-Type", checkNotNull(contentType))
                conn.setFixedLengthStreamingMode(body.size)
                stage = "output"
                conn.outputStream.use { output ->
                    var offset = 0
                    while (offset < body.size) { cancellation.check(); val length = minOf(16384, body.size - offset); output.write(body, offset, length); offset += length }
                }
            }
            cancellation.check()
            stage = "status"
            val status = conn.responseCode
            if (status != 200) {
                stage = "read"
                val payload = conn.errorStream?.let { boundedRead(it, 65536, cancellation) }
                stage = "status"
                throw apiFailure(status, payload, requestId(conn))
            }
            stage = "read"
            return block(conn)
        } catch (error: ChatGptException) {
            val diagnostic = "$route/$stage"
            throw ChatGptException("${error.message} [$diagnostic]", error.httpStatus, error.code,
                error.requestId, error.responseShape, diagnostic)
        }
        catch (error: Exception) {
            cancellation.check()
            val kind = safeCode(error.javaClass.simpleName) ?: "NetworkFailure"
            val diagnostic = "$route/$stage;${safeNetworkCauses(error)}"
            throw ChatGptException("Cannot reach OpenAI securely [$diagnostic]. Check the connection and try again.",
                code = "transport_error", responseShape = kind, diagnostic = diagnostic)
        } finally { opened?.let { cancellation.detach(it); it.disconnect() } }
    }

    private fun boundedRead(input: InputStream, maximum: Int, cancellation: RequestCancellation): String = input.use {
        val out = java.io.ByteArrayOutputStream()
        val bytes = ByteArray(8192)
        while (true) {
            cancellation.check()
            val count = it.read(bytes)
            if (count < 0) break
            if (out.size() + count > maximum) throw ChatGptException("OpenAI response exceeded the safe size limit.")
            out.write(bytes, 0, count)
        }
        out.toString("UTF-8")
    }

    private fun requestId(conn: HttpURLConnection): String? = safeCode(conn.getHeaderField("x-request-id") ?: conn.getHeaderField("openai-request-id"))

    private fun apiFailure(status: Int, payload: String?, requestId: String?): ChatGptException {
        val obj = try { payload?.let { aiJson.parseToJsonElement(it) as? JsonObject } } catch (_: Exception) { null }
        val error = obj?.get("error")
        val code = safeCode((error as? JsonObject)?.string("code") ?: (error as? JsonPrimitive)?.takeIf { it.isString }?.content)
        val shape = when { error is JsonObject -> "error-object"; error is JsonPrimitive -> "error-string"; obj?.containsKey("detail") == true -> "detail"; obj != null -> "json-object"; else -> "non-json" }
        val message = when (code) {
            "subscription_sharing_usage_limit_exceeded" -> "ChatGPT app usage limit reached. Manage usage in ChatGPT settings."
            "subscription_sharing_user_not_eligible" -> "ChatGPT plan usage is unavailable for this account, workspace, or policy."
            "subscription_sharing_unsupported_capability" -> "This model or request capability is unavailable with ChatGPT plan usage."
            "subscription_sharing_route_not_supported" -> "ChatGPT plan usage rejected the supported Responses route."
            "invalid_grant", "invalid_refresh_token", "token_expired", "refresh_token_expired", "refresh_token_invalidated", "refresh_token_reused" -> "ChatGPT authorization expired or was disconnected. Continue with ChatGPT again."
            "invalid_client" -> "ChatGPT rejected this app registration. The client configuration needs review."
            else -> when (status) {
                401 -> "ChatGPT did not accept this account's authorization. Continue with ChatGPT again."
                403 -> "ChatGPT denied this request because of account permissions, region, or policy."
                429 -> "ChatGPT usage is limited. Manage usage in ChatGPT settings and try again later."
                in 500..599 -> "ChatGPT is temporarily unavailable. Try again later."
                else -> "OpenAI rejected the request. No equipment was changed."
            }
        }
        return ChatGptException(message, status, code, requestId, shape)
    }
}

/** Class identifiers and public numeric errno only. Never inspect messages, URLs, or stack traces. */
internal fun safeNetworkCauses(error: Throwable): String {
    val classes = mutableListOf<String>()
    val errors = mutableListOf<Int>()
    var current: Throwable? = error
    repeat(5) {
        val cause = current ?: return@repeat
        val name = cause.javaClass.simpleName.takeIf { it.matches(Regex("[A-Za-z][A-Za-z0-9_]{0,63}")) } ?: "Exception"
        classes.add(name)
        if (cause is ErrnoException) errors.add(cause.errno)
        current = cause.cause.takeIf { it !== cause }
    }
    return "causes=${classes.joinToString(">")}" + if (errors.isEmpty()) "" else ";errno=${errors.joinToString(",")}" 
}

internal fun formEncode(values: Map<String, String>): ByteArray = values.entries.joinToString("&") {
    "${URLEncoder.encode(it.key, "UTF-8")}=${URLEncoder.encode(it.value, "UTF-8")}"
}.toByteArray(Charsets.UTF_8)
