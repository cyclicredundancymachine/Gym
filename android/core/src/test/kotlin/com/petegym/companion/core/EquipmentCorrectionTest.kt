package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class EquipmentCorrectionTest {
    private val time = "2026-12-05T08:00:00Z"
    private fun fixture(): GymState {
        var s = GymDomain.addEquipment(GymDomain.addGym(GymState(), "Fixture", "Synthetic"), "Calf equipment", "Calf Raise (Dumbbell)", LoadScale.LB)
        s = GymDomain.addEquipmentExercise(s, s.equipment.single().id, "Lat Pulldown (Cable)")
        val calf = s.equipment.single()
        s = GymDomain.addEquipment(s, "Actual lat pulldown", "Lat Pulldown (Cable)", LoadScale.LEVEL)
        s = GymDomain.createRoutine(s, "Fixture routine")
        s = s.copy(draft = s.draft!!.copy(startedAt = time))
        s = GymDomain.addToSession(s, calf.id, true)
        return GymDomain.addToSession(s, calf.id, true, s.exercises.first { it.name.startsWith("Lat") }.id)
    }
    private fun checkCalf(s: GymState): GymState {
        val i = s.draft!!.items.first(); val row = i.sets.first()
        return GymDomain.checkSet(GymDomain.updateSet(s, i.id, row.id, "25", "12"), i.id, row.id, true, time)
    }
    @Test fun separateLatFromCheckedCalfWithoutChangingAnyCalfValuesOrFinishedHistory() {
        var s = checkCalf(fixture())
        s = GymDomain.finish(s, time)
        s = GymDomain.startRoutine(s, s.routines.single().id, time)
        s = checkCalf(s)
        val lat = s.draft!!.items.last(); val calf = s.draft.items.first(); val target = s.equipment.last()
        val fixed = GymDomain.correctSessionEquipment(s, lat.id, target.id, true)
        assertEquals(calf, fixed.draft!!.items.first()); assertEquals(s.sessions, fixed.sessions)
        assertEquals(s.equipment.first(), fixed.equipment.first())
        assertEquals(target.id, fixed.draft.items.last().equipmentId)
        assertEquals(LoadScale.LEVEL, fixed.draft.items.last().scale)
        assertEquals(lat.sets, fixed.draft.items.last().sets)
        assertEquals(target.id, fixed.routines.single().items.last().equipmentId)
        assertEquals(LoadScale.LB, fixed.routines.single().items.last().loadScale)
        assertEquals(fixed, Json.decodeFromString<GymState>(Json.encodeToString(fixed)).also(GymDomain::validate))
    }
    @Test fun differentUnitsNeverReinterpretEnteredLoadsAndCheckedRowsCannotMove() {
        var s = fixture(); val item = s.draft!!.items.last(); val row = item.sets.first()
        s = GymDomain.updateSet(s, item.id, row.id, "35", "10")
        val entered = s
        assertThrows(IllegalArgumentException::class.java) { GymDomain.correctSessionEquipment(entered, item.id, s.equipment.last().id, true) }
        assertEquals("35", entered.draft!!.items.last().sets.first().load)
        val target = s.equipment.last(); s = GymDomain.updateEquipment(s, target.id, target.name, "", "", LoadScale.LB)
        val sameUnits = GymDomain.correctSessionEquipment(s, item.id, target.id, true)
        assertEquals(s.draft!!.items.last().sets, sameUnits.draft!!.items.last().sets)
        val checked = GymDomain.checkSet(s, item.id, row.id, true, time)
        assertThrows(IllegalArgumentException::class.java) { GymDomain.correctSessionEquipment(checked, item.id, target.id, true) }
    }
    @Test fun todayOnlyCorrectionPreservesRoutineAndFinishKeepDoesNotDuplicateIds() {
        val s = checkCalf(fixture()); val item = s.draft!!.items.last()
        val fixed = GymDomain.correctSessionEquipment(s, item.id, s.equipment.last().id, false)
        assertEquals(s.routines, fixed.routines)
        assertNotEquals(item.id, fixed.draft!!.items.last().id)
        assertEquals(1, GymDomain.temporaryAdditions(fixed).size)
        val finished = GymDomain.finish(fixed, time, true)
        GymDomain.validate(finished)
        assertEquals(3, finished.routines.single().items.size)
    }
    @Test fun rejectsDuplicatePairArchivedAndOtherGymTargets() {
        var s = fixture(); val lat = s.draft!!.items.last(); val target = s.equipment.last()
        s = GymDomain.addToSession(s, target.id, false)
        val duplicate = s
        assertThrows(IllegalArgumentException::class.java) { GymDomain.correctSessionEquipment(duplicate, lat.id, target.id, false) }
        val archived = fixture().let { it.copy(equipment = it.equipment.mapIndexed { n,m -> if(n==1)m.copy(archived=true) else m }) }
        assertThrows(IllegalArgumentException::class.java) { GymDomain.correctSessionEquipment(archived, archived.draft!!.items.last().id, archived.equipment.last().id, false) }
        val base = fixture(); val extra = Gym("other", "Other", "Elsewhere")
        val foreign = base.copy(gyms = base.gyms + extra, equipment = base.equipment.mapIndexed { n,m -> if(n==1)m.copy(gymId=extra.id) else m })
        assertThrows(IllegalArgumentException::class.java) { GymDomain.correctSessionEquipment(foreign, foreign.draft!!.items.last().id, foreign.equipment.last().id, false) }
    }
    @Test fun registersExactExerciseIdWithoutRenamingOrRemovingOldHistoryMapping() {
        val s = fixture(); val lat = s.draft!!.items.last()
        val added = GymDomain.addEquipment(s, "New pulldown", "Generic movement", LoadScale.LB)
        val fixed = GymDomain.correctSessionEquipment(added, lat.id, added.equipment.last().id, false)
        assertEquals(added.equipment.first(), fixed.equipment.first())
        assertEquals(added.exercises, fixed.exercises)
        assertTrue(lat.exerciseId in fixed.equipment.last().additionalExerciseIds)
    }
}
