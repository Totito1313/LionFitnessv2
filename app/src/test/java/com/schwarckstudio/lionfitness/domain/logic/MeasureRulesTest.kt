package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.Records
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** How each kind of exercise is measured, and what counts as getting better at it. */
class MeasureRulesTest {

    @Test
    fun theServerCatalogueIsMeasuredByItsEquipment() {
        assertEquals(Measure.WEIGHT, Measure.of(null, "chest", "barbell"))
        assertEquals(Measure.BODYWEIGHT, Measure.of(null, "back", "body weight"))
        assertEquals(Measure.DISTANCE, Measure.of(null, "cardio", "stationary bike"))
        assertEquals(Measure.TIME, Measure.of(null, "cardio", "rope"))
        assertEquals("what was saved wins", Measure.TIME, Measure.of(Measure.TIME, "waist", "body weight"))
    }

    @Test
    fun theFirstTimeThereIsNothingToBeat() {
        assertNull(Records.find(Measure.WEIGHT, listOf(Mark(60.0, 10)), emptyList()))
    }

    @Test
    fun withKilosTheRecordIsTheHeaviestSetOrTheSameOneWithMoreReps() {
        val before = listOf(Mark(60.0, 10), Mark(80.0, 5))
        assertEquals(1, Records.find(Measure.WEIGHT, listOf(Mark(80.0, 6), Mark(82.5, 1)), before))
        assertEquals(0, Records.find(Measure.WEIGHT, listOf(Mark(80.0, 6)), before))
        assertNull("the same as last time", Records.find(Measure.WEIGHT, listOf(Mark(80.0, 5)), before))
        assertNull("many reps with little weight", Records.find(Measure.WEIGHT, listOf(Mark(60.0, 20)), before))
    }

    @Test
    fun withTheBodyTheRecordIsMoreRepsWithAtLeastThatLoad() {
        val before = listOf(Mark(0.0, 12), Mark(10.0, 6))
        assertEquals(0, Records.find(Measure.BODYWEIGHT, listOf(Mark(0.0, 13)), before))
        assertEquals(0, Records.find(Measure.BODYWEIGHT, listOf(Mark(10.0, 7)), before))
        assertNull(Records.find(Measure.BODYWEIGHT, listOf(Mark(0.0, 12), Mark(5.0, 6)), before))
    }

    @Test
    fun aHoldIsARecordWhenItLastsLonger() {
        val before = listOf(Mark(seconds = 60), Mark(seconds = 45))
        assertEquals(1, Records.find(Measure.TIME, listOf(Mark(seconds = 61), Mark(seconds = 75)), before))
        assertNull(Records.find(Measure.TIME, listOf(Mark(seconds = 60)), before))
    }

    @Test
    fun aRunIsARecordWhenItGoesFarther() {
        val before = listOf(Mark(seconds = 1800, meters = 5000.0))
        assertEquals(0, Records.find(Measure.DISTANCE, listOf(Mark(seconds = 1700, meters = 5200.0)), before))
        assertNull("longer but not farther", Records.find(Measure.DISTANCE, listOf(Mark(seconds = 2400, meters = 5000.0)), before))
        assertEquals("without distance, time counts", 0, Records.find(Measure.DISTANCE, listOf(Mark(seconds = 2400)), listOf(Mark(seconds = 1800))))
    }

    @Test
    fun anEmptySetIsNeverARecord() {
        assertNull(Records.find(Measure.WEIGHT, listOf(Mark(100.0, 0)), listOf(Mark(60.0, 10))))
    }
}
