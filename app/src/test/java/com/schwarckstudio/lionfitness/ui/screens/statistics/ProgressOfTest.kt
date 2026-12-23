package com.schwarckstudio.lionfitness.ui.screens.statistics

import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.TODAY
import com.schwarckstudio.lionfitness.domain.logic.lifted
import com.schwarckstudio.lionfitness.domain.logic.measured
import com.schwarckstudio.lionfitness.domain.logic.workoutOn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressOfTest {
    @Test
    fun `without workouts there is nothing to tell`() {
        val state = progressOf(emptyList(), measured(BodyMetric.WEIGHT, 10L to 80.0, 0L to 78.0), StatsRange.Month, TODAY)
        assertFalse(state.isLoading)
        assertFalse(state.hasWorkouts)
        assertTrue(state.lifts.isEmpty())
        assertEquals(Habit(), state.habit)
    }

    @Test
    fun `strength follows the chosen period and the calendar shows everything`() {
        val old = TODAY.minusMonths(3)
        val reports = listOf(
            workoutOn(old, lifted("old", 50.0, 8)),
            workoutOn(TODAY.minusDays(1), lifted("new", 60.0, 8), lifted("plank", 0.0, 60, sets = 2, measure = Measure.TIME))
        )
        val month = progressOf(reports, emptyList(), StatsRange.Month, TODAY)
        assertTrue(month.hasWorkouts)
        assertEquals(listOf("new"), month.lifts.map { it.exercise.exerciseId })
        assertEquals(mapOf(old to 3, TODAY.minusDays(1) to 5), month.habit.setsByDay)

        val year = progressOf(reports, emptyList(), StatsRange.Year, TODAY)
        assertEquals(setOf("old", "new"), year.lifts.map { it.exercise.exerciseId }.toSet())
        assertEquals(month.habit, year.habit)
    }
}
