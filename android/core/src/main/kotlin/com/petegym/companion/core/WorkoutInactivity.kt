package com.petegym.companion.core

import kotlinx.serialization.Serializable

@Serializable data class InactivityClock(val sessionId: String, val dueElapsed: Long, val intervalMillis: Long, val boot: Int)

object WorkoutInactivity {
    fun update(clock: InactivityClock?, before: GymState, after: GymState, minutes: Int, now: Long, boot: Int): InactivityClock? {
        require(minutes in 0..120 && now >= 0)
        val draft = after.draft ?: return null
        if (minutes == 0) return null
        val interval = minutes * 60_000L
        val edited = before.draft != draft || before.routines.find { it.id == draft.routineId } != after.routines.find { it.id == draft.routineId }
        return if (clock == null || clock.sessionId != draft.id || clock.boot != boot || clock.intervalMillis != interval || edited)
            InactivityClock(draft.id, Math.addExact(now, interval), interval, boot) else clock
    }
    fun due(clock: InactivityClock?, sessionId: String?, now: Long, boot: Int) =
        clock != null && sessionId == clock.sessionId && clock.boot == boot && now >= clock.dueElapsed
    /** Start the next interval at delivery time, never send a burst to catch up on delayed alarms. */
    fun delivered(clock: InactivityClock, now: Long) = clock.copy(dueElapsed = Math.addExact(now, clock.intervalMillis))
}
