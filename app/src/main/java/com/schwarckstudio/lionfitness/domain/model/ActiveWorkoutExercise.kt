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
)
