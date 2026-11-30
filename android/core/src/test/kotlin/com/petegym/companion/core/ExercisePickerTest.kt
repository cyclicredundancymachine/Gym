package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ExercisePickerTest {
    private fun gym(): GymState {
        var s = GymDomain.addGym(GymState(), "Fixture gym", "Synthetic address")
        s = GymDomain.addEquipment(s, "Yellow cable station", "Seated cable row", LoadScale.LB)
        s = GymDomain.addEquipmentExercise(s, s.equipment.single().id, "Standing cable curl")
        return GymDomain.createRoutine(s, "Rows")
    }
    private fun find(s: GymState, name: String) = ExercisePicker.choices(s).first { it.name == name }

    @Test fun fullCatalogueAndGymAvailabilityCombineNameBodyAndCategoryFilters() {
        val s = gym(); val all = ExercisePicker.choices(s)
        assertTrue(all.size >= 300)
        val gym = ExercisePicker.search(all, s, "", true)
        assertEquals(setOf("Seated Row (Cable)", "Bicep Curl (Cable)"), gym.map { it.name }.toSet())
        assertEquals(listOf("Seated Row (Cable)"), ExercisePicker.search(all, s, "yellow row", true, setOf("Back"), setOf("Cable")).map { it.name })
        assertTrue(ExercisePicker.search(all, s, "row", true, setOf("Arms")).isEmpty())
        assertEquals(ExercisePicker.search(all, s, "row", false).reversed(), ExercisePicker.search(all, s, "row", false, descending = true))
        assertTrue(find(s, "Squat (Cable)").links.isEmpty()) // owning a cable does not prove its setup supports every movement
        assertEquals(s, Json.decodeFromString<GymState>(Json.encodeToString(s)))
    }

    @Test fun aliasesReuseExactHistoryPairAndTwoPhysicalMachinesRemainSelectable() {
        var s = gym()
        s = GymDomain.addEquipment(s, "Second row", "Seated Row (Cable)", LoadScale.KG)
        val original = s.equipment.first(); val second = s.equipment.last()
        val choice = find(s, "Seated Row (Cable)")
        assertEquals(2, choice.links.size)
        val before = s
        s = ExercisePicker.add(s, choice, original.id, false)
        assertEquals(original.exerciseId, s.draft!!.items.single().exerciseId)
        assertEquals(before.exercises, s.exercises)
        assertEquals(before.equipment, s.equipment)
        assertTrue(s.routines.single().items.isEmpty())
        assertThrows(IllegalArgumentException::class.java) { ExercisePicker.add(s, choice, original.id, false) }
        s = ExercisePicker.add(s, choice, second.id, true)
        assertEquals(listOf(original.id, second.id), s.draft!!.items.map { it.equipmentId })
        assertEquals(second.id, s.routines.single().items.single().equipmentId)
        assertEquals(listOf(LoadScale.LB, LoadScale.KG), s.draft!!.items.map { it.scale })
    }

    @Test fun explicitNewAssociationPreservesMachineAndExistingSetsWithoutAddingEquipment() {
        var s = gym(); val machine = s.equipment.single()
        s = ExercisePicker.add(s, find(s, "Seated Row (Cable)"), machine.id, false)
        val item = s.draft!!.items.single()
        s = GymDomain.updateSet(s, item.id, item.sets.first().id, "45", "12")
        val before = s
        s = ExercisePicker.add(s, find(s, "Squat (Cable)"), machine.id, true)
        assertEquals(1, s.equipment.size)
        assertEquals(machine.copy(additionalExerciseIds = s.equipment.single().additionalExerciseIds), s.equipment.single())
        assertEquals(before.draft!!.items.single(), s.draft!!.items.first())
        assertEquals(before.sessions, s.sessions)
        assertEquals("Legs", s.exercises.last().bodyArea)
        assertEquals("Cable", s.exercises.last().category)
        assertEquals("Squat (Cable)", ExercisePicker.search(ExercisePicker.choices(s), s, "squat", true).single().name)
    }

    @Test fun unknownCustomMovementsStayDiscoverableWithoutGuessingTheirClassification() {
        var s = gym(); val machine = s.equipment.single().id
        s = GymDomain.addEquipmentExercise(s, machine, "My special shoulder machine")
        val custom = ExercisePicker.search(ExercisePicker.choices(s), s, "special", true).single()
        assertEquals(ExercisePicker.UNCLASSIFIED, custom.bodyArea)
        assertEquals(ExercisePicker.UNCLASSIFIED, custom.category)
        assertTrue(ExercisePicker.search(ExercisePicker.choices(s), s, "special", true, setOf("Shoulders")).isEmpty())
        s = GymDomain.addEquipmentExercise(s, machine, custom.name, "Shoulders", "Machine/Other")
        assertEquals("Shoulders", ExercisePicker.search(ExercisePicker.choices(s), s, "special", true, setOf("Shoulders")).single().bodyArea)
        val ambiguous = EquipmentCatalogue.matches("Seated row")
        assertEquals(setOf("Cable", "Machine/Other"), ambiguous.map { it.category }.toSet())
    }

    @Test fun removedAndOtherGymEquipmentCannotLeakIntoAvailabilityOrBeUsed() {
        var s = GymDomain.discardDraft(gym()); val firstGym = s.selectedGymId!!
        val removed = s.equipment.single().id
        s = GymDomain.removeEquipment(s, removed)
        s = GymDomain.addGym(s, "Other gym", "Elsewhere")
        s = GymDomain.addEquipment(s, "Other cable", "Seated cable row", LoadScale.LB)
        val other = s.equipment.last().id
        s = GymDomain.selectGym(s, firstGym)
        s = GymDomain.createRoutine(s, "Empty")
        assertTrue(ExercisePicker.search(ExercisePicker.choices(s), s, "", true).isEmpty())
        val row = find(s, "Seated Row (Cable)")
        assertThrows(IllegalArgumentException::class.java) { ExercisePicker.add(s, row, removed, false) }
        assertThrows(IllegalArgumentException::class.java) { ExercisePicker.add(s, row, other, false) }
        assertThrows(IllegalArgumentException::class.java) { ExercisePicker.add(s, find(s, "Treadmill"), other, false) }
    }
}
