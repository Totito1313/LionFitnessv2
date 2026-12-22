package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuPlacementTest {
    private fun place(left: Int, top: Int, width: Int = 230, height: Int = 200, covering: Boolean = false, windowHeight: Int = 800) =
        placeMenu(left, top, left + 48, top + 48, width, height, 400, windowHeight, gap = 6, margin = 8, covering = covering)

    @Test fun `opens below the button, from its left edge`() {
        val at = place(20, 100)
        assertEquals(20, at.x)
        assertEquals(154, at.y)
        assertEquals(0f, at.originY)
        assertEquals(24f / 230, at.originX, 0.001f)
    }

    @Test fun `lines up with the right edge when it would leave the screen`() {
        val at = place(340, 100)
        assertEquals(388 - 230, at.x)
        assertTrue(at.originX > 0.85f)
    }

    @Test fun `opens above when there is no room below`() {
        val at = place(20, 700)
        assertEquals(700 - 6 - 200, at.y)
        assertEquals(1f, at.originY)
    }

    @Test fun `stays inside the window when it fits on neither side`() {
        val at = place(20, 150, height = 380, windowHeight = 400)
        assertTrue(at.y in 8..12)
        assertEquals(8, place(20, 150, height = 900, windowHeight = 400).y.coerceAtLeast(8))
    }

    @Test fun `a button half out of the screen does not take the menu with it`() {
        val height = 200
        for (top in listOf(-90, 830)) {
            val at = place(left = 20, top = top, width = 180, height = height, windowHeight = 800)
            assertTrue("$top: ${at.y}", at.y >= 8 && at.y + height <= 792)
        }
    }

    @Test fun `covers the button from its corner`() {
        val at = place(340, 40, covering = true)
        assertEquals(388 - 230, at.x)
        assertEquals(40, at.y)
        assertEquals(1f, at.originX)
        assertEquals(0f, at.originY)
    }
}
