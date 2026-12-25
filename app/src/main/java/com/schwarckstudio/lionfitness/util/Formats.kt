package com.schwarckstudio.lionfitness.util

import android.icu.text.RelativeDateTimeFormatter
import android.icu.text.RelativeDateTimeFormatter.AbsoluteUnit
import android.icu.text.RelativeDateTimeFormatter.Direction
import android.icu.text.RelativeDateTimeFormatter.RelativeUnit
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

/** El idioma de la app, que puede no ser el del teléfono. */
val appLocale: Locale
    @Composable @ReadOnlyComposable get() = LocalConfiguration.current.locales[0]

/** 72.5 -> "72,5" en español. [grouping] separa los miles y no va en un campo que se edita. */
fun Double.toLocalText(locale: Locale, decimals: Int = 2, grouping: Boolean = false): String =
    NumberFormat.getNumberInstance(locale).apply {
        maximumFractionDigits = decimals
        isGroupingUsed = grouping
    }.format(this)

@Composable
@ReadOnlyComposable
fun Double.localText(decimals: Int = 2): String = toLocalText(appLocale, decimals, grouping = true)

/** Lo que cambió algo: "+5,8" o "−1,2", y "0" si no llega a verse. */
@Composable
@ReadOnlyComposable
fun Double.signedText(decimals: Int = 1): String {
    val text = abs(this).localText(decimals)
    return if (text == "0") text else (if (this > 0) "+" else "−") + text
}

/** Reloj: 65 -> "1:05", 3725 -> "1:02:05". */
fun clockText(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(Locale.ROOT, h, m, s) else "%d:%02d".format(Locale.ROOT, m, s)
}

/** Los minutos que se dicen de una duración, los mismos en toda la app: al más cercano, y menos de uno cuenta como uno. */
fun wholeMinutes(seconds: Long): Long = if (seconds <= 0) 0 else ((seconds + 30) / 60).coerceAtLeast(1)

/** Duración para leer: "55 min", "1 h 5 min". */
fun durationText(seconds: Long): String {
    if (seconds <= 0) return "0 min"
    val minutes = wholeMinutes(seconds)
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0L -> "$m min"
        m == 0L -> "$h h"
        else -> "$h h $m min"
    }
}

/** "20 dic", o "20 dic 2025" si no es de este año. */
fun dayText(millis: Long, locale: Locale): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    val skeleton = if (date.year == LocalDate.now().year) "dMMM" else "dMMMy"
    return date.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale))
}

fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

/** «Hace 5 minutos», «Ayer», «Hace 3 días» o, de más de una semana, el día. En el idioma de la app y no en el del teléfono, que es el que usa `DateUtils`. */
fun Instant.agoText(locale: Locale, now: Instant = Instant.now(), zone: ZoneId = ZoneId.systemDefault()): String {
    val minutes = ChronoUnit.MINUTES.between(this, now).coerceAtLeast(1)
    val days = ChronoUnit.DAYS.between(atZone(zone).toLocalDate(), now.atZone(zone).toLocalDate())
    val words = RelativeDateTimeFormatter.getInstance(locale)
    val text = when {
        minutes < 60 -> words.format(minutes.toDouble(), Direction.LAST, RelativeUnit.MINUTES)
        days <= 0 -> words.format((minutes / 60).toDouble(), Direction.LAST, RelativeUnit.HOURS)
        days == 1L -> words.format(Direction.LAST, AbsoluteUnit.DAY)
        days < 7 -> words.format(days.toDouble(), Direction.LAST, RelativeUnit.DAYS)
        else -> dayText(toEpochMilli(), locale)
    }
    return text.replaceFirstChar { it.titlecase(locale) }
}

/** «30 %» en español y «30%» en inglés. */
fun String.percent(locale: Locale = AppLanguage.locale): String = this + if (locale.language == "en") "%" else " %"

/** El lunes de la semana de esta fecha. */
fun LocalDate.weekStart(): LocalDate = minusDays((dayOfWeek.value - 1).toLong())

/** Fecha escrita con lo que pide [skeleton] ("EEEdMMM") en el orden de cada idioma. */
fun LocalDate.text(skeleton: String, locale: Locale): String =
    format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale))
