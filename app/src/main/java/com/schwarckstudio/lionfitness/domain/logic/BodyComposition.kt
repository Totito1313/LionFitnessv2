package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity

/** Cuánto del peso es grasa y cuánto no (músculo, hueso, agua y órganos), un día. En kg. */
data class Composition(val day: Long, val fat: Double, val lean: Double) {
    val weight: Double get() = fat + lean
    val fatPercent: Double get() = fat / weight * 100
}

/** Cuántos días puede haber entre pesarse y medirse la grasa para juntar las dos cosas. */
private const val NEAR_DAYS = 7

/** Un punto por cada medida de grasa que tenga un peso cercano. */
fun compositionOf(weights: List<BodyMeasurementEntity>, fat: List<BodyMeasurementEntity>): List<Composition> = fat.mapNotNull { measure ->
    val weight = weights.minByOrNull { kotlin.math.abs(it.day - measure.day) }?.takeIf { kotlin.math.abs(it.day - measure.day) <= NEAR_DAYS }
    weight?.let { Composition(measure.day, it.value * measure.value / 100, it.value * (1 - measure.value / 100)) }
}
