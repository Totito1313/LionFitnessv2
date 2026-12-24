package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTest {
    private val sixPm = 18 * 60

    @Test
    fun `it rings today if the hour has not come yet`() = assertEquals(LocalDateTime.of(2026, 12, 23, 18, 0), nextRing(LocalDateTime.of(2026, 12, 23, 9, 30), sixPm))

    @Test
    fun `it waits until tomorrow once the hour has passed, even across the year`() {
        assertEquals(LocalDateTime.of(2027, 1, 1, 18, 0), nextRing(LocalDateTime.of(2026, 12, 31, 20, 0), sixPm))
        assertEquals("ringing now does not ring twice", LocalDateTime.of(2026, 12, 24, 18, 0), nextRing(LocalDateTime.of(2026, 12, 23, 18, 0), sixPm))
    }
}
