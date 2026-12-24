package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.weekStart
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WholeHistoryTest {
    private fun day(ago: Long, kilos: Double, reps: Int = 10, record: Boolean = false) = workoutOn(TODAY.minusDays(ago), lifted("bench", kilos, reps, 1, record = record))

    @Test
    fun `nothing to tell before the first workout`() = assertNull(wholeHistoryOf(emptyList(), TODAY))

    @Test
    fun `it tells how it started and what came after`() {
        val reports = (0L until 12L).map { day(it * 7, 100.0 + (11 - it) * 5, record = it == 0L) }
        val history = wholeHistoryOf(reports, TODAY)!!
        assertEquals(12, history.workouts)
        assertEquals(TODAY.minusDays(77), history.since)
        assertEquals(reports.sumOf { it.volumeKg }, history.kilos, 0.01)
        assertTrue("the oldest closes it", history.milestones.last() is Milestone.First)
        val tenth = history.milestones.filterIsInstance<Milestone.Workouts>().single()
        assertEquals(10 to TODAY.minusDays(14), tenth.count to tenth.day)
        assertEquals(10_000.0, history.milestones.filterIsInstance<Milestone.Kilos>().single().kilos, 0.0)
        assertEquals(TODAY, history.milestones.filterIsInstance<Milestone.Record>().single().day)
        val streak = history.milestones.filterIsInstance<Milestone.Streak>().single()
        assertEquals(12 to true, streak.weeks to streak.isNow)
        assertEquals(history.milestones.map { it.day }.sortedDescending(), history.milestones.map { it.day })
    }

    @Test
    fun `an old streak is told as past and the busiest month is the darkest`() {
        val old = (0L until 4L).map { day(200 + it * 7, 100.0) }
        val history = wholeHistoryOf(old + day(1, 10.0), TODAY)!!
        val streak = history.milestones.filterIsInstance<Milestone.Streak>().single()
        assertEquals(false, streak.isNow)
        assertEquals(TODAY.minusDays(200).weekStart().plusDays(6), streak.day)
        assertEquals(1, history.months[YearMonth.from(TODAY.minusDays(1))])
        assertEquals(HEAT_LEVELS, history.months.values.max())
    }

    @Test
    fun `strength is told by what each lift has changed`() {
        fun two(ago: Long, big: Double, small: Double) = workoutOn(TODAY.minusDays(ago), lifted("squat", big, 1), lifted("curl", small, 1))
        val lifts = liftsOf(listOf(two(20, 100.0, 20.0), two(10, 110.0, 22.0), two(0, 120.0, 24.0)), TODAY.minusDays(20), TODAY)
        val curve = strengthCurve(lifts, TODAY.minusDays(20), TODAY, steps = 3)
        assertEquals(listOf(100.0, 110.0, 120.0), curve.map { Math.round(it).toDouble() })
        assertEquals(emptyList<Double>(), strengthCurve(emptyList(), TODAY.minusDays(20), TODAY))
    }
}
