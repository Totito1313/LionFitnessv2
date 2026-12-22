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
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.SetInput
import android.os.SystemClock
import androidx.annotation.StringRes
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.floor
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.setText
import com.schwarckstudio.lionfitness.util.planText
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.toSecondsOrNull

private const val WEIGHT_STEP = 2.5
private const val KM_STEP = 0.5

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

/**
 * La serie que toca: sus cifras en grande, para leerlas y corregirlas con el teléfono en el banco, y un
 * solo botón ancho para darla por hecha. Qué cifras son depende de en qué se mida el ejercicio.
 */
@Composable
fun SetPanel(
    set: ActiveWorkoutSet,
    measure: Measure,
    canDelete: Boolean,
    onValuesChange: (SetInput) -> Unit,
    onTypeChange: (SetType) -> Unit,
    onToggleCompleted: (Mark) -> Unit,
    onDelete: () -> Unit,
    onEffortClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = appLocale
    val haptics = rememberLionHaptics()
    val focus = LocalFocusManager.current
    val stopwatch = rememberStopwatch(set)
    // Una serie sin nada que contar no se puede guardar: el campo se marca en lugar de anotar un cero
    var missing by remember(set.id) { mutableStateOf(false) }
    val nothingYet = missing && set.toLog(measure).isEmpty

    LionCell(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { SetTypePicker(set, canDelete, onTypeChange, onDelete) }
            PanelPill(
                text = set.rpe?.let { effortText(it) } ?: stringResource(R.string.train_effort),
                icon = if (set.rpe == null) UiIcons.Plus else null,
                color = set.rpe?.let { effortColor(it) } ?: LionTheme.colors.TextPrimary,
                onClick = onEffortClick
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val half = Modifier.weight(1f)
            val change = { input: SetInput -> onValuesChange(input) }
            when (measure) {
                Measure.WEIGHT -> {
                    WeightInput(set, R.string.train_weight_label, ImeAction.Next, change, half)
                    RepsInput(set, nothingYet, ImeAction.Done, change, half)
                }
                Measure.BODYWEIGHT -> {
                    RepsInput(set, nothingYet, ImeAction.Next, change, half)
                    WeightInput(set, R.string.train_extra_weight_label, ImeAction.Done, change, half)
                }
                Measure.TIME -> {
                    TimeInput(set, stopwatch?.seconds, nothingYet, inMinutes = false, change, half)
                    WeightInput(set, R.string.train_extra_weight_label, ImeAction.Done, change, half)
                }
                Measure.DISTANCE -> {
                    DistanceInput(set, nothingYet, change, half)
                    TimeInput(set, null, nothingYet, inMinutes = true, change, half)
                }
            }
        }
        val previous = setText(locale, set.previousWeight, set.previousReps?.toString(), set.previousSeconds, set.previousMeters)
        val target = setText(locale, null, set.targetReps.takeIf { measure.hasReps }, set.targetSeconds, set.targetMeters)
        val references = listOf(R.string.train_previous to previous, R.string.train_target to target).filter { it.second.isNotEmpty() }
        if (references.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = references.map { (label, text) -> stringResource(label) + " " + text }.joinToString("  ·  "),
                style = LionType.secondary,
                color = LionTheme.colors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
        val complete = {
            // Con el cronómetro en marcha, terminar la serie también lo para
            val mark = stopwatch?.seconds?.let { set.copy(seconds = it) }?.toLog(measure) ?: set.toLog(measure)
            if (!set.isCompleted && mark.isEmpty) {
                missing = true
                haptics.reject()
            } else {
                focus.clearFocus()
                stopwatch?.stop()
                if (set.isCompleted) haptics.tick() else haptics.confirm()
                onToggleCompleted(mark)
            }
        }
        if (measure == Measure.TIME && !set.isCompleted && stopwatch != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StopwatchButton(stopwatch, onStop = { onValuesChange(set.input.copy(seconds = it)) })
                Box(Modifier.weight(1f)) { CompleteButton(false, complete) }
            }
        } else CompleteButton(set.isCompleted, complete)
    }
}

@Composable
private fun WeightInput(set: ActiveWorkoutSet, @StringRes label: Int, imeAction: ImeAction, onChange: (SetInput) -> Unit, modifier: Modifier) {
    val locale = appLocale
    FigureInput(
        label = stringResource(label),
        text = set.weightToLog.takeIf { it > 0 || (set.weight != null && label == R.string.train_weight_label) }?.toLocalText(locale) ?: "",
        keyboardType = KeyboardType.Decimal,
        imeAction = imeAction,
        lessDescription = stringResource(R.string.train_weight_less),
        moreDescription = stringResource(R.string.train_weight_more),
        canGoLower = set.weightToLog > 0,
        onType = { onChange(set.input.copy(weight = it.toDecimalOrNull())) },
        // Al múltiplo de 2,5 que sigue: de 61 se pasa a 62,5, no a 63,5
        onStep = { set.weightToLog.step(it, WEIGHT_STEP).also { onChange(set.input.copy(weight = it)) }.toLocalText(locale) },
        modifier = modifier
    )
}

@Composable
private fun RepsInput(set: ActiveWorkoutSet, error: Boolean, imeAction: ImeAction, onChange: (SetInput) -> Unit, modifier: Modifier) = FigureInput(
    label = stringResource(R.string.train_reps_label),
    text = set.repsToLog.takeIf { it > 0 }?.toString() ?: "",
    keyboardType = KeyboardType.Number,
    imeAction = imeAction,
    lessDescription = stringResource(R.string.train_reps_less),
    moreDescription = stringResource(R.string.train_reps_more),
    canGoLower = set.repsToLog > 1,
    error = error,
    onType = { onChange(set.input.copy(reps = it.toIntOrNull())) },
    onStep = { direction -> (set.repsToLog + direction).coerceAtLeast(1).also { onChange(set.input.copy(reps = it)) }.toString() },
    modifier = modifier
)

/** El tiempo de la serie. Con el cronómetro en marcha enseña lo que lleva ([running]) y no se escribe. */
@Composable
private fun TimeInput(set: ActiveWorkoutSet, running: Int?, error: Boolean, inMinutes: Boolean, onChange: (SetInput) -> Unit, modifier: Modifier) {
    val step = if (inMinutes) 60 else 5
    FigureInput(
        label = stringResource(if (inMinutes) R.string.train_minutes_label else R.string.train_time_label),
        text = (running ?: set.secondsToLog.takeIf { it > 0 })?.let { clockText(it.toLong()) } ?: "",
        keyboardType = KeyboardType.Number,
        imeAction = ImeAction.Done,
        lessDescription = stringResource(R.string.train_time_less),
        moreDescription = stringResource(R.string.train_time_more),
        canGoLower = running == null && set.secondsToLog > step,
        canGoHigher = running == null,
        readOnly = running != null,
        error = error,
        onType = { onChange(set.input.copy(seconds = it.toSecondsOrNull(inMinutes))) },
        onStep = { direction ->
            set.secondsToLog.toDouble().step(direction, step.toDouble()).toInt().coerceAtLeast(step)
                .also { onChange(set.input.copy(seconds = it)) }.let { clockText(it.toLong()) }
        },
        modifier = modifier
    )
}

@Composable
private fun DistanceInput(set: ActiveWorkoutSet, error: Boolean, onChange: (SetInput) -> Unit, modifier: Modifier) {
    val locale = appLocale
    val km = set.metersToLog / 1000
    FigureInput(
        label = stringResource(R.string.train_distance_label),
        text = km.takeIf { it > 0 }?.toLocalText(locale) ?: "",
        keyboardType = KeyboardType.Decimal,
        imeAction = ImeAction.Next,
        lessDescription = stringResource(R.string.train_distance_less),
        moreDescription = stringResource(R.string.train_distance_more),
        canGoLower = km > 0,
        error = error,
        onType = { onChange(set.input.copy(meters = it.toDecimalOrNull()?.let { km -> km * 1000 })) },
        onStep = { direction -> km.step(direction, KM_STEP).also { onChange(set.input.copy(meters = it * 1000)) }.toLocalText(locale) },
        modifier = modifier
    )
}

/** Al múltiplo de [size] que sigue en esa dirección, sin bajar de cero. */
private fun Double.step(direction: Int, size: Double): Double {
    val steps = this / size
    return ((if (direction > 0) floor(steps + 1) else ceil(steps - 1)) * size).coerceAtLeast(0.0)
}

/** Cuenta lo que se aguanta en una serie. Mide con el reloj del teléfono: sigue bien aunque se apague la pantalla. */
@Stable
private class Stopwatch(private val startedAt: MutableState<Long>) {
    private var now by mutableLongStateOf(SystemClock.elapsedRealtime())
    val isRunning: Boolean get() = startedAt.value > 0
    /** Null si está parado. */
    val seconds: Int? get() = if (isRunning) ((now - startedAt.value) / 1000).toInt().coerceAtLeast(0) else null

    fun start() {
        now = SystemClock.elapsedRealtime()
        startedAt.value = now
    }

    fun stop() {
        startedAt.value = 0
    }

    fun tick() {
        now = SystemClock.elapsedRealtime()
    }
}

/** El de esta serie, o null si ya está hecha. Avisa con una vibración al llegar al objetivo. */
@Composable
private fun rememberStopwatch(set: ActiveWorkoutSet): Stopwatch? {
    val startedAt = rememberSaveable(set.id) { mutableStateOf(0L) }
    val stopwatch = remember(startedAt) { Stopwatch(startedAt) }
    val haptics = rememberLionHaptics()
    LaunchedEffect(stopwatch.isRunning) {
        while (stopwatch.isRunning) {
            stopwatch.tick()
            delay(200)
        }
    }
    val goal = set.targetSeconds ?: set.previousSeconds ?: 0
    val reached = goal > 0 && (stopwatch.seconds ?: 0) >= goal
    LaunchedEffect(reached) { if (reached) haptics.confirm() }
    return stopwatch.takeIf { !set.isCompleted }
}

@Composable
private fun StopwatchButton(stopwatch: Stopwatch, onStop: (Int) -> Unit) {
    val running = stopwatch.isRunning
    LionIconButton(
        icon = if (running) UiIcons.Pause else UiIcons.Clock,
        contentDescription = stringResource(if (running) R.string.train_stopwatch_stop else R.string.train_stopwatch_start),
        onClick = {
            val seconds = stopwatch.seconds
            if (seconds == null) stopwatch.start()
            else {
                stopwatch.stop()
                if (seconds > 0) onStop(seconds)
            }
        },
        size = LionButtonSize.Large.height,
        background = if (running) LionTheme.colors.InfoText.copy(alpha = 0.16f) else LionTheme.colors.CardBackground,
        tint = if (running) LionTheme.colors.InfoText else LionTheme.colors.TextPrimary
    )
}

@Composable
private fun CompleteButton(completed: Boolean, onToggle: () -> Unit) {
    val background by animateColorAsState(
        if (completed) LionTheme.colors.PositiveText.copy(alpha = 0.16f) else LionTheme.colors.SuccessFill, label = "complete"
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
    canGoHigher: Boolean = true,
    readOnly: Boolean = false,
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
            readOnly = readOnly,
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
            StepButton(UiIcons.Plus, moreDescription, canGoHigher, Modifier.weight(1f)) { step(1) }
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
    measure: Measure,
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
                Box(Modifier.size(26.dp).background(LionTheme.colors.SuccessFill, CircleShape), contentAlignment = Alignment.Center) {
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
            text = if (set.isCompleted) set.toLog(measure).text() else set.planText(measure).ifEmpty { name },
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
                Text(effortText(set.rpe), style = LionType.caption, color = colors.TextSecondary)
            }
        }
    }
}
