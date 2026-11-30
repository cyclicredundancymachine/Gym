package com.petegym.companion.core

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

data class LastUsedDateLabel(
    val absoluteDate: String?,
    val elapsedDays: Long?,
    val text: String,
)

/** UI-03: elapsed days follow the viewer's local calendar, not 24-hour intervals. */
class LastUsedDateFormatter(
    private val clock: Clock,
    private val zone: ZoneId,
    private val locale: Locale = Locale.US,
) {
    fun format(lastCompletedAt: Instant?): LastUsedDateLabel {
        if (lastCompletedAt == null) {
            return LastUsedDateLabel(null, null, "Not used yet")
        }

        val completedDate = lastCompletedAt.atZone(zone).toLocalDate()
        val today = clock.instant().atZone(zone).toLocalDate()
        val days = ChronoUnit.DAYS.between(completedDate, today)
        val absolute = completedDate.format(DateTimeFormatter.ofPattern("d MMM uuuu", locale))
        val relative = when (days) {
            0L -> "Today"
            1L -> "Yesterday"
            in 2L..Long.MAX_VALUE -> "$days days ago"
            else -> "Future date"
        }
        return LastUsedDateLabel(absolute, days, "$absolute · $relative")
    }
}
