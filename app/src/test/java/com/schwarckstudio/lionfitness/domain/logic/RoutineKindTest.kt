package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import org.junit.Assert.assertEquals
import org.junit.Test

class RoutineKindTest {

    private fun line(sets: Int, target: String, vararg helpers: String) = bodyWork(target, secondary = helpers.toList()) to sets

    @Test
    fun `a routine is about what it trains the most`() {
        assertEquals(RoutineKind.Push, kindOf(listOf(line(6, "chest", "triceps", "delts"), line(3, "delts"), line(3, "triceps"))))
        assertEquals(RoutineKind.Pull, kindOf(listOf(line(6, "lats", "biceps"), line(3, "biceps"))))
        assertEquals(RoutineKind.Legs, kindOf(listOf(line(3, "quads", "glutes", "lower back"), line(3, "hamstrings", "glutes", "lower back"), line(3, "calves"))))
    }

    @Test
    fun `one exercise from the other half does not make it full body`() {
        assertEquals("a deadlift on back day", RoutineKind.Pull, kindOf(listOf(line(9, "lats", "biceps"), line(3, "biceps"), line(3, "glutes", "hamstrings", "lower back"))))
        assertEquals(RoutineKind.Full, kindOf(listOf(line(4, "quads", "glutes"), line(4, "chest", "triceps"), line(4, "lats", "biceps"), line(2, "abs"))))
    }

    @Test
    fun `on a tie the abs win because fewer sets are done of them`() {
        assertEquals(RoutineKind.Core, kindOf(listOf(line(3, "lats", "biceps"), line(3, "abs"))))
    }

    @Test
    fun `without a muscle to name it is about nothing in particular`() {
        assertEquals(RoutineKind.Other, kindOf(emptyList()))
        assertEquals("only cardio", RoutineKind.Other, kindOf(listOf(BodyWork() to 1)))
        assertEquals("nothing planned yet", RoutineKind.Other, kindOf(listOf(line(0, "chest"))))
    }

    @Test
    fun `the drawing keeps the hardest a muscle works in any exercise`() {
        val shape = listOf(bodyWork("chest", secondary = listOf("triceps")), bodyWork("triceps")).strongest()
        assertEquals(mapOf(Muscle.CHEST to 1f, Muscle.TRICEPS to 1f), shape.muscles)
    }
}
