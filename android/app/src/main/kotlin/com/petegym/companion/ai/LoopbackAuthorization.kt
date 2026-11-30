package com.petegym.companion.ai

import java.io.BufferedInputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.atomic.AtomicReference

/** One ephemeral listener, bound exclusively to IPv4 loopback, for one fresh OAuth transaction. */
internal class LoopbackAuthorization(private val cancellation: RequestCancellation,
                                     private val diagnosticBrowserWait: Boolean = false) : AutoCloseable {
    private val server = ServerSocket(0, 4, InetAddress.getByName("127.0.0.1")).apply { soTimeout = 1000 }
    private val accepted = AtomicReference<Socket?>(null)
    val state = randomValue()
    val nonce = randomValue()
    val verifier = randomValue()
    val challenge: String = Base64.getUrlEncoder().withoutPadding().encodeToString(
        MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)))
    val redirectUri = "http://127.0.0.1:${server.localPort}/auth/callback"

    fun await(registeredClientId: String?): AuthorizationCallback {
        while (true) {
            cancellation.check()
            val socket = try { server.accept() } catch (_: SocketTimeoutException) { continue }
            accepted.set(socket)
            try {
                socket.use {
                    require(socket.inetAddress.isLoopbackAddress)
                    socket.soTimeout = 1000
                    val input = BufferedInputStream(socket.getInputStream())
                    val headerDeadline = System.nanoTime() + 5_000_000_000
                    var headerBytes = 0
                    fun line(): String {
                        val value = StringBuilder()
                        while (true) {
                            cancellation.check()
                            if (System.nanoTime() > headerDeadline || headerBytes > 16384) throw ChatGptException("The sign-in callback was incomplete.")
                            val char = try { input.read() } catch (_: SocketTimeoutException) { continue }
                            if (char == -1) throw ChatGptException("The sign-in callback was interrupted.")
                            headerBytes++
                            if (char == 10) return value.toString().removeSuffix("\r")
                            if (char !in 32..126 && char != 13 && char != 9) throw ChatGptException("The sign-in callback was invalid.")
                            value.append(char.toChar())
                        }
                    }
                    val request = line().split(' ')
                    val headers = mutableMapOf<String, String>()
                    while (true) {
                        val header = line()
                        if (header.isEmpty()) break
                        val colon = header.indexOf(':')
                        if (colon <= 0 || headers.put(header.substring(0, colon).lowercase(), header.substring(colon + 1).trim()) != null) {
                            throw ChatGptException("The sign-in callback headers were invalid.")
                        }
                    }
                    if (request.size != 3 || request[0] != "GET" || !request[2].startsWith("HTTP/1.") ||
                        headers["host"] != "127.0.0.1:${server.localPort}") {
                        respond(socket, 400); throw ChatGptException("The sign-in callback request did not match.")
                    }
                    if (request[1].substringBefore('?') != "/auth/callback") { respond(socket, 404); return@use }
                    val result = try { parseAuthorizationCallback(request[1], redirectUri, state, registeredClientId) }
                    catch (e: ChatGptException) { respond(socket, 400); throw e }
                    respond(socket, 200)
                    return result
                }
            } finally { accepted.compareAndSet(socket, null) }
        }
    }

    fun cancel() { cancellation.cancel(); close() }
    override fun close() { accepted.getAndSet(null)?.runCatching { close() }; server.runCatching { close() } }

    private fun respond(socket: Socket, status: Int) {
        val instruction = if (diagnosticBrowserWait)
            "Connection test only. Leave this page open for at least 35 seconds, then return to Gym Companion for the result."
        else "Return to Gym Companion. The app will show the sign-in result."
        val body = "<!doctype html><html><head><meta name=\"referrer\" content=\"no-referrer\"><title>Gym Companion</title></head><body>$instruction</body></html>".toByteArray(Charsets.UTF_8)
        val reason = when (status) { 200 -> "OK"; 404 -> "Not Found"; else -> "Bad Request" }
        val header = "HTTP/1.1 $status $reason\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: ${body.size}\r\nConnection: close\r\nCache-Control: no-store\r\nReferrer-Policy: no-referrer\r\nContent-Security-Policy: default-src 'none'; frame-ancestors 'none'\r\n\r\n"
        runCatching { socket.getOutputStream().apply { write(header.toByteArray(Charsets.US_ASCII)); write(body); flush() } }
    }

    private fun randomValue(): String = ByteArray(32).also { SecureRandom().nextBytes(it) }
        .let { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }
}
