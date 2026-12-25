package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IntervalTest {
    private val tabata = Interval.usual(IntervalKind.Tabata)
    private val emom = Interval.usual(IntervalKind.Emom)

    @Test
    fun `a tabata works twenty seconds and stops ten, eight times`() {
        assertEquals("the last rest is not waited for", 230, tabata.totalSeconds)
        assertEquals(IntervalMoment(0, true, 20, 20), tabata.at(0))
        assertEquals(IntervalMoment(0, false, 10, 10), tabata.at(20))
        assertEquals(IntervalMoment(1, true, 20, 20), tabata.at(30))
        assertEquals(IntervalMoment(7, true, 1, 20), tabata.at(229))
        assertTrue(tabata.at(230).isDone && tabata.at(9_999).isDone)
        assertEquals(listOf(0, 1, 1, 2, 8), listOf(19, 20, 49, 50, 230).map(tabata::finishedAt))
    }

    @Test
    fun `every minute starts a set and there is no rest of its own`() {
        assertEquals(600, emom.totalSeconds)
        assertEquals(IntervalMoment(3, true, 45, 60), emom.at(195))
        assertEquals(10, emom.finishedAt(600))
    }

    @Test
    fun `against the clock the rounds are counted by the person`() {
        val amrap = Interval.usual(IntervalKind.Amrap)
        assertEquals(IntervalMoment(0, true, 1, 600), amrap.at(599))
        assertEquals(0, amrap.finishedAt(600))
        assertEquals(1, amrap.setsOf(0, 3))
    }

    @Test
    fun `a superset shares the rounds in turns`() {
        assertEquals(listOf(4, 4), (0..1).map { tabata.setsOf(it, 2) })
        assertEquals(listOf(4, 3, 3), (0..2).map { emom.setsOf(it, 3) })
        assertEquals(listOf(0, 1, 2, 0), (0..3).map { emom.memberOf(it, 3) })
        assertEquals(10, emom.setsOf(0, 1))
    }

    @Test
    fun `what is written reads back and what is not understood is no interval`() {
        IntervalKind.entries.map(Interval::usual).forEach { assertEquals(it, Interval.read(it.write())) }
        assertEquals("tabata:8x20/10", tabata.write())
        listOf(null, "", "otro:3x20", "emom:0x60", "emom").forEach { assertNull(Interval.read(it)) }
    }
}
