package com.schwarckstudio.lionfitness.data.mapper

import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.domain.model.Exercise

fun ExerciseEntity.toDomain(): Exercise {
    return Exercise(
        id = id,
        name = name,
        bodyPart = bodyPart,
        equipment = equipment,
        target = target,
        gifUrl = gifUrl,
        secondaryMuscles = secondaryMuscles,
        instructions = instructions,
        category = category,
        description = description,
        difficulty = difficulty,
        language = language
    )
}
