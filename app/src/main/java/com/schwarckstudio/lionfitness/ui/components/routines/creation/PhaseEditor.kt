package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPickerField
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseFocus
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.ProgramPhase
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Una fase de un programa: qué se busca, qué plan toca cada semana y, plegado, notas y nutrición. */
@Composable
fun PhaseEditor(
    number: Int,
    firstWeek: Int,
    phase: ProgramPhase,
    onChange: (ProgramPhase) -> Unit,
    onAddWeek: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    var pickingFocus by rememberSaveable { mutableStateOf(false) }
    var showExtras by rememberSaveable { mutableStateOf(false) }

    LionCard(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.editor_phase, number),
                style = LionType.section, color = LionTheme.colors.TextPrimary, modifier = Modifier.weight(1f)
            )
            PhaseMenu(onDuplicate, onDelete)
        }
        LionTextField(
            value = phase.name,
            onValueChange = { onChange(phase.copy(name = it)) },
            placeholder = stringResource(R.string.editor_phase_name_hint),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
        )
        LionPickerField(
            label = stringResource(R.string.create_program_phase_focus),
            value = phase.focus.label,
            placeholder = "",
            onClick = { pickingFocus = true }
        )
        Eyebrow(stringResource(R.string.create_program_weeks), Modifier.padding(start = LionSpace.x4, top = LionSpace.x6))
        if (phase.weeks.isEmpty()) {
            Text(
                stringResource(R.string.editor_phase_no_weeks),
                style = LionType.body, color = LionTheme.colors.TextSecondary, modifier = Modifier.padding(horizontal = LionSpace.x6)
            )
        }
        phase.weeks.forEachIndexed { index, week ->
            Row(Modifier.fillMaxWidth().heightIn(min = LionSpace.touch).padding(start = LionSpace.x6), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        week.name, style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
                        color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        stringResource(R.string.program_week_single, firstWeek + index) + "  ·  " + week.summary,
                        style = LionType.secondary, color = LionTheme.colors.TextSecondary
                    )
                }
                LionIconButton(
                    icon = UiIcons.Close,
                    contentDescription = stringResource(R.string.editor_remove_item, week.name),
                    onClick = { onChange(phase.copy(weeks = phase.weeks.filterIndexed { i, _ -> i != index })) },
                    size = LionSize.Medium,
                    background = Color.Transparent,
                    tint = LionTheme.colors.TextTertiary
                )
            }
        }
        LionButton(
            stringResource(R.string.editor_add_week), onAddWeek,
            style = LionButtonStyle.Secondary, size = LionButtonSize.Medium, icon = UiIcons.Plus, modifier = Modifier.fillMaxWidth()
        )
        Row(
            Modifier.pressable({ showExtras = !showExtras }, scaleDown = LionTheme.tokens.motion.pressWide).fillMaxWidth().heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x6),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.editor_phase_extras), style = LionType.body, color = LionTheme.colors.TextSecondary, modifier = Modifier.weight(1f))
            androidx.compose.material3.Icon(
                UiIcons.ChevronDown, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.rotate(if (showExtras) 180f else 0f)
            )
        }
        AnimatedVisibility(showExtras) { PhaseExtrasEditor(phase, onChange) }
    }

    if (pickingFocus) {
        FocusSheet(phase.focus, onPick = { onChange(phase.copy(focus = it)); pickingFocus = false }, onDismiss = { pickingFocus = false })
    }
}

@Composable
private fun PhaseMenu(onDuplicate: () -> Unit, onDelete: (() -> Unit)?) {
    var open by remember { mutableStateOf(false) }
    Box {
        LionIconButton(UiIcons.More, stringResource(R.string.content_desc_more), { open = true }, size = LionSize.Medium)
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            LionDropdownMenuItem(stringResource(R.string.editor_phase_duplicate), { open = false; onDuplicate() }, icon = UiIcons.Copy)
            if (onDelete != null) {
                LionDropdownMenuItem(
                    stringResource(R.string.editor_phase_delete), { open = false; onDelete() }, icon = UiIcons.Trash,
                    textColor = LionTheme.colors.NegativeText, iconColor = LionTheme.colors.NegativeText
                )
            }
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
