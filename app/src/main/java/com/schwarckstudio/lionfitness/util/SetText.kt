package com.schwarckstudio.lionfitness.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.schwarckstudio.lionfitness.domain.model.Mark
import java.util.Locale
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet

/**
 * Una serie en una línea: "62,5 kg × 9", "9 reps", "1:30" o "5,2 km · 28:10". Vacío si no hay nada que decir.
 * [reps] es texto porque puede ser un rango ("8-12"). Las unidades se escriben igual en los dos idiomas.
 */
fun setText(locale: Locale, weight: Double?, reps: String?, seconds: Int? = null, meters: Double? = null): String {
    val kilos = weight?.takeIf { it > 0 }?.let { it.weightText(locale) }
    val time = seconds?.takeIf { it > 0 }?.let { clockText(it.toLong()) }
    val distance = meters?.takeIf { it > 0 }?.let { distanceText(it, locale) }
    return when {
        distance != null -> listOfNotNull(distance, time).joinToString(" · ")
        time != null -> listOfNotNull(kilos, time).joinToString(" × ")
        reps != null -> if (kilos != null) "$kilos × $reps" else "$reps reps"
        else -> kilos.orEmpty()
    }
}

fun Mark.text(locale: Locale): String = setText(locale, weight, reps.toString(), seconds, meters)

@Composable
@ReadOnlyComposable
fun Mark.text(): String = text(appLocale)

/** Lo que se espera de una serie que aún no se hace, o vacío si no hay ninguna referencia. */
fun ActiveWorkoutSet.planText(measure: Measure, locale: Locale): String = toLog(measure).let { mark ->
    val range = if (measure.hasReps) reps?.toString() ?: targetReps ?: previousReps?.toString() ?: carried?.reps?.takeIf { it > 0 }?.toString() else null
    setText(locale, mark.weight, range, mark.seconds, mark.meters)
}

@Composable
@ReadOnlyComposable
fun ActiveWorkoutSet.planText(measure: Measure): String = planText(measure, appLocale)

/** "400 m" o "5,2 km". */
fun distanceText(meters: Double, locale: Locale): String =
    if (meters < 1000) "${meters.toLocalText(locale, 0)} m" else "${(meters / 1000).toLocalText(locale, 2)} km"

/** El ritmo de una carrera: "5:25 /km". */
fun paceText(seconds: Int, meters: Double): String = "${clockText((seconds / (meters / 1000)).toLong())} /km"

/**
 * El tiempo que alguien teclea. "1:30" y "130" son un minuto y medio: el teclado de números no suele traer los
 * dos puntos. Una cifra corta son segundos ("45") o, si [inMinutes], minutos ("30").
 */
fun String.toSecondsOrNull(inMinutes: Boolean = false): Int? {
    val parts = trim().split(':', '.', ',')
    if (parts.size > 1) {
        if (parts.all { it.isBlank() }) return null
        return parts.take(3).fold(0) { total, part -> total * 60 + (part.trim().toIntOrNull() ?: 0) }
    }
    val digits = filter { it.isDigit() }.take(6)
    return when {
        digits.isEmpty() -> null
        inMinutes && digits.length <= 3 -> digits.toInt() * 60
        digits.length <= 2 -> digits.toInt()
        else -> digits.takeLast(2).toInt() + digits.dropLast(2).takeLast(2).toInt() * 60 + (digits.dropLast(4).toIntOrNull() ?: 0) * 3600
    }
}
