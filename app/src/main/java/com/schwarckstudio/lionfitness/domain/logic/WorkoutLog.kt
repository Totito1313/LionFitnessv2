package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.Records
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import kotlin.math.ceil

// Lo entrenado hasta hoy: cuánto pesó cada día, en qué se parecen dos entrenos y qué cambia al corregir uno.

/** Con qué se tiñe un día del calendario. El nombre se guarda: no se cambia. */
enum class HeatBy { Volume, Effort }

const val HEAT_LEVELS = 4

/** Las repeticiones que quedaban de media, según lo que se apuntó; null si no se apuntó el esfuerzo. */
val WorkoutReport.repsLeft: Float?
    get() = exercises.flatMap { it.workingSets }.mapNotNull { it.rpe }.takeIf { it.isNotEmpty() }?.let { 10f - it.average().toFloat() }

/**
 * Cuánto pesó cada día entrenado, de 1 a [HEAT_LEVELS]. Por volumen, frente al que más de [days]; por esfuerzo, lo cerca que se quedó
 * del fallo. Un día sin kilos, o sin esfuerzo apuntado, cuenta como entrenado: el primer nivel.
 */
fun dayHeat(days: Map<LocalDate, List<WorkoutReport>>, by: HeatBy): Map<LocalDate, Int> = when (by) {
    HeatBy.Volume -> {
        val kilos = days.mapValues { (_, reports) -> reports.sumOf { it.volumeKg } }
        val most = kilos.values.maxOrNull() ?: 0.0
        kilos.mapValues { (_, value) -> if (most <= 0) 1 else ceil(value / most * HEAT_LEVELS).toInt().coerceIn(1, HEAT_LEVELS) }
    }
    HeatBy.Effort -> days.mapValues { (_, reports) -> reports.mapNotNull { it.repsLeft }.minOrNull()?.let { (HEAT_LEVELS - it.toInt()).coerceIn(1, HEAT_LEVELS) } ?: 1 }
}

/** Una línea al poner dos entrenos uno junto a otro. */
data class WorkoutPair(val exercise: ExerciseReport, val before: ExerciseReport)

/** Los ejercicios que están en los dos, en el orden del más reciente. */
fun inBoth(now: WorkoutReport, before: WorkoutReport): List<WorkoutPair> = now.exercises.mapNotNull { one -> before.exercises.find { it.exerciseId == one.exerciseId }?.let { WorkoutPair(one, it) } }

/** Las que se quitan, se añaden o cambian al corregir un entreno. */
class FixedRecords(val sets: List<WorkoutSetEntity>, val others: List<WorkoutSetEntity>)

/**
 * Un peso mal apuntado puede quitar un récord o darlo, en ese entreno y en los que vinieron después. [fixed] son las series corregidas
 * del entreno [sessionId], que empezó en [startTime]; [history], todo lo entrenado. Lo anterior no cambia.
 */
fun recordsAfterFix(sessionId: String, startTime: Long, fixed: List<WorkoutSetEntity>, history: List<WorkoutReport>): FixedRecords {
    val sets = fixed.map { it.copy(isPersonalRecord = false) }.toMutableList()
    val others = mutableListOf<WorkoutSetEntity>()
    val touched = fixed.map { it.exerciseId }.toSet() + history.find { it.id == sessionId }?.exercises.orEmpty().map { it.exerciseId }
    touched.forEach { exerciseId ->
        class Day(val isFixed: Boolean, val start: Long, val sets: List<WorkoutSetEntity>, val measure: Measure)
        val measure = history.firstNotNullOfOrNull { report -> report.exercises.find { it.exerciseId == exerciseId }?.measure } ?: Measure.WEIGHT
        val days = (history.filter { it.id != sessionId }.mapNotNull { report -> report.exercises.find { it.exerciseId == exerciseId }?.let { Day(false, report.startTime, it.workingSets, measure) } } +
            Day(true, startTime, fixed.filter { it.exerciseId == exerciseId && it.type != SetType.WARMUP }, measure)).sortedBy { it.start }
        val first = days.indexOfFirst { it.isFixed }
        days.drop(first).forEachIndexed { index, day ->
            val before = days.take(first + index).flatMap { it.sets }.map { it.mark }
            val best = Records.find(measure, day.sets.map { it.mark }, before)?.let { day.sets[it] }
            if (day.isFixed) best?.let { record -> sets.indexOfFirst { it === record || (it.setNumber == record.setNumber && it.exerciseId == record.exerciseId) }.takeIf { it >= 0 }?.let { sets[it] = sets[it].copy(isPersonalRecord = true) } }
            else day.sets.forEach { set -> (set === best).let { isRecord -> if (set.isPersonalRecord != isRecord) others += set.copy(isPersonalRecord = isRecord) } }
        }
    }
    return FixedRecords(sets, others)
}

fun List<WorkoutReport>.byDay(): Map<LocalDate, List<WorkoutReport>> = groupBy { it.startTime.toLocalDate() }
