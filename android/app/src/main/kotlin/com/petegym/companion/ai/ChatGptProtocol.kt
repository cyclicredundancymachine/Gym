package com.petegym.companion.ai

import java.io.Reader
import java.net.URI
import java.net.URLDecoder
import java.security.MessageDigest
import kotlinx.serialization.json.*

data class AuthStatus(val connected: Boolean, val label: String, val planEnabled: Boolean = false)
data class AiModel(val id: String, val name: String)

/** Safe diagnostics only: no response text, images, prompts, URLs, or credentials. */
class ChatGptException(
    message: String,
    val httpStatus: Int? = null,
    val code: String? = null,
    val requestId: String? = null,
    val responseShape: String? = null,
    val diagnostic: String? = null,
) : Exception(message)

internal val aiJson = Json { ignoreUnknownKeys = true }
internal fun JsonObject.string(key: String): String? =
    (get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content
internal fun JsonObject.number(key: String): Long? = (get(key) as? JsonPrimitive)?.longOrNull
internal fun JsonObject.required(key: String): String = string(key)?.takeIf { it.isNotBlank() }
    ?: throw ChatGptException("OpenAI returned an incomplete response.")
internal fun safeCode(value: String?): String? = value?.takeIf { it.matches(Regex("[A-Za-z0-9_.:/-]{1,160}")) }
internal fun secureEquals(left: String?, right: String): Boolean = left != null &&
    MessageDigest.isEqual(left.toByteArray(Charsets.UTF_8), right.toByteArray(Charsets.UTF_8))

internal data class AuthorizationCallback(val code: String, val clientId: String)

/** Parser accepts only the exact loopback URI and one value per query parameter. */
internal fun parseAuthorizationCallback(target: String, redirectUri: String, expectedState: String,
                                        registeredClientId: String?): AuthorizationCallback {
    val expected = URI(redirectUri)
    val uri = try {
        val supplied = URI(target)
        when {
            supplied.isAbsolute -> supplied
            target.startsWith('/') && !target.startsWith("//") -> URI("${expected.scheme}://${expected.rawAuthority}$target")
            else -> throw IllegalArgumentException()
        }
    } catch (_: Exception) {
        throw ChatGptException("The sign-in callback was invalid.")
    }
    if (uri.scheme != "http" || uri.host != "127.0.0.1" || uri.port != expected.port ||
        uri.rawPath != expected.rawPath || uri.rawFragment != null || uri.rawUserInfo != null) {
        throw ChatGptException("The sign-in callback address did not match.")
    }
    val values = mutableMapOf<String, String>()
    try {
        for (entry in (uri.rawQuery ?: "").split('&').filter { it.isNotEmpty() }) {
            val pair = entry.split('=', limit = 2)
            val key = URLDecoder.decode(pair[0], "UTF-8")
            val value = URLDecoder.decode(pair.getOrElse(1) { "" }, "UTF-8")
            if (values.put(key, value) != null) throw IllegalArgumentException()
        }
    } catch (_: Exception) { throw ChatGptException("The sign-in callback parameters were invalid.") }
    if (!secureEquals(values["state"], expectedState)) throw ChatGptException("Sign-in verification failed. Start again.")
    values["error"]?.let {
        throw ChatGptException(if (it == "access_denied") "ChatGPT authorization was declined." else "ChatGPT authorization failed.", code = safeCode(it))
    }
    val clientId = registeredClientId ?: values["client_id"]
    if (clientId.isNullOrBlank() || clientId == "dynamic_agent_client" ||
        !clientId.matches(Regex("[A-Za-z0-9_-]{8,256}"))) {
        throw ChatGptException("ChatGPT registration did not return an issued client ID. Start again.")
    }
    if (registeredClientId != null && values["client_id"]?.let { it != registeredClientId } == true) {
        throw ChatGptException("ChatGPT returned a different registration. Existing account credentials were preserved.")
    }
    val code = values["code"]?.takeIf { it.isNotBlank() && it.length <= 8192 }
        ?: throw ChatGptException("ChatGPT did not return an authorization code. Start again.")
    return AuthorizationCallback(code, clientId)
}

/** Never returns partial delta text. Only the completed response's final output is trusted. */
internal fun readCompletedResponse(reader: Reader, checkCancelled: () -> Unit = {}): String {
    var eventName = ""
    val data = StringBuilder()
    var total = 0
    fun consume(): String? {
        if (data.isEmpty()) { eventName = ""; return null }
        val payload = data.toString().trimEnd('\n')
        data.setLength(0)
        if (payload == "[DONE]") throw ChatGptException("The AI stream ended without a completed response.")
        val obj = try { aiJson.parseToJsonElement(payload).jsonObject } catch (_: Exception) {
            throw ChatGptException("OpenAI sent an invalid stream event.")
        }
        val type = obj.string("type") ?: eventName
        eventName = ""
        if (type in setOf("response.failed", "response.incomplete", "error")) {
            val response = obj["response"] as? JsonObject
            val error = (response?.get("error") ?: obj["error"]) as? JsonObject
            val code = safeCode(error?.string("code") ?: obj.string("code"))
            val message = when (code) {
                "subscription_sharing_usage_limit_exceeded" -> "ChatGPT app usage limit reached. Manage usage in ChatGPT settings."
                "subscription_sharing_usage_unavailable", "subscription_sharing_user_unavailable" -> "ChatGPT usage is temporarily unavailable. Try again later."
                else -> if (type == "response.incomplete") "The AI response was incomplete. No equipment was changed." else "The AI request failed. No equipment was changed."
            }
            throw ChatGptException(message, code = code, responseShape = type)
        }
        if (type != "response.completed") return null
        val response = obj["response"] as? JsonObject
            ?: throw ChatGptException("The completed AI response was missing its result.")
        if (response.string("status") != "completed" || response["error"]?.let { it != JsonNull } == true ||
            response["incomplete_details"]?.let { it != JsonNull } == true) {
            throw ChatGptException("The AI response did not complete successfully.")
        }
        val text = StringBuilder()
        val outputs = response["output"] as? JsonArray ?: throw ChatGptException("The AI response had no output.")
        for (item in outputs) {
            val output = item as? JsonObject ?: continue
            if (output.string("type") != "message") continue
            if (output.string("role") != "assistant" || output.string("status")?.let { it != "completed" } == true) {
                throw ChatGptException("The AI message did not complete successfully.")
            }
            for (part in (output["content"] as? JsonArray).orEmpty()) {
                val content = part as? JsonObject ?: continue
                if (content.string("type") == "refusal") throw ChatGptException("ChatGPT declined to analyze these photos. No equipment was changed.", code = "refusal")
                if (content.string("type") == "output_text") text.append(content.required("text"))
            }
        }
        if (text.isBlank()) throw ChatGptException("The AI response contained no equipment proposal.")
        try { aiJson.parseToJsonElement(text.toString()).jsonObject } catch (_: Exception) {
            throw ChatGptException("The AI proposal was not a JSON object. No equipment was changed.")
        }
        return text.toString()
    }
    val line = StringBuilder()
    // Read explicitly bounded lines; BufferedReader.readLine() has no size bound.
    while (true) {
        checkCancelled()
        val next = reader.read()
        if (next == -1) break
        total++
        if (total > 8 * 1024 * 1024 || line.length > 1024 * 1024) throw ChatGptException("The AI response exceeded the safe size limit.")
        if (next.toChar() != '\n') { if (next.toChar() != '\r') line.append(next.toChar()); continue }
        val value = line.toString(); line.setLength(0)
        when {
            value.isEmpty() -> consume()?.let { return it }
            value.startsWith("event:") -> eventName = value.substring(6).trimStart()
            value.startsWith("data:") -> data.append(value.substring(5).removePrefix(" ")).append('\n')
        }
    }
    // A terminal event must itself be complete, with its blank-line delimiter.
    throw ChatGptException("The AI connection ended before response.completed. No equipment was changed.")
}
