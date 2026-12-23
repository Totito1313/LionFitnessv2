package com.schwarckstudio.lionfitness.ui

import com.schwarckstudio.lionfitness.ui.components.exercises.stacked
import org.junit.Assert.assertEquals
import org.junit.Test

class StackedTest {

    @Test
    fun `labels stay where they want to be when there is room`() {
        assertEquals(listOf(10, 50), stacked(listOf(10, 50), listOf(20, 20), 100))
    }

    @Test
    fun `labels that would overlap push each other down`() {
        assertEquals(listOf(10, 30, 50), stacked(listOf(10, 12, 14), listOf(20, 20, 20), 100))
    }

    @Test
    fun `labels near the end climb back so that none falls out`() {
        assertEquals(listOf(40, 60, 80), stacked(listOf(70, 80, 95), listOf(20, 20, 20), 100))
    }
}
