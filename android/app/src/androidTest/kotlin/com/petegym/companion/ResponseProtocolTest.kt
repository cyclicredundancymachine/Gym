package com.petegym.companion.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Synthetic response fragments only; no network, account storage, or inference. */
@RunWith(AndroidJUnit4::class)
class ResponseProtocolTest {
    private val completed = "event: response.completed\ndata: {\"type\":\"response.completed\",\"response\":{\"status\":\"completed\",\"output\":[{\"type\":\"message\",\"role\":\"assistant\",\"status\":\"completed\",\"content\":[{\"type\":\"output_text\",\"text\":\"{}\"}]}]}}\n\n"

    @Test fun headerlessAndDeclaredStreamsUseSameCompletionValidation() {
        for (mime in listOf(null, "", "text/event-stream; charset=utf-8")) {
            assertEquals("{}", readResponseStream(("\uFEFF" + completed).reader().buffered(), mime) {})
        }
    }

    @Test fun jsonHtmlAndWrongDeclaredMimeCannotBecomeSuccessfulStreams() {
        for ((mime, body) in listOf(null to "<html>\n$completed", null to "{\"status\":\"completed\"}", "application/json" to completed)) {
            val error = rejectedStream(body, mime)
            assertEquals("response_protocol_error", error.code)
            assertFalse(error.message!!.contains("{}"))
        }
    }

    @Test fun headerlessPrefixesWithoutTerminalCompletionAreRejected() {
        rejectedStream("event: response.created\ndata: {\"type\":\"response.created\"}\n\n", null)
        rejectedStream("event: response.incomplete\ndata: {\"type\":\"response.incomplete\"}\n\n", null)
    }

    private fun rejectedStream(body: String, mime: String?): ChatGptException {
        try { readResponseStream(body.reader().buffered(), mime) {} }
        catch (error: ChatGptException) { return error }
        throw AssertionError("Invalid response was accepted")
    }

    @Test fun jsonErrorExposesOnlyKnownCodeAndShape() {
        val error = unexpectedResponseStream("Application/JSON; charset=utf-8",
            """{"error":{"code":"subscription_sharing_unsupported_capability","message":"synthetic-private-token"}}""")
        assertTrue(error.message!!.contains("mime=JSON;wire=json-error-object"))
        assertTrue(error.message!!.contains("code=subscription_sharing_unsupported_capability"))
        assertFalse(error.message!!.contains("synthetic-private"))
    }

    @Test fun arbitraryHeadersCodesAndDetailsAreRedacted() {
        val error = unexpectedResponseStream("synthetic-private-header",
            """{"status":"synthetic-private-status","error":{"code":"synthetic-private-code"},"detail":"synthetic-private-body"}""")
        assertTrue(error.message!!.contains("mime=OTHER"))
        assertTrue(error.message!!.contains("status=none;code=other"))
        assertFalse(error.message!!.contains("synthetic-private"))
    }

    @Test fun completedJsonIsStillRejectedWithoutExposingOutput() {
        val error = unexpectedResponseStream("application/json",
            """{"object":"response","status":"completed","output_text":"synthetic-private-output"}""")
        assertEquals(200, error.httpStatus)
        assertEquals("response_protocol_error", error.code)
        assertTrue(error.message!!.contains("wire=json-response;status=completed"))
        assertFalse(error.message!!.contains("synthetic-private"))
    }

    @Test fun mislabeledStreamHtmlAndTruncatedJsonRemainClassifiedOnly() {
        assertTrue(unexpectedResponseStream(null, "\uFEFF\nevent: response.completed\ndata: synthetic-private").message!!.contains("mime=MISSING;wire=sse-prefix"))
        assertTrue(unexpectedResponseStream("text/html", "<!DOCTYPE html><html>synthetic-private").message!!.contains("wire=html"))
        assertTrue(unexpectedResponseStream("application/json", "{\"output\":").message!!.contains("wire=json-unparsed"))
    }
}
