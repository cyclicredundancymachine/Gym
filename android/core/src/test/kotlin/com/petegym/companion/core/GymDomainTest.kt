package com.petegym.companion.core

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GymDomainTest {
    private val start = "2026-11-20T08:00:00Z"
    private val completed = "2026-11-20T08:01:00Z"
    private val finish = "2026-11-20T08:10:00Z"
    private val next = "2026-11-22T08:00:00Z"
    private val nextCompleted = "2026-11-22T08:01:00Z"
    private val nextFinish = "2026-11-22T08:10:00Z"

    @Test
    fun at01ExactMachineResultsAndScalesSurviveInterveningGym() {
        var state = GymDomain.addGym(GymState(), "Hotel A", "First address")
        val gymA = state.selectedGymId!!
        state = GymDomain.addEquipment(state, "Chest press", "Chest press", LoadScale.LEVEL)
        val machineA = state.equipment.last()
        state = newRoutine(state, "Hotel A workout")
        val routineA = state.draft!!.routineId
        state = GymDomain.addToSession(state, machineA.id, true)
        state = complete(state, machineA.id, "4", "12")
        state = GymDomain.finish(state, finish)

        state = GymDomain.addGym(state, "Hotel B", "Second address")
        state = GymDomain.addEquipment(state, "Chest press", "CHEST PRESS", LoadScale.KG)
        val machineB = state.equipment.last()
        state = newRoutine(state, "Hotel B workout", next)
        state = GymDomain.addToSession(state, machineB.id, true)
        state = complete(state, machineB.id, "25.5", "10", nextCompleted)
        state = GymDomain.finish(state, nextFinish)

        assertEquals(1, state.exercises.size)
        assertEquals("4", previous(state, machineA).single().load)
        assertEquals(LoadScale.LEVEL, previous(state, machineA).single().scale)
        assertEquals(completed, previous(state, machineA).single().completedAt)
        assertEquals("25.5", previous(state, machineB).single().load)
        assertEquals(LoadScale.KG, previous(state, machineB).single().scale)
        state = GymDomain.selectGym(state, gymA)
        state = GymDomain.startRoutine(state, routineA, "2026-11-24T08:00:00Z")
        assertEquals("4", state.draft!!.items.single().sets.first().load)
        assertEquals("12", state.draft!!.items.single().sets.first().reps)
        assertTrue(state.draft!!.items.single().sets.all { it.completedAt == null })
        assertTrue(state.draft!!.items.single().sets.drop(1).all { it.load.isEmpty() && it.reps.isEmpty() })
    }

    @Test
    fun at02IdenticalNamesWithinOneGymNeverMergePhysicalMachines() {
        var state = GymDomain.addGym(GymState(), "Gym", "Address")
        state = GymDomain.addEquipment(state, "Chest press", "Chest press", LoadScale.LB, "Seat reminder A", "Front")
        state = GymDomain.addEquipment(state, "Chest press", "chest press", LoadScale.LB, "Seat reminder B", "Rear")
        val (a, b) = state.equipment
        assertNotEquals(a.id, b.id)
        assertEquals(a.exerciseId, b.exerciseId)
        state = newRoutine(state)
        state = GymDomain.addToSession(state, a.id, true)
        state = GymDomain.addToSession(state, b.id, true)
        state = complete(state, b.id, "60", "10")
        state = complete(state, a.id, "45", "12")
        state = GymDomain.finish(state, finish)
        assertEquals("45", previous(state, a).single().load)
        assertEquals("60", previous(state, b).single().load)
        assertEquals(listOf("Seat reminder A", "Seat reminder B"), state.sessions.single().plan.map { it.notes })
        assertEquals(listOf("Front", "Rear"), state.sessions.single().plan.map { it.area })
    }

    @Test
    fun at03SkippingRetainsRoutineAndOriginalPerformanceDate() {
        var state = twoMachineRoutine()
        val (legPress, plank) = state.equipment
        val routine = state.routines.single()
        state = complete(state, legPress.id, "100", "12")
        state = complete(state, plank.id, "0", "1")
        state = GymDomain.finish(state, finish)
        val oldPlank = previous(state, plank)
        state = GymDomain.startRoutine(state, routine.id, next)
        state = complete(state, legPress.id, "110", "10", nextCompleted)
        state = GymDomain.finish(state, nextFinish)

        assertEquals(routine, state.routines.single())
        assertEquals(oldPlank, previous(state, plank))
        assertEquals(2, state.sessions.last().plan.size)
        assertEquals(1, state.sessions.last().completed.size)
        assertTrue(state.sessions.last().plan.last().sets.all { it.completedAt == null })
        state = GymDomain.startRoutine(state, routine.id, "2026-11-24T08:00:00Z")
        assertEquals(2, state.draft!!.items.size)
        assertEquals("0", state.draft!!.items.last().sets.first().load)
        assertEquals(completed, previous(state, plank).single().completedAt)
    }

    @Test
    fun at04TemporaryAdditionDoesNotAlterSavedMembership() {
        var state = twoMachineRoutine(permanentSecond = false)
        val routine = state.routines.single()
        val second = state.equipment.last()
        assertEquals(2, state.draft!!.items.size)
        assertEquals(1, routine.items.size)
        assertTrue(state.draft!!.items.last().sets.all { it.load.isEmpty() && it.completedAt == null })
        state = complete(state, second.id, "20", "10")
        state = GymDomain.finish(state, finish)
        assertEquals(routine, state.routines.single())
        assertEquals(second.id, state.sessions.single().completed.single().equipmentId)
        state = GymDomain.startRoutine(state, routine.id, next)
        assertEquals(listOf(state.equipment.first().id), state.draft!!.items.map { it.equipmentId })
    }

    @Test
    fun at05PermanentAdditionPersistsEvenWhenSkipped() {
        var state = twoMachineRoutine()
        val second = state.equipment.last()
        state = complete(state, state.equipment.first().id, "50", "10")
        state = GymDomain.finish(state, finish)
        state = GymDomain.startRoutine(state, state.routines.single().id, next)
        assertEquals(2, state.draft!!.items.size)
        assertEquals(second.id, state.draft!!.items.last().equipmentId)
        assertEquals(emptyList<CompletedEntry>(), previous(state, second))
    }

    @Test
    fun at06TemporaryAndPermanentRemovalsKeepLibraryAndHistory() {
        var state = twoMachineRoutine()
        val first = state.equipment.first()
        val second = state.equipment.last()
        val routineId = state.routines.single().id
        state = complete(state, first.id, "60", "12")
        state = GymDomain.finish(state, finish)
        val history = previous(state, first)
        state = GymDomain.startRoutine(state, routineId, next)
        state = GymDomain.removeFromSession(state, state.draft!!.items.first().id, false)
        assertEquals(2, state.routines.single().items.size)
        state = complete(state, second.id, "20", "12", nextCompleted)
        state = GymDomain.finish(state, nextFinish)
        state = GymDomain.startRoutine(state, routineId, "2026-11-24T08:00:00Z")
        state = GymDomain.removeFromSession(state, state.draft!!.items.first().id, true)
        state = GymDomain.discardDraft(state)

        assertEquals(listOf(second.id), state.routines.single().items.map { it.equipmentId })
        assertEquals(2, state.equipment.size)
        assertEquals(2, state.exercises.size)
        assertEquals(history, previous(state, first))
        state = GymDomain.startRoutine(state, routineId, "2026-11-25T08:00:00Z")
        assertEquals(listOf(second.id), state.draft!!.items.map { it.equipmentId })
    }

    @Test
    fun at07ArchiveRestorePreservesStableIdsSnapshotsAndHistory() {
        var state = twoMachineRoutine()
        val gymId = state.selectedGymId!!
        val machine = state.equipment.first()
        state = complete(state, machine.id, "60", "12")
        state = GymDomain.finish(state, finish)
        val originalEquipment = state.equipment
        val originalSessions = state.sessions
        state = GymDomain.addGym(state, "Other gym", "Other address")
        val otherId = state.selectedGymId!!
        state = GymDomain.selectGym(state, gymId)
        state = GymDomain.archiveGym(state, gymId, true)
        assertEquals(otherId, state.selectedGymId)
        invalid { GymDomain.selectGym(state, gymId) }
        invalid { GymDomain.startRoutine(state, state.routines.single().id, next) }
        assertEquals(originalSessions, state.sessions)
        assertEquals(originalEquipment, state.equipment)
        assertEquals("60", previous(state, machine).single().load)
        state = GymDomain.archiveGym(state, gymId, false)
        state = GymDomain.selectGym(state, gymId)
        assertEquals(originalEquipment, state.equipment)
        assertEquals(originalSessions, state.sessions)
        assertFalse(state.gyms.first { it.id == gymId }.archived)
    }

    @Test
    fun at18OnlyCheckedRowsAreCompletedAndPlanRetainsSkippedRows() {
        var state = twoMachineRoutine()
        val machine = state.equipment.first()
        val original = state
        state = complete(state, machine.id, "12.5", "10", rowIndex = 1)
        state = complete(state, machine.id, "10", "12")
        val originalDraft = state.draft!!
        state = GymDomain.finish(state, finish)

        assertNull(state.draft)
        val saved = state.sessions.single()
        assertEquals(listOf("10", "12.5"), saved.completed.map { it.load })
        assertEquals(2, saved.plan.size)
        assertEquals(3, saved.plan.first().sets.size)
        assertEquals(originalDraft.items, saved.plan)
        assertTrue(saved.plan.first().sets.last().completedAt == null)
        assertTrue(saved.plan.last().sets.all { it.completedAt == null })
        assertTrue(original.draft!!.items.flatMap { it.sets }.all { it.completedAt == null })
        assertTrue(original.sessions.isEmpty())
    }

    @Test
    fun checkedRowsRequireUncheckBeforeEditingOrRemovingAndRecheckGetsNewTime() {
        var state = twoMachineRoutine()
        val machine = state.equipment.first()
        state = complete(state, machine.id, "40", "10")
        val item = state.draft!!.items.first()
        val set = item.sets.first()
        invalid { GymDomain.updateSet(state, item.id, set.id, "50", "10") }
        invalid { GymDomain.removeSet(state, item.id, set.id) }
        invalid { GymDomain.removeFromSession(state, item.id, true) }
        state = GymDomain.checkSet(state, item.id, set.id, true, "2026-11-20T08:02:00Z")
        assertEquals(completed, state.draft!!.items.first().sets.first().completedAt)
        state = GymDomain.checkSet(state, item.id, set.id, false, completed)
        state = GymDomain.updateSet(state, item.id, set.id, "50.25", "11")
        state = GymDomain.checkSet(state, item.id, set.id, true, "2026-11-20T08:02:00Z")
        assertEquals("50.25", state.draft!!.items.first().sets.first().load)
        assertEquals("2026-11-20T08:02:00Z", state.draft!!.items.first().sets.first().completedAt)
    }

    @Test
    fun uncheckedFinishRejectsAndExplicitDiscardPreservesSavedRoutine() {
        var state = twoMachineRoutine()
        val originalRoutine = state.routines.single()
        val item = state.draft!!.items.first()
        state = GymDomain.updateSet(state, item.id, item.sets.first().id, "50", "12")
        invalid { GymDomain.finish(state, finish) }
        assertTrue(state.sessions.isEmpty())
        assertEquals("50", state.draft!!.items.first().sets.first().load)
        state = GymDomain.discardDraft(state)
        assertNull(state.draft)
        assertEquals(originalRoutine, state.routines.single())
        assertTrue(state.sessions.isEmpty())
    }

    @Test
    fun activeDraftCannotBeReplacedByGymSwitchNewRoutineOrArchive() {
        var state = GymDomain.addGym(GymState(), "Other", "Address")
        val otherId = state.selectedGymId!!
        state = GymDomain.addGym(state, "Selected", "Address")
        state = newRoutine(state)
        invalid { GymDomain.selectGym(state, otherId) }
        invalid { GymDomain.addGym(state, "Third", "Address") }
        invalid { GymDomain.createRoutine(state, "Replacement") }
        invalid { GymDomain.startRoutine(state, state.routines.single().id, next) }
        invalid { GymDomain.archiveGym(state, state.selectedGymId!!, true) }
        assertEquals(state, GymDomain.selectGym(state, state.selectedGymId!!))
    }

    @Test
    fun restoringOnlyGymReusesItAndRecoversActiveSelection() {
        var state = GymDomain.addGym(GymState(), "Gym", "Address")
        val gym = state.gyms.single()
        state = GymDomain.archiveGym(state, gym.id, true)
        assertNull(state.selectedGymId)
        state = GymDomain.archiveGym(state, gym.id, false)
        assertEquals(gym.id, state.selectedGymId)
        assertEquals(listOf(gym), state.gyms)
    }

    @Test
    fun jsonRoundTripPreservesDraftAndFinishedSnapshotsAndRejectsCorruptReferences() {
        var state = twoMachineRoutine()
        state = complete(state, state.equipment.first().id, "42.5", "12")
        state = GymDomain.finish(state, finish)
        state = GymDomain.startRoutine(state, state.routines.single().id, next)
        val item = state.draft!!.items.last()
        state = GymDomain.updateSet(state, item.id, item.sets.first().id, "20", "10")
        val json = Json { encodeDefaults = true }
        val restored = json.decodeFromString<GymState>(json.encodeToString(state))
        GymDomain.validate(restored)
        assertEquals(state, restored)
        val badRef = restored.copy(equipment = restored.equipment.map { it.copy(gymId = "missing-gym") })
        invalid { GymDomain.validate(json.decodeFromString<GymState>(json.encodeToString(badRef))) }
        val badCompleted = restored.copy(sessions = restored.sessions.map { session ->
            session.copy(completed = session.completed.map { it.copy(scale = LoadScale.LEVEL) })
        })
        invalid { GymDomain.validate(badCompleted) }
        invalid { GymDomain.validate(restored.copy(schemaVersion = 4)) }
        invalid { GymDomain.validate(restored.copy(gyms = restored.gyms + restored.gyms.first())) }
    }

    @Test
    fun snapshotNamesUnitsAndNotesSurviveLaterEquipmentChanges() {
        var state = twoMachineRoutine()
        val machine = state.equipment.first()
        state = complete(state, machine.id, "40", "12")
        state = GymDomain.finish(state, finish)
        val original = state.sessions.single()
        state = state.copy(
            gyms = state.gyms.map { it.copy(name = "Renamed gym") },
            equipment = state.equipment.map { it.copy(name = "Renamed machine", scale = LoadScale.KG, notes = "New note") },
            exercises = state.exercises.map { it.copy(name = "Renamed exercise") },
        )
        GymDomain.validate(state)
        assertEquals(original, state.sessions.single())
        assertEquals(LoadScale.LB, previous(state, machine).single().scale)
        assertEquals("Leg press", previous(state, machine).single().exerciseName)
        state = GymDomain.startRoutine(state, state.routines.single().id, next)
        assertTrue(state.draft!!.items.first().sets.all { it.load.isBlank() })
        assertEquals(LoadScale.KG, state.draft!!.items.first().scale)
    }

    @Test
    fun numericAndTimestampValidationPreventsInvalidCompletedData() {
        val state = twoMachineRoutine()
        val item = state.draft!!.items.first()
        val row = item.sets.first()
        invalid { GymDomain.updateSet(state, item.id, row.id, "-1", "10") }
        invalid { GymDomain.updateSet(state, item.id, row.id, "NaN", "10") }
        invalid { GymDomain.updateSet(state, item.id, row.id, "Infinity", "10") }
        invalid { GymDomain.updateSet(state, item.id, row.id, "10", "1.5") }
        invalid { GymDomain.updateSet(state, item.id, row.id, "10", "0") }
        invalid { GymDomain.checkSet(state, item.id, row.id, true, completed) }
        val ready = GymDomain.updateSet(state, item.id, row.id, "10.25", "12")
        invalid { GymDomain.checkSet(ready, item.id, row.id, true, "not-a-time") }
        invalid { GymDomain.checkSet(ready, item.id, row.id, true, "2026-11-19T08:00:00Z") }
        val checked = GymDomain.checkSet(ready, item.id, row.id, true, completed)
        invalid { GymDomain.finish(checked, start) }
        val level = state.copy(
            equipment = state.equipment.map { it.copy(scale = LoadScale.LEVEL) },
            draft = state.draft!!.copy(items = state.draft!!.items.map { it.copy(scale = LoadScale.LEVEL) }),
        )
        invalid { GymDomain.updateSet(level, item.id, row.id, "4.5", "12") }
        GymDomain.updateSet(level, item.id, row.id, "4", "12")
    }

    @Test
    fun addRemoveSetsAndReAddingTemporarilyRemovedMachineDoNotDuplicateMembership() {
        var state = twoMachineRoutine()
        val first = state.draft!!.items.first()
        state = GymDomain.addSet(state, first.id)
        assertEquals(4, state.draft!!.items.first().sets.size)
        state = GymDomain.removeSet(state, first.id, state.draft!!.items.first().sets.last().id)
        assertEquals(3, state.draft!!.items.first().sets.size)
        state = GymDomain.removeFromSession(state, first.id, false)
        state = GymDomain.addToSession(state, first.equipmentId, true)
        assertEquals(2, state.routines.single().items.size)
        assertEquals(first.id, state.draft!!.items.last().id)
        invalid { GymDomain.addToSession(state, first.equipmentId, false) }
        assertEquals(3, state.routines.single().items.first().sets.size)
    }

    @Test
    fun at26UnlimitedRoutinesAndRenamePreserveIdentity() {
        var state = GymDomain.addGym(GymState(), "Gym", "Address")
        repeat(4) { index ->
            state = GymDomain.createRoutine(state, "Routine $index")
            state = GymDomain.discardDraft(state)
        }
        val id = state.routines[1].id
        state = GymDomain.renameRoutine(state, id, " New name ")
        assertEquals(4, state.routines.size)
        assertEquals("New name", state.routines.first { it.id == id }.name)
        state = GymDomain.startRoutine(state, id, start)
        assertEquals(id, state.draft!!.routineId)
    }

    private fun twoMachineRoutine(permanentSecond: Boolean = true): GymState {
        var state = GymDomain.addGym(GymState(), "Gym", "Address")
        state = GymDomain.addEquipment(state, "Leg press 01", "Leg press", LoadScale.LB, "Reminder", "Rear")
        state = GymDomain.addEquipment(state, "Plank station", "Plank", LoadScale.LB)
        state = newRoutine(state)
        state = GymDomain.addToSession(state, state.equipment.first().id, true)
        return GymDomain.addToSession(state, state.equipment.last().id, permanentSecond)
    }

    private fun newRoutine(state: GymState, name: String = "Workout", at: String = start): GymState =
        GymDomain.createRoutine(state, name).let { it.copy(draft = it.draft!!.copy(startedAt = at)) }

    private fun complete(
        state: GymState,
        equipmentId: String,
        load: String,
        reps: String,
        at: String = completed,
        rowIndex: Int = 0,
    ): GymState {
        val item = state.draft!!.items.first { it.equipmentId == equipmentId }
        val row = item.sets[rowIndex]
        val updated = GymDomain.updateSet(state, item.id, row.id, load, reps)
        return GymDomain.checkSet(updated, item.id, row.id, true, at)
    }

    private fun previous(state: GymState, machine: Equipment) = GymDomain.previous(state, machine.id, machine.exerciseId)
    private fun invalid(action: () -> Unit) { assertThrows(IllegalArgumentException::class.java) { action() } }
}
