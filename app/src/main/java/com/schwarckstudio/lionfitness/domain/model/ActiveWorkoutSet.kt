package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.model.SetType
import java.util.UUID

/**
 * Represents a set being performed or completed in an active workout.
 */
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
    
    // Achievements
    val isPersonalRecord: Boolean = false,
    
    // History
    val previousWeight: Double? = null,
    val previousReps: Int? = null
)
