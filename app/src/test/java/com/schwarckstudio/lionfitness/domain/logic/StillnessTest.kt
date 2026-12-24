package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StillnessTest {
    @Test
    fun `it is still after a while on the bench, in spite of the noise`() {
        val stillness = Stillness(3_000)
        var last = false
        (0..20).forEach { last = stillness.next(0.02f * (it % 3), -0.03f * (it % 2), 9.81f, it * 200L) }
        assertTrue(last)
    }

    @Test
    fun `picking it up ends it at once, even slowly`() {
        val stillness = Stillness(3_000)
        (0..20).forEach { stillness.next(0f, 0f, 9.81f, it * 200L) }
        assertFalse(stillness.next(3f, 1f, 9f, 4_200))
        // De tumbado a de pie en cuatro segundos, sin un solo tirón
        val slow = Stillness(3_000)
        val seen = (0..40).map { slow.next(0.2f * it, 0f, 9.81f - 0.1f * it, it * 100L) }
        assertFalse(seen.any { it })
    }
}
