package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoarTest {
    @Test
    fun `it grows fast, dies slowly and stays within what a motor takes`() {
        val wave = roarWave()
        assertEquals(0, wave.first())
        assertEquals(0, wave.last())
        assertTrue(wave.all { it in 0..255 })
        val peak = wave.indices.maxBy { wave[it] }
        assertTrue("it peaks in the first half: $peak", peak in 6..wave.size / 2)
        assertTrue("around a second", wave.size * ROAR_STEP in 800L..1_400L)
    }
}
