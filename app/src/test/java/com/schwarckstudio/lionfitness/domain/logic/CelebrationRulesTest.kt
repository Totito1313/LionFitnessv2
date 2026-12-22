package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CelebrationRulesTest {
    @Test fun `the fill starts under the finger and reaches both sides at once`() {
        val start = holdFill(300f, 20f, 400f, 60f, 0.05f)
        assertTrue(start.left < 300f && start.right > 300f)
        assertEquals("a circle while it is narrow", start.width, start.height, 0.01f)
        val half = holdFill(300f, 20f, 400f, 60f, 0.5f)
        assertEquals(150f, half.left, 0.01f)
        assertEquals(350f, half.right, 0.01f)
        assertEquals(60f, half.height, 0.01f)
        assertEquals(HoldFill(0f, 0f, 400f, 60f), holdFill(300f, 20f, 400f, 60f, 1f))
    }

    @Test fun `a finger outside the button fills from its edge`() {
        assertEquals(0f, holdFill(-20f, 90f, 400f, 60f, 0.4f).left, 0.01f)
        assertTrue(holdFill(-20f, 90f, 400f, 60f, 0.1f).bottom <= 60f)
    }

    @Test fun `the ticks come closer together and end at the total`() {
        val counts = (0..10).map { holdTicks(it / 10f, 20) }
        assertEquals(0, counts.first())
        assertEquals(20, counts.last())
        assertTrue(counts[10] - counts[8] > counts[2] - counts[0])
    }

    @Test fun `confetti goes up, stops and comes down`() {
        throwConfetti(120, 5, seed = 7).forEach { piece ->
            val top = (0..60).minOf { piece.y(it / 20f) }
            assertTrue("stays on screen: $top", top in -0.15f..0.7f)
            assertTrue("ends lower than its peak", piece.y(4f) > top + 0.2f)
            assertTrue(piece.x(4f) in -0.05f..1.05f)
        }
    }

    @Test fun `both corners fire and the same seed gives the same confetti`() {
        val one = throwConfetti(40, 3, seed = 1)
        assertEquals(20, one.count { it.fromLeft })
        assertEquals(one.map { it.x(1f) }, throwConfetti(40, 3, seed = 1).map { it.x(1f) })
    }
}
