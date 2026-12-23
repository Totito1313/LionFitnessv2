package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.ui.geometry.Offset
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoment
import com.schwarckstudio.lionfitness.domain.logic.WorkoutPulse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingBackdropTest {
    private val motion = TrainingMotion()
    private var now = 0L

    /** Deja correr el fondo [seconds] segundos, a 60 fotogramas. */
    private fun run(seconds: Float, shown: Boolean = true) = repeat((seconds * 60).toInt()) {
        now += 16
        motion.advance(0.016f, now, shown)
    }

    @Test fun `nothing is drawn or moved without a workout`() {
        run(1f)
        assertFalse(motion.isVisible)
        assertFalse("no frames are asked for", motion.isMoving)
        assertEquals(0f, motion.lift, 0f)
    }

    @Test fun `it rises with the sets and then it is still`() {
        motion.follow(WorkoutPulse(true, 0f), null, null)
        run(3f)
        val low = motion.lift
        assertTrue("it starts lower than usual", low < 0f)
        motion.follow(WorkoutPulse(true, 1f), null, null)
        run(4f)
        assertTrue(motion.lift > 0.2f)
        assertFalse("between sets it does not ask for frames", motion.isMoving)
    }

    @Test fun `the level follows the rest down and leaves with it`() {
        motion.follow(WorkoutPulse(true, 0.5f, restEndsAt = 60_000, restLasts = 60_000), null, null)
        run(3f)
        assertEquals("it is full from the start", 0.95f, motion.level, 0.03f)
        assertFalse("it goes down on its own, with few frames", motion.isMoving)
        run(27f)
        assertEquals(0.5f, motion.level, 0.04f)
        motion.follow(WorkoutPulse(true, 0.5f), WorkoutMoment.RestOver, null)
        run(3f)
        assertFalse(motion.isVisible)
    }

    @Test fun `a wave starts where it was touched and ends`() {
        motion.follow(WorkoutPulse(true, 0.5f), WorkoutMoment.SetDone, Offset(40f, 900f))
        run(0.5f)
        assertEquals(Offset(40f, 900f), motion.from)
        assertTrue(motion.isMoving && motion.waveAt in 0.2f..0.5f)
        assertEquals("only what matters most glows", 0f, motion.glow, 0f)
        motion.follow(WorkoutPulse(true, 0.5f), WorkoutMoment.Record, null)
        run(0.5f)
        assertTrue(motion.glow > 0.5f)
        run(4f)
        assertNull(motion.moment)
        assertFalse(motion.isMoving)
    }

    @Test fun `turning it off leaves the usual backdrop`() {
        motion.follow(WorkoutPulse(true, 1f, restEndsAt = 60_000, restLasts = 60_000), WorkoutMoment.SetDone, null)
        run(1f)
        run(4f, shown = false)
        assertFalse(motion.isVisible)
        assertEquals(0f, motion.lift, 0.01f)
        assertFalse(motion.isMoving)
    }
}
