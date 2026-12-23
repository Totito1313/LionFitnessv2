package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class WorkoutPulseTest {
    /** Cuatro series; [done] son las hechas y [record], la que marca récord. */
    private fun workout(done: Int, record: Int? = null, session: String = "a") = ActiveWorkoutState(
        isActive = true, sessionId = session,
        exercises = listOf(exercise((0 until 4).map { ActiveWorkoutSet("s$it", "e", it + 1, SetType.NORMAL, 50.0, 8, isCompleted = it < done, isPersonalRecord = it == record) }))
    )

    private fun exercise(sets: List<ActiveWorkoutSet>) = ActiveWorkoutExercise(exerciseId = "e", exerciseName = "Press", sets = sets)

    @Test fun `without a workout there is nothing to tell`() {
        assertEquals(WorkoutPulse(), ActiveWorkoutState(restTimeTotal = 90, isRestTimerRunning = true).pulse)
        assertEquals("a workout with no sets yet", 0f, ActiveWorkoutState(isActive = true).pulse.effort, 0f)
    }

    @Test fun `the effort is the share of sets already done`() {
        assertEquals(0.25f, workout(1).pulse.effort, 0.001f)
        assertEquals(1f, workout(4).pulse.effort, 0.001f)
    }

    @Test fun `the rest goes from full to empty and stays there`() {
        val pulse = workout(1).copy(isRestTimerRunning = true, restTimeTotal = 90, restEndsAt = 100_000).pulse
        assertEquals(1f, pulse.restLeft(10_000), 0.001f)
        assertEquals(0.5f, pulse.restLeft(55_000), 0.001f)
        assertEquals(0f, pulse.restLeft(120_000), 0.001f)
        assertFalse("a rest that was skipped", workout(1).copy(restTimeTotal = 90, restEndsAt = 100_000).pulse.isResting)
    }

    @Test fun `each thing that happens is told once`() {
        val moments = WorkoutMoments()
        assertNull("what was done before opening it", moments.next(workout(1)))
        assertEquals(WorkoutMoment.SetDone, moments.next(workout(2)))
        assertNull(moments.next(workout(2)))
        assertEquals(WorkoutMoment.RestOver, moments.next(workout(2).copy(restsFinished = 1)))
        assertEquals(WorkoutMoment.AllDone, moments.next(workout(4).copy(restsFinished = 1)))
        assertNull("unmarking a set is not an achievement", moments.next(workout(3).copy(restsFinished = 1)))
        assertNull("another workout starts from its own", moments.next(workout(4, session = "b")))
    }

    @Test fun `a record is celebrated once even if the mark comes back to it`() {
        val moments = WorkoutMoments()
        moments.next(workout(0))
        assertEquals(WorkoutMoment.SetDone, moments.next(workout(1)))
        assertEquals("it is known a moment later", WorkoutMoment.Record, moments.next(workout(1, record = 0)))
        assertEquals(WorkoutMoment.Record, moments.next(workout(2, record = 1)))
        assertNull(moments.next(workout(1)))
        assertNull(moments.next(workout(1, record = 0)))
        assertNull("a record from before opening it", WorkoutMoments().next(workout(2, record = 1)))
    }
}
