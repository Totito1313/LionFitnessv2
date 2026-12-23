package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.workouts.NextLoadCard
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.planText

/** Lo que se puede hacer con un ejercicio del entrenamiento en curso. */
class ExerciseActions(
    val onExpand: () -> Unit,
    val onSelectSet: (ActiveWorkoutSet) -> Unit,
    val onValuesChange: (index: Int, SetInput) -> Unit,
    val onTypeChange: (index: Int, SetType) -> Unit,
    val onToggleSet: (index: Int, Mark) -> Unit,
    val onDeleteSet: (index: Int) -> Unit,
    val onAddSet: () -> Unit,
    val onEffort: (index: Int) -> Unit,
    val onHistory: () -> Unit,
    val onUseLoad: () -> Unit,
    val onForgetLoad: () -> Unit,
    val onPlates: () -> Unit,
    val onNote: () -> Unit,
    val onReplace: () -> Unit,
    /** Las tres que siguen son null cuando no tienen sentido: ya es el último, no hay con qué unirlo… */
    val onPostpone: (() -> Unit)?,
    val onLink: (() -> Unit)?,
    val onUnlink: (() -> Unit)?,
    val onRemove: () -> Unit
)

/**
 * Un ejercicio del entrenamiento. Solo el que toca está abierto; los demás quedan en una fila, así
 * que la pantalla muestra una cosa que hacer y no veinte casillas.
 */
@Composable
fun ExerciseBlock(
    exercise: ActiveWorkoutExercise,
    expanded: Boolean,
    selectedSetId: String?,
    actions: ExerciseActions,
    modifier: Modifier = Modifier
) {
    LionCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(tween(LionTheme.tokens.motion.medium, easing = LionEasing)),
        contentPadding = PaddingValues(LionSpace.x12),
        onClick = if (expanded) null else actions.onExpand
    ) {
        if (expanded) ExpandedExercise(exercise, selectedSetId, actions) else CollapsedExercise(exercise)
    }
}

@Composable
private fun CollapsedExercise(exercise: ActiveWorkoutExercise) {
    val colors = LionTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        ExerciseThumb(exercise.exerciseImageUrl, exercise.localMediaPath, exercise.target, work = exercise.work)
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
            Text(
                text = exercise.exerciseName,
                style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
                color = if (exercise.isCompleted) colors.TextSecondary else colors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val plan = exercise.sets.firstOrNull { it.type != SetType.WARMUP }?.planText(exercise.measure).orEmpty()
            Text(
                text = listOf(pluralStringResource(R.plurals.train_sets_count, exercise.sets.size, exercise.sets.size), plan)
                    .filter { it.isNotEmpty() }
                    .joinToString("  ·  "),
                style = LionType.secondary,
                color = colors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        when {
            exercise.isCompleted -> Box(Modifier.size(LionSize.Dot).background(LionTheme.colors.SuccessFill, CircleShape), contentAlignment = Alignment.Center) {
                Icon(UiIcons.Check, stringResource(R.string.train_all_sets_done), tint = LionTheme.colors.OnDark, modifier = Modifier.size(LionIcon.Small))
            }
            exercise.completedSets > 0 -> Text(
                text = "${exercise.completedSets}/${exercise.sets.size}",
                style = LionType.number,
                color = colors.PositiveText
            )
            else -> Icon(UiIcons.ChevronDown, null, tint = colors.TextTertiary, modifier = Modifier.size(LionIcon.Medium))
        }
        Spacer(Modifier.width(LionSpace.x6))
    }
}

@Composable
private fun ExpandedExercise(exercise: ActiveWorkoutExercise, selectedSetId: String?, actions: ExerciseActions) {
    val colors = LionTheme.colors
    val current = exercise.sets.indexOfFirst { it.id == selectedSetId }.takeIf { it >= 0 } ?: exercise.nextSetIndex

    Row(verticalAlignment = Alignment.CenterVertically) {
        ExerciseThumb(exercise.exerciseImageUrl, exercise.localMediaPath, exercise.target, size = LionSize.Tile, work = exercise.work)
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
            Text(
                text = exercise.exerciseName,
                style = LionType.title,
                color = colors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when {
                    exercise.isCompleted -> stringResource(R.string.train_all_sets_done)
                    current != null -> stringResource(R.string.train_set_of, current + 1, exercise.sets.size)
                    else -> ""
                },
                style = LionType.secondary,
                color = if (exercise.isCompleted) colors.PositiveText else colors.TextSecondary
            )
        }
        ExerciseMenu(exercise, actions)
    }
    if (!exercise.note.isNullOrBlank()) {
        Spacer(Modifier.height(LionSpace.x10))
        LionCell(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x12, vertical = LionSpace.x10), onClick = actions.onNote) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Icon(UiIcons.Note, null, tint = colors.TextSecondary, modifier = Modifier.padding(top = 1.dp).size(LionIcon.Small))
                Text(exercise.note, style = LionType.secondary, color = colors.TextSecondary)
            }
        }
    }
    if (exercise.nextLoad != null && exercise.completedSets == 0) {
        Spacer(Modifier.height(LionSpace.x10))
        NextLoadCard(exercise.nextLoad, onUse = actions.onUseLoad, onDismiss = actions.onForgetLoad)
    }
    Spacer(Modifier.height(LionSpace.x10))
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        exercise.sets.forEachIndexed { index, set ->
            if (index == current) {
                SetPanel(
                    set = set,
                    measure = exercise.measure,
                    canDelete = exercise.sets.size > 1,
                    onValuesChange = { actions.onValuesChange(index, it) },
                    onTypeChange = { actions.onTypeChange(index, it) },
                    onToggleCompleted = { actions.onToggleSet(index, it) },
                    onDelete = { actions.onDeleteSet(index) },
                    onEffortClick = { actions.onEffort(index) }
                )
            } else {
                SetRow(set, exercise.measure, onClick = { actions.onSelectSet(set) }, onUncheck = { actions.onToggleSet(index, set.toLog(exercise.measure)) })
            }
        }
    }
    Spacer(Modifier.height(LionSpace.x4))
    LionButton(
        text = stringResource(R.string.train_add_set),
        onClick = actions.onAddSet,
        style = LionButtonStyle.Ghost,
        size = LionButtonSize.Medium,
        icon = UiIcons.Plus,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ExerciseMenu(exercise: ActiveWorkoutExercise, actions: ExerciseActions) {
    var open by remember { mutableStateOf(false) }
    val choose = { action: () -> Unit -> open = false; action() }
    Box {
        LionIconButton(UiIcons.More, stringResource(R.string.train_menu, exercise.exerciseName), { open = true }, size = LionSize.Medium)
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            LionDropdownMenuItem(stringResource(R.string.train_history), { choose(actions.onHistory) }, icon = UiIcons.History)
            if (exercise.measure == Measure.WEIGHT) LionDropdownMenuItem(stringResource(R.string.train_plates), { choose(actions.onPlates) }, icon = UiIcons.Plates)
            LionDropdownMenuItem(
                stringResource(if (exercise.note.isNullOrBlank()) R.string.train_note_add else R.string.train_note_edit),
                { choose(actions.onNote) },
                icon = UiIcons.Note
            )
            LionDropdownMenuItem(stringResource(R.string.train_replace), { choose(actions.onReplace) }, icon = UiIcons.Repeat)
            actions.onLink?.let { LionDropdownMenuItem(stringResource(R.string.train_superset_link), { choose(it) }, icon = UiIcons.Layers) }
            actions.onUnlink?.let { LionDropdownMenuItem(stringResource(R.string.train_superset_unlink), { choose(it) }, icon = UiIcons.Undo) }
            actions.onPostpone?.let { LionDropdownMenuItem(stringResource(R.string.train_later), { choose(it) }, icon = UiIcons.Skip) }
            LionDropdownMenuItem(
                stringResource(R.string.train_remove_exercise),
                { choose(actions.onRemove) },
                icon = UiIcons.Trash,
                textColor = LionTheme.colors.NegativeText,
                iconColor = LionTheme.colors.NegativeText
            )
        }
    }
}
