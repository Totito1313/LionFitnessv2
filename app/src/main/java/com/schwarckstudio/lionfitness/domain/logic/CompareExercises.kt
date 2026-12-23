package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.BodyArea
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Un ejercicio en cifras, para ponerlo al lado de otro. */
data class ExerciseNumbers(
    /** La última vez que se hizo. */
    val exercise: ExerciseReport,
    val times: Int, val sets: Int, val kilos: Double,
    /** El máximo estimado de cada día; vacío si no se mide en kilos. */
    val points: List<StrengthPoint>,
    /** El esfuerzo medio que se apuntó. */
    val effort: Double?,
    /** Cuántas veces molestó, de las que se contó algo. */
    val hurt: Int, val told: Int,
    val first: LocalDate, val last: LocalDate
) {
    val max: Double? get() = points.maxOfOrNull { it.max }
    /** Cuánto ha subido desde la primera vez, en porcentaje. */
    val growth: Double? get() = if (points.size < 2) null else (points.takeLast(RECENT).maxOf { it.max } / points.first().max - 1) * 100
    /** Lo mismo por mes: así se compara uno de hace un año con uno de hace un mes. */
    val monthlyGrowth: Double?
        get() = growth?.let { it / (ChronoUnit.DAYS.between(points.first().day, points.last().day) / MONTH).coerceAtLeast(1.0) }

    private companion object {
        const val RECENT = 3
        const val MONTH = 30.4
    }
}

/** Null si no se ha hecho nunca. */
fun numbersOf(id: String, reports: List<WorkoutReport>, entries: List<JournalEntryEntity>): ExerciseNumbers? {
    val times = reports.sortedBy { it.startTime }.mapNotNull { report -> report.exercises.find { it.exerciseId == id && it.workingSets.isNotEmpty() }?.let { report to it } }
    if (times.isEmpty()) return null
    val told = comfortOf(journalOf(reports, entries)).find { it.exercise.exerciseId == id }
    val points = times.groupBy({ it.first.startTime.toLocalDate() }, { it.second }).mapNotNull { (day, same) -> same.mapNotNull { it.estimatedMax() }.maxOrNull()?.let { StrengthPoint(day, it) } }
    val efforts = times.flatMap { it.second.workingSets }.mapNotNull { it.rpe }
    return ExerciseNumbers(
        times.last().second, times.size, times.sumOf { it.second.workingSets.size }, times.sumOf { it.second.volumeKg }, points,
        efforts.takeIf { it.isNotEmpty() }?.average(), told?.hurt ?: 0, told?.told ?: 0, times.first().first.startTime.toLocalDate(), times.last().first.startTime.toLocalDate()
    )
}

/**
 * Lo que trabaja alguno de los dos, de más a menos, con cuánto trabaja cada uno. Si a un músculo le dan por sitios distintos, como
 * un press plano y uno inclinado, se dice por partes: por músculos parecerían el mismo ejercicio.
 */
fun sharedAreas(first: ExerciseReport, second: ExerciseReport, most: Int = 6): List<Triple<BodyArea, Float, Float>> {
    val a = first.work
    val b = second.work
    return (a.muscles.keys + b.muscles.keys).distinct().sortedByDescending { (a.muscles[it] ?: 0f) + (b.muscles[it] ?: 0f) }.flatMap { muscle ->
        val parts = muscle.parts.filter { it in a.parts || it in b.parts }
        val differ = parts.any { a.parts[it] != b.parts[it] } && listOf(a, b).all { work -> parts.any { it in work.parts } }
        if (differ) parts.map { Triple(it, a.parts[it] ?: 0f, b.parts[it] ?: 0f) } else listOf(Triple(muscle, a.muscles[muscle] ?: 0f, b.muscles[muscle] ?: 0f))
    }.take(most)
}

/** Los dos que más tiene sentido comparar: trabajan lo mismo y son los que más se han hecho. */
fun bestPair(reports: List<WorkoutReport>): Pair<ExerciseReport, ExerciseReport>? {
    val done = reports.flatMap { it.exercises }.filter { it.workingSets.isNotEmpty() }.groupBy { it.exerciseId }.values.filter { it.size >= 2 }
    return done.groupBy { times -> times.first().work.muscles.maxByOrNull { it.value }?.key }.filterKeys { it != null }.values.filter { it.size >= 2 }
        .map { same -> same.sortedByDescending { it.size }.take(2) }.maxByOrNull { pair -> pair.minOf { it.size } }?.let { (a, b) -> a.first() to b.first() }
}
