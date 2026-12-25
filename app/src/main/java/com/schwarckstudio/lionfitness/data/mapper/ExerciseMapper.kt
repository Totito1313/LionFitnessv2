package com.schwarckstudio.lionfitness.data.mapper

import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.data.local.BUNDLED_PREFIX
import com.schwarckstudio.lionfitness.data.local.STRETCHING
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.gifOnServer
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import com.schwarckstudio.lionfitness.domain.model.Exercise

val ExerciseEntity.howMeasured: Measure get() = Measure.of(measure, bodyPart, equipment)

/** Lo que trabaja en una serie. */
val ExerciseEntity.work: BodyWork get() = if (category == STRETCHING) BodyWork() else bodyWork(target, bodyPart, secondaryMuscles, parts)

fun ExerciseEntity.toDomain(): Exercise {
    return Exercise(
        id = id,
        name = name,
        bodyPart = bodyPart,
        equipment = equipment,
        target = target,
        // Los del servidor tienen su GIF con su mismo id; los que vienen con la app dicen cuál es el suyo, si lo hay
        gifUrl = (localMediaPath ?: if (!isCustom && !id.startsWith(BUNDLED_PREFIX)) gifOnServer(id) else gifUrl)?.takeIf { BuildConfig.EXERCISE_GIFS || !it.endsWith(".gif") },
        secondaryMuscles = secondaryMuscles,
        instructions = instructions,
        category = category,
        description = description,
        difficulty = difficulty,
        language = language,
        isCustom = isCustom,
        userNotes = userNotes,
        measure = howMeasured,
        parts = parts,
        compound = compound,
        isFavorite = isFavorite,
        sameAs = sameAs,
        loadRule = loadRule,
        trainingMax = trainingMax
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
        parts = parts,
        compound = compound,
        isFavorite = isFavorite,
        sameAs = sameAs,
        loadRule = loadRule,
        trainingMax = trainingMax
    )
}
