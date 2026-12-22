package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeTwiceTest {
    private val guard = SwipeTwice(enough = 40f)

    @Test
    fun `the first swipe stays and warns`() {
        assertEquals(30f, guard.drag(0f, 30f), 0f)
        assertEquals(30f, guard.drag(0f, 30f), 0f)
        assertEquals(60f, guard.pull, 0f)
        assertTrue(guard.release())
        assertEquals(0f, guard.pull, 0f)
        assertTrue(guard.isArmed)
    }

    @Test
    fun `the second swipe leaves, whole, even if the warning ends halfway`() {
        guard.drag(0f, 60f)
        guard.release()
        assertEquals(0f, guard.drag(0f, 30f), 0f)
        guard.forget()
        assertEquals(0f, guard.drag(0f, 30f), 0f)
        assertFalse(guard.release())
        assertFalse(guard.isArmed)
    }

    @Test
    fun `too late is a first swipe again`() {
        guard.drag(0f, 60f)
        guard.release()
        guard.forget()
        assertEquals(60f, guard.drag(0f, 60f), 0f)
        assertTrue(guard.release())
    }

    @Test
    fun `a small pull does not count`() {
        guard.drag(0f, 20f)
        assertFalse(guard.release())
        assertEquals(20f, guard.drag(0f, 20f), 0f)
    }

    @Test
    fun `reaching the first tab in one go does not count`() {
        guard.drag(200f, 0f)
        assertEquals(80f, guard.drag(0f, 80f), 0f)
        assertFalse(guard.release())
        assertEquals(80f, guard.drag(0f, 80f), 0f)
        assertTrue(guard.release())
    }

    @Test
    fun `scrolling the list in between keeps the warning`() {
        guard.drag(0f, 60f)
        guard.release()
        assertFalse(guard.release())
        assertEquals(0f, guard.drag(0f, 30f), 0f)
    }
}
