package com.petegym.companion.core

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable enum class RestMode { RUNNING, PAUSED, FINISHED, INTERRUPTED }
@Serializable enum class RestKind { BETWEEN_SETS, BETWEEN_EXERCISES }
@Serializable data class RestTimer(
    val id: String, val sessionId: String, val itemId: String, val setId: String,
    val kind: RestKind, val mode: RestMode, val remainingMillis: Long,
    val deadlineElapsed: Long, val bootCount: Int, val warned: Boolean = false,
)

object RestTimers {
    fun moveTo(s: GymState, itemId: String, setId: String? = null): GymState {
        val t = s.rest ?: return s
        val item = s.draft?.items?.find { it.id == itemId } ?: return s
        if (setId != null && item.sets.none { it.id == setId }) return s
        return if (t.itemId != itemId || (setId != null && t.setId != setId)) s.copy(rest = null) else s
    }
    fun remaining(t: RestTimer, now: Long): Long =
        if (t.mode == RestMode.RUNNING) (t.deadlineElapsed - now).coerceAtLeast(0) else t.remainingMillis

    fun afterCheck(before: GymState, after: GymState, itemId: String, setId: String,
                   checked: Boolean, now: Long, boot: Int): GymState {
        if (!checked) return if (after.rest?.setId == setId) after.copy(rest = null) else after
        if (before.draft?.items?.flatMap { it.sets }?.find { it.id == setId }?.completedAt != null) return after
        val draft = requireNotNull(after.draft)
        val item = draft.items.first { it.id == itemId }
        if (item.durationOnly) return after.copy(rest = null)
        val last = item.sets.last().id == setId
        val duration = if (last) 120_000L else 60_000L
        return after.copy(rest = RestTimer(UUID.randomUUID().toString(), draft.id, itemId, setId,
            if (last) RestKind.BETWEEN_EXERCISES else RestKind.BETWEEN_SETS, RestMode.RUNNING,
            duration, Math.addExact(now, duration), boot))
    }

    fun reconcile(s: GymState): GymState {
        val t = s.rest ?: return s
        val validSource = s.draft?.id == t.sessionId && s.draft.items.any { item ->
            !item.durationOnly && item.id == t.itemId && item.sets.any { it.id == t.setId && it.completedAt != null }
        }
        return if (validSource) s else s.copy(rest = null)
    }

    fun pause(t: RestTimer, now: Long): RestTimer = if (t.mode != RestMode.RUNNING) t else
        t.copy(mode = RestMode.PAUSED, remainingMillis = remaining(t, now))
    fun resume(t: RestTimer, now: Long, boot: Int): RestTimer =
        if (t.mode !in setOf(RestMode.PAUSED, RestMode.INTERRUPTED) || t.remainingMillis == 0L) t else
            t.copy(mode = RestMode.RUNNING, deadlineElapsed = Math.addExact(now, t.remainingMillis), bootCount = boot)
    fun adjust(t: RestTimer, delta: Long, now: Long): RestTimer {
        if (t.mode == RestMode.FINISHED) return t
        val remaining = Math.addExact(remaining(t, now), delta).coerceAtLeast(0)
        return t.copy(remainingMillis = remaining,
            deadlineElapsed = if (t.mode == RestMode.RUNNING) Math.addExact(now, remaining) else t.deadlineElapsed)
    }
    fun warningDue(t: RestTimer, now: Long) = t.mode == RestMode.RUNNING && !t.warned && remaining(t, now) in 1..5000
    fun recover(t: RestTimer, now: Long, boot: Int): RestTimer =
        if (t.mode in setOf(RestMode.RUNNING, RestMode.PAUSED)) t.copy(mode = RestMode.INTERRUPTED,
            remainingMillis = if (t.mode == RestMode.RUNNING && t.bootCount == boot) remaining(t, now) else t.remainingMillis)
        else t
    fun validate(s: GymState) {
        s.rest?.let { t ->
            require(s.schemaVersion >= 2 && t.id.isNotBlank() && t.remainingMillis >= 0 && t.deadlineElapsed >= 0 && t.bootCount >= 0)
            require(reconcile(s).rest != null) { "Rest must refer to a checked set in the active workout." }
        }
    }
}
