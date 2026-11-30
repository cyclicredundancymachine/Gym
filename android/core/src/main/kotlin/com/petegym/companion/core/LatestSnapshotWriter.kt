package com.petegym.companion.core

import java.util.concurrent.Executor

/** One in-flight immutable snapshot plus the newest cumulative state. No delayed acknowledgment. */
class LatestSnapshotWriter<T>(private val executor: Executor, private val save: (T) -> Unit,
    private val saved: (Long) -> Unit, private val failure: (Exception) -> Unit) {
    private var latest: Pair<Long, T>? = null
    private var running = false
    private var failed = false
    private var lastSubmitted = 0L
    @Synchronized fun submit(revision: Long, value: T) {
        check(!failed) { "An earlier save failed" }
        require(revision > lastSubmitted) { "Snapshot revisions must increase" }
        lastSubmitted = revision
        latest = revision to value
        if (!running) {
            running = true
            try { executor.execute(::drain) }
            catch (e: Exception) { failed = true; running = false; latest = null; failure(e) }
        }
    }
    private fun drain() {
        while (true) {
            val work = synchronized(this) {
                val next = latest
                latest = null
                if (next == null) running = false
                next
            } ?: return
            try { save(work.second) }
            catch (e: Exception) {
                synchronized(this) { failed = true; running = false; latest = null }
                failure(e)
                return
            }
            saved(work.first)
        }
    }
}
