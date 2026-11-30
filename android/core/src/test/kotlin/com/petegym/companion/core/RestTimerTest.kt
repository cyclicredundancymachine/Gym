package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class RestTimerTest {
    @Test fun movingToAnotherSetCancelsRestWithoutCheckingOrEditingTraining() {
        val s = state(); val item = s.draft!!.items.first()
        val active = checked(s, item.sets.first().id, 1000)
        assertEquals(active, RestTimers.moveTo(active, item.id, item.sets.first().id))
        val moved = RestTimers.moveTo(active, item.id, item.sets.last().id)
        assertNull(moved.rest)
        assertEquals(active.draft, moved.draft)
        assertEquals(active.sessions, moved.sessions)
        assertEquals(active, RestTimers.moveTo(active, "missing"))
    }
    @Test fun movingToAnotherExerciseCancelsPausedRest() {
        val s = state(); val item = s.draft!!.items.first()
        val active = checked(s, item.sets.first().id, 1000)
        val second = item.copy(id = "second-item", sets = item.sets.mapIndexed { i, row -> row.copy(id = "second-$i", completedAt = null) })
        val paused = active.copy(rest = active.rest!!.copy(mode = RestMode.PAUSED), draft = active.draft!!.copy(items = active.draft!!.items + second))
        val moved = RestTimers.moveTo(paused, second.id)
        assertNull(moved.rest)
        assertEquals(paused.draft, moved.draft)
    }
    private fun timer() = RestTimer("timer", "session", "item", "set", RestKind.BETWEEN_SETS, RestMode.RUNNING, 60_000, 61_000, 1)
    @Test fun deadlineRatherThanTicksControlsRemainingAndWarning() {
        val t = timer()
        assertEquals(60_000L, RestTimers.remaining(t, 1000))
        assertFalse(RestTimers.warningDue(t, 55_999))
        assertTrue(RestTimers.warningDue(t, 56_000))
        assertFalse(RestTimers.warningDue(t, 61_000))
        assertFalse(RestTimers.warningDue(t.copy(warned = true), 56_500))
    }
    @Test fun pauseResumeRetainsRemainderAndWarningDeduplication() {
        val paused = RestTimers.pause(timer().copy(warned = true), 56_000)
        assertEquals(5000L, RestTimers.remaining(paused, 99_000))
        val resumed = RestTimers.resume(paused, 100_000, 1)
        assertEquals(105_000L, resumed.deadlineElapsed)
        assertFalse(RestTimers.warningDue(resumed, 101_000))
    }
    @Test fun shorteningAcrossThresholdWarnsOnceAndExtendingDoesNotRearm() {
        val short = RestTimers.adjust(timer(), -15_000, 42_000)
        assertTrue(RestTimers.warningDue(short, 42_000))
        val extended = RestTimers.adjust(short.copy(warned = true), 15_000, 42_000)
        assertFalse(RestTimers.warningDue(extended, 57_000))
        assertEquals(0L, RestTimers.remaining(RestTimers.adjust(short, -15_000, 42_000), 42_000))
    }
    @Test fun interruptionNeverPretendsTimerIsStillRunning() {
        val sameBoot = RestTimers.recover(timer(), 31_000, 1)
        assertEquals(RestMode.INTERRUPTED, sameBoot.mode)
        assertEquals(30_000L, sameBoot.remainingMillis)
        assertEquals(60_000L, RestTimers.recover(timer(), 100, 2).remainingMillis)
        assertEquals(0L, RestTimers.recover(timer(), 99_000, 1).remainingMillis)
    }
    private fun state(): GymState {
        var s = GymDomain.addGym(GymState(), "Synthetic gym", "Synthetic location")
        s = GymDomain.addEquipment(s, "Machine", "Exercise", LoadScale.LB)
        s = GymDomain.createRoutine(s, "Routine")
        s = GymDomain.addToSession(s, s.equipment.first().id, false)
        val item = s.draft!!.items.first()
        if (item.sets.size == 1) s = GymDomain.addSet(s, item.id)
        for (row in s.draft!!.items.first().sets) s = GymDomain.updateSet(s, item.id, row.id, "10", "8")
        return s
    }
    private fun checked(s: GymState, set: String, elapsed: Long): GymState {
        val d = s.draft!!
        return RestTimers.afterCheck(s, GymDomain.checkSet(s, d.items.first().id, set, true, d.startedAt),
            d.items.first().id, set, true, elapsed, 1).also(GymDomain::validate)
    }
    @Test fun checkingStartsCorrectKindAndCheckingAgainIsIdempotent() {
        val s = state(); val item = s.draft!!.items.first()
        val first = checked(s, item.sets.first().id, 1000)
        assertEquals(RestKind.BETWEEN_SETS, first.rest!!.kind)
        assertEquals(60_000L, RestTimers.remaining(first.rest!!, 1000))
        assertEquals(first.rest, checked(first, item.sets.first().id, 2000).rest)
        val last = checked(first, item.sets.last().id, 3000)
        assertEquals(RestKind.BETWEEN_EXERCISES, last.rest!!.kind)
        assertEquals(120_000L, RestTimers.remaining(last.rest!!, 3000))
        assertNotEquals(first.rest!!.id, last.rest!!.id)
    }
    @Test fun sourceUncheckCancelsButUnrelatedUncheckDoesNot() {
        val s = state(); val item = s.draft!!.items.first()
        val a = checked(s, item.sets.first().id, 1000)
        val b = checked(a, item.sets.last().id, 2000)
        val unrelated = GymDomain.checkSet(b, item.id, item.sets.first().id, false, b.draft!!.startedAt)
        assertEquals(b.rest, unrelated.rest)
        assertNull(GymDomain.checkSet(b, item.id, item.sets.last().id, false, b.draft!!.startedAt).rest)
    }
    @Test fun addingSetsDoesNotRewriteActiveRestAndFinishClearsIt() {
        val s = state(); val item = s.draft!!.items.first()
        val active = checked(s, item.sets.last().id, 1000)
        assertEquals(active.rest, GymDomain.addSet(active, item.id).rest)
        val finished = GymDomain.finish(active, active.draft!!.startedAt)
        assertNull(finished.rest)
        assertEquals(1, finished.sessions.last().completed.size)
    }
    @Test fun skippingRestNeverCreatesCompletedTraining() {
        val s = state(); val active = checked(s, s.draft!!.items.first().sets.first().id, 1000)
        val skipped = active.copy(rest = null)
        assertEquals(active.draft, skipped.draft)
        assertTrue(skipped.sessions.isEmpty())
    }
    @Test fun savedTimerRoundTripRetainsSourceDeadlineAndWarning() {
        val s = state()
        val active = checked(s, s.draft!!.items.first().sets.first().id, 1000)
        val warned = active.copy(rest = active.rest!!.copy(warned = true))
        val codec = Json { encodeDefaults = true }
        val restored = codec.decodeFromString<GymState>(codec.encodeToString(warned))
        GymDomain.validate(restored)
        assertEquals(warned, restored)
        assertFalse(RestTimers.warningDue(restored.rest!!, 56_000))
        val old = codec.decodeFromString<GymState>("""{"schemaVersion":1}""")
        assertNull(GymDomain.migrate(old).rest)
    }
    @Test fun invalidSavedTimerCannotAttachToAnotherOrUncheckedSet() {
        val s = state()
        val active = checked(s, s.draft!!.items.first().sets.first().id, 1000)
        val t = active.rest!!
        for (invalid in listOf(t.copy(sessionId = "other"), t.copy(itemId = "other"),
            t.copy(setId = active.draft!!.items.first().sets.last().id), t.copy(id = " "),
            t.copy(remainingMillis = -1), t.copy(deadlineElapsed = -1), t.copy(bootCount = -1))) {
            assertThrows(IllegalArgumentException::class.java) { GymDomain.validate(active.copy(rest = invalid)) }
        }
        assertThrows(IllegalArgumentException::class.java) { GymDomain.validate(active.copy(schemaVersion = 1)) }
    }
    @Test fun removingUnrelatedPlannedSetKeepsTimerAndDiscardClearsIt() {
        val s = state(); val item = s.draft!!.items.first()
        val active = checked(s, item.sets.first().id, 1000)
        val reduced = GymDomain.removeSet(active, item.id, item.sets.last().id)
        assertEquals(active.rest, reduced.rest)
        val discarded = GymDomain.discardDraft(reduced)
        assertNull(discarded.rest)
        assertNull(discarded.draft)
        assertEquals(s.sessions, discarded.sessions)
    }
    @Test fun recoveryPreservesPausedCheckpointWithoutLateAudioOrImplicitResume() {
        val paused = RestTimers.pause(timer(), 59_000)
        val recovered = RestTimers.recover(paused, 1_000_000, 2)
        assertEquals(RestMode.INTERRUPTED, recovered.mode)
        assertEquals(2000L, recovered.remainingMillis)
        assertFalse(RestTimers.warningDue(recovered, 1_000_000))
        val resumed = RestTimers.resume(recovered, 1_000_000, 2)
        assertTrue(RestTimers.warningDue(resumed, 1_000_000))
        val expired = RestTimers.recover(timer(), 99_000, 1)
        assertEquals(expired, RestTimers.resume(expired, 100_000, 1))
        assertFalse(RestTimers.warningDue(expired, 100_000))
    }
}
