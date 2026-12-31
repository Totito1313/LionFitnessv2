package com.schwarckstudio.lionfitness.ui.screens.training.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.Records
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.TourSpot
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.kit.tourSpot
import com.schwarckstudio.lionfitness.ui.theme.Complete
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.OnComplete
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.setText
import com.schwarckstudio.lionfitness.util.text
import kotlinx.coroutines.delay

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
    load: LoadRule,
    canDelete: Boolean,
    onValuesChange: (SetInput) -> Unit,
    onTypeChange: (SetType) -> Unit,
    onToggleCompleted: (Mark) -> Unit,
    onDelete: () -> Unit,
    onHistory: () -> Unit,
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
            val previous = setText(appLocale, set.previousWeight, set.previousReps?.toString(), set.previousSeconds, set.previousMeters)
            if (previous.isNotEmpty()) PanelPill(previous, onHistory, icon = UiIcons.History, onClickLabel = stringResource(R.string.train_history), description = stringResource(R.string.train_previous) + " " + previous)
        }
        Row(Modifier.tourSpot(TourSpot.Wheels).padding(vertical = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            setFigures(set, measure, load, onValuesChange, running = stopwatch?.seconds, error = nothingYet).forEach { WheelInput(it, Modifier.weight(1f)) }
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
                onToggleCompleted(mark)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            if (measure == Measure.TIME && !set.isCompleted && stopwatch != null) StopwatchButton(stopwatch, onStop = { onValuesChange(set.input.copy(seconds = it)) })
            else if (onPlates != null) LionIconButton(
                UiIcons.Plates, stringResource(R.string.train_plates), onPlates, size = LionTheme.tokens.button.complete.dp, background = LionTheme.colors.Cell
            )
            Box(Modifier.weight(1f).tourSpot(TourSpot.Done)) { CompleteButton(set.isCompleted, complete) }
        }
    }
}

/** Desde cuántas repeticiones se avisa de que la marca está cerca: más lejos solo agobia. */
private const val NEAR = 3

/** Las repeticiones que faltan, con lo que hay puesto, para que la serie sea récord: 0 si ya lo sería. Null si queda lejos o no puede serlo. */
fun ActiveWorkoutExercise.repsToRecord(set: ActiveWorkoutSet): Int? {
    if (set.type == SetType.WARMUP || set.isCompleted || set.repsToLog <= 0) return null
    val load = load
    // Lo hecho hoy también hay que batirlo
    val today = Records.toBeat(sets.filter { it.isCompleted && it.type != SetType.WARMUP }.map { load.ranked(it.toLog(measure)) })
    val needed = Records.repsNeeded(measure, load.ranked(set.toLog(measure)).weight, if (toBeat.isEmpty()) emptyList() else toBeat + today) ?: return null
    return (needed - set.repsToLog).coerceAtLeast(0).takeIf { it <= NEAR }
}

/** Lo que se busca en esta serie o, si está cerca, lo que falta para el récord; y a la derecha, cuánto costó. */
@Composable
fun SetReferences(set: ActiveWorkoutSet, exercise: ActiveWorkoutExercise, onEffort: () -> Unit, modifier: Modifier = Modifier) {
    val asked = setText(appLocale, null, set.targetReps.takeIf { exercise.measure.hasReps }, set.targetSeconds, set.targetMeters)
    val target = listOfNotNull(set.percent?.let { "$it".percent() }, asked.ifEmpty { null }).joinToString(" × ")
    val missing = exercise.repsToRecord(set)
    val motion = LionTheme.tokens.motion
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        AnimatedContent(missing, Modifier.weight(1f), transitionSpec = { (fadeIn(tween(motion.short)) + scaleIn(spring(motion.popDamping, motion.popStiffness), 0.86f, TransformOrigin(0f, 0.5f))) togetherWith fadeOut(tween(motion.quick)) }, label = "record") { left ->
            if (left == null) Text(if (target.isEmpty()) "" else stringResource(R.string.train_target) + " " + target, color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Icon(UiIcons.Trophy, null, tint = LionTheme.colors.GoldText, modifier = Modifier.size(LionIcon.Medium))
                Text(if (left == 0) stringResource(R.string.record_with_this) else pluralStringResource(R.plurals.record_near, left, left), color = LionTheme.colors.GoldText, style = LionType.control.copy(fontWeight = FontWeight.Bold))
            }
        }
        if (Module.Effort.isOn) PanelPill(
            text = set.rpe?.let { effortText(it) } ?: stringResource(R.string.train_effort), icon = if (set.rpe == null) UiIcons.Plus else null,
            color = set.rpe?.let { effortColor(it) } ?: LionTheme.colors.TextPrimary, onClick = onEffort
        )
    }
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
        background = if (running) LionTheme.colors.InfoText.copy(alpha = LionVeil.Soft) else LionTheme.colors.Cell,
        tint = if (running) LionTheme.colors.InfoText else LionTheme.colors.TextPrimary
    )
}

@Composable
private fun CompleteButton(completed: Boolean, onToggle: () -> Unit) {
    val background by animateColorAsState(
        if (completed) LionTheme.colors.PositiveText.copy(alpha = LionVeil.Soft) else LionTheme.colors.Complete, label = "complete"
    )
    val content = if (completed) LionTheme.colors.PositiveText else LionTheme.colors.OnComplete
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
            SetOptions(set, canDelete, onTypeChange, onDelete) { open = false }
        }
    }
}

/** Lo que se le puede hacer a una serie: decir de qué tipo es y quitarla. */
@Composable
internal fun SetOptions(set: ActiveWorkoutSet, canDelete: Boolean, onTypeChange: (SetType) -> Unit, onDelete: () -> Unit, close: () -> Unit) {
    Eyebrow(stringResource(R.string.train_set_type), Modifier.padding(horizontal = LionSpace.x16, vertical = LionSpace.x8))
    SetType.entries.forEach { type -> LionDropdownMenuItem(type.toDisplayName(), { onTypeChange(type); close() }, selected = type == set.type) }
    if (!canDelete) return
    Hairline()
    LionDropdownMenuItem(stringResource(R.string.train_delete_set), { close(); onDelete() }, icon = UiIcons.Trash, textColor = LionTheme.colors.NegativeText, iconColor = LionTheme.colors.NegativeText)
}

/** La letra de un tipo de serie, para donde no cabe el nombre; null en una normal. */
@Composable
internal fun SetType.letter(): String? = when (this) {
    SetType.NORMAL -> null
    SetType.WARMUP -> stringResource(R.string.train_warmup_letter)
    else -> toShortCode()
}

@Composable
private fun PanelPill(
    text: String,
    onClick: () -> Unit,
    color: Color = LionTheme.colors.TextPrimary,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    onClickLabel: String? = null,
    /** Lo que dice el lector, si con lo escrito no basta. */
    description: String? = null
) {
    Row(
        modifier = Modifier
            .pressable(onClick, onClickLabel = onClickLabel)
            .then(if (description != null) Modifier.clearAndSetSemantics { contentDescription = description } else Modifier)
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
