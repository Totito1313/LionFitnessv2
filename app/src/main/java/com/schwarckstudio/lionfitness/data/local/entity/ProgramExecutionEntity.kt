package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus

@Entity(
    tableName = "program_executions",
    foreignKeys = [
        ForeignKey(
            entity = ProgramEntity::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["programId"])]
)
data class ProgramExecutionEntity(
    @PrimaryKey val executionId: String,
    val programId: String,
    val startDate: Long,
    val endDate: Long? = null,
    val status: ExecutionStatus,
    val currentWeek: Int = 1,
    val cancellationReason: String? = null,
    val endWeek: Int? = null,
    val endDay: Int? = null
)
