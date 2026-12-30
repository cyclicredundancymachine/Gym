package com.petegym.companion.core

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EquipmentEditingTest {
    private val start = "2026-11-20T08:00:00Z"
    private val completed = "2026-11-20T08:01:00Z"
    private val finish = "2026-11-20T08:10:00Z"
    private val next = "2026-11-22T08:00:00Z"

    @Test
    fun levelZeroCompletesAndRoundTripsWithoutANewScale() {
        var state = GymDomain.addGym(GymState(), "Gym", "Address")
        state = GymDomain.addEquipment(state, "Mat", "Bodyweight squat", LoadScale.LEVEL)
        val machine = state.equipment.single()
        state = newRoutine(state)
        state = GymDomain.addToSession(state, machine.id, true)
        state = complete(state, machine.id, "0", "12")
        state = GymDomain.finish(state, finish)
        val json = Json { encodeDefaults = true }
        val restored = json.decodeFromString<GymState>(json.encodeToString(state))

        GymDomain.validate(restored)
        assertEquals(state, restored)
        val result = GymDomain.previous(restored, machine.id, machine.exerciseId).single()
        assertEquals("0", result.load)
        assertEquals(LoadScale.LEVEL, result.scale)
        state = GymDomain.startRoutine(restored, restored.routines.single().id, next)
        assertEquals("0", state.draft!!.items.single().sets.first().load)
        assertEquals("12", state.draft!!.items.single().sets.first().reps)
        assertEquals(LoadScale.LEVEL, state.draft!!.items.single().scale)
    }

    @Test
    fun at01At02At07TypoCorrectionsKeepIdentitiesSeparateHistoryAndArchiveRestoration() {
        var state = twoMachineRoutine()
        val gym = state.gyms.single()
        val (first, second) = state.equipment
        state = complete(state, first.id, "40", "12")
        state = complete(state, second.id, "55", "10")
        state = GymDomain.finish(state, finish)
        val original = state
        val history = state.sessions
        val firstResults = GymDomain.previous(state, first.id, first.exerciseId)
        val secondResults = GymDomain.previous(state, second.id, second.exerciseId)

        state = GymDomain.updateGym(state, gym.id, " Correct gym ", " Correct address ", " New gym notes ")
        state = GymDomain.updateEquipment(state, first.id, " Machine 01 ", " New reminder ", " Upper floor ", first.scale)
        state = GymDomain.renameExercise(state, first.exerciseId, " Chest press ")
        assertEquals(gym.id, state.gyms.single().id)
        assertEquals("Correct gym", state.gyms.single().name)
        assertEquals("Correct address", state.gyms.single().address)
        assertEquals("New gym notes", state.gyms.single().notes)
        assertEquals(first.copy(name = "Machine 01", notes = "New reminder", area = "Upper floor"), state.equipment.first())
        assertEquals(second, state.equipment.last())
        assertEquals(first.exerciseId, state.exercises.single().id)
        assertEquals("Chest press", state.exercises.single().name)
        assertEquals(history, state.sessions)
        assertEquals(firstResults, GymDomain.previous(state, first.id, first.exerciseId))
        assertEquals(secondResults, GymDomain.previous(state, second.id, second.exerciseId))
        assertEquals("Gym typoo", original.gyms.single().name)
        assertEquals("Chset press", original.exercises.single().name)

        val correctedEquipment = state.equipment
        state = GymDomain.archiveGym(state, gym.id, true)
        assertTrue(state.gyms.single().archived)
        state = GymDomain.archiveGym(state, gym.id, false)
        assertFalse(state.gyms.single().archived)
        assertEquals(gym.id, state.selectedGymId)
        assertEquals(correctedEquipment, state.equipment)
        assertEquals(history, state.sessions)
        state = GymDomain.startRoutine(state, state.routines.single().id, next)
        assertEquals("Correct gym", state.draft!!.gymName)
        assertEquals(listOf("Chest press", "Chest press"), state.draft!!.items.map { it.exerciseName })
        assertEquals(listOf("Machine 01", second.name), state.draft!!.items.map { it.equipmentName })
        assertEquals(listOf("40", "55"), state.draft!!.items.map { it.sets.first().load })
    }

    @Test
    fun sharedExerciseCorrectionDoesNotMergeExistingExerciseIdentities() {
        var state = GymDomain.addGym(GymState(), "Gym", "Address")
        state = GymDomain.addEquipment(state, "First", "Chset press", LoadScale.LB)
        state = GymDomain.addEquipment(state, "Second", "Chest press", LoadScale.KG)
        val equipment = state.equipment
        val (first, second) = state.exercises

        state = GymDomain.renameExercise(state, first.id, second.name)

        assertNotEquals(first.id, second.id)
        assertEquals(equipment, state.equipment)
        assertEquals(listOf(first.id, second.id), state.exercises.map { it.id })
        assertEquals(listOf("Chest press", "Chest press"), state.exercises.map { it.name })
    }

    @Test
    fun activeWorkoutMetadataEditsPreserveCheckedRowsAndSnapshotButBlockUnitChange() {
        var state = twoMachineRoutine()
        val gym = state.gyms.single()
        val machine = state.equipment.first()
        state = complete(state, machine.id, "42.5", "12")
        val originalDraft = state.draft
        val originalRoutines = state.routines

        state = GymDomain.updateGym(state, gym.id, "Correct gym", "Correct address", "New notes")
        state = GymDomain.updateEquipment(state, machine.id, "Correct machine", "New reminder", "Front", machine.scale)
        state = GymDomain.renameExercise(state, machine.exerciseId, "Correct exercise")

        assertEquals(originalDraft, state.draft)
        assertEquals(originalRoutines, state.routines)
        val correctedState = state
        invalid { GymDomain.updateEquipment(correctedState, machine.id, "Other name", "", "", LoadScale.KG) }
        assertEquals(originalDraft, state.draft)
        state = GymDomain.finish(state, finish)
        assertEquals(originalDraft!!.items, state.sessions.single().plan)
        assertEquals("42.5", state.sessions.single().completed.single().load)
        assertEquals(LoadScale.LB, state.sessions.single().completed.single().scale)
    }

    @Test
    fun unitCorrectionPreservesOriginalTargetUnitsAndDoesNotConvertHistoricalResults() {
        var state = twoMachineRoutine()
        val (machine, other) = state.equipment
        state = complete(state, machine.id, "42.5", "12")
        state = complete(state, other.id, "60", "10")
        state = GymDomain.finish(state, finish)
        // Targets and prior results are separate sources of prefill; both must avoid reusing the old scale.
        state = state.copy(routines = state.routines.map { routine ->
            routine.copy(items = routine.items.map { item ->
                item.copy(sets = item.sets.map { it.copy(load = "45.5", reps = "8") })
            })
        })
        GymDomain.validate(state)
        val original = state
        val originalTargets = state.routines.single().items.first().sets
        val otherItem = state.routines.single().items.last()
        val priorResults = GymDomain.previous(state, machine.id, machine.exerciseId)
        val metadataOnly = GymDomain.updateEquipment(state, machine.id, "Corrected name", "New notes", "Rear", machine.scale)
        assertEquals(state.routines, metadataOnly.routines)

        state = GymDomain.updateEquipment(state, machine.id, machine.name, machine.notes, machine.area, LoadScale.LEVEL)

        assertEquals(machine.copy(scale = LoadScale.LEVEL), state.equipment.first())
        assertEquals(other, state.equipment.last())
        assertEquals(original.sessions, state.sessions)
        assertEquals(priorResults, GymDomain.previous(state, machine.id, machine.exerciseId))
        assertEquals(LoadScale.LB, priorResults.single().scale)
        assertEquals(originalTargets, state.routines.single().items.first().sets)
        assertEquals(LoadScale.LB, state.routines.single().items.first().loadScale)
        assertEquals(otherItem, state.routines.single().items.last())
        assertEquals("45.5", original.routines.single().items.first().sets.first().load)
        state = GymDomain.startRoutine(state, state.routines.single().id, next)
        assertTrue(state.draft!!.items.first().sets.all { it.load.isEmpty() && it.reps == "8" })
        assertEquals(LoadScale.LEVEL, state.draft!!.items.first().scale)
        assertEquals("45.5", state.draft!!.items.last().sets.first().load)
    }

    @Test
    fun unitCorrectionIsAllowedWhenMachineIsAbsentFromCurrentWorkout() {
        var state = twoMachineRoutine()
        val machine = state.equipment.first()
        val firstItem = state.draft!!.items.first()
        state = GymDomain.removeFromSession(state, firstItem.id, false)
        val originalDraft = state.draft

        state = GymDomain.updateEquipment(state, machine.id, machine.name, machine.notes, machine.area, LoadScale.KG)

        assertEquals(originalDraft, state.draft)
        assertEquals(LoadScale.KG, state.equipment.first().scale)
        assertEquals(machine.id, state.routines.single().items.first().equipmentId)
    }

    @Test
    fun editsRejectMissingIdsAndRequiredBlankText() {
        val state = GymDomain.addGym(GymState(), "Gym", "Address").let {
            GymDomain.addEquipment(it, "Machine", "Exercise", LoadScale.LB)
        }
        val gym = state.gyms.single()
        val machine = state.equipment.single()
        invalid { GymDomain.updateGym(state, "missing", "Name", "Address") }
        invalid { GymDomain.updateGym(state, gym.id, " ", "Address") }
        invalid { GymDomain.updateGym(state, gym.id, "Name", " ") }
        invalid { GymDomain.updateEquipment(state, "missing", "Name", "", "", LoadScale.LB) }
        invalid { GymDomain.updateEquipment(state, machine.id, " ", "", "", LoadScale.LB) }
        invalid { GymDomain.renameExercise(state, "missing", "Name") }
        invalid { GymDomain.renameExercise(state, machine.exerciseId, " ") }
    }

    private fun twoMachineRoutine(): GymState {
        var state = GymDomain.addGym(GymState(), "Gym typoo", "Address", "Original gym notes")
        state = GymDomain.addEquipment(state, "Machine typoo", "Chset press", LoadScale.LB, "First reminder", "Rear")
        state = GymDomain.addEquipment(state, "Machine 02", "Chset press", LoadScale.LB, "Second reminder", "Front")
        state = newRoutine(state)
        state = GymDomain.addToSession(state, state.equipment.first().id, true)
        return GymDomain.addToSession(state, state.equipment.last().id, true)
    }

    private fun newRoutine(state: GymState): GymState = GymDomain.createRoutine(state, "Workout").let {
        it.copy(draft = it.draft!!.copy(startedAt = start))
    }

    private fun complete(state: GymState, equipmentId: String, load: String, reps: String): GymState {
        val item = state.draft!!.items.first { it.equipmentId == equipmentId }
        val row = item.sets.first()
        val updated = GymDomain.updateSet(state, item.id, row.id, load, reps)
        return GymDomain.checkSet(updated, item.id, row.id, true, completed)
    }

    private fun invalid(action: () -> Unit) {
        assertThrows(IllegalArgumentException::class.java) { action() }
    }
}
