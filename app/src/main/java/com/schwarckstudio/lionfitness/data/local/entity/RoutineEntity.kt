package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter

@Entity(tableName = "routines")
@TypeConverters(StringListConverter::class)
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val exerciseIds: List<String>, // Ordered list of Exercise IDs
    val isAiCreated: Boolean,
    val isSynced: Boolean,
    val executionCount: Int,
    val userNotes: String,
    val description: String?,
    val muscleGroups: List<String>, // Target & Secondary
    val equipmentUsed: List<String>,
    val weeklyRoutineIds: List<String>,
    val lastPerformed: Long?,
    val difficulty: Float,
    val recordsInRoutine: List<String>,
    val weightVolume: Double,
    val setVolume: Int,
    val achievedRecords: List<String>,
    val caloriesBurned: Int,
    val userBpm: Int,
    val avgRir: Float,
    val activeDuration: Long,
    val userDuration: Long,
    val suggestedDuration: Long,
    val ghostData: String // JSON
)
