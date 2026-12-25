package com.schwarckstudio.lionfitness.data.model

import androidx.room.Embedded
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity

data class RoutineExerciseDetails(
    @Embedded val exercise: ExerciseEntity,
    val sets: Int,
    val reps: String,
    val orderIndex: Int,
    val supersetGroupId: String? = null,
    val timing: String? = null
)
