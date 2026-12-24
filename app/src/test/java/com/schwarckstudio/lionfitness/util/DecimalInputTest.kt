package com.schwarckstudio.lionfitness.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DecimalInputTest {
    @Test
    fun `a slip of the finger does not become a record`() {
        listOf("", "7", "72,", "72.5", "72,25", "1000").forEach { assertTrue(it, fitsFigure(it, hasDecimals = true)) }
        listOf("99999", "72.555", "7..5", "-5", "7a", "1 0").forEach { assertFalse(it, fitsFigure(it, hasDecimals = true)) }
        listOf("8", "120", "1:30", "1:02:30").forEach { assertTrue(it, fitsFigure(it, hasDecimals = false)) }
        listOf("123456789", "8,5", "-1").forEach { assertFalse(it, fitsFigure(it, hasDecimals = false)) }
    }

    @Test
    fun `what gets saved stays within reason`() {
        assertEquals(72.5, "72,5".toKilosOrNull()!!, 0.0)
        assertEquals(MostKilos, "9999".toKilosOrNull()!!, 0.0)
        assertEquals(0.0, "-20".toKilosOrNull()!!, 0.0)
        assertEquals(MostReps, "5000".toRepsOrNull())
        assertNull("".toKilosOrNull())
        assertNull("NaN".toKilosOrNull())
    }
}
