package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import org.junit.Assert.assertEquals
import org.junit.Test

class CarryOverTest {
    private fun set(number: Int, weight: Double? = null, reps: Int? = null, done: Boolean = false, type: SetType = SetType.NORMAL, asked: String? = null, before: Double? = null) =
        ActiveWorkoutSet(exerciseId = "a", setNumber = number, type = type, weight = weight, reps = reps, isCompleted = done, targetReps = asked, previousWeight = before)

    private fun List<ActiveWorkoutSet>.toLog() = map { it.toLog(Measure.WEIGHT) }

    @Test
    fun `without a plan or a last time the next sets start from the one just done`() {
        val sets = listOf(set(1, 40.0, 12, done = true), set(2), set(3)).carriedFrom(0)
        assertEquals(List(3) { Mark(40.0, 12) }, sets.toLog())
    }

    @Test
    fun `the latest set wins over the one before it`() {
        val sets = listOf(set(1, 40.0, 12, done = true), set(2, 45.0, 10, done = true), set(3)).carriedFrom(0).carriedFrom(1)
        assertEquals(Mark(45.0, 10), sets[2].toLog(Measure.WEIGHT))
    }

    @Test
    fun `what the plan asks and what was lifted last time stay as they were`() {
        val sets = listOf(set(1, 40.0, 12, done = true), set(2, asked = "6-8"), set(3, before = 60.0)).carriedFrom(0)
        assertEquals("only the weight was missing", Mark(40.0, 6), sets[1].toLog(Measure.WEIGHT))
        assertEquals("only the reps were missing", Mark(60.0, 12), sets[2].toLog(Measure.WEIGHT))
    }

    @Test
    fun `a warm-up says nothing about the working sets and an unmarked set carries nothing`() {
        val warmup = listOf(set(1, 20.0, 10, done = true, type = SetType.WARMUP), set(2))
        assertEquals(Mark(), warmup.carriedFrom(0)[1].toLog(Measure.WEIGHT))
        val pending = listOf(set(1, 40.0, 12), set(2))
        assertEquals(pending, pending.carriedFrom(0))
    }
}
