package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.DoneSet
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.packed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchPlansTest {
    private fun asked(number: Int, min: Int, max: Int?, kilos: Double?, type: SetType = SetType.NORMAL) =
        RoutineSetEntity(routineId = "r", exerciseId = "a", setNumber = number, type = type, repsType = if (max == null) RepsTargetType.FIXED else RepsTargetType.RANGE, repsMin = min, repsMax = max, targetWeight = kilos)
    private fun made(number: Int, kilos: Double, reps: Int, type: SetType = SetType.NORMAL) = WorkoutSetEntity(sessionId = "s", exerciseId = "a", setNumber = number, type = type, weight = kilos, reps = reps)
    private fun watch(sets: List<RoutineSetEntity>, last: List<WorkoutSetEntity> = emptyList(), measure: Measure = Measure.WEIGHT) =
        RoutineLook("r", "Empuje", exercises = listOf(PlannedLine("a", "Press de banca con barra", BodyWork.ofMuscles(mapOf(Muscle.CHEST to 1f, Muscle.TRICEPS to 0.5f)), measure, sets)))
            .forWatch(1, "PressFlatBb", isWoman = false, isBack = false, shortNames = mapOf("Press de banca con barra" to "Press de banca")) { WatchFacts(null, "PressFlatBb", last, 2.5, 20.0) }

    @Test
    fun `the routine decides, and the last time fills what it does not say`() {
        val sets = watch(listOf(asked(1, 6, 8, 67.5), asked(2, 6, 8, null), asked(3, 0, null, null)), listOf(made(1, 60.0, 8), made(2, 62.5, 7), made(3, 55.0, 10))).exercises.single().sets
        assertEquals(listOf(67.5, 62.5, 55.0), sets.map { it.weight })
        assertEquals(listOf(6, 6, 10), sets.map { it.reps })
        assertEquals(listOf("6-8", "6-8", null), sets.map { it.asked })
    }

    @Test
    fun `a warm up is compared with a warm up`() {
        val sets = watch(listOf(asked(1, 10, null, null, SetType.WARMUP), asked(2, 8, null, null)), listOf(made(1, 80.0, 8))).exercises.single().sets
        assertEquals(listOf(0.0, 80.0), sets.map { it.weight })
        assertEquals("WARMUP", sets.first().type)
    }

    @Test
    fun `it lights up what it trains and uses the short name`() {
        val routine = watch(listOf(asked(1, 8, null, 60.0)))
        assertEquals("Press de banca", routine.exercises.single().name)
        assertEquals(1f, routine.parts["CHEST_MIDDLE"])
        assertTrue(routine.parts.getValue("TRICEPS_LONG") in 0.1f..0.9f)
        assertNull(routine.parts["CALF_OUTER"])
        val exercise = routine.exercises.single()
        assertEquals("each exercise carries its own muscles", 1f, exercise.parts["CHEST_MIDDLE"])
        assertFalse(exercise.isBack)
    }

    @Test
    fun `on its own it asks for what was done last time, without the warm up`() {
        val last = listOf(made(1, 40.0, 10, SetType.WARMUP), made(2, 60.0, 8), made(3, 62.5, 6))
        val alone = WatchFacts(null, "PressFlatBb", last, 2.5, 20.0).alone("a", "Press", Measure.WEIGHT, BodyWork.ofMuscles(mapOf(Muscle.CHEST to 1f)))
        assertEquals(listOf(Triple(1, 60.0, 8), Triple(2, 62.5, 6)), alone.sets.map { Triple(it.number, it.weight, it.reps) })
        assertNull(alone.superset)
    }

    @Test
    fun `the name of the watch goes without its pairing code`() {
        assertEquals(listOf("Galaxy Watch9", "Pixel Watch 4", "Mi reloj (azul)", "(AB12)"), listOf("Galaxy Watch9 (AB12)", "Pixel Watch 4", "Mi reloj (azul)", "(AB12)").map(::watchName))
    }

    @Test
    fun `a big plan fits in one message`() {
        val one = watch(List(5) { asked(it + 1, 6, 8, 67.5) })
        val routine = one.copy(exercises = List(8) { one.exercises.single().copy(id = "lf_barbell_bench_press_medium_grip_$it") })
        val bytes = packed(WatchJson.encodeToString(WatchPlan.serializer(), WatchPlan(1, List(24) { routine.copy(id = "$it") })))
        assertTrue("${bytes.size} bytes", bytes.size < 50_000)
    }

    @Test
    fun `what comes back keeps the pulse, the record and who counted`() {
        val done = DoneOnWatch("w", "r", "Empuje", 1, 2, 60, listOf(DoneSet("a", 1, weight = 60.0, reps = 8, pulse = 131, counted = true), DoneSet("gone", 1, weight = 10.0, reps = 5), DoneSet("a", 2, weight = 62.5, reps = 8, rpe = 8f)))
        val sets = done.setsFor(setOf("a"), records = setOf(2))
        assertEquals(listOf(60.0, 62.5), sets.map { it.weight })
        assertEquals(listOf(true, false), sets.map { it.countedByWatch })
        assertEquals(listOf(false, true), sets.map { it.isPersonalRecord })
        assertEquals(131, sets.first().heartRateAtCompletion)
        assertEquals("w", sets.first().sessionId)
    }
}
