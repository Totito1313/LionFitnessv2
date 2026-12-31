package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage
import java.time.LocalDate
import java.time.temporal.ChronoUnit

val HeavyThing.label: String get() = inLanguage(es, en)

/** Cuántos entrenos se hacen por semana, de media: en las últimas [weeks] o en las que se lleven, si son menos. */
fun workoutsPerWeek(days: List<LocalDate>, today: LocalDate, weeks: Int = 12): Double {
    val first = days.minOrNull() ?: return 0.0
    val span = (ChronoUnit.DAYS.between(first, today) + 1).coerceIn(7L, weeks * 7L)
    return days.count { it > today.minusDays(span) } * 7.0 / span
}
