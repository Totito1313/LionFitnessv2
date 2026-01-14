package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.ComplexTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter

@Entity(tableName = "programs")
@TypeConverters(StringListConverter::class, ComplexTypeConverters::class)
data class ProgramEntity(
    @PrimaryKey val id: String,
    val name: String,
    val weeklyRoutineIds: List<String>,
    val executionCount: Int,
    val isActive: Boolean,
    val isAiCreated: Boolean,
    val isSynced: Boolean,
    val userNotes: String,
    val description: String?,
    val aiAnalysis: String,
    val compositionQuality: Float,
    val lastPerformed: Long?,
    val startDate: Long,
    val endDate: Long,
    val difficulty: Float,
    val recordsInProgram: List<String>,
    val weightVolume: Double,
    val setVolume: Int,
    val weeklyCalories: Map<String, Int>,
    val programBpm: Map<String, Int>,
    val ghostData: String // JSON
)
