package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey 
    val id: String = UUID.randomUUID().toString(), // UUID for offline sync compatibility
    
    @ColumnInfo(index = true)
    val routineId: String?, // Nullable: Allows "Free Workout" without a template
    
    val name: String, // Snapshot of routine name or "Free Workout"
    val startTime: Long,
    val endTime: Long? = null, // Null indicates session is in progress
    val note: String? = null,
    
    // --- WearOS & Health Types ---
    val source: DeviceSource = DeviceSource.PHONE, 
    val totalCalories: Int = 0,
    val avgHeartRate: Int = 0,
    val maxHeartRate: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val durationSeconds: Long = 0,
    /** Los segundos en cada zona de pulso, de la más suave a la más fuerte, separados por comas. Null: no se midió. */
    val pulseZones: String? = null,
    /** La curva del pulso, como la escribe `PulseLine.saved`. Null: no se midió, o es de antes de guardarla. */
    val pulseLine: String? = null,

    // --- Sync Status ---
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class DeviceSource { PHONE, WATCH_STANDALONE, WATCH_MIRRORED }
