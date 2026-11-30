package com.petegym.companion.ai

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Fixed labels only. Never return header values, response text, output, or arbitrary server codes. */
internal fun unexpectedResponseStream(contentType: String?, prefix: String,
                                      requestId: String? = null): ChatGptException {
    val mime = when (contentType?.substringBefore(';')?.trim()?.lowercase()) {
        "application/json", "application/problem+json" -> "JSON"
        "text/event-stream" -> "SSE"
        "text/html", "application/xhtml+xml" -> "HTML"
        "text/plain" -> "TEXT"
        null, "" -> "MISSING"
        else -> "OTHER"
    }
    val text = prefix.trimStart('\uFEFF', ' ', '\r', '\n', '\t')
    val obj = runCatching { aiJson.parseToJsonElement(text) as? JsonObject }.getOrNull()
    val error = obj?.get("error")
    val wire = when {
        text.startsWith("event:") || text.startsWith("data:") -> "sse-prefix"
        error is JsonObject -> "json-error-object"
        error is JsonPrimitive -> "json-error-value"
        obj?.string("object") == "response" -> "json-response"
        obj != null -> "json-object"
        text.startsWith("{") || text.startsWith("[") -> "json-unparsed"
        text.startsWith("<!doctype", true) || text.startsWith("<html", true) -> "html"
        text.isEmpty() -> "empty"
        else -> "other"
    }
    val status = obj?.string("status")?.takeIf {
        it in setOf("completed", "failed", "incomplete", "in_progress", "queued", "cancelled")
    } ?: "none"
    val suppliedCode = (error as? JsonObject)?.string("code")
        ?: (error as? JsonPrimitive)?.takeIf { it.isString }?.content
    val code = if (suppliedCode == null) "none" else if (suppliedCode in knownResponseCodes) suppliedCode else "other"
    val shape = "mime=$mime;wire=$wire;status=$status;code=$code"
    return ChatGptException("OpenAI did not return the required response stream. [HTTP_200;$shape]",
        httpStatus = 200, code = "response_protocol_error", requestId = requestId, responseShape = wire)
}

private val knownResponseCodes = setOf("invalid_request_error", "invalid_value", "unsupported_parameter",
    "model_not_found", "invalid_api_key", "insufficient_quota", "rate_limit_exceeded", "server_error",
    "subscription_sharing_usage_limit_exceeded", "subscription_sharing_usage_unavailable",
    "subscription_sharing_user_not_eligible", "subscription_sharing_unsupported_capability",
    "subscription_sharing_route_not_supported")
