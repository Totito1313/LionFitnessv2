package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.SuccessFill
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toLocalText

private const val WEIGHT_STEP = 2.5

/** Color de cada tipo de serie, para textos y puntos. */
@Composable
fun SetType.color(): Color = when (this) {
    SetType.NORMAL -> LionTheme.colors.TextSecondary
    SetType.WARMUP -> LionTheme.colors.WarningText
    SetType.DROP_SET, SetType.MYO_REPS -> LionTheme.colors.PurpleText
    SetType.FAILURE -> LionTheme.colors.NegativeText
    SetType.TOP_SET, SetType.FEEDER_SET -> LionTheme.colors.InfoText
    SetType.TABATA, SetType.PARTIAL_REPS, SetType.BACK_OFF_SET -> LionTheme.colors.AccentText
}

/** "62,5 kg × 9". Sin peso (dominadas, plancha) queda solo "9 reps". */
@Composable
fun liftText(weight: Double, reps: String): String =
    if (weight > 0) "${weight.localText()} kg × $reps" else stringResource(R.string.train_reps_target, reps)

/** Lo que se espera de una serie que aún no se hace, o vacío si no hay ninguna referencia. */
@Composable
fun ActiveWorkoutSet.planText(): String {
    val reps = reps?.toString() ?: targetReps ?: previousReps?.toString()
    return when {
        reps != null -> liftText(weightToLog, reps)
        weightToLog > 0 -> "${weightToLog.localText()} kg"
        else -> ""
    }
}

/**
 * La serie que toca: el peso y las repeticiones en grande, para leerlos y corregirlos con el
 * teléfono en el banco, y un solo botón ancho para darla por hecha.
 */
@Composable
fun SetPanel(
    set: ActiveWorkoutSet,
    canDelete: Boolean,
    onValuesChange: (weight: Double?, reps: Int?, rpe: Float?) -> Unit,
    onTypeChange: (SetType) -> Unit,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit,
    onEffortClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = appLocale
    val haptics = rememberLionHaptics()
    val focus = LocalFocusManager.current
    // Una serie sin repeticiones no se puede guardar: el campo se marca en lugar de anotar un cero
    var missingReps by remember(set.id) { mutableStateOf(false) }

    LionCell(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { SetTypePicker(set, canDelete, onTypeChange, onDelete) }
            PanelPill(
                text = set.rpe?.let { "RPE ${it.toDouble().localText(1)}" } ?: stringResource(R.string.train_effort),
                icon = if (set.rpe == null) UiIcons.Plus else null,
                color = set.rpe?.let { effortColor(it) } ?: LionTheme.colors.TextPrimary,
                onClick = onEffortClick
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FigureInput(
                label = stringResource(R.string.train_weight_label),
                text = set.weightToLog.takeIf { set.weight != null || it > 0 }?.toLocalText(locale) ?: "",
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
                lessDescription = stringResource(R.string.train_weight_less),
                moreDescription = stringResource(R.string.train_weight_more),
                canGoLower = set.weightToLog > 0,
                onType = { onValuesChange(it.toDecimalOrNull(), set.reps, set.rpe) },
                onStep = { direction ->
                    // Al múltiplo de 2,5 que sigue: de 61 se pasa a 62,5, no a 63,5
                    val steps = set.weightToLog / WEIGHT_STEP
                    val next = if (direction > 0) Math.floor(steps + 1) else Math.ceil(steps - 1)
                    (next * WEIGHT_STEP).coerceAtLeast(0.0).also { onValuesChange(it, set.reps, set.rpe) }.toLocalText(locale)
                },
                modifier = Modifier.weight(1f)
            )
            FigureInput(
                label = stringResource(R.string.train_reps_label),
                text = set.repsToLog.takeIf { it > 0 }?.toString() ?: "",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                lessDescription = stringResource(R.string.train_reps_less),
                moreDescription = stringResource(R.string.train_reps_more),
                canGoLower = set.repsToLog > 1,
                error = missingReps && set.repsToLog == 0,
                onType = { onValuesChange(set.weight, it.toIntOrNull(), set.rpe) },
                onStep = { direction ->
                    (set.repsToLog + direction).coerceAtLeast(1).also { onValuesChange(set.weight, it, set.rpe) }.toString()
                },
                modifier = Modifier.weight(1f)
            )
        }
        val previous = if (set.previousReps != null) {
            stringResource(R.string.train_previous) + " " + liftText(set.previousWeight ?: 0.0, set.previousReps.toString())
        } else null
        val target = set.targetReps?.let { stringResource(R.string.train_target) + " " + stringResource(R.string.train_reps_target, it) }
        val references = listOfNotNull(previous, target)
        if (references.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = references.joinToString("  ·  "),
                style = LionType.secondary,
                color = LionTheme.colors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
        CompleteButton(
            completed = set.isCompleted,
            onToggle = {
                if (!set.isCompleted && set.repsToLog == 0) {
                    missingReps = true
                    haptics.reject()
                } else {
                    focus.clearFocus()
                    if (set.isCompleted) haptics.tick() else haptics.confirm()
                    onToggleCompleted()
                }
            }
        )
    }
}

@Composable
private fun CompleteButton(completed: Boolean, onToggle: () -> Unit) {
    val background by animateColorAsState(
        if (completed) LionTheme.colors.PositiveText.copy(alpha = 0.16f) else SuccessFill, label = "complete"
    )
    val content = if (completed) LionTheme.colors.PositiveText else Color.White
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = LionButtonSize.Large.height)
            .clip(LionShapes.Pill)
            .background(background)
            .toggleable(value = completed, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(UiIcons.Check, null, tint = content, modifier = Modifier.size(20.dp))
            Text(
                text = stringResource(if (completed) R.string.train_set_completed else R.string.train_complete_set),
                style = LionType.title,
                color = content
            )
        }
        if (completed) {
            Text(stringResource(R.string.train_uncheck_hint), style = LionType.caption, color = content)
        }
    }
}

/** Una cifra grande que se escribe o se ajusta con − y +. [onStep] devuelve el texto nuevo. */
@Composable
internal fun FigureInput(
    label: String,
    text: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    lessDescription: String,
    moreDescription: String,
    canGoLower: Boolean,
    onType: (String) -> Unit,
    onStep: (direction: Int) -> String,
    modifier: Modifier = Modifier,
    error: Boolean = false,
    background: Color = LionTheme.colors.CardBackground
) {
    val colors = LionTheme.colors
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    // Mientras tiene el foco, el campo muestra exactamente lo que se escribe. Si se volviera a
    // pintar el valor guardado en cada tecla, "72," pasaría a "72" y no habría forma de poner decimales.
    var draft by remember { mutableStateOf(TextFieldValue(text)) }
    LaunchedEffect(focused) {
        // Al entrar queda todo seleccionado: lo primero que se teclea reemplaza la cifra
        if (focused) draft = TextFieldValue(text, TextRange(0, text.length))
    }
    val shown = if (focused) draft else TextFieldValue(text)
    val step = { direction: Int ->
        val next = onStep(direction)
        draft = TextFieldValue(next, TextRange(next.length))
    }
    val edge by animateColorAsState(
        when {
            error -> colors.NegativeText.copy(alpha = 0.14f)
            focused -> colors.InfoText.copy(alpha = 0.12f)
            else -> background
        }, label = "figure"
    )
    val figure = LionType.display(if (shown.text.length > 5) 34.sp else 44.sp, 52.sp)
        .copy(textAlign = TextAlign.Center, color = if (error) colors.NegativeText else colors.TextPrimary)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(edge)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(4.dp))
        Eyebrow(label, color = if (error) colors.NegativeText else colors.TextTertiary)
        BasicTextField(
            value = shown,
            onValueChange = {
                val typed = it.text != draft.text
                draft = it
                if (typed) onType(it.text)
            },
            textStyle = figure,
            singleLine = true,
            cursorBrush = SolidColor(colors.TextPrimary),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            interactionSource = source,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label },
            decorationBox = { inner ->
                Box(Modifier.fillMaxWidth().height(58.dp), contentAlignment = Alignment.Center) {
                    if (shown.text.isEmpty()) {
                        Text("—", style = figure, color = colors.TextTertiary.copy(alpha = 0.5f))
                    }
                    inner()
                }
            }
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StepButton(UiIcons.Minus, lessDescription, canGoLower, Modifier.weight(1f)) { step(-1) }
            StepButton(UiIcons.Plus, moreDescription, true, Modifier.weight(1f)) { step(1) }
        }
    }
}

@Composable
private fun StepButton(icon: ImageVector, description: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color = LionTheme.colors.TextPrimary.copy(alpha = if (enabled) 1f else 0.3f)
    Box(
        modifier = modifier
            .pressable(onClick, enabled = enabled, scaleDown = 0.92f)
            .height(44.dp)
            .clip(LionShapes.Pill)
            .background(LionTheme.colors.Cell)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
    }
}

/** "Serie 2 ⌄": abre los tipos de serie y, al final, la opción de eliminarla. */
@Composable
private fun SetTypePicker(set: ActiveWorkoutSet, canDelete: Boolean, onTypeChange: (SetType) -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        val number = stringResource(R.string.train_set, set.setNumber)
        PanelPill(
            text = if (set.type == SetType.NORMAL) number else "$number · ${set.type.toDisplayName()}",
            trailingIcon = UiIcons.ChevronDown,
            color = if (set.type == SetType.NORMAL) LionTheme.colors.TextPrimary else set.type.color(),
            onClick = { open = true }
        )
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            Eyebrow(stringResource(R.string.train_set_type), Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            SetType.entries.forEach { type ->
                LionDropdownMenuItem(
                    text = type.toDisplayName(),
                    onClick = { onTypeChange(type); open = false },
                    icon = if (type == set.type) UiIcons.Check else null
                )
            }
            if (canDelete) {
                Hairline()
                LionDropdownMenuItem(
                    text = stringResource(R.string.train_delete_set),
                    onClick = { open = false; onDelete() },
                    icon = UiIcons.Trash,
                    textColor = LionTheme.colors.NegativeText,
                    iconColor = LionTheme.colors.NegativeText
                )
            }
        }
    }
}

@Composable
private fun PanelPill(
    text: String,
    onClick: () -> Unit,
    color: Color = LionTheme.colors.TextPrimary,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .pressable(onClick, scaleDown = 0.94f)
            .heightIn(min = 40.dp)
            .clip(LionShapes.Pill)
            .background(LionTheme.colors.CardBackground)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(14.dp))
        Text(
            text, Modifier.weight(1f, fill = false), color, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) Icon(trailingIcon, null, tint = color, modifier = Modifier.size(12.dp))
    }
}

/** Una serie ya hecha (se toca para corregirla) o una que todavía no llega (se toca para adelantarla). */
@Composable
fun SetRow(
    set: ActiveWorkoutSet,
    onClick: () -> Unit,
    onUncheck: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LionTheme.colors
    val name = stringResource(R.string.train_set, set.setNumber)
    val background by animateColorAsState(
        if (set.isCompleted) colors.PositiveText.copy(alpha = 0.10f) else Color.Transparent, label = "setRow"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressable(onClick, scaleDown = 0.98f)
            .heightIn(min = 48.dp)
            .clip(LionShapes.Cell)
            .background(background)
            .padding(start = 6.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (set.isCompleted) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .toggleable(true, role = Role.Checkbox) { onUncheck() }
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(26.dp).background(SuccessFill, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(UiIcons.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }
        } else {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(26.dp).background(colors.Cell, CircleShape), contentAlignment = Alignment.Center) {
                    Text(
                        text = set.setNumber.toString(),
                        style = LionType.caption.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.TextSecondary
                    )
                }
            }
        }
        Spacer(Modifier.size(4.dp))
        Text(
            text = if (set.isCompleted) liftText(set.weight ?: 0.0, (set.reps ?: 0).toString())
            else set.planText().ifEmpty { name },
            style = LionType.number,
            color = if (set.isCompleted) colors.TextPrimary else colors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (set.isPersonalRecord) {
                LionTag(stringResource(R.string.train_record), color = colors.GoldText, icon = UiIcons.Trophy, background = colors.Gold.copy(alpha = 0.18f))
            }
            if (set.type != SetType.NORMAL) LionTag(set.type.toDisplayName(), color = set.type.color())
            if (set.rpe != null) {
                Text("RPE ${set.rpe.toDouble().localText(1)}", style = LionType.caption, color = colors.TextSecondary)
            }
        }
    }
}
