package com.petegym.companion.ai

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Process
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.net.Socket
import java.net.URI
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Opt-in online diagnostic. The callback is synthetic and stays on loopback. The remote POST
 * contains only an invalid grant type: no account, registration, code, token, or inference.
 * Does not instantiate ChatGptClient, access private storage, or change working-folder data.
 */
@RunWith(AndroidJUnit4::class)
class AuthTransportContextTest {
    @Test fun browserProbeCanCancelDuringBackgroundWait() {
        val cancellation = RequestCancellation(10_000)
        val sender = Executors.newSingleThreadExecutor()
        var sent: Future<*>? = null
        try {
            try {
                PublicConnectivity.browserTransportCheck(InstrumentationRegistry.getInstrumentation().targetContext, cancellation) { uri ->
                    sent = sender.submit {
                        try {
                            val address = URI(uri.toString())
                            Socket(address.host, address.port).use { socket ->
                                socket.soTimeout = 5_000
                                val request = "GET ${address.rawPath}?${address.rawQuery} HTTP/1.1\r\nHost: 127.0.0.1:${address.port}\r\n\r\n"
                                socket.getOutputStream().apply { write(request.toByteArray(Charsets.US_ASCII)); flush() }
                                val response = socket.getInputStream().bufferedReader().readText()
                                assertTrue(response.startsWith("HTTP/1.1 200"))
                                assertTrue(response.contains("35 seconds"))
                                assertFalse(response.contains("synthetic-local-only"))
                                assertFalse(response.contains(uri.getQueryParameter("state")!!))
                            }
                            // Allow await() to return and the cancellable background wait to start.
                            Thread.sleep(150)
                        } finally { cancellation.cancel() }
                    }
                }
                throw AssertionError("Cancelled browser wait returned a result")
            } catch (error: ChatGptException) {
                assertEquals("cancelled", error.code)
            }
            checkNotNull(sent).get(5, TimeUnit.SECONDS)
        } finally { cancellation.cancel(); cancellation.finish(); sender.shutdownNow() }
    }

    @Test fun browserProbeCanCancelBeforeAnyRemoteRequest() {
        val cancellation = RequestCancellation(5_000)
        var opened = false
        try {
            PublicConnectivity.browserTransportCheck(InstrumentationRegistry.getInstrumentation().targetContext, cancellation) { uri ->
                opened = true
                assertEquals("http", uri.scheme)
                assertEquals("127.0.0.1", uri.host)
                assertEquals("/auth/callback", uri.path)
                assertTrue(uri.port > 0)
                assertEquals(setOf("code", "state", "client_id"), uri.queryParameterNames)
                assertEquals("synthetic-local-only", uri.getQueryParameter("code"))
                assertEquals("oaiapp_synthetic_probe", uri.getQueryParameter("client_id"))
                assertEquals(43, uri.getQueryParameter("state")?.length)
                cancellation.cancel()
            }
            throw AssertionError("Cancelled browser probe returned a result")
        } catch (error: ChatGptException) {
            assertEquals("cancelled", error.code)
        } finally { cancellation.finish() }
        assertTrue(opened)
    }

    @Test fun tokenPostThenGetAfterSyntheticCallback() {
        assumeTrue("Online auth transport probe requires explicit opt-in",
            InstrumentationRegistry.getArguments().getString("runAuthTransportProbe") == "true")
        val worker = Executors.newSingleThreadExecutor()
        val sender = Executors.newSingleThreadExecutor()
        try {
            worker.submit {
                val cancellation = RequestCancellation(100_000)
                try {
                    val context = InstrumentationRegistry.getInstrumentation().targetContext
                    report("BEFORE=${state(context)}")
                    LoopbackAuthorization(cancellation).use { listener ->
                        val address = URI(listener.redirectUri)
                        val sent = sender.submit {
                            Socket(address.host, address.port).use { socket ->
                                socket.soTimeout = 5_000
                                val request = "GET /auth/callback?code=synthetic-local-only&state=${listener.state}&client_id=oaiapp_synthetic_probe HTTP/1.1\r\n" +
                                    "Host: 127.0.0.1:${address.port}\r\n\r\n"
                                socket.getOutputStream().apply { write(request.toByteArray(Charsets.US_ASCII)); flush() }
                                val response = socket.getInputStream().bufferedReader().readText()
                                assertTrue(response.startsWith("HTTP/1.1 200"))
                                assertFalse(response.contains("synthetic-local-only"))
                                assertFalse(response.contains(listener.state))
                            }
                        }
                        val callback = listener.await(null)
                        assertEquals("synthetic-local-only", callback.code)
                        assertEquals("oaiapp_synthetic_probe", callback.clientId)
                        sent.get(10, TimeUnit.SECONDS)
                        report("LOOPBACK=SYNTHETIC_CALLBACK_OK;${state(context)}")

                        // First external request is POST, as in real sign-in. No DNS/GET preflight.
                        val transport = OpenAiTransport()
                        probe("TOKEN_POST", cancellation) {
                            transport.json(OPENAI_TOKEN, cancellation,
                                form = mapOf("grant_type" to "diagnostic_unsupported"))
                        }
                        probe("TOKEN_GET", cancellation) { transport.json(OPENAI_TOKEN, cancellation) }
                    }
                    report("AFTER=${state(context)}")
                } finally { cancellation.finish() }
            }.get(110, TimeUnit.SECONDS)
        } finally { sender.shutdownNow(); worker.shutdownNow() }
    }

    private fun probe(label: String, cancellation: RequestCancellation, request: () -> Any) {
        cancellation.check()
        try { request(); report("$label=UNEXPECTED_HTTP_200") }
        catch (error: ChatGptException) {
            if (error.code in setOf("cancelled", "timeout")) throw error
            report("$label=HTTP_${error.httpStatus ?: "NONE"};code=${safeCode(error.code) ?: "none"};" +
                "shape=${safeCode(error.responseShape) ?: "none"};diagnostic=${error.diagnostic ?: "none"}")
        }
    }

    private fun report(value: String) {
        InstrumentationRegistry.getInstrumentation().sendStatus(0, Bundle().apply {
            putString("stream", "\nAUTH_TRANSPORT_CONTEXT: $value\n")
        })
    }

    private fun state(context: Context): String {
        val process = ActivityManager.RunningAppProcessInfo().also { ActivityManager.getMyMemoryState(it) }
        val connectivity = context.getSystemService(ConnectivityManager::class.java)
        val capabilities = connectivity.activeNetwork?.let { connectivity.getNetworkCapabilities(it) }
        return "pid=${Process.myPid()};uid=${Process.myUid()};tid=${Process.myTid()};importance=${process.importance};" +
            "active=${capabilities != null};validated=${capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)};" +
            "internet=${capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)};" +
            "wifi=${capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)};" +
            "vpn=${capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN)};restrictBackground=${connectivity.restrictBackgroundStatus}"
    }
}
