package com.petegym.companion.core

import org.junit.Assert.*
import org.junit.Test

class EquipmentCatalogueTest {
    @Test fun broadCatalogueHasUniqueIdentitiesAndAlphabeticalOrder() {
        val entries = EquipmentCatalogue.entries
        assertTrue("Broad catalogue, not a small demo list", entries.size >= 250)
        assertEquals(entries.size, entries.map { it.id }.distinct().size)
        assertEquals(entries.sortedBy { it.name.lowercase() }, entries)
        assertTrue(EquipmentCatalogue.bodyAreas.containsAll(listOf("Arms", "Back", "Cardio", "Chest", "Core", "Full Body", "Legs", "Olympic", "Other", "Shoulders")))
    }
    @Test fun nameAndBodyAreaSearchCombinesTokensIgnoringPunctuationAndCase() {
        val result = EquipmentCatalogue.search("BENCH barbell")
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.name.contains("Bench", true) && it.category == "Barbell" })
        assertTrue(EquipmentCatalogue.search("back").all { "back" in "${it.name} ${it.bodyArea}".lowercase() })
        assertEquals(EquipmentCatalogue.search("bench barbell"), EquipmentCatalogue.search("bench (barbell)"))
        assertTrue(EquipmentCatalogue.search("no such machine xyz").isEmpty())
    }
    @Test fun filtersUseOrWithinGroupsAndAndBetweenGroupsAndSearch() {
        val result = EquipmentCatalogue.search("press", setOf("Chest", "Shoulders"), setOf("Barbell", "Dumbbell"))
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.bodyArea in setOf("Chest", "Shoulders") && it.category in setOf("Barbell", "Dumbbell") && it.name.contains("press", true) })
        assertEquals(result.reversed(), EquipmentCatalogue.search("press", setOf("Chest", "Shoulders"), setOf("Barbell", "Dumbbell"), true))
        assertTrue(EquipmentCatalogue.search(areas = setOf("Legs"), kinds = setOf("Cardio")).isEmpty())
    }
    @Test fun unsupportedLoggingIsExplicitAndBrowsingNeverCreatesGymEquipment() {
        assertTrue(EquipmentCatalogue.search(kinds = setOf("Cardio", "Duration")).all { it.loggingSupported == it.name.equals("Elliptical", true) })
        assertTrue(EquipmentCatalogue.search(kinds = setOf("Bodyweight")).all { it.suggestedScale == LoadScale.LEVEL })
        val state = GymState()
        EquipmentCatalogue.search("bench")
        assertTrue(state.equipment.isEmpty())
    }
}
