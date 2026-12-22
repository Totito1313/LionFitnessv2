package com.schwarckstudio.lionfitness.domain.model

/**
 * Represents an exercise within an active workout, containing its sets.
 */
data class ActiveWorkoutExercise(
    val exerciseId: String,
    val exerciseName: String,
    val exerciseImageUrl: String? = null,
    val localMediaPath: String? = null,
    val sets: List<ActiveWorkoutSet> = emptyList(),
    val note: String? = null
) {
    val completedSets: Int get() = sets.count { it.isCompleted }
    val isCompleted: Boolean get() = sets.isNotEmpty() && sets.all { it.isCompleted }
    val nextSetIndex: Int? get() = sets.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 }
}
