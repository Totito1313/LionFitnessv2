package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPose
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PosterMemoryTest {
    private val memory = PosterMemory()
    private fun card(routineId: String) = PosterMemory.Posted(routineId, Any(), BodyPose(400.dp)).also { memory.posters += it }

    @Test
    fun `a routine opened from its card travels there and back`() {
        val card = card("push")
        assertTrue(memory.carries(opening = "push", leaving = null))
        // The list is gone while the detail is on screen
        memory.posters -= card
        assertTrue(memory.carries(opening = null, leaving = "push"))
    }

    @Test
    fun `one opened from somewhere without its card slides like any other screen`() {
        card("push")
        assertFalse(memory.carries(opening = "legs", leaving = null))
        assertFalse(memory.carries(opening = null, leaving = "legs"))
    }

    @Test
    fun `opening it later without its card forgets the way back`() {
        val card = card("push")
        memory.carries(opening = "push", leaving = null)
        memory.posters -= card
        assertFalse(memory.carries(opening = "push", leaving = null))
        assertFalse(memory.carries(opening = null, leaving = "push"))
    }

    @Test
    fun `other screens carry nothing`() {
        card("push")
        assertFalse(memory.carries(null, null))
    }
}
