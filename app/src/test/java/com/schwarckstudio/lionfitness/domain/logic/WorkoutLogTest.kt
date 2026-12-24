package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutLogTest {
    private val bench = "bench"
    private fun day(ago: Long, kilos: Double, reps: Int = 8, record: Boolean = false) = workoutOn(TODAY.minusDays(ago), lifted(bench, kilos, reps, 2, record = record))
    private fun WorkoutReport.withEffort(rpe: Float?) = copy(exercises = exercises.map { one -> one.copy(sets = one.sets.map { it.copy(rpe = rpe) }) })

    @Test
    fun `the day with most kilos is the darkest and any trained day shows`() {
        val heat = dayHeat(listOf(day(1, 100.0), day(2, 50.0), day(3, 1.0), day(4, 0.0)).byDay(), HeatBy.Volume)
        assertEquals(listOf(4, 2, 1, 1), (1L..4L).map { heat[TODAY.minusDays(it)] })
    }

    @Test
    fun `closer to failure is darker and without effort it still counts`() {
        val days = listOf(day(1, 60.0).withEffort(9.5f), day(2, 60.0).withEffort(7f), day(3, 60.0).withEffort(null)).byDay()
        val heat = dayHeat(days, HeatBy.Effort)
        assertEquals(listOf(4, 1, 1), (1L..3L).map { heat[TODAY.minusDays(it)] })
        assertEquals(0.5f, day(1, 60.0).withEffort(9.5f).repsLeft)
        assertNull(day(1, 60.0).repsLeft)
    }

    @Test
    fun `two workouts are compared by what they share`() {
        val now = workoutOn(TODAY, lifted("a", 50.0, 8), lifted("b", 20.0, 8))
        val before = workoutOn(TODAY.minusDays(7), lifted("c", 10.0, 8), lifted("a", 45.0, 8))
        assertEquals(listOf("a" to 45.0), inBoth(now, before).map { it.exercise.exerciseId to it.before.best!!.weight })
    }

    @Test
    fun `fixing a weight takes the record away and gives it to the one that follows`() {
        val history = listOf(day(30, 60.0), day(20, 600.0, record = true), day(10, 65.0))
        val wrong = history[1]
        val fixed = wrong.exercises.single().sets.map { it.copy(weight = 55.0) }
        val after = recordsAfterFix(wrong.id, wrong.startTime, fixed, history)
        assertTrue("55 kg is no record after 60", after.sets.none { it.isPersonalRecord })
        assertEquals("65 kg was one all along", listOf(65.0), after.others.map { it.weight })
        assertTrue(after.others.single().isPersonalRecord)
    }

    @Test
    fun `fixing one keeps its own record when it still is one`() {
        val history = listOf(day(30, 60.0), day(20, 62.5, record = true), day(10, 70.0, record = true))
        val one = history[1]
        val after = recordsAfterFix(one.id, one.startTime, one.exercises.single().sets.map { it.copy(weight = 65.0) }, history)
        assertEquals(1, after.sets.count { it.isPersonalRecord })
        assertTrue("70 kg still beats it", after.others.isEmpty())
    }
}
