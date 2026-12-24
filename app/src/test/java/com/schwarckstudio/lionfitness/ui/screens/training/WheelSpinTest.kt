package com.schwarckstudio.lionfitness.ui.screens.training

import com.schwarckstudio.lionfitness.ui.screens.training.components.WheelSpin
import com.schwarckstudio.lionfitness.ui.screens.training.components.after
import androidx.compose.runtime.BroadcastFrameClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WheelSpinTest {
    private val spin = WheelSpin().apply { follow("100") }

    /** Runs it to rest, and says what was saved on the way. */
    private fun turn(steps: Int, velocity: Float = 0f, onSave: (Int) -> Unit = {}): List<Int> = runBlocking {
        val saved = mutableListOf<Int>()
        val clock = BroadcastFrameClock()
        val job = launch(Dispatchers.Unconfined + clock) { spin.goTo(steps, velocity) { saved += it; onSave(it) } }
        var now = 0L
        repeat(600) { if (job.isActive) clock.sendFrame(now.also { now += 8_000_000L }) }
        job.join()
        saved
    }

    @Test
    fun `the harder the pull the further it goes, and never past the end`() {
        val soft = spin.restingFrom(3f, -40, 60)
        val hard = spin.restingFrom(20f, -40, 60)
        assertTrue("$soft then $hard", soft in 0..3 && hard > soft + 4)
        assertEquals(5, spin.restingFrom(200f, -40, 5))
        assertEquals(-2, spin.restingFrom(-200f, -2, 60))
    }

    @Test
    fun `what it will land on is saved on release and not when it stops`() {
        var turnWhenSaved = 9f
        assertEquals(listOf(4), turn(4, 12f) { turnWhenSaved = spin.turn })
        assertEquals("it had not moved yet", 0f, turnWhenSaved, 0.01f)
    }

    /** The saved figure comes back while it still spins: it must go on from where it was, not jump. */
    @Test
    fun `it goes on from where it was when the figure is saved`() {
        turn(4)
        assertEquals(4, spin.nearest)
        spin.follow("110")
        assertEquals(0, spin.nearest)
        assertTrue(spin.isStill)
        spin.follow("60")
        assertEquals("someone else changed it", 0f, spin.turn, 0f)
    }

    @Test
    fun `steps go by the multiples and stop at the least there can be`() {
        assertEquals(62.5, 61.0.after(1, 2.5, 0.0)!!, 0.0)
        assertEquals(60.0, 61.0.after(-1, 2.5, 0.0)!!, 0.0)
        assertEquals(75.0, 61.0.after(6, 2.5, 0.0)!!, 0.0)
        assertNull(5.0.after(-3, 2.5, 0.0))
        assertNull(30.0.after(-6, 5.0, 5.0))
    }
}
