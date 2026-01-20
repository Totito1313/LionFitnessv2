package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus

@Entity(
    tableName = "weekly_routine_executions",
    foreignKeys = [
        ForeignKey(
            entity = WeeklyRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["weeklyRoutineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["weeklyRoutineId"])]
)
data class WeeklyRoutineExecutionEntity(
    @PrimaryKey val executionId: String,
    val weeklyRoutineId: String,
    val startDate: Long,
    val endDate: Long? = null,
    val status: ExecutionStatus,
    val cancellationReason: String? = null
)
