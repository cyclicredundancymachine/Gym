package com.petegym.companion.core

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.*

class LatestSnapshotWriterTest {
    private class Manual : Executor {
        val tasks = ArrayDeque<Runnable>()
        override fun execute(task: Runnable) { tasks.add(task) }
        fun run() { while (tasks.isNotEmpty()) tasks.removeFirst().run() }
    }
    @Test fun typingBurstPublishesNewestCompleteValueOnce() {
        val e = Manual(); val values = mutableListOf<String>(); val acks = mutableListOf<Long>()
        val writer = LatestSnapshotWriter<String>(e, { values += it }, { acks += it }, { throw it })
        writer.submit(1, "1"); writer.submit(2, "10"); writer.submit(3, "100")
        assertTrue(acks.isEmpty()); e.run()
        assertEquals(listOf("100"), values); assertEquals(listOf(3L), acks)
    }
    private data class Draft(val load: String, val reps: Int, val checked: Boolean)
    @Test fun checkingWhileSaveRunsRetainsNewestValuesAndCompletion() {
        val e = Manual(); val values = mutableListOf<Draft>(); val acks = mutableListOf<Long>()
        lateinit var writer: LatestSnapshotWriter<Draft>
        writer = LatestSnapshotWriter(e, { value ->
            values += value
            if (values.size == 1) {
                writer.submit(2, Draft("100", 0, false))
                writer.submit(3, Draft("100", 8, false))
                writer.submit(4, Draft("100", 8, true))
            }
        }, { acks += it }, { throw it })
        writer.submit(1, Draft("1", 0, false)); e.run()
        assertEquals(listOf(Draft("1", 0, false), Draft("100", 8, true)), values)
        assertEquals(listOf(1L, 4L), acks)
    }
    @Test fun failureBlocksBacklogAndNeverAcknowledgesUnsavedChanges() {
        val e = Manual(); val acks = mutableListOf<Long>(); var errors = 0
        lateinit var writer: LatestSnapshotWriter<String>
        writer = LatestSnapshotWriter(e, { writer.submit(2, "newest draft"); error("Injected save failure") }, { acks += it }, { errors++ })
        writer.submit(1, "first draft"); e.run()
        assertTrue(acks.isEmpty()); assertEquals(1, errors)
        assertThrows(IllegalStateException::class.java) { writer.submit(3, "another edit") }
        assertTrue(e.tasks.isEmpty())
    }
    @Test fun realConcurrentBurstNeedsOnlyInflightAndLatestPublication() {
        val e = Executors.newSingleThreadExecutor(); val entered = CountDownLatch(1); val release = CountDownLatch(1); val done = CountDownLatch(1)
        val saved = java.util.Collections.synchronizedList(mutableListOf<Int>())
        try {
            val writer = LatestSnapshotWriter<Int>(e, { value ->
                if (value == 1) { entered.countDown(); check(release.await(5, TimeUnit.SECONDS)) }
                saved += value
            }, { if (it == 100L) done.countDown() }, { throw it })
            writer.submit(1, 1); assertTrue(entered.await(5, TimeUnit.SECONDS))
            for (i in 2..100) writer.submit(i.toLong(), i)
            release.countDown(); assertTrue(done.await(5, TimeUnit.SECONDS))
            assertEquals(listOf(1, 100), saved.toList())
        } finally { release.countDown(); e.shutdownNow() }
    }
    @Test fun workSubmittedAfterIdleIsNotStrandedAndStaleRevisionsAreRejected() {
        val e = Manual(); val values = mutableListOf<Int>()
        val w = LatestSnapshotWriter<Int>(e, { values += it }, {}, { throw it })
        w.submit(1, 10); e.run(); w.submit(2, 20); e.run()
        assertEquals(listOf(10,20), values)
        assertThrows(IllegalArgumentException::class.java) { w.submit(2, 30) }
    }
    @Test fun executorRejectionFailsClosedWithoutAcknowledgment() {
        var errors = 0; var acknowledgments = 0
        val w = LatestSnapshotWriter<Int>(Executor { throw RejectedExecutionException() }, {}, { acknowledgments++ }, { errors++ })
        w.submit(1, 10)
        assertEquals(1, errors); assertEquals(0, acknowledgments)
        assertThrows(IllegalStateException::class.java) { w.submit(2, 20) }
    }
}
