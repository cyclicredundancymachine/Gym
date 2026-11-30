package com.petegym.companion.core

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.Executor

class SaveQueueIoTest {
    private class Folder : FolderAccess {
        val files = linkedMapOf<String, ByteArray>()
        var reads = 0; var listings = 0; var writes = 0
        override fun names(): List<String> { listings++; return files.keys.toList() }
        override fun read(name: String): ByteArray { reads++; return files.getValue(name) }
        override fun writeNew(name: String, bytes: ByteArray) {
            require(files[name] == null || files.getValue(name).contentEquals(bytes))
            writes++; files[name] = bytes
        }
    }
    @Test fun cumulativeBurstReducesRealPortablePublicationWorkWithoutChangingFinalState() {
        val seed = Folder(); val seedStore = PortableStore(seed) { require(it.startsWith("state:")) }
        var parent: String? = null
        repeat(20) { parent = seedStore.save("state:history-$it", parent).head }
        val sequential = Folder().also { it.files.putAll(seed.files) }
        val merged = Folder().also { it.files.putAll(seed.files) }
        val sequentialStore = PortableStore(sequential) { require(it.startsWith("state:")) }
        var sequentialHead = parent
        repeat(20) { sequentialHead = sequentialStore.save("state:edit-$it", sequentialHead).head }
        val mergedStore = PortableStore(merged) { require(it.startsWith("state:")) }
        var mergedHead = parent
        val work = ArrayDeque<Runnable>(); var acknowledged = 0L
        val writer = LatestSnapshotWriter<String>(Executor { work.add(it) }, {
            mergedHead = mergedStore.save(it, mergedHead).head
        }, { acknowledged = it }, { throw it })
        repeat(20) { writer.submit(it + 1L, "state:edit-$it") }
        assertEquals(0L, acknowledged)
        while (work.isNotEmpty()) work.removeFirst().run()
        assertEquals(20L, acknowledged)
        assertTrue(merged.reads < sequential.reads / 10)
        assertEquals(2, merged.writes)
        assertEquals(40, sequential.writes)
        println("burst=20 priorRevisions=20 sequentialReads=${sequential.reads} mergedReads=${merged.reads} sequentialListings=${sequential.listings} mergedListings=${merged.listings} sequentialWrites=${sequential.writes} mergedWrites=${merged.writes}")
        val reader = PortableStore(merged) { require(it.startsWith("state:")) }
        val result = reader.load()
        assertEquals("state:edit-19", result.payload)
        assertEquals(mergedHead, result.head)
        assertTrue(result.warnings.isEmpty())
        assertEquals("state:edit-19", sequentialStore.load().payload)
    }
}
