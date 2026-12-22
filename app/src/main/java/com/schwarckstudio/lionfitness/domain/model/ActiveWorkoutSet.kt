package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.model.SetType
import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Represents a set being performed or completed in an active workout.
 */
@Serializable
data class ActiveWorkoutSet(
    val id: String = UUID.randomUUID().toString(),
    val exerciseId: String,
    val setNumber: Int,
    val type: SetType,
    val weight: Double?,
    val reps: Int?,
    val rpe: Float? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    
    // Planning Data
    val targetWeight: Double? = null,
    val targetReps: String? = null, // "8" or "8-12"
    /** Rest planned after this set; null uses the one in Settings. */
    val restSeconds: Int? = null,
    
    // Achievements
    val isPersonalRecord: Boolean = false,
    
    // History
    val previousWeight: Double? = null,
    val previousReps: Int? = null
) {
    /** What to log when the set is completed: what the user typed or, failing that, the target or the last time. */
    val weightToLog: Double get() = weight ?: targetWeight ?: previousWeight ?: 0.0

    /** For a "8-12" target this is the lower bound. */
    val repsToLog: Int
        get() = reps ?: targetReps?.substringBefore('-')?.trim()?.toIntOrNull() ?: previousReps ?: 0
}
