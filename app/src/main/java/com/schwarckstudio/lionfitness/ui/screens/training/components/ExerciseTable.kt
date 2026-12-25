package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.repsLeft
import com.schwarckstudio.lionfitness.domain.logic.rpeWith
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMedal
import com.schwarckstudio.lionfitness.ui.components.kit.GroupPiece
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.setText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate

private val NumberColumn = 26.dp
private val FigureColumn = 66.dp

/** Un ejercicio con todas sus series en una tabla: lo de la última vez al lado de lo de hoy, y la que toca, lista para corregirla y marcarla. */
@Composable
fun ExerciseTable(exercise: ActiveWorkoutExercise, current: Int?, color: Color, asksEffort: Int?, actions: ExerciseActions, onRepsLeft: (index: Int, rpe: Float?) -> Unit, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    val hasPlates = Module.Loading.isOn
    PosterCard(modifier) {
        val shown = exercise.sets.getOrNull(current ?: -1)
        Row(Modifier.padding(bottom = LionSpace.x4)) {
            BodyMedal(exercise.work, color, size = LionSize.Tile * 1.5f, shape = LionShapes.Tile)
            Column(Modifier.weight(1f).padding(start = LionSpace.x12)) {
                Row {
                    Column(Modifier.weight(1f)) {
                        Text(exercise.exerciseName, Modifier.semantics { heading() }, colors.TextPrimary, style = LionType.section, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        val muscles = exercise.work.muscles.entries.sortedByDescending { it.value }.take(2).joinToString(", ") { it.key.label.lowercase() }.replaceFirstChar { it.uppercase() }
                        val asked = exercise.sets.firstOrNull { it.type != SetType.WARMUP }?.targetReps?.takeIf { exercise.measure.hasReps }?.let { stringResource(R.string.train_reps_asked, it) }
                        Text(listOfNotNull(muscles.ifEmpty { null }, asked).joinToString(", "), style = LionType.secondary, color = colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    ExerciseMenu(exercise, actions, onPoster = false)
                }
                LionButtonGroup(
                    listOfNotNull(
                        GroupPiece(actions.onHistory, icon = UiIcons.History, description = stringResource(R.string.train_history)),
                        GroupPiece({ actions.onPlates(current ?: exercise.sets.lastIndex) }, icon = UiIcons.Plates, description = stringResource(R.string.train_plates)).takeIf { hasPlates && exercise.measure == Measure.WEIGHT && exercise.sets.isNotEmpty() },
                        GroupPiece(actions.onNote, icon = UiIcons.Note, description = stringResource(if (exercise.note.isNullOrBlank()) R.string.train_note_add else R.string.train_note_edit), active = !exercise.note.isNullOrBlank()),
                        GroupPiece(actions.onReplace, icon = UiIcons.Turn, description = stringResource(R.string.train_replace))
                    ), Modifier.padding(top = LionSpace.x8), fill = true
                )
            }
        }
        if (!exercise.note.isNullOrBlank()) Text(exercise.note, Modifier.padding(LionSpace.x6), colors.TextSecondary, style = LionType.secondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
        TableHead(exercise)
        val load = exercise.rememberLoad()
        exercise.sets.forEachIndexed { index, set ->
            if (index == current) ActiveRow(set, index, exercise.measure, load, actions) else SetRow(set, exercise.measure, load) { actions.onSelectSet(set) }
            AnimatedVisibility(index == asksEffort && Module.Effort.isOn) {
                Column(Modifier.padding(vertical = LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    Text(stringResource(R.string.train_left_question), Modifier.padding(start = LionSpace.x6), colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold))
                    RepsLeft(repsLeft(set.rpe)) { left -> onRepsLeft(index, left?.let(::rpeWith)) }
                }
            }
        }
        LionButton(stringResource(R.string.train_add_set), actions.onAddSet, Modifier.fillMaxWidth().padding(top = LionSpace.x6), LionButtonStyle.Ghost, LionButtonSize.Small, UiIcons.Plus)
    }
}

/** Sale de mirar el nombre: con una vez por ejercicio basta. */
@Composable
internal fun ActiveWorkoutExercise.rememberLoad(): LoadRule = remember(exerciseId, loadRule) { load }

@Composable
private fun TableHead(exercise: ActiveWorkoutExercise) {
    val first = exercise.sets.firstOrNull() ?: return
    val style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold)
    val names = setFigures(first, exercise.measure, exercise.rememberLoad(), {}).map { it.label }
    // Es el rótulo de lo de abajo, y cada fila ya lo dice entero al lector
    Row(Modifier.fillMaxWidth().clearAndSetSemantics { }.padding(horizontal = LionSpace.x6, vertical = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(NumberColumn))
        val before = exercise.sets.any { it.previousReps != null || it.previousSeconds != null || it.previousMeters != null }
        Text(if (before) exercise.previousDay() else "", Modifier.weight(1f), LionTheme.colors.TextSecondary, style = style, maxLines = 1)
        names.forEach { Text(it, Modifier.width(FigureColumn), LionTheme.colors.TextSecondary, style = style, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        Box(Modifier.width(LionSpace.touch))
    }
}

/** «Lunes 14»: con el día, lo de la última vez se recuerda. */
@Composable
internal fun ActiveWorkoutExercise.previousDay(): String = previousAt?.toLocalDate()?.text("EEEEd", appLocale)?.replaceFirstChar { it.uppercase() } ?: stringResource(R.string.train_previous)

/** «C» si es de calentamiento; si no, su número. */
@Composable
private fun SetMark(set: ActiveWorkoutSet) {
    val isWarmup = set.type == SetType.WARMUP
    Text(
        if (isWarmup) stringResource(R.string.train_warmup_letter) else set.setNumber.toString(), Modifier.width(NumberColumn), if (set.type == SetType.NORMAL) LionTheme.colors.TextPrimary else set.type.color(),
        style = LionType.number.copy(fontWeight = FontWeight.Bold)
    )
}

@Composable
private fun previousText(set: ActiveWorkoutSet): String = setText(appLocale, set.previousWeight, set.previousReps?.toString(), set.previousSeconds, set.previousMeters)

/** Una serie hecha o que aún no toca. Tocarla la pone a punto para corregirla. */
@Composable
private fun SetRow(set: ActiveWorkoutSet, measure: Measure, load: LoadRule, onClick: () -> Unit) {
    val colors = LionTheme.colors
    val figures = setFigures(set, measure, load, {})
    val state = if (set.isCompleted) stringResource(R.string.train_set_completed) else null
    Row(
        Modifier.fillMaxWidth().pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).semantics(mergeDescendants = true) { if (state != null) contentDescription = state }
            .heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x6),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SetMark(set)
        Text(previousText(set), Modifier.weight(1f), colors.TextSecondary, style = LionType.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        figures.forEach {
            Text(it.text.ifEmpty { "–" }, Modifier.width(FigureColumn), if (set.isCompleted) colors.TextPrimary else colors.TextSecondary, style = LionType.number.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center, maxLines = 1)
        }
        Box(Modifier.width(LionSpace.touch), contentAlignment = Alignment.CenterEnd) { CheckCircle(set.isCompleted, isCurrent = false) }
    }
}

@Composable
private fun CheckCircle(isDone: Boolean, isCurrent: Boolean) {
    val colors = LionTheme.colors
    val fill by animateColorAsState(if (isDone) colors.SuccessFill else colors.SuccessFill.copy(alpha = 0f), label = "check")
    Box(
        Modifier.size(LionSize.Small).clip(CircleShape).background(fill).then(if (isDone) Modifier else Modifier.border(if (isCurrent) 3.dp else 2.dp, if (isCurrent) colors.SuccessFill else colors.Hairline, CircleShape)),
        contentAlignment = Alignment.Center
    ) { if (isDone) Icon(UiIcons.Check, null, tint = colors.OnDark, modifier = Modifier.size(LionIcon.Medium)) }
}

/** La serie que toca: sus dos cifras se escriben o se ajustan a pasos, y se marca. */
@Composable
private fun ActiveRow(set: ActiveWorkoutSet, index: Int, measure: Measure, load: LoadRule, actions: ExerciseActions) {
    val colors = LionTheme.colors
    val haptics = rememberLionHaptics()
    val focus = LocalFocusManager.current
    var missing by remember(set.id) { mutableStateOf(false) }
    val figures = setFigures(set, measure, load, { actions.onValuesChange(index, it) }, error = missing && set.toLog(measure).isEmpty)
    val texts = figures.map { it.text }
    val drafts = remember(set.id) { texts.map(::NumberDraft) }
    val name = stringResource(R.string.train_set, set.setNumber)
    Column(Modifier.fillMaxWidth().clip(LionShapes.Card).background(colors.Cell).padding(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SetMark(set)
            Text(previousText(set), Modifier.weight(1f), colors.TextSecondary, style = LionType.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            figures.forEachIndexed { at, figure -> CellInput(figure, drafts[at]) }
            Box(
                Modifier.size(LionSpace.touch).clip(CircleShape).toggleable(set.isCompleted, role = Role.Checkbox) {
                    val mark = set.toLog(measure)
                    if (!set.isCompleted && mark.isEmpty) {
                        missing = true
                        haptics.reject()
                    } else {
                        focus.clearFocus()
                        actions.onToggleSet(index, mark)
                    }
                }.semantics { contentDescription = name },
                contentAlignment = Alignment.CenterEnd
            ) { CheckCircle(set.isCompleted, isCurrent = true) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            figures.forEachIndexed { at, figure ->
                Step("−${figure.step}", figure.lessDescription, figure.less != null) { drafts[at].put(figure.put(-1)) }
                Step("+${figure.step}", figure.moreDescription, figure.more != null) { drafts[at].put(figure.put(1)) }
            }
        }
    }
}

@Composable
private fun CellInput(figure: SetFigure, draft: NumberDraft) {
    val colors = LionTheme.colors
    val ink = if (figure.error) colors.NegativeText else colors.TextPrimary
    val style = LionType.title.copy(color = ink, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
    NumberField(figure.text, draft, figure.label, { style }, figure.onType, Modifier.width(FigureColumn), figure.keyboard, figure.ime, figure.readOnly) { isEmpty, style, inner ->
        Box(
            Modifier.padding(horizontal = LionSpace.x2).fillMaxWidth().heightIn(min = LionSize.Large).clip(LionShapes.Pill).background(if (figure.error) colors.NegativeText.copy(alpha = LionVeil.Soft) else colors.TextPrimary.copy(alpha = LionVeil.Faint)),
            contentAlignment = Alignment.Center
        ) {
            if (isEmpty) Text("–", style = style, color = colors.TextTertiary)
            inner()
        }
    }
}

@Composable
private fun RowScope.Step(text: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    val haptics = rememberLionHaptics()
    Box(
        Modifier.weight(1f).pressable({ haptics.step(); onClick() }, enabled = enabled).heightIn(min = LionSize.Medium).clip(LionShapes.Pill).background(LionTheme.colors.TextPrimary.copy(alpha = LionVeil.Faint)).semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) { Text(text, Modifier.clearAndSetSemantics { }, LionTheme.colors.TextPrimary.copy(alpha = if (enabled) 1f else 0.3f), style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1) }
}
