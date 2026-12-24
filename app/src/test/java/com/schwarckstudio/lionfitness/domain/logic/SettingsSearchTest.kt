package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsSearchTest {
    private val items = listOf("Vibración" to "háptica", "Fondo en movimiento" to "animación olas", "Movimiento reducido" to "animaciones rebotes", "Tema" to "oscuro claro noche")

    private fun find(query: String) = matching(items, query, { it.first }, { it.second }).map { it.first }

    @Test
    fun `it finds by name or by what people call it, without accents`() {
        assertEquals(listOf("Vibración"), find("vibracion"))
        assertEquals(listOf("Tema"), find("Noche"))
        assertEquals(emptyList<String>(), find("precio"))
        assertEquals("nothing typed is nothing found", emptyList<String>(), find("  "))
    }

    @Test
    fun `what starts that way goes first and every word has to match`() {
        assertEquals(listOf("Movimiento reducido", "Fondo en movimiento"), find("movim"))
        assertEquals(listOf("Fondo en movimiento"), find("fondo olas"))
    }

    @Test
    fun `it says where to mark it`() {
        assertEquals(5..7, foundIn("Vibración", "ció"))
        assertEquals(5..7, foundIn("Vibración", "CIO"))
        assertNull(foundIn("Tema", "noche"))
        assertNull(foundIn("Tema", " "))
    }
}
