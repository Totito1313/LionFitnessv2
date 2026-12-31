package com.schwarckstudio.lionfitness.wear

import com.schwarckstudio.lionfitness.wear.ui.seatAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** El arco del carrusel de Samsung, medido en un Galaxy Watch9: el vecino cae a 104 puntos y sube 11, y el siguiente, a 207 y 43. */
class CarouselTest {
    @Test
    fun `the seats follow the arc measured on a real watch`() {
        assertEquals(1f, seatAt(0f).size, 0f)
        assertEquals(0f, seatAt(0f).shade, 0f)
        assertEquals(104f, seatAt(1f).aside, 2f)
        assertEquals(11f, seatAt(1f).lift, 1.5f)
        assertEquals(207f, seatAt(-2f).aside * -1, 3f)
        assertEquals(43f, seatAt(-2f).lift, 2f)
        assertEquals(168f / 203f, seatAt(1f).size, 0.01f)
    }

    @Test
    fun `nothing is left behind at the edges`() {
        assertEquals("the second neighbour is dark, not see-through", 1f, seatAt(2f).shown, 0f)
        assertEquals("the third one is not there", 0f, seatAt(3f).shown, 0f)
        assertTrue(seatAt(2f).shade > seatAt(1f).shade)
    }
}
