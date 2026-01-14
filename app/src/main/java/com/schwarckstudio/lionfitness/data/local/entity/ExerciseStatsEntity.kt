package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter

@Entity(tableName = "exercise_stats")
@TypeConverters(StringListConverter::class)
data class ExerciseStatsEntity(
    @PrimaryKey val exerciseId: String, // FK to ExerciseEntity
    val totalReps: Int,
    val executionHistory: List<String>, // List of Long timestamps stored as JSON String list
    val totalWeightVolume: Double,
    val userNotes: String,
    val averageRpe: Float,
    val averageRir: Float,
    val containingRoutineIds: List<String>,
    val ghostData: String, // JSON: { weight, reps, rpe }
    val personalRecords: String // JSON: { oneRepMax, maxWeight, maxVolume }
)
