package com.schwarckstudio.lionfitness.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DoorTest {
    @Test
    fun `each door is known by its own action`() {
        assertEquals(Door.entries.toList(), Door.entries.map { Door.of(it.action) })
        assertEquals(Door.entries.size, Door.entries.map { it.action }.distinct().size)
    }

    @Test
    fun `any other way in is not a door`() {
        assertNull(Door.of(null))
        assertNull(Door.of("android.intent.action.MAIN"))
        assertNull(Door.of("com.schwarckstudio.lionfitness.OPEN_WORKOUT"))
    }
}
