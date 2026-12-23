package com.schwarckstudio.lionfitness.ui.components.exercises

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExerciseFiguresTest {

    private val catalog = Json.parseToJsonElement(File("src/main/assets/exercises.json").readText()).jsonArray.map { it.jsonObject }
        .map { it.getValue("es").jsonPrimitive.content to it.getValue("en").jsonPrimitive.content }

    @Test
    fun `an exercise has the same figure in both languages`() {
        assertEquals(emptyList<String>(), catalog.filter { (es, en) -> exerciseFigure(es) != exerciseFigure(en) }.map { (es, en) -> "$es (${exerciseFigure(es)}) / $en (${exerciseFigure(en)})" })
    }

    @Test
    fun `more than half of the catalog has its own and every figure is used`() {
        val used = catalog.mapNotNull { (es) -> exerciseFigure(es) }
        assertTrue("${used.size} of ${catalog.size}", used.size * 2 > catalog.size)
        assertEquals("only the server catalog has these", setOf(ExerciseFigure.Superman), ExerciseFigure.entries.toSet() - used.toSet())
    }

    @Test
    fun `the machine and the grip change the figure`() {
        assertEquals(ExerciseFigure.BenchPress, exerciseFigure("Press de banca con barra"))
        assertEquals(ExerciseFigure.DumbbellBenchPress, exerciseFigure("Press de banca con mancuernas"))
        assertEquals(ExerciseFigure.InclineDumbbellPress, exerciseFigure("Press inclinado con mancuernas"))
        assertEquals(ExerciseFigure.LyingLegCurl, exerciseFigure("Curl femoral acostado"))
        assertEquals(ExerciseFigure.DumbbellCurl, exerciseFigure("Curl martillo"))
    }

    @Test
    fun `without a figure that shows it well there is none`() {
        assertNull(exerciseFigure("Press inclinado en polea"))
        assertNull(exerciseFigure("Estiramiento de pecho"))
        assertNull(exerciseFigure("Lo que inventó mi primo"))
    }
}
