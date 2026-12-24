package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class RestRulesTest {
    @Test
    fun `a set to the limit asks for more rest and an easy one for less`() {
        assertEquals(120, adaptedRest(90, 10f))
        assertEquals(60, adaptedRest(90, 6f))
        assertEquals("in between it stays as planned", 90, adaptedRest(90, 8f))
        assertEquals("nothing was said", 90, adaptedRest(90, null))
    }

    @Test
    fun `a rest is never cut below what is worth resting, nor stretched for being short`() {
        assertEquals(30, adaptedRest(45, 6f))
        assertEquals("it was short on purpose", 20, adaptedRest(20, 6f))
        assertEquals(0, adaptedRest(0, 6f))
    }
}
