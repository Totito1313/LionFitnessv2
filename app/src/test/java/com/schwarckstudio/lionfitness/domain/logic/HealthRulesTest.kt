package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.VitalEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Vital
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthRulesTest {
    private val day = LocalDate.of(2026, 12, 20)
    private fun at(day: LocalDate, hour: Int) = day.atTime(hour, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    private fun scale(day: LocalDate, hour: Int, value: Double, metric: BodyMetric = BodyMetric.WEIGHT) = HealthMeasure(metric, at(day, hour), value, "Samsung Health")
    private fun mine(day: LocalDate, value: Double, source: String? = null) = BodyMeasurementEntity(BodyMetric.WEIGHT, day.toEpochDay(), value, source)
    private fun session(id: String, start: Long = 1_000, end: Long? = 5_000, updatedAt: Long = 0, pulse: Int = 0) =
        WorkoutSessionEntity(id = id, routineId = null, name = id, startTime = start, endTime = end, updatedAt = updatedAt, avgHeartRate = pulse, maxHeartRate = pulse)

    @Test
    fun `the last of each day comes in and what I typed stays`() {
        val brought = measuresToBring(
            listOf(mine(day, 80.0), mine(day.plusDays(1), 79.0, "Samsung Health"), mine(day.plusDays(2), 78.0, "Samsung Health")),
            listOf(scale(day, 8, 81.5), scale(day.plusDays(1), 8, 79.0), scale(day.plusDays(2), 7, 78.0), scale(day.plusDays(2), 21, 78.6), scale(day.plusDays(3), 8, 77.0), scale(day.plusDays(3), 8, 18.0, BodyMetric.FAT)),
            since = 0
        )
        assertEquals(
            listOf(mine(day.plusDays(2), 78.6, "Samsung Health"), mine(day.plusDays(3), 77.0, "Samsung Health"), BodyMeasurementEntity(BodyMetric.FAT, day.plusDays(3).toEpochDay(), 18.0, "Samsung Health")), brought
        )
    }

    @Test
    fun `what was deleted here and nonsense do not come back`() {
        assertTrue(measuresToBring(emptyList(), listOf(scale(day, 8, 81.5)), since = at(day, 9)).isEmpty())
        assertTrue(measuresToBring(emptyList(), listOf(scale(day, 8, 0.0), scale(day, 9, 900.0), scale(day, 9, 120.0, BodyMetric.FAT), scale(day, 9, 90.0, BodyMetric.WAIST)), since = 0).isEmpty())
    }

    @Test
    fun `only what was typed here goes out`() {
        val typed = mine(day, 80.0)
        assertEquals(listOf(typed), measuresToSend(listOf(typed, mine(day.plusDays(1), 79.0, "Fitbit"), BodyMeasurementEntity(BodyMetric.WAIST, 1, 90.0))))
    }

    @Test
    fun `new, corrected and deleted workouts are told once`() {
        val sessions = listOf(session("old", updatedAt = 10), session("fixed", updatedAt = 90), session("new", updatedAt = 5), session("running", end = null), session("empty", end = 1_000))
        val (news, gone) = workoutsToSend(sessions, sent = setOf("old", "fixed", "deleted"), since = 50)
        assertEquals(listOf("fixed", "new"), news.map { it.id })
        assertEquals(setOf("deleted"), gone)
    }

    @Test
    fun `the pulse is asked for while it can still arrive`() {
        val now = 100L * 24 * 60 * 60_000
        val recent = now - 60 * 60_000
        assertEquals(listOf("recent"), withoutPulse(listOf(session("recent", recent, now), session("known", recent, now, pulse = 120), session("ancient", 1_000, 5_000)), now).map { it.id })
    }

    @Test
    fun `another watch's readings become the line of a workout, and what was measured here stays`() {
        val start = 1_000_000L
        val train = session("w", start, start + 10 * 60_000)
        val read = (0..10).map { minute -> start + minute * 60_000L to 100 + minute * 5 } + (start - 60_000L to 60)
        val heard = train.heard(read.shuffled(), most = 180)!!
        assertEquals("0;60;100,105,110,115,120,125,130,135,140,145,150", heard.pulseLine)
        assertEquals("the zones were already known", "0,1,2,3,4", train.copy(pulseZones = "0,1,2,3,4").heard(read, 180)!!.pulseZones)
        assertEquals(listOf("w"), withoutPulseLine(listOf(train, heard.copy(id = "drawn"), session("old", 1, 2), session("running", start, null)), since = 10).map { it.id })
    }

    @Test
    fun `a handful of readings is not a line`() {
        val train = session("w", 0, 60 * 60_000)
        assertEquals(null, train.heard((0..6).map { it * 10 * 60_000L to 120 }, 180))
        assertEquals(null, train.heard(emptyList(), 180))
    }

    private fun slept(day: LocalDate, fromHour: Int, hours: Int, awake: Long = 0, source: String = "Samsung Health") = at(day, fromHour).let { HealthSleep(it, it + hours * 3_600_000L, awake, source) }
    private fun read(vital: Vital, day: LocalDate, hour: Int, value: Double, source: String = "Samsung Health") = HealthReading(vital, at(day, hour), value, source)

    @Test
    fun `a night belongs to the day one wakes up, and a nap adds up`() {
        val night = slept(day.minusDays(1), 23, 8, awake = 30 * 60_000L)
        assertEquals(listOf(VitalEntity(Vital.SLEEP, day.toEpochDay(), 7.5, "Samsung Health")), vitalsByDay(listOf(night), emptyList()))
        assertEquals(8.5, vitalsByDay(listOf(night, slept(day, 15, 1)), emptyList()).single().value, 0.001)
        assertEquals(listOf(night), nightsOf(listOf(slept(day, 15, 1), night)))
    }

    @Test
    fun `two apps that saw the same night are not added together, nor the same stretch twice`() {
        val mine = slept(day.minusDays(1), 23, 8)
        assertEquals(8.0, vitalsByDay(listOf(mine, slept(day, 0, 6, source = "Fitbit")), emptyList()).single().value, 0.001)
        assertEquals(8.0, vitalsByDay(listOf(mine, slept(day, 0, 6)), emptyList()).single().value, 0.001)
    }

    @Test
    fun `what is read many times is averaged, what the watch works out is the last one, and nonsense is left out`() {
        val got = vitalsByDay(
            emptyList(),
            listOf(
                read(Vital.OXYGEN, day, 2, 95.0), read(Vital.OXYGEN, day, 3, 98.0), read(Vital.OXYGEN, day, 4, 0.0), read(Vital.OXYGEN, day, 5, 80.0, "Fitbit"), read(Vital.VO2, day, 9, 41.0), read(Vital.VO2, day, 19, 42.26),
                read(Vital.BASAL, day.plusDays(1), 8, 1_812.4)
            )
        )
        assertEquals(
            listOf(VitalEntity(Vital.OXYGEN, day.toEpochDay(), 97.0, "Samsung Health"), VitalEntity(Vital.VO2, day.toEpochDay(), 42.3, "Samsung Health"), VitalEntity(Vital.BASAL, day.toEpochDay() + 1, 1_812.0, "Samsung Health")), got
        )
    }
}
