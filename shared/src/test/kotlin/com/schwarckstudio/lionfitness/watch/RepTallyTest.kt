package com.schwarckstudio.lionfitness.watch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepTallyTest {
    private fun sure(reps: Int, quiet: Long = 300, each: Long = 2_000) = RepCount(reps, true, quiet, each)

    @Test
    fun `goes up with every rep and closes when the wrist rests`() {
        val tally = RepTally()
        assertFalse("nothing to show yet", tally.take(RepCount(2, false), 4_000))
        assertTrue(tally.take(sure(4), 9_000))
        assertFalse("the same count again is not news", tally.take(sure(4, quiet = 700), 9_400))
        assertTrue(tally.take(sure(5), 11_000))
        assertEquals(5, tally.reps)
        assertFalse(tally.isOver)
        assertTrue(tally.take(sure(5, quiet = 4_200), 15_000))
        assertTrue(tally.isOver)
    }

    @Test
    fun `putting the weight down makes the counter doubt, but not forget`() {
        val tally = RepTally()
        tally.take(sure(8), 20_000)
        assertFalse(tally.take(RepCount(6, false), 21_000))
        assertFalse(tally.take(RepCount(3, true, 100, 900), 22_000))
        assertEquals(8, tally.reps)
        assertTrue("it still closes by itself", tally.take(RepCount.None, 24_000))
        assertTrue(tally.isOver)
        assertEquals(8, tally.reps)
    }

    @Test
    fun `chatting before the set does not get in the way of the real one`() {
        val tally = RepTally()
        tally.take(sure(4), 10_000)
        tally.take(sure(4, quiet = 5_000), 15_000)
        assertTrue(tally.isOver)
        assertFalse("a shorter one later is another gesture", tally.take(sure(4), 30_000))
        assertTrue("the set, which is longer, takes its place", tally.take(sure(5), 40_000))
        assertFalse(tally.isOver)
        assertEquals(5, tally.reps)
    }

    @Test
    fun `the goal comes from what the routine asks, or from the usual reps`() {
        assertEquals(6..8, WatchSet(1, asked = "6-8").goal)
        assertEquals(10..10, WatchSet(1, asked = "10").goal)
        assertEquals(12..12, WatchSet(1, reps = 12).goal)
        assertNull(WatchSet(1).goal)
    }
}
