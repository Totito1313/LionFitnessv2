package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecapsTest {
    private val sunday = LocalDate.of(2026, 12, 20)
    private val monday = LocalDate.of(2026, 12, 14)
    private val goals = mapOf(Muscle.CHEST to SetGoal(10, 20), Muscle.QUADS to SetGoal(8, 16))

    private fun bench(day: LocalDate, kilos: Double = 60.0, sets: Int = 3) = workoutOn(day, lifted("bench", kilos, 8, sets, "CHEST_MIDDLE"))

    @Test
    fun `the week is told on Sunday and still on Monday, never in between`() {
        val reports = listOf(bench(monday), bench(monday.plusDays(3)), bench(monday.minusDays(4)))
        val told = weekRecapOf(reports, goals, 4, sunday)!!
        assertEquals(monday, told.monday)
        assertEquals(2, told.workouts)
        assertEquals(4, told.planned)
        assertEquals("twice the week before", 60.0 * 8 * 3, told.change!!, 0.01)
        assertEquals("on Monday it is still the one that ended", told, weekRecapOf(reports, goals, 4, sunday.plusDays(1)))
        assertNull(weekRecapOf(reports, goals, 4, sunday.plusDays(2)))
    }

    @Test
    fun `it proposes one thing, the furthest from its goal`() {
        assertEquals("the legs were never touched", Muscle.QUADS, weekRecapOf(listOf(bench(monday, sets = 6)), goals, null, sunday)!!.gap!!.muscle)
        val whole = weekRecapOf(listOf(bench(monday, sets = 12)), goals - Muscle.QUADS, null, sunday)!!
        assertNull("everything got there", whole.gap)
        assertTrue(whole.reachedAll)
        assertFalse("without goals there is nothing to have reached", weekRecapOf(listOf(bench(monday)), emptyMap(), null, sunday)!!.reachedAll)
    }

    @Test
    fun `a week without training is not told`() {
        assertNull(weekRecapOf(listOf(bench(monday.minusWeeks(1))), goals, 3, sunday))
        assertNull("nothing to compare with", weekRecapOf(listOf(bench(monday)), goals, 0, sunday)!!.let { it.change ?: it.planned })
    }

    @Test
    fun `the year opens in mid December and closes in mid January`() {
        assertEquals(2026, yearToCelebrate(LocalDate.of(2026, 12, 15)))
        assertEquals(2026, yearToCelebrate(LocalDate.of(2027, 1, 15)))
        assertNull(yearToCelebrate(LocalDate.of(2027, 1, 16)))
        assertNull(yearToCelebrate(LocalDate.of(2026, 12, 14)))
    }

    @Test
    fun `a year adds up only its own days`() {
        // Diez lunes seguidos de 2026, y uno de 2025 que no cuenta
        val mondays = (0L until 10L).map { LocalDate.of(2026, 3, 2).plusWeeks(it) }
        val reports = mondays.mapIndexed { index, day -> bench(day, 60.0 + index) } + bench(LocalDate.of(2025, 12, 29), 200.0)
        val year = yearRecapOf(reports, 2026, sunday)!!
        assertEquals(10, year.workouts)
        assertEquals(DayOfWeek.MONDAY to 10, year.weekday)
        assertEquals(Month.MARCH to 5, year.bestMonth)
        assertEquals(10, year.streak)
        assertEquals("bench" to 30, year.favourite!!.let { it.first.exerciseId to it.second })
        assertEquals("the heaviest day", mondays.last(), year.days.entries.filter { it.value == HEAT_LEVELS }.maxOf { it.key })
        assertEquals(listOf(Muscle.CHEST), year.muscles.map { it.first })
    }

    @Test
    fun `it stays quiet about what there is nothing to say of`() {
        assertNull("too few", yearRecapOf(listOf(bench(monday)), 2026, sunday))
        val year = yearRecapOf((0L until 8L).map { bench(LocalDate.of(2026, 1, 5).plusDays(it * 20)) }, 2026, sunday)!!
        assertFalse("no records", YearPage.Records in year.pages)
        assertTrue(YearPage.Cover == year.pages.first() && YearPage.End == year.pages.last())
    }
}
