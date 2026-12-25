package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.Records
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

/** Un récord que está a mano: con [weight] kilos hacen falta [needed] repeticiones, y la última vez faltaron [missing]. */
data class NearRecord(val exercise: ExerciseReport, val weight: Double, val needed: Int, val missing: Int)

/** Lo de este mes hasta hoy frente a lo del pasado hasta el mismo día: comparar con un mes entero siempre saldría perdiendo. */
data class MonthTotals(val kilos: Double, val workouts: Int, val minutes: Int, val sets: Int) {
    /** Cuánto ha cambiado [of] en porcentaje; null si antes no había nada. */
    fun change(before: MonthTotals, of: (MonthTotals) -> Number): Double? = of(before).toDouble().takeIf { it > 0 }?.let { (of(this).toDouble() - it) / it * 100 }
}

/** Lo que cuentan los widgets de más, todo de los mismos entrenos. */
data class Insights(
    val streak: Int = 0,
    val bestStreak: Int = 0,
    /** Si se entrenó en cada una de las últimas semanas, la de ahora al final. */
    val weeks: List<Boolean> = emptyList(),
    /** Los minutos de cada semana, la de ahora al final. */
    val minutes: List<Double> = emptyList(),
    val minutesEach: Int = 0,
    val longest: Int = 0,
    val near: List<NearRecord> = emptyList(),
    /** Los músculos que más días llevan sin trabajarse, de los que alguna vez se trabajaron. */
    val resting: List<Pair<Muscle, Int>> = emptyList(),
    /** El esfuerzo medio (RPE) de cada semana en la que se anotó. */
    val effort: List<Double> = emptyList(),
    val month: MonthTotals = MonthTotals(0.0, 0, 0, 0),
    val monthBefore: MonthTotals = MonthTotals(0.0, 0, 0, 0)
)

private const val STREAK_SHOWN = 12
private const val WEEKS_SHOWN = 6
private const val EACH_DAYS = 30L

/** Un ejercicio que no se hace hace tanto no está «a un paso» de nada. */
private const val NEAR_DAYS = 45L
private const val NEAR_REPS = 3
private const val MOST_NEAR = 4
private const val MOST_RESTING = 6

/** [reports], del más reciente al más antiguo. */
fun insightsOf(reports: List<WorkoutReport>, today: LocalDate): Insights {
    val day = { report: WorkoutReport -> report.startTime.toLocalDate() }
    val days = reports.map(day).toSet()
    val month = YearMonth.from(today)
    val before = month.minusMonths(1)
    val sameDay = before.atDay(today.dayOfMonth.coerceAtMost(before.lengthOfMonth()))
    val lately = reports.filter { day(it) > today.minusDays(EACH_DAYS) && it.seconds > 0 }
    val last = reports.lastTrained()
    return Insights(
        streak = weekStreak(days, today), bestStreak = bestStreak(days),
        weeks = reports.sumByWeek(today, STREAK_SHOWN, day) { 1.0 }.map { it > 0 },
        minutes = reports.sumByWeek(today, WEEKS_SHOWN, day) { it.seconds / 60.0 },
        minutesEach = if (lately.isEmpty()) 0 else (lately.sumOf { it.seconds } / lately.size / 60).toInt(), longest = (reports.maxOfOrNull { it.seconds } ?: 0L).div(60).toInt(),
        near = nearRecords(reports, today),
        resting = last.keys.mapNotNull { muscle -> last.daysSince(muscle, today)?.let { muscle to it } }.filter { it.second > 0 }.sortedByDescending { it.second }.take(MOST_RESTING),
        effort = effortByWeek(reports, today),
        month = reports.filter { YearMonth.from(day(it)) == month }.totals(), monthBefore = reports.filter { YearMonth.from(day(it)) == before && day(it) <= sameDay }.totals()
    )
}

/** Las semanas seguidas de la mejor racha que se ha tenido. */
fun bestStreak(days: Set<LocalDate>): Int {
    var best = 0
    var run = 0
    var last: LocalDate? = null
    days.map { it.weekStart() }.toSortedSet().forEach { week ->
        run = if (last?.plusWeeks(1) == week) run + 1 else 1
        last = week
        best = maxOf(best, run)
    }
    return best
}

/** Los récords que la última vez se quedaron a pocas repeticiones, los más cercanos primero. */
fun nearRecords(reports: List<WorkoutReport>, today: LocalDate): List<NearRecord> {
    val done = reports.flatMap { it.exercises }.filter { it.measure == Measure.WEIGHT || it.measure == Measure.BODYWEIGHT }.groupBy { it.exerciseId }
    val recent = reports.filter { it.startTime.toLocalDate() > today.minusDays(NEAR_DAYS) }.flatMap { it.exercises }.distinctBy { it.exerciseId }
    return recent.mapNotNull { last ->
        val toBeat = Records.toBeat(done[last.exerciseId].orEmpty().flatMap { one -> one.workingSets.map { one.load.ranked(it.mark) } })
        val top = toBeat.maxOfOrNull { it.weight } ?: return@mapNotNull null
        val needed = Records.repsNeeded(last.measure, top, toBeat) ?: return@mapNotNull null
        val reached = last.workingSets.filter { last.load.ranked(it.mark).weight >= top }.maxOfOrNull { it.reps } ?: return@mapNotNull null
        NearRecord(last, abs(top), needed, needed - reached).takeIf { it.missing in 1..NEAR_REPS }
    }.sortedBy { it.missing }.take(MOST_NEAR)
}

private fun effortByWeek(reports: List<WorkoutReport>, today: LocalDate): List<Double> = (WEEKS_SHOWN - 1L downTo 0L).mapNotNull { ago ->
    val week = today.weekStart().minusWeeks(ago)
    reports.filter { it.startTime.toLocalDate().weekStart() == week }.flatMap { it.exercises }.flatMap { it.workingSets }.mapNotNull { it.rpe?.toDouble() }.takeIf { it.isNotEmpty() }?.average()
}

private fun List<WorkoutReport>.totals() = MonthTotals(sumOf { it.volumeKg }, size, (sumOf { it.seconds } / 60).toInt(), sumOf { it.workingSets })
