package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lo que se dice con frases, y las cuentas del descanso, el equilibrio y el volumen que las acompañan. */
class HighlightsTest {
    private val from = TODAY.minusWeeks(5)
    private fun day(ago: Long) = TODAY.minusDays(ago)

    @Test
    fun `rest counts from the last whole set`() {
        val last = listOf(
            workoutOn(day(1), lifted("press", 60.0, 8, sets = 1, parts = "CHEST_MIDDLE ~TRICEPS_LATERAL")),
            workoutOn(day(4), lifted("press", 60.0, 8, sets = 3, parts = "CHEST_MIDDLE ~TRICEPS_LATERAL")),
            workoutOn(day(9), lifted("sentadilla", 90.0, 5, parts = "VASTUS_LATERALIS"))
        ).lastTrained()

        assertEquals(1, last.daysSince(Muscle.CHEST, TODAY))
        assertEquals("half a set is not training it", 4, last.daysSince(Muscle.TRICEPS, TODAY))
        assertNull(last.daysSince(Muscle.CALVES, TODAY))
        assertEquals(BodyZone.LEGS to 9, last.longestRest(TODAY))
        assertEquals(listOf(RestState.Never, RestState.Recent, RestState.Some, RestState.Idle), listOf(null, 2, 3, 7).map { RestState.of(it) })
    }

    @Test
    fun `balance counts each set once and says how many are missing`() {
        val press = lifted("press", 60.0, 8, sets = 10, parts = "CHEST_MIDDLE ~DELT_FRONT ~TRICEPS_LATERAL")
        val (push, legs) = balancesOf(listOf(workoutOn(day(3), press, lifted("remo", 60.0, 8, sets = 2, parts = "RHOMBOIDS ~BICEPS_LONG")), workoutOn(day(40), press)), TODAY)

        assertEquals(10f to 2f, push.first to push.second)
        assertTrue(push.isKnown && !push.isEven && !push.isFirstShort)
        assertEquals("with five more they are 10 and 7", 5, push.missing)
        assertFalse("nothing to say about legs", legs.isKnown)
        assertEquals(0, Balance(BalancePair.PushPull, 12f, 8f).missing)
    }

    @Test
    fun `volume is compared with the biggest thing that fits a few times`() {
        assertEquals(HeavyThing.Excavator to 3, HeavyThing.of(66_786.0))
        assertEquals(HeavyThing.RaceCar to 5, HeavyThing.of(3_873.0))
        assertEquals(HeavyThing.Fridge to 3, HeavyThing.of(300.0))
        assertEquals(HeavyThing.Lion to 3, HeavyThing.of(570.0))
        assertEquals("one is enough when nothing else fits", HeavyThing.Bicycle to 1, HeavyThing.of(20.0))
        assertNull(HeavyThing.of(10.0))
        assertTrue("from lighter to heavier", HeavyThing.entries.zipWithNext().all { (one, next) -> one.kilos < next.kilos })
        assertEquals(listOf(HeavyThing.Bicycle, HeavyThing.Fridge, HeavyThing.Lion, HeavyThing.Motorcycle), HeavyThing.optionsFor(300.0))
    }

    @Test
    fun `the average counts the weeks there are`() {
        assertEquals(3.0, workoutsPerWeek(listOf(0L, 2L, 4L, 7L, 9L, 13L).map(::day), TODAY), 0.001)
        assertEquals("two in the first days are two a week", 2.0, workoutsPerWeek(listOf(day(0), day(1)), TODAY), 0.001)
        assertEquals("a long break counts", 1.0 / 12, workoutsPerWeek(listOf(day(0), day(300)), TODAY), 0.001)
        assertEquals(0.0, workoutsPerWeek(emptyList(), TODAY), 0.0)
    }

    @Test
    fun `what happened is told from what matters most`() {
        val reports = listOf(
            workoutOn(day(1), lifted("lf_barbell_bench_press_medium_grip", 66.0, 5, parts = "CHEST_MIDDLE", record = true)),
            workoutOn(day(12), lifted("lf_barbell_squat", 100.0, 5, parts = "VASTUS_LATERALIS")),
            workoutOn(day(20), lifted("lf_barbell_bench_press_medium_grip", 60.0, 5, parts = "CHEST_MIDDLE"))
        )
        val told = Highlights.of(reports, liftsOf(reports, from, TODAY), measured(BodyMetric.WEIGHT, 30L to 80.6, 0L to 78.4), from, TODAY)

        assertEquals("lf_barbell_bench_press_medium_grip", (told[0] as Highlight.Rising).lift.exercise.exerciseId)
        val crossed = told[1] as Highlight.WeightAndStrength
        assertEquals(-2.2, crossed.weight, 0.001)
        assertEquals(10.0, crossed.strength, 0.001)
        assertEquals(Highlight.Resting(BodyZone.LEGS, 12), told[2])
        assertEquals(1, (told[3] as Highlight.Records).count)
    }

    @Test
    fun `after a long break the only rest worth telling is that one`() {
        val reports = listOf(workoutOn(day(10), lifted("press", 60.0, 5, parts = "CHEST_MIDDLE")), workoutOn(day(30), lifted("sentadilla", 60.0, 5, parts = "VASTUS_LATERALIS")))
        assertEquals(listOf<Highlight>(Highlight.Away(10)), Highlights.of(reports, emptyList(), emptyList(), from, TODAY))
        assertTrue(Highlights.of(emptyList(), emptyList(), emptyList(), from, TODAY).isEmpty())
    }
}
