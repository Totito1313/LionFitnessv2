package com.schwarckstudio.lionfitness.watch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TurningTest {
    @Test
    fun `each notch of a bezel is one step`() {
        val bezel = Turning(isNotched = true, notch = 128f)
        assertEquals(listOf(1, 1, -1, 2), listOf(128f, 128f, -128f, 256f).map(bezel::steps))
        assertEquals("a weak notch still counts", listOf(1, -1), listOf(20f, -20f).map(bezel::steps))
    }

    @Test
    fun `a smooth crown needs some way to go`() {
        val crown = Turning(isNotched = false, notch = 48f)
        assertEquals(listOf(0, 0, 1, 0), listOf(20f, 20f, 20f, 20f).map(crown::steps))
        assertEquals("a quick spin gives several", 3, crown.steps(150f))
        assertEquals("nothing is left over from the other way", 0, crown.steps(-40f))
        assertEquals(-1, crown.steps(-10f))
        assertEquals(0, crown.steps(0f))
    }

    @Test
    fun `a big plan travels packed and an unpacked one is still read`() {
        val text = WatchJson.encodeToString(WatchPlan.serializer(), WatchPlan(sentAt = 1, routines = (1..24).map { WatchRoutine("r$it", "Rutina $it", 0, "PressFlatBb", exercises = (1..8).map { at -> WatchExercise("exercise$at", "Un nombre largo de ejercicio $at", "PressFlatBb", parts = (1..9).associate { part -> "MUSCLE_PART_$part" to 0.6f }, sets = (1..4).map { set -> WatchSet(set, weight = 60.0, reps = 8, asked = "8-10") }) }) }))
        assertTrue("${text.length}", text.length > 80_000)
        assertTrue("${packed(text).size}", packed(text).size < 20_000)
        assertEquals(text, unpacked(packed(text)))
        assertEquals(text, unpacked(text.encodeToByteArray()))
    }
}
