package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.util.weekStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZonesTest {
    private val monday = TODAY.weekStart()

    @Test
    fun `a zone is as far as the average of its muscles and one cannot cover for another`() {
        val goals = mapOf(Muscle.BICEPS to SetGoal(5, 10), Muscle.TRICEPS to SetGoal(5, 10), Muscle.FOREARMS to SetGoal(0, 0), Muscle.CHEST to SetGoal(10, 20))
        val week = listOf(workoutOn(monday, lifted("curl", 20.0, 10, 10, "BICEPS_LONG"))).trainedIn(monday)
        val share = week.goalShare(goals)
        assertEquals(0.5f, share.getValue(BodyZone.ARMS), 0.001f)
        assertEquals(0f, share.getValue(BodyZone.CHEST), 0f)
        assertNull("nobody asked for anything there", share[BodyZone.LEGS])
    }

    @Test
    fun `what was trained goes before what was not touched`() {
        val progress = listOf(
            GoalProgress(Muscle.CHEST, 0f, SetGoal(10, 20)), GoalProgress(Muscle.LATS, 3f, SetGoal(10, 20)), GoalProgress(Muscle.QUADS, 9f, SetGoal(10, 20)),
            GoalProgress(Muscle.BICEPS, 12f, SetGoal(8, 16))
        )
        assertEquals(listOf(Muscle.QUADS, Muscle.LATS, Muscle.BICEPS, Muscle.CHEST), progress.asSeenInWeek().map { it.muscle })
    }

    @Test
    fun `a ratio needs both measures from around the same time`() {
        val series = mapOf(
            BodyMetric.SHOULDERS to measured(BodyMetric.SHOULDERS, 90L to 118.0, 2L to 121.0), BodyMetric.WAIST to measured(BodyMetric.WAIST, 88L to 88.0, 1L to 84.0),
            BodyMetric.HIPS to measured(BodyMetric.HIPS, 40L to 100.0)
        )
        val ratio = ratiosOf(series).single()
        assertEquals(RatioKind.ShoulderWaist, ratio.kind)
        assertEquals(1.4405, ratio.value, 0.0001)
        assertEquals(1.3409, ratio.before!!, 0.0001)
        assertTrue(ratiosOf(emptyMap()).isEmpty())
    }
}
