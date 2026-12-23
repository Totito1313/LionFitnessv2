package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SidesTest {
    private fun measured(metric: BodyMetric, day: Long, value: Double) = BodyMeasurementEntity(metric, day, value)
    private fun series(vararg all: BodyMeasurementEntity) = all.toList().groupBy { it.metric }

    @Test
    fun theBiggerSideIsToldWithHowMuch() {
        val sides = series(measured(BodyMetric.ARM_LEFT, 10, 38.0), measured(BodyMetric.ARM_RIGHT, 10, 38.95)).sidesOf(BodyMetric.ARM)!!
        assertEquals(0.95, sides.difference, 1e-9)
        assertEquals(2.5, sides.percent, 1e-9)
        assertFalse(sides.isEven)
        assertTrue(series(measured(BodyMetric.CALF_LEFT, 10, 38.0), measured(BodyMetric.CALF_RIGHT, 10, 38.2)).sidesOf(BodyMetric.CALF)!!.isEven)
    }

    @Test
    fun sidesAreOnlyComparedWhenBothWereMeasuredAroundTheSameTime() {
        assertNull(series(measured(BodyMetric.ARM_LEFT, 10, 38.0)).sidesOf(BodyMetric.ARM))
        assertNull(series(measured(BodyMetric.ARM_LEFT, 10, 38.0), measured(BodyMetric.ARM_RIGHT, 60, 39.0)).sidesOf(BodyMetric.ARM))
        assertNull("the waist has no sides", series(measured(BodyMetric.WAIST, 10, 80.0)).sidesOf(BodyMetric.WAIST))
    }

    @Test
    fun measuringEachSideKeepsTheHistoryOfTheWhole() {
        val all = listOf(measured(BodyMetric.ARM, 1, 37.0), measured(BodyMetric.ARM_LEFT, 5, 38.0), measured(BodyMetric.ARM_RIGHT, 5, 39.0), measured(BodyMetric.ARM_LEFT, 9, 38.4)).withWholes()
        assertEquals(listOf(1L to 37.0, 5L to 38.5, 9L to 38.4), all.filter { it.metric == BodyMetric.ARM }.map { it.day to it.value })
        val both = listOf(measured(BodyMetric.ARM, 5, 40.0), measured(BodyMetric.ARM_LEFT, 5, 38.0)).withWholes()
        assertEquals("what was measured wins over an average", listOf(40.0), both.filter { it.metric == BodyMetric.ARM }.map { it.value })
    }
}
