package com.petegym.companion.core

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class MediaStreamsTest {
    @Test fun largeOriginalCopiesExactlyAndHashesWithoutWholeFileReads() {
        val source = File.createTempFile("large-original", ".bin")
        val target = File.createTempFile("large-copy", ".bin")
        try {
            val block = ByteArray(64 * 1024) { (it % 251).toByte() }
            source.outputStream().use { out -> repeat(401) { out.write(block) } }
            val hash = source.inputStream().use { input -> target.outputStream().use { MediaStreams.copy(input, it) } }
            assertTrue(target.length() > 20L * 1024 * 1024)
            assertEquals(source.length(), target.length())
            assertEquals(source.inputStream().use(MediaStreams::hash), hash)
            assertEquals(target.inputStream().use(MediaStreams::hash), hash)
        } finally { source.delete(); target.delete() }
    }
    @Test fun limitRejectsBeforeWritingExcessBytesAndHashMatchesExistingAddressFormat() {
        val bytes = "exact original".toByteArray()
        val out = ByteArrayOutputStream()
        assertThrows(IllegalArgumentException::class.java) { MediaStreams.copy(ByteArrayInputStream(bytes), out, 4) }
        assertEquals(0, out.size())
        assertEquals(PortableStore.hash(bytes), MediaStreams.hash(ByteArrayInputStream(bytes)))
    }
    @Test fun reportMediaVerificationUsesStreamingOverrideAndDetectsCorruption() {
        val media = "original".toByteArray(); val hash = PortableStore.hash(media)
        val name = "media-$hash.jpg"
        val records = mutableMapOf<String, ByteArray>()
        var corrupt = false
        val folder = object : FolderAccess {
            override fun names() = records.keys.toList() + name
            override fun read(name: String): ByteArray { check(!name.startsWith("media-")); return records.getValue(name) }
            override fun openRead(name: String) = if (name.startsWith("media-")) ByteArrayInputStream(if (corrupt) byteArrayOf(1) else media) else ByteArrayInputStream(read(name))
            override fun writeNew(name: String, bytes: ByteArray) { records[name] = bytes }
        }
        val store = PortableStore(folder, { listOf(MediaRef(name, hash)) }) { }
        val good = store.save("fixture", null)
        assertEquals("fixture", store.load().payload)
        corrupt = true
        assertNull(store.load().payload)
        assertThrows(IllegalArgumentException::class.java) { store.save("new", good.head) }
    }
}
