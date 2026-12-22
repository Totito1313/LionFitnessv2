package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.suggestionsFor
import java.time.DayOfWeek
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChoicesTest {
    @Test fun `one choice replaces the other and several add up`() {
        assertEquals(setOf(2), toggled(setOf(1), 2, multiple = false, required = true))
        assertEquals(setOf(1, 2), toggled(setOf(1), 2, multiple = true, required = false))
        assertEquals(emptySet<Int>(), toggled(setOf(1), 1, multiple = true, required = false))
        assertEquals("something stays chosen", setOf(1), toggled(setOf(1), 1, multiple = true, required = true))
    }

    @Test fun `the box above a list says all, none or some`() {
        assertEquals(false, allChosen(0, 3))
        assertNull(allChosen(2, 3))
        assertEquals(true, allChosen(3, 3))
    }

    @Test fun `the two ends of a range never cross`() {
        assertEquals(60..60, movedRange(20..60, start = true, to = 80))
        assertEquals(20..20, movedRange(20..60, start = false, to = 5))
    }

    @Test fun `a month is whole weeks that start on Monday`() {
        for (month in listOf(YearMonth.of(2026, 2), YearMonth.of(2026, 12), YearMonth.of(2024, 2), YearMonth.of(2027, 8))) {
            val weeks = monthWeeks(month)
            assertTrue(weeks.all { it.size == 7 })
            assertEquals((1..month.lengthOfMonth()).toList(), weeks.flatten().filterNotNull().map { it.dayOfMonth })
            weeks.forEach { week -> week.forEachIndexed { index, day -> if (day != null) assertEquals(DayOfWeek.of(index + 1), day.dayOfWeek) } }
        }
        assertEquals("February 2027 fits in four", 4, monthWeeks(YearMonth.of(2027, 2)).size)
    }

    @Test fun `a touch on the donut finds its part`() {
        val values = listOf(1.0, 1.0, 2.0)
        assertEquals(0, donutPartAt(5f, -8f, 5f, 12f, values))
        assertEquals(1, donutPartAt(5f, 8f, 5f, 12f, values))
        assertEquals(2, donutPartAt(-9f, 1f, 5f, 12f, values))
        assertNull("the hole", donutPartAt(1f, 1f, 5f, 12f, values))
        assertNull(donutPartAt(9f, 1f, 5f, 12f, listOf(0.0)))
    }

    @Test fun `a title turns its own column around and a new one starts from the lowest`() {
        val first = tappedSort(null, 1)
        assertEquals(TableSort(1, descending = false), first)
        assertEquals(TableSort(1, descending = true), tappedSort(first, 1))
        assertEquals(TableSort(2, descending = false), tappedSort(TableSort(1, descending = true), 2))
        val rows = listOf("bb" to 1, "a" to 2, "cc" to 3)
        val byLength = compareBy<Pair<String, Int>> { it.first.length }
        assertEquals(listOf(2, 1, 3), sortedRows(rows, byLength, descending = false).map { it.second })
        assertEquals("equal rows keep their order", listOf(1, 3, 2), sortedRows(rows, byLength, descending = true).map { it.second })
        assertEquals(rows, sortedRows(rows, null, descending = true))
    }

    @Test fun `suggestions start with what begins like the text and stop when it is complete`() {
        val muscles = listOf("Bíceps", "Tríceps", "Trapecio", "Cuádriceps")
        assertEquals(listOf("Tríceps", "Trapecio"), suggestionsFor("tr", muscles, 5))
        assertEquals(listOf("Bíceps", "Tríceps", "Cuádriceps"), suggestionsFor("ceps", muscles, 5))
        assertEquals(emptyList<String>(), suggestionsFor("triceps ", muscles, 5))
        assertEquals(listOf("Bíceps", "Tríceps"), suggestionsFor("", muscles, 2))
    }
}
