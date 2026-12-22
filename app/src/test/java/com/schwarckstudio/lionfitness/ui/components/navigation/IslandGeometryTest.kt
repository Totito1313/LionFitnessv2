package com.schwarckstudio.lionfitness.ui.components.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandGeometryTest {
    private val opened = listOf(0f, 0f, 103f, 103f, 0f)

    @Test
    fun `closed slots share the bar equally`() {
        assertEquals(List(5) { 74f }, slotWidths(370f, List(5) { 0f }, opened))
    }

    @Test
    fun `an open slot takes its width and the rest shrink the same`() {
        val widths = slotWidths(370f, listOf(0f, 0f, 1f, 0f, 0f), opened)
        assertEquals(103f, widths[2], 0.01f)
        listOf(0, 1, 3, 4).forEach { assertEquals(66.75f, widths[it], 0.01f) }
    }

    @Test
    fun `the bar is always full, also halfway and when it bounces`() {
        listOf(listOf(0f, 0f, 0.4f, 0.6f, 0f), listOf(0f, 0f, 1.08f, -0.04f, 0f), listOf(0f, 0f, 0.5f, 0f, 0f)).forEach {
            assertEquals(370f, slotWidths(370f, it, opened).sum(), 0.01f)
        }
    }

    @Test
    fun `a position between two slots is a blend of both`() {
        val edges = listOf(0f, 10f, 30f)
        assertEquals(20f, edges.at(1.5f), 0.01f)
        assertEquals(30f, edges.at(2f), 0.01f)
        assertEquals(30f, edges.at(2.4f), 0.01f)
        assertEquals(0f, edges.at(-0.3f), 0.01f)
    }

    @Test
    fun `the island is cut before its halves move apart`() {
        val whole = Split(0f, 0.55f)
        assertEquals(0f, whole.pinch, 0f)
        assertEquals(0f, whole.apart, 0f)
        val cutting = Split(0.5f, 0.55f)
        assertTrue(cutting.pinch in 0.9f..0.999f)
        assertEquals(0f, cutting.apart, 0f)
        val done = Split(1f, 0.55f)
        assertEquals(1f, done.pinch, 0f)
        assertEquals(1f, done.apart, 0.001f)
        assertTrue(Split(1.05f, 0.55f).apart > 1f)
    }
}
