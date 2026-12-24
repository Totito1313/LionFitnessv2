package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDate
import java.time.Month
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgramTimelineTest {
    private val today = LocalDate.of(2026, 12, 23)
    private fun span(from: String, to: String) = LocalDate.parse(from)..LocalDate.parse(to)

    @Test
    fun `two at the same time go in different rows and the next one goes back up`() {
        val line = timelineOf(listOf("volume" to span("2026-11-02", "2026-12-31"), "strength" to span("2026-12-14", "2027-01-10"), "cut" to span("2027-01-11", "2027-02-21")), today)!!
        assertEquals(mapOf("volume" to 0, "strength" to 1, "cut" to 0), line.spans.associate { it.what to it.lane })
        assertEquals(2, line.lanes)
        assertEquals(listOf(Month.NOVEMBER, Month.DECEMBER, Month.JANUARY, Month.FEBRUARY), line.marks.map { it.month })
    }

    @Test
    fun `today is always in and a short one does not fill it all`() {
        val line = timelineOf(listOf("short" to span("2026-12-21", "2026-12-27")), today)!!
        assertTrue("one week is looked at up close, not among months", line.byWeek)
        assertEquals(4, line.marks.size)
        assertEquals(TimelineName.After, line.spans.single().name)
        assertTrue(line.at(today) in 0f..1f && line.from <= today && line.to >= today)
        // Together with a long one it is a mere line: its name goes beside it
        val both = timelineOf(listOf("long" to span("2026-11-02", "2027-02-28"), "short" to span("2026-12-21", "2026-12-27"), "late" to span("2027-02-15", "2027-02-28")), today)!!
        assertEquals(mapOf("long" to TimelineName.Inside, "short" to TimelineName.After, "late" to TimelineName.Before), both.spans.associate { it.what to it.name })
    }

    @Test
    fun `a name written beside a bar is not written over by the next one`() {
        val line = timelineOf(listOf("one" to span("2026-12-21", "2026-12-24"), "two" to span("2026-12-28", "2026-12-31")), today)!!
        assertEquals("they do not overlap, but their names would", 2, line.lanes)
    }

    @Test
    fun `what is too far back is left out`() {
        assertNull(timelineOf(listOf("old" to span("2025-01-06", "2025-02-02")), today))
        assertNull(timelineOf(emptyList<Pair<String, ClosedRange<LocalDate>>>(), today))
        val line = timelineOf(listOf("old" to span("2025-01-06", "2025-02-02"), "now" to span("2026-12-21", "2027-01-17")), today)!!
        assertEquals(listOf("now"), line.spans.map { it.what })
        assertTrue(line.marks.size <= 6)
    }

    @Test
    fun `days fall in their place`() {
        val line = timelineOf(listOf("now" to span("2026-12-01", "2027-02-28")), today)!!
        assertEquals(0f, line.at(LocalDate.of(2026, 12, 1)), 0f)
        assertEquals(31 / 90f, line.at(LocalDate.of(2027, 1, 1)), 0.001f)
        assertEquals("before the first month sticks to the edge", 0f, line.at(LocalDate.of(2026, 1, 1)), 0f)
    }
}
