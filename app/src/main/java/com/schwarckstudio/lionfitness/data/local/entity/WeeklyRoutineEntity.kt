package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.ComplexTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter

@Entity(tableName = "weekly_routines")
@TypeConverters(StringListConverter::class, ComplexTypeConverters::class)
data class WeeklyRoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val individualRoutineIds: List<String>, // Ordered
    val isProgramExecution: Boolean,
    val isIndividualExecution: Boolean,
    val isSynced: Boolean,
    val isAiCreated: Boolean,
    val aiAnalysis: String,
    val executionCount: Int,
    val userNotes: String,
    val description: String?,
    val startDate: Long,
    val endDate: Long,
    val weeklySchedule: Map<String, List<String>>, // Day -> List<RoutineID>
    val programIds: List<String>,
    val lastPerformed: Long?,
    val difficulty: Float,
    val recordsInRoutine: List<String>,
    val muscleFocusStats: Map<String, Float>,
    val compositionQuality: Float,
    val weightVolume: Double,
    val totalTime: Long,
    val setVolume: Int,
    val dailyCalories: Map<String, Int>,
    val weeklyBpm: Map<String, Int>,
    val avgRir: Float,
    val ghostData: String // JSON
)
