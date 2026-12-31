package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.schwarckstudio.lionfitness.data.local.model.SetType

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"] // Keeping simple link, history analysis will use this
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val exerciseId: String,
    val setNumber: Int,
    
    // Execution Data
    val type: SetType = SetType.NORMAL,
    val weight: Double,
    val reps: Int,
    
    // Intensity / Advanced
    val rpe: Float? = null, // 1-10
    
    // Time-based exercises (Timer/Cardio)
    val timeDuration: Int? = null, // Actual duration in seconds
    val distance: Double? = null, // Actual distance in meters
    
    // Biometrics (WearOS snapshot)
    val heartRateAtCompletion: Int? = null,
    
    val completedAt: Long = System.currentTimeMillis(),
    
    val isPersonalRecord: Boolean = false,
    /** El grupo con el que se hizo en superserie, para repetirlo igual. */
    val supersetId: String? = null,
    /** Las repeticiones las contó el reloj con el movimiento, y la persona las dio por buenas. */
    @ColumnInfo(defaultValue = "0")
    val countedByWatch: Boolean = false
)
