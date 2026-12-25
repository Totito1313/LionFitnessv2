package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.YearMonth

/** Algo que pasó desde que se empezó a entrenar y merece contarse. */
sealed interface Milestone {
    val day: LocalDate

    data class First(override val day: LocalDate, val report: WorkoutReport) : Milestone

    /** El entreno número [count]. */
    data class Workouts(override val day: LocalDate, val count: Int, val name: String) : Milestone

    /** Los kilos de todos los entrenos pasaron de [kilos]. */
    data class Kilos(override val day: LocalDate, val kilos: Double) : Milestone
    data class Record(override val day: LocalDate, val exercise: ExerciseReport) : Milestone

    /** Cuando el que más ha subido llegó a lo que se hace ahora. */
    data class Lifted(override val day: LocalDate, val lift: Lift) : Milestone

    /** [isNow]: es la que se lleva. */
    data class Streak(override val day: LocalDate, val weeks: Int, val isNow: Boolean) : Milestone
}

/** Todo lo entrenado, desde el primer día. */
data class WholeHistory(
    val since: LocalDate, val workouts: Int, val kilos: Double, val seconds: Long,
    /** Lo que pesó cada mes frente al que más, de 1 a [HEAT_LEVELS]. */
    val months: Map<YearMonth, Int>,
    /** De lo más reciente a lo más antiguo. */
    val milestones: List<Milestone>
)

private val WorkoutSteps = listOf(10, 25, 50, 100, 150, 200, 250, 300, 400, 500, 750, 1000, 1500, 2000)
private val KiloSteps = listOf(10_000.0, 50_000.0, 100_000.0, 250_000.0, 500_000.0, 1_000_000.0, 2_000_000.0, 5_000_000.0)
private const val MOST_EACH = 3
private const val LEAST_STREAK = 3

/** Null si aún no se ha entrenado. */
fun wholeHistoryOf(reports: List<WorkoutReport>, today: LocalDate): WholeHistory? {
    val all = reports.sortedBy { it.startTime }
    val first = all.firstOrNull() ?: return null
    fun WorkoutReport.day() = startTime.toLocalDate()
    val byMonth = all.groupBy { YearMonth.from(it.day()) }.mapValues { (_, month) -> month.sumOf { it.volumeKg } }
    val most = byMonth.values.max()
    var sum = 0.0
    val totals = all.map { report -> sum += report.volumeKg; report to sum }
    val milestones = buildList {
        add(Milestone.First(first.day(), first))
        WorkoutSteps.mapNotNull { step -> all.getOrNull(step - 1)?.let { Milestone.Workouts(it.day(), step, it.name) } }.takeLast(MOST_EACH).let(::addAll)
        KiloSteps.map { it * Units.kilos }.mapNotNull { step -> totals.firstOrNull { it.second >= step }?.let { Milestone.Kilos(it.first.day(), step) } }.takeLast(MOST_EACH).let(::addAll)
        all.lastOrNull { it.records.isNotEmpty() }?.let { add(Milestone.Record(it.day(), it.records.first())) }
        liftsOf(reports, first.day(), today).filter { (it.change ?: 0.0) > 0 && it.points.size > 1 }.maxByOrNull { it.points.maxOf { point -> point.max } / it.points.first().max }
            ?.let { lift -> add(Milestone.Lifted(lift.points.maxBy { it.max }.day, lift)) }
        longestStreak(all.map { it.day() }.toSet(), today)?.let(::add)
    }
    return WholeHistory(
        first.day(), all.size, sum, all.sumOf { it.seconds },
        byMonth.mapValues { (_, kilos) -> if (most <= 0) 1 else kotlin.math.ceil(kilos / most * HEAT_LEVELS).toInt().coerceIn(1, HEAT_LEVELS) }, milestones.sortedByDescending { it.day }
    )
}

/** La racha más larga de semanas seguidas con algún entreno; la de ahora sigue viva aunque esta semana aún no se haya ido. */
private fun longestStreak(days: Set<LocalDate>, today: LocalDate): Milestone.Streak? {
    val weeks = days.map { it.weekStart() }.distinct().sorted()
    var best: Pair<LocalDate, Int>? = null
    var length = 0
    weeks.forEachIndexed { index, week ->
        length = if (index > 0 && weeks[index - 1].plusWeeks(1) == week) length + 1 else 1
        if (length >= (best?.second ?: 0)) best = week to length
    }
    val (last, count) = best?.takeIf { it.second >= LEAST_STREAK } ?: return null
    val isNow = last >= today.weekStart().minusWeeks(1)
    return Milestone.Streak(if (isNow) today else last.plusDays(6), count, isNow)
}
