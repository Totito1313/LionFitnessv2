package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.logic.draftOf
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.components.exercises.BothSides
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.tint
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionHint
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineColorSheet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.AddExercises
import com.schwarckstudio.lionfitness.ui.components.routines.creation.AddWay
import com.schwarckstudio.lionfitness.ui.components.routines.creation.EditorScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.creation.LinkHeight
import com.schwarckstudio.lionfitness.ui.components.routines.creation.MadeForYou
import com.schwarckstudio.lionfitness.ui.components.routines.creation.MuscleChoiceSheet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIdentity
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlannedEditor
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlannedPill
import com.schwarckstudio.lionfitness.ui.components.routines.creation.SupersetLink
import com.schwarckstudio.lionfitness.ui.navigation.EditorSessionEffect
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.LocalPlansTab
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/**
 * Armar una rutina o cambiarla. Vacía, se empieza por el cuerpo: se toca un músculo y se elige con qué trabajarlo. Con ejercicios,
 * arriba queda cómo va y debajo cada uno en su píldora, que se abre para cambiar sus series.
 */
@Composable
fun CreateRoutineScreen(
    routineId: String? = null,
    isEditMode: Boolean = false,
    preloadedExerciseIds: List<String> = emptyList(),
    viewModel: CreateRoutineViewModel = hiltViewModel(),
    facts: EditorFactsViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val plansTab = LocalPlansTab.current
    val state by viewModel.state.collectAsState()
    val known by facts.context.collectAsState()
    val wish by facts.wish.collectAsState()
    val plan by facts.made.collectAsState()
    val screen = Screen.CreateRoutine(routineId, isEditMode, preloadedExerciseIds)
    val haptics = rememberLionHaptics()

    var way by rememberSaveable { mutableStateOf(AddWay.Muscle) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var picking by rememberSaveable { mutableStateOf<Muscle?>(null) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    var coloring by rememberSaveable { mutableStateOf(false) }

    fun add(new: List<Exercise>) {
        val now = known
        if (now == null) viewModel.addExercises(new) else viewModel.addDrafts(new.map { draftOf(it, now.facts, now.rules.load) })
        if (new.isNotEmpty()) { opened = new.first().id; adding = false }
    }
    EditorSessionEffect(
        screen = screen,
        open = {
            viewModel.open(screen) { ready -> facts.context.filterNotNull().first().let { now -> viewModel.addDrafts(ready.map { draftOf(it, now.facts, now.rules.load) }) } }
            NavigationResultManager.consumeResult()?.let(::add)
        },
        close = viewModel::close
    )
    val seeAll = { navigator.navigate(Screen.ExerciseSelection(exclude = state.exercises.map { it.exerciseId })) }

    if (coloring) RoutineColorSheet(state.look, viewModel::onColorSelected) { coloring = false }
    val now = known
    picking?.let { muscle ->
        if (now != null) MuscleChoiceSheet(
            muscle, state.look, now.facts, { new, gone -> viewModel.removeByExercise(gone); add(new); picking = null }, { picking = null; seeAll() }, { picking = null; navigator.navigate(Screen.CreateCustomExercise) }
        ) { picking = null }
    }

    val list = rememberLazyListState()
    val reorder = rememberReorderableLazyListState(list) { from, to ->
        viewModel.moveExercise(from.key as String, to.key as String)
        haptics.tick()
    }
    val isEmpty = state.exercises.isEmpty()
    val color = state.look.color
    EditorScaffold(
        title = stringResource(if (isEditMode) R.string.editor_routine_edit else R.string.create_routine_new),
        saveText = stringResource(R.string.common_save),
        missing = when {
            isEmpty -> stringResource(R.string.create_missing_exercise)
            state.name.isBlank() -> stringResource(R.string.editor_missing_name)
            else -> null
        },
        isSaving = state.isSaving,
        onSave = { viewModel.save { plansTab(0); navigator.back() } },
        onClose = { navigator.back() },
        saveAndText = stringResource(R.string.create_save_train),
        onSaveAnd = { viewModel.save { id -> navigator.replace(Screen.ActiveWorkout(id)) } }
    ) { padding ->
        LazyColumn(state = list, modifier = Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            item(key = "identity") {
                PlanIdentity(state.name, viewModel::onNameChange, stringResource(R.string.editor_missing_name), state.iconKey, viewModel::onIconSelected, onColor = { coloring = true }) {
                    if (isEmpty && state.iconKey == null) Icon(UiIcons.Scale, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Large)) else RoutineMedal(state.look)
                }
            }
            item(key = "body") {
                AnimatedContent(isEmpty || adding, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "body") { isAdding ->
                    if (isAdding) AddExercises(
                        state.look, known?.facts, way, { way = it }, if (known?.rules?.let { it.enabled && it.routines } == true) MadeForYou(wish, plan, facts::ask, facts::another) else null, { if (known != null) picking = it }, ::add,
                        onUse = { made ->
                            viewModel.addDrafts(made.draft.exercises)
                            if (state.name.isBlank()) viewModel.onNameChange(made.draft.name)
                            adding = false
                        },
                        onSeeAll = seeAll, onClose = { adding = false }.takeIf { !isEmpty }
                    ) { if (isEmpty) LionHint("create_body", stringResource(R.string.create_hint_title), stringResource(R.string.create_hint_text), rises = true) }
                    else Summary(state) { adding = true }
                }
            }
            itemsIndexed(state.exercises, key = { _, it -> it.id }) { index, exercise ->
                val next = state.exercises.getOrNull(index + 1)
                val isTied = next != null && exercise.supersetId != null && next.supersetId == exercise.supersetId
                // Lo que une a dos va encima de los dos
                ReorderableItem(reorder, key = exercise.id, modifier = Modifier.zIndex(if (isTied) 1f else 0f)) { isDragging ->
                    val lift by animateFloatAsState(if (isDragging) 1.03f else 1f, label = "drag")
                    Box(Modifier.graphicsLayer { scaleX = lift; scaleY = lift }) {
                        PlannedPill(
                            exercise, color, opened == exercise.exerciseId, { opened = if (opened == exercise.exerciseId) null else exercise.exerciseId },
                            PlannedEditor(
                                onSetChange = { at, set -> viewModel.updateSet(exercise.id, at, set) }, onAddSet = { viewModel.addSet(exercise.id) }, onDeleteSet = { viewModel.removeSet(exercise.id, it) },
                                onRestChange = { viewModel.setRest(exercise.id, it) }, onPercent = { viewModel.setPercent(exercise.id, it) }, onRemove = { viewModel.removeExercise(exercise.id) }, onLink = { viewModel.linkWithNext(exercise.id) }.takeIf { next != null && !isTied },
                                // En una superserie el reloj es uno: se pone desde el primero
                                onInterval = { value: Interval? -> viewModel.setInterval(exercise.id, value) }.takeIf { exercise.supersetId == null || state.exercises.first { it.supersetId == exercise.supersetId }.id == exercise.id }
                            ),
                            handle = Modifier.draggableHandle(onDragStarted = { haptics.tap() }, onDragStopped = viewModel::tidySupersets)
                        )
                        if (isTied && !isDragging) SupersetLink({ viewModel.unlink(exercise.id) }, Modifier.align(Alignment.BottomCenter).offset(y = LinkHeight / 2 + LionSpace.x4))
                    }
                }
            }
        }
    }
}

/** Cómo va la rutina: qué trabaja, con cuántas series y cuánto dura. */
@Composable
private fun Summary(state: CreateRoutineState, onMore: () -> Unit) {
    val look = state.look
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
            BothSides(look.shape, look.tint, Modifier.height(BodiesHeight))
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                look.mainMuscles.take(3).forEach { (muscle, sets) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(sets.toString(), Modifier.widthIn(min = LionSize.Small), LionTheme.colors.TextPrimary, style = LionType.headline)
                        Text(pluralStringResource(R.plurals.detail_sets_of, sets, muscle.label.lowercase()), Modifier.padding(start = LionSpace.x6), LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            val sets = pluralStringResource(R.plurals.train_sets_count, state.totalSets, state.totalSets)
            Text(stringResource(R.string.create_totals, sets, state.minutes), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.SemiBold))
            LionButton(stringResource(R.string.create_more), onMore, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium, icon = UiIcons.Plus)
        }
    }
}

private val BodiesHeight = 176.dp
