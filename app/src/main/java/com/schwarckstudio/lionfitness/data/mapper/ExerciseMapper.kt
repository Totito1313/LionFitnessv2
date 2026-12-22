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
        // Always use Supabase URL for standard exercises (forcing override of legacy/external URLs)
        // BUT if localMediaPath is present, use it
        gifUrl = if (localMediaPath != null) {
            localMediaPath
        } else if (!isCustom) {
            "https://piwqnjuzludqpsmevxjc.supabase.co/storage/v1/object/public/gifts/$id.gif"
        } else {
            gifUrl
        },
        secondaryMuscles = secondaryMuscles,
        instructions = instructions,
        category = category,
        description = description,
        difficulty = difficulty,
        language = language,
        isCustom = isCustom,
        userNotes = userNotes
    )
}

fun Exercise.toEntity(): ExerciseEntity {
    return ExerciseEntity(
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
        language = language,
        isCustom = isCustom,
        userNotes = userNotes,
        localMediaPath = localMediaPath
    )
}
