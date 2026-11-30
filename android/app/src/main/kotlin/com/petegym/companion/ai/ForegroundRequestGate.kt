package com.petegym.companion.ai

import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/** Waits for lifecycle and caller-observed network readiness without making network requests. */
internal class ForegroundRequestGate {
    private val lock = ReentrantLock()
    private val changed = lock.newCondition()
    @Volatile private var resumed = false

    fun setResumed(value: Boolean) = lock.withLock {
        resumed = value
        changed.signalAll()
    }

    fun awaitReady(cancellation: RequestCancellation, networkAvailable: () -> Boolean) {
        while (true) {
            lock.withLock {
                cancellation.check()
                if (resumed && networkAvailable()) {
                    cancellation.check()
                    return
                }
                try { changed.await(100, TimeUnit.MILLISECONDS) }
                catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    cancellation.check()
                }
            }
        }
    }
}
