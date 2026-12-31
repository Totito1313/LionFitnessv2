package com.schwarckstudio.lionfitness.domain.logic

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
}
