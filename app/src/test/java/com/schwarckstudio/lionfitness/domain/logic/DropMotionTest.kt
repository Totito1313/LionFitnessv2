package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DropMotionTest {
    private val both = listOf(DropMotion.Iron, DropMotion.Tilted)

    @Test
    fun `a digit starts above, unseen and blurred, and ends still in its place`() {
        for (motion in both) {
            assertEquals(0f, motion.at(-1f, 0, 1).alpha)
            val start = motion.at(1f, 0, 1)
            assertTrue(start.y < -1f && start.alpha < 0.1f && start.blur > 0.3f)
            assertEquals(DropPose(), motion.at(motion.lasts(4) + 400f, 3, 4))
        }
    }

    @Test
    fun `it speeds up on the way down and never goes through the floor`() {
        for (motion in both) {
            val heights = (0..10).map { motion.at(motion.fall * it / 10f, 0, 1).y }
            val steps = heights.zipWithNext { a, b -> b - a }
            assertTrue(steps.zipWithNext().all { (before, after) -> after >= before - 0.001f })
            for (millis in 0..1500 step 5) for (order in 0..3) assertTrue(motion.at(millis.toFloat(), order, 4).y <= 0.0001f)
        }
    }

    @Test
    fun `digits land from left to right and a long figure does not keep anyone waiting`() {
        for (motion in both) {
            val lands = (0 until 9).map { motion.landsAt(it, 9) }
            assertTrue(lands.zipWithNext().all { (a, b) -> b > a })
            assertTrue(lands.last() - lands.first() <= 521f)
            assertEquals(motion.gap, motion.gapFor(3))
        }
    }

    @Test
    fun `iron stays down and shakes the ones already there, tilted straightens up`() {
        assertEquals(0f, DropMotion.Iron.at(DropMotion.Iron.fall + 40f, 0, 1).y)
        val secondLands = DropMotion.Iron.landsAt(1, 2)
        assertTrue(DropMotion.Iron.at(secondLands + 60f, 0, 2).y < -0.01f)
        assertTrue(DropMotion.Tilted.at(100f, 0, 1).tilt > 8f)
        assertEquals(0f, DropMotion.Tilted.at(DropMotion.Tilted.fall + 600f, 0, 1).tilt)
        assertEquals("every other one leans the other way", true, DropMotion.Tilted.at(DropMotion.Tilted.gap + 100f, 1, 2).tilt < 0f)
    }

    @Test
    fun `only the digits that change fall, counting places from the right`() {
        assertEquals(listOf(null, null, null, 0, 1), DropMotion.turns("4,360", "4,385"))
        assertEquals("the new thousand falls first and the last zero stays", listOf(0, null, 1, 2, null), DropMotion.turns("980", "1,020"))
        assertEquals(listOf<Int?>(null, null), DropMotion.turns("72", "72"))
        assertTrue(DropMotion.Iron.quick.lasts(1) < DropMotion.Iron.lasts(1))
    }
}
