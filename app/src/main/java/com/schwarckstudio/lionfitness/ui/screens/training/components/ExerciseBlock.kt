package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.routines.supersetItem
import com.schwarckstudio.lionfitness.ui.components.workouts.why
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterButton
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.planText

/** Lo que se puede hacer con un ejercicio del entrenamiento en curso. */
class ExerciseActions(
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
    val onPlates: (weight: Double) -> Unit,
    val onNote: () -> Unit,
    val onReplace: () -> Unit,
    /** Las tres que siguen son null cuando no tienen sentido: ya es el último, no hay con qué unirlo… */
    val onPostpone: (() -> Unit)?,
    val onLink: (() -> Unit)?,
    val onUnlink: (() -> Unit)?,
    val onRemove: () -> Unit
)

/** Un ejercicio del entrenamiento en la lista de todos: lo que lleva hecho y lo que pide. [isOpen] es el que se está haciendo. */
@Composable
fun ExerciseRow(exercise: ActiveWorkoutExercise, color: Color, isOpen: Boolean, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    LionCell(
        modifier.fillMaxWidth(), shape = LionShapes.RowPill, color = if (isOpen) color.copy(alpha = 0.22f) else colors.Cell, contentPadding = PaddingValues(LionSpace.x10), onClick = onOpen
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseMark(exercise.exerciseName, exercise.work, color)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(exercise.exerciseName, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val plan = exercise.sets.firstOrNull { it.type != SetType.WARMUP }?.planText(exercise.measure).orEmpty()
                Text(
                    listOf(pluralStringResource(R.plurals.train_sets_count, exercise.sets.size, exercise.sets.size), plan).filter { it.isNotEmpty() }.joinToString("  ·  "),
                    style = LionType.secondary, color = colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            when {
                exercise.isCompleted -> Box(Modifier.size(LionSize.Dot).background(colors.SuccessFill, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(UiIcons.Check, stringResource(R.string.train_all_sets_done), tint = colors.OnDark, modifier = Modifier.size(LionIcon.Small))
                }
                exercise.completedSets > 0 -> Text("${exercise.completedSets}/${exercise.sets.size}", style = LionType.number, color = colors.PositiveText)
            }
            Spacer(Modifier.width(LionSpace.x6))
        }
    }
}

/** Todos los ejercicios de hoy, para saltar a otro o sumar uno. */
@Composable
fun ExercisesSheet(exercises: List<ActiveWorkoutExercise>, openId: String?, color: Color, onOpen: (ActiveWorkoutExercise) -> Unit, onAdd: () -> Unit, onDismiss: () -> Unit) {
    val done = exercises.sumOf { it.completedSets }
    LionSheet(onDismiss, title = stringResource(R.string.train_exercises), subtitle = stringResource(R.string.train_sets_done, done, exercises.sumOf { it.sets.size })) {
        val supersets = exercises.map { it.supersetId }
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            exercises.forEachIndexed { index, it ->
                ExerciseRow(it, color, it.exerciseId == openId, { onOpen(it) }, Modifier.supersetItem(supersets, index, spacing = 8.dp))
            }
            LionButton(stringResource(R.string.train_add_exercise), onAdd, Modifier.fillMaxWidth(), LionButtonStyle.Outline, icon = UiIcons.Plus)
        }
    }
}

/** Qué peso probar hoy, en una línea y por qué. Se usa o se quita. */
@Composable
fun TryLoad(load: NextLoad, onUse: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Icon(UiIcons.Flame, null, tint = LionTheme.colors.GoldText, modifier = Modifier.size(LionIcon.Row))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.load_try, load.kilos.localText(2), load.reps), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            Text(load.why(), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        val description = stringResource(R.string.load_use)
        LionButton(stringResource(R.string.train_use), onUse, Modifier.semantics { contentDescription = description }, LionButtonStyle.Secondary, LionButtonSize.Small)
        LionIconButton(UiIcons.Close, stringResource(R.string.load_dismiss), onDismiss, size = LionSize.Small)
    }
}

/** Las opciones del ejercicio, desde el cartel. */
@Composable
fun ExerciseMenu(exercise: ActiveWorkoutExercise, actions: ExerciseActions, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val choose = { action: () -> Unit -> open = false; action() }
    Box(modifier) {
        PosterButton(UiIcons.More, stringResource(R.string.train_menu, exercise.exerciseName), { open = true }, size = LionSize.Medium)
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            LionDropdownMenuItem(stringResource(R.string.train_history), { choose(actions.onHistory) }, icon = UiIcons.History)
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
