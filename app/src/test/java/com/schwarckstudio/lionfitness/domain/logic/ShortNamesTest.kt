package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class ShortNamesTest {
    @Test
    fun `it drops what it is done with, in both languages`() {
        assertEquals("Press de banca", shortName("Press de banca con barra"))
        assertEquals("Extensión de tríceps", shortName("Extensión de tríceps en polea"))
        assertEquals("Elevaciones laterales", shortName("Elevaciones laterales con mancuernas de pie"))
        assertEquals("Bench press", shortName("Barbell bench press - medium grip"))
        assertEquals("Lateral raise", shortName("Dumbbell lateral raise"))
        assertEquals("Jalón al pecho", shortName("Jalón al pecho (agarre ancho)"))
        assertEquals("only whole words count", "Contracción lateral", shortName("Contracción lateral"))
    }

    @Test
    fun `it never leaves a name that says nothing`() {
        assertEquals("Dominadas", shortName("Dominadas"))
        assertEquals("Contractora", shortName("Contractora"))
        assertEquals("«Row» alone could be any of them", "Cable row", shortName("Cable row"))
        assertEquals("Encogimiento", shortName("Encogimiento con barra"))
    }

    @Test
    fun `two that would read the same keep their whole name`() {
        val names = shortNames(listOf("Curl con barra", "Curl con mancuernas", "Press inclinado con mancuernas"))
        assertEquals("Curl con barra", names["Curl con barra"])
        assertEquals("Curl con mancuernas", names["Curl con mancuernas"])
        assertEquals("Press inclinado", names["Press inclinado con mancuernas"])
    }
}
