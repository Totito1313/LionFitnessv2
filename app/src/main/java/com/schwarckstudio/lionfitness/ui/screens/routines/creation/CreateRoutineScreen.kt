package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineColorSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.routines.PlannedExerciseEditor
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineExerciseCard
import com.schwarckstudio.lionfitness.ui.components.routines.creation.EditorScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIdentity
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStat
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStats
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.routines.supersetItem
import com.schwarckstudio.lionfitness.ui.navigation.EditorSessionEffect
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun CreateRoutineScreen(
    routineId: String? = null,
    isEditMode: Boolean = false,
    preloadedExerciseIds: List<String> = emptyList(),
    viewModel: CreateRoutineViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val state by viewModel.state.collectAsState()
    val screen = Screen.CreateRoutine(routineId, isEditMode, preloadedExerciseIds)

    EditorSessionEffect(
        screen = screen,
        open = {
            viewModel.open(screen)
            NavigationResultManager.consumeResult()?.let(viewModel::addExercises)
        },
        close = viewModel::close
    )

    val haptics = rememberLionHaptics()
    val list = rememberLazyListState()
    val reorder = rememberReorderableLazyListState(list) { from, to ->
        viewModel.moveExercise(from.key as String, to.key as String)
        haptics.tick()
    }
    val addExercise = { navigator.navigate(Screen.ExerciseSelection()) }
    var coloring by rememberSaveable { mutableStateOf(false) }
    if (coloring) RoutineColorSheet(state.look, viewModel::onColorSelected) { coloring = false }

    EditorScaffold(
        title = stringResource(if (isEditMode) R.string.editor_routine_edit else R.string.create_routine_title),
        saveText = stringResource(if (isEditMode) R.string.editor_save_changes else R.string.editor_routine_save),
        missing = when {
            state.name.isBlank() -> stringResource(R.string.editor_missing_name)
            state.exercises.isEmpty() -> stringResource(R.string.editor_missing_exercises)
            else -> null
        },
        isSaving = state.isSaving,
        onSave = { viewModel.save { navigator.back() } },
        onClose = { navigator.back() }
    ) { padding ->
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(LionSpace.x12)
        ) {
            item(key = "identity") {
                PlanIdentity(
                    name = state.name,
                    onNameChange = viewModel::onNameChange,
                    placeholder = stringResource(R.string.editor_routine_name_hint),
                    iconKey = state.iconKey,
                    onIconSelected = viewModel::onIconSelected,
                    fallbackIcon = UiIcons.Barbell,
                    mark = { RoutineMedal(state.look) },
                    trailing = { LionIconButton(UiIcons.Drop, stringResource(R.string.routine_color), { coloring = true }) }
                )
            }
            if (state.exercises.isEmpty()) {
                item(key = "empty") {
                    LionEmpty(
                        icon = UiIcons.Barbell,
                        title = stringResource(R.string.editor_routine_empty_title),
                        message = stringResource(R.string.editor_routine_empty_message),
                        hero = true,
                        modifier = Modifier.fillMaxWidth().padding(top = LionSpace.x32)
                    ) { LionButton(stringResource(R.string.train_add_exercise), addExercise, icon = UiIcons.Plus) }
                }
            } else {
                item(key = "stats") {
                    DetailStats(
                        DetailStat(stringResource(R.string.routine_duration_label), "${state.minutes}", "min", UiIcons.Clock),
                        DetailStat(stringResource(R.string.detail_sets), "${state.totalSets}", icon = UiIcons.Layers),
                        DetailStat(stringResource(R.string.routine_exercises_label), "${state.exercises.size}", icon = UiIcons.Barbell)
                    )
                }
                val supersets = state.exercises.map { it.supersetId }
                itemsIndexed(state.exercises, key = { _, it -> it.id }) { index, exercise ->
                    val canLink = index < state.exercises.lastIndex && (exercise.supersetId == null || supersets[index + 1] != exercise.supersetId)
                    ReorderableItem(reorder, key = exercise.id) { isDragging ->
                        val lift by animateFloatAsState(if (isDragging) 1.02f else 1f, label = "drag")
                        RoutineExerciseCard(
                            exercise = exercise.toPlanned(),
                            editor = PlannedExerciseEditor(
                                onSetChange = { index, set -> viewModel.updateSet(exercise.id, index, set) },
                                onAddSet = { viewModel.addSet(exercise.id) },
                                onDeleteSet = { index -> viewModel.removeSet(exercise.id, index) },
                                onRemoveExercise = { viewModel.removeExercise(exercise.id) },
                                onLink = { viewModel.linkWithNext(exercise.id) }.takeIf { canLink },
                                onUnlink = { viewModel.unlink(exercise.id) }.takeIf { exercise.supersetId != null }
                            ),
                            dragHandle = Modifier.draggableHandle(onDragStarted = { haptics.tap() }, onDragStopped = viewModel::tidySupersets),
                            modifier = Modifier.graphicsLayer {
                                scaleX = lift
                                scaleY = lift
                            }.supersetItem(supersets, index, spacing = 12.dp)
                        )
                    }
                }
                item(key = "add") {
                    LionButton(
                        stringResource(R.string.train_add_exercise), addExercise, Modifier.fillMaxWidth(),
                        style = LionButtonStyle.Outline, icon = UiIcons.Plus
                    )
                }
                item(key = "focus") { MuscleFocusCard(state.muscleFocus, work = state.muscleWork) }
            }
        }
    }
}
