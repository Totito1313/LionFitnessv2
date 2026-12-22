package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import kotlin.math.roundToInt

/** Suma [value] semana a semana: las últimas [weeks], de la más antigua a la actual. */
fun <T> Iterable<T>.sumByWeek(today: LocalDate, weeks: Int, day: (T) -> LocalDate, value: (T) -> Double): List<Double> {
    val sums = groupBy { day(it).weekStart() }.mapValues { (_, week) -> week.sumOf(value) }
    return (weeks - 1L downTo 0L).map { sums[today.weekStart().minusWeeks(it)] ?: 0.0 }
}

/** La semana pasada, solo hasta el mismo día que hoy: compararla entera con una que va por la mitad sería trampa. */
fun <T> Iterable<T>.sumLastWeekSoFar(today: LocalDate, day: (T) -> LocalDate, value: (T) -> Double): Double =
    filter { day(it) in today.weekStart().minusWeeks(1)..today.minusWeeks(1) }.sumOf(value)

/** Cuánto cambió, en porcentaje. Null si antes no había nada con qué comparar. */
fun changePercent(now: Double, before: Double): Int? = if (before <= 0) null else ((now - before) / before * 100).roundToInt()
