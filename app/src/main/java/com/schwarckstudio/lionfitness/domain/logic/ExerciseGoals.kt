package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Mark
import kotlinx.serialization.Serializable

/** A dónde se quiere llegar en un ejercicio: tantas repeticiones con tanto peso. Con el peso a 0, solo las repeticiones. */
@Serializable
data class ExerciseGoal(val weight: Double, val reps: Int) {
    fun isMetBy(mark: Mark): Boolean = mark.weight >= weight && mark.reps >= reps
}

/** Cómo va: cuánto se lleva del camino, de 0 a 1, y lo que falta: kilos si ya se hacen esas repeticiones con menos, y si no repeticiones. */
data class GoalStanding(val share: Float, val kilosLeft: Double, val repsLeft: Int, val isMet: Boolean)

/** [marks]: todas las series de trabajo de ese ejercicio. */
fun ExerciseGoal.standing(marks: List<Mark>): GoalStanding {
    if (marks.any(::isMetBy)) return GoalStanding(1f, 0.0, 0, true)
    if (weight <= 0) {
        val best = marks.maxOfOrNull { it.reps } ?: 0
        return GoalStanding((best / reps.toFloat()).coerceIn(0f, 0.99f), 0.0, reps - best, false)
    }
    // Se comparan por lo que valdrían a una repetición: 90 × 5 está más cerca de 100 × 5 que 60 × 12
    val target = estimatedOneRepMax(weight, reps)
    val best = marks.filter { it.weight > 0 && it.reps > 0 }.maxOfOrNull { estimatedOneRepMax(it.weight, it.reps.coerceAtMost(MostReps)) } ?: 0.0
    val share = (best / target).toFloat().coerceIn(0f, 0.99f)
    val withReps = marks.filter { it.reps >= reps }.maxOfOrNull { it.weight }
    val withWeight = marks.filter { it.weight >= weight }.maxOfOrNull { it.reps }
    return if (withWeight != null) GoalStanding(share, 0.0, reps - withWeight, false) else GoalStanding(share, weight - (withReps ?: 0.0), 0, false)
}

/** Con más repeticiones la fórmula deja de valer. */
private const val MostReps = 12
