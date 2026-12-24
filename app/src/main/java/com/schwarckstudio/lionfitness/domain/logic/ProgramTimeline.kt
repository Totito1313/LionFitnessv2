package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Dónde se escribe el nombre de algo: dentro de su barra o, si es muy corta, a un lado. */
enum class TimelineName { Inside, After, Before }

/** Algo que dura de un día a otro, en qué renglón cae para no pisar a los demás y dónde le cabe el nombre. */
data class TimelineSpan<T>(val what: T, val days: ClosedRange<LocalDate>, val lane: Int, val name: TimelineName = TimelineName.Inside)

/** Unas semanas o unos meses seguidos, con lo que cae en ellos. */
data class Timeline<T>(val from: LocalDate, val to: LocalDate, val spans: List<TimelineSpan<T>>, val byWeek: Boolean = false) {
    val lanes: Int get() = (spans.maxOfOrNull { it.lane } ?: -1) + 1

    /** Donde empieza cada mes o, de cerca, cada semana. */
    val marks: List<LocalDate> get() = generateSequence(from) { if (byWeek) it.plusWeeks(1) else it.plusMonths(1) }.takeWhile { it <= to }.toList()

    /** Dónde cae el principio de un día, de 0 a 1. */
    fun at(day: LocalDate): Float = (ChronoUnit.DAYS.between(from, day) / (ChronoUnit.DAYS.between(from, to) + 1f)).coerceIn(0f, 1f)
}

/** Menos meses dejarían un programa corto ocupándolo todo; más, no se leería ninguno. */
private const val LeastMonths = 3L
private const val MostMonths = 6L

/** Si todo cabe en estas semanas se mira de cerca: uno de dos semanas entre tres meses era una raya. Al menos se enseñan tantas. */
private const val CloseWeeks = 6L
private const val LeastWeeks = 4L

/** La parte del ancho que pide un nombre para leerse. */
private const val NameShare = 0.36f

/** Lo que cabe alrededor de [today]: siempre entra hoy, y lo que quede demasiado atrás se deja fuera. Null si no hay nada que enseñar. */
fun <T> timelineOf(items: List<Pair<T, ClosedRange<LocalDate>>>, today: LocalDate): Timeline<T>? {
    if (items.isEmpty()) return null
    val earliest = minOf(items.minOf { it.second.start }, today).weekStart()
    val latest = maxOf(items.maxOf { it.second.endInclusive }, today)
    val byWeek = latest < earliest.plusWeeks(CloseWeeks)
    val from: LocalDate
    val to: LocalDate
    if (byWeek) {
        from = earliest
        to = maxOf(latest.weekStart().plusDays(6), from.plusWeeks(LeastWeeks).minusDays(1))
    } else {
        val last = YearMonth.from(latest).coerceAtMost(YearMonth.from(today).plusMonths(MostMonths - 1))
        val first = YearMonth.from(minOf(items.minOf { it.second.start }, today)).coerceAtLeast(last.minusMonths(MostMonths - 1)).coerceAtMost(YearMonth.from(today))
        from = first.atDay(1)
        to = maxOf(last, first.plusMonths(LeastMonths - 1)).atEndOfMonth()
    }
    val room = ((ChronoUnit.DAYS.between(from, to) + 1) * NameShare).toLong()
    val busyUntil = mutableListOf<LocalDate>()
    val spans = items.filter { (_, days) -> days.endInclusive >= from && days.start <= to }.map { (what, days) ->
        val start = maxOf(days.start, from)
        val end = minOf(days.endInclusive, to)
        val name = if (ChronoUnit.DAYS.between(start, end) + 1 >= room) TimelineName.Inside else if (start.plusDays(room) <= to) TimelineName.After else TimelineName.Before
        // Lo que ocupa con su nombre: así el de al lado no se escribe encima
        val taken = when (name) { TimelineName.Inside -> start..end; TimelineName.After -> start..start.plusDays(room); TimelineName.Before -> end.minusDays(room)..end }
        Triple(what to days, name, taken)
    }.sortedBy { it.third.start }.map { (item, name, taken) ->
        val lane = busyUntil.indexOfFirst { it < taken.start }.takeIf { it >= 0 } ?: busyUntil.size.also { busyUntil += taken.endInclusive }
        busyUntil[lane] = taken.endInclusive
        TimelineSpan(item.first, item.second, lane, name)
    }
    return if (spans.isEmpty()) null else Timeline(from, to, spans, byWeek)
}
