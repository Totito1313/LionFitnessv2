package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HomeRulesTest {
    // Miércoles
    private val today = LocalDate.of(2026, 12, 16)
    private val lifted = listOf(
        LocalDate.of(2026, 12, 14) to 100.0, LocalDate.of(2026, 12, 16) to 50.0,
        LocalDate.of(2026, 12, 7) to 80.0, LocalDate.of(2026, 12, 9) to 20.0, LocalDate.of(2026, 12, 12) to 300.0,
        LocalDate.of(2026, 11, 24) to 7.0, LocalDate.of(2026, 10, 1) to 9.0
    )

    @Test
    fun `each week adds up, with zero in the ones without training`() {
        assertEquals(listOf(7.0, 0.0, 400.0, 150.0), lifted.sumByWeek(today, 4, { it.first }, { it.second }))
        assertEquals(listOf(0.0, 0.0), emptyList<Pair<LocalDate, Double>>().sumByWeek(today, 2, { it.first }, { it.second }))
    }

    @Test
    fun `last week counts only up to the same day`() {
        assertEquals(100.0, lifted.sumLastWeekSoFar(today, { it.first }, { it.second }), 0.0)
        assertEquals(400.0, lifted.sumLastWeekSoFar(today.plusDays(4), { it.first }, { it.second }), 0.0)
    }

    @Test
    fun `there is no percentage against nothing`() {
        assertEquals(50, changePercent(150.0, 100.0))
        assertEquals(-25, changePercent(75.0, 100.0))
        assertNull(changePercent(75.0, 0.0))
    }

    @Test
    fun `the first steps go in order and leave when they are done`() {
        val start = FirstSteps.of(routines = 0, workouts = 0, weeklyPlans = 0, weights = 0)
        assertEquals(FirstStep.Routine, start.next)
        assertTrue(start.isNeeded)
        assertEquals(FirstStep.Routine, FirstSteps.of(0, 1, 0, 0).next)
        assertEquals(FirstStep.Week, FirstSteps.of(2, 1, 0, 1).next)
        assertFalse(FirstSteps.of(1, 1, 1, 1).isNeeded)
    }

    @Test
    fun `who already trains does not see the first steps`() {
        assertTrue(FirstSteps.of(1, FirstSteps.ENOUGH - 1, 0, 0).isNeeded)
        assertFalse(FirstSteps.of(1, FirstSteps.ENOUGH, 0, 0).isNeeded)
    }

    @Test
    fun `each day says what can still be done with it`() {
        assertEquals(DayState.Done, dayState(hasRoutine = true, isDone = true, day = 0, today = 2))
        assertEquals(DayState.Missed, dayState(hasRoutine = true, isDone = false, day = 1, today = 2))
        assertEquals(DayState.Today, dayState(hasRoutine = true, isDone = false, day = 2, today = 2))
        assertEquals(DayState.Ahead, dayState(hasRoutine = true, isDone = false, day = 4, today = 2))
        assertEquals("done ahead of time", DayState.Done, dayState(hasRoutine = true, isDone = true, day = 4, today = 2))
        assertEquals(DayState.Rest, dayState(hasRoutine = false, isDone = false, day = 2, today = 2))
    }

    @Test
    fun `the deck shows the next two and starts over on Sunday`() {
        assertEquals(listOf(3, 4), deckOrder(front = 2, days = 7, shown = 2))
        assertEquals(listOf(0, 1), deckOrder(front = 6, days = 7, shown = 2))
    }

    @Test
    fun `an unknown way of seeing it falls back to sliding`() {
        assertEquals(HomeTop.Deck, HomeTop.read("Deck"))
        assertEquals(HomeTop.Slide, HomeTop.read(null))
        assertEquals(HomeTop.Slide, HomeTop.read("Carousel"))
    }
}
