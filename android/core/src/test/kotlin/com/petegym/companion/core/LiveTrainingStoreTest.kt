package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class LiveTrainingStoreTest {
    private class File : AtomicTrainingFile {
        var bytes: ByteArray? = null
        var fail = false
        var corruptReadback = false
        override fun read() = if (corruptReadback) byteArrayOf(0) else bytes
        override fun write(bytes: ByteArray) { if (fail) error("Injected disk failure"); this.bytes = bytes.copyOf() }
    }
    @Test fun freshPhoneHasNoInventedDataset() { assertNull(LiveTrainingStore(File()).load()) }
    @Test fun normalSaveRoundTripsWithoutAnySharedFolderDependency() {
        val f = File(); val store = LiveTrainingStore(f)
        val s = GymDomain.addGym(GymState(), "Gym", "Address")
        store.save(s); assertEquals(s, store.load())
        val next = s.copy(dailyCondition = "Ready")
        store.save(next); assertEquals(next, store.load())
    }
    @Test fun malformedOrEmptyExistingFileNeverBecomesAnEmptyReplacement() {
        for (bytes in listOf(byteArrayOf(), "broken".toByteArray())) {
            val f = File().also { it.bytes = bytes }
            assertThrows(Exception::class.java) { LiveTrainingStore(f).load() }
            assertArrayEquals(bytes, f.bytes)
        }
    }
    @Test fun oldSchemaMigratesWithoutRewritingUntilExplicitSave() {
        val old = GymState(schemaVersion = 1); val f = File().also { it.bytes = Json.encodeToString(old).toByteArray() }
        val original = f.bytes!!.copyOf()
        assertEquals(3, LiveTrainingStore(f).load()!!.schemaVersion)
        assertArrayEquals(original, f.bytes)
    }
    @Test fun failedAtomicWriteKeepsPreviousDurableDataAndThrows() {
        val f = File(); val store = LiveTrainingStore(f); val old = GymState(); store.save(old)
        f.fail = true
        assertThrows(IllegalStateException::class.java) { store.save(old.copy(dailyCondition = "newest draft")) }
        assertEquals(old, store.load())
    }
    @Test fun saveMustPassIndependentReadbackBeforeAcknowledgment() {
        val f = File().also { it.corruptReadback = true }
        assertThrows(IllegalStateException::class.java) { LiveTrainingStore(f).save(GymState()) }
    }
}
