package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StrengthCycleTest {
    @Test
    fun `three weeks go up and the fourth lets go`() {
        assertEquals(listOf(85, 90, 95, 60), (1..4).map { StrengthCycle.setsOf(it).last().percent })
        assertEquals(listOf(5, 3, 1, 5), (1..4).map { StrengthCycle.setsOf(it).last().reps })
        assertEquals("only the hard weeks go all out", listOf(true, true, true, false), (1..4).map { week -> StrengthCycle.setsOf(week).any { it.isTop } })
        (1..4).forEach { week -> assertTrue(StrengthCycle.setsOf(week).zipWithNext().all { (a, b) -> a.percent < b.percent }) }
    }

    @Test
    fun `four days, never three in a row`() {
        assertEquals(listOf(0, 1, 3, 4), CycleDay.entries.map { it.day })
        CycleDay.entries.forEach { day -> assertEquals(day.extras.map { it.sets - 1 }, StrengthCycle.extrasOf(day, 4).map { it.sets }) }
    }
}
