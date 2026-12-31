package com.schwarckstudio.lionfitness.domain.model

data class LiveWorkoutStats(
    val totalVolumeKg: Double = 0.0,
    val totalSets: Int = 0,
    val totalReps: Int = 0,
    val calories: Int = 0,
    /** El de ahora; 0, sin reloj que lo mida. */
    val heartRate: Int = 0,
    val durationSeconds: Long = 0
)
