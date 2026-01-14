package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "program_weekly_routine_cross_ref",
    primaryKeys = ["programId", "weeklyRoutineId"],
    foreignKeys = [
        ForeignKey(
            entity = ProgramEntity::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WeeklyRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["weeklyRoutineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["programId"]),
        Index(value = ["weeklyRoutineId"])
    ]
)
data class ProgramWeeklyRoutineCrossRef(
    val programId: String,
    val weeklyRoutineId: String,
    val weekNumber: Int // 1, 2, 3...
)
