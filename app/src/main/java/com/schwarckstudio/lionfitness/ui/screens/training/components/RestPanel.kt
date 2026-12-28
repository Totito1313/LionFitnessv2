package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.logic.LoadChange
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.REPS_LEFT
import com.schwarckstudio.lionfitness.domain.logic.extraRest
import com.schwarckstudio.lionfitness.domain.logic.lastDone
import com.schwarckstudio.lionfitness.domain.logic.loadChange
import com.schwarckstudio.lionfitness.domain.logic.repsLeft
import com.schwarckstudio.lionfitness.domain.logic.rpeWith
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.planText
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.weighed

/** Con menos alto que esto, el reloj se encoge y lo que solo acompaña se quita: sumar y restar tiempo tiene que caber siempre. */
private val RoomForAll = 320.dp

/** El descanso, en grande: cuánto queda. El cuerpo de detrás se llena mientras tanto. */
@Composable
fun RestClock(secondsLeft: Int, onAddSeconds: (Int) -> Unit, modifier: Modifier = Modifier) {
    val ink = LionTheme.colors.OnDark
    val bold = LionType.title.copy(fontWeight = FontWeight.Bold)
    val clock = clockText(secondsLeft.toLong())
    BoxWithConstraints(modifier.padding(horizontal = LionSpace.x20)) {
        val isTight = maxHeight < RoomForAll * LocalDensity.current.fontScale
        Column {
            if (!isTight) Text(stringResource(R.string.train_rest_title), Modifier.semantics { heading() }, ink, style = bold)
            Text(clock, style = if (isTight || clock.length > 4) LionType.celebration else LionType.clock, color = ink, maxLines = 1)
            if (!isTight) Text(stringResource(R.string.train_rest_fills), Modifier.fillMaxWidth(0.6f), ink, style = LionType.body.copy(fontWeight = FontWeight.Bold))
            Row(Modifier.padding(top = if (isTight) LionSpace.x4 else LionSpace.x18), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                PosterPill({ onAddSeconds(-15) }, description = stringResource(R.string.train_rest_less_desc)) { Text(stringResource(R.string.train_rest_less), Modifier.clearAndSetSemantics { }, it, style = bold) }
                PosterPill({ onAddSeconds(15) }, description = stringResource(R.string.train_rest_more_desc)) { Text(stringResource(R.string.train_rest_more), Modifier.clearAndSetSemantics { }, it, style = bold) }
            }
        }
    }
}

/** Mientras se descansa: cuánto costó la que se acaba de hacer, qué viene y seguir sin esperar. */
@Composable
fun RestPanel(state: ActiveWorkoutState, color: Color, adapts: Boolean, onEffort: (exerciseId: String, setIndex: Int, rpe: Float?) -> Unit, onSeeSets: () -> Unit, onSkip: () -> Unit) {
    val last = state.lastDone
    val next = remember(state.exercises, state.openId) { state.next }
    Column {
        // En lo que se hace por tiempo o distancia no hay repeticiones que dejar
        if (last != null && last.exercise.measure.hasReps && Module.Effort.isOn) {
            val rpe = last.exercise.sets[last.index].rpe
            Text(stringResource(R.string.train_left_question), Modifier.padding(start = LionSpace.x4, bottom = LionSpace.x10), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Bold))
            RepsLeft(repsLeft(rpe)) { left -> onEffort(last.exercise.exerciseId, last.index, left?.let(::rpeWith)) }
            val extra = extraRest(rpe).takeIf { adapts && last.exercise.sets[last.index].type != SetType.WARMUP } ?: 0
            AnimatedVisibility(extra != 0) {
                Text(stringResource(if (extra > 0) R.string.rest_more_why else R.string.rest_less_why), Modifier.padding(start = LionSpace.x4, top = LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.secondary)
            }
            Spacer(Modifier.height(LionSpace.x14))
        }
        if (next != null) {
            val change = loadChange(last, next)
            val same = last?.exercise?.exerciseId == next.exercise.exerciseId
            val plan = next.set.planText(next.exercise.measure)
            val number = stringResource(R.string.train_set, next.set.setNumber)
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExerciseMark(next.exercise.exerciseName, next.exercise.work, color, size = LionSize.Thumb)
                Column(Modifier.weight(1f).padding(start = LionSpace.x12)) {
                    Text(
                        if (same) listOf(number, plan).filter { it.isNotEmpty() }.joinToString(", ") else next.exercise.exerciseName, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        when (change) {
                            LoadChange.Keep -> stringResource(R.string.train_keep_load)
                            is LoadChange.To -> stringResource(R.string.train_change_load, change.kilos.weighed(2), change.by.signedWeight(2))
                            null -> if (same) next.exercise.exerciseName else listOf(number, plan).filter { it.isNotEmpty() }.joinToString(", ")
                        },
                        style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(LionSpace.x14))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            val height = LionTheme.tokens.button.complete.dp
            LionIconButton(UiIcons.Layers, stringResource(R.string.train_see_sets), onSeeSets, size = height, background = LionTheme.colors.Cell)
            LionButton(stringResource(R.string.train_go_now), onSkip, Modifier.weight(1f).height(height), tone = LionTheme.colors.Cta)
        }
    }
}

/** «0 1 2 3 4+»: las que quedaban. Tocar la elegida la quita. */
@Composable
fun RepsLeft(chosen: Int?, onChoose: (Int?) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        REPS_LEFT.forEach { left ->
            val isChosen = left == chosen
            val fill by animateColorAsState(if (isChosen) LionTheme.colors.TextPrimary else LionTheme.colors.Cell, label = "left")
            val text = if (left == REPS_LEFT.last) "$left+" else "$left"
            Box(
                Modifier.weight(1f).pressable({ onChoose(left.takeIf { !isChosen }) }, role = Role.RadioButton).height(LionSpace.touch).clip(LionShapes.Pill).background(fill).semantics { selected = isChosen },
                contentAlignment = Alignment.Center
            ) { Text(text, style = LionType.number.copy(fontWeight = FontWeight.Bold), color = if (isChosen) LionTheme.colors.CardBackground else LionTheme.colors.TextPrimary) }
        }
    }
}

/** Todas las series hechas: solo queda terminar, o sumar algo. */
@Composable
fun DonePanel(completedSets: Int, onFinish: () -> Unit, onAdd: () -> Unit, onSeeSets: () -> Unit) {
    Column {
        Text(pluralStringResource(R.plurals.train_done_message, completedSets, completedSets), Modifier.padding(start = LionSpace.x4, bottom = LionSpace.x14), LionTheme.colors.TextPrimary, style = LionType.title)
        LionButton(stringResource(R.string.train_finish_workout), onFinish, Modifier.fillMaxWidth().height(LionTheme.tokens.button.complete.dp), icon = UiIcons.Check, tone = LionTheme.colors.Cta)
        Row(Modifier.padding(top = LionSpace.x8), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            LionButton(stringResource(R.string.train_add_another), onAdd, Modifier.weight(1f), LionButtonStyle.Secondary, icon = UiIcons.Plus)
            LionButton(stringResource(R.string.train_see_sets), onSeeSets, Modifier.weight(1f), LionButtonStyle.Secondary, icon = UiIcons.Layers)
        }
    }
}
