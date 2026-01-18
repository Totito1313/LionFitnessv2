package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "weekly_routine_routine_cross_ref",
    primaryKeys = ["weeklyRoutineId", "routineId", "dayOfWeek"],
    foreignKeys = [
        ForeignKey(
            entity = WeeklyRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["weeklyRoutineId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["weeklyRoutineId"]),
        Index(value = ["routineId"])
    ]
)
data class WeeklyRoutineRoutineCrossRef(
    val weeklyRoutineId: String,
    val routineId: String,
    val dayOfWeek: String, // "L", "M", "X", etc.
    val orderInDay: Int = 0 // If multiple routines per day
)
