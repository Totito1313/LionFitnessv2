package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import kotlin.math.abs
import kotlin.math.min

/** El mismo sitio, medido en cada lado. */
data class Sides(val metric: BodyMetric, val left: BodyMeasurementEntity, val right: BodyMeasurementEntity) {
    /** Lo que el derecho mide de más; negativo si es el izquierdo. */
    val difference: Double get() = right.value - left.value
    val percent: Double get() = abs(difference) / min(left.value, right.value) * 100
    val isEven: Boolean get() = abs(difference) < LEAST

    companion object {
        /** Con una cinta, menos que esto no se distingue de haber medido un poco torcido. */
        const val LEAST = 0.3
        /** Dos lados medidos con más de un mes de por medio no dicen nada el uno del otro. */
        const val APART = 30
    }
}

/** Lo último de cada lado; null si falta alguno o se midieron muy lejos en el tiempo. */
fun Map<BodyMetric, List<BodyMeasurementEntity>>.sidesOf(metric: BodyMetric): Sides? {
    val (left, right) = metric.sides.map { this[it]?.lastOrNull() }.takeIf { it.size == 2 } ?: return null
    if (left == null || right == null || abs(left.day - right.day) > Sides.APART) return null
    return Sides(metric, left, right)
}

/**
 * Lo medido por lados cuenta también para el sitio entero, con la media de los dos o el que haya. Si ese día también se midió sin
 * decir el lado, manda eso. Así la historia de un brazo sigue siendo una aunque se empiece a medir de otra manera.
 */
fun List<BodyMeasurementEntity>.withWholes(): List<BodyMeasurementEntity> {
    val measured = map { it.metric to it.day }.toSet()
    val wholes = filter { it.metric.whole != null }.groupBy { it.metric.whole!! to it.day }.filterKeys { it !in measured }
        .map { (key, sides) -> BodyMeasurementEntity(key.first, key.second, sides.map { it.value }.average(), sides.first().source) }
    return if (wholes.isEmpty()) this else (this + wholes).sortedBy { it.day }
}
