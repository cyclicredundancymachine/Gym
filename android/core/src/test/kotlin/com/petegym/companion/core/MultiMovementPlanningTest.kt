package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class MultiMovementPlanningTest {
    private val start = "2026-11-25T00:00:00Z"
    private val finish = "2026-11-25T00:02:00Z"
    private fun gym() = GymDomain.addEquipment(GymDomain.addGym(GymState(),"Pump","Fixture"),"Cable station","Cable exercises",LoadScale.LB)
    private fun plan(s:GymState) = WorkoutProposal("Three listed movements, two sets each","Cable legs",25,
        listOf("Cable squat","Cable pull-through","Standing cable leg curl").map { PlannedMachine(s.equipment.single().id,2,10,it) })

    @Test fun oneMachineThreeMovementsSurviveApprovalReloadFinishAndRecall() {
        val before=gym(); val p=plan(before)
        val parsed=WorkoutPlanning.parse(Json.encodeToString(p),before,45)
        var s=WorkoutPlanning.apply(before,parsed,45,true,start)
        assertEquals(1,s.equipment.size);assertEquals(before.equipment.single().id,s.equipment.single().id)
        assertEquals(p.items.map { it.exerciseName },s.draft!!.items.map { it.exerciseName })
        assertEquals(listOf(2,2,2),s.draft!!.items.map { it.sets.size })
        assertEquals(3,s.routines.single().items.size)
        s=Json.decodeFromString<GymState>(Json.encodeToString(s));GymDomain.validate(s)
        s.draft!!.items.forEachIndexed { i,item -> item.sets.forEach { row ->
            s=GymDomain.updateSet(s,item.id,row.id,((i+1)*10).toString(),"10")
            s=GymDomain.checkSet(s,item.id,row.id,true,finish)
        } }
        s=GymDomain.finish(s,finish)
        val history=s.sessions.single()
        s=GymDomain.startRoutine(s,s.routines.single().id,"2026-11-25T01:00:00Z")
        assertEquals(listOf("10","20","30"),s.draft!!.items.map { it.sets.first().load })
        assertEquals(history,s.sessions.single())
        assertTrue(s.draft!!.items.flatMap { it.sets }.all { it.completedAt==null })
    }
    @Test fun oldSchemaMigrationPreservesAllExistingRecords() {
        var old=gym().copy(schemaVersion=2)
        val hash="a".repeat(64)
        old=PhotoDomain.importPhoto(old,PhotoAsset("original",old.selectedGymId!!,"media-$hash.jpg",hash,"image/jpeg",100,100,"First floor",start,false))
        old=PhotoDomain.propose(old,"original",listOf(CandidateSuggestion("Cable station","Cable exercises","",PhotoBox(0f,0f,1f,1f))))
        old=PhotoDomain.confirm(old,old.candidates.single().id,"Cable station","Cable exercises",LoadScale.LB,old.equipment.single().id)
        old=GymDomain.createRoutine(old,"Old routine")
        old=GymDomain.addToSession(old,old.equipment.single().id,true)
        val item=old.draft!!.items.single();val row=item.sets.first()
        old=GymDomain.updateSet(old,item.id,row.id,"12","8")
        // createRoutine uses the current instant, so keep the completion within that workout.
        val now=old.draft!!.startedAt
        old=GymDomain.checkSet(old,item.id,row.id,true,now);old=GymDomain.finish(old,now)
        val migrated=GymDomain.migrate(Json.decodeFromString<GymState>(Json.encodeToString(old)))
        assertEquals(old.copy(schemaVersion=3),migrated)
        val applied=WorkoutPlanning.apply(migrated,plan(migrated),45,false,"2026-11-26T00:00:00Z")
        assertEquals(old.sessions,applied.sessions);assertEquals(old.routines,applied.routines.take(old.routines.size))
        assertEquals(old.equipment.single().exerciseId,applied.equipment.single().exerciseId)
        assertEquals(old.photos,applied.photos);assertEquals(old.candidates,applied.candidates);assertEquals(old.regions,applied.regions)
    }
    @Test fun rejectGenericMissingAndDuplicateMovementPlans() {
        val s=gym();val p=plan(s)
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(p.copy(items=listOf(p.items.first().copy(exerciseName="Cable exercises"))),s,45) }
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.parse(Json.encodeToString(p.copy(items=listOf(p.items.first().copy(exerciseName="")))),s,45) }
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(p.copy(items=listOf(p.items.first(),p.items.first().copy(exerciseName=" cable SQUAT "))),s,45) }
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(p.copy(items=listOf(p.items.first().copy(exerciseName="Treadmill"))),s,45) }
        assertEquals(s,gymStateRoundTrip(s))
    }
    private fun gymStateRoundTrip(s:GymState)=Json.decodeFromString<GymState>(Json.encodeToString(s))
    @Test fun finishKeepsNewMovementOnAlreadySavedMachine() {
        var s=gym();val machine=s.equipment.single().id
        s=GymDomain.createRoutine(s,"Existing")
        s=GymDomain.addToSession(s,machine,true)
        s=GymDomain.addEquipmentExercise(s,machine,"Cable squat")
        val movement=s.exercises.first { it.name=="Cable squat" }.id
        s=GymDomain.addToSession(s,machine,false,movement)
        assertEquals(1,GymDomain.temporaryAdditions(s).size)
        val added=s.draft!!.items.last();val row=added.sets.first();val now=s.draft!!.startedAt
        s=GymDomain.updateSet(s,added.id,row.id,"10","10");s=GymDomain.checkSet(s,added.id,row.id,true,now)
        s=GymDomain.finish(s,now,true)
        assertEquals(2,s.routines.single().items.size)
        assertEquals(1,s.equipment.size)
    }
    @Test fun addingMovementToOneOffDoesNotMisclassifyItsOtherExercisesAsAdditions() {
        val before=gym()
        var s=WorkoutPlanning.apply(before,plan(before),45,false,start)
        val machine=s.equipment.single().id
        s=GymDomain.addEquipmentExercise(s,machine,"Cable calf raise")
        val movement=s.exercises.first { it.name=="Cable calf raise" }.id
        s=GymDomain.addToSession(s,machine,false,movement)
        assertEquals(listOf("Cable calf raise"),GymDomain.temporaryAdditions(s).map { it.exerciseName })
        val item=s.draft!!.items.last()
        s=GymDomain.removeFromSession(s,item.id,false)
        assertTrue(GymDomain.temporaryAdditions(s).isEmpty())
        assertEquals(3,s.draft!!.items.size)
    }
}
