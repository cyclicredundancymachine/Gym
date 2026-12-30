package com.petegym.companion.core

data class PhotoQueueStatus(val text: String, val resumeLabel: String? = null) {
    companion object {
        /** Presentation only: interrupted requests are never re-sent by a status/resume action. */
        fun from(jobs: List<PhotoAnalysisJob>, automatic: Boolean, paused: Boolean, waitReason: String? = null): PhotoQueueStatus? {
            val queued = jobs.count { it.phase == AnalysisPhase.QUEUED && (!it.automatic || automatic) }
            val saved = jobs.count { it.phase in setOf(AnalysisPhase.READY, AnalysisPhase.SAVING) }
            val interrupted = jobs.count { it.phase == AnalysisPhase.INTERRUPTED }
            val retry = if (interrupted > 0) " · $interrupted need retry in photo review" else ""
            if (jobs.any { it.phase == AnalysisPhase.RUNNING }) return PhotoQueueStatus("Analyzing photo… · $queued queued$retry")
            if (saved > 0) {
                if (waitReason != null) return PhotoQueueStatus("Results waiting to save · $waitReason$retry")
                return if (paused) PhotoQueueStatus("Analysis paused · $saved saved results waiting$retry", "Resume saving results")
                    else PhotoQueueStatus("Saving analysis results… · $queued queued$retry")
            }
            if (queued > 0) {
                if (waitReason != null) return PhotoQueueStatus("$queued queued · $waitReason$retry")
                return if (paused) PhotoQueueStatus("Analysis paused · $queued queued$retry", "Resume queued analysis")
                    else PhotoQueueStatus("Waiting to analyze · $queued queued$retry")
            }
            if (interrupted > 0) return PhotoQueueStatus("Analysis interrupted · $interrupted need retry in photo review")
            val held = jobs.count { it.phase == AnalysisPhase.QUEUED }
            if (held > 0) return PhotoQueueStatus("$held photo${if (held == 1) "" else "s"} waiting for manual analysis")
            val completed = jobs.count { it.phase == AnalysisPhase.COMPLETE }
            return if (completed > 0) PhotoQueueStatus("Analysis complete · $completed photo${if (completed == 1) "" else "s"}") else null
        }
    }
}
