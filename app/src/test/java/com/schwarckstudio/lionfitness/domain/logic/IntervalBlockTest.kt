package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IntervalBlockTest {
    private fun exercise(id: String, sets: Int, reps: String? = "10", superset: String? = null, timing: Interval? = null, measure: Measure = Measure.WEIGHT, warmup: Boolean = false) = ActiveWorkoutExercise(
        exerciseId = id, exerciseName = id, measure = measure, supersetId = superset, timing = timing?.write(),
        sets = List(sets + if (warmup) 1 else 0) { ActiveWorkoutSet(exerciseId = id, setNumber = it + 1, type = if (warmup && it == 0) SetType.WARMUP else SetType.NORMAL, weight = 20.0, reps = null, targetReps = reps) }
    )

    private fun List<ActiveWorkoutExercise>.done() = map { exercise -> exercise.sets.map { it.isCompleted } }

    @Test
    fun `each round is a set of whoever has the turn`() {
        val tabata = Interval.usual(IntervalKind.Tabata)
        val pair = IntervalBlock.timed(listOf(exercise("a", 1, superset = "s"), exercise("b", 1, superset = "s"), exercise("c", 3)), "b", tabata)
        assertEquals("shared in turns, and the rest untouched", listOf(4, 4, 3), pair.map { it.sets.size })
        assertEquals(listOf("tabata:8x20/10", null, null), pair.map { it.timing })

        val block = IntervalBlock.of(pair, "b")!!
        assertEquals("a", block.leader.exerciseId)
        assertEquals(listOf("a", "b", "a"), (0..2).map { block.memberOf(it).exerciseId })
        val after = block.finish(pair, rounds = 3, now = 1_000)
        assertEquals(listOf(listOf(true, true, false, false), listOf(true, false, false, false), listOf(false, false, false)), after.done())
        assertEquals("doing it again changes nothing", after, block.finish(after, rounds = 3, now = 9_000))
        assertNull(IntervalBlock.of(pair, "c"))
    }

    @Test
    fun `a warm-up set is not a round`() {
        val emom = Interval(IntervalKind.Emom, 3, 60)
        val timed = IntervalBlock.timed(listOf(exercise("a", 5, warmup = true)), "a", emom)
        assertEquals(4, timed.single().sets.size)
        assertEquals(listOf(listOf(false, true, true, false)), IntervalBlock.of(timed, "a")!!.finish(timed, 2, 0).done())
    }

    @Test
    fun `without reps what counts is the time worked`() {
        val tabata = Interval.usual(IntervalKind.Tabata)
        fun first(reps: String?, measure: Measure = Measure.WEIGHT) = IntervalBlock.timed(listOf(exercise("a", 1, reps, measure = measure)), "a", tabata).let { IntervalBlock.of(it, "a")!!.finish(it, 1, 0).single().sets.first() }
        assertEquals(listOf(0, 20), first(null).let { listOf(it.reps, it.seconds) })
        assertEquals(listOf(10, null), first("10").let { listOf(it.reps, it.seconds) })
        assertEquals(20, first(null, Measure.TIME).seconds)
    }

    @Test
    fun `against the clock every lap is a set of each one`() {
        val amrap = Interval.usual(IntervalKind.Amrap)
        val timed = IntervalBlock.timed(listOf(exercise("a", 3, superset = "s"), exercise("b", 3, superset = "s")), "a", amrap)
        assertEquals(listOf(1, 1), timed.map { it.sets.size })
        val block = IntervalBlock.of(timed, "a")!!
        val after = block.finishLaps(timed, laps = 5, now = 0)
        assertEquals(listOf(5, 5), after.map { it.completedSets })
        assertEquals("no two sets share an id", 10, after.flatMap { it.sets }.map { it.id }.distinct().size)
        assertTrue(IntervalBlock.of(after, "a")!!.isDone)
        assertFalse("nothing done is nothing written", IntervalBlock.of(block.finishLaps(timed, 0, 0), "a")!!.isDone)
    }

    @Test
    fun `taking the clock away leaves the sets there are`() {
        val timed = IntervalBlock.timed(listOf(exercise("a", 1)), "a", Interval(IntervalKind.Emom, 4, 60))
        val free = IntervalBlock.timed(timed, "a", null).single()
        assertEquals(4, free.sets.size)
        assertNull(free.timing)
    }

    @Test
    fun `a pause does not eat the clock`() {
        val run = IntervalRun("a", startedAt = 10_000)
        assertEquals(-5, run.elapsed(5_000))
        assertEquals(-1, run.elapsed(9_999))
        assertEquals(3, run.elapsed(13_400))
        val paused = run.paused(20_000)
        assertEquals(10, paused.elapsed(60_000))
        assertEquals(10, paused.resumed(60_000).elapsed(60_000))
        assertEquals(12, paused.resumed(60_000).elapsed(62_000))
    }
}
