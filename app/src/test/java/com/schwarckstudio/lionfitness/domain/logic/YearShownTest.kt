package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YearShownTest {
    private val june = LocalDate.of(2026, 6, 10)
    private val december = LocalDate.of(2026, 12, 24)
    private fun workouts(year: Int, count: Int) = List(count) { workoutOn(LocalDate.of(year, 3, 1).plusDays(it.toLong()), lifted("bench", 60.0, 8)) }

    @Test
    fun `it shows up when the person wants it`() {
        val reports = workouts(2025, 10) + workouts(2026, 3)
        assertNull(yearToShow(YearShown.Never, reports, december))
        assertEquals(2026, yearToShow(YearShown.Season, reports, december))
        assertNull(yearToShow(YearShown.Season, reports, june))
        assertEquals("this year is not enough yet: the last one that is", 2025, yearToShow(YearShown.Always, reports, june))
        assertNull(yearToShow(YearShown.Always, workouts(2026, 2), june))
    }

    @Test
    fun `without a choice it comes at the end of the year`() {
        assertEquals(YearShown.Season, YearShown.read(null))
        YearShown.entries.forEach { assertEquals(it, YearShown.read(it.name)) }
    }
}
