package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

/** Lo que se gana con los años. Cada una sube de nivel al llegar a la siguiente cifra. */
enum class BadgeKind(val goals: List<Int>) {
    Workouts(listOf(1, 10, 25, 50, 100, 200, 365, 500)),
    Streak(listOf(2, 4, 8, 12, 26, 52)),
    Tonnes(listOf(1, 10, 50, 100, 250, 500, 1000)),
    Records(listOf(1, 10, 25, 50, 100, 200)),
    Exercises(listOf(5, 15, 30, 50, 80)),
    /** Semanas en las que ninguna zona se quedó sin entrenar. */
    WholeBody(listOf(1, 4, 12, 26, 52)),
    Hours(listOf(5, 25, 50, 100, 250, 500))
}

/** [value]: por dónde se va; [earned]: el día en que se ganó cada nivel. */
data class Badge(val kind: BadgeKind, val value: Int, val earned: List<LocalDate>) {
    val level: Int get() = earned.size
    /** Lo que pide el nivel siguiente; null si ya están todos. */
    val next: Int? get() = kind.goals.getOrNull(level)
    /** Cuánto se lleva hacia él, contando desde el anterior. */
    val progress: Float
        get() {
            val goal = next ?: return 1f
            val from = kind.goals.getOrNull(level - 1) ?: 0
            return ((value - from).toFloat() / (goal - from)).coerceIn(0f, 1f)
        }
}

/** Las insignias, calculadas de los entrenos guardados: borrar un entreno también quita lo que dio. */
fun badgesOf(reports: List<WorkoutReport>): List<Badge> {
    val sorted = reports.sortedBy { it.startTime }
    val levels = BadgeKind.entries.associateWith { mutableListOf<LocalDate>() }
    val values = BadgeKind.entries.associateWithTo(mutableMapOf()) { 0 }
    var kilos = 0.0
    var seconds = 0L
    var records = 0
    val tried = mutableSetOf<String>()
    val zones = mutableMapOf<LocalDate, MutableSet<BodyZone>>()
    var wholeWeeks = 0
    var week: LocalDate? = null
    var streak = 0
    sorted.forEachIndexed { index, report ->
        val day = report.startTime.toLocalDate()
        val monday = day.weekStart()
        if (monday != week) {
            streak = if (week != null && week == monday.minusWeeks(1)) streak + 1 else 1
            week = monday
        }
        kilos += report.volumeKg
        seconds += report.seconds
        records += report.records.size
        tried += report.exercises.filter { it.workingSets.isNotEmpty() }.map { it.exerciseId }
        val touched = zones.getOrPut(monday) { mutableSetOf() }
        val before = touched.size
        touched += zonesOf(report)
        if (before < BodyZone.entries.size && touched.size == BodyZone.entries.size) wholeWeeks++
        val now = mapOf(
            BadgeKind.Workouts to index + 1, BadgeKind.Streak to streak, BadgeKind.Tonnes to (kilos / 1000).toInt(), BadgeKind.Records to records,
            BadgeKind.Exercises to tried.size, BadgeKind.WholeBody to wholeWeeks, BadgeKind.Hours to (seconds / 3600).toInt()
        )
        now.forEach { (kind, value) ->
            // De la racha cuenta la más larga: parar una semana no quita lo ganado
            values[kind] = maxOf(values.getValue(kind), value)
            val earned = levels.getValue(kind)
            while (earned.size < kind.goals.size && value >= kind.goals[earned.size]) earned += day
        }
    }
    return BadgeKind.entries.map { Badge(it, values.getValue(it), levels.getValue(it)) }
}

/** Los niveles que dio este entreno. */
fun badgesFrom(reports: List<WorkoutReport>, id: String): List<Badge> {
    val before = badgesOf(reports.filter { it.id != id }).associate { it.kind to it.level }
    return badgesOf(reports).filter { it.level > before.getValue(it.kind) }
}

enum class ChallengeKind { Days, Kilos, Records, WholeBody }

/** Un reto de un mes: [goal] sale de lo que se venía haciendo antes, así que no se mueve mientras dura. */
data class Challenge(val kind: ChallengeKind, val month: YearMonth, val value: Int, val goal: Int) {
    val isDone: Boolean get() = value >= goal
    val progress: Float get() = (value.toFloat() / goal).coerceIn(0f, 1f)
}

/** Los retos de [month]. Los que necesitan algo con qué compararse no salen hasta que lo haya. */
fun challengesOf(reports: List<WorkoutReport>, month: YearMonth): List<Challenge> {
    val byMonth = reports.groupBy { YearMonth.from(it.startTime.toLocalDate()) }
    val before = (1..MONTHS_BACK).mapNotNull { byMonth[month.minusMonths(it.toLong())] }.map(::MonthDone)
    val now = MonthDone(byMonth[month].orEmpty())
    fun usual(value: (MonthDone) -> Double) = before.map(value).average()
    return buildList {
        add(Challenge(ChallengeKind.Days, month, now.days, if (before.isEmpty()) FIRST_DAYS else (usual { it.days.toDouble() }.roundToInt() + 1).coerceIn(4, MOST_DAYS)))
        val kilos = if (before.isEmpty()) 0.0 else usual { it.kilos }
        if (kilos > 0) add(Challenge(ChallengeKind.Kilos, month, now.kilos.toInt(), (kilos * MORE_KILOS / KILOS_STEP).roundToInt().coerceAtLeast(1) * KILOS_STEP))
        if (before.isNotEmpty()) add(Challenge(ChallengeKind.Records, month, now.records, usual { it.records.toDouble() }.roundToInt().coerceIn(2, 10)))
        add(Challenge(ChallengeKind.WholeBody, month, now.wholeWeeks, if (before.isEmpty()) 2 else 3))
    }
}

/** Cuántos retos se cumplieron cada mes ya terminado, del más reciente al más antiguo. */
fun pastChallenges(reports: List<WorkoutReport>, today: LocalDate): List<Pair<YearMonth, List<Challenge>>> {
    val first = reports.minOfOrNull { it.startTime }?.let { YearMonth.from(it.toLocalDate()) } ?: return emptyList()
    return generateSequence(YearMonth.from(today).minusMonths(1)) { it.minusMonths(1) }.takeWhile { it >= first }.take(MONTHS_SHOWN)
        .map { it to challengesOf(reports, it) }.toList()
}

/** Las zonas a las que se dedicó algún ejercicio: acompañar no es entrenarla. */
private fun zonesOf(report: WorkoutReport): Set<BodyZone> =
    report.exercises.filter { it.workingSets.isNotEmpty() }.flatMap { exercise -> exercise.work.muscles.filterValues { it >= 1f }.keys.map { it.zone } }.toSet()

private class MonthDone(reports: List<WorkoutReport>) {
    val days = reports.map { it.startTime.toLocalDate() }.distinct().size
    val kilos = reports.sumOf { it.volumeKg }
    val records = reports.sumOf { it.records.size }
    val wholeWeeks = reports.groupBy { it.startTime.toLocalDate().weekStart() }.values.count { week -> week.flatMap(::zonesOf).toSet().size == BodyZone.entries.size }
}

private const val MONTHS_BACK = 3
private const val MONTHS_SHOWN = 12
private const val FIRST_DAYS = 8
private const val MOST_DAYS = 26
private const val MORE_KILOS = 1.05
private const val KILOS_STEP = 500
