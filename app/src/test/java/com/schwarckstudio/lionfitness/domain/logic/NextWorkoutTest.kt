package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class NextWorkoutTest {

    private val plan = listOf("push", "pull", null, "legs", "core", null, null)
    private fun done(vararg days: Int) = List(7) { it in days }

    @Test
    fun `today counts until it is done`() {
        assertEquals(Upcoming(0, "push"), nextWorkout(plan, done(), plan, today = 0))
        assertEquals(Upcoming(1, "pull"), nextWorkout(plan, done(0), plan, today = 0))
        assertEquals("on a rest day, the next one", Upcoming(1, "legs"), nextWorkout(plan, done(0, 1), plan, today = 2))
    }

    @Test
    fun `what was done ahead of time does not come up again`() {
        assertEquals(Upcoming(2, "core"), nextWorkout(plan, done(0, 1, 3), plan, today = 2))
    }

    @Test
    fun `after the week comes the next one, which may be another plan or nothing`() {
        assertEquals(Upcoming(2, "push"), nextWorkout(plan, done(0, 1, 3, 4), plan, today = 5))
        assertEquals(Upcoming(3, "heavy"), nextWorkout(plan, done(), listOf(null, "heavy", null, null, null, null, null), today = 5))
        assertNull("the program ends this week", nextWorkout(plan, done(), emptyList(), today = 5))
    }

    @Test
    fun `only the weeks the plan was followed are counted`() {
        val monday = LocalDate.of(2026, 12, 21)
        val done = listOf("push" to 0L, "pull" to 1L, "push" to -7L, "legs" to -21L).map { (routine, days) -> DoneWorkout(routine, monday.plusDays(days), 1000.0) } + DoneWorkout("other", monday, 500.0)
        val weeks = weeksDone(plan, done, listOf(monday.minusDays(6)..monday.plusDays(2)), today = monday.plusDays(2), weeks = 6)
        fun days(vararg which: Int) = List(7) { it in which }
        assertEquals("a routine from elsewhere adds no kilos", listOf(WeekDone(monday.minusWeeks(1), days(0), 1000.0), WeekDone(monday, days(0, 1), 2000.0)), weeks)
    }
}
