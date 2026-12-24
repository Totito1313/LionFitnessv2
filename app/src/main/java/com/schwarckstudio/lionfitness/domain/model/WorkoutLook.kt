package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.util.wholeMinutes

/** Un entreno hecho, como se dibuja una rutina: lo que trabajó y su color. */
fun WorkoutReport.toLook(): RoutineLook = RoutineLook(
    id, name, ownColor = ownColor, minutes = wholeMinutes(seconds).toInt(),
    exercises = exercises.map { one ->
        PlannedLine(one.exerciseId, one.name.orEmpty(), one.work, one.measure, one.sets.map { RoutineSetEntity(routineId = id, exerciseId = one.exerciseId, setNumber = it.setNumber, type = it.type, repsMin = it.reps, targetWeight = it.weight) })
    }
)
