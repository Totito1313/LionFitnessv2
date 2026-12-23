package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Algo que dura de un día a otro, y en qué renglón cae para no pisar a los demás. */
data class TimelineSpan<T>(val what: T, val days: ClosedRange<LocalDate>, val lane: Int)

/** Unos meses seguidos con lo que cae en ellos. */
data class Timeline<T>(val from: LocalDate, val to: LocalDate, val spans: List<TimelineSpan<T>>) {
    val lanes: Int get() = (spans.maxOfOrNull { it.lane } ?: -1) + 1
    val months: List<YearMonth> get() = generateSequence(YearMonth.from(from)) { it.plusMonths(1) }.takeWhile { it <= YearMonth.from(to) }.toList()

    /** Dónde cae el principio de un día, de 0 a 1. */
    fun at(day: LocalDate): Float = (ChronoUnit.DAYS.between(from, day) / (ChronoUnit.DAYS.between(from, to) + 1f)).coerceIn(0f, 1f)
}

/** Menos meses dejarían un programa corto ocupándolo todo; más, no se leería ninguno. */
private const val LeastMonths = 3L
private const val MostMonths = 6L

/** Lo que cabe alrededor de [today]: siempre entra hoy, y lo que quede demasiado atrás se deja fuera. Null si no hay nada que enseñar. */
fun <T> timelineOf(items: List<Pair<T, ClosedRange<LocalDate>>>, today: LocalDate): Timeline<T>? {
    if (items.isEmpty()) return null
    val last = YearMonth.from(maxOf(items.maxOf { it.second.endInclusive }, today)).coerceAtMost(YearMonth.from(today).plusMonths(MostMonths - 1))
    val first = YearMonth.from(minOf(items.minOf { it.second.start }, today)).coerceAtLeast(last.minusMonths(MostMonths - 1)).coerceAtMost(YearMonth.from(today))
    val end = maxOf(last, first.plusMonths(LeastMonths - 1))
    val from = first.atDay(1)
    val to = end.atEndOfMonth()
    val busyUntil = mutableListOf<LocalDate>()
    val spans = items.filter { (_, days) -> days.endInclusive >= from && days.start <= to }.sortedBy { it.second.start }.map { (what, days) ->
        val lane = busyUntil.indexOfFirst { it < days.start }.takeIf { it >= 0 } ?: busyUntil.size.also { busyUntil += days.endInclusive }
        busyUntil[lane] = days.endInclusive
        TimelineSpan(what, days, lane)
    }
    return if (spans.isEmpty()) null else Timeline(from, to, spans)
}
