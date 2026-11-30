package com.petegym.companion

import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.petegym.companion.core.*
import com.petegym.companion.storage.SafFolder
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SafWorkflowTest {
    @Test fun exactMachineResultsSurviveActualProviderReopenAndArchive() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val uri = requireNotNull(context.getSharedPreferences("working-folder", 0).getString("uri", null)) {
            "Select the intended working folder in the app before this dedicated provider test"
        }
        val tree = Uri.parse(uri)
        val resolver = context.contentResolver
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val name = "Gym-Companion-Test-${System.currentTimeMillis()}"
        val directory = requireNotNull(DocumentsContract.createDocument(resolver, parent, DocumentsContract.Document.MIME_TYPE_DIR, name))
        val id = DocumentsContract.getDocumentId(directory)
        val json = Json { encodeDefaults = true }
        fun store() = PortableStore(SafFolder(resolver, tree, id)) { GymDomain.validate(json.decodeFromString<GymState>(it)) }
        var s = GymDomain.addGym(GymState(), "Sample SAF gym", "Synthetic test address")
        s = GymDomain.addEquipment(s, "Press A", "Chest press", LoadScale.KG)
        s = GymDomain.addEquipment(s, "Press B", "Chest press", LoadScale.LEVEL)
        val machines = s.equipment
        s = GymDomain.createRoutine(s, "Sample SAF routine")
        val routine = s.draft!!.routineId
        s = GymDomain.discardDraft(s)
        s = GymDomain.startRoutine(s, routine, "2026-11-22T12:00:00Z")
        for ((i, machine) in machines.withIndex()) {
            s = GymDomain.addToSession(s, machine.id, true)
            val item = s.draft!!.items.last(); val row = item.sets.first()
            s = GymDomain.updateSet(s, item.id, row.id, if (i == 0) "25.5" else "4", "10")
            s = GymDomain.checkSet(s, item.id, row.id, true, "2026-11-22T12:01:00Z")
        }
        s = GymDomain.finish(s, "2026-11-22T12:02:00Z")
        var head = store().save(json.encodeToString(s), null).head
        s = json.decodeFromString(store().load().payload!!)
        assertEquals("25.5", GymDomain.previous(s, machines[0].id, machines[0].exerciseId).single().load)
        assertEquals("4", GymDomain.previous(s, machines[1].id, machines[1].exerciseId).single().load)
        assertEquals(2, s.sessions.single().completed.size)
        s = GymDomain.startRoutine(s, routine, "2026-11-23T12:00:00Z")
        val item = s.draft!!.items.first()
        s = GymDomain.checkSet(s, item.id, item.sets.first().id, true, "2026-11-23T12:01:00Z")
        s = GymDomain.finish(s, "2026-11-23T12:02:00Z")
        assertEquals("2026-11-22T12:01:00Z", GymDomain.previous(s, machines[1].id, machines[1].exerciseId).single().completedAt)
        s = GymDomain.archiveGym(s, s.gyms.single().id, true)
        head = store().save(json.encodeToString(s), head).head
        s = json.decodeFromString(store().load().payload!!)
        assertTrue(s.gyms.single().archived)
        s = GymDomain.archiveGym(s, s.gyms.single().id, false)
        store().save(json.encodeToString(s), head)
        s = json.decodeFromString(store().load().payload!!)
        assertEquals(machines.map { it.id }, s.equipment.map { it.id })
        assertEquals(2, s.sessions.size)
        instrumentation.sendStatus(0, Bundle().apply { putString("stream", "\nSAF_FIXTURE=$id\n") })
    }
}
