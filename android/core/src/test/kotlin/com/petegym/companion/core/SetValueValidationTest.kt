package com.petegym.companion.core

import org.junit.Assert.*
import org.junit.Test

class SetValueValidationTest {
    @Test fun zeroLoadIsValidForEveryScaleButZeroRepsAreRejectedWithoutChangingTheWorkout() {
        LoadScale.entries.forEach { scale ->
            var s = GymDomain.addEquipment(GymDomain.addGym(GymState(), "Fixture", "Address"), "Machine", "Movement", scale)
            s = GymDomain.createRoutine(s, "Routine")
            s = GymDomain.addToSession(s, s.equipment.single().id, true)
            val item = s.draft!!.items.single(); val row = item.sets.first()
            s = GymDomain.updateSet(s, item.id, row.id, "0", "8")
            val before = s
            assertNull(SetValueValidation.loadError("0", scale, required = true))
            assertEquals("Whole reps, 1 or more.", SetValueValidation.repsError("0", required = true))
            val failure = assertThrows(IllegalArgumentException::class.java) { GymDomain.updateSet(s, item.id, row.id, "0", "0") }
            assertEquals("Whole reps, 1 or more.", failure.message)
            assertEquals(before, s)
            s = GymDomain.checkSet(s, item.id, row.id, true, s.draft!!.startedAt)
            assertEquals("0", s.draft!!.items.single().sets.first().load)
            assertEquals("8", s.draft!!.items.single().sets.first().reps)
            assertEquals(before.routines, s.routines)
        }
    }

    @Test fun decimalWeightsAreAllowedButMachineLevelsAndRepsMustBeWholeNumbers() {
        listOf(LoadScale.LB, LoadScale.KG).forEach { scale ->
            assertNull(SetValueValidation.loadError("0.5", scale))
            assertNull(SetValueValidation.loadError(".5", scale))
            assertNotNull(SetValueValidation.loadError("-1", scale))
        }
        assertEquals("Whole level, 0 or more.", SetValueValidation.loadError("0.5", LoadScale.LEVEL))
        listOf("0", "0.5", "-1", "1e2", "eight").forEach { assertNotNull(SetValueValidation.repsError(it)) }
        assertNull(SetValueValidation.repsError("1"))
    }

    @Test fun blankFieldsRemainEditableButNeedSpecificFieldFeedbackBeforeCompleting() {
        assertNull(SetValueValidation.loadError("", LoadScale.LEVEL))
        assertNull(SetValueValidation.repsError(""))
        assertEquals("Enter a level.", SetValueValidation.loadError("", LoadScale.LEVEL, required = true))
        assertEquals("Enter a load.", SetValueValidation.loadError("", LoadScale.LB, required = true))
        assertEquals("Enter reps.", SetValueValidation.repsError("", required = true))
    }
}
