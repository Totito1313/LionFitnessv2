package com.schwarckstudio.lionfitness.domain.model

data class LiveWorkoutStats(
    val totalVolumeKg: Double = 0.0,
    val totalSets: Int = 0,
    val totalReps: Int = 0,
    val calories: Int = 0,
    val heartRate: Int = 0, // Current HR
    val durationSeconds: Long = 0,
    val averageHeartRate: Int = 0,
    val maxHeartRate: Int = 0
)
