package com.schwarckstudio.lionfitness.watch

import org.junit.Assert.assertEquals
import org.junit.Test

class PlatesTest {
    @Test
    fun `plates go from heavy to light on each side`() {
        assertEquals(listOf(20.0, 2.5, 1.25), platesFor(67.5, 20.0).plates)
        assertEquals(listOf(25.0, 25.0, 15.0), platesFor(150.0, 20.0).plates)
    }

    @Test
    fun `an empty bar needs nothing`() {
        assertEquals(PlatesPerSide(emptyList(), 0.0), platesFor(20.0, 20.0))
        assertEquals(PlatesPerSide(emptyList(), 0.0), platesFor(10.0, 20.0))
    }

    @Test
    fun `it says what cannot be loaded`() {
        val side = platesFor(61.0, 20.0, listOf(20.0, 10.0))
        assertEquals(listOf(20.0), side.plates)
        assertEquals(0.5, side.missing, 0.0001)
    }
}
