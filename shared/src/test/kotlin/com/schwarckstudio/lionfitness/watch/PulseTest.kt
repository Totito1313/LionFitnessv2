package com.schwarckstudio.lionfitness.watch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PulseTest {
    @Test
    fun `the zones come from the top pulse of the person`() {
        assertEquals(187, PulseZone.topFor(30))
        assertEquals(180, PulseZone.topFor(40))
        assertEquals("without an age, the usual one", PulseZone.UsualTop, PulseZone.topFor(null))
        assertNull(PulseZone.of(80, 180))
        assertEquals(PulseZone.Warm, PulseZone.of(90, 180))
        assertEquals(PulseZone.Steady, PulseZone.of(130, 180))
        assertEquals(PulseZone.Peak, PulseZone.of(175, 180))
    }

    @Test
    fun `the time goes to the zone it was spent in`() {
        var pulse = PulseSoFar()
        // 10 s a 130 (tercera zona con máximo 180) y 5 s a 170 (quinta)
        for (second in 0..10) pulse = pulse.plus(130, 1_000L + second * 1_000, 180)
        for (second in 11..15) pulse = pulse.plus(170, 1_000L + second * 1_000, 180)
        assertEquals(listOf(0L, 0L, 11_000L, 0L, 4_000L), pulse.zones)
        assertEquals(170, pulse.top)
    }

    @Test
    fun `losing the signal is not time in a zone, and nonsense is ignored`() {
        val before = PulseSoFar().plus(150, 1_000, 180).plus(150, 3_000, 180)
        assertEquals(before, before.plus(0, 4_000, 180))
        assertEquals(before, before.plus(250, 4_000, 180))
        assertEquals("a minute without readings", before.zones, before.plus(150, 63_000, 180).zones)
        assertEquals(150, before.fresh(10_000))
        assertEquals(0, before.fresh(60_000))
    }

    @Test
    fun `what an older version saved can still be read`() {
        assertEquals(PulseSoFar(300, 2, 160), WatchJson.decodeFromString(PulseSoFar.serializer(), """{"sum":300,"count":2,"top":160}"""))
    }
}
