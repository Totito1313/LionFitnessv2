package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.usecase.BodyFacts
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToLong
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Lo que se le puede contar a una IA, por partes. */
enum class AiPart(private val es: String, private val en: String, private val esNote: String, private val enNote: String) {
    Profile("Perfil y ajustes", "Profile and settings", "Objetivo, edad, altura, peso, discos y descanso", "Goal, age, height, weight, plates and rest"),
    Training("Entrenamientos", "Workouts", "Cada serie: peso, repeticiones y esfuerzo", "Every set: weight, reps and effort"),
    Strength("Fuerza y progreso", "Strength and progress", "El máximo estimado de cada ejercicio y hacia dónde va", "Each exercise’s estimated max and where it is heading"),
    Muscles("Músculos y rangos", "Muscles and ranks", "Series por semana, metas y rango", "Sets per week, goals and rank"),
    Body("Medidas", "Measurements", "Peso, grasa y perímetros", "Weight, fat and girths"),
    Routines("Rutinas y ejercicios", "Routines and exercises", "Lo que tienes armado y el catálogo, para que proponga con él", "What you have set up and the catalogue, so it can suggest from it"),
    Journal("Cómo te sentiste", "How you felt", "Tus notas, molestias y energía", "Your notes, aches and energy");

    val label: String get() = inLanguage(es, en)
    val note: String get() = inLanguage(esNote, enNote)
}

/** Hasta cuándo se mira hacia atrás. Null es todo. */
enum class AiSpan(val weeks: Long?) { Month(5), Quarter(13), Year(52), All(null) }

data class AiRoutine(val name: String, val note: String, val sets: List<RoutineSetEntity>, val inUse: Boolean = false)

/** Todo de donde sale el paquete. No lleva nombre, correo ni foto: a la IA no le hacen falta. */
data class AiFacts(
    val reports: List<WorkoutReport>,
    val body: BodyFacts,
    val goal: String? = null,
    val sex: String? = null,
    val age: Int? = null,
    val setGoals: Map<Muscle, SetGoal> = emptyMap(),
    val weightGoal: Double? = null,
    val effortAsRir: Boolean = false,
    val restSeconds: Int = 0,
    val barKilos: Double = 0.0,
    val plates: Set<Double> = emptySet(),
    val routines: List<AiRoutine> = emptyList(),
    val journal: List<JournalEntryEntity> = emptyList(),
    val catalog: List<Exercise> = emptyList(),
    val language: String = "es",
    val appVersion: String = ""
)

/** Lo que hay de una parte, para no ofrecer la que saldría vacía. */
fun AiFacts.has(part: AiPart): Boolean = when (part) {
    AiPart.Profile -> true
    AiPart.Training, AiPart.Strength, AiPart.Muscles -> reports.isNotEmpty()
    AiPart.Body -> body.series.isNotEmpty()
    AiPart.Routines -> catalog.isNotEmpty()
    AiPart.Journal -> journal.isNotEmpty()
}

/**
 * Lo que la app sabe de la persona, para que una IA lo entienda sin haber visto nunca la app: primero una guía de cómo se
 * lee y qué se puede hacer con ello, y luego las [parts] elegidas. [request] es lo que la persona le pide. Las claves van siempre en inglés; los textos, en el
 * idioma de la persona. Lo que no se sabe no aparece.
 */
fun aiPackage(facts: AiFacts, parts: Set<AiPart>, span: AiSpan, today: LocalDate, request: String? = null): JsonObject {
    val from = span.weeks?.let { today.minusWeeks(it).plusDays(1) }
    val dated = facts.reports.map { it.startTime.toLocalDate() to it }.filter { (day, _) -> day <= today && (from == null || day >= from) }.sortedBy { it.first }
    val start = dated.firstOrNull()?.first ?: from ?: today
    val names = facts.catalog.associate { it.id to it.name }
    return obj(
        "app" to "LionFitness", "app_version" to facts.appVersion.ifEmpty { null }, "format" to FORMAT, "created" to today, "language" to facts.language,
        "period" to obj("from" to start, "to" to today),
        "request" to request?.trim()?.ifEmpty { null }, "guide" to aiGuide(parts),
        "profile" to if (AiPart.Profile in parts) profile(facts, today) else null,
        "workouts" to if (AiPart.Training in parts) list(dated) { (day, report) -> workout(day, report) } else null,
        "strength" to if (AiPart.Strength in parts) list(liftsOf(facts.reports, start, today)) { lift ->
            obj(
                "exercise" to lift.exercise.name, "estimated_max_kg" to lift.now.takeIf { lift.reps == null }, "best_reps_at_bodyweight" to lift.reps, "change_percent" to lift.change, "state" to lift.state.name.lowercase(),
                "weeks_since_best" to lift.weeksSinceBest, "history" to list(lift.points) { obj("date" to it.day, "estimated_max_kg" to it.max) }
            )
        } else null,
        "muscles" to if (AiPart.Muscles in parts) muscles(facts, start, today) else null,
        "ranks" to if (AiPart.Muscles in parts) Ranks.boardOf(facts.reports, facts.body.form, today, facts.body::weightOn)?.let { board ->
            obj(
                "scale" to list(Rank.entries) { JsonPrimitive(it.label) }, "overall" to board.overall?.rank?.label,
                "muscles" to list(board.muscles) {
                    obj("muscle" to it.muscle.label, "rank" to it.score.rank.label, "exercise" to it.lift.exercise.name, "estimated_max_kg" to it.lift.max, "kg_to_next" to it.lift.toNext)
                }
            )
        } else null,
        "body" to if (AiPart.Body in parts) JsonObject(facts.body.series.entries.associate { (metric, all) ->
            "${metric.name.lowercase()}_${if (metric.unit == "%") "percent" else metric.unit}" to
                list(all.filter { from == null || it.day >= from.toEpochDay() }.ifEmpty { all.takeLast(1) }) { obj("date" to LocalDate.ofEpochDay(it.day), "value" to it.value) }
        }) else null,
        "routines" to if (AiPart.Routines in parts) list(facts.routines) { routine ->
            obj(
                "name" to routine.name, "note" to routine.note.ifBlank { null }, "in_use" to routine.inUse,
                "exercises" to list(routine.sets.groupBy { it.exerciseId }.entries) { (id, sets) ->
                    obj("exercise" to (names[id] ?: id), "sets" to list(sets) { planned(it) })
                }
            )
        } else null,
        "journal" to if (AiPart.Journal in parts) list(facts.journal.filter { from == null || it.day >= from.toEpochDay() }.sortedBy { it.day }) { journal(it, names, facts.reports) } else null,
        "exercise_catalog" to if (AiPart.Routines in parts) catalog(facts.catalog) else null
    )
}

/** Cambia si un día se cambia el significado de una clave. */
private const val FORMAT = 1

private fun profile(facts: AiFacts, today: LocalDate) = obj(
    "goal" to facts.goal, "sex" to facts.sex, "age" to facts.age, "height_cm" to facts.body.height, "weight_kg" to facts.body.weightOn(today),
    "weight_goal_kg" to facts.weightGoal, "effort_shown_as" to if (facts.effortAsRir) "RIR" else "RPE",
    "usual_rest_seconds" to facts.restSeconds.takeIf { it > 0 }, "bar_kg" to facts.barKilos.takeIf { it > 0 },
    "plates_kg" to list(facts.plates.sortedDescending()) { number(it) }.takeIf { it.isNotEmpty() }
)

private fun workout(day: LocalDate, report: WorkoutReport) = obj(
    "date" to day, "name" to report.name, "minutes" to report.seconds / 60, "volume_kg" to report.volumeKg, "note" to report.session.note?.ifBlank { null },
    "exercises" to list(report.exercises) { exercise -> obj("exercise" to (exercise.name ?: exercise.exerciseId), "sets" to list(exercise.sets) { done(it, exercise.measure) }) }
)

private fun done(set: WorkoutSetEntity, measure: Measure) = obj(
    "type" to set.type.name.lowercase().takeIf { set.type != SetType.NORMAL }, "kg" to set.weight.takeIf { it > 0 }, "reps" to set.reps.takeIf { it > 0 && measure.hasReps },
    "seconds" to set.timeDuration?.takeIf { it > 0 }, "meters" to set.distance?.takeIf { it > 0 }, "rpe" to set.rpe?.toDouble(), "record" to true.takeIf { set.isPersonalRecord }
)

private fun planned(set: RoutineSetEntity) = obj(
    "type" to set.type.name.lowercase().takeIf { set.type != SetType.NORMAL },
    "reps" to set.repsMin.takeIf { it > 0 }?.let { least -> set.repsMax?.takeIf { it > least }?.let { "$least-$it" } ?: "$least" }, "kg" to set.targetWeight?.takeIf { it > 0 },
    "rpe" to set.targetRpe?.toDouble(), "rest_seconds" to set.restTimeSeconds, "seconds" to set.timeDuration?.takeIf { it > 0 }, "meters" to set.distance?.takeIf { it > 0 }
)

/** Las series de cada músculo, semana a semana, y la meta de cada uno. Más atrás de [MOST_WEEKS] ya no dice nada de hoy. */
private fun muscles(facts: AiFacts, start: LocalDate, today: LocalDate): JsonObject {
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val mondays = generateSequence(monday) { it.minusWeeks(1) }.take(MOST_WEEKS).takeWhile { it.plusDays(6) >= start }.toList().asReversed()
    return obj(
        "sets_per_week" to list(mondays) { week ->
            val trained = facts.reports.trainedIn(week)
            obj("week_of" to week, "sets" to JsonObject(Muscle.entries.associate { it.label to trained.setsFor(it) }.filterValues { it > 0 }.mapValues { number(it.value.toDouble()) }))
        },
        "weekly_goals" to JsonObject(facts.setGoals.filterValues { it.isFollowed }.entries.associate { (muscle, goal) -> muscle.label to JsonPrimitive("${goal.from}-${goal.to}") })
    )
}

private const val MOST_WEEKS = 26

private fun journal(entry: JournalEntryEntity, names: Map<String, String>, reports: List<WorkoutReport>) = obj(
    "date" to LocalDate.ofEpochDay(entry.day), "workout" to entry.sessionId?.let { id -> reports.find { it.id == id }?.name }, "exercise" to entry.exerciseId?.let { names[it] ?: it },
    "muscle" to entry.muscle?.label, "feeling_1_to_5" to entry.feeling, "energy_1_to_5" to entry.energy, "pain_0_to_4" to entry.pain, "pain_area" to entry.painArea?.label,
    "look_1_to_5" to entry.look, "note" to entry.note?.ifBlank { null }
)

/** Los nombres que la app conoce, por músculo. Los estiramientos y los repetidos no se proponen. */
private fun catalog(exercises: List<Exercise>) = JsonObject(
    exercises.filter { it.sameAs == null && !it.isStretch }.groupBy { exercise -> exercise.work.muscles.maxByOrNull { it.value }?.key?.label ?: inLanguage("Otros", "Other") }
        .toSortedMap().mapValues { (_, same) ->
            list(same.sortedBy { it.name }) { obj("name" to it.name, "equipment" to it.equipment.ifBlank { null }, "compound" to it.compound, "favorite" to true.takeIf { _ -> it.isFavorite }) }
        }
)

/** Cómo se lee lo que va detrás y qué puede hacer la persona con la respuesta. */
fun aiGuide(parts: Set<AiPart>): JsonObject = obj(
    "about" to inLanguage(
        "LionFitness es una app de Android para entrenar fuerza. Esto es lo que la persona ha registrado en ella y ha decidido contarte.",
        "LionFitness is an Android app for strength training. This is what the person has logged in it and chosen to tell you."
    ),
    "how_to_read" to texts(
        inLanguage("Los kilos, las repeticiones y las medidas son lo que se registró. Lo que falta es que no se sabe: no lo supongas, pregúntalo.", "Kilos, reps and measurements are what was logged. Anything missing is unknown: do not assume it, ask."),
        inLanguage("rpe es el esfuerzo de 1 a 10; las repeticiones en reserva (RIR) son 10 menos el rpe.", "rpe is effort from 1 to 10; reps in reserve (RIR) are 10 minus rpe."),
        inLanguage("Las series «warmup» no cuentan para el volumen, los récords ni las series por músculo.", "“warmup” sets do not count towards volume, records or sets per muscle."),
        if (AiPart.Strength in parts || AiPart.Muscles in parts) inLanguage(
            "estimated_max_kg es un máximo a una repetición estimado con la fórmula de Epley, no un levantamiento hecho. state dice hacia dónde va: new, rising, steady, stalled o falling.",
            "estimated_max_kg is a one-rep max estimated with the Epley formula, not a lift that was done. state says where it is heading: new, rising, steady, stalled or falling."
        ) else null,
        if (AiPart.Muscles in parts) inLanguage(
            "En sets_per_week una serie cuenta entera para el músculo principal y en parte para los que acompañan. Los rangos son una escala propia de la app, según el máximo estimado entre lo que se pesa.",
            "In sets_per_week a set counts in full for the main muscle and in part for the ones that help. Ranks are the app’s own scale, based on estimated max over body weight."
        ) else null,
        if (AiPart.Journal in parts) inLanguage("En journal, feeling, energy y look van de 1, peor, a 5, mejor; pain va de 0, ninguna molestia, a 4, tuvo que parar.", "In journal, feeling, energy and look go from 1, worst, to 5, best; pain goes from 0, none, to 4, had to stop.") else null
    ),
    "what_the_app_can_do" to texts(
        inLanguage("Rutinas con series, repeticiones, peso, esfuerzo y descanso por serie, y superseries; planes semanales y programas por fases.", "Routines with sets, reps, weight, effort and rest per set, and supersets; weekly plans and phased programs."),
        inLanguage("Entrenar con la rutina abierta: cronómetro de descanso, discos a poner, series de calentamiento y lo que se hizo la vez anterior.", "Training with the routine open: rest timer, plates to load, warm-up sets and what was done last time."),
        inLanguage("Metas de series por semana de cada músculo, meta de peso, medidas del cuerpo, rangos por músculo y notas de cómo se sintió.", "Weekly set goals per muscle, weight goal, body measurements, ranks per muscle and notes on how it felt.")
    ),
    "how_to_answer" to texts(
        inLanguage("Responde en español, claro y concreto, con los números de aquí. Di cuándo algo es una estimación o una opinión.", "Answer in English, clearly and concretely, with the numbers in here. Say when something is an estimate or an opinion."),
        inLanguage("No eres su médico: ante un dolor que se repite, aconséjale verlo con un profesional.", "You are not their doctor: for pain that keeps coming back, advise seeing a professional."),
        if (AiPart.Routines in parts) inLanguage(
            "Si propones una rutina, termina con un bloque JSON como el de routine_format. La persona lo copia y lo pega en LionFitness, en Rutinas › Traer de mi IA. Usa los nombres de exercise_catalog tal cual: los que no estén no se podrán guardar.",
            "If you suggest a routine, end with a JSON block like the one in routine_format. The person copies it and pastes it in LionFitness, under Routines › Bring from my AI. Use the names in exercise_catalog exactly: any that are not there cannot be saved."
        ) else null
    ),
    "routine_format" to if (AiPart.Routines in parts) obj(
        "routines" to JsonArray(listOf(obj(
            "name" to inLanguage("Empuje A", "Push A"), "note" to inLanguage("Para qué es", "What it is for"),
            "exercises" to JsonArray(listOf(obj(
                "exercise" to inLanguage("nombre del catálogo", "name from the catalogue"), "sets" to 4, "reps" to "6-8", "kg" to 70, "rir" to 2, "rest_seconds" to 150,
                "why" to inLanguage("Por qué, en una frase", "Why, in one sentence")
            )))
        )))
    ) else null
)

/** Un objeto sin lo que es null: lo que no se sabe no se nombra. */
private fun obj(vararg fields: Pair<String, Any?>): JsonObject =
    JsonObject(fields.mapNotNull { (key, value) -> value?.let { key to it.json() } }.toMap())

private fun Any.json(): JsonElement = when (this) {
    is JsonElement -> this
    is Double -> number(this)
    is Number -> JsonPrimitive(this)
    is Boolean -> JsonPrimitive(this)
    else -> JsonPrimitive(toString())
}

/** Con dos decimales y, si es entero, sin ninguno: ocupa menos y se lee igual. */
private fun number(value: Double): JsonElement {
    if (value.isNaN() || value.isInfinite()) return JsonNull
    val rounded = (value * 100).roundToLong()
    return if (rounded % 100 == 0L) JsonPrimitive(rounded / 100) else JsonPrimitive(rounded / 100.0)
}

private fun <T> list(items: Iterable<T>, element: (T) -> JsonElement) = JsonArray(items.map(element))
private fun texts(vararg lines: String?) = JsonArray(lines.filterNotNull().map(::JsonPrimitive))
