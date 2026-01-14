package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "weekly_routine_ghost_data",
    foreignKeys = [
        ForeignKey(
            entity = WeeklyRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["weeklyRoutineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["weeklyRoutineId"], unique = true)]
)
data class WeeklyRoutineGhostDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weeklyRoutineId: String,
    val ghostDataJson: String
)
