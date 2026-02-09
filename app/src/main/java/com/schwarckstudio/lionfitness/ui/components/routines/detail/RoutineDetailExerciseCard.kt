package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.ui.components.routines.ExerciseCardData
import com.schwarckstudio.lionfitness.ui.components.routines.ExerciseCardMode
import com.schwarckstudio.lionfitness.ui.components.routines.SetRowData
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineExerciseCard as GlobalRoutineExerciseCard
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineDetailExerciseUiModel

/**
 * Mapper: RoutineSetEntity -> SetRowData
 */
fun RoutineSetEntity.toSetRowData(): SetRowData = SetRowData(
    id = this.id.hashCode().toLong(),
    setNumber = this.setNumber,
    setType = this.type,
    targetWeight = this.targetWeight,
    targetReps = when (this.repsType) {
        RepsTargetType.RANGE -> this.repsMin // Use min for display, range shown in component
        else -> this.repsMin
    },
    performedWeight = null,
    performedReps = null,
    repsMin = this.repsMin,
    repsMax = this.repsMax,
    repsType = this.repsType,
    rpe = this.targetRpe,
    isCompleted = false,
    previousWeight = null,
    previousReps = null
)

/**
 * Mapper: RoutineDetailExerciseUiModel -> ExerciseCardData
 */
fun RoutineDetailExerciseUiModel.toExerciseCardData(): ExerciseCardData = ExerciseCardData(
    exerciseId = this.exercise.id.toLongOrNull() ?: 0L,
    exerciseName = this.exercise.name,
    muscleGroup = this.exercise.target,
    gifUrl = this.exercise.gifUrl,
    localMediaPath = null, // Domain model merges local path into gifUrl
    sets = this.sets.sortedBy { it.setNumber }.map { it.toSetRowData() },
    restTimerSeconds = this.sets.firstNotNullOfOrNull { it.restTimeSeconds } ?: 90,
    notes = ""
)

/**
 * RoutineDetailExerciseCard - Uses GlobalRoutineExerciseCard in DETAILS mode.
 * 
 * Shows exercise with sets in read-only format.
 */
@Composable
fun RoutineDetailExerciseCard(
    uiModel: RoutineDetailExerciseUiModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    GlobalRoutineExerciseCard(
        data = uiModel.toExerciseCardData(),
        mode = ExerciseCardMode.DETAILS,
        modifier = modifier,
        onCardClick = onClick,
        initialExpanded = true
    )
}
