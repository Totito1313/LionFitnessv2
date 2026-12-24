package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InsightsTest {
    private val today = LocalDate.of(2026, 12, 24)

    @Test
    fun `a record is near only when the top weight was lifted and few reps were missing`() {
        fun near(vararg done: Pair<Long, List<Pair<Double, Int>>>) = nearRecords(done.map { (ago, sets) -> workoutOn(today.minusDays(ago), *sets.map { lifted("bench", it.first, it.second, 1) }.toTypedArray()) }, today).map { it.weight to it.missing }
        assertEquals("80 × 6 stands and last time it was 5: two more beat it", listOf(80.0 to 2), near(3L to listOf(80.0 to 5), 20L to listOf(80.0 to 6)))
        assertEquals("last time was the record: one more", listOf(80.0 to 1), near(3L to listOf(80.0 to 6), 20L to listOf(80.0 to 5)))
        assertEquals("far away", emptyList<Pair<Double, Int>>(), near(3L to listOf(80.0 to 1), 20L to listOf(80.0 to 6)))
        assertEquals("the top weight was not touched", emptyList<Pair<Double, Int>>(), near(3L to listOf(70.0 to 10), 20L to listOf(80.0 to 6)))
        assertEquals("not done for months", emptyList<Pair<Double, Int>>(), near(80L to listOf(80.0 to 6)))
        assertTrue(nearRecords(listOf(workoutOn(today, lifted("plank", 0.0, 0, 1, measure = Measure.TIME))), today).isEmpty())
    }

    @Test
    fun `the best streak is the longest run of weeks, not the last one`() {
        fun weeksAgo(vararg weeks: Long) = weeks.map { today.minusWeeks(it) }.toSet()
        assertEquals(3, bestStreak(weeksAgo(0, 5, 6, 7, 9)))
        assertEquals(1, bestStreak(setOf(today, today.minusDays(1))))
        assertEquals(0, bestStreak(emptySet()))
    }

    /** On the 24th, November counts only up to the 24th. */
    @Test
    fun `a month is compared with the same days of the one before`() {
        val now = insightsOf(
            listOf(
                workoutOn(LocalDate.of(2026, 12, 3), lifted("a", 100.0, 10, 3)), workoutOn(LocalDate.of(2026, 11, 28), lifted("a", 500.0, 10, 3)), workoutOn(LocalDate.of(2026, 11, 5), lifted("a", 50.0, 10, 3))
            ), today
        )
        assertEquals(3000.0, now.month.kilos, 0.0)
        assertEquals(1500.0, now.monthBefore.kilos, 0.0)
        assertEquals(100.0, now.month.change(now.monthBefore) { it.kilos }!!, 0.01)
        assertNull(now.monthBefore.change(MonthTotals(0.0, 0, 0, 0)) { it.workouts })
        // The 31st against a month with 30 days
        assertEquals(1, insightsOf(listOf(workoutOn(LocalDate.of(2026, 11, 30), lifted("a", 1.0, 1))), LocalDate.of(2026, 12, 31)).monthBefore.workouts)
    }

    @Test
    fun `with nothing trained there is nothing to tell`() {
        val none = insightsOf(emptyList(), today)
        assertEquals(0, none.streak)
        assertEquals(12, none.weeks.size)
        assertTrue(none.near.isEmpty() && none.resting.isEmpty() && none.effort.isEmpty())
    }
}
