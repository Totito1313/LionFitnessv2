package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.util.toLocalDate
import kotlin.math.abs

/** Lo que se cruza con Health Connect, cada cosa por separado. */
enum class HealthPart { Workouts, Body, Pulse }

/** Una medida que apuntó otra app: una báscula, un reloj. [source]: cuál. */
data class HealthMeasure(val metric: BodyMetric, val time: Long, val value: Double, val source: String)

/** Las que llegan de Health Connect; el resto de medidas no existen allí o no se parecen. */
val HealthMetrics = setOf(BodyMetric.WEIGHT, BodyMetric.FAT)

/**
 * Las medidas de fuera que hay que guardar: la última de cada día, y nunca encima de una que escribió la persona. [since]: lo anterior ya se miró; si no está es que se borró aquí.
 */
fun measuresToBring(mine: List<BodyMeasurementEntity>, theirs: List<HealthMeasure>, since: Long): List<BodyMeasurementEntity> {
    val known = mine.associateBy { it.metric to it.day }
    return theirs.filter { it.metric in HealthMetrics && it.value > 0 && it.value <= it.metric.max && it.time > since }
        .groupBy { it.metric to it.time.toLocalDate().toEpochDay() }
        .mapNotNull { (key, sameDay) ->
            val last = sameDay.maxBy { it.time }
            val old = known[key]
            if (old != null && (old.source == null || abs(old.value - last.value) < SAME)) null else BodyMeasurementEntity(key.first, key.second, last.value, last.source)
        }
}

/** Las que se cuentan fuera: solo las escritas aquí. Devolver las que vinieron de allí las repetiría. */
fun measuresToSend(mine: List<BodyMeasurementEntity>): List<BodyMeasurementEntity> = mine.filter { it.metric in HealthMetrics && it.source == null }

/** Los entrenos nuevos o corregidos desde [since], y los que se borraron. [sent]: los que ya están allí. */
fun workoutsToSend(sessions: List<WorkoutSessionEntity>, sent: Set<String>, since: Long): Pair<List<WorkoutSessionEntity>, Set<String>> {
    val done = sessions.filter { (it.endTime ?: 0) > it.startTime }
    return done.filter { it.id !in sent || it.updatedAt > since } to sent - done.map { it.id }.toSet()
}

/** De qué entrenos falta el pulso y aún puede llegar: el reloj tarda en pasar lo suyo. */
fun withoutPulse(sessions: List<WorkoutSessionEntity>, now: Long): List<WorkoutSessionEntity> =
    sessions.filter { it.avgHeartRate == 0 && it.maxHeartRate == 0 && (it.endTime ?: 0) > it.startTime && now - it.startTime < PULSE_PATIENCE }

private const val SAME = 0.05
private const val PULSE_PATIENCE = 30L * 24 * 60 * 60_000
