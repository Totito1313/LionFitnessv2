package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RestScreenTest {

    private fun set(number: Int, kilos: Double?, doneAt: Long? = null, type: SetType = SetType.NORMAL) =
        ActiveWorkoutSet(id = "$number", exerciseId = "", setNumber = number, type = type, weight = kilos, reps = 8, isCompleted = doneAt != null, completedAt = doneAt)

    private fun exercise(id: String, target: String, vararg sets: ActiveWorkoutSet) = ActiveWorkoutExercise(id, id, target = target, sets = sets.toList())

    @Test
    fun `the last set done is the one just ticked, wherever it is`() {
        val state = ActiveWorkoutState(exercises = listOf(exercise("bench", "chest", set(1, 70.0, 10), set(2, 72.5, 30)), exercise("row", "lats", set(1, 60.0, 20), set(2, 60.0))))
        assertEquals("bench" to 1, state.lastDone?.let { it.exercise.exerciseId to it.index })
        assertNull(ActiveWorkoutState(exercises = listOf(exercise("bench", "chest", set(1, 70.0)))).lastDone)
    }

    @Test
    fun `it says what to do with the weight only when there is something to say`() {
        val warmed = exercise("bench", "chest", set(1, 50.0, 10, SetType.WARMUP), set(2, 72.5), set(3, 72.5))
        assertEquals(LoadChange.To(72.5, 22.5), loadChange(DoneSet(warmed, 0), NextSet(warmed, 1)))
        assertEquals(LoadChange.Keep, loadChange(DoneSet(warmed, 1), NextSet(warmed, 2)))
        assertNull("another exercise", loadChange(DoneSet(warmed, 2), NextSet(exercise("row", "lats", set(1, 60.0)), 0)))
        val plank = exercise("plank", "abs", set(1, null, 10), set(2, null))
        assertNull("no weight at all", loadChange(DoneSet(plank, 0), NextSet(plank, 1)))
        assertNull(loadChange(null, NextSet(plank, 1)))
    }

    @Test
    fun `the reps left are kept as RPE and read back`() {
        REPS_LEFT.forEach { assertEquals(it, repsLeft(rpeWith(it))) }
        assertEquals("nine and a half: none for sure", 0, repsLeft(9.5f))
        assertEquals("four or more", 4, repsLeft(3f))
        assertNull(repsLeft(null))
    }

    @Test
    fun `the workout takes the colour of what it trains, warm-up aside`() {
        val state = ActiveWorkoutState(exercises = listOf(exercise("squat", "quads", set(1, 40.0, type = SetType.WARMUP), set(2, 40.0, type = SetType.WARMUP)), exercise("bench", "chest", set(1, 70.0))))
        assertEquals(RoutineKind.Push, state.kind)
        assertEquals(RoutineKind.Other, ActiveWorkoutState().kind)
    }
}
