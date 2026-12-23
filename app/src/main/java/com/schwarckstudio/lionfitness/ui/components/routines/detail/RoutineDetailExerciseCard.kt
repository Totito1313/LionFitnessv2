package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.ui.components.routines.PlannedExercise
import com.schwarckstudio.lionfitness.ui.components.routines.PlannedSet
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineExerciseCard
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineDetailExerciseUiModel

private fun RoutineSetEntity.toPlannedSet(number: Int) = PlannedSet(
    number = number,
    type = type,
    weight = targetWeight?.takeIf { it > 0 },
    repsMin = repsMin.takeIf { it > 0 },
    repsMax = repsMax,
    rpe = targetRpe,
    durationSeconds = timeDuration,
    distance = distance
)

@Composable
fun RoutineDetailExerciseCard(uiModel: RoutineDetailExerciseUiModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    RoutineExerciseCard(
        exercise = PlannedExercise(
            name = uiModel.exercise.name,
            muscleGroup = uiModel.exercise.target,
            gifUrl = uiModel.exercise.gifUrl,
            localMediaPath = uiModel.exercise.localMediaPath,
            measure = uiModel.exercise.measure,
            sets = uiModel.sets.sortedBy { it.setNumber }.mapIndexed { index, set -> set.toPlannedSet(index + 1) },
            work = uiModel.exercise.work
        ),
        modifier = modifier,
        onClick = onClick
    )
}
