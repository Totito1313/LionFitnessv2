package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.ComplexTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.EnumTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter
import com.schwarckstudio.lionfitness.data.model.Difficulty

@Entity(tableName = "weekly_routines")
@TypeConverters(StringListConverter::class, ComplexTypeConverters::class, EnumTypeConverters::class) // Added EnumTypeConverters
data class WeeklyRoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    // val individualRoutineIds: List<String>, -> Removed (Use WeeklyRoutineRoutineCrossRef)
    val isProgramExecution: Boolean,
    val isIndividualExecution: Boolean,
    val isSynced: Boolean,
    val isImported: Boolean = false, // Added for Import feature
    val isAiCreated: Boolean,
    val aiAnalysis: String,
    val executionCount: Int,
    val userNotes: String,
    val imageUrl: String? = null, // Added in v13
    val description: String?,
    val isActive: Boolean, // Added field
    val startDate: Long,
    val endDate: Long,
    // val weeklySchedule: Map<String, List<String>>, -> Kept for quick access/display or removed? 
    // Plan said "remove List<String> ID references". The Map maps Day -> List<IDs>. 
    // The Bridge Table (WeeklyRoutineRoutineCrossRef) now holds (WeeklyID, RoutineID, Day).
    // So `weeklySchedule` Map is redundant and dangerous (SSOT). REMOVING.
    // val programIds: List<String>, -> Removed (Use ProgramWeeklyRoutineCrossRef)
    val lastPerformed: Long?,
    val difficulty: Difficulty, // Float -> Difficulty Enum
    val recordsInRoutine: List<String>,
    val muscleFocusStats: Map<String, Float>,
    val compositionQuality: Float,
    val weightVolume: Double,
    val totalTime: Long,
    val setVolume: Int,
    val dailyCalories: Map<String, Int>,
    val weeklyBpm: Map<String, Int>,
    val avgRir: Float,
    @androidx.room.ColumnInfo(defaultValue = "0")
    val daysPerWeek: Int = 0,
    @androidx.room.ColumnInfo(defaultValue = "NULL")
    val iconKey: String? = null,
    // Favorites & Soft-Delete
    @androidx.room.ColumnInfo(defaultValue = "0")
    val isFavorite: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "0")
    val isDeleted: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "NULL")
    val deletedAt: Long? = null
    // val ghostData: String -> Removed (Use WeeklyRoutineGhostDataEntity)
)
