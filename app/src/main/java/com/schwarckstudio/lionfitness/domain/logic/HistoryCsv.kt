package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalText
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * El historial como una hoja de cálculo: una fila por serie, del primer entrenamiento al último. Donde los decimales
 * llevan coma, las columnas se separan con punto y coma, que es lo que esperan allí las hojas de cálculo.
 */
object HistoryCsv {
    private val date = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ROOT)

    fun of(workouts: List<WorkoutReport>, locale: Locale, zone: ZoneId = ZoneId.systemDefault()): String {
        val separator = if (DecimalFormatSymbols.getInstance(locale).decimalSeparator == ',') ";" else ","
        fun number(value: Double?) = value?.takeIf { it > 0 }?.toLocalText(locale, 3).orEmpty()
        val header = listOf(
            inLanguage("Fecha", "Date"), inLanguage("Entrenamiento", "Workout"), inLanguage("Duración (min)", "Duration (min)"),
            inLanguage("Ejercicio", "Exercise"), inLanguage("Serie", "Set"), inLanguage("Tipo", "Type"), inLanguage("Peso (kg)", "Weight (kg)"),
            inLanguage("Repeticiones", "Reps"), inLanguage("Tiempo (s)", "Time (s)"), inLanguage("Distancia (km)", "Distance (km)"), "RPE",
            inLanguage("Récord", "Record"), inLanguage("Nota", "Note")
        )
        val rows = workouts.sortedBy { it.startTime }.flatMap { workout ->
            workout.exercises.flatMap { exercise ->
                exercise.sets.map { set ->
                    listOf(
                        date.format(Instant.ofEpochMilli(workout.startTime).atZone(zone)), text(workout.name), (workout.seconds / 60).toString(),
                        text(exercise.name ?: exercise.exerciseId), set.setNumber.toString(), set.type.toDisplayName(), number(set.weight),
                        set.reps.takeIf { it > 0 }?.toString().orEmpty(), set.timeDuration?.takeIf { it > 0 }?.toString().orEmpty(),
                        number(set.distance?.div(1000)), number(set.rpe?.toDouble()), if (set.isPersonalRecord) inLanguage("sí", "yes") else "",
                        text(workout.session.note.orEmpty())
                    )
                }
            }
        }
        return (listOf(header) + rows).joinToString("\r\n", postfix = "\r\n") { row -> row.joinToString(separator) { quoted(it, separator) } }
    }

    /** Lo que empieza así lo toma la hoja de cálculo por una fórmula, y un nombre puede venir de una rutina ajena. */
    private fun text(value: String) = if (value.firstOrNull() in listOf('=', '+', '-', '@')) "'$value" else value

    private fun quoted(value: String, separator: String) =
        if (listOf(separator, "\"", "\n", "\r").any { it in value }) "\"${value.replace("\"", "\"\"")}\"" else value
}
