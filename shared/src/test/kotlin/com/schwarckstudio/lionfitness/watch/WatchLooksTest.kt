package com.schwarckstudio.lionfitness.watch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchLooksTest {
    private fun read(text: String) = WatchJson.decodeFromString(WatchLooks.serializer(), text)

    @Test
    fun `the black background travels and an older app simply does not say it`() {
        val saving = WatchLooks(saver = true, stamp = 5)
        assertEquals(saving, read(WatchJson.encodeToString(WatchLooks.serializer(), saving)))
        assertFalse("written before it existed", read("""{"set":"Number","stamp":3}""").saver)
    }

    @Test
    fun `the last change wins on both sides, also the black background`() {
        val phone = WatchLooks(saver = true, stamp = 9)
        val watch = WatchLooks(set = SetLook.Number, stamp = 4)
        assertTrue(watch.newer(phone).saver)
        assertTrue(phone.newer(watch).saver)
        assertEquals(watch, watch.newer(null))
    }
}
