package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad para trackear qué rutinas se han completado en cada día de una ejecución semanal.
 * Permite saber exactamente cuál es la "siguiente rutina" a realizar en un plan.
 */
@Entity(
    tableName = "daily_routine_completions",
    foreignKeys = [
        ForeignKey(
            entity = WeeklyRoutineExecutionEntity::class,
            parentColumns = ["executionId"],
            childColumns = ["executionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["executionId"])]
)
data class DailyRoutineCompletionEntity(
    @PrimaryKey val id: String,
    val executionId: String,        // FK a WeeklyRoutineExecutionEntity
    val dayOfWeek: String,          // "L", "M", "X", "J", "V", "S", "D"
    val routineId: String,          // ID de la rutina completada
    val workoutSessionId: String?,  // FK a WorkoutSessionEntity (opcional)
    val completedAt: Long,          // Timestamp de completación
    val orderInDay: Int             // Orden de la rutina en ese día (para múltiples rutinas/día)
)
