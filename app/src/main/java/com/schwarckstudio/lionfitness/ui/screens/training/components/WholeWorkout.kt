package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateBounds
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.WorkoutOrder
import com.schwarckstudio.lionfitness.domain.logic.lastDone
import com.schwarckstudio.lionfitness.domain.logic.shortNames
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.PosterBodies
import com.schwarckstudio.lionfitness.ui.components.kit.FrostInside
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.frostControl
import com.schwarckstudio.lionfitness.ui.components.kit.orderActions
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.screens.pack.PackSheet
import com.schwarckstudio.lionfitness.ui.theme.Complete
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.OnComplete
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.planText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weightWord
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** Lo que se puede hacer con el entreno entero. */
class WorkoutActions(
    val onOpen: (ActiveWorkoutExercise) -> Unit, val onMove: (id: String, toId: String) -> Unit, val onAdd: () -> Unit, val onUp: () -> Unit, val onStartRest: () -> Unit, val onAddRest: (seconds: Int) -> Unit,
    val onSkipRest: () -> Unit, val onRepsLeft: (exerciseId: String, index: Int, rpe: Float?) -> Unit, val onFinish: () -> Unit
)

/** Lo que se apaga bajo el encabezado: la lista empieza justo después. */
internal val TopFade = 26.dp

/** Lo que tapa la barra que flota abajo. */
private val BarRoom = 150.dp

/**
 * Todo el entreno en una página: lo que se lleva, el ejercicio de ahora con sus series y los que siguen, que se cambian de orden
 * manteniéndolos. La barra de abajo da por hecha la serie que toca y, al descansar, es el reloj.
 */
@Composable
fun WholeWorkout(state: ActiveWorkoutState, current: ActiveWorkoutExercise, shownSet: Int?, color: Color, actions: ExerciseActions, workout: WorkoutActions, modifier: Modifier = Modifier) {
    val list = rememberLazyListState()
    val haptics = rememberLionHaptics()
    val hasCompany = Module.Community.isOn
    val exercises = remember(state.exercises, current.exerciseId) { WorkoutOrder.arranged(state.exercises, current.exerciseId) }
    val pending = exercises.filter { !it.isCompleted && it.exerciseId != current.exerciseId }
    val done = exercises.filter { it.isCompleted && it.exerciseId != current.exerciseId }
    val names = remember(exercises) { shortNames(exercises.map { it.exerciseName }) }
    val order = rememberReorderableLazyListState(list) { from, to ->
        workout.onMove(from.key as String, to.key as String)
        haptics.tick()
    }
    val last = state.lastDone.takeIf { state.isRestTimerRunning && it?.exercise?.exerciseId == current.exerciseId && current.measure.hasReps }
    Box(modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(), list, PaddingValues(start = LionSpace.x14, end = LionSpace.x14, top = TopFade, bottom = BarRoom + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
        ) {
            item(key = "so-far") { SoFar(state, exercises, current, shownSet, workout.onUp) }
            item(key = "now-${current.exerciseId}") {
                ExerciseTable(current, shownSet, color, last?.index, actions, { index, rpe -> workout.onRepsLeft(current.exerciseId, index, rpe) })
            }
            if (pending.isNotEmpty()) item(key = "next") { PosterLabel(stringResource(R.string.train_whats_next), stringResource(R.string.train_hold_to_move).takeIf { pending.size > 1 }) }
            itemsIndexed(pending, key = { _, it -> it.exerciseId }) { index, exercise ->
                ReorderableItem(order, key = exercise.exerciseId) { isDragging ->
                    val lift by animateFloatAsState(if (isDragging) 1.03f else 1f, label = "lift")
                    NextRow(
                        exercise, names.getValue(exercise.exerciseName), color, isNext = index == 0, onOpen = { workout.onOpen(exercise) },
                        Modifier.graphicsLayer { scaleX = lift; scaleY = lift }.longPressDraggableHandle(onDragStarted = { haptics.tap() }).orderActions(index, pending.lastIndex) { workout.onMove(exercise.exerciseId, pending[it].exerciseId) }
                    )
                }
            }
            if (done.isNotEmpty()) item(key = "done") { PosterLabel(stringResource(R.string.train_already_done), done.size.toString()) }
            itemsIndexed(done, key = { _, it -> it.exerciseId }) { _, exercise -> NextRow(exercise, names.getValue(exercise.exerciseName), color, isNext = false, onOpen = { workout.onOpen(exercise) }) }
            item(key = "add") {
                PosterPill(workout.onAdd, Modifier.fillMaxWidth(), height = LionSpace.touch) { ink ->
                    Icon(UiIcons.Plus, null, tint = ink, modifier = Modifier.size(LionIcon.Row))
                    Text(stringResource(R.string.train_add_exercise), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink)
                }
            }
            if (hasCompany) item(key = "pack") {
                var isOpen by rememberSaveable { mutableStateOf(false) }
                if (isOpen) PackSheet({ isOpen = false })
                PosterPill({ isOpen = true }, Modifier.fillMaxWidth(), height = LionSpace.touch) { ink ->
                    Icon(UiIcons.Users, null, tint = ink, modifier = Modifier.size(LionIcon.Row))
                    Text(stringResource(R.string.pack_title), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink)
                }
            }
        }
        // La lista se pierde en el color antes de llegar a la barra: lo escrito debajo de ella se tiene que leer
        val ground = color.asGround()
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(BarRoom * 0.9f).background(Brush.verticalGradient(0f to ground.copy(alpha = 0f), 0.7f to ground.copy(alpha = 0.92f), 1f to ground)))
        LiveBar(state, current, shownSet, color, actions, workout)
    }
}

@Composable
private fun PosterLabel(text: String, note: String?) {
    val ink = LionTheme.colors.OnDark
    Row(Modifier.fillMaxWidth().padding(start = LionSpace.x12, end = LionSpace.x12, top = LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f).semantics { heading() }, ink, style = LionType.title.copy(fontWeight = FontWeight.Bold))
        if (note != null) Text(note, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = ink)
    }
}

/** El cuerpo encogido con lo que ya se ha trabajado, los kilos que se llevan y una marca por serie. Tocarlo vuelve al cartel. */
@Composable
private fun SoFar(state: ActiveWorkoutState, exercises: List<ActiveWorkoutExercise>, current: ActiveWorkoutExercise, shownSet: Int?, onUp: () -> Unit) {
    val worked = remember(exercises) { exercises.map { exercise -> exercise.work to exercise.sets.count { it.isCompleted && it.type != SetType.WARMUP } }.filter { it.second > 0 }.totalWork() }
    val glass = Modifier.frostControl(RoundedCornerShape(LionTheme.tokens.poster.radius.dp), LionTheme.colors.CardBackground)
    FrostInside { val ink = LionTheme.colors.TextPrimary; Row(
        Modifier.fillMaxWidth().pressable(onUp, scaleDown = LionTheme.tokens.motion.pressWide, onClickLabel = stringResource(R.string.train_back_to_set))
            .then(glass).semantics(mergeDescendants = true) {}.padding(LionSpace.x14),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)
    ) {
        PosterBodies(worked, Modifier.height(LionSize.Tile * 1.7f), current.work, onCard = true)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            val kilos = state.liveStats.totalVolumeKg
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Text(if (kilos > 0) kilos.localWeight(0) else state.completedSets.toString(), style = LionType.headline, color = ink, maxLines = 1)
                Text(if (kilos > 0) weightWord() else pluralStringResource(R.plurals.train_sets_word, state.completedSets), Modifier.padding(bottom = LionSpace.x4), ink, style = LionType.title.copy(fontWeight = FontWeight.Bold))
            }
            val before = exercises.takeWhile { it.exerciseId != current.exerciseId }.sumOf { it.sets.size }
            Text(
                stringResource(R.string.train_where, exercises.indexOf(current) + 1, exercises.size, before + (shownSet ?: current.sets.lastIndex) + 1, exercises.sumOf { it.sets.size }),
                style = LionType.control.copy(fontWeight = FontWeight.Bold), color = ink
            )
            // Un tramo por ejercicio: al cambiarlos de orden, cada uno corre a su sitio nuevo
            LookaheadScope { Row(Modifier.fillMaxWidth().padding(top = LionSpace.x4).height(LionSpace.x6), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                exercises.forEach { exercise -> key(exercise.exerciseId) {
                    Row(Modifier.animateBounds(this@LookaheadScope).weight(exercise.sets.size.coerceAtLeast(1).toFloat()), horizontalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
                        exercise.sets.forEachIndexed { index, set ->
                            val isNow = exercise.exerciseId == current.exerciseId && index == shownSet
                            Box(Modifier.weight(1f).height(LionSpace.x6).clip(LionShapes.Pill).background(ink.copy(alpha = if (set.isCompleted) 1f else if (isNow) 0.7f else 0.26f)))
                        }
                    }
                } }
            } }
        }
        Box(Modifier.size(LionSize.Small).clip(CircleShape).background(LionTheme.colors.Cell), contentAlignment = Alignment.Center) { Icon(UiIcons.ArrowUp, null, tint = ink, modifier = Modifier.size(LionIcon.Medium)) }
    } }
}

/** Uno de los que siguen, o ya hecho: qué es, qué pide y su asa. */
@Composable
private fun NextRow(exercise: ActiveWorkoutExercise, name: String, color: Color, isNext: Boolean, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    PosterCard(modifier, PaddingValues(LionSpace.x8), onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BodyMedal(exercise.work, color, size = LionSize.Large)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(name, style = LionType.title, color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    when {
                        exercise.isCompleted -> stringResource(R.string.train_all_sets_done)
                        exercise.completedSets > 0 -> listOfNotNull(stringResource(R.string.train_sets_done, exercise.completedSets, exercise.sets.size), stringResource(R.string.train_in_superset).takeIf { exercise.supersetId != null }).joinToString(" · ")
                        exercise.supersetId != null -> stringResource(R.string.train_in_superset)
                        isNext -> stringResource(R.string.train_this_next)
                        else -> exercise.work.muscles.filterValues { it >= 1f }.keys.joinToString(", ") { it.label }
                    }, style = LionType.secondary, color = if (exercise.isCompleted) colors.PositiveText else colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            val plan = exercise.sets.firstOrNull { it.type != SetType.WARMUP }?.planText(exercise.measure).orEmpty()
            if (plan.isNotEmpty() && !exercise.isCompleted) Text("${exercise.sets.size} × ${plan.substringBefore(" × ")}", style = LionType.number, color = colors.TextPrimary, maxLines = 1)
            Icon(if (exercise.isCompleted) UiIcons.Check else UiIcons.Drag, null, tint = if (exercise.isCompleted) colors.PositiveText else colors.TextTertiary, modifier = Modifier.padding(horizontal = LionSpace.x8).size(LionIcon.Row))
        }
    }
}

/** La barra de abajo: los discos, dar por hecha la serie y descansar. Descansando, el reloj con lo que queda; tocarlo sigue ya. */
@Composable
private fun BoxScope.LiveBar(state: ActiveWorkoutState, current: ActiveWorkoutExercise, shownSet: Int?, color: Color, actions: ExerciseActions, workout: WorkoutActions) {
    val colors = LionTheme.colors
    val ink = colors.OnDark
    val haptics = rememberLionHaptics()
    val set = current.sets.getOrNull(shownSet ?: -1)?.takeIf { !it.isCompleted }
    Column(
        Modifier.align(Alignment.BottomCenter).padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + LionSpace.x10), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        Row(
            Modifier.shadow(LionTheme.tokens.sheet.shadow.dp, LionShapes.Pill, clip = false).frostControl(LionShapes.Pill, colors.CardBackground).padding(horizontal = LionSpace.x32, vertical = LionSpace.x8), Arrangement.spacedBy(LionSpace.x18),
            Alignment.CenterVertically
        ) {
            AnimatedContent(if (state.isRestTimerRunning) 0 else if (state.pendingSets == 0) 1 else 2, transitionSpec = { fadeIn() togetherWith fadeOut() using SizeTransform() }, contentAlignment = Alignment.Center, label = "liveBar") { mode ->
                Row(Modifier.heightIn(min = LionSize.Tile + LionSpace.x8), Arrangement.spacedBy(LionSpace.x18), Alignment.CenterVertically) {
                    when (mode) {
                        0 -> {
                            RestStep("−15", stringResource(R.string.train_rest_less_desc)) { workout.onAddRest(-15) }
                            val left = clockText(state.restTimeRemaining.toLong())
                            val skip = "${stringResource(R.string.train_rest)}, $left. ${stringResource(R.string.train_go_now)}"
                            Box(Modifier.pressable(workout.onSkipRest).clearAndSetSemantics { contentDescription = skip }) {
                                LionRing(if (state.restTimeTotal > 0) state.restTimeRemaining / state.restTimeTotal.toFloat() else 0f, size = LionSize.Tile + LionSpace.x12, color = color) { Text(left, style = LionType.stat, color = colors.TextPrimary, maxLines = 1) }
                            }
                            RestStep("+15", stringResource(R.string.train_rest_more_desc)) { workout.onAddRest(15) }
                        }
                        1 -> LionButton(stringResource(R.string.train_finish_workout), workout.onFinish, icon = UiIcons.Check, tone = colors.Cta)
                        else -> {
                            if (current.measure == Measure.WEIGHT && Module.Loading.isOn) LionIconButton(UiIcons.Plates, stringResource(R.string.train_plates), { actions.onPlates(shownSet ?: current.sets.lastIndex) }, size = LionSize.Thumb, background = colors.Cell)
                            LionIconButton(
                                UiIcons.Check, stringResource(R.string.train_complete_set), {
                                    val mark = set?.toLog(current.measure)
                                    if (mark == null || mark.isEmpty) haptics.reject() else actions.onToggleSet(shownSet!!, mark)
                                }, size = LionSize.Tile + LionSpace.x12, background = colors.Complete, tint = colors.OnComplete
                            )
                            LionIconButton(UiIcons.Timer, stringResource(R.string.train_start_rest), workout.onStartRest, size = LionSize.Thumb, background = colors.Cell)
                        }
                    }
                }
            }
        }
        val caption = when {
            state.isRestTimerRunning -> stringResource(R.string.train_tap_clock)
            set != null -> set.toLog(current.measure).takeIf { !it.isEmpty }?.let { stringResource(R.string.train_complete_mark, it.text()) }
            else -> null
        }
        // Lo que hará el botón, para quien lo ve; el lector ya lo oye en cada uno
        if (caption != null) Text(caption, Modifier.clearAndSetSemantics { }, ink, style = LionType.secondary.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun RestStep(text: String, description: String, onClick: () -> Unit) {
    Box(Modifier.pressable(onClick).size(LionSize.Thumb).clip(CircleShape).background(LionTheme.colors.Cell).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Text(text, Modifier.clearAndSetSemantics { }, LionTheme.colors.TextPrimary, style = LionType.number.copy(fontWeight = FontWeight.Bold))
    }
}
