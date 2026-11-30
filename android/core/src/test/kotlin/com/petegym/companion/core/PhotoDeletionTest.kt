package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PhotoDeletionTest {
    private fun fixture(): GymState {
        var s=GymDomain.addGym(GymState(),"Gym","Address")
        val p=PhotoAsset("p",s.selectedGymId!!,"media-${"a".repeat(64)}.png","a".repeat(64),"image/png",20,20,"Floor","2026-11-24T00:00:00Z",false)
        s=PhotoDomain.importPhoto(PhotoDomain.importPhoto(s,p),p.copy(id="other"))
        s=PhotoDomain.propose(s,"p",List(3){CandidateSuggestion("Press","Press","",PhotoBox(0f,0f,1f,1f))})
        s=PhotoDomain.confirm(s,s.candidates.first().id,"Press","Press",LoadScale.LB)
        s=PhotoDomain.ignore(s,s.candidates.last().id)
        s=GymDomain.createRoutine(s,"Routine");s=s.copy(draft=s.draft!!.copy(startedAt="2026-11-24T00:00:00Z"))
        s=GymDomain.addToSession(s,s.equipment.single().id,true)
        val item=s.draft!!.items.single();val row=item.sets.first()
        s=GymDomain.updateSet(s,item.id,row.id,"10","8");s=GymDomain.checkSet(s,item.id,row.id,true,"2026-11-24T00:01:00Z")
        return GymDomain.finish(s,"2026-11-24T00:02:00Z")
    }
    @Test fun deleteRemovesOnlyPhotoRecordsAndKeepsEquipmentRoutineAndHistory() {
        val s=fixture();val deleted=PhotoDomain.deletePhoto(s,"p")
        assertEquals(s.equipment,deleted.equipment);assertEquals(s.sessions,deleted.sessions);assertEquals(s.routines,deleted.routines)
        assertTrue(deleted.candidates.isEmpty());assertTrue(deleted.regions.isEmpty())
        assertEquals(listOf("other"),deleted.photos.map{it.id})
        val saved:GymState=Json.decodeFromString(Json.encodeToString(deleted));GymDomain.validate(saved)
        assertEquals(deleted,saved)
    }
    @Test fun sharedOriginalStaysReferencedUntilLastPhotoIsDeleted() {
        val s=fixture();val name=s.photos.first().fileName
        val first=PhotoDomain.deletePhoto(s,"p");assertTrue(first.photos.any{it.fileName==name})
        val last=PhotoDomain.deletePhoto(first,"other");assertTrue(last.photos.isEmpty());assertEquals(s.sessions,last.sessions)
    }
    @Test fun wrongGymOrMissingPhotoCannotBeDeleted() {
        val s=GymDomain.addGym(fixture(),"Other gym","Other address")
        assertThrows(IllegalArgumentException::class.java){PhotoDomain.deletePhoto(s,"p")}
        assertThrows(IllegalArgumentException::class.java){PhotoDomain.deletePhoto(s,"missing")}
    }
    @Test fun deletedPhotoCannotBeSelectedOrRestoredByLateAnalysis() {
        val deleted=PhotoDomain.deletePhoto(fixture(),"p")
        assertNull(PhotoAnalysisQueue.nextQueued(deleted,listOf(PhotoAnalysisJob("p",true)),true))
        val late=PhotoAnalysisJob("p",true,AnalysisPhase.READY,listOf(CandidateSuggestion("Late","Press","",PhotoBox(0f,0f,1f,1f))))
        assertThrows(IllegalArgumentException::class.java){PhotoAnalysisQueue.applySavedResult(deleted,late)}
    }
}
