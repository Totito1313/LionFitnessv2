package com.schwarckstudio.lionfitness.ui.screens.training.components

import android.os.SystemClock
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.setText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.toSecondsOrNull
import kotlin.math.ceil
import kotlin.math.floor
import kotlinx.coroutines.delay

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
    SetType.TABATA, SetType.PARTIAL_REPS, SetType.BACK_OFF_SET -> LionTheme.colors.TealText
}

/**
 * La serie que toca: sus cifras en grande, para leerlas y corregirlas con el teléfono en el banco, y un solo botón ancho para darla
 * por hecha. Qué cifras son depende de en qué se mida el ejercicio. [extra] va encima del botón, y [onPlates], si hay barra que cargar.
 */
@Composable
fun SetPanel(
    set: ActiveWorkoutSet,
    total: Int,
    measure: Measure,
    canDelete: Boolean,
    onValuesChange: (SetInput) -> Unit,
    onTypeChange: (SetType) -> Unit,
    onToggleCompleted: (Mark) -> Unit,
    onDelete: () -> Unit,
    onEffortClick: () -> Unit,
    onPlates: (() -> Unit)?,
    modifier: Modifier = Modifier,
    extra: @Composable () -> Unit
) {
    val haptics = rememberLionHaptics()
    val focus = LocalFocusManager.current
    val stopwatch = rememberStopwatch(set)
    // Una serie sin nada que contar no se puede guardar: el campo se marca en lugar de anotar un cero
    var missing by remember(set.id) { mutableStateOf(false) }
    val nothingYet = missing && set.toLog(measure).isEmpty

    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { SetTypePicker(set, total, canDelete, onTypeChange, onDelete) }
            PanelPill(
                text = set.rpe?.let { effortText(it) } ?: stringResource(R.string.train_effort),
                icon = if (set.rpe == null) UiIcons.Plus else null,
                color = set.rpe?.let { effortColor(it) } ?: LionTheme.colors.TextPrimary,
                onClick = onEffortClick
            )
        }
        Row(Modifier.padding(vertical = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            val half = Modifier.weight(1f)
            when (measure) {
                Measure.WEIGHT -> {
                    WeightInput(set, R.string.train_weight_label, ImeAction.Next, onValuesChange, half)
                    RepsInput(set, nothingYet, ImeAction.Done, onValuesChange, half)
                }
                Measure.BODYWEIGHT -> {
                    RepsInput(set, nothingYet, ImeAction.Next, onValuesChange, half)
                    WeightInput(set, R.string.train_extra_weight_label, ImeAction.Done, onValuesChange, half)
                }
                Measure.TIME -> {
                    TimeInput(set, stopwatch?.seconds, nothingYet, inMinutes = false, onValuesChange, half)
                    WeightInput(set, R.string.train_extra_weight_label, ImeAction.Done, onValuesChange, half)
                }
                Measure.DISTANCE -> {
                    DistanceInput(set, nothingYet, onValuesChange, half)
                    TimeInput(set, null, nothingYet, inMinutes = true, onValuesChange, half)
                }
            }
        }
        extra()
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
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            if (measure == Measure.TIME && !set.isCompleted && stopwatch != null) StopwatchButton(stopwatch, onStop = { onValuesChange(set.input.copy(seconds = it)) })
            else if (onPlates != null) LionIconButton(
                UiIcons.Plates, stringResource(R.string.train_plates), onPlates, size = LionTheme.tokens.button.complete.dp, background = LionTheme.colors.Cell
            )
            Box(Modifier.weight(1f)) { CompleteButton(set.isCompleted, complete) }
        }
    }
}

/** Lo que se hizo la vez anterior y lo que se busca hoy. Tocarlo abre el historial. */
@Composable
fun SetReferences(set: ActiveWorkoutSet, measure: Measure, onHistory: () -> Unit, modifier: Modifier = Modifier) {
    val previous = setText(appLocale, set.previousWeight, set.previousReps?.toString(), set.previousSeconds, set.previousMeters)
    val target = setText(appLocale, null, set.targetReps.takeIf { measure.hasReps }, set.targetSeconds, set.targetMeters)
    val references = listOf(R.string.train_previous to previous, R.string.train_target to target).filter { it.second.isNotEmpty() }
    if (references.isEmpty()) return
    Row(
        modifier.fillMaxWidth().pressable(onHistory, scaleDown = LionTheme.tokens.motion.pressWide, onClickLabel = stringResource(R.string.train_history)).heightIn(min = LionSize.Small),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        Icon(UiIcons.History, null, tint = LionTheme.colors.TextSecondary, modifier = Modifier.size(LionIcon.Small))
        Text(references.map { (label, text) -> stringResource(label) + " " + text }.joinToString("  ·  "), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}

@Composable
private fun WeightInput(set: ActiveWorkoutSet, @StringRes label: Int, imeAction: ImeAction, onChange: (SetInput) -> Unit, modifier: Modifier) {
    val locale = appLocale
    val kilos = set.weightToLog
    WheelInput(
        label = stringResource(label), unit = stringResource(label).lowercase(),
        text = kilos.takeIf { it > 0 || (set.weight != null && label == R.string.train_weight_label) }?.toLocalText(locale) ?: "",
        // Al múltiplo de 2,5 que sigue: de 61 se pasa a 62,5, no a 63,5
        less = kilos.takeIf { it > 0 }?.step(-1, WEIGHT_STEP)?.toLocalText(locale), more = kilos.step(1, WEIGHT_STEP).toLocalText(locale),
        lessDescription = stringResource(R.string.train_weight_less), moreDescription = stringResource(R.string.train_weight_more),
        keyboardType = KeyboardType.Decimal, imeAction = imeAction,
        onType = { onChange(set.input.copy(weight = it.toDecimalOrNull())) },
        onStep = { direction -> kilos.step(direction, WEIGHT_STEP).also { onChange(set.input.copy(weight = it)) }.toLocalText(locale) },
        modifier = modifier
    )
}

@Composable
private fun RepsInput(set: ActiveWorkoutSet, error: Boolean, imeAction: ImeAction, onChange: (SetInput) -> Unit, modifier: Modifier) {
    val reps = set.repsToLog
    WheelInput(
        label = stringResource(R.string.train_reps_label), unit = stringResource(R.string.train_reps_label).lowercase(), text = reps.takeIf { it > 0 }?.toString() ?: "",
        less = (reps - 1).takeIf { it > 0 }?.toString(), more = (reps + 1).toString(),
        lessDescription = stringResource(R.string.train_reps_less), moreDescription = stringResource(R.string.train_reps_more),
        keyboardType = KeyboardType.Number, imeAction = imeAction, error = error,
        onType = { onChange(set.input.copy(reps = it.toIntOrNull())) },
        onStep = { direction -> (reps + direction).coerceAtLeast(1).also { onChange(set.input.copy(reps = it)) }.toString() },
        modifier = modifier
    )
}

/** El tiempo de la serie. Con el cronómetro en marcha enseña lo que lleva ([running]) y no se escribe. */
@Composable
private fun TimeInput(set: ActiveWorkoutSet, running: Int?, error: Boolean, inMinutes: Boolean, onChange: (SetInput) -> Unit, modifier: Modifier) {
    val size = if (inMinutes) 60 else 5
    val seconds = set.secondsToLog
    fun stepped(direction: Int) = seconds.toDouble().step(direction, size.toDouble()).toInt().coerceAtLeast(size)
    WheelInput(
        label = stringResource(if (inMinutes) R.string.train_minutes_label else R.string.train_time_label), unit = "min",
        text = (running ?: seconds.takeIf { it > 0 })?.let { clockText(it.toLong()) } ?: "",
        less = if (running == null && seconds > size) clockText(stepped(-1).toLong()) else null, more = if (running == null) clockText(stepped(1).toLong()) else null,
        lessDescription = stringResource(R.string.train_time_less), moreDescription = stringResource(R.string.train_time_more),
        keyboardType = KeyboardType.Number, imeAction = ImeAction.Done, readOnly = running != null, error = error,
        onType = { onChange(set.input.copy(seconds = it.toSecondsOrNull(inMinutes))) },
        onStep = { direction -> stepped(direction).also { onChange(set.input.copy(seconds = it)) }.let { clockText(it.toLong()) } },
        modifier = modifier
    )
}

@Composable
private fun DistanceInput(set: ActiveWorkoutSet, error: Boolean, onChange: (SetInput) -> Unit, modifier: Modifier) {
    val locale = appLocale
    val km = set.metersToLog / 1000
    WheelInput(
        label = stringResource(R.string.train_distance_label), unit = stringResource(R.string.train_distance_label).lowercase(), text = km.takeIf { it > 0 }?.toLocalText(locale) ?: "",
        less = km.takeIf { it > KM_STEP }?.step(-1, KM_STEP)?.toLocalText(locale), more = km.step(1, KM_STEP).toLocalText(locale),
        lessDescription = stringResource(R.string.train_distance_less), moreDescription = stringResource(R.string.train_distance_more),
        keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next, error = error,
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
        size = LionTheme.tokens.button.complete.dp,
        background = if (running) LionTheme.colors.InfoText.copy(alpha = 0.16f) else LionTheme.colors.Cell,
        tint = if (running) LionTheme.colors.InfoText else LionTheme.colors.TextPrimary
    )
}

@Composable
private fun CompleteButton(completed: Boolean, onToggle: () -> Unit) {
    val background by animateColorAsState(
        if (completed) LionTheme.colors.PositiveText.copy(alpha = 0.16f) else LionTheme.colors.SuccessFill, label = "complete"
    )
    val content = if (completed) LionTheme.colors.PositiveText else LionTheme.colors.OnDark
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = LionTheme.tokens.button.complete.dp)
            .clip(LionShapes.Pill)
            .background(background)
            .toggleable(value = completed, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = LionSpace.x20, vertical = LionSpace.x6),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Icon(UiIcons.Check, null, tint = content, modifier = Modifier.size(LionIcon.Row))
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

/** "Serie 2 ⌄": abre los tipos de serie y, al final, la opción de eliminarla. */
@Composable
private fun SetTypePicker(set: ActiveWorkoutSet, total: Int, canDelete: Boolean, onTypeChange: (SetType) -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        val number = stringResource(R.string.train_set_of, set.setNumber, total)
        PanelPill(
            text = if (set.type == SetType.NORMAL) number else "$number · ${set.type.toDisplayName()}",
            trailingIcon = UiIcons.ChevronDown,
            color = if (set.type == SetType.NORMAL) LionTheme.colors.TextPrimary else set.type.color(),
            onClick = { open = true }
        )
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            Eyebrow(stringResource(R.string.train_set_type), Modifier.padding(horizontal = LionSpace.x16, vertical = LionSpace.x8))
            SetType.entries.forEach { type ->
                LionDropdownMenuItem(
                    text = type.toDisplayName(),
                    onClick = { onTypeChange(type); open = false },
                    selected = type == set.type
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
            .pressable(onClick)
            .heightIn(min = 40.dp)
            .clip(LionShapes.Pill)
            .background(LionTheme.colors.Cell)
            .padding(horizontal = LionSpace.x14),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(LionIcon.Tiny))
        Text(
            text, Modifier.weight(1f, fill = false), color, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) Icon(trailingIcon, null, tint = color, modifier = Modifier.size(LionIcon.Tiny))
    }
}
