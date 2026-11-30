package com.petegym.companion.ai

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Looper
import android.os.Process
import com.nimbusds.jose.jwk.JWKSet
import java.net.URI

/** Credential-free diagnostics, no account/client access, persistence, or settings changes. */
internal object PublicConnectivity {
    fun check(context: Context, cancellation: RequestCancellation): String {
        check(Looper.myLooper() != Looper.getMainLooper()) { "Public network diagnostics must run on a worker thread." }
        val transport = OpenAiTransport()
        val results = mutableListOf("before:${contextState(context)}")
        var jwks: String? = null
        try {
            cancellation.check()
            val discovery = transport.json("$OPENAI_ISSUER/.well-known/openid-configuration", cancellation)
            val supplied = discovery.string("jwks_uri")
            val uri = supplied?.let { runCatching { URI(it) }.getOrNull() }
            if (discovery.string("issuer") != OPENAI_ISSUER || discovery.string("authorization_endpoint") != OPENAI_AUTHORIZE ||
                discovery.string("token_endpoint") != OPENAI_TOKEN || uri == null || uri.scheme != "https" ||
                uri.host != "auth.openai.com" || uri.port !in setOf(-1, 443) || uri.rawUserInfo != null ||
                uri.rawQuery != null || uri.rawFragment != null || uri.path.isNullOrBlank()) {
                results += "DISCOVERY=CONFIG_MISMATCH"
            } else {
                jwks = supplied
                results += "DISCOVERY=HTTPS_JSON_OK"
            }
        } catch (error: ChatGptException) { results += "DISCOVERY=${failure(error)}" }
        if (jwks == null) results += "JWKS=SKIPPED_NO_VALID_DISCOVERY"
        else try {
            cancellation.check()
            val keys = JWKSet.parse(transport.json(jwks, cancellation).toString())
            results += if (keys.keys.isEmpty()) "JWKS=EMPTY_KEY_SET" else "JWKS=HTTPS_JSON_OK;keys=${keys.keys.size}"
        } catch (error: ChatGptException) { results += "JWKS=${failure(error)}" }
        catch (_: Exception) { results += "JWKS=INVALID_KEY_SET" }
        try {
            cancellation.check()
            transport.json(OPENAI_TOKEN, cancellation)
            results += "TOKEN_GET=UNEXPECTED_HTTP_200"
        } catch (error: ChatGptException) {
            results += if (error.httpStatus == 405) "TOKEN_GET=HTTP_405_EXPECTED" else "TOKEN_GET=${failure(error)}"
        }
        cancellation.check()
        results += "after:${contextState(context)}"
        return results.joinToString(" | ")
    }

    /** Browser visits loopback only; the first external request contains an invalid grant type only. */
    fun browserTransportCheck(context: Context, cancellation: RequestCancellation,
                              awaitExchangeReady: ((RequestCancellation) -> Unit)? = null,
                              openBrowser: (Uri) -> Unit): String {
        check(Looper.myLooper() != Looper.getMainLooper()) { "Public network diagnostics must run on a worker thread." }
        val results = mutableListOf("SYNTHETIC_ONLY;before:${contextState(context)}")
        try {
            LoopbackAuthorization(cancellation, diagnosticBrowserWait = true).use { listener ->
                cancellation.check()
                val callbackUri = Uri.parse(listener.redirectUri).buildUpon()
                    .appendQueryParameter("code", SYNTHETIC_CODE)
                    .appendQueryParameter("state", listener.state)
                    .appendQueryParameter("client_id", SYNTHETIC_CLIENT_ID)
                    .build()
                openBrowser(callbackUri)
                val callback = listener.await(SYNTHETIC_CLIENT_ID)
                cancellation.check()
                if (callback.code != SYNTHETIC_CODE || callback.clientId != SYNTHETIC_CLIENT_ID) {
                    throw ChatGptException("The synthetic browser callback did not match.", code = "synthetic_callback_mismatch")
                }
                results += "BROWSER_CALLBACK=SYNTHETIC_CALLBACK_OK;callback_context:${contextState(context)}"
                repeat(300) { cancellation.check(); Thread.sleep(100) }
                cancellation.check()
                results += "BACKGROUND_WAIT_MS=30000;after_background_wait:${contextState(context)}"
                awaitExchangeReady?.invoke(cancellation)
                cancellation.check()
                results += "before_token:${contextState(context)}"
                val transport = OpenAiTransport()
                fun probe(label: String, request: () -> Any) {
                    cancellation.check()
                    try { request(); results += "$label=UNEXPECTED_HTTP_200" }
                    catch (error: ChatGptException) {
                        results += "$label=${failure(error)};failure_context:${contextState(context)}"
                    }
                }
                // Keep the listener alive and avoid any DNS/GET preflight before this POST.
                probe("TOKEN_POST") {
                    transport.json(OPENAI_TOKEN, cancellation,
                        form = mapOf("grant_type" to "diagnostic_unsupported"))
                }
                probe("TOKEN_GET") { transport.json(OPENAI_TOKEN, cancellation) }
            }
        } catch (error: ChatGptException) {
            results += "BROWSER_PROBE=${failure(error)};failure_context:${contextState(context)}"
        } catch (error: Exception) {
            cancellation.check()
            results += "BROWSER_PROBE=FAILED;${safeNetworkCauses(error)};failure_context:${contextState(context)}"
        }
        cancellation.check()
        results += "after:${contextState(context)}"
        return results.joinToString(" | ")
    }

    private fun failure(error: ChatGptException): String {
        if (error.code in setOf("cancelled", "timeout")) throw error
        return "HTTP_${error.httpStatus ?: "NONE"};code=${safeCode(error.code) ?: "none"};" +
            "shape=${safeCode(error.responseShape) ?: "none"};diagnostic=${error.diagnostic ?: "none"}"
    }

    internal fun contextState(context: Context): String {
        val importance = runCatching {
            ActivityManager.RunningAppProcessInfo().also { ActivityManager.getMyMemoryState(it) }.importance.toString()
        }.getOrDefault("unavailable")
        val network = try {
            val connectivity = context.getSystemService(ConnectivityManager::class.java)
            val active = connectivity.activeNetwork
            val capabilities = active?.let { connectivity.getNetworkCapabilities(it) }
            val validated = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            val internet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val transports = buildList {
                if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) add("wifi")
                if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true) add("cellular")
                if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) add("vpn")
                if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true) add("ethernet")
            }.joinToString(",").ifEmpty { "none" }
            "active=${active != null};validated=$validated;internet=$internet;metered=${connectivity.isActiveNetworkMetered};" +
                "restrictBackground=${connectivity.restrictBackgroundStatus};transport=$transports"
        } catch (_: SecurityException) { "network_state=permission_unavailable" }
        catch (_: Exception) { "network_state=unavailable" }
        return "pid=${Process.myPid()};uid=${Process.myUid()};tid=${Process.myTid()};importance=$importance;$network"
    }

    private const val SYNTHETIC_CODE = "synthetic-local-only"
    private const val SYNTHETIC_CLIENT_ID = "oaiapp_synthetic_probe"
}
