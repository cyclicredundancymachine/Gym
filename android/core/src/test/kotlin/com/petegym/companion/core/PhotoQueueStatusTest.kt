package com.petegym.companion.core

import org.junit.Assert.*
import org.junit.Test

class PhotoQueueStatusTest {
    private fun job(phase: AnalysisPhase, id: String = "photo", automatic: Boolean = true) = PhotoAnalysisJob(id, automatic, phase)
    @Test fun resumeExistsOnlyWhilePausedAndLeavesWhenProcessingStartsOrFinishes() {
        val queued = listOf(job(AnalysisPhase.QUEUED))
        assertNull(PhotoQueueStatus.from(queued, true, false)!!.resumeLabel)
        assertEquals("Resume queued analysis", PhotoQueueStatus.from(queued, true, true)!!.resumeLabel)
        for (phase in listOf(AnalysisPhase.RUNNING, AnalysisPhase.SAVING, AnalysisPhase.COMPLETE)) {
            val status = PhotoQueueStatus.from(listOf(job(phase)), true, false)!!
            assertNull(status.resumeLabel)
        }
        assertTrue(PhotoQueueStatus.from(listOf(job(AnalysisPhase.RUNNING)), true, false)!!.text.startsWith("Analyzing"))
        assertTrue(PhotoQueueStatus.from(listOf(job(AnalysisPhase.COMPLETE)), true, false)!!.text.startsWith("Analysis complete"))
    }
    @Test fun savedResultsAreSavingNotNewNetworkWorkAndCanResumeTheirLocalApplication() {
        for (phase in listOf(AnalysisPhase.READY, AnalysisPhase.SAVING)) {
            assertEquals("Resume saving results", PhotoQueueStatus.from(listOf(job(phase)), true, true)!!.resumeLabel)
            assertTrue(PhotoQueueStatus.from(listOf(job(phase)), true, false)!!.text.startsWith("Saving"))
        }
    }
    @Test fun blockedWorkExplainsWhyRatherThanOfferingAnIneffectiveResume() {
        for (phase in listOf(AnalysisPhase.QUEUED, AnalysisPhase.READY)) {
            val status = PhotoQueueStatus.from(listOf(job(phase)), true, true, "Resolve save error")!!
            assertNull(status.resumeLabel)
            assertTrue(status.text.contains("Resolve save error"))
        }
    }
    @Test fun interruptedJobsStayExplicitRetriesEvenWhenOtherJobsCanResume() {
        val jobs = listOf(job(AnalysisPhase.INTERRUPTED), job(AnalysisPhase.QUEUED, "next"))
        val before = jobs.toList()
        val status = PhotoQueueStatus.from(jobs, true, true)!!
        assertEquals("Resume queued analysis", status.resumeLabel)
        assertTrue(status.text.contains("1 need retry in photo review"))
        assertNull(PhotoQueueStatus.from(jobs.take(1), true, true)!!.resumeLabel)
        assertEquals(before, jobs)
    }
    @Test fun manualModeDoesNotPretendHeldAutomaticJobsAreRunningOrResumable() {
        val held = listOf(job(AnalysisPhase.QUEUED))
        assertEquals("1 photo waiting for manual analysis", PhotoQueueStatus.from(held, false, true)!!.text)
        assertNull(PhotoQueueStatus.from(held, false, true)!!.resumeLabel)
        assertEquals("Resume queued analysis", PhotoQueueStatus.from(listOf(job(AnalysisPhase.QUEUED, automatic = false)), false, true)!!.resumeLabel)
    }
    @Test fun emptyQueueHasNoControlAndCompletionDoesNotResurrectResumeForReviewedProposals() {
        assertNull(PhotoQueueStatus.from(emptyList(), true, true))
        assertNull(PhotoQueueStatus.from(listOf(job(AnalysisPhase.COMPLETE)), true, true)!!.resumeLabel)
    }
}
