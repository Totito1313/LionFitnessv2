package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle

/** Cuánto cuenta una serie para un músculo que solo acompaña: media serie. */
const val SECONDARY_SHARE = 0.5f

/** Lo que un ejercicio trabaja cada músculo: 1 el principal y [SECONDARY_SHARE] los que acompañan. */
fun musclesWorked(target: String?, bodyPart: String? = null, secondary: List<String> = emptyList()): Map<Muscle, Float> {
    val main = Muscle.allIn(target).ifEmpty { Muscle.allIn(bodyPart) }
    val helpers = secondary.mapNotNull(Muscle::parse).toSet() - main
    return main.associateWith { 1f } + helpers.associateWith { SECONDARY_SHARE }
}

/** Suma lo trabajado en varios ejercicios, cada uno con sus series. De más a menos. */
fun Iterable<Pair<Map<Muscle, Float>, Int>>.totalWork(): Map<Muscle, Float> {
    val total = mutableMapOf<Muscle, Float>()
    forEach { (muscles, sets) -> muscles.forEach { (muscle, share) -> total.merge(muscle, share * sets, Float::plus) } }
    return total.filterValues { it > 0f }.entries.sortedByDescending { it.value }.associate { it.toPair() }
}
