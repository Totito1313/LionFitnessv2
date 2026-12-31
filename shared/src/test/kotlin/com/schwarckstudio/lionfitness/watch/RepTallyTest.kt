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
        assertTrue("two that look like reps are shown as a guess", tally.take(RepCount(2, false), 4_000))
        assertEquals(2, tally.maybe)
        assertEquals("but not counted", 0, tally.reps)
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
    fun `when it closes it only takes back what was at the end`() {
        // Diez, y al parar solo reconoce ocho que acaban en la misma: las dos primeras se hicieron
        val first = RepTally()
        first.take(sure(10, each = 3_500), 36_000)
        assertTrue(first.take(sure(8, quiet = 6_700, each = 3_500), 42_400))
        assertTrue(first.isOver)
        assertEquals(10, first.reps)
        // Diez, pero la serie acababa dos antes: lo último fue dejar el peso
        val last = RepTally()
        last.take(sure(10, each = 3_500), 36_000)
        assertTrue(last.take(sure(8, quiet = 13_700, each = 3_500), 42_400))
        assertEquals(8, last.reps)
    }

    @Test
    fun `chatting before the set does not get in the way of the real one`() {
        val tally = RepTally()
        tally.take(sure(4), 10_000)
        tally.take(sure(4, quiet = 5_000), 15_000)
        assertTrue(tally.isOver)
        assertFalse("another one just as short is another gesture", tally.take(sure(4), 60_000) && tally.reps != 4)
        assertTrue("the set, which is longer, takes its place", tally.take(sure(5), 80_000))
        assertFalse(tally.isOver)
        assertEquals(5, tally.reps)
    }

    @Test
    fun `a breath in the middle of a set does not split it`() {
        val tally = RepTally(10..12)
        tally.take(sure(6, each = 3_600), 28_000)
        tally.take(sure(6, quiet = 6_700, each = 3_600), 34_400)
        assertTrue(tally.isOver)
        // Sigue: cuatro más al mismo ritmo, la primera ocho segundos después de la última
        assertTrue(tally.take(sure(4, each = 3_600), 46_900))
        assertEquals(10, tally.reps)
        assertFalse(tally.isOver)
    }

    @Test
    fun `once the goal is reached, what comes next is not added`() {
        val tally = RepTally(8..10)
        tally.take(sure(10), 25_000)
        tally.take(sure(10, quiet = 4_500), 29_500)
        assertTrue(tally.isOver)
        assertFalse("putting the dumbbells away", tally.take(sure(4), 36_000))
        assertEquals(10, tally.reps)
    }

    @Test
    fun `what looks more like the set that was asked wins`() {
        val tally = RepTally(8..10)
        // Doce gestos hablando y, un rato después, la serie de nueve
        tally.take(sure(12, each = 900), 20_000)
        tally.take(sure(12, quiet = 5_000, each = 900), 25_000)
        assertTrue(tally.take(sure(9), 60_000))
        assertEquals(9, tally.reps)
    }

    @Test
    fun `the goal comes from what the routine asks, or from the usual reps`() {
        assertEquals(6..8, WatchSet(1, asked = "6-8").goal)
        assertEquals(10..10, WatchSet(1, asked = "10").goal)
        assertEquals(12..12, WatchSet(1, reps = 12).goal)
        assertNull(WatchSet(1).goal)
    }
}
