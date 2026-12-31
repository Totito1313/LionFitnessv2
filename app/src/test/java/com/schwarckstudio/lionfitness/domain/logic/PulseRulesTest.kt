package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.watch.PulseLine
import com.schwarckstudio.lionfitness.watch.PulseZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PulseRulesTest {
    @Test
    fun `the zones are read back as they were saved`() {
        val saved = listOf(60L, 300L, 420L, 95L, 0L).savedZones()
        assertEquals("60,300,420,95,0", saved)
        assertEquals(420L, zonesOf(saved)[PulseZone.Steady])
        assertEquals(PulseZone.entries.toSet(), zonesOf(saved).keys)
    }

    @Test
    fun `without time in any zone nothing is saved, and nonsense reads as nothing`() {
        assertNull(emptyList<Long>().savedZones())
        assertNull(List(5) { 0L }.savedZones())
        assertEquals(emptyMap<PulseZone, Long>(), zonesOf(null))
        assertEquals(emptyMap<PulseZone, Long>(), zonesOf("1,2"))
        assertEquals(emptyMap<PulseZone, Long>(), zonesOf("a,b,c,d,e"))
    }

    @Test
    fun `the line is read back as it was saved, counted from the start of the workout`() {
        val saved = PulseLine(from = 100_000, step = 10_000, beats = listOf(80, 0, 120)).saved(start = 88_000)
        assertEquals("12;10;80,0,120", saved)
        assertEquals(PulseLine(12_000, 10_000, listOf(80, 0, 120)), pulseLineOf(saved))
    }

    @Test
    fun `one reading is not a line, and nonsense reads as nothing`() {
        assertNull(PulseLine(0, 5_000, listOf(80)).saved(0))
        listOf(null, "", "1;2", "0;0;80,90", "0;5;80,x", "-1;5;80,90", "0;5;80").forEach { assertNull("$it", pulseLineOf(it)) }
    }
}
