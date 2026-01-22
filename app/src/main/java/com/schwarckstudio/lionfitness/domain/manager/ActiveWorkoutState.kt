package com.schwarckstudio.lionfitness.domain.manager

import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise

/**
 * Represents the state of the current active workout.
 */
data class ActiveWorkoutState(
    val isActive: Boolean = false,
    val sessionId: String? = null,
    val routineName: String = "",
    val startTime: Long = 0,
    val durationSeconds: Long = 0,
    val exercises: List<ActiveWorkoutExercise> = emptyList(),
    
    // Timer State
    val isRestTimerRunning: Boolean = false,
    val restTimeRemaining: Int = 0,
    
    // Status
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    
    // WearOS Connection
    val isWatchConnected: Boolean = false,
    val heartRate: Int = 0,
    val calories: Int = 0
)
