package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class WorkoutQuestionsTest {
    private fun fixture(): GymState {
        var s = GymDomain.addGym(GymState(), "Other gym", "Private other address")
        s = GymDomain.addEquipment(s, "Other gym squat machine", "Hack Squat", LoadScale.LB)
        s = GymDomain.addGym(s, "Here", "Here address")
        s = GymDomain.addEquipment(s, "Recorded hack squat", "Hack Squat", LoadScale.LB)
        s = GymDomain.addEquipment(s, "Recorded treadmill", "Treadmill", LoadScale.LEVEL)
        s = GymDomain.addEquipment(s, "Removed Smith machine", "Squat (Smith Machine)", LoadScale.LB)
        s = GymDomain.removeEquipment(s, s.equipment.last().id)
        s = GymDomain.createRoutine(s, "Leg day")
        return GymDomain.addToSession(s, s.equipment.first { it.name == "Recorded hack squat" }.id, true)
    }

    @Test fun questionsUseRecordedGymInventoryAndActiveExerciseWithoutLeakingOtherGyms() {
        val s = fixture(); val before = Json.encodeToString(s)
        val context = WorkoutQuestions.context(s, null)
        assertTrue(context.contains("Recorded hack squat"))
        assertTrue(context.contains("Recorded treadmill")) // discussion does not imply cardio logging
        assertTrue(context.contains("Leg day"))
        assertTrue(context.contains("Confirmed saved records only"))
        assertFalse(context.contains("Other gym squat machine"))
        assertFalse(context.contains("Private other address"))
        assertFalse(context.contains("Removed Smith machine"))
        assertFalse(context.contains("photos"))
        assertEquals(before, Json.encodeToString(s))
    }

    @Test fun ongoingSetEntryDoesNotInvalidateInventoryAnswerAndNoDraftIsMutatedByParsing() {
        var s = fixture(); val context = WorkoutQuestions.context(s, null)
        val item = s.draft!!.items.single(); val row = item.sets.first()
        s = GymDomain.updateSet(s, item.id, row.id, "40", "8")
        s = GymDomain.checkSet(s, item.id, row.id, true, s.draft!!.startedAt)
        assertEquals(context, WorkoutQuestions.context(s, null))
        val before = Json.encodeToString(s)
        val answer = WorkoutProposal("Recorded hack squat is listed. Verify its setup before using it.", "", 0, emptyList())
        assertEquals(answer, WorkoutQuestions.parse(Json.encodeToString(answer), s, null))
        assertEquals(before, Json.encodeToString(s))
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.apply(s, answer, null, false, s.draft!!.startedAt) }
        val changed = GymDomain.setEquipmentWorkoutNotes(s, item.equipmentId, "Check seat setting")
        assertNotEquals(context, WorkoutQuestions.context(changed, null))
    }

    @Test fun validButExecutableModelProposalIsRejectedForQuestions() {
        val s = fixture(); val before = Json.encodeToString(s)
        val proposal = WorkoutProposal("Use the hack squat", "Legs", 10,
            listOf(PlannedMachine(s.draft!!.items.single().equipmentId, 2, 8, "Hack Squat")))
        WorkoutPlanning.validate(proposal, s, null)
        assertThrows(IllegalArgumentException::class.java) { WorkoutQuestions.parse(Json.encodeToString(proposal), s, null) }
        assertEquals(before, Json.encodeToString(s))
    }

    @Test fun activeWorkoutPromptRequiresAnswerOnlyAndDistinguishesMissingRecordsFromMissingEquipment() {
        val s = fixture()
        val request = "Is there a squat machine here, without barbells or dumbbells?"
        val prompt = WorkoutPlanning.prompt(WorkoutQuestions.context(s, null), request,
            listOf(PlanningTurn("Make a workout", "Earlier proposal")), discussionOnly = true)
        assertTrue(prompt.contains("Return empty items and estimatedMinutes=0"))
        assertTrue(prompt.contains("do not claim the gym has none"))
        assertTrue(prompt.contains("setup or attachment requirements that still need verification"))
        assertTrue(prompt.contains(request))
        assertFalse(WorkoutPlanning.prompt(WorkoutPlanning.context(s, null), request, emptyList()).contains("QUESTION AND ANSWER during an active workout"))
    }
}
