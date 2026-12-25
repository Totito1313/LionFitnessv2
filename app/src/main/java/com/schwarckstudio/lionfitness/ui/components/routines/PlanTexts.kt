package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.domain.model.LastTime
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.distanceText
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightNumber
import com.schwarckstudio.lionfitness.util.weightText
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Desde cuántos días sin hacer una rutina se avisa en lugar de decir cuánto cambió. */
private const val LONG_AGO = 10

/** «8-12» o «8»; null si no pide repeticiones. */
val RoutineSetEntity.repsText: String?
    get() {
        val most = repsMax?.takeIf { it > repsMin }
        return if (repsMin <= 0) most?.toString() else if (most != null) "$repsMin-$most" else repsMin.toString()
    }

/** «5/3/1» si cada serie pide lo suyo y son pocas; si no, de las que menos a las que más. Null si ninguna pide repeticiones. */
private val PlannedLine.repsText: String?
    get() {
        val asked = workingSets.ifEmpty { sets }.map { it.repsText ?: return main?.repsText }
        return when {
            asked.distinct().size <= 1 -> asked.firstOrNull()
            asked.size <= FEW_SETS && asked.all { it.toIntOrNull() != null } -> asked.joinToString("/")
            else -> main?.repsText
        }
    }

private const val FEW_SETS = 4

/** «65-85 %» si el porcentaje cambia de una serie a otra. */
private fun PlannedLine.percentText(locale: Locale): String? =
    workingSets.mapNotNull { it.percent }.ifEmpty { null }?.let { (if (it.min() == it.max()) "${it.first()}" else "${it.min()}-${it.max()}").percent(locale) }

/** «60-77,5 kg» si el peso cambia de una serie a otra. */
private fun PlannedLine.weightText(locale: Locale): String? {
    val asked = workingSets.mapNotNull { set -> set.targetWeight?.takeIf { it > 0 } }.ifEmpty { return main?.targetWeight?.takeIf { it > 0 }?.weightText(locale) }
    return if (asked.min() == asked.max()) asked.first().weightText(locale) else "${asked.min().weightNumber(locale)}-${asked.max().weightText(locale)}"
}

/** Lo que pide un ejercicio en lo que ocupa una cifra: «72,5 × 6-8», «3 × 1:00», «5 km». */
fun PlannedLine.valueText(locale: Locale): String {
    val set = main ?: return ""
    val sets = workingSets.size.coerceAtLeast(1)
    val kilos = percentText(locale) ?: set.targetWeight?.takeIf { it > 0 }?.weightNumber(locale)
    val meters = set.distance?.takeIf { it > 0 }
    val seconds = set.timeDuration?.takeIf { it > 0 }
    return when {
        meters != null -> distanceText(meters, locale)
        seconds != null -> "$sets × ${clockText(seconds.toLong())}"
        set.repsText != null -> repsText?.takeIf { '/' in it } ?: "${kilos ?: sets} × ${set.repsText}"
        else -> kilos?.let { "$sets × $it" + if (set.percent == null) " ${Units.weight}" else "" }.orEmpty()
    }
}

/** Lo mismo, entero: «3 × 6-8, 72,5 kg». El reloj, si lo lleva, se dice aparte. */
fun PlannedLine.planText(locale: Locale): String {
    val set = main ?: return ""
    // Por porcentaje, y lo que sale si ya se sabe el máximo
    val kilos = listOfNotNull(percentText(locale), weightText(locale)).joinToString(", ").ifEmpty { null }
    val sets = this.sets.size
    return when {
        set.distance != null && set.distance > 0 -> listOfNotNull(distanceText(set.distance, locale), set.timeDuration?.takeIf { it > 0 }?.let { clockText(it.toLong()) }).joinToString(", ")
        set.timeDuration != null && set.timeDuration > 0 -> listOfNotNull("$sets × ${clockText(set.timeDuration.toLong())}", kilos).joinToString(", ")
        repsText != null -> listOfNotNull(if ('/' in repsText.orEmpty()) repsText else "$sets × $repsText", kilos).joinToString(", ")
        else -> listOfNotNull("$sets ×", kilos).joinToString(" ")
    }
}

/** «Hoy», «Mañana» o «El viernes». */
@Composable
fun daysAheadText(ahead: Int): String = when (ahead) {
    0 -> stringResource(R.string.home_today)
    1 -> stringResource(R.string.plans_tomorrow)
    else -> stringResource(R.string.plans_on_day, weekDayAhead(ahead))
}

/** «Te toca hoy», «Te toca el viernes». */
@Composable
fun upNextText(ahead: Int): String = when (ahead) {
    0 -> stringResource(R.string.plans_next_today)
    1 -> stringResource(R.string.plans_next_tomorrow)
    else -> stringResource(R.string.plans_next_on, weekDayAhead(ahead))
}

/** El día de la semana, en mitad de una frase. */
@Composable
@ReadOnlyComposable
fun weekDayAhead(ahead: Int): String = LocalDate.now().plusDays(ahead.toLong()).dayOfWeek.getDisplayName(TextStyle.FULL, appLocale)

/** «Hoy», «Ayer» o «Hace 5 días». */
@Composable
fun daysAgoText(day: LocalDate): String = when (val days = ChronoUnit.DAYS.between(day, LocalDate.now()).toInt()) {
    0 -> stringResource(R.string.home_today)
    1 -> stringResource(R.string.plans_yesterday)
    else -> pluralStringResource(R.plurals.rest_days_ago, days, days)
}

/** Con cuatro kilos de lastre y una carrera, lo que cuenta es la carrera. */
private val LastTime.tellsKilos: Boolean get() = kilos > 0 && (meters <= 0 || kilos >= 500)

/** Lo que mejor cuenta esa vez: los kilos, los kilómetros o, sin nada de eso, las series. */
@Composable
fun LastTime.valueText(): String = when {
    tellsKilos -> kilos.weighed(0)
    meters > 0 -> distanceText(meters, appLocale)
    else -> pluralStringResource(R.plurals.train_sets_count, sets, sets)
}

/** Lo que acompaña a la cifra, con su color: cuánto subió o, si ya hace mucho, cuánto hace. */
@Composable
fun LastTime.note(): Pair<String, Color> {
    val colors = LionTheme.colors
    val long = ChronoUnit.DAYS.between(day, LocalDate.now()) >= LONG_AGO
    val change = change?.takeIf { !long && tellsKilos && Math.abs(it) >= 1 }
    return when {
        long -> daysAgoText(day) to colors.WarningText
        change != null -> change.signedWeight(0) to if (change > 0) colors.PositiveText else colors.TextSecondary
        else -> daysAgoText(day) to colors.TextSecondary
    }
}
