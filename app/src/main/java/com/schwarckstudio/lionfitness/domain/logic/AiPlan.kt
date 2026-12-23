package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Exercise
import java.text.Normalizer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** Lo que se entendió de la respuesta de una IA. */
data class AiPlan(
    val routines: List<RoutineDraft>,
    /** Los ejercicios que nombró y no están en el catálogo. Se dicen: no se cambian por otros parecidos. */
    val unknown: List<String>
)

/**
 * Lee las rutinas que propone una IA en [text], con el formato que le explica [aiGuide]. Vale la respuesta entera, con lo
 * que diga alrededor. Null si no trae ninguna rutina con ejercicios de [catalog].
 */
fun readAiPlan(text: String, catalog: List<Exercise>): AiPlan? {
    val byId = catalog.associateBy { it.id }
    // Un ejercicio propio, o uno que sí se lista, manda sobre el repetido que se llama igual
    val byName = catalog.sortedByDescending { it.sameAs == null }.asReversed().associateBy { it.name.plain() }
    val byWords = catalog.filter { it.sameAs == null }.groupBy { it.name.words() }.filterValues { it.size == 1 }.mapValues { it.value.single() }
    val unknown = mutableListOf<String>()
    fun find(name: String): Exercise? = byId[name] ?: byName[name.plain()] ?: byWords[name.words()] ?: null.also { unknown += name }

    val routines = jsonIn(text).flatMap { it.routines() }.mapNotNull { routine ->
        val exercises = routine.list("exercises").mapNotNull { (it as? JsonObject)?.draft(::find) }.distinctBy { it.exercise.id }
        val name = routine.text("name")?.take(MOST_NAME) ?: return@mapNotNull null
        RoutineDraft(name, exercises, routine.text("note").orEmpty()).takeIf { exercises.isNotEmpty() }
    }
    return AiPlan(routines, unknown.distinct()).takeIf { routines.isNotEmpty() }
}

private const val MOST_NAME = 60

private fun JsonObject.draft(find: (String) -> Exercise?): DraftExercise? {
    val exercise = find(text("exercise") ?: text("name") ?: return null) ?: return null
    val measure = exercise.measure
    val reps = text("reps")?.let { asked -> Regex("\\d+").findAll(asked).mapNotNull { it.value.toIntOrNull() }.filter { it in 1..DraftExercise.MOST_REPS_ASKED }.toList() }.orEmpty()
    val rpe = number("rpe") ?: number("rir")?.let { 10 - it }
    return DraftExercise(
        exercise = exercise,
        sets = number("sets")?.toInt()?.coerceIn(1, DraftExercise.MOST_SETS) ?: measure.usualSets,
        reps = if (!measure.hasReps) null else if (reps.isEmpty()) DraftExercise.usualReps(measure) else reps.min()..reps.max(),
        kilos = number("kg")?.takeIf { it > 0 && it <= MOST_KILOS },
        rpe = rpe?.takeIf { it in 5.0..10.0 }?.toFloat(),
        restSeconds = number("rest_seconds")?.toInt()?.takeIf { it in 10..900 } ?: DraftExercise.USUAL_REST,
        seconds = number("seconds")?.toInt()?.takeIf { it > 0 && !measure.hasReps },
        meters = number("meters")?.takeIf { it > 0 && measure == Measure.DISTANCE },
        why = text("why") ?: text("note").orEmpty()
    )
}

private const val MOST_KILOS = 1_000.0

private fun JsonElement.routines(): List<JsonObject> = when {
    this is JsonArray -> flatMap { it.routines() }
    this !is JsonObject -> emptyList()
    "routines" in this -> list("routines").filterIsInstance<JsonObject>()
    "exercises" in this -> listOf(this)
    else -> emptyList()
}

private fun JsonObject.list(key: String): List<JsonElement> = (get(key) as? JsonArray).orEmpty()
private fun JsonObject.text(key: String): String? = (get(key) as? JsonPrimitive)?.contentOrNull?.trim()?.ifEmpty { null }
private fun JsonObject.number(key: String): Double? = text(key)?.replace(',', '.')?.toDoubleOrNull()

private val lenient = Json { isLenient = true }

/** Cada objeto JSON que hay en un texto, por fuera: las IA lo rodean de explicaciones. */
private fun jsonIn(text: String): List<JsonElement> = buildList {
    var start = -1
    var depth = 0
    var quoted = false
    var escaped = false
    text.forEachIndexed { index, char ->
        when {
            depth > 0 && escaped -> escaped = false
            depth > 0 && quoted && char == '\\' -> escaped = true
            depth > 0 && char == '"' -> quoted = !quoted
            quoted -> Unit
            char == '{' -> if (depth++ == 0) start = index
            char == '}' && depth > 0 -> if (--depth == 0) runCatching { lenient.parseToJsonElement(text.substring(start, index + 1)) }.getOrNull()?.let(::add)
        }
    }
}

/** Sin tildes, mayúsculas ni signos. */
private fun String.plain(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").replace(Regex("[^a-z0-9]+"), " ").trim()

/** Las palabras que dicen algo, en cualquier orden: «curl de bíceps con barra» y «curl con barra de bíceps» son lo mismo. */
private fun String.words(): Set<String> = plain().split(' ').toSet() - SMALL_WORDS

private val SMALL_WORDS = setOf("de", "del", "con", "en", "la", "el", "los", "las", "a", "al", "y", "the", "with", "on", "of", "and", "in", "to")
