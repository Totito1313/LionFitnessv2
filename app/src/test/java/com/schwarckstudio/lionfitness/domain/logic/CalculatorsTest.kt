package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorsTest {
    @Test
    fun `wilks and dots match the published coefficients`() {
        // Los mismos ejemplos con los que se comprueba OpenPowerlifting
        assertEquals(608.58907, strengthPoints(BodyForm.Male, 100.0, 400.0, 250.0, 350.0)!!.wilks, 0.001)
        assertEquals(557.4434, strengthPoints(BodyForm.Female, 60.0, 190.0, 110.0, 200.0)!!.wilks, 0.001)
        assertEquals(500 / (-307.75076 + 24.0900756 * 100 - 0.1918759221 * 1e4 + 0.0007391293 * 1e6 - 0.0000010930 * 1e8) * 1000, strengthPoints(BodyForm.Male, 100.0, 400.0, 250.0, 350.0)!!.dots, 0.001)
    }

    @Test
    fun `ipf gl matches a published result`() {
        // Dmitry Inzarkin, mundial de 2019: 1035 kg pesando 92,04
        assertEquals(112.85, strengthPoints(BodyForm.Male, 92.04, 400.0, 300.0, 335.0, equipped = true)!!.gl, 0.01)
    }

    @Test
    fun `there are no points without the three lifts`() {
        assertNull(strengthPoints(BodyForm.Male, 80.0, 100.0, 0.0, 120.0))
    }

    @Test
    fun `percentages and effort speak the same language as the estimated max`() {
        assertEquals(1, repsAt(1.0))
        assertEquals(10, repsAt(0.75))
        assertEquals("ten to failure is the same as eight with two left", shareAt(10, 10f), shareAt(8, 8f), 1e-9)
        val max = estimatedOneRepMax(100.0, 5)
        assertEquals(100.0, max * shareAt(5, 10f), 1e-9)
        assertEquals(1.0, shareAt(1, 10f), 0.0)
        assertTrue((6..10).map { shareAt(5, it.toFloat()) }.zipWithNext().all { (easier, harder) -> easier < harder })
        assertEquals(82.5, loadable(83.4, 2.5), 0.0)
        assertEquals(112.5, brzyckiMax(100.0, 5), 0.001)
    }

    @Test
    fun `lean index is corrected to the height of the study`() {
        val index = leanIndex(80.0, 175.0, 15.0)!!
        assertEquals(22.204, index.value, 0.001)
        assertEquals(22.519, index.adjusted, 0.001)
        assertNull(leanIndex(80.0, null, 15.0))
        assertEquals(BmiRange.Normal, BmiRange.of(24.9))
        assertEquals(BmiRange.Over, BmiRange.of(25.0))
    }

    @Test
    fun `pace gives the time of a race and the way back`() {
        val pace = Pace.of(1500, 5_000.0)!!
        assertEquals(300.0, pace.secondsPerKm, 0.0)
        assertEquals(12.0, pace.kmPerHour, 1e-9)
        assertEquals(3000, pace.secondsFor(10_000.0))
        assertEquals(5_000.0, pace.metersIn(1500), 1e-9)
        assertNull("nobody runs that fast", Pace.of(10, 5_000.0))
    }
}
