package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "routine_exercise_cross_ref",
    primaryKeys = ["routineId", "exerciseId"],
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
        Index(value = ["routineId"]),
        Index(value = ["exerciseId"])
    ]
)
data class RoutineExerciseCrossRef(
    val routineId: String,
    val exerciseId: String, // Updated to String
    val orderIndex: Int,
    val sets: Int,
    val reps: String, // "10-12" or "8"
    val supersetGroupId: String? = null, // UUID for grouping exercises into supersets
    /** Si se hace por tiempo, cómo: lo escribe [com.schwarckstudio.lionfitness.domain.logic.Interval]. En una superserie lo lleva el primero. */
    val timing: String? = null
)
