package com.petegym.companion.core

import kotlinx.serialization.Serializable

@Serializable enum class AnalysisPhase { QUEUED, RUNNING, READY, SAVING, COMPLETE, INTERRUPTED }
@Serializable data class PhotoAnalysisJob(val photoId: String, val automatic: Boolean, val phase: AnalysisPhase = AnalysisPhase.QUEUED,
    val suggestions: List<CandidateSuggestion> = emptyList(), val message: String = "",
    val previousCandidateIds: List<String> = emptyList())

object PhotoAnalysisQueue {
    fun recover(jobs: List<PhotoAnalysisJob>) = jobs.map { when (it.phase) {
        AnalysisPhase.RUNNING -> it.copy(phase = AnalysisPhase.INTERRUPTED, message = "Analysis interrupted. Retry explicitly to send this photo again.")
        AnalysisPhase.SAVING -> it.copy(phase = AnalysisPhase.READY)
        else -> it
    } }
    fun enqueue(jobs: List<PhotoAnalysisJob>, ids: List<String>, automatic: Boolean) = jobs + ids.distinct()
        .filter { id -> jobs.none { it.photoId == id } }.map { PhotoAnalysisJob(it, automatic) }
    fun pending(state: GymState) = state.candidates.filter { it.state == CandidateState.PENDING && it.gymId == state.selectedGymId }

    fun nextQueued(state: GymState, jobs: List<PhotoAnalysisJob>, automaticEnabled: Boolean): PhotoAnalysisJob? {
        val gym = state.gyms.firstOrNull { it.id == state.selectedGymId && !it.archived } ?: return null
        val photos = state.photos.filter { it.gymId == gym.id }.map { it.id }.toSet()
        return jobs.firstOrNull { it.phase == AnalysisPhase.QUEUED && (!it.automatic || automaticEnabled) && it.photoId in photos }
    }

    /** Replaying a durable result must preserve any review already committed to training. */
    fun hasAppliedResult(state: GymState, job: PhotoAnalysisJob): Boolean = state.candidates.any {
        it.photoId == job.photoId && it.id !in job.previousCandidateIds
    }

    fun applySavedResult(state: GymState, job: PhotoAnalysisJob): GymState {
        require(job.phase in setOf(AnalysisPhase.READY, AnalysisPhase.SAVING)) { "No saved analysis result to apply." }
        if (hasAppliedResult(state, job)) return state
        return PhotoDomain.propose(state, job.photoId, job.suggestions)
    }
}
