package com.petegym.companion.core

import java.nio.file.Files
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PortableStoreTest {
    private class Memory : FolderAccess {
        val files = linkedMapOf<String, ByteArray>()
        var failAt: Int? = null
        var writes = 0
        override fun names() = files.keys.toList()
        override fun read(name: String) = files.getValue(name)
        override fun writeNew(name: String, bytes: ByteArray) {
            if (writes++ == failAt) error("Injected interruption")
            require(PortableStore.validName(name))
            require(files[name] == null || files.getValue(name).contentEquals(bytes))
            files[name] = bytes
        }
    }
    private fun store(f: FolderAccess) = PortableStore(f) { require(it.startsWith("state:")) }
    @Test fun DAT06_interruptionAtEveryPublicationStepKeepsPreviousState() {
        for (step in 0..1) {
            val f = Memory(); val s = store(f); val first = s.save("state:old", null)
            f.failAt = f.writes + step
            assertThrows(Exception::class.java) { s.save("state:new", first.head) }
            assertEquals("state:old", store(f).load().payload)
        }
    }
    @Test fun DAT06_reorderedTransferWaitsForPayloadAndAncestor() {
        val source = Memory(); val s = store(source)
        val a = s.save("state:first", null); s.save("state:second", a.head)
        val target = Memory(); val reader = store(target)
        val commits = source.files.filterKeys { it.startsWith("commit-") }
        target.files.putAll(commits)
        assertNull(reader.load().payload); assertTrue(reader.load().warnings.isNotEmpty())
        target.files.putAll(source.files)
        assertEquals("state:second", reader.load().payload)
    }
    @Test fun DAT06_corruptionRetainsAncestorAndBlocksWrites() {
        val f = Memory(); val s = store(f); val a = s.save("state:old", null)
        s.save("state:new", a.head)
        val name = "state-${PortableStore.hash("state:new".toByteArray())}.json"
        f.files[name] = byteArrayOf(0)
        assertEquals("state:old", s.load().payload)
        assertThrows(IllegalArgumentException::class.java) { s.save("state:next", a.head) }
    }
    @Test fun DAT06_staleHeadAndConflictsCannotBeOverwritten() {
        val f = Memory(); val s = store(f); val a = s.save("state:old", null)
        val original = f.files.toMap(); s.save("state:branch1", a.head)
        assertThrows(IllegalArgumentException::class.java) { s.save("state:stale", a.head) }
        val other = Memory(); other.files.putAll(original); store(other).save("state:branch2", a.head)
        f.files.putAll(other.files)
        assertThrows(IllegalArgumentException::class.java) { s.load() }
    }
    @Test fun DAT03_unknownSchemaAndConflictCopiesBlockPublication() {
        val f = Memory(); val s = store(f); val a = s.save("state:old", null)
        val bytes = Json.encodeToString(FolderCommit(2, a.head, 2, "writer", "a".repeat(64))).toByteArray()
        f.files["commit-${PortableStore.hash(bytes)}.json"] = bytes
        assertTrue(s.load().warnings.isNotEmpty())
        assertThrows(IllegalArgumentException::class.java) { s.save("state:new", a.head) }
        f.files["commit-sync-conflict.json"] = bytes
        assertTrue(s.load().warnings.any { it.contains("conflict") })
    }
    @Test fun DAT01_independentFilesystemReaderReconstructsWithoutPrivateCache() {
        val root = Files.createTempDirectory("gym-native-protocol-")
        fun access() = object : FolderAccess {
            override fun names() = Files.list(root).use { it.map { p -> p.fileName.toString() }.toList() }
            override fun read(name: String): ByteArray { require(PortableStore.validName(name)); return Files.readAllBytes(root.resolve(name)) }
            override fun writeNew(name: String, bytes: ByteArray) { require(PortableStore.validName(name)); Files.write(root.resolve(name), bytes) }
        }
        store(access()).save("state:portable", null)
        assertEquals("state:portable", store(access()).load().payload)
    }
    @Test fun DAT03_pathsCannotEscapeFolder() {
        for (name in listOf("../state.json", "/state.json", "C:\\state.json", "commit-abc.json")) {
            assertFalse(PortableStore.validName(name))
        }
    }
    @Test fun DAT06_interruptedUncommittedBlobIsPreservedAndRetryCanPublishFreshCopy() {
        val f = Memory(); val s = store(f); val a = s.save("state:old", null)
        val name = "state-${PortableStore.hash("state:new".toByteArray())}.json"
        f.files[name] = byteArrayOf(0)
        val b = s.save("state:new", a.head)
        assertEquals("state:new", b.payload)
        assertArrayEquals(byteArrayOf(0), f.files[name])
    }
}
