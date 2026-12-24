package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity

/** Un entreno hecho, como se dibuja una rutina: lo que trabajó y su color. */
fun WorkoutReport.toLook(): RoutineLook = RoutineLook(
    id, name, ownColor = ownColor, minutes = (seconds / 60).toInt(),
    exercises = exercises.map { one ->
        PlannedLine(one.exerciseId, one.name.orEmpty(), one.work, one.measure, one.sets.map { RoutineSetEntity(routineId = id, exerciseId = one.exerciseId, setNumber = it.setNumber, type = it.type, repsMin = it.reps, targetWeight = it.weight) })
    }
)
