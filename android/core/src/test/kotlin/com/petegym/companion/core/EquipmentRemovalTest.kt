package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class EquipmentRemovalTest {
    private fun fixture(): GymState {
        var s = GymDomain.addGym(GymState(), "Gym", "Address")
        s = GymDomain.addEquipment(s, "Press", "Chest press", LoadScale.LB)
        s = GymDomain.createRoutine(s, "Routine")
        return GymDomain.addToSession(s, s.equipment.single().id, true)
    }
    @Test fun activeMachineCannotBeRemovedEvenWhenUnchecked() {
        val s = fixture()
        assertThrows(IllegalArgumentException::class.java) { GymDomain.removeEquipment(s, s.equipment.single().id) }
        assertFalse(s.equipment.single().archived)
    }
    @Test fun removePrunesRoutineButPreservesCompletedSnapshotsAndStableHistory() {
        var s = fixture(); val id = s.equipment.single().id
        s = s.copy(draft = s.draft!!.copy(startedAt = "2026-11-24T00:00:00Z"))
        val item = s.draft!!.items.single(); val row = item.sets.first()
        s = GymDomain.updateSet(s, item.id, row.id, "10", "8")
        s = GymDomain.checkSet(s, item.id, row.id, true, "2026-11-24T00:01:00Z")
        s = GymDomain.finish(s, "2026-11-24T00:02:00Z")
        val sessions = s.sessions
        val removed = GymDomain.removeEquipment(s, id)
        val saved: GymState = Json.decodeFromString(Json.encodeToString(removed))
        GymDomain.validate(saved)
        assertEquals(sessions, saved.sessions)
        assertTrue(saved.equipment.single().archived)
        assertTrue(saved.routines.single().items.isEmpty())
        val restored = GymDomain.restoreEquipment(saved, id)
        assertFalse(restored.equipment.single().archived)
        assertEquals(id, restored.equipment.single().id)
        assertEquals(sessions, restored.sessions)
        assertTrue(restored.routines.single().items.isEmpty())
    }
    @Test fun oldEquipmentJsonDefaultsToUsableAndRemovedMachinesCannotBePlannedOrAdded() {
        val old = Json.decodeFromString<Equipment>("""{"id":"m","gymId":"g","name":"Press","exerciseId":"e","scale":"LB"}""")
        assertFalse(old.archived)
        var s = fixture(); val id = s.equipment.single().id
        s = GymDomain.discardDraft(s)
        s = GymDomain.removeEquipment(s, id)
        assertFalse(WorkoutPlanning.context(s, 30).contains("Chest press"))
        val p = WorkoutProposal("Proposal", "Workout", 10, listOf(PlannedMachine(id, 3, 8)))
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(p, s, 30) }
        val draft = GymDomain.startRoutine(s, s.routines.single().id, "2026-11-24T00:00:00Z")
        assertThrows(IllegalArgumentException::class.java) { GymDomain.addToSession(draft, id, false) }
    }
    @Test fun originalPhotoAssociationSurvivesRemovalAndRemovedMachineCannotReceiveNewLink() {
        var s = GymDomain.discardDraft(fixture()); val id = s.equipment.single().id
        s = PhotoDomain.importPhoto(s, PhotoAsset("p", s.selectedGymId!!, "media-${"a".repeat(64)}.png", "a".repeat(64), "image/png", 20,20,"","2026-11-24T00:00:00Z",false))
        s = PhotoDomain.propose(s,"p",listOf(CandidateSuggestion("Press","Chest press","",PhotoBox(0f,0f,1f,1f)),CandidateSuggestion("Other","Chest press","",PhotoBox(0f,0f,1f,1f))))
        s = PhotoDomain.confirm(s,s.candidates.first().id,"Press","Chest press",LoadScale.LB,id)
        val original = s.regions
        s = GymDomain.removeEquipment(s,id)
        assertEquals(original,s.regions)
        assertEquals(CandidateState.CONFIRMED,s.candidates.first().state)
        val removed = s
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.confirm(removed,removed.candidates.last().id,"Press","Chest press",LoadScale.LB,id) }
    }
}
