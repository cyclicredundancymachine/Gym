package com.petegym.companion.core

import java.nio.file.Files
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class WorkflowStorageTest {
    @Test fun AT01_02_03_07_18_completedMachineResultsSurviveReopenSkipAndArchive() {
        val codec = Json { encodeDefaults = true }
        val root = Files.createTempDirectory("gym-workflow-fixture-")
        fun access() = object : FolderAccess {
            override fun names() = Files.list(root).use { it.map { p -> p.fileName.toString() }.toList() }
            override fun read(name: String) = Files.readAllBytes(root.resolve(name))
            override fun writeNew(name: String, bytes: ByteArray) {
                require(PortableStore.validName(name))
                if (Files.exists(root.resolve(name))) require(read(name).contentEquals(bytes))
                else Files.write(root.resolve(name), bytes)
            }
        }
        fun store() = PortableStore(access()) { GymDomain.validate(codec.decodeFromString<GymState>(it)) }
        var s = GymDomain.addGym(GymState(), "Synthetic fixture gym", "Sample address")
        s = GymDomain.addEquipment(s, "Press A", "Chest press", LoadScale.KG)
        s = GymDomain.addEquipment(s, "Press B", "Chest press", LoadScale.LEVEL)
        val first = s.equipment[0]; val second = s.equipment[1]
        s = GymDomain.createRoutine(s, "Sample routine")
        val routineId = s.draft!!.routineId
        s = GymDomain.discardDraft(s)
        s = GymDomain.startRoutine(s, routineId, "2026-11-22T12:00:00Z")
        s = GymDomain.addToSession(s, first.id, true)
        s = GymDomain.addToSession(s, second.id, true)
        for ((index, value) in listOf("25.5", "4").withIndex()) {
            val item = s.draft!!.items[index]; val row = item.sets[0]
            s = GymDomain.updateSet(s, item.id, row.id, value, "10")
            s = GymDomain.checkSet(s, item.id, row.id, true, "2026-11-22T12:01:00Z")
        }
        s = GymDomain.finish(s, "2026-11-22T12:02:00Z")
        assertEquals("2026-11-22T12:01:00Z", lastCompletedAt(s.sessions))
        var head = store().save(codec.encodeToString(s), null).head
        s = codec.decodeFromString(store().load().payload!!)
        assertEquals(2, s.sessions.single().completed.size)
        assertEquals("25.5", GymDomain.previous(s, first.id, first.exerciseId).single().load)
        assertEquals("4", GymDomain.previous(s, second.id, second.exerciseId).single().load)
        s = GymDomain.startRoutine(s, routineId, "2026-11-23T12:00:00Z")
        val item = s.draft!!.items.first(); val row = item.sets.first()
        s = GymDomain.checkSet(s, item.id, row.id, true, "2026-11-23T12:01:00Z")
        s = GymDomain.finish(s, "2026-11-23T12:02:00Z")
        assertEquals("2026-11-22T12:01:00Z", GymDomain.previous(s, second.id, second.exerciseId).single().completedAt)
        val gymId = s.gyms.single().id
        s = GymDomain.archiveGym(s, gymId, true)
        head = store().save(codec.encodeToString(s), head).head
        s = codec.decodeFromString(store().load().payload!!)
        assertTrue(s.gyms.single().archived)
        s = GymDomain.archiveGym(s, gymId, false)
        store().save(codec.encodeToString(s), head)
        val restored = codec.decodeFromString<GymState>(store().load().payload!!)
        assertEquals(listOf(first.id, second.id), restored.equipment.map { it.id })
        assertEquals(2, restored.routines.single().items.size)
        assertEquals(2, restored.sessions.size)
        println("WORKFLOW_FIXTURE=$root")
    }
}
