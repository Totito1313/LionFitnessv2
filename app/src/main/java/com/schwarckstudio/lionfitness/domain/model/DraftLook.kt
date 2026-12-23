package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.domain.logic.DraftExercise
import com.schwarckstudio.lionfitness.domain.logic.RoutineDraft

/** Sus series, como se guardan. */
fun DraftExercise.toEntities(routineId: String): List<RoutineSetEntity> = (1..sets).map { number ->
    RoutineSetEntity(
        routineId = routineId, exerciseId = exercise.id, setNumber = number,
        repsType = if (reps != null && reps.last > reps.first) RepsTargetType.RANGE else RepsTargetType.FIXED,
        repsMin = reps?.first ?: 0, repsMax = reps?.last?.takeIf { it > reps.first }, targetWeight = kilos, targetRpe = rpe, restTimeSeconds = restSeconds,
        timeDuration = seconds, distance = meters
    )
}

/** Una propuesta sin guardar, enseñada como cualquier otra rutina. */
fun RoutineDraft.toLook(id: String) = RoutineLook(
    id, name, minutes = minutes, exercises = exercises.map { PlannedLine(it.exercise.id, it.exercise.name, it.exercise.work, it.exercise.measure, it.toEntities(id)) }
)
