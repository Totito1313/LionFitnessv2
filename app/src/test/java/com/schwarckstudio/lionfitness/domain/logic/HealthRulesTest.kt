package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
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
}
