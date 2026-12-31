package com.schwarckstudio.lionfitness.wear

import androidx.compose.runtime.BroadcastFrameClock
import com.schwarckstudio.lionfitness.wear.ui.WheelState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WheelTest {
    private val frames = BroadcastFrameClock()
    private var ticks = 0
    private var ends = 0
    private var value = 6
    private var now = 0L

    private fun wheel() = WheelState(CoroutineScope(Job() + Dispatchers.Unconfined + frames), { ticks++ }, { ends++ }, clock = { now }).apply { onTurn = { value += it } }

    /** Deja correr la rueda hasta que se para. */
    private fun WheelState.settle() = repeat(400) { frames.sendFrame(it * 16_000_000L) }

    @Test
    fun `each notch moves one and is felt once`() = runBlocking {
        val wheel = wheel().apply { place(6, 0) }
        wheel.turn(1)
        wheel.turn(1)
        wheel.turn(-1)
        assertEquals(7, value)
        assertEquals(3, ticks)
        wheel.settle()
        assertEquals("it stops right on the number", 0f, wheel.slip(7), 0.01f)
        assertEquals("and catching up is not felt again", 3, ticks)
    }

    @Test
    fun `a quick spin never leaves the number out of sight`() = runBlocking {
        val wheel = wheel().apply { place(6, 0) }
        repeat(9) { wheel.turn(1) }
        assertEquals(15, value)
        assertTrue("${wheel.slip(15)}", wheel.slip(15) <= 1.21f)
    }

    @Test
    fun `it follows the finger and ticks on every number it passes`() = runBlocking {
        val wheel = wheel().apply { place(6, 0) }
        wheel.hold()
        repeat(23) { wheel.drag(0.1f) }
        assertEquals(8, value)
        assertEquals(2, ticks)
        wheel.release(0f)
        wheel.settle()
        assertEquals(8, value)
        assertEquals(0f, wheel.slip(8), 0.01f)
    }

    @Test
    fun `a flick keeps going and lands on a number`() = runBlocking {
        val wheel = wheel().apply { place(6, 0) }
        wheel.hold()
        wheel.drag(0.4f)
        wheel.release(30f)
        wheel.settle()
        assertTrue("$value", value in 9..14)
        assertEquals("one tick for each", value - 6, ticks)
        assertEquals(0f, wheel.slip(value), 0.01f)
    }

    @Test
    fun `it does not go below the lowest, and says so once`() = runBlocking {
        val wheel = wheel().apply { place(6, 0) }
        wheel.turn(-4)
        wheel.turn(-4)
        assertEquals(0, value)
        wheel.turn(-1)
        wheel.turn(-1)
        assertEquals(1, ends)
        assertEquals(0, value)
        wheel.settle()
        wheel.hold()
        repeat(20) { wheel.drag(-0.2f) }
        wheel.release(-20f)
        wheel.settle()
        assertEquals(0, value)
        assertEquals(0f, wheel.slip(0), 0.01f)
    }

    @Test
    fun `when something else changes the number the wheel goes there without ticking`() = runBlocking {
        val wheel = wheel().apply { place(6, 0) }
        now = 5_000
        wheel.place(9, 0)
        wheel.settle()
        assertEquals(0f, wheel.slip(9), 0.01f)
        assertEquals(0, ticks)
        wheel.turn(1)
        assertEquals(1, ticks)
    }
}
