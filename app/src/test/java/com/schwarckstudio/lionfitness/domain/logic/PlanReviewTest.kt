package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanReviewTest {

    private fun line(id: String, day: Int, sets: Int, target: String, vararg helpers: String) = TrainedSets(id, id, day, sets, bodyWork(target, secondary = helpers.toList()))
    private fun option(id: String, target: String, times: Int = 0) = ExerciseOption(id, id, times, bodyWork(target))
    private val goals = mapOf(Muscle.CHEST to SetGoal(10, 20), Muscle.LATS to SetGoal(10, 20), Muscle.ABDOMINALS to SetGoal(6, 14))

    // Lunes, empuje; martes, tirón; jueves, pierna
    private val week = listOf(line("bench", 0, 6, "chest", "triceps"), line("pulldown", 1, 10, "lats", "biceps"), line("squat", 3, 8, "quads"), line("leg press", 3, 6, "quads"))

    @Test
    fun `what is short comes first and gets a fix on a day that lets it rest`() {
        val review = reviewPlan(week, goals, listOf(option("flyes", "chest", 3), option("bench", "chest", 9), option("plank", "abs")))

        assertEquals(listOf(Muscle.ABDOMINALS, Muscle.CHEST, Muscle.LATS), review.muscles.map { it.muscle })
        assertEquals(2, review.short)
        val (abs, chest) = review.fixes
        assertEquals("never trained: the lightest day", Triple("plank", 0, 3), Triple(abs.exercise.id, abs.day, abs.sets))
        assertEquals("not the exercise it already has, nor the day after", Triple("flyes", 3, 3), Triple(chest.exercise.id, chest.day, chest.sets))
        assertEquals(9f, chest.after)
    }

    @Test
    fun `nothing is proposed when no exercise fits`() {
        assertTrue(reviewPlan(week, goals, emptyList()).fixes.isEmpty())
        assertEquals("the only one is already there that day", emptyList<PlanFix>(), reviewPlan(listOf(line("bench", 0, 6, "chest")), goals - Muscle.ABDOMINALS - Muscle.LATS, listOf(option("bench", "chest"))).fixes)
    }

    @Test
    fun `many sets of a big zone on a single day are worth a word`() {
        val warnings = reviewPlan(week, goals, emptyList()).warnings
        assertTrue(PlanWarning.OneDay(BodyZone.LEGS, 3, 14) in warnings)
        assertFalse("six sets of chest on one day are fine", warnings.any { it is PlanWarning.OneDay && it.zone == BodyZone.CHEST })
        assertFalse("split in two days", reviewPlan(week.map { if (it.exerciseId == "leg press") it.copy(day = 5) else it }, goals, emptyList()).warnings.any { it is PlanWarning.OneDay && it.zone == BodyZone.LEGS })
    }

    @Test
    fun `the same muscle two hard days in a row, also from Sunday to Monday`() {
        fun chestOn(vararg days: Int) = reviewPlan(days.map { line("bench $it", it, 6, "chest") }, goals, emptyList()).warnings.filterIsInstance<PlanWarning.NoRest>()
        assertEquals(listOf(PlanWarning.NoRest(Muscle.CHEST, 2)), chestOn(2, 3))
        assertEquals(listOf(PlanWarning.NoRest(Muscle.CHEST, 6)), chestOn(0, 6))
        assertEquals(emptyList<PlanWarning.NoRest>(), chestOn(0, 2))
    }

    @Test
    fun `an empty week has nothing to say`() = assertEquals(PlanReview(), reviewPlan(emptyList(), goals, listOf(option("plank", "abs"))))
}
