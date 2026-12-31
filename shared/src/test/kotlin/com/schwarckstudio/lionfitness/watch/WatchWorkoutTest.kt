package com.schwarckstudio.lionfitness.watch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchWorkoutTest {
    private fun sets(count: Int, weight: Double = 60.0, reps: Int = 8, rest: Int? = null) = (1..count).map { WatchSet(it, weight = weight, reps = reps, rest = rest) }
    private fun exercise(id: String, count: Int = 3, superset: String? = null) = WatchExercise(id, id, "PressFlatBb", superset = superset, sets = sets(count))
    private fun workout(vararg exercises: WatchExercise) = WatchWorkout.start("w", WatchRoutine("r", "Push", 0, "PressFlatBb", exercises = exercises.toList()), 90, 1_000)

    @Test
    fun `sets go one after another and rest in between`() {
        val first = workout(exercise("bench", 2), exercise("fly", 1))
        assertEquals(SetAt(0, 0), first.now)
        val second = first.complete(10_000)
        assertEquals(SetAt(0, 1), second.now)
        assertEquals(90, second.restLeft(10_000))
        assertEquals(1, second.restLeft(99_500))
        assertEquals(0, second.restLeft(200_000))
    }

    @Test
    fun `there is no rest after the last set`() {
        val done = workout(exercise("bench", 1)).complete(10_000)
        assertNull(done.now)
        assertNull(done.restUntil)
    }

    @Test
    fun `a superset alternates and rests only at the end of each round`() {
        var workout = workout(exercise("lateral", 2, "a"), exercise("triceps", 2, "a"), exercise("curl", 1))
        val order = mutableListOf<SetAt>()
        val rests = mutableListOf<Boolean>()
        while (true) {
            order += workout.now ?: break
            workout = workout.complete(10_000)
            rests += workout.restUntil != null
        }
        assertEquals(listOf(SetAt(0, 0), SetAt(1, 0), SetAt(0, 1), SetAt(1, 1), SetAt(2, 0)), order)
        assertEquals(listOf(false, true, false, true, false), rests)
    }

    @Test
    fun `an uneven superset keeps going with the one that has sets left`() {
        var workout = workout(exercise("a", 1, "s"), exercise("b", 3, "s"))
        repeat(2) { workout = workout.complete(0) }
        assertEquals(SetAt(1, 1), workout.now)
    }

    @Test
    fun `a new weight stays for the sets that asked for the same one`() {
        val start = workout(WatchExercise("bench", "Bench", "x", sets = listOf(WatchSet(1, weight = 60.0, reps = 8), WatchSet(2, weight = 60.0, reps = 8), WatchSet(3, weight = 50.0, reps = 12))))
        val asked = start.set
        val next = start.with(weight = 65.0).complete(0, asked)
        assertEquals(listOf(65.0, 65.0, 50.0), next.exercises[0].sets.map { it.weight })
        assertEquals(65.0, next.done.getValue(0).single().weight, 0.0)
    }

    @Test
    fun `a set without reps is not saved`() {
        val workout = workout(exercise("bench")).with(reps = 0)
        assertEquals(workout, workout.complete(0))
        assertNull(workout.finish(1_000))
    }

    @Test
    fun `effort and pulse go to the set just done`() {
        val workout = workout(exercise("bench")).complete(5).effort(2).pulseAtLast(131)
        assertEquals(8f, workout.done.getValue(0).single().rpe)
        assertEquals(131, workout.done.getValue(0).single().pulse)
        assertEquals(6f, workout.effort(9).done.getValue(0).single().rpe)
    }

    @Test
    fun `undo brings the last set back`() {
        val before = workout(exercise("bench"), exercise("fly"))
        val undone = before.complete(5).undo()
        assertEquals(before.now, undone.now)
        assertEquals(0, undone.setsDone)
        assertNull(undone.restUntil)
        assertEquals(undone, undone.undo())
    }

    @Test
    fun `undoing goes back one by one, in the order they were done`() {
        val two = workout(exercise("bench"), exercise("fly")).complete(5).endRest().jumpTo(1).complete(9).endRest()
        assertEquals(SetAt(1, 0), two.last)
        val one = two.undo()
        assertEquals(listOf(1, 0), listOf(one.doneOf(0), one.doneOf(1)))
        assertEquals("the one before is next to go", SetAt(0, 0), one.last)
        assertEquals(0, one.undo().setsDone)
    }

    @Test
    fun `the last set can be corrected, and then nobody says the watch counted it`() {
        val made = workout(exercise("bench")).complete(5, isCounted = true)
        assertEquals(DoneSet("bench", 1, weight = 62.5, reps = 8, at = 5, counted = true), made.fixLast(weight = 62.5).lastDone)
        val fixed = made.fixLast(reps = 7)
        assertEquals(7, fixed.lastDone!!.reps)
        assertEquals(false, fixed.lastDone!!.counted)
        assertEquals("a set has at least one", 1, made.fixLast(reps = 0).lastDone!!.reps)
        assertEquals("the rest goes on", made.restUntil, fixed.restUntil)
    }

    @Test
    fun `skip leaves the exercise for the end and jumping goes straight to it`() {
        val workout = workout(exercise("bench", 1), exercise("fly", 1), exercise("dip", 1))
        assertEquals(1, workout.skip().now?.exercise)
        assertEquals(0, workout.skip().complete(0).now?.exercise)
        assertEquals(2, workout.jumpTo(2).now?.exercise)
        assertEquals(workout, workout.jumpTo(9))
    }

    @Test
    fun `a pause stops the clock and the rest`() {
        val resting = workout(exercise("bench")).complete(11_000)
        val back = resting.pause(21_000).resume(81_000)
        assertEquals(80, back.restLeft(81_000))
        assertEquals(20, back.seconds(81_000))
        assertEquals(20, resting.pause(21_000).seconds(500_000))
    }

    @Test
    fun `a paused rest does not run out`() {
        val resting = workout(exercise("bench")).complete(10_000).pause(20_000)
        assertEquals(80, resting.restLeft(20_000))
        assertEquals(80, resting.restLeft(500_000))
        assertEquals(80, resting.resume(500_000).restLeft(500_000))
    }

    @Test
    fun `what is left goes in the order it will be done`() {
        val workout = workout(exercise("bench", 3), exercise("fly", 2), exercise("curl", 1))
        assertEquals(listOf(0 to 3, 1 to 2, 2 to 1), workout.upcoming)
        assertEquals(listOf(0 to 2, 1 to 2, 2 to 1), workout.complete(10_000).upcoming)
        assertEquals(listOf(1 to 2, 0 to 3, 2 to 1), workout.jumpTo(1).upcoming)
        assertEquals(emptyList<Pair<Int, Int>>(), workout(exercise("bench", 1)).complete(10_000).upcoming)
    }

    @Test
    fun `rest can be moved and never goes below zero`() {
        val resting = workout(exercise("bench")).complete(0)
        assertEquals(105, resting.moveRest(15, 0).restLeft(0))
        assertEquals(105, resting.moveRest(15, 0).restTotal)
        assertNull(resting.moveRest(-15, 80_000).restUntil)
    }

    @Test
    fun `finishing keeps only what was done, in order, with the pulse`() {
        val workout = workout(exercise("bench", 2), exercise("fly", 2)).jumpTo(1).complete(10_000).beat(120).beat(140).jumpTo(0).complete(20_000)
        val done = workout.finish(61_000)!!
        assertEquals(listOf("bench", "fly"), done.sets.map { it.exerciseId })
        assertEquals(130, done.averagePulse)
        assertEquals(140, done.topPulse)
        assertEquals(60, done.seconds)
        assertEquals(960.0, done.kilos, 0.0)
    }

    @Test
    fun `it survives being written down half way`() {
        val workout = workout(exercise("bench", 2, "s"), exercise("fly", 2, "s")).complete(10_000).effort(1).beat(128)
        val read = WatchJson.decodeFromString(WatchWorkout.serializer(), WatchJson.encodeToString(WatchWorkout.serializer(), workout))
        assertEquals(workout, read)
        assertEquals(workout.now, read.now)
    }

    @Test
    fun `a plan from a newer phone still opens`() {
        val plan = WatchJson.decodeFromString(WatchPlan.serializer(), """{"sentAt":5,"somethingNew":true,"routines":[{"id":"r","name":"Push","color":1,"figure":"f"}],"todayId":"r"}""")
        assertEquals("Push", plan.today?.name)
        assertTrue(plan.asksEffort)
    }

    @Test
    fun `a pair of dumbbells counts twice, also in the summary`() {
        val raise = exercise("raise").copy(times = 2.0, isEach = true)
        val done = workout(raise).with(weight = 9.0, reps = 11).complete(5).finish(60_000)!!
        assertEquals(198.0, done.kilos, 0.0)
        assertEquals("one that comes from an older version is still counted as it was written", 99.0, done.copy(moved = null).kilos, 0.0)
    }

    @Test
    fun `a free workout grows with what is added, and never repeats an exercise`() {
        val first = WatchWorkout.free("w", "Free", 0, exercise("bench", 1, "old"), 90, 1_000)
        assertNull(first.routineId)
        assertNull("alone it is no superset", first.exercise!!.superset)
        val over = first.complete(10_000)
        assertNull(over.now)
        val more = over.add(exercise("fly", 2, "old"))
        assertEquals(SetAt(1, 0), more.now)
        assertNull(more.exercise!!.superset)
        assertEquals(more, more.add(exercise("bench", 3)))
        assertEquals(more, more.add(exercise("empty", 0)))
    }

    @Test
    fun `one more set goes with the numbers of the last one done`() {
        val over = workout(exercise("bench", 2), exercise("fly", 1)).with(weight = 70.0, reps = 5).complete(10_000).with(weight = 72.5, reps = 4).complete(20_000)
        assertEquals(0, over.growing)
        val more = over.oneMore(0)
        assertEquals("it goes to it", SetAt(0, 2), more.now)
        assertEquals(WatchSet(3, weight = 72.5, reps = 4), more.set)
        assertEquals("and the rest goes on", over.restUntil, more.restUntil)
        assertEquals(SetAt(1, 0), more.complete(30_000).now)
        assertEquals(over, over.oneMore(9))
    }

    @Test
    fun `what can be added on the watch starts with the latest, without repeats`() {
        val plan = WatchPlan(0, listOf(WatchRoutine("r", "Push", 0, "PressFlatBb", exercises = listOf(exercise("bench"), exercise("fly"), exercise("none", 0)))), recentExercises = listOf(exercise("curl"), exercise("bench", 5)))
        assertEquals(listOf("curl" to 3, "bench" to 5, "fly" to 3), plan.pickable.map { it.id to it.sets.size })
    }
}
