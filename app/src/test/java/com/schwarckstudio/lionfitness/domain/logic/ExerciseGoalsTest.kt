package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Mark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseGoalsTest {
    private val goal = ExerciseGoal(100.0, 5)

    @Test
    fun `it is met with that weight and those reps, or more, in the same set`() {
        assertTrue(goal.standing(listOf(Mark(100.0, 5))).isMet)
        assertTrue(goal.standing(listOf(Mark(105.0, 6))).isMet)
        assertFalse("the weight one day and the reps another", goal.standing(listOf(Mark(100.0, 3), Mark(80.0, 8))).isMet)
    }

    @Test
    fun `it says what is missing the way one would`() {
        assertEquals(12.5, goal.standing(listOf(Mark(87.5, 5), Mark(80.0, 8))).kilosLeft, 0.0)
        val lifted = goal.standing(listOf(Mark(100.0, 3)))
        assertEquals(2 to 0.0, lifted.repsLeft to lifted.kilosLeft)
    }

    @Test
    fun `the way there grows with the best set and never says done before it is`() {
        val little = goal.standing(listOf(Mark(60.0, 5))).share
        val more = goal.standing(listOf(Mark(60.0, 5), Mark(90.0, 5))).share
        assertTrue("$little $more", little < more && more < 1f)
        assertEquals(0f, goal.standing(emptyList()).share)
        assertTrue(goal.standing(listOf(Mark(20.0, 60))).share < 0.5f)
    }

    @Test
    fun `with body weight only the reps count`() {
        val pullUps = ExerciseGoal(0.0, 15)
        assertEquals(5, pullUps.standing(listOf(Mark(0.0, 10))).repsLeft)
        assertTrue(pullUps.standing(listOf(Mark(0.0, 15))).isMet)
    }
}
