package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.GymVisitEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GymVisitsTest {
    private val minute = 60_000L
    private val hour = 60 * minute

    @Test
    fun `the door says in, then out, then in again`() {
        val arrived = emptyList<GymVisitEntity>().throughTheDoor(10 * hour)
        assertEquals(GymVisitEntity(10 * hour), arrived)
        val left = listOf(arrived).throughTheDoor(11 * hour + 35 * minute)
        assertEquals(GymVisitEntity(10 * hour, 11 * hour + 35 * minute), left)
        assertEquals(95, left.minutes)
        assertEquals(GymVisitEntity(12 * hour), listOf(left).throughTheDoor(12 * hour))
    }

    @Test
    fun `a forgotten exit is not made up`() {
        val forgotten = GymVisitEntity(10 * hour)
        assertNull(listOf(forgotten).openAt(20 * hour))
        assertEquals("the next day is a new visit", GymVisitEntity(34 * hour), listOf(forgotten).throughTheDoor(34 * hour))
        assertNull(forgotten.minutes)
        assertNull(forgotten.trainedShare(3600))
    }

    @Test
    fun `a workout finds its visit and how much of it was training`() {
        val visits = listOf(GymVisitEntity(10 * hour, 12 * hour), GymVisitEntity(34 * hour, 35 * hour))
        val visit = visits.around(10 * hour + 10 * minute, 11 * hour)!!
        assertEquals(10 * hour, visit.arrivedAt)
        assertEquals(50, visit.trainedShare(3600))
        assertNull(visits.around(20 * hour, 21 * hour))
        assertNull("the hours do not match", GymVisitEntity(0, 30 * minute).trainedShare(3600))
    }

    @Test
    fun `corrections cross midnight but not the impossible`() {
        val visit = GymVisitEntity(0)
        assertEquals(GymVisitEntity(23 * hour, 24 * hour + 30 * minute), visit.corrected(23 * hour, 30 * minute))
        assertNull(visit.corrected(10 * hour, 9 * hour))
        assertEquals(GymVisitEntity(5 * hour), visit.corrected(5 * hour, null))
    }
}
