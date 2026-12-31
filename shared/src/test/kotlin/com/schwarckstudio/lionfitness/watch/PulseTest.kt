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
    fun `the line keeps the average of each stretch and leaves a hole where nothing was read`() {
        val line = listOf(0L to 100, 2_000L to 110, 5_000L to 130, 60_000L to 90).fold(PulseLine()) { line, (at, beat) -> line.plus(beat, 1_000 + at) }
        assertEquals(listOf(105, 130) + List(10) { 0 } + 90, line.beats)
        assertEquals("50 seconds without signal are not joined", listOf(listOf(0, 1), listOf(12)), line.pieces())
    }

    @Test
    fun `a long workout takes no more room than a short one`() {
        val line = (0..7_200).fold(PulseLine()) { line, second -> line.plus(if (second < 3_600) 100 else 140, second * 1_000L) }
        assertEquals(true, line.beats.size in PulseLine.Most / 2..PulseLine.Most)
        assertEquals(listOf(100, 140), listOf(line.beats.first(), line.beats.last()))
        assertEquals("nothing in between is lost", listOf(line.beats.indices.toList()), line.pieces())
        assertEquals(true, line.until - 7_200_000 in 0..line.step)
    }

    @Test
    fun `the line is drawn between round figures and from the start of the workout`() {
        val line = PulseLine(from = 10_000, step = 10_000, beats = listOf(72, 158))
        assertEquals(70..160, line.range)
        assertEquals("resting is not a mountain", 60..80, PulseLine(beats = listOf(71, 74)).range)
        assertEquals(0L, line.since(12_000).from)
        val (x, y) = line.at(0)
        assertEquals(0.5f, x, 0.001f)
        assertEquals(2 / 90f, y, 0.001f)
    }

    @Test
    fun `what an older version saved can still be read`() {
        assertEquals(PulseSoFar(300, 2, 160), WatchJson.decodeFromString(PulseSoFar.serializer(), """{"sum":300,"count":2,"top":160}"""))
    }
}
