package com.schwarckstudio.lionfitness.data.mapper

import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.data.local.BUNDLED_PREFIX
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.bodyWork

val ExerciseEntity.howMeasured: Measure get() = Measure.of(measure, bodyPart, equipment)

/** Lo que trabaja en una serie. */
val ExerciseEntity.work: BodyWork get() = bodyWork(target, bodyPart, secondaryMuscles, parts)

fun ExerciseEntity.toDomain(): Exercise {
    return Exercise(
        id = id,
        name = name,
        bodyPart = bodyPart,
        equipment = equipment,
        target = target,
        // Los del servidor tienen su GIF en Supabase; los que vienen con la app, no: llevan el mapa muscular
        gifUrl = if (localMediaPath != null) {
            localMediaPath
        } else if (!isCustom && !id.startsWith(BUNDLED_PREFIX)) {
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
        userNotes = userNotes,
        measure = howMeasured,
        parts = parts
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
        localMediaPath = localMediaPath,
        measure = measure,
        parts = parts
    )
}
