package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.ComplexTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.EnumTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter
import com.schwarckstudio.lionfitness.data.model.Difficulty

@Entity(tableName = "programs")
@TypeConverters(StringListConverter::class, ComplexTypeConverters::class, EnumTypeConverters::class) // Added EnumTypeConverters
data class ProgramEntity(
    @PrimaryKey val id: String,
    val name: String,
    // val weeklyRoutineIds: List<String>, -> Removed (Use ProgramWeeklyRoutineCrossRef)
    val executionCount: Int,
    val isActive: Boolean,
    val isAiCreated: Boolean,
    val isSynced: Boolean,
    val isImported: Boolean = false, // Added for Import feature
    val userNotes: String,
    val imageUrl: String? = null, // Added in v13
    val description: String?,
    val aiAnalysis: String,
    val compositionQuality: Float,
    val lastPerformed: Long?,
    val startDate: Long,
    val endDate: Long,
    val difficulty: Difficulty, // Float -> Difficulty Enum
    val recordsInProgram: List<String>,
    val weightVolume: Double,
    val setVolume: Int,
    val weeklyCalories: Map<String, Int>,
    val programBpm: Map<String, Int>,
    val iconKey: String? = null, // Icon key for program customization (e.g., "ICON_909")
    // Favorites & Soft-Delete
    @androidx.room.ColumnInfo(defaultValue = "0")
    val isFavorite: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "0")
    val isDeleted: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "NULL")
    val deletedAt: Long? = null
    // val ghostData: String -> Removed (Use ProgramGhostDataEntity)
)
