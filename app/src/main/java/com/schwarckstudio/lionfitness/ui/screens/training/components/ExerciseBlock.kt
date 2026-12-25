package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.WarmupStep
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterButton
import com.schwarckstudio.lionfitness.ui.components.workouts.why
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.weighed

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
    /** Las series de calentamiento que le irían bien y ponerlas; vacío si no hacen falta. */
    val warmup: List<WarmupStep>,
    val onWarmup: () -> Unit,
    /** Los discos de la serie que se diga. */
    val onPlates: (index: Int) -> Unit,
    val onNote: () -> Unit,
    val onReplace: () -> Unit,
    /** Las tres que siguen son null cuando no tienen sentido: ya es el último, no hay con qué unirlo… */
    val onPostpone: (() -> Unit)?,
    val onLink: (() -> Unit)?,
    val onUnlink: (() -> Unit)?,
    /** Hacerlo con el reloj. Null si ya se empezó de la otra manera. */
    val onTiming: (() -> Unit)?,
    val onRemove: () -> Unit
)

/** Qué peso probar hoy, en una línea y por qué. Se usa o se quita; si ya es lo que está puesto, [onUse] es null y solo se dice. */
@Composable
fun TryLoad(load: NextLoad, onUse: (() -> Unit)?, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Icon(UiIcons.Flame, null, tint = LionTheme.colors.GoldText, modifier = Modifier.size(LionIcon.Row))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.load_try, load.kilos.weighed(2), load.reps), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            Text(load.why(), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        val description = stringResource(R.string.load_use)
        if (onUse != null) LionButton(stringResource(R.string.train_use), onUse, Modifier.semantics { contentDescription = description }, LionButtonStyle.Secondary, LionButtonSize.Small)
        LionIconButton(UiIcons.Close, stringResource(R.string.load_dismiss), onDismiss, size = LionSize.Small)
    }
}

/** Con qué calentar, ya calculado para el peso de hoy. Se pone o se quita. */
@Composable
fun TryWarmup(steps: List<WarmupStep>, onAdd: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Icon(UiIcons.Barbell, null, tint = LionTheme.colors.WarningText, modifier = Modifier.size(LionIcon.Row))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.warmup_try), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            Text(steps.map { "${it.kilos.localWeight(2)} × ${it.reps}" }.joinToString(", "), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        val description = stringResource(R.string.warmup_add)
        LionButton(stringResource(R.string.warmup_put), onAdd, Modifier.semantics { contentDescription = description }, LionButtonStyle.Secondary, LionButtonSize.Small)
        LionIconButton(UiIcons.Close, stringResource(R.string.warmup_dismiss), onDismiss, size = LionSize.Small)
    }
}

/** Las opciones del ejercicio, desde el cartel o, sin [onPoster], desde su tarjeta. */
@Composable
fun ExerciseMenu(exercise: ActiveWorkoutExercise, actions: ExerciseActions, modifier: Modifier = Modifier, onPoster: Boolean = true) {
    var open by remember { mutableStateOf(false) }
    val choose = { action: () -> Unit -> open = false; action() }
    Box(modifier) {
        val label = stringResource(R.string.train_menu, exercise.exerciseName)
        if (onPoster) PosterButton(UiIcons.More, label, { open = true }, size = LionSize.Medium) else LionIconButton(UiIcons.More, label, { open = true }, size = LionSize.Medium)
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            LionDropdownMenuItem(stringResource(R.string.train_history), { choose(actions.onHistory) }, icon = UiIcons.History)
            LionDropdownMenuItem(
                stringResource(if (exercise.note.isNullOrBlank()) R.string.train_note_add else R.string.train_note_edit),
                { choose(actions.onNote) },
                icon = UiIcons.Note
            )
            LionDropdownMenuItem(stringResource(R.string.train_replace), { choose(actions.onReplace) }, icon = UiIcons.Repeat)
            if (actions.warmup.isNotEmpty()) LionDropdownMenuItem(stringResource(R.string.warmup_add), { choose(actions.onWarmup) }, icon = UiIcons.Flame)
            actions.onTiming?.let { LionDropdownMenuItem(stringResource(R.string.interval_title), { choose(it) }, icon = UiIcons.Timer) }
            actions.onLink?.let { LionDropdownMenuItem(stringResource(R.string.train_superset_link), { choose(it) }, icon = UiIcons.Link) }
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
