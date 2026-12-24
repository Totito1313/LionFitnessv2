package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Semanas seguidas con al menos un entrenamiento. La actual cuenta si ya se entrenó, y si no, no la rompe. */
fun weekStreak(days: Set<LocalDate>, today: LocalDate): Int {
    val weeks = days.map { it.weekStart() }.toSet()
    var week = today.weekStart()
    if (week !in weeks) week = week.minusWeeks(1)
    val start = week
    while (week in weeks) week = week.minusWeeks(1)
    return ChronoUnit.WEEKS.between(week, start).toInt()
}
