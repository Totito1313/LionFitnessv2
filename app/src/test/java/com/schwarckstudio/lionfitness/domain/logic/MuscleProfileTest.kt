package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleProfileTest {
    private val curl = "lf_barbell_curl"
    private val hammer = "lf_hammer_curls"
    private val biceps = "BICEPS_LONG ~BICEPS_SHORT"

    private fun profile(muscle: Muscle, vararg reports: WorkoutReport, weight: Double? = 80.0, arm: List<Pair<Long, Double>> = emptyList()): MuscleProfile {
        val all = reports.toList()
        return muscleProfileOf(
            muscle, all, SetGoals.read(null), mapOf(BodyMetric.ARM to measured(BodyMetric.ARM, *arm.toTypedArray())), Ranks.boardOf(all, BodyForm.Male, TODAY) { weight }, TODAY
        )
    }

    @Test
    fun `the week, the last day and the tape of a muscle`() {
        // Hoy es martes: lo de hace tres días ya es la semana pasada
        val found = profile(
            Muscle.BICEPS, workoutOn(TODAY, lifted(curl, 32.5, 10, sets = 4, parts = biceps)), workoutOn(TODAY.minusDays(3), lifted(curl, 30.0, 10, parts = biceps)),
            arm = listOf(30L to 37.0, 1L to 37.5)
        )

        assertEquals(4f, found.week.sets)
        assertEquals(SetGoals.suggested(Muscle.BICEPS), found.week.goal)
        assertEquals(TODAY, found.lastDay)
        assertEquals("Entreno", found.lastWorkout)
        assertEquals(listOf(37.0, 37.5), found.measures.map { it.value })
        assertEquals(listOf(MusclePart.BICEPS_LONG to 4f, MusclePart.BICEPS_SHORT to 2f), found.parts.filter { it.second > 0f })
    }

    @Test
    fun `the lift that gives the rank goes first with the set it came from`() {
        val found = profile(
            Muscle.BICEPS, workoutOn(TODAY, lifted(curl, 32.5, 10, parts = biceps), lifted(hammer, 14.0, 11, parts = biceps)), workoutOn(TODAY.minusDays(30), lifted(curl, 20.0, 5, parts = biceps))
        )

        assertEquals(listOf(true, false), found.lifts.map { it.givesRank })
        assertEquals(found.rank!!.lift.exercise.exerciseId, found.lifts.first().exercise.exerciseId)
        val best = found.lifts.first { it.exercise.exerciseId == curl }
        assertEquals("only its best day", 32.5 to 10, best.set.weight to best.set.reps)
        assertEquals(43.333, best.max, 0.001)
    }

    @Test
    fun `without a body weight there is no rank and pull-ups say nothing`() {
        val pullUps = workoutOn(TODAY, lifted("lf_pullups", 0.0, 10, parts = "LATISSIMUS", measure = Measure.BODYWEIGHT))

        assertEquals(106.667, profile(Muscle.LATS, pullUps).lifts.single().max, 0.001)
        val unknown = profile(Muscle.LATS, pullUps, weight = null)
        assertNull(unknown.rank)
        assertTrue(unknown.lifts.isEmpty())
        assertEquals("the sets still count", 3f, unknown.week.sets)
    }

    @Test
    fun `a muscle never trained is empty, not invented`() {
        val found = profile(Muscle.CALVES, workoutOn(TODAY, lifted(curl, 32.5, 10, parts = biceps)))

        assertNull(found.rank)
        assertNull(found.lastDay)
        assertEquals(0f, found.week.sets)
        assertTrue(found.lifts.isEmpty() && found.parts.isEmpty() && found.measures.isEmpty())
    }

    @Test
    fun `a tape measure knows its muscles`() {
        assertEquals(listOf(Muscle.BICEPS, Muscle.TRICEPS), BodyMetric.ARM.musclesBehind)
        assertTrue(BodyMetric.WEIGHT.musclesBehind.isEmpty())
        assertTrue("every perimeter has one", BodyMetric.PERIMETERS.all { it.musclesBehind.isNotEmpty() })
    }
}
