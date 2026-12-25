package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.domain.logic.MOST_REPS
import com.schwarckstudio.lionfitness.domain.logic.estimatedOneRepMax
import com.schwarckstudio.lionfitness.domain.logic.loadStep
import com.schwarckstudio.lionfitness.domain.logic.percentLoad
import com.schwarckstudio.lionfitness.domain.logic.trainingMax

/** Lo que se hizo hace más ya no dice cuánto se levanta hoy. */
private const val RECENT_MILLIS = 120L * 24 * 60 * 60 * 1000

/** De lo que sale un porcentaje: el máximo que dijo la persona o el que se le estima, y de cuánto en cuánto se puede cargar. */
data class LoadBase(val own: Double?, val estimated: Double?, val step: Double) {
    val max: Double? get() = trainingMax(own, estimated)

    /** La serie con su peso puesto, si va por porcentaje. Sin máximo se queda sin peso: no se inventa. */
    fun fill(set: RoutineSetEntity): RoutineSetEntity = set.percent?.let { set.copy(targetWeight = percentLoad(it, max, step)) } ?: set

    companion object {
        /** [sets]: todas sus series de trabajo. */
        fun of(exercise: ExerciseEntity, sets: List<WorkoutSetEntity>, plates: Collection<Double>, now: Long): LoadBase =
            LoadBase(exercise.trainingMax, sets.filter { it.completedAt >= now - RECENT_MILLIS && it.weight > 0 && it.reps > 0 }.maxOfOrNull { estimatedOneRepMax(it.weight, it.reps.coerceAtMost(MOST_REPS)) }, loadStep(exercise.equipment, plates))
    }
}
