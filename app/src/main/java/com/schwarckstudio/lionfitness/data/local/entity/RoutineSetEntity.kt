package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType

@Entity(
    tableName = "routine_sets",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("routineId"),
        Index("exerciseId")
    ]
)
data class RoutineSetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineId: String,
    val exerciseId: String,
    val setNumber: Int,
    
    // Set Configuration
    val type: SetType = SetType.NORMAL,
    
    // Targets
    val repsType: RepsTargetType = RepsTargetType.FIXED,
    val repsMin: Int = 0, // Used as "Target Reps" if FIXED, or "Min Reps" if RANGE
    val repsMax: Int? = null, // Used as "Max Reps" if RANGE, null if FIXED
    
    val targetWeight: Double? = null, // Optional target weight
    val targetRpe: Float? = null, // Rate of Perceived Exertion target
    val restTimeSeconds: Int? = null, // Specific rest time for this set (overrides global)
    
    // Time-based exercises (Timer/Cardio)
    val timeDuration: Int? = null, // Target duration in seconds (for Timer/Cardio types)
    val distance: Double? = null, // Target distance in meters (for Cardio type)
    /** El peso, como parte del máximo de entrenamiento, de 1 a 100 y pico. Con él, [targetWeight] se calcula al enseñarla. */
    val percent: Int? = null
)
