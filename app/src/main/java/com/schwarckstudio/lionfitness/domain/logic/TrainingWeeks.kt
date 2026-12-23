package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import kotlin.math.roundToInt

private const val USUAL_WEEKS = 8

/** Los lunes de las semanas en que se entrenó. */
fun trainedWeeks(reports: List<WorkoutReport>): Set<LocalDate> = reports.map { it.startTime.toLocalDate().weekStart() }.toSet()

/** Las series que se vienen haciendo por semana, sin contar esta ni las que no se entrenó. */
fun usualSets(reports: List<WorkoutReport>, today: LocalDate): Int {
    val monday = today.weekStart()
    val weeks = reports.groupBy { it.startTime.toLocalDate().weekStart() }.filterKeys { it < monday && it >= monday.minusWeeks(USUAL_WEEKS.toLong()) }
    return if (weeks.isEmpty()) 0 else weeks.values.map { week -> week.sumOf { it.workingSets } }.average().roundToInt()
}
