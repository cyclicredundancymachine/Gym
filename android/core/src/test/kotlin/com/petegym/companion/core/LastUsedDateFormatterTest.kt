package com.petegym.companion.core

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LastUsedDateFormatterTest {
    @Test
    fun at24NeverUsedDoesNotInventHistory() {
        val label = formatter("2026-11-22T12:00:00Z").format(null)
        assertEquals("Not used yet", label.text)
        assertNull(label.absoluteDate)
        assertNull(label.elapsedDays)
    }

    @Test
    fun at24AbsoluteDateAndElapsedDaysAreBothVisible() {
        val label = formatter("2026-11-22T12:00:00Z")
            .format(Instant.parse("2026-11-20T06:00:00Z"))
        assertEquals("20 Nov 2026 · 2 days ago", label.text)
        assertEquals(2L, label.elapsedDays)
    }

    @Test
    fun ui03LocalMidnightCountsAsAnotherDayAfterOnlyOneMinute() {
        val label = formatter("2026-11-21T17:00:30Z")
            .format(Instant.parse("2026-11-21T16:59:30Z"))
        assertEquals("21 Nov 2026 · Yesterday", label.text)
        assertEquals(1L, label.elapsedDays)
    }

    @Test
    fun ui03DifferentUtcDatesCanStillBeTheSameLocalDate() {
        val label = formatter("2026-11-22T01:00:00Z")
            .format(Instant.parse("2026-11-21T18:00:00Z"))
        assertEquals("22 Nov 2026 · Today", label.text)
        assertEquals(0L, label.elapsedDays)
    }

    @Test
    fun ui03DstDoesNotTurnOneLocalDayIntoZeroDays() {
        val label = formatter("2026-03-08T16:00:00Z", "America/New_York")
            .format(Instant.parse("2026-03-07T17:00:00Z"))
        assertEquals("7 Mar 2026 · Yesterday", label.text)
        assertEquals(1L, label.elapsedDays)
    }

    @Test
    fun ui03YearBoundaryPreservesTheAbsoluteYear() {
        val label = formatter("2027-01-01T05:00:00Z")
            .format(Instant.parse("2026-12-30T05:00:00Z"))
        assertEquals("30 Dec 2026 · 2 days ago", label.text)
    }

    @Test
    fun ui03LeapDayUsesCalendarDates() {
        val label = formatter("2028-03-01T05:00:00Z")
            .format(Instant.parse("2028-02-28T05:00:00Z"))
        assertEquals("28 Feb 2028 · 2 days ago", label.text)
    }

    @Test
    fun ui03FutureRecordIsVisibleRatherThanAFalsePastVisit() {
        val label = formatter("2026-11-22T12:00:00Z")
            .format(Instant.parse("2026-11-23T06:00:00Z"))
        assertEquals("23 Nov 2026 · Future date", label.text)
        assertEquals(-1L, label.elapsedDays)
    }

    private fun formatter(now: String, zone: String = "Asia/Bangkok") = LastUsedDateFormatter(
        Clock.fixed(Instant.parse(now), ZoneOffset.UTC),
        ZoneId.of(zone),
    )
}
