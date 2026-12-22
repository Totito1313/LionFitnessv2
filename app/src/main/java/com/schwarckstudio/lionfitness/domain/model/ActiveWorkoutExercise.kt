package com.schwarckstudio.lionfitness.domain.model

import kotlinx.serialization.Serializable
import com.schwarckstudio.lionfitness.data.model.Measure

/**
 * Represents an exercise within an active workout, containing its sets.
 */
@Serializable
data class ActiveWorkoutExercise(
    val exerciseId: String,
    val exerciseName: String,
    val exerciseImageUrl: String? = null,
    val localMediaPath: String? = null,
    /** El músculo principal, como lo nombra el catálogo. */
    val target: String? = null,
    val measure: Measure = Measure.WEIGHT,
    val sets: List<ActiveWorkoutSet> = emptyList(),
    val note: String? = null,
    /** Los ejercicios seguidos con el mismo grupo se hacen en superserie: una serie de cada uno y luego el descanso. */
    val supersetId: String? = null
) {
    val completedSets: Int get() = sets.count { it.isCompleted }
    val isCompleted: Boolean get() = sets.isNotEmpty() && sets.all { it.isCompleted }
    val nextSetIndex: Int? get() = sets.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 }
}
