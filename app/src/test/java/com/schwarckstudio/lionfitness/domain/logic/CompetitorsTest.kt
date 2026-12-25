package com.schwarckstudio.lionfitness.domain.logic

import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CompetitorsTest {
    private val table = Json.decodeFromString<CompetitorTable>(File("src/main/assets/competitors.json").readText())

    @Test
    fun `the file is whole and each group goes up`() {
        assertEquals(setOf("M", "F"), table.lifts.keys)
        table.lifts.forEach { (sex, lifts) ->
            assertEquals(setOf("squat", "bench", "deadlift"), lifts.keys)
            lifts.values.forEach { groups ->
                assertEquals(table.classes.getValue(sex).size + 1, groups.size)
                groups.forEach { group -> assertTrue(group.people >= 500 && group.kilos.size == table.shares.size && group.kilos == group.kilos.sorted()) }
                assertTrue("the heavier group lifts more", groups.map { it.kilos[10] }.zipWithNext().all { (a, b) -> b >= a })
            }
        }
    }

    @Test
    fun `half of the group beats the other half`() {
        val half = table.place(isFemale = false, bodyKg = 72.0, lift = "bench", kilos = 107.5)!!
        assertEquals(listOf(66, 74, 107.5), listOf(half.from, half.upTo, half.half))
        assertTrue("${half.beats}", half.beats in 50..54)
        assertTrue(table.place(false, 72.0, "bench", 140.0)!!.beats > half.beats)
        assertTrue("the same bar is worth more to who weighs less", table.place(false, 60.0, "bench", 107.5)!!.beats > half.beats)
    }

    @Test
    fun `the ends do not exaggerate`() {
        assertEquals(0, table.place(true, 60.0, "squat", 20.0)!!.beats)
        val huge = table.place(true, 130.0, "squat", 900.0)!!
        assertEquals(listOf<Any?>(99, 84, null), listOf(huge.beats, huge.from, huge.upTo))
        assertNull(table.place(true, 40.0, "squat", 50.0)!!.from)
        assertNull(table.place(false, 0.0, "squat", 100.0))
        assertNull(table.place(false, 80.0, "curl", 100.0))
    }

    @Test
    fun `only the three lifts are compared`() {
        assertEquals("deadlift", competitionLift("lf_sumo_deadlift"))
        assertNull(competitionLift("lf_front_barbell_squat"))
    }
}
