package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrainingMaxTest {
    @Test
    fun `what the person says goes before what is estimated`() {
        assertEquals(95.0, trainingMax(95.0, 120.0)!!, 0.0)
        assertEquals(108.0, trainingMax(null, 120.0)!!, 0.001)
        assertEquals(108.0, trainingMax(0.0, 120.0)!!, 0.001)
        assertNull(trainingMax(null, null))
    }

    @Test
    fun `a share of the max is something that can be loaded`() {
        assertEquals(listOf(65.0, 75.0, 85.0), listOf(65, 75, 85).map { percentLoad(it, 100.0, 2.5)!! })
        assertEquals(67.5, percentLoad(65, 103.0, 2.5)!!, 0.0)
        assertEquals("never less than one step", 2.5, percentLoad(40, 2.0, 2.5)!!, 0.0)
        assertNull(percentLoad(65, null, 2.5))
    }

    @Test
    fun `after a good cycle legs go up twice as much`() {
        assertEquals(102.5, nextTrainingMax(100.0, isLower = false, step = 2.5), 0.0)
        assertEquals(105.0, nextTrainingMax(100.0, isLower = true, step = 2.5), 0.0)
    }
}
