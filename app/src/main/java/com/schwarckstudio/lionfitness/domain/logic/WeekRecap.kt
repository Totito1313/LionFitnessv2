package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.DayOfWeek
import java.time.LocalDate

/** Cómo fue una semana, y lo único que se propone para la siguiente. */
data class WeekRecap(
    val monday: LocalDate, val workouts: Int,
    /** Los que pedía el plan; null si no se sigue ninguno. */
    val planned: Int?,
    val kilos: Double,
    /** Frente a la semana de antes; null si no se entrenó. */
    val change: Double?,
    val records: Int,
    /** El músculo que más lejos quedó de su meta. Null si todos llegaron. */
    val gap: GoalProgress?,
    /** Hay metas y todas se cumplieron: se puede decir. */
    val reachedAll: Boolean
) {
    /** Con qué se recuerda que ya se vio. */
    val key: String get() = "recap_$monday"
}

/**
 * El resumen de la semana, que sale el domingo y sigue el lunes por si no se abrió la app. Los demás días, y si no se entrenó, null: no
 * hay nada que cerrar.
 */
fun weekRecapOf(reports: List<WorkoutReport>, goals: Map<Muscle, SetGoal>, planned: Int?, today: LocalDate): WeekRecap? {
    val monday = when (today.dayOfWeek) {
        DayOfWeek.SUNDAY -> today.weekStart()
        DayOfWeek.MONDAY -> today.minusWeeks(1)
        else -> return null
    }
    fun week(from: LocalDate) = reports.filter { it.startTime.toLocalDate().let { day -> day >= from && day < from.plusWeeks(1) } }
    val mine = week(monday).ifEmpty { return null }
    val before = week(monday.minusWeeks(1))
    val kilos = mine.sumOf { it.volumeKg }
    val sets = SetGoals.progress(mine.trainedIn(monday), goals)
    return WeekRecap(
        monday, mine.size, planned?.takeIf { it > 0 }, kilos, before.takeIf { it.isNotEmpty() }?.let { kilos - it.sumOf { report -> report.volumeKg } }, mine.sumOf { it.records.size },
        sets.filter { it.state == GoalState.Short }.maxByOrNull { it.away }, sets.isNotEmpty() && sets.none { it.state == GoalState.Short }
    )
}
