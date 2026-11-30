package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class WorkoutPlanningTest {
    private val now = "2026-11-23T00:00:00Z"
    private fun state(): GymState = GymDomain.addEquipment(GymDomain.addGym(GymState(), "Here", "Here address"), "Press A", "Press", LoadScale.LEVEL)
    private fun proposal(s: GymState) = WorkoutProposal("A short cycling-support session", "Short strength", 15, listOf(PlannedMachine(s.equipment.first().id, 2, 8)))
    @Test fun discussionDoesNotBecomeAnApplicableWorkout() {
        val s = state(); val p = WorkoutProposal("What feels sore today?", "", 0, emptyList())
        assertEquals(p, WorkoutPlanning.parse(Json.encodeToString(p), s, 20))
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.apply(s, p, 20, false, now) }
        assertNull(s.draft)
    }
    @Test fun rejectsForeignUnknownDuplicateAndUnsupportedEquipment() {
        val s = state(); val p = proposal(s)
        val other = GymDomain.addEquipment(GymDomain.addGym(s, "Other", "Elsewhere"), "Other press", "Press", LoadScale.KG)
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(p, other, 20) }
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(p.copy(items = p.items + p.items), s, 20) }
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(p.copy(items = listOf(p.items[0].copy(equipmentId = "invented"))), s, 20) }
        val cardio = GymDomain.addEquipment(s, "Treadmill", "Treadmill", LoadScale.LEVEL)
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(p.copy(items = listOf(PlannedMachine(cardio.equipment.last().id, 2, 8))), cardio, 20) }
    }
    @Test fun rejectsOverBudgetAndUnboundedOrMalformedTargets() {
        val s = state(); val p = proposal(s)
        for (invalid in listOf(p.copy(estimatedMinutes = 21), p.copy(estimatedMinutes = 0), p.copy(items = listOf(p.items[0].copy(sets = Int.MAX_VALUE))), p.copy(items = listOf(p.items[0].copy(reps = 0)))))
            assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(invalid, s, 20) }
        assertThrows(Exception::class.java) { WorkoutPlanning.parse(Json.encodeToString(p).dropLast(1) + ",\"extraAction\":true}", s, 20) }
    }
    @Test fun todayOnlyKeepsExistingRoutinesAndNeverCreatesCompletedResults() {
        val s = state(); val result = WorkoutPlanning.apply(s, proposal(s), 20, false, now)
        assertTrue(result.routines.single().sessionOnly)
        assertTrue(result.routines.single().items.isEmpty())
        assertEquals(2, result.draft!!.items.single().sets.size)
        assertTrue(result.draft!!.items.single().sets.all { it.completedAt == null && it.load.isEmpty() })
        assertTrue(result.sessions.isEmpty()); assertEquals(s.equipment, result.equipment)
        assertEquals(result, Json.decodeFromString<GymState>(Json.encodeToString(result)))
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.apply(result, proposal(s), 20, true, now) }
    }
    @Test fun explicitSaveCreatesRoutineTargetsWithoutClaimingCompletion() {
        val s = state(); val result = WorkoutPlanning.apply(s, proposal(s), null, true, now)
        assertFalse(result.routines.single().sessionOnly)
        assertEquals(2, result.routines.single().items.single().sets.size)
        assertTrue(result.routines.single().items.single().sets.all { it.completedAt == null })
        assertTrue(result.sessions.isEmpty())
        val legacy = Json.decodeFromString<Routine>("""{"id":"r","name":"Old","gymId":"g"}""")
        assertFalse(legacy.sessionOnly)
    }
    @Test fun loadsComeOnlyFromExactMachineAndCompatibleUnits() {
        val s = state(); var history = WorkoutPlanning.apply(s, proposal(s), 20, false, now)
        val item = history.draft!!.items.single(); val row = item.sets.first()
        history = GymDomain.updateSet(history, item.id, row.id, "4", "8")
        history = GymDomain.checkSet(history, item.id, row.id, true, now)
        history = GymDomain.finish(history, now)
        assertEquals("4", WorkoutPlanning.apply(history, proposal(s), 20, false, now).draft!!.items.single().sets.first().load)
        val changed = GymDomain.updateEquipment(history, s.equipment.single().id, "Press A", "", "", LoadScale.KG)
        assertEquals("", WorkoutPlanning.apply(changed, proposal(s), 20, false, now).draft!!.items.single().sets.first().load)
        val second = GymDomain.addEquipment(history, "Press B", "Press", LoadScale.LEVEL)
        val p = proposal(s).copy(items = listOf(PlannedMachine(second.equipment.last().id, 1, 8)))
        assertEquals("", WorkoutPlanning.apply(second, p, 20, false, now).draft!!.items.single().sets.first().load)
    }
    @Test fun permanentEditsPromoteTodayOnlyPlanWithoutLosingOtherMembership() {
        val s = GymDomain.addEquipment(state(), "Row B", "Row", LoadScale.LB)
        val planned = WorkoutPlanning.apply(s, proposal(s), 20, false, now)
        val updated = GymDomain.addToSession(planned, s.equipment.last().id, true)
        assertFalse(updated.routines.single().sessionOnly)
        assertEquals(2, updated.routines.single().items.size)
        val removed = GymDomain.removeFromSession(planned, planned.draft!!.items.first().id, true)
        assertFalse(removed.routines.single().sessionOnly)
        assertTrue(removed.routines.single().items.isEmpty())
    }
    @Test fun contextExcludesOtherGymsPhotosAndUncheckedPlans() {
        val s = state(); val other = GymDomain.addGym(s, "PRIVATE OTHER GYM", "OTHER ADDRESS")
        val current = GymDomain.selectGym(other, s.selectedGymId!!)
        val context = WorkoutPlanning.context(current, 20)
        assertFalse(context.contains("PRIVATE OTHER GYM")); assertFalse(context.contains("OTHER ADDRESS"))
        assertFalse(context.contains("photos")); assertTrue(context.contains("availableMinutes"))
        assertNotEquals(context, WorkoutPlanning.context(current.copy(dailyCondition = "Sore today"), 20))
        assertNotEquals(context, WorkoutPlanning.context(current, 10))
    }
}
