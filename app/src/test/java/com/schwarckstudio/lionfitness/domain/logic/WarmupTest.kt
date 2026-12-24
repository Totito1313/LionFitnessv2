package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WarmupTest {
    private val plates = listOf(1.25, 2.5, 5.0, 10.0, 20.0)

    private fun steps(kilos: Double, equipment: String? = "barbell", bar: Double = 20.0, plates: List<Double> = this.plates) = warmupFor(kilos, equipment, bar, plates).map { it.kilos to it.reps }

    @Test
    fun `it climbs from the bar with weights that can be loaded`() {
        assertEquals(listOf(20.0 to 10, 37.5 to 5, 50.0 to 3, 62.5 to 2), steps(72.5))
        assertEquals("with only big plates the jumps are the ones there are", listOf(20.0 to 10, 60.0 to 5, 80.0 to 3, 100.0 to 2), steps(120.0, plates = listOf(10.0, 20.0)))
    }

    @Test
    fun `a light weight needs little or nothing`() {
        assertEquals(emptyList<Pair<Double, Int>>(), steps(20.0))
        assertTrue(steps(30.0).size <= 2)
        assertEquals("nothing is known about how it is done", emptyList<Pair<Double, Int>>(), steps(80.0, equipment = null))
        assertEquals(emptyList<Pair<Double, Int>>(), steps(20.0, equipment = "body weight"))
    }

    @Test
    fun `a machine or dumbbells take two`() {
        assertEquals(listOf(30.0 to 10, 45.0 to 5), steps(60.0, equipment = "cable"))
        assertEquals(listOf(12.0 to 10, 18.0 to 5), steps(24.0, equipment = "dumbbell"))
    }

    @Test
    fun `it always goes up and never reaches the working weight`() {
        listOf("barbell", "dumbbell", "cable").forEach { equipment ->
            (5..200 step 5).forEach { kilos ->
                val all = steps(kilos.toDouble(), equipment).map { it.first }
                assertEquals("$equipment $kilos", all.sorted().distinct(), all)
                assertTrue("$equipment $kilos $all", all.all { it <= kilos * 0.9 })
            }
        }
    }

    private fun exercise(id: String, target: String, done: Boolean = false, type: SetType = SetType.NORMAL, superset: String? = null, measure: Measure = Measure.WEIGHT) =
        ActiveWorkoutExercise(id, id, target = target, measure = measure, supersetId = superset, sets = listOf(ActiveWorkoutSet(exerciseId = id, setNumber = 1, type = type, weight = 60.0, reps = 8, isCompleted = done)))

    @Test
    fun `it is offered only for what is still cold`() {
        val bench = exercise("bench", "chest")
        assertTrue(wantsWarmup(listOf(bench), bench))
        assertTrue("legs do not warm up the chest", wantsWarmup(listOf(exercise("squat", "quads", done = true), bench), bench))
        assertFalse("another one already worked it", wantsWarmup(listOf(exercise("fly", "chest", done = true), bench), bench))
        assertFalse("it has its own", exercise("bench", "chest", type = SetType.WARMUP).let { wantsWarmup(listOf(it), it) })
        assertFalse("already started", exercise("bench", "chest", done = true).let { wantsWarmup(listOf(it), it) })
        assertFalse(exercise("bench", "chest", superset = "a").let { wantsWarmup(listOf(it), it) })
        assertFalse(exercise("plank", "abs", measure = Measure.TIME).let { wantsWarmup(listOf(it), it) })
    }
}
