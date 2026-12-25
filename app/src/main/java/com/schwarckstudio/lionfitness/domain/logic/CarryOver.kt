package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark

/**
 * Lo hecho en la serie [index] queda de partida para las que faltan del mismo tipo. Solo se nota donde no hay ni plan ni última vez: en un
 * entreno libre o en un ejercicio nuevo, la segunda serie no empieza en blanco. Un calentamiento no le dice nada a una de trabajo.
 */
fun List<ActiveWorkoutSet>.carriedFrom(index: Int): List<ActiveWorkoutSet> {
    val done = getOrNull(index)?.takeIf { it.isCompleted } ?: return this
    val mark = Mark(done.weight ?: 0.0, done.reps ?: 0, done.seconds, done.meters)
    return mapIndexed { at, set -> if (at > index && !set.isCompleted && set.type == done.type) set.copy(carried = mark) else set }
}
