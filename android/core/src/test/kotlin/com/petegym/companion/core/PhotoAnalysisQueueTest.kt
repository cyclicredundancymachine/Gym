package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PhotoAnalysisQueueTest {
    private fun photo(state: GymState, id: String): GymState = PhotoDomain.importPhoto(state,
        PhotoAsset(id, state.selectedGymId!!, "media-${"a".repeat(64)}.png", "a".repeat(64), "image/png", 20, 20, "", "2026-11-24T00:00:00Z", false))

    @Test fun manualModeKeepsAutomaticJobsPausedButAllowsExplicitRequests() {
        val state = photo(photo(GymDomain.addGym(GymState(), "Gym", "Synthetic address"), "a"), "b")
        val jobs = listOf(PhotoAnalysisJob("a", true), PhotoAnalysisJob("b", false))
        assertEquals("b", PhotoAnalysisQueue.nextQueued(state, jobs, false)?.photoId)
        assertEquals("a", PhotoAnalysisQueue.nextQueued(state, jobs, true)?.photoId)
        assertNull(PhotoAnalysisQueue.nextQueued(state, jobs.take(1), false))
    }
    @Test fun queuedWorkStaysWithItsGymAndInterruptedRequestsAreNotSelected() {
        val first = photo(GymDomain.addGym(GymState(), "First", "Synthetic address"), "a")
        val second = photo(GymDomain.addGym(first, "Second", "Synthetic address"), "b")
        val jobs = listOf(PhotoAnalysisJob("a", true), PhotoAnalysisJob("b", true, AnalysisPhase.INTERRUPTED))
        assertNull(PhotoAnalysisQueue.nextQueued(second, jobs, true))
        val selected = GymDomain.selectGym(second, first.selectedGymId!!)
        assertEquals("a", PhotoAnalysisQueue.nextQueued(selected, jobs, true)?.photoId)
    }
    @Test fun replayAfterTrainingSavePreservesConfirmedAndIgnoredReviews() {
        val original = photo(GymDomain.addGym(GymState(), "Gym", "Synthetic address"), "a")
        val suggestion = CandidateSuggestion("Machine", "Movement", "", PhotoBox(0f,0f,1f,1f))
        val saved = PhotoAnalysisJob("a",true,AnalysisPhase.SAVING,listOf(suggestion,suggestion))
        val proposed = PhotoAnalysisQueue.applySavedResult(original, saved)
        var reviewed = PhotoDomain.confirm(proposed, proposed.candidates[0].id, "Machine", "Movement", LoadScale.LB)
        reviewed = PhotoDomain.ignore(reviewed, reviewed.candidates[1].id)
        val persisted: GymState = Json.decodeFromString(Json.encodeToString(reviewed))
        val recovered = PhotoAnalysisQueue.recover(listOf(saved)).single()
        assertEquals(persisted, PhotoAnalysisQueue.applySavedResult(persisted, recovered))
        assertTrue(PhotoAnalysisQueue.pending(persisted).isEmpty())
        assertEquals(1, persisted.equipment.size)
        assertEquals(1, persisted.regions.size)
    }
    @Test fun emptyAnalysisResultDoesNotCreateInventoryAndCanBeReplayedSafely() {
        val state = photo(GymDomain.addGym(GymState(), "Gym", "Synthetic address"), "a")
        val result = PhotoAnalysisJob("a", true, AnalysisPhase.READY)
        assertEquals(state, PhotoAnalysisQueue.applySavedResult(state, result))
        assertTrue(state.equipment.isEmpty())
    }

    @Test fun reanalysisAppendsProposalsPreservesEarlierReviewsAndDoesNotReplayTwice() {
        var state = photo(GymDomain.addGym(GymState(), "Gym", "Synthetic address"), "a")
        val first = CandidateSuggestion("Recorded cable", "Seated row", "", PhotoBox(0f,0f,1f,1f))
        state = PhotoDomain.propose(state, "a", listOf(first))
        state = PhotoDomain.confirm(state, state.candidates.single().id, first.name, first.exerciseName, LoadScale.KG)
        val before = state
        val extra = PhotoExerciseSuggestion("Cable curl", "Check handle")
        val job = PhotoAnalysisJob("a", false, AnalysisPhase.SAVING, listOf(first.copy(additionalExercises = listOf(extra))),
            previousCandidateIds = state.candidates.map { it.id })
        val recovered = PhotoAnalysisQueue.recover(Json.decodeFromString(Json.encodeToString(listOf(job)))).single()
        assertFalse(PhotoAnalysisQueue.hasAppliedResult(state, recovered))
        state = PhotoAnalysisQueue.applySavedResult(state, recovered)
        assertEquals(before.candidates, state.candidates.take(1))
        assertEquals(before.equipment, state.equipment)
        assertEquals(before.regions, state.regions)
        assertEquals(listOf(extra), state.candidates.last().additionalExercises)
        assertEquals(2, state.candidates.size)
        state = PhotoDomain.ignore(state, state.candidates.last().id)
        assertEquals(state, PhotoAnalysisQueue.applySavedResult(state, recovered))
    }
    @Test fun interruptedRequestIsNeverAutomaticallyResentButUnsentWorkIsRetained() {
        val jobs = listOf(PhotoAnalysisJob("a",true,AnalysisPhase.RUNNING), PhotoAnalysisJob("b",true))
        val recovered = PhotoAnalysisQueue.recover(Json.decodeFromString(Json.encodeToString(jobs)))
        assertEquals(AnalysisPhase.INTERRUPTED,recovered[0].phase)
        assertEquals(AnalysisPhase.QUEUED,recovered[1].phase)
    }
    @Test fun savedResultsRecoverWithoutAnotherNetworkRequest() {
        val suggestion = CandidateSuggestion("Machine","Movement","",PhotoBox(0f,0f,1f,1f))
        val job = PhotoAnalysisJob("a",true,AnalysisPhase.SAVING,listOf(suggestion))
        val recovered = PhotoAnalysisQueue.recover(listOf(job)).single()
        assertEquals(AnalysisPhase.READY,recovered.phase)
        assertEquals(listOf(suggestion),recovered.suggestions)
    }
    @Test fun enqueueIsIdempotentAndDoesNotRetryCompletedOrUncertainRequests() {
        val original = listOf(PhotoAnalysisJob("a",true,AnalysisPhase.COMPLETE),PhotoAnalysisJob("b",true,AnalysisPhase.INTERRUPTED))
        val jobs=PhotoAnalysisQueue.enqueue(original,listOf("a","b","c","c"),true)
        assertEquals(3,jobs.size);assertEquals(original,jobs.take(2));assertEquals("c",jobs.last().photoId)
    }
}
