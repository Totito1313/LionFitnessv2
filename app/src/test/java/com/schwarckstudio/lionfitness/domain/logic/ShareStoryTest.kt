package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareStoryTest {
    private val text = StoryItem(1, text = "Volví", x = 0.5f, y = 0.25f)

    @Test
    fun `a corner and a centre are the same place`() {
        val pinned = text.copy(x = 0.1f, y = 0.1f, scale = 2f, pinned = true)
        val box = pinned.boxOn(1000f, 2000f, 200f, 100f)
        assertEquals(StoryBox(300f, 300f, 400f, 200f, 0f), box)
        assertEquals("what is grabbed does not jump", box, pinned.centred(1000f, 2000f, 200f, 100f).boxOn(1000f, 2000f, 200f, 100f))
    }

    @Test
    fun `a turned item is touched where it is drawn`() {
        val box = StoryBox(500f, 500f, 400f, 40f, 90f)
        assertTrue(box.holds(500f, 680f, 0f))
        assertFalse(box.holds(680f, 500f, 0f))
        assertTrue("a thin one is still easy to grab", box.holds(530f, 500f, 80f))
        val (left, top, right, bottom) = box.bounds()
        assertEquals(480f, left, 0.1f)
        assertEquals(300f, top, 0.1f)
        assertEquals(520f, right, 0.1f)
        assertEquals(700f, bottom, 0.1f)
    }

    @Test
    fun `nothing gets lost outside or too small to grab`() {
        assertEquals(0f to 1f, text.moved(-3f, 3f).let { it.x to it.y })
        assertEquals(0.25f, text.moved(0f, 0f, zoom = 0.01f).scale)
        assertEquals(4f, text.moved(0f, 0f, zoom = 90f).scale)
        assertEquals(-170f, text.copy(turn = 170f).moved(0f, 0f, turn = 20f).turn, 0.01f)
    }

    @Test
    fun `near the middle or straight it sticks`() {
        val near = text.copy(x = 0.507f, y = 0.3f, turn = 87f).snapped()
        assertEquals(listOf(0.5f, 0.3f, 90f), listOf(near.x, near.y, near.turn))
        val far = text.copy(x = 0.55f, turn = 40f)
        assertEquals(far, far.snapped())
    }

    @Test
    fun `to the front and once there to the back`() {
        val items = listOf(text, text.copy(id = 2), text.copy(id = 3))
        assertEquals(listOf(2, 3, 1), items.flipped(1).map { it.id })
        assertEquals(listOf(3, 1, 2), items.flipped(3).map { it.id })
        assertEquals(listOf(1, 2, 3, 4), items.copied(2).map { it.id })
        assertEquals(listOf(1, 3), items.without(2).map { it.id })
    }
}
