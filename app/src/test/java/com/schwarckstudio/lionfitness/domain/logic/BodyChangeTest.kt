package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PhotoPose
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyChangeTest {
    private val today = TODAY.toEpochDay()
    private fun photo(day: Long, pose: PhotoPose = PhotoPose.FRONT, muscle: Muscle? = null) = ProgressPhotoEntity("$day$pose$muscle", day, pose, muscle, "$day.jpg")
    private fun measured(metric: BodyMetric, day: Long, value: Double) = BodyMeasurementEntity(metric, day, value)

    @Test
    fun onlyPhotosTakenTheSameWayAreCompared() {
        val groups = groupsOf(listOf(photo(50), photo(1), photo(10, PhotoPose.BACK), photo(90, PhotoPose.BACK), photo(20, muscle = Muscle.BICEPS)))
        assertEquals("the longest story goes first", listOf(80L, 49L, 0L), groups.map { it.span })
        assertEquals(listOf(1L, 50L), groups[1].photos.map { it.day })
    }

    @Test
    fun aMuscleWithoutPhotosOfItsOwnIsSeenInTheWholeBodyOnes() {
        val groups = groupsOf(listOf(photo(1), photo(50), photo(20, muscle = Muscle.BICEPS), photo(1, PhotoPose.BACK), photo(40, PhotoPose.BACK)))
        assertEquals(PhotoPose.BACK, groups.forMuscle(Muscle.LATS)?.pose)
        assertNull("one photo is no before and after", groups.forMuscle(Muscle.BICEPS)?.muscle)
        assertEquals(Muscle.BICEPS, groupsOf(listOf(photo(1, muscle = Muscle.BICEPS), photo(30, muscle = Muscle.BICEPS), photo(1), photo(90))).forMuscle(Muscle.BICEPS)?.muscle)
    }

    @Test
    fun aMeasureCountsForAPhotoOnlyIfItWasTakenAroundThen() {
        val series = listOf(measured(BodyMetric.WEIGHT, 1, 82.0), measured(BodyMetric.WEIGHT, 95, 78.0), measured(BodyMetric.WAIST, 40, 88.0), measured(BodyMetric.WAIST, 100, 84.0)).groupBy { it.metric }
        val change = series.changeBetween(5, 100, listOf(BodyMetric.WEIGHT, BodyMetric.WAIST))
        assertEquals(listOf(BodyMetric.WEIGHT), change.map { it.metric })
        assertEquals(-4.0, change.single().delta, 0.0)
        assertTrue("the same measure is no change", series.changeBetween(1, 6, listOf(BodyMetric.WEIGHT)).isEmpty())
    }

    @Test
    fun aMuscleIsComparedWithItsFirstWeeks() {
        val press = "CHEST_MIDDLE ~TRICEPS_LATERAL"
        val reports = listOf(
            workoutOn(TODAY.minusDays(100), lifted("bench", 60.0, 10, 3, press)), workoutOn(TODAY.minusDays(90), lifted("bench", 60.0, 10, 3, press)),
            workoutOn(TODAY.minusDays(5), lifted("bench", 75.0, 10, 4, press), lifted("dips", 40.0, 10, 4, press))
        )
        val series = listOf(measured(BodyMetric.CHEST, today - 95, 100.0), measured(BodyMetric.CHEST, today - 2, 103.0)).groupBy { it.metric }
        val looks = listOf(today - 90 to 2, today - 1 to 4).map { (day, look) -> JournalEntryEntity("$day", day, day, muscle = Muscle.CHEST, look = look) }

        val then = muscleThen(Muscle.CHEST, reports, series, looks, TODAY)!!
        assertEquals(TODAY.minusDays(100), then.since)
        assertEquals(25.0, then.lift!!.second.percent, 0.01)
        assertEquals(3.0, then.tape!!.delta, 0.0)
        assertEquals(1.5 to 2.0, then.sets!!.before to then.sets!!.after)
        assertEquals(2 to 4, then.look)
    }

    @Test
    fun aFewWeeksAreNotABefore() {
        assertNull(muscleThen(Muscle.CHEST, listOf(workoutOn(TODAY.minusDays(20), lifted("bench", 60.0, 10, 3, "CHEST_MIDDLE"))), emptyMap(), emptyList(), TODAY))
        assertNull(muscleThen(Muscle.CHEST, emptyList(), emptyMap(), emptyList(), TODAY))
    }
}
