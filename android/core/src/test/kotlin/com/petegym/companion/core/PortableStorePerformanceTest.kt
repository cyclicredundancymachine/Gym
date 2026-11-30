package com.petegym.companion.core

import org.junit.Assert.*
import org.junit.Test

/** Counts provider I/O; no phone, real photos or wall-clock timing assumptions. */
class PortableStorePerformanceTest {
    private class CountingFolder : FolderAccess {
        val files = linkedMapOf<String, ByteArray>()
        val reads = mutableMapOf<String, Int>()
        var afterWrite: ((String) -> Unit)? = null
        override fun names() = files.keys.toList()
        override fun read(name: String): ByteArray {
            reads[name] = (reads[name] ?: 0) + 1
            return files.getValue(name)
        }
        override fun writeNew(name: String, bytes: ByteArray) {
            require(files[name] == null || files.getValue(name).contentEquals(bytes))
            files[name] = bytes
            afterWrite?.invoke(name)
        }
    }
    private val media = ByteArray(1024 * 1024) { (it % 251).toByte() }
    private val hash = PortableStore.hash(media)
    private val name = "media-$hash.jpg"
    private fun store(f: CountingFolder) = PortableStore(f, mediaRefs = { listOf(MediaRef(name, hash)) }) {
        require(it.startsWith("state:"))
    }
    @Test fun providerPhotoReadCountsAcrossGrowingHistory() {
        for (history in listOf(1, 8, 24)) {
            val f = CountingFolder(); f.files[name] = media
            val s = store(f)
            var head: String? = null
            repeat(history) { head = s.save("state:$it", head).head }
            f.reads.clear()
            val result = s.save("state:next", head)
            assertEquals("state:next", result.payload)
            val count = f.reads.getValue(name)
            println("history=$history photoReads=$count photoBytes=${count.toLong() * media.size}")
            assertEquals("Preflight, proposed snapshot and final readback each reverify media", 3, count)
            f.reads.clear()
            assertEquals(result.head, s.load().head)
            assertEquals("Each full scan reads a shared original once", 1, f.reads.getValue(name))
        }
    }
    @Test fun changedPhotoBetweenSeparateLoadsIsNeverTrustedFromCache() {
        val f = CountingFolder(); f.files[name] = media
        val s = store(f); val head = s.save("state:old", null).head
        f.files[name] = byteArrayOf(0)
        assertNull(s.load().head)
        assertThrows(IllegalArgumentException::class.java) { s.save("state:new", head) }
    }
    @Test fun photoCorruptionDuringPublicationFailsFinalReadback() {
        val f = CountingFolder(); f.files[name] = media
        val s = store(f); val head = s.save("state:old", null).head
        f.afterWrite = { if (it.startsWith("commit-")) f.files[name] = byteArrayOf(0) }
        assertThrows(IllegalArgumentException::class.java) { s.save("state:new", head) }
    }
    @Test fun differentExpectedDigestForSameNameIsNotHiddenByDeduplication() {
        val f = CountingFolder(); f.files[name] = media
        store(f).save("state:old", null)
        val s = PortableStore(f, mediaRefs = { listOf(MediaRef(name, hash), MediaRef(name, "0".repeat(64))) }) { }
        assertTrue(s.load().warnings.isNotEmpty())
        assertThrows(IllegalArgumentException::class.java) { s.save("state:new", null) }
    }
}
