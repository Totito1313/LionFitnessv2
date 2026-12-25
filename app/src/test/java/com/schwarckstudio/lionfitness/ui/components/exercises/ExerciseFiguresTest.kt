package com.schwarckstudio.lionfitness.ui.components.exercises

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class ExerciseFiguresTest {

    private fun read(file: String) = Json.parseToJsonElement(File(file).readText()).jsonArray.map { it.jsonObject.mapValues { (_, value) -> runCatching { value.jsonPrimitive.content }.getOrDefault("") } }
    private val own = read("src/main/assets/exercises.json").map { it.getValue("es") to it.getValue("en") }
    private val server = read("src/main/assets/server_exercises.json").map { it.getValue("id") to it.getValue("es") }

    @Test
    fun `every exercise of both catalogs has a figure`() {
        assertEquals(emptyList<String>(), (own.flatMap { listOf(it.first, it.second) } + server.map { it.second }).filter { exerciseFigure(it) == null }.distinct())
    }

    @Test
    fun `an exercise has the same figure in both languages`() {
        assertEquals(emptyList<String>(), own.filter { (es, en) -> exerciseFigure(es) != exerciseFigure(en) }.map { (es, en) -> "$es (${exerciseFigure(es)}) / $en (${exerciseFigure(en)})" })
    }

    /** Las que no están en ningún catálogo, pero sí en los nombres que pone la gente. */
    private val typed = mapOf(
        "Press de pecho con kettlebell" to ExerciseFigure.PressFlatKb, "Press de hombros sentado a una mano con mancuerna" to ExerciseFigure.PressSitOneDb, "Elevación frontal alterna con mancuernas" to ExerciseFigure.FrontDb,
        "Elevación frontal en banco inclinado con mancuernas" to ExerciseFigure.FrontInclineDb, "Remo acostado con mancuernas" to ExerciseFigure.RowProneDb, "Subidas al cajón" to ExerciseFigure.StepUp, "Curl femoral en polea" to ExerciseFigure.LegCurlCable,
        "Peso muerto con kettlebell" to ExerciseFigure.DeadliftKb, "Press francés en el suelo con barra" to ExerciseFigure.SkullFloorBb, "Curl de muñeca tras la espalda con barra" to ExerciseFigure.WristCurlBack, "Rueda abdominal con pelota" to ExerciseFigure.RolloutBall,
        "Giro de torso en máquina" to ExerciseFigure.TwistMachine, "Limpiaparabrisas" to ExerciseFigure.Windshield, "Paseo del granjero con kettlebells" to ExerciseFigure.FarmerWalkKb, "Aperturas de pecho con banda" to ExerciseFigure.FlyBand
    )

    @Test
    fun `every figure can come up`() {
        assertEquals(typed, typed.mapValues { exerciseFigure(it.key) })
        val used = (own.flatMap { listOf(it.first, it.second) } + server.map { it.second }).mapNotNull { exerciseFigure(it) }.toSet() + typed.values
        // Solo las dice el nombre en inglés del catálogo del servidor, que no va en el repo
        assertEquals(emptySet<ExerciseFigure>(), ExerciseFigure.entries.toSet() - used - setOf(ExerciseFigure.HipAbductionLying))
    }

    @Test
    fun `what it is done with and on changes the figure`() {
        val said = mapOf(
            "Press de banca con barra" to ExerciseFigure.PressFlatBb, "Press de banca con mancuernas" to ExerciseFigure.PressFlatDb, "Press inclinado en polea" to ExerciseFigure.PressInclineCable, "Press de pecho con mancuernas en pelota" to ExerciseFigure.PressBallDb,
            "Curl femoral acostado" to ExerciseFigure.LegCurlLying, "Curl martillo" to ExerciseFigure.CurlHammer, "Pullover en banco declinado con barra" to ExerciseFigure.PullOverDeclineBb, "Remo inclinado con barra" to ExerciseFigure.RowBb,
            "Barbell Hip Thrust" to ExerciseFigure.HipThrustBb, "Cable Lateral Raise" to ExerciseFigure.LateralCable
        )
        assertEquals(said, said.mapValues { exerciseFigure(it.key) })
    }

    @Test
    fun `a name that does not say what it is has none`() = listOf("Lo que inventó mi primo", "Rutina de Ana", "Mi favorito").forEach { assertNull(it, exerciseFigure(it)) }

    /** Si falla, el índice es de antes: se rehace con la prueba de abajo. */
    @Test
    fun `the index says the same as the rules`() {
        assertEquals(emptyList<String>(), (own.flatMap { listOf(it.first, it.second) } + server.map { it.second }).filter { exerciseFigure(it) != figureByRules(it) }.distinct())
    }

    /**
     * Rehace el índice, y build/figuras.txt para repasarlas a ojo: qué le toca a cada nombre. LION_FIGURES es el catálogo del servidor en inglés, que no va en el repo.
     */
    @Test
    fun `write the index`() {
        val english = System.getenv("LION_FIGURES"); assumeTrue(english != null)
        val names = read(english!!).associate { it.getValue("id") to it.getValue("name") }
        val all = server.map { (id, es) -> Triple(es, names[id].orEmpty(), id) } + own.map { Triple(it.first, it.second, "propio") }
        File("../build/figuras.txt").writeText(all.joinToString("\n") { (es, en, id) -> "${figureByRules(es)}|${figureByRules(en)}|$es|$en|$id" })
        // El mismo ejercicio, con la misma figura en los dos idiomas: manda el nombre que más dice, el inglés
        val found = sortedMapOf<Int, ExerciseFigure>()
        all.forEach { (es, en, _) -> (figureByRules(es) to figureByRules(en)).let { (a, b) -> b?.let { found[key(en)] = it }; (a ?: b)?.let { found[key(es)] = it } } }
        val kinds = found.values.distinct()
        java.io.DataOutputStream(File("src/main/resources/figures.bin").apply { parentFile!!.mkdirs() }.outputStream().buffered()).use { out ->
            out.writeShort(kinds.size); kinds.forEach { out.writeUTF(it.name) }
            out.writeInt(found.size); found.keys.forEach(out::writeInt); found.values.forEach { out.writeShort(kinds.indexOf(it)) }
        }
    }
}
