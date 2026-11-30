package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class EquipmentNotesTest {
    private val legacy = "Seat at 4\nExercise setup: Triceps pushdown — High pulley and rope\nExercise setup: Seated cable row — Low pulley and row handle\nExercise setup: Cable curl — Low pulley\nVerify handle"
    private fun gym(): GymState {
        var s = GymDomain.addGym(GymState(), "Fixture", "Address")
        s = GymDomain.addEquipment(s, "Cable station", "Seated cable row", LoadScale.LB, legacy)
        return GymDomain.addEquipmentExercise(s, s.equipment.single().id, "Cable curl")
    }

    @Test fun oldDraftDisplaysOnlySelectedSetupWithoutRewritingSavedNotesOrSnapshots() {
        var s = GymDomain.createRoutine(gym(), "Rows")
        s = GymDomain.addToSession(s, s.equipment.single().id, true)
        val item = s.draft!!.items.single().copy(notes = legacy)
        s = s.copy(draft = s.draft!!.copy(items = listOf(item)))
        val before = Json.encodeToString(s)
        val machine = s.equipment.single()
        assertEquals("Seat at 4", EquipmentNotes.personal(machine))
        assertEquals("Low pulley and row handle", EquipmentNotes.workoutSetup(item, machine))
        assertEquals("Low pulley\nVerify handle", EquipmentNotes.setup(machine, s.exercises.last().id, "Cable curl"))
        assertFalse(EquipmentNotes.snapshot(machine, s.exercises.first()).contains("Triceps"))
        assertEquals(before, Json.encodeToString(s))
        assertEquals(legacy, s.equipment.single().notes)
        assertEquals("", EquipmentNotes.workoutSetup(item.copy(notes = "Exercise setup: Triceps pushdown — High pulley and rope"),
            machine.copy(notes = "Exercise setup: Cable curl — Low pulley")))
    }

    @Test fun reminderSurvivesReopenAndNextRoutineWhileCheckedSetsAndHistoryStayUntouched() {
        var s = GymDomain.createRoutine(gym(), "Rows")
        val machine = s.equipment.single().id
        s = GymDomain.addToSession(s, machine, true)
        var item = s.draft!!.items.single(); val row = item.sets.first()
        val start = s.draft!!.startedAt
        s = GymDomain.updateSet(s, item.id, row.id, "35", "10")
        s = GymDomain.checkSet(s, item.id, row.id, true, start)
        val before = s
        val reminder = "Start heavier next time.\n  Try 40 lb.  "
        s = GymDomain.setEquipmentWorkoutNotes(s, machine, reminder)
        assertEquals(before.draft, s.draft); assertEquals(before.rest, s.rest)
        assertEquals(before.routines, s.routines); assertEquals(before.sessions, s.sessions)
        assertEquals(before.equipment.single().notes, s.equipment.single().notes)
        val file = object : AtomicTrainingFile {
            var bytes: ByteArray? = null
            override fun read() = bytes?.copyOf()
            override fun write(bytes: ByteArray) { this.bytes = bytes.copyOf() }
        }
        LiveTrainingStore(file).save(s)
        s = LiveTrainingStore(file).load()!!
        assertEquals(reminder, EquipmentNotes.personal(s.equipment.single()))
        s = GymDomain.finish(s, start)
        val history = s.sessions
        s = GymDomain.startRoutine(s, s.routines.single().id, start)
        item = s.draft!!.items.single()
        assertTrue(item.notes.startsWith(reminder))
        assertEquals("35", item.sets.first().load)
        assertEquals(history, s.sessions)
        assertEquals("Low pulley and row handle", EquipmentNotes.workoutSetup(item, s.equipment.single()))
        s = GymDomain.setEquipmentWorkoutNotes(s, machine, "")
        s = Json.decodeFromString(Json.encodeToString(s))
        assertEquals("", EquipmentNotes.personal(s.equipment.single())) // intentional clearing must not restore legacy text
        assertEquals(history, s.sessions)
    }

    @Test fun structuredSetupsFollowExerciseIdentityAndNewManualAndAiSnapshotsStaySpecific() {
        var s = gym(); val machine = s.equipment.single(); val rowId = machine.exerciseId
        s = s.copy(equipment = listOf(machine.copy(exerciseSetups = mapOf(rowId to "Row-specific setup"))))
        s = GymDomain.renameExercise(s, rowId, "Seated row corrected")
        s = GymDomain.setEquipmentWorkoutNotes(s, machine.id, "Start heavier next time")
        val proposal = WorkoutProposal("Rows", "Rows", 10, listOf(PlannedMachine(machine.id, 2, 8, "Seated row corrected")))
        val ai = WorkoutPlanning.apply(s, proposal, null, false, "2026-11-29T01:00:00Z")
        assertEquals("Row-specific setup", EquipmentNotes.workoutSetup(ai.draft!!.items.single(), ai.equipment.single()))
        assertFalse(ai.draft!!.items.single().notes.contains("Triceps"))
        var manual = GymDomain.createRoutine(s, "Manual")
        manual = GymDomain.addToSession(manual, machine.id, false, s.exercises.last().id)
        assertEquals("Low pulley\nVerify handle", EquipmentNotes.workoutSetup(manual.draft!!.items.single(), manual.equipment.single()))
        assertFalse(manual.draft!!.items.single().notes.contains("Row-specific"))
    }

    @Test fun legacyFilesHaveSafeDefaultsAndNotesRejectOtherGymRemovedAndOversizeWrites() {
        val old = """{"schemaVersion":3,"selectedGymId":"g","gyms":[{"id":"g","name":"Gym","address":"Address"}],"equipment":[{"id":"m","gymId":"g","name":"Machine","exerciseId":"e","scale":"LB","notes":"My note"}],"exercises":[{"id":"e","name":"Row"}]}"""
        var s = Json.decodeFromString<GymState>(old); GymDomain.validate(s)
        assertNull(s.equipment.single().workoutNotes)
        assertTrue(s.equipment.single().exerciseSetups.isEmpty())
        assertEquals("My note", EquipmentNotes.personal(s.equipment.single()))
        assertThrows(IllegalArgumentException::class.java) { GymDomain.setEquipmentWorkoutNotes(s, "m", "x".repeat(4001)) }
        s = GymDomain.removeEquipment(s, "m")
        assertThrows(IllegalArgumentException::class.java) { GymDomain.setEquipmentWorkoutNotes(s, "m", "No") }
        s = GymDomain.restoreEquipment(s, "m")
        s = GymDomain.addGym(s, "Other", "Elsewhere")
        assertThrows(IllegalArgumentException::class.java) { GymDomain.setEquipmentWorkoutNotes(s, "m", "No") }
    }

    @Test fun remindersAreSharedAcrossMovementsOnOneMachineButNotAnotherPhysicalMachine() {
        var s = gym(); val original = s.equipment.single()
        s = GymDomain.addEquipment(s, "Second cable station", "Seated cable row", LoadScale.KG, "Different seat")
        val other = s.equipment.last()
        s = GymDomain.setEquipmentWorkoutNotes(s, original.id, "Start heavier next time")
        s = GymDomain.createRoutine(s, "Mixed movements")
        s = GymDomain.addToSession(s, original.id, false, original.exerciseId)
        s = GymDomain.addToSession(s, original.id, false, original.additionalExerciseIds.single())
        s = GymDomain.addToSession(s, other.id, false)
        assertEquals(listOf("Start heavier next time", "Start heavier next time", "Different seat"),
            s.draft!!.items.map { item -> EquipmentNotes.personal(s.equipment.first { it.id == item.equipmentId }) })
        assertEquals(other, s.equipment.last())
    }
}
