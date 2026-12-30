package com.petegym.companion.core

import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

object MediaStreams {
    const val MAX_ORIGINAL_BYTES = 512L * 1024 * 1024
    fun copy(source: InputStream, target: OutputStream, limit: Long = MAX_ORIGINAL_BYTES): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        var size = 0L
        while (true) {
            val count = source.read(buffer)
            if (count < 0) break
            size += count
            require(size <= limit) { "Photo exceeds the 512 MiB original-file limit." }
            target.write(buffer, 0, count)
            digest.update(buffer, 0, count)
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
    }
    fun hash(source: InputStream): String = copy(source, object : OutputStream() {
        override fun write(value: Int) {}
        override fun write(bytes: ByteArray, offset: Int, length: Int) {}
    }, Long.MAX_VALUE)
}
