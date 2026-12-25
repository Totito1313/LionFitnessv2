package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.EnumTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.MuscleGroup

@Entity(tableName = "routines")
@TypeConverters(StringListConverter::class, EnumTypeConverters::class) // Added EnumTypeConverters
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    // val exerciseIds: List<String>, -> Removed (Use RoutineExerciseCrossRef)
    val isAiCreated: Boolean,
    val isSynced: Boolean,
    val isImported: Boolean = false, // Added for Import feature
    val executionCount: Int,
    val userNotes: String,
    val imageUrl: String? = null, // Added in v13
    val description: String?,
    val muscleGroups: List<MuscleGroup>, // List<String> -> List<MuscleGroup>
    val equipmentUsed: List<String>,
    // val weeklyRoutineIds: List<String>, -> Removed (Use WeeklyRoutineRoutineCrossRef)
    val lastPerformed: Long?,
    val difficulty: Difficulty, // Float -> Difficulty Enum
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
    val iconKey: String? = null, // Icon key for routine customization (e.g., "ICON_909")
    /** El color que le puso la persona, «2468F2»; null si es el de lo que más trabaja. */
    val color: String? = null,
    /** La carpeta en la que la guardó la persona; null si va suelta. */
    val folder: String? = null,
    // Favorites & Soft-Delete
    @androidx.room.ColumnInfo(defaultValue = "0")
    val isFavorite: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "0")
    val isDeleted: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "NULL")
    val deletedAt: Long? = null
    // val ghostData: String -> Removed (Use RoutineGhostDataEntity)
)
