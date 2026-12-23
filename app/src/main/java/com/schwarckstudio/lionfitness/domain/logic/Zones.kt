package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import kotlin.math.abs

/**
 * Cuánto de su meta lleva cada zona esa semana, de 0 a 1: la media de sus músculos, y pasarse en uno no tapa lo que falta en
 * otro. Las zonas sin ninguna meta no están.
 */
fun List<TrainedSets>.goalShare(goals: Map<Muscle, SetGoal>): Map<BodyZone, Float> = BodyZone.entries.mapNotNull { zone ->
    val followed = zone.muscles.mapNotNull { muscle -> goals[muscle]?.takeIf { it.isFollowed }?.let { muscle to it } }
    if (followed.isEmpty()) null else zone to followed.map { (muscle, goal) -> (setsFor(muscle) / goal.from.coerceAtLeast(1)).coerceAtMost(1f) }.average().toFloat()
}.toMap()

/** Para enseñarlos de un vistazo: los que se han trabajado, los que van más cerca de su meta delante; después, los que ni se han tocado. */
fun List<GoalProgress>.asSeenInWeek(): List<GoalProgress> =
    sortedWith(compareByDescending<GoalProgress> { it.sets > 0f }.thenBy { it.state }.thenByDescending { it.sets / it.goal.from.coerceAtLeast(1) })

/** Dos perímetros, uno partido por el otro: dice de la forma lo que un perímetro solo no dice. */
enum class RatioKind(val top: BodyMetric, val base: BodyMetric) {
    ShoulderWaist(BodyMetric.SHOULDERS, BodyMetric.WAIST), ChestWaist(BodyMetric.CHEST, BodyMetric.WAIST), WaistHip(BodyMetric.WAIST, BodyMetric.HIPS)
}

/** [before], la primera vez que se pudo calcular; null si aún no hay con qué comparar. */
data class BodyRatio(val kind: RatioKind, val value: Double, val before: Double?)

/** Dos medidas se pueden partir si se tomaron con pocos días de diferencia. */
private const val SAME_TIME = 14

fun ratiosOf(series: Map<BodyMetric, List<BodyMeasurementEntity>>): List<BodyRatio> = RatioKind.entries.mapNotNull { kind ->
    val all = series[kind.top].orEmpty().mapNotNull { top ->
        series[kind.base].orEmpty().minByOrNull { abs(it.day - top.day) }?.takeIf { abs(it.day - top.day) <= SAME_TIME && it.value > 0 }?.let { top.day to top.value / it.value }
    }
    val (day, value) = all.lastOrNull() ?: return@mapNotNull null
    BodyRatio(kind, value, all.first().takeIf { day - it.first > SAME_TIME }?.second)
}
