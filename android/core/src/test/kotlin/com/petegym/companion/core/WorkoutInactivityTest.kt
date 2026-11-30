package com.petegym.companion.core

import org.junit.Assert.*
import org.junit.Test

class WorkoutInactivityTest {
    private fun workout() = GymDomain.createRoutine(GymDomain.addGym(GymState(),"Gym","Address"),"Routine")
    @Test fun fiveMinutesMeansNoEarlyReminderAndRepeatStartsFromActualDelivery() {
        val s=workout(); val clock=WorkoutInactivity.update(null,GymState(),s,5,1000,1)!!
        assertFalse(WorkoutInactivity.due(clock,s.draft!!.id,300999,1))
        assertTrue(WorkoutInactivity.due(clock,s.draft!!.id,301000,1))
        val delayed=WorkoutInactivity.delivered(clock,901000)
        assertEquals(1201000L,delayed.dueElapsed)
        assertFalse(WorkoutInactivity.due(delayed,s.draft!!.id,901001,1))
    }
    @Test fun workoutOrRoutineEditRestartsCountdownButUnrelatedChangesDoNot() {
        val s=workout(); val clock=WorkoutInactivity.update(null,GymState(),s,5,1000,1)!!
        val unrelated=s.copy(dailyCondition="Other metadata")
        assertEquals(clock,WorkoutInactivity.update(clock,s,unrelated,5,10000,1))
        val renamed=GymDomain.renameRoutine(s,s.draft!!.routineId,"Renamed")
        assertEquals(310000L,WorkoutInactivity.update(clock,s,renamed,5,10000,1)!!.dueElapsed)
        val changed=s.copy(draft=s.draft!!.copy(startedAt="2026-11-24T00:00:00Z"))
        assertEquals(320000L,WorkoutInactivity.update(clock,s,changed,5,20000,1)!!.dueElapsed)
    }
    @Test fun disableOrEndStopsRemindersAndIntervalChangeRestartsThem() {
        val s=workout(); val clock=WorkoutInactivity.update(null,GymState(),s,5,1000,1)!!
        assertNull(WorkoutInactivity.update(clock,s,s,0,10000,1))
        assertNull(WorkoutInactivity.update(clock,s,GymDomain.discardDraft(s),5,10000,1))
        assertEquals(610000L,WorkoutInactivity.update(clock,s,s,10,10000,1)!!.dueElapsed)
    }
    @Test fun oldBootAndDifferentWorkoutNeverTriggerStaleReminder() {
        val s=workout(); val clock=WorkoutInactivity.update(null,GymState(),s,5,1000,1)!!
        assertFalse(WorkoutInactivity.due(clock,s.draft!!.id,900000,2))
        assertFalse(WorkoutInactivity.due(clock,"different",900000,1))
        assertEquals(300100L,WorkoutInactivity.update(clock,s,s,5,100,2)!!.dueElapsed)
    }
    @Test fun restWarningAndPauseChangesDoNotResetInactivity() {
        var s=GymDomain.addEquipment(GymDomain.addGym(GymState(),"Gym","Address"),"Press","Movement",LoadScale.LB)
        s=GymDomain.createRoutine(s,"Routine");s=GymDomain.addToSession(s,s.equipment.single().id,false)
        val item=s.draft!!.items.single();val row=item.sets.first()
        s=GymDomain.updateSet(s,item.id,row.id,"10","8")
        val checked=GymDomain.checkSet(s,item.id,row.id,true,s.draft!!.startedAt)
        s=RestTimers.afterCheck(s,checked,item.id,row.id,true,1000,1)
        val clock=WorkoutInactivity.update(null,GymState(),s,5,1000,1)!!
        val warned=s.copy(rest=s.rest!!.copy(warned=true))
        assertEquals(clock,WorkoutInactivity.update(clock,s,warned,5,10000,1))
        val paused=warned.copy(rest=RestTimers.pause(warned.rest!!,11000))
        assertEquals(clock,WorkoutInactivity.update(clock,warned,paused,5,11000,1))
    }
}
