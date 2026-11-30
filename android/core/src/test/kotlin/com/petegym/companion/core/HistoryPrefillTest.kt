package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class HistoryPrefillTest {
    private fun history(): GymState {
        var s=GymDomain.addEquipment(GymDomain.addGym(GymState(),"Gym","Address"),"Press","Movement",LoadScale.LB)
        s=GymDomain.createRoutine(s,"Old routine")
        s=s.copy(draft=s.draft!!.copy(startedAt="2026-11-20T00:00:00Z"))
        s=GymDomain.addToSession(s,s.equipment.single().id,true)
        val item=s.draft!!.items.single();s=GymDomain.addSet(s,item.id)
        for((index,row) in s.draft!!.items.single().sets.withIndex()) {
            s=GymDomain.updateSet(s,item.id,row.id,(10+index).toString(),(8+index).toString())
            s=GymDomain.checkSet(s,item.id,row.id,true,"2026-11-20T00:01:00Z")
        }
        return GymDomain.finish(s,"2026-11-20T00:02:00Z")
    }
    @Test fun addingMachineAndSetRecallsExactPreviousRowsReadyForCheckbox() {
        var s=history();val id=s.equipment.single().id
        s=GymDomain.createRoutine(s,"New routine");s=GymDomain.addToSession(s,id,true)
        var item=s.draft!!.items.single()
        assertEquals(listOf("10","11","12"),item.sets.map{it.load})
        assertEquals(listOf("8","9","10"),item.sets.map{it.reps})
        assertTrue(item.sets.all{it.completedAt==null})
        assertTrue(s.routines.last().items.single().sets.all{it.load.isEmpty()&&it.reps.isEmpty()})
        s=GymDomain.addSet(s,item.id);item=s.draft!!.items.single()
        assertEquals("13",item.sets.last().load);assertEquals("11",item.sets.last().reps)
        s=GymDomain.checkSet(s,item.id,item.sets.first().id,true,s.draft!!.startedAt)
        assertNotNull(s.draft!!.items.single().sets.first().completedAt)
        s=GymDomain.addSet(s,item.id)
        assertTrue(s.draft!!.items.single().sets.last().load.isBlank())
    }
    @Test fun identicalMachineNamesAndDifferentUnitsNeverSupplyWrongDefaults() {
        var s=history();val original=s.equipment.single()
        s=GymDomain.addEquipment(s,original.name,"Movement",LoadScale.LB)
        s=GymDomain.createRoutine(s,"Other machine");s=GymDomain.addToSession(s,s.equipment.last().id,false)
        assertTrue(s.draft!!.items.single().sets.all{it.load.isBlank()&&it.reps.isBlank()})
        s=GymDomain.discardDraft(s)
        s=GymDomain.updateEquipment(s,original.id,original.name,"","",LoadScale.KG)
        s=GymDomain.createRoutine(s,"Changed units");s=GymDomain.addToSession(s,original.id,false)
        assertTrue(s.draft!!.items.single().sets.all{it.load.isBlank()&&it.reps.isBlank()})
    }
    @Test fun currentDraftBackfillPreservesTypedAndCompletedValuesAndSurvivesSave() {
        var s=history();s=GymDomain.createRoutine(s,"Current");s=GymDomain.addToSession(s,s.equipment.single().id,false)
        val item=s.draft!!.items.single();val rows=item.sets
        s=GymDomain.updateSet(s,item.id,rows[0].id,"25","3")
        s=GymDomain.checkSet(s,item.id,rows[0].id,true,s.draft!!.startedAt)
        s=GymDomain.updateSet(s,item.id,rows[1].id,"20","")
        s=GymDomain.updateSet(s,item.id,rows[2].id,"","")
        s=GymDomain.usePreviousValues(s,item.id)
        val saved:GymState=Json.decodeFromString(Json.encodeToString(s));GymDomain.validate(saved)
        val recalled=saved.draft!!.items.single().sets
        assertEquals("25",recalled[0].load);assertEquals("3",recalled[0].reps);assertNotNull(recalled[0].completedAt)
        assertEquals("20",recalled[1].load);assertEquals("9",recalled[1].reps)
        assertEquals("12",recalled[2].load);assertEquals("10",recalled[2].reps)
    }
    @Test fun savedRoutineTargetsRemainExplicitAndOtherValuesRecallHistory() {
        var s=history();val r=s.routines.single()
        s=s.copy(routines=listOf(r.copy(items=r.items.map{it.copy(sets=it.sets.mapIndexed{i,row->if(i==0)row.copy(load="99",reps="4")else row})})))
        s=GymDomain.startRoutine(s,r.id,"2026-11-24T00:00:00Z")
        assertEquals("99",s.draft!!.items.single().sets.first().load)
        assertEquals("4",s.draft!!.items.single().sets.first().reps)
        assertEquals("11",s.draft!!.items.single().sets[1].load)
    }
}
