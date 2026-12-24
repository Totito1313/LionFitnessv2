package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.PlanWeek
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WeeklyItem
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneGlanceTest {
    // Un miércoles
    private val today = LocalDate.of(2026, 12, 23)
    private val monday = today.minusDays(2)
    private val push = RoutineLook("push", "Empuje")
    private val legs = RoutineLook("legs", "Pierna")
    private fun plans(done: List<Boolean>) = Plans(
        weekly = listOf(WeeklyItem("w", "Semana", isFavorite = false, isImported = false, isActive = true, week = PlanWeek(listOf(push, null, legs, null, push, null, null), done))), next = Upcoming(0, legs)
    )

    @Test
    fun `each day shows what was done, or what is still due`() {
        val glance = glanceOf(plans(listOf(true, false, false, false, false, false, false)), listOf(workoutOn(monday, lifted("bench", 60.0, 8))), today)
        assertEquals(listOf(true, false, false, false, false, false, false), glance.days.map { it.isDone })
        assertEquals(listOf("legs", "push"), glance.days.drop(1).mapNotNull { it.routine?.id })
        assertEquals(2, glance.today)
        assertEquals(1 to 3, glance.workouts to glance.planned)
        assertEquals("legs", glance.next!!.what.id)
    }

    @Test
    fun `a day of the plan done on another one is no longer due`() {
        val glance = glanceOf(plans(listOf(true, false, false, false, false, false, false)), listOf(workoutOn(monday.plusDays(1), lifted("bench", 60.0, 8))), today)
        assertNull(glance.days[0].routine)
        assertTrue(glance.days[1].isDone)
    }

    @Test
    fun `without a plan it only tells what was done`() {
        val glance = glanceOf(Plans(), listOf(workoutOn(today, lifted("bench", 60.0, 8))), today)
        assertNull(glance.planned)
        assertNull(glance.next)
        assertEquals(1, glance.streak)
    }
}
