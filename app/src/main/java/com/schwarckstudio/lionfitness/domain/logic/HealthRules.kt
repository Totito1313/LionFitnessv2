package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.VitalEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Vital
import com.schwarckstudio.lionfitness.util.toLocalDate
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

/** Lo que se cruza con Health Connect, cada cosa por separado. */
enum class HealthPart { Workouts, Body, Pulse, Rest }

/** Una medida que apuntó otra app: una báscula, un reloj. [source]: cuál. */
data class HealthMeasure(val metric: BodyMetric, val time: Long, val value: Double, val source: String)

/** Un rato durmiendo que apuntó otra app, en milisegundos. [awake]: lo que se estuvo despierto en medio. */
data class HealthSleep(val from: Long, val to: Long, val awake: Long, val source: String)

/** Una lectura suelta del reloj. */
data class HealthReading(val vital: Vital, val time: Long, val value: Double, val source: String)

/** El rato que manda en cada noche: el más largo de los que acaban ese día. */
fun nightsOf(sleeps: List<HealthSleep>): List<HealthSleep> = sleeps.filter { it.to > it.from }.groupBy { it.to.toLocalDate() }.values.map { night -> night.maxBy { it.to - it.from } }

/**
 * Lo de cada día. La noche es del día en que uno se despierta, y una siesta suma. Si dos apps apuntaron la misma noche vale la que vio más, y no se suman; de un mismo rato apuntado dos veces, el
 * más largo.
 */
fun vitalsByDay(sleeps: List<HealthSleep>, readings: List<HealthReading>): List<VitalEntity> {
    val slept = sleeps.filter { it.to > it.from }.groupBy { it.to.toLocalDate().toEpochDay() }.mapNotNull { (day, ones) ->
        val bySource = ones.groupBy { it.source }.mapValues { (_, mine) ->
            val apart = mutableListOf<HealthSleep>()
            for (one in mine.sortedByDescending { it.to - it.from }) if (apart.none { it.from < one.to && one.from < it.to }) apart += one
            apart.sumOf { (it.to - it.from - it.awake).coerceAtLeast(0) }
        }
        val (source, millis) = bySource.maxBy { it.value }
        VitalEntity(Vital.SLEEP, day, (millis / 3_600_000.0).rounded(2), source)
    }
    val read = readings.filter { it.value in it.vital.least..it.vital.most }.groupBy { it.vital to it.time.toLocalDate().toEpochDay() }.map { (key, ones) ->
        // La media es de una sola app: mezclar la de dos daría un número que no dijo ninguna
        val one = ones.groupBy { it.source }.values.maxBy { it.size }
        val value = if (key.first.isAveraged) one.map { it.value }.average() else one.maxBy { it.time }.value
        VitalEntity(key.first, key.second, value.rounded(key.first.decimals), one.first().source)
    }
    return (slept.filter { it.value in Vital.SLEEP.least..Vital.SLEEP.most } + read).sortedWith(compareBy({ it.day }, { it.vital }))
}

private fun Double.rounded(decimals: Int): Double = 10.0.pow(decimals).let { (this * it).roundToLong() / it }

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
