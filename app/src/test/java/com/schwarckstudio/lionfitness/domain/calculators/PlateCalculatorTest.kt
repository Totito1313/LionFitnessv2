package com.schwarckstudio.lionfitness.domain.calculators

import org.junit.Assert.assertEquals
import org.junit.Test

class PlateCalculatorTest {
    private fun perSide(total: Double, bar: Double = 20.0, plates: List<Double> = PlateCalculator.PLATES) = PlateCalculator.calculatePlates(total, bar, plates)

    @Test
    fun `it uses as few plates as it can, from heaviest to lightest`() {
        assertEquals(listOf(25.0, 15.0), perSide(100.0))
        assertEquals(listOf(25.0, 25.0, 10.0, 1.25), perSide(142.5))
        assertEquals(listOf(1.25), perSide(22.5))
        assertEquals("taking the heaviest first would leave 15 kg that no plate covers", listOf(20.0, 20.0), perSide(100.0, plates = listOf(25.0, 20.0)))
    }

    @Test
    fun `without the plates it needs it stays just below`() {
        assertEquals(listOf(20.0), perSide(65.0, plates = listOf(20.0, 10.0)))
        assertEquals(listOf(25.0, 25.0), perSide(121.0))
    }

    @Test
    fun `the bar alone needs nothing`() {
        assertEquals(emptyList<Double>(), perSide(20.0))
        assertEquals(emptyList<Double>(), perSide(0.0))
        assertEquals(emptyList<Double>(), perSide(60.0, plates = emptyList()))
        assertEquals("a silly weight does not hang it", 20, perSide(99999.0).size)
    }
}
