package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** La meta de peso, de qué fue el cambio y lo que se saca de la cinta. */
class BodyGoalTest {
    private fun weights(vararg values: Pair<Long, Double>) = measured(BodyMetric.WEIGHT, *values)
    private fun plan(goal: Double, vararg values: Pair<Long, Double>) = WeightGoal.planOf(goal, weights(*values), TODAY)!!

    @Test
    fun `the pace is the slope of the last four weeks`() {
        assertEquals(-0.7, WeightGoal.pace(weights(90L to 95.0, 21L to 82.1, 14L to 81.4, 7L to 80.7, 0L to 80.0), TODAY)!!, 0.001)
        assertNull("one is not a pace", WeightGoal.pace(weights(3L to 80.0), TODAY))
        assertNull("nor are two in the same week", WeightGoal.pace(weights(3L to 80.0, 0L to 79.0), TODAY))
        assertNull("nor are old ones", WeightGoal.pace(weights(60L to 80.0, 40L to 79.0), TODAY))
    }

    @Test
    fun `going down is judged against half to one percent a week`() {
        assertEquals(PaceState.Good, plan(76.0, 14L to 81.2, 0L to 80.0).state)
        assertEquals(PaceState.Slow, plan(76.0, 14L to 80.4, 0L to 80.0).state)
        assertEquals(PaceState.Fast, plan(76.0, 14L to 82.4, 0L to 80.0).state)
        assertEquals(PaceState.Away, plan(76.0, 14L to 79.0, 0L to 80.0).state)
        assertEquals(PaceState.Unknown, plan(76.0, 0L to 80.0).state)
        assertEquals(PaceState.Reached, plan(80.2, 14L to 79.0, 0L to 80.0).state)
    }

    @Test
    fun `going up is judged against a quarter to half a percent`() {
        assertEquals(PaceState.Good, plan(84.0, 14L to 79.4, 0L to 80.0).state)
        assertEquals(PaceState.Fast, plan(84.0, 14L to 78.6, 0L to 80.0).state)
        assertEquals(0.3, plan(84.0, 14L to 79.4, 0L to 80.0).speed!!, 0.001)
    }

    @Test
    fun `the pace is judged as it is read`() {
        // 0.84 a week reads as 0.8, and the advice as between 0.4 and 0.8
        val plan = plan(76.0, 14L to 81.68, 0L to 80.0)
        assertEquals(-0.8, plan.pace!!, 0.0)
        assertEquals(0.4..0.8, plan.advised)
        assertEquals(PaceState.Good, plan.state)
    }

    @Test
    fun `the arrival follows the pace and is not told when it is not coming`() {
        assertEquals(TODAY.plusDays(47), plan(76.0, 14L to 81.2, 0L to 80.0).arrival)
        assertNull(plan(76.0, 14L to 79.0, 0L to 80.0).arrival)
        assertNull("years away", plan(76.0, 14L to 80.02, 0L to 80.0).arrival)
        assertNull(WeightGoal.planOf(76.0, emptyList(), TODAY))
    }

    @Test
    fun `the change says how much of it was fat`() {
        fun kind(fromFat: Double, fromLean: Double, toFat: Double, toLean: Double) = CompositionChange(Composition(0, fromFat, fromLean), Composition(30, toFat, toLean)).kind

        assertEquals(ChangeKind.LostBoth, kind(18.0, 62.0, 16.0, 61.5))
        assertEquals(ChangeKind.LostFat, kind(18.0, 62.0, 16.0, 62.5))
        assertEquals(ChangeKind.LostLean, kind(18.0, 62.0, 18.2, 60.0))
        assertEquals(ChangeKind.GainedBoth, kind(18.0, 62.0, 18.5, 63.0))
        assertEquals(ChangeKind.GainedLean, kind(18.0, 62.0, 17.5, 64.0))
        assertEquals(ChangeKind.GainedFat, kind(18.0, 62.0, 20.0, 61.0))
        assertEquals(ChangeKind.Recomposed, kind(18.0, 62.0, 17.0, 63.0))
        assertEquals(ChangeKind.Same, kind(18.0, 62.0, 18.1, 62.1))
    }

    @Test
    fun `the change needs two measures two weeks apart and forgets the old ones`() {
        val points = listOf(Composition(0, 20.0, 60.0), Composition(300, 18.0, 61.0), Composition(340, 16.0, 62.0))
        assertEquals(300L, points.recentChange()!!.from.day)
        assertNull(points.take(1).recentChange())
        assertNull(listOf(Composition(300, 18.0, 61.0), Composition(310, 17.0, 61.0)).recentChange())
        assertNull(emptyList<Composition>().recentChange())
    }

    @Test
    fun `the tape gives the fat the navy formula gives`() {
        assertEquals(16.4, tapeFat(BodyForm.Male, 178.0, 38.0, 85.0, null)!!, 0.1)
        assertEquals(28.4, tapeFat(BodyForm.Female, 165.0, 32.0, 74.0, 98.0)!!, 0.1)
        assertNull("a woman needs her hips", tapeFat(BodyForm.Female, 165.0, 32.0, 74.0, null))
        assertNull("a neck wider than the waist", tapeFat(BodyForm.Male, 178.0, 90.0, 80.0, null))
    }

    @Test
    fun `the tape joins only measures of the same body`() {
        fun series(neckAgo: Long) = mapOf(BodyMetric.NECK to measured(BodyMetric.NECK, neckAgo to 38.0), BodyMetric.WAIST to measured(BodyMetric.WAIST, 0L to 85.0))
        assertTrue(tapeFat(BodyForm.Male, 178.0, series(10))!! > 0)
        assertNull(tapeFat(BodyForm.Male, 178.0, series(90)))
        assertNull(tapeFat(BodyForm.Male, null, series(10)))
        assertNull(tapeFat(BodyForm.Male, 178.0, mapOf(BodyMetric.WAIST to measured(BodyMetric.WAIST, 0L to 85.0))))
        assertEquals(0.47, waistToHeight(84.0, 178.0)!!, 0.01)
        assertNull(waistToHeight(84.0, null))
    }
}
