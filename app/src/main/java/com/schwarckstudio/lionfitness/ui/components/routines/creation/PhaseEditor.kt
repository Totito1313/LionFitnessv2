package com.schwarckstudio.lionfitness.ui.components.routines.creation

import com.schwarckstudio.lionfitness.ui.components.kit.solid
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.PlanWeek
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.GroupPiece
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.screens.muscles.weekOf
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseFocus
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.ProgramPhase
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.WeeklyOption
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.LocalDate
import sh.calvin.reorderable.ReorderableColumn
import sh.calvin.reorderable.ReorderableItem

/** Lo que se puede hacer con las semanas de una fase. */
class PhaseActions(
    val onChange: (ProgramPhase) -> Unit, val onAddWeek: () -> Unit, val onPickWeek: (index: Int) -> Unit, val onRemoveWeek: (index: Int) -> Unit, val onMoveWeek: (from: Int, to: Int) -> Unit, val onDuplicate: () -> Unit, val onDelete: (() -> Unit)?
)

/**
 * Una fase de un programa: cómo se llama, qué se busca y qué plan toca cada semana. Las semanas se arrastran por su asa. [firstWeek] es
 * el número de la primera, [monday] el día en el que cae si se sabe, y [weekOf] las rutinas de cada plan.
 */
@Composable
fun PhaseEditor(number: Int, firstWeek: Int, phase: ProgramPhase, monday: LocalDate?, weekOf: (planId: String) -> PlanWeek?, actions: PhaseActions, modifier: Modifier = Modifier) {
    var pickingFocus by rememberSaveable { mutableStateOf(false) }
    var writing by rememberSaveable { mutableStateOf(false) }
    val haptics = rememberLionHaptics()
    val colors = LionTheme.colors
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        Row(Modifier.padding(start = LionSpace.x4, bottom = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                val hint = if (phase.name.isBlank()) phase.focus.label else ""
                val style = LionType.headline.copy(color = colors.TextPrimary)
                val label = stringResource(R.string.editor_phase_name_hint)
                BasicTextField(
                    phase.name, { actions.onChange(phase.copy(name = it)) }, Modifier.fillMaxWidth().semantics { contentDescription = label }, textStyle = style, singleLine = true, cursorBrush = SolidColor(colors.AccentText),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    decorationBox = { inner -> Box { if (hint.isNotEmpty()) Text(hint, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis); inner() } }
                )
                Text(phase.focus.note, style = LionType.secondary, color = colors.TextSecondary)
            }
            PhaseMenu(number, { pickingFocus = true }, { writing = true }, actions.onDuplicate, actions.onDelete)
        }
        if (phase.weeks.isEmpty()) Text(stringResource(R.string.editor_phase_no_weeks), Modifier.padding(horizontal = LionSpace.x4, vertical = LionSpace.x8), colors.TextSecondary, style = LionType.body)
        ReorderableColumn(phase.weeks.withIndex().toList(), onSettle = actions.onMoveWeek, onMove = { haptics.tick() }) { index, (_, week), isDragging ->
            key(index, week.id) {
                ReorderableItem {
                    val lift by animateFloatAsState(if (isDragging) 1.03f else 1f, label = "weekLift")
                    WeekLine(
                        firstWeek + index, week, monday?.plusWeeks(index.toLong()), weekOf(week.id), { actions.onPickWeek(index) }, { actions.onRemoveWeek(index) }, Modifier.draggableHandle(onDragStarted = { haptics.tap() }),
                        Modifier.graphicsLayer { scaleX = lift; scaleY = lift }
                    )
                }
            }
        }
        LionButtonGroup(
            listOf(
                GroupPiece(actions.onAddWeek, stringResource(R.string.program_week), UiIcons.Plus),
                GroupPiece({ phase.weeks.lastOrNull()?.let { actions.onChange(phase.copy(weeks = phase.weeks + it)) } }, stringResource(R.string.program_repeat_last), UiIcons.Copy, enabled = phase.weeks.isNotEmpty())
            ), Modifier.padding(top = LionSpace.x4), fill = true
        )
    }
    if (pickingFocus) FocusSheet(phase.focus, onPick = { actions.onChange(phase.copy(focus = it)); pickingFocus = false }, onDismiss = { pickingFocus = false })
    if (writing) LionSheet({ writing = false }, title = stringResource(R.string.editor_phase_extras)) { PhaseExtrasEditor(phase, actions.onChange) }
}

/** Una semana: qué número es, qué plan lleva, en qué fechas cae y qué rutinas tiene. Tocarla deja cambiarlo o quitarla. */
@Composable
private fun WeekLine(number: Int, plan: WeeklyOption, monday: LocalDate?, week: PlanWeek?, onChange: () -> Unit, onRemove: () -> Unit, handle: Modifier, modifier: Modifier) {
    var open by remember { mutableStateOf(false) }
    val colors = LionTheme.colors
    Box(modifier) {
        Row(Modifier.fillMaxWidth().pressable({ open = true }, scaleDown = LionTheme.tokens.motion.pressWide).solid(colors.CardBackground, LionShapes.Pill).heightIn(min = WeekHeight).padding(horizontal = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(LionSize.Medium).clip(CircleShape).background(colors.Cell), contentAlignment = Alignment.Center) { Text(number.toString(), style = LionType.stat, color = colors.TextPrimary) }
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x10)) {
                Text(plan.name, style = LionType.title, color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(monday?.let { stringResource(R.string.program_dates, it.text("dMMM", appLocale), it.plusDays(6).text("dMMM", appLocale)) } ?: plan.summary, style = LionType.secondary, color = colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) { week?.days.orEmpty().filterNotNull().distinctBy { it.id }.take(MostMedals).forEach { RoutineMedal(it, size = MedalSize) } }
            Box(handle.size(LionSize.Medium), contentAlignment = Alignment.Center) { Icon(UiIcons.Drag, stringResource(R.string.plan_reorder), tint = colors.TextSecondary, modifier = Modifier.size(LionIcon.Row)) }
        }
        LionDropDownMenu(open, { open = false }) {
            LionDropdownMenuItem(stringResource(R.string.program_change_plan), { open = false; onChange() }, icon = UiIcons.Turn)
            LionDropdownMenuItem(stringResource(R.string.program_remove_week), { open = false; onRemove() }, icon = UiIcons.Trash, textColor = colors.NegativeText, iconColor = colors.NegativeText)
        }
    }
}

private val WeekHeight = 58.dp
private val MedalSize = 26.dp
private const val MostMedals = 4

@Composable
private fun PhaseMenu(number: Int, onFocus: () -> Unit, onExtras: () -> Unit, onDuplicate: () -> Unit, onDelete: (() -> Unit)?) {
    var open by remember { mutableStateOf(false) }
    val choose = { action: () -> Unit -> open = false; action() }
    Box {
        LionIconButton(UiIcons.Menu, stringResource(R.string.program_phase_options, number), { open = true }, size = LionSize.Large)
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            LionDropdownMenuItem(stringResource(R.string.create_program_phase_focus), { choose(onFocus) }, icon = UiIcons.Target)
            LionDropdownMenuItem(stringResource(R.string.editor_phase_extras), { choose(onExtras) }, icon = UiIcons.Note)
            LionDropdownMenuItem(stringResource(R.string.editor_phase_duplicate), { choose(onDuplicate) }, icon = UiIcons.Copy)
            if (onDelete != null) LionDropdownMenuItem(stringResource(R.string.editor_phase_delete), { choose(onDelete) }, icon = UiIcons.Trash, textColor = LionTheme.colors.NegativeText, iconColor = LionTheme.colors.NegativeText)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusSheet(current: PhaseFocus, onPick: (PhaseFocus) -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismissRequest = onDismiss, title = stringResource(R.string.create_program_phase_focus)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            PhaseFocus.entries.forEach { LionChip(it.label, selected = it == current, onClick = { onPick(it) }) }
        }
    }
}

@Composable
private fun PhaseExtrasEditor(phase: ProgramPhase, onChange: (ProgramPhase) -> Unit) {
    var editing by remember { mutableStateOf<Int?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        LionTextField(
            value = phase.description,
            onValueChange = { onChange(phase.copy(description = it)) },
            label = stringResource(R.string.editor_phase_notes),
            placeholder = stringResource(R.string.editor_phase_notes_hint),
            singleLine = false,
            minLines = 3
        )
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            LionTextField(
                value = phase.calories?.toString() ?: "",
                onValueChange = { text -> onChange(phase.copy(calories = text.filter { it.isDigit() }.take(5).toIntOrNull())) },
                label = stringResource(R.string.editor_phase_calories),
                placeholder = "2500",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            LionTextField(
                value = phase.dietType,
                onValueChange = { onChange(phase.copy(dietType = it)) },
                label = stringResource(R.string.detail_diet),
                placeholder = stringResource(R.string.editor_phase_diet_hint),
                modifier = Modifier.weight(1f)
            )
        }
        Eyebrow(stringResource(R.string.editor_supplements), Modifier.padding(start = LionSpace.x4, top = LionSpace.x6))
        phase.supplements.forEachIndexed { index, supplement ->
            Column(
                Modifier.pressable({ editing = index }, scaleDown = LionTheme.tokens.motion.pressWide).fillMaxWidth().heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x6),
                verticalArrangement = Arrangement.Center
            ) {
                Text(supplement.name, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
                Text(
                    listOf(supplement.dose, supplement.timing).filter { it.isNotBlank() }.joinToString("  ·  "),
                    style = LionType.secondary, color = LionTheme.colors.TextSecondary
                )
            }
        }
        LionButton(
            stringResource(R.string.editor_add_supplement), { editing = phase.supplements.size },
            style = LionButtonStyle.Ghost, size = LionButtonSize.Medium, icon = UiIcons.Plus
        )
    }
    editing?.let { index ->
        val existing = phase.supplements.getOrNull(index)
        SupplementSheet(
            initial = existing,
            onSave = { new ->
                onChange(phase.copy(supplements = if (existing == null) phase.supplements + new else phase.supplements.mapIndexed { i, old -> if (i == index) new else old }))
                editing = null
            },
            onDelete = { onChange(phase.copy(supplements = phase.supplements.filterIndexed { i, _ -> i != index })); editing = null },
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun SupplementSheet(initial: PhaseSupplement?, onSave: (PhaseSupplement) -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    var draft by remember { mutableStateOf(initial ?: PhaseSupplement("")) }
    LionSheet(onDismissRequest = onDismiss, title = stringResource(R.string.editor_supplement)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            LionTextField(draft.name, { draft = draft.copy(name = it) }, label = stringResource(R.string.editor_supplement_name), placeholder = "Creatina")
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                LionTextField(
                    draft.dose, { draft = draft.copy(dose = it) }, Modifier.weight(1f),
                    label = stringResource(R.string.editor_supplement_dose), placeholder = "5 g"
                )
                LionTextField(
                    draft.timing, { draft = draft.copy(timing = it) }, Modifier.weight(1f),
                    label = stringResource(R.string.editor_supplement_when), placeholder = stringResource(R.string.editor_supplement_when_hint)
                )
            }
            LionButton(
                stringResource(R.string.common_save), { onSave(draft.copy(name = draft.name.trim())) },
                enabled = draft.name.isNotBlank(), modifier = Modifier.fillMaxWidth().padding(top = LionSpace.x6)
            )
            if (initial != null) {
                LionButton(stringResource(R.string.common_delete), onDelete, style = LionButtonStyle.Danger, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
