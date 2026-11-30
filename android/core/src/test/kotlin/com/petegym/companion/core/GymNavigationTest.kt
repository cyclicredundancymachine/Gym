package com.petegym.companion.core

import org.junit.Assert.*
import org.junit.Test

class GymNavigationTest {
    private fun state(): GymState {
        var s = GymDomain.addGym(GymState(), "First gym", "First address")
        s = GymDomain.addEquipment(s, "Machine A", "Press", LoadScale.LB)
        s = GymDomain.addGym(s, "Second gym", "Second address")
        return GymDomain.addEquipment(s, "Machine B", "Row", LoadScale.KG)
    }
    @Test fun navigationChangesOnlySelectionNotTrainingOrHistory() {
        val saved = state()
        val selected = GymNavigation.restore(saved, saved.gyms.first().id)
        assertEquals(saved.gyms.first().id, selected.selectedGymId)
        assertEquals(saved, selected.copy(selectedGymId = saved.selectedGymId))
        GymDomain.validate(selected)
    }
    @Test fun unavailableArchivedOrAbsentPreferenceFallsBackToFolderSelection() {
        val saved = state()
        assertEquals(saved, GymNavigation.restore(saved, null))
        assertEquals(saved, GymNavigation.restore(saved, "missing"))
        val archived = GymDomain.archiveGym(saved, saved.gyms.first().id, true)
        assertEquals(archived, GymNavigation.restore(archived, saved.gyms.first().id))
    }
    @Test fun restoringPreferenceNeverSwitchesAwayFromActiveWorkout() {
        val saved = GymDomain.createRoutine(state(), "Routine")
        assertNotNull(saved.draft)
        assertEquals(saved, GymNavigation.restore(saved, saved.gyms.first().id))
        assertEquals(saved, GymNavigation.restore(saved, saved.selectedGymId))
    }
}
