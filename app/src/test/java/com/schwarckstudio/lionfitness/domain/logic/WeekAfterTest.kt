package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeekAfterTest {
    // TODAY's week starts on its Monday: what was done before it does not count
    private val goals = SetGoals.read(null)
    private val monday = TODAY.minusDays(TODAY.dayOfWeek.value - 1L)
    private val chest = "CHEST_MIDDLE ~DELT_FRONT ~TRICEPS_LATERAL"

    @Test
    fun `it adds today to what the week already had`() {
        val today = workoutOn(monday.plusDays(4), lifted("bench", 60.0, 8, 6, chest))
        val before = workoutOn(monday, lifted("fly", 15.0, 12, 3, "CHEST_MIDDLE"))
        val old = workoutOn(monday.minusDays(1), lifted("bench", 60.0, 8, 9, chest))
        val later = workoutOn(monday.plusDays(5), lifted("bench", 60.0, 8, 9, chest))
        val week = weekAfter(today, listOf(today, before, old, later), goals)
        val row = week.first()
        assertEquals(listOf<Any>(Muscle.CHEST, 3f, 6f), listOf(row.muscle, row.before, row.added))
        assertEquals("the ones helping count half", 3f, week.first { it.muscle == Muscle.TRICEPS }.added, 0f)
        assertFalse(week.any { it.muscle == Muscle.QUADS })
    }

    @Test
    fun `a goal is met when the week reaches it`() {
        val today = workoutOn(monday, lifted("bench", 60.0, 8, 12, chest))
        val row = weekAfter(today, listOf(today), goals).first { it.muscle == Muscle.CHEST }
        assertTrue(row.isMet)
        assertEquals(1f, row.share, 0f)
    }
}
