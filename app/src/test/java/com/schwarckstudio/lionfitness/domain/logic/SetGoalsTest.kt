package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetGoalsTest {

    private val suggested = SetGoals.read(null)

    @Test
    fun `only what the person changed is saved`() {
        assertNull(SetGoals.write(suggested))
        val own = suggested + (Muscle.CHEST to SetGoal(12, 18)) + (Muscle.FOREARMS to SetGoal(0, 0))

        assertEquals("CHEST:12-18,FOREARMS:0-0", SetGoals.write(own))
        assertEquals(own, SetGoals.read("CHEST:12-18,FOREARMS:0-0"))
    }

    @Test
    fun `a goal that makes no sense stays as suggested`() {
        assertEquals(suggested, SetGoals.read("CHEST:20-10,LATS:muchas,NADA:1-2,QUADS,,TRICEPS:4"))
        assertEquals(SetGoal(5, SetGoals.MOST), SetGoals.read("CHEST:5-900")[Muscle.CHEST])
    }

    @Test
    fun `being inside the zone includes both ends`() {
        val goal = SetGoal(10, 20)

        assertEquals(GoalState.Short to 0.5f, GoalProgress(Muscle.CHEST, 9.5f, goal).let { it.state to it.away })
        assertEquals(GoalState.Within to 0f, GoalProgress(Muscle.CHEST, 10f, goal).let { it.state to it.away })
        assertEquals(GoalState.Within, GoalProgress(Muscle.CHEST, 20f, goal).state)
        assertEquals(GoalState.Over to 3f, GoalProgress(Muscle.CHEST, 23f, goal).let { it.state to it.away })
    }

    @Test
    fun `the furthest from its goal goes first and what is not followed is not there`() {
        val week = listOf(sets("press", 5, "CHEST_MIDDLE"), sets("jalón", 9, "LATISSIMUS"), sets("curl", 40, "BICEPS_LONG"))
        val progress = SetGoals.progress(week, mapOf(Muscle.CHEST to SetGoal(10, 20), Muscle.LATS to SetGoal(10, 20), Muscle.BICEPS to SetGoal(8, 16), Muscle.CALVES to SetGoal(0, 0)))

        assertEquals(listOf(Muscle.BICEPS, Muscle.CHEST, Muscle.LATS), progress.map { it.muscle })
    }

    @Test
    fun `advice goes to the forgotten part and to what the person already knows`() {
        val week = listOf(sets("press", 6, "CHEST_MIDDLE CHEST_LOWER ~TRICEPS_LATERAL"))
        val options = listOf(
            option("plano", 9, "CHEST_MIDDLE CHEST_LOWER"), option("inclinado", 0, "CHEST_UPPER ~CHEST_MIDDLE"), option("inclinado con mancuernas", 2, "CHEST_UPPER"),
            option("fondos", 5, "TRICEPS_LATERAL ~CHEST_LOWER")
        )
        val advice = adviceFor(Muscle.CHEST, week, options)

        assertEquals(MusclePart.CHEST_UPPER, advice.forgotten)
        assertEquals(listOf("inclinado con mancuernas", "inclinado", "plano"), advice.exercises.map { it.id })
    }

    @Test
    fun `no part is forgotten when it is not known or all are even`() {
        val options = listOf(option("plano", 1, "CHEST_MIDDLE"), option("inclinado", 0, "CHEST_UPPER"))

        assertNull(adviceFor(Muscle.CHEST, emptyList(), options).forgotten)
        assertNull(adviceFor(Muscle.CHEST, listOf(sets("press", 4, "CHEST_MIDDLE"), TrainedSets("mío", "Mío", 0, 3, bodyWork("chest"))), options).forgotten)
        assertTrue(adviceFor(Muscle.CALVES, emptyList(), options).exercises.isEmpty())
    }

    private fun sets(id: String, count: Int, parts: String) = TrainedSets(id, id, 0, count, bodyWork(null, parts = parts))
    private fun option(id: String, times: Int, parts: String) = ExerciseOption(id, id, times, bodyWork(null, parts = parts))
}
