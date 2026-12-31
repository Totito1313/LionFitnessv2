package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchRepsTest {
    private data class Item(val id: String, val es: String, val en: String, val equipment: String, val target: String, val measure: Measure) {
        fun counts(name: String = es) = WatchReps.canCount(id, name, equipment, target, measure)
    }

    private val catalog = Json.parseToJsonElement(File("src/main/assets/exercises.json").readText()).jsonArray.map { it.jsonObject }.map { item ->
        fun text(key: String) = item[key]?.jsonPrimitive?.content.orEmpty()
        Item(text("id"), text("es"), text("en"), text("equipment"), text("target"), text("measure").ifEmpty { "WEIGHT" }.let(Measure::valueOf))
    }

    private fun counts(name: String, equipment: String, target: String, measure: Measure = Measure.WEIGHT) = WatchReps.canCount("0001", name, equipment, target, measure)

    @Test
    fun `counts what lifts the hand`() {
        assertTrue(counts("Press de banca con barra", "barbell", "pectorals"))
        assertTrue(counts("Sentadilla con barra", "barbell", "quads"))
        assertTrue(counts("Elevaciones laterales", "dumbbell", "delts"))
        assertTrue(counts("Jalón al pecho", "cable", "lats"))
        assertTrue(counts("Press de pecho en máquina", "leverage machine", "pectorals"))
        assertTrue(counts("Sentadillas", "body weight", "quads", Measure.BODYWEIGHT))
        assertTrue(counts("Patada de tríceps", "dumbbell", "triceps"))
        // «Supino» no es «pino»
        assertTrue(counts("Jalón supino", "cable", "lats"))
    }

    @Test
    fun `counts the sit-ups where the hands go with the chest`() {
        assertTrue(counts("Abdominales", "body weight", "abs", Measure.BODYWEIGHT))
        assertTrue(counts("Crunch en polea", "cable", "abs"))
        assertFalse(counts("Elevación de piernas colgado", "body weight", "abs", Measure.BODYWEIGHT))
        assertFalse(counts("Crunch inverso", "body weight", "abs", Measure.BODYWEIGHT))
        assertFalse(counts("Rueda abdominal", "wheel roller", "abs", Measure.BODYWEIGHT))
        assertFalse(counts("Bicicleta abdominal", "body weight", "abs", Measure.BODYWEIGHT))
    }

    @Test
    fun `does not promise what it cannot see`() {
        assertFalse(counts("Prensa de piernas", "sled machine", "quads"))
        assertFalse(counts("Extensión de piernas", "leverage machine", "quads"))
        assertFalse(counts("Curl femoral tumbado", "leverage machine", "hamstrings"))
        assertFalse(counts("Dominadas", "body weight", "lats", Measure.BODYWEIGHT))
        assertFalse(counts("Flexiones", "body weight", "pectorals", Measure.BODYWEIGHT))
        assertFalse(counts("Elevación de gemelos con barra", "barbell", "calves"))
        assertFalse(counts("Encogimientos con mancuernas", "dumbbell", "traps"))
        assertFalse(counts("Plancha", "body weight", "abs", Measure.TIME))
        assertFalse(counts("Patada de glúteo en polea", "cable", "glutes"))
        assertFalse(counts("Flexiones en pino", "body weight", "delts", Measure.BODYWEIGHT))
        assertFalse(counts("Levantada turca", "kettlebell", "delts"))
    }

    @Test
    fun `says the same in both languages`() {
        assertEquals(emptyList<String>(), catalog.filter { it.counts(it.es) != it.counts(it.en) }.map { "${it.id}: ${it.es} / ${it.en}" })
    }

    @Test
    fun `a good part of the catalog counts, and never something measured in time or distance`() {
        val counted = catalog.filter { it.counts() }
        File("../build/tmp").mkdirs()
        File("../build/tmp/cuenta.txt").writeText(counted.joinToString("\n") { "SI ${it.equipment} | ${it.target} | ${it.es}" } + "\n" + (catalog - counted.toSet()).filter { it.measure.hasReps }.joinToString("\n") { "NO ${it.equipment} | ${it.target} | ${it.es}" })
        assertTrue("${counted.size} of ${catalog.size}", counted.size in 150..230)
        assertTrue(counted.all { it.measure.hasReps })
    }
}
