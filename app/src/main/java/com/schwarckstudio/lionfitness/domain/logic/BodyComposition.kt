package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import kotlin.math.abs
import kotlin.math.log10

/** Contra qué se compara la última medida: la más antigua de los 30 días anteriores a ella. */
fun List<BodyMeasurementEntity>.reference(): BodyMeasurementEntity? {
    val last = lastOrNull() ?: return null
    return firstOrNull { it.day >= last.day - 30 && it.day < last.day }
}

/** Cuánto del peso es grasa y cuánto no (músculo, hueso, agua y órganos), un día. En kg. */
data class Composition(val day: Long, val fat: Double, val lean: Double) {
    val weight: Double get() = fat + lean
    val fatPercent: Double get() = fat / weight * 100
}

/** Cuántos días puede haber entre pesarse y medirse la grasa para juntar las dos cosas. */
private const val NEAR_DAYS = 7

/** Un punto por cada medida de grasa que tenga un peso cercano. */
fun compositionOf(weights: List<BodyMeasurementEntity>, fat: List<BodyMeasurementEntity>): List<Composition> = fat.mapNotNull { measure ->
    val weight = weights.minByOrNull { abs(it.day - measure.day) }?.takeIf { abs(it.day - measure.day) <= NEAR_DAYS }
    weight?.let { Composition(measure.day, it.value * measure.value / 100, it.value * (1 - measure.value / 100)) }
}

/** [LostFat] es que solo se perdió grasa, [LostLean] que nada de lo perdido lo era y [LostBoth] que hubo de las dos; igual al ganar. */
enum class ChangeKind { Same, Recomposed, LostFat, LostBoth, LostLean, GainedLean, GainedBoth, GainedFat }

/** Menos kilos que esto no se distinguen de un vaso de agua. */
private const val NOTICED = 0.5

/** Qué pasó con el peso entre dos medidas: cuánto fue grasa y cuánto no. En kg. */
data class CompositionChange(val from: Composition, val to: Composition) {
    val weight: Double get() = to.weight - from.weight
    val fat: Double get() = to.fat - from.fat
    val lean: Double get() = to.lean - from.lean

    val kind: ChangeKind
        get() = when {
            abs(weight) < NOTICED -> if (fat <= -NOTICED && lean >= NOTICED) ChangeKind.Recomposed else ChangeKind.Same
            weight < 0 -> if (fat >= 0) ChangeKind.LostLean else if (lean >= 0) ChangeKind.LostFat else ChangeKind.LostBoth
            else -> if (lean <= 0) ChangeKind.GainedFat else if (fat <= 0) ChangeKind.GainedLean else ChangeKind.GainedBoth
        }
}

/** Hasta dónde se mira hacia atrás, y cuánto tiene que haber entre las dos medidas para que digan algo. */
private const val CHANGE_DAYS = 120
private const val APART_DAYS = 14

/** El cambio de los últimos meses; null si no hay dos medidas de grasa bastante separadas. */
fun List<Composition>.recentChange(): CompositionChange? {
    val last = lastOrNull() ?: return null
    val first = first { it.day >= last.day - CHANGE_DAYS }
    return CompositionChange(first, last).takeIf { last.day - first.day >= APART_DAYS }
}

/** Cuánto pueden separarse las medidas de cinta que se juntan: más, y ya son de otro cuerpo. */
private const val TAPE_DAYS = 45

/** Lo que pide la cuenta de la cinta; la cadera, solo con la fórmula de mujeres. */
fun tapeMetrics(form: BodyForm): List<BodyMetric> =
    if (form == BodyForm.Female) listOf(BodyMetric.NECK, BodyMetric.WAIST, BodyMetric.HIPS) else listOf(BodyMetric.NECK, BodyMetric.WAIST)

/**
 * La grasa que se calcula con una cinta: la fórmula de la Marina de Estados Unidos (Hodgdon y Beckett), en centímetros.
 * Es una estimación, y se dice donde salga. Null si las medidas no cuadran con un cuerpo.
 */
fun tapeFat(form: BodyForm, height: Double, neck: Double, waist: Double, hips: Double?): Double? {
    val around = if (form == BodyForm.Female) waist + (hips ?: return null) - neck else waist - neck
    if (around <= 0 || height <= 0) return null
    val density = if (form == BodyForm.Female) 1.29579 - 0.35004 * log10(around) + 0.22100 * log10(height)
    else 1.0324 - 0.19077 * log10(around) + 0.15456 * log10(height)
    return (495 / density - 450).takeIf { it in 2.0..65.0 }
}

/** Lo mismo con las últimas medidas; [height] sale del perfil. */
fun tapeFat(form: BodyForm, height: Double?, series: Map<BodyMetric, List<BodyMeasurementEntity>>): Double? {
    val last = tapeMetrics(form).map { series[it]?.lastOrNull() ?: return null }
    if (height == null || last.maxOf { it.day } - last.minOf { it.day } > TAPE_DAYS) return null
    return tapeFat(form, height, neck = last[0].value, waist = last[1].value, hips = last.getOrNull(2)?.value)
}

/** La cintura no debería pasar de la mitad de la altura: dice más que el IMC, porque mira dónde está la grasa. */
const val WAIST_LIMIT = 0.5

fun waistToHeight(waist: Double?, height: Double?): Double? = if (waist == null || height == null || height < 50) null else waist / height
