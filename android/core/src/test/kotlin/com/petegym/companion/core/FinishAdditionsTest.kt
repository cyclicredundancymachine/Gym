package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class FinishAdditionsTest {
    private fun fixture(permanent: Boolean = false): GymState {
        var s=GymDomain.addEquipment(GymDomain.addGym(GymState(),"Gym","Address"),"New press","Press",LoadScale.LB)
        s=GymDomain.createRoutine(s,"Routine");s=s.copy(draft=s.draft!!.copy(startedAt="2026-11-24T00:00:00Z"))
        s=GymDomain.addToSession(s,s.equipment.single().id,permanent)
        val item=s.draft!!.items.single();val row=item.sets.first()
        s=GymDomain.updateSet(s,item.id,row.id,"10","8")
        return GymDomain.checkSet(s,item.id,row.id,true,"2026-11-24T00:01:00Z")
    }
    @Test fun yesKeepsAdditionAndNoKeepsRoutineUnchangedWithIdenticalHistory() {
        val s=fixture();assertEquals(1,GymDomain.temporaryAdditions(s).size)
        val yes=GymDomain.finish(s,"2026-11-24T00:02:00Z",true)
        val no=GymDomain.finish(s,"2026-11-24T00:02:00Z",false)
        assertNull(yes.draft);assertNull(no.draft)
        assertEquals(1,yes.routines.single().items.size);assertTrue(no.routines.single().items.isEmpty())
        assertEquals(yes.sessions,no.sessions)
        assertTrue(yes.routines.single().items.single().sets.all { it.completedAt==null })
        val loaded:GymState=Json.decodeFromString(Json.encodeToString(yes));GymDomain.validate(loaded)
    }
    @Test fun permanentOrRemovedAdditionsAreNotOfferedAgain() {
        assertTrue(GymDomain.temporaryAdditions(fixture(true)).isEmpty())
        var s=fixture();val item=s.draft!!.items.single();val row=item.sets.first()
        s=GymDomain.checkSet(s,item.id,row.id,false,"2026-11-24T00:01:00Z")
        s=GymDomain.removeFromSession(s,item.id,false)
        assertTrue(GymDomain.temporaryAdditions(s).isEmpty());assertTrue(s.draft!!.addedEquipmentIds.isEmpty())
    }
    @Test fun oneOffBasePlanDoesNotCountAsManualAdditionsButManualAddCanSaveWholeRoutine() {
        var s=fixture();s=s.copy(routines=s.routines.map{it.copy(sessionOnly=true)},draft=s.draft!!.copy(addedEquipmentIds=emptyList(),addedSessionItemIds=emptyList()))
        assertTrue(GymDomain.temporaryAdditions(s).isEmpty())
        s=GymDomain.addEquipment(s,"New row","Row",LoadScale.LB);s=GymDomain.addToSession(s,s.equipment.last().id,false)
        assertEquals(listOf("New row"),GymDomain.temporaryAdditions(s).map{it.equipmentName})
        val kept=GymDomain.finish(s,"2026-11-24T00:02:00Z",true)
        assertFalse(kept.routines.single().sessionOnly);assertEquals(2,kept.routines.single().items.size)
    }
    @Test fun oldDraftWithoutTrackingStillFindsUnsavedAdditionsInSavedRoutine() {
        val s=fixture().let { it.copy(draft=it.draft!!.copy(addedEquipmentIds=emptyList())) }
        assertEquals(1,GymDomain.temporaryAdditions(s).size)
    }
}
