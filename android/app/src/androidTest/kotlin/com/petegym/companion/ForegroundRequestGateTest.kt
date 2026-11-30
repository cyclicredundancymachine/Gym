package com.petegym.companion.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Lifecycle/readiness control only: no browser, networking, credentials, or storage. */
@RunWith(AndroidJUnit4::class)
class ForegroundRequestGateTest {
    @Test fun pausedWaitsForResumeBeforeCheckingNetworkOrContinuing() = withGate { gate, cancellation, worker ->
        val started = CountDownLatch(1)
        val completed = CountDownLatch(1)
        val networkChecks = AtomicInteger()
        val pending = worker.submit {
            started.countDown()
            gate.awaitReady(cancellation) { networkChecks.incrementAndGet(); true }
            completed.countDown()
        }
        assertTrue(started.await(2, TimeUnit.SECONDS))
        assertFalse(completed.await(150, TimeUnit.MILLISECONDS))
        assertEquals(0, networkChecks.get())
        gate.setResumed(true)
        pending.get(2, TimeUnit.SECONDS)
        assertEquals(0L, completed.count)
        assertTrue(networkChecks.get() > 0)
    }

    @Test fun resumedWaitsForNetworkBeforeContinuing() = withGate { gate, cancellation, worker ->
        gate.setResumed(true)
        val checked = CountDownLatch(1)
        val completed = CountDownLatch(1)
        val available = AtomicBoolean(false)
        val pending = worker.submit {
            gate.awaitReady(cancellation) { checked.countDown(); available.get() }
            completed.countDown()
        }
        assertTrue(checked.await(2, TimeUnit.SECONDS))
        assertFalse(completed.await(150, TimeUnit.MILLISECONDS))
        available.set(true)
        pending.get(2, TimeUnit.SECONDS)
        assertEquals(0L, completed.count)
    }

    @Test fun cancellationStopsPausedWait() = withGate { gate, cancellation, worker ->
        val started = CountDownLatch(1)
        val pending = worker.submit {
            started.countDown()
            gate.awaitReady(cancellation) { throw AssertionError("Paused gate checked network") }
            throw AssertionError("Cancelled gate continued")
        }
        assertTrue(started.await(2, TimeUnit.SECONDS))
        cancellation.cancel()
        assertFailure("cancelled", pending)
    }

    @Test fun timeoutStopsPausedWait() = withGate(timeoutMillis = 150) { gate, cancellation, worker ->
        val pending = worker.submit {
            gate.awaitReady(cancellation) { throw AssertionError("Paused gate checked network") }
            throw AssertionError("Expired gate continued")
        }
        assertFailure("timeout", pending)
    }

    private fun assertFailure(code: String, pending: Future<*>) {
        val error = try {
            pending.get(2, TimeUnit.SECONDS)
            throw AssertionError("Gate did not fail")
        } catch (error: ExecutionException) { error.cause }
        assertTrue(error is ChatGptException)
        assertEquals(code, (error as ChatGptException).code)
    }

    private fun withGate(timeoutMillis: Long = 5_000,
                         test: (ForegroundRequestGate, RequestCancellation, ExecutorService) -> Unit) {
        val gate = ForegroundRequestGate()
        val cancellation = RequestCancellation(timeoutMillis)
        val worker = Executors.newSingleThreadExecutor()
        try { test(gate, cancellation, worker) }
        finally {
            cancellation.cancel()
            cancellation.finish()
            worker.shutdownNow()
            assertTrue(worker.awaitTermination(2, TimeUnit.SECONDS))
        }
    }
}
