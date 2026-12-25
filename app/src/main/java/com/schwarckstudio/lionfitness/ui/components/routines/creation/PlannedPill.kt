package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.pluralStringResource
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
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.routines.PlannedSet
import com.schwarckstudio.lionfitness.ui.components.routines.SetNumber
import com.schwarckstudio.lionfitness.ui.components.routines.planText
import com.schwarckstudio.lionfitness.ui.components.routines.repsText
import com.schwarckstudio.lionfitness.ui.components.workouts.IntervalSheet
import com.schwarckstudio.lionfitness.ui.components.workouts.told
import com.schwarckstudio.lionfitness.ui.screens.training.components.EffortSheet
import com.schwarckstudio.lionfitness.ui.screens.training.components.effortColor
import com.schwarckstudio.lionfitness.ui.screens.training.components.effortText
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.fitsFigure
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toKilosOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.toRepsOrNull
import com.schwarckstudio.lionfitness.util.toSecondsOrNull
import com.schwarckstudio.lionfitness.util.weightNumber

/** Lo que se puede cambiar de un ejercicio al armar una rutina. */
class PlannedEditor(
    val onSetChange: (index: Int, PlannedSet) -> Unit,
    val onAddSet: () -> Unit,
    val onDeleteSet: (index: Int) -> Unit,
    /** El descanso entre sus series, en segundos; null, el de siempre. */
    val onRestChange: (Int?) -> Unit,
    /** Decir el peso como parte del máximo de entrenamiento, o en kilos. */
    val onPercent: (Boolean) -> Unit,
    val onRemove: () -> Unit,
    /** Superserie con el de abajo. Null si no hay con quién, o si ya van juntos. */
    val onLink: (() -> Unit)? = null,
    /** Hacerlo con el reloj, o dejar de hacerlo. */
    val onInterval: ((Interval?) -> Unit)? = null
)

/** Un ejercicio de la rutina que se arma: en una línea, qué se le pide y, al tocarlo, sus series. [handle] es el modificador del asa de la que se arrastra. */
@Composable
fun PlannedPill(exercise: RoutineExercise, color: Color, open: Boolean, onToggle: () -> Unit, editor: PlannedEditor, handle: Modifier, modifier: Modifier = Modifier) {
    LionPill(
        open, onToggle, modifier,
        header = {
            PillHeader(
                exercise.name, exercise.summary(), leading = { ExerciseMark(exercise.name, exercise.work, color, size = LionSize.Thumb) },
                trailing = { Box(handle.size(LionSize.Medium), contentAlignment = Alignment.Center) { Icon(UiIcons.Drag, stringResource(R.string.plan_reorder), tint = LionTheme.colors.TextSecondary, modifier = Modifier.size(LionIcon.Large)) } }
            )
        }
    ) {
        Column(Modifier.fillMaxWidth().clip(LionShapes.Cell).background(LionTheme.colors.Cell).padding(horizontal = LionSpace.x10, vertical = LionSpace.x8)) {
            exercise.interval?.let { Text(it.told(), Modifier.padding(start = LionSpace.x4, bottom = LionSpace.x4), LionTheme.colors.InfoText, style = LionType.control.copy(fontWeight = FontWeight.Bold)) }
            // Con el reloj, todas las vueltas piden lo mismo: con una basta
            if (exercise.interval != null) Sets(exercise.sets.take(1), exercise.measure, PlannedEditor({ _, set -> exercise.sets.indices.forEach { editor.onSetChange(it, set.copy(number = it + 1)) } }, {}, {}, {}, editor.onPercent, {}))
            else Sets(exercise.sets, exercise.measure, editor)
            Row(Modifier.padding(top = LionSpace.x6), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                if (exercise.interval == null) LionButton(stringResource(R.string.create_set), editor.onAddSet, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium, icon = UiIcons.Plus)
                if (exercise.interval == null) Rest(exercise.sets.firstNotNullOfOrNull { it.restSeconds }, editor.onRestChange)
                var timing by remember { mutableStateOf(false) }
                if (timing) IntervalSheet(exercise.interval, { editor.onInterval?.invoke(it); timing = false }) { timing = false }
                if (editor.onInterval != null) LionIconButton(UiIcons.Bolt, stringResource(R.string.interval_title), { timing = true }, size = LionSize.Medium)
                Spacer(Modifier.weight(1f))
                editor.onLink?.let { LionIconButton(UiIcons.Link, stringResource(R.string.train_superset_link), it, size = LionSize.Medium) }
                LionIconButton(UiIcons.Trash, stringResource(R.string.plan_remove_exercise), editor.onRemove, size = LionSize.Medium, tint = LionTheme.colors.NegativeText)
            }
        }
    }
}

/** «3 × 6-8, 72,5 kg» o, si no se le ha pedido nada, cuántas series. */
@Composable
private fun RoutineExercise.summary(): String {
    val asks = sets.any { it.weight != null || it.percent != null || it.repsText != null || it.durationSeconds != null || it.distance != null }
    return if (asks) PlannedLine(exerciseId, name, work, measure, toEntities("")).planText(appLocale) else pluralStringResource(R.plurals.train_sets_count, sets.size, sets.size)
}

private val Rests = listOf(30, 45, 60, 75, 90, 120, 150, 180, 240, 300)

/** Cuánto se descansa entre las series de este ejercicio. */
@Composable
private fun Rest(seconds: Int?, onChange: (Int?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val label = stringResource(R.string.create_rest)
    val usual = stringResource(R.string.create_rest_usual)
    Box {
        LionButton(
            seconds?.let { clockText(it.toLong()) } ?: usual, { open = true }, Modifier.semantics { contentDescription = "$label, ${seconds?.let { clockText(it.toLong()) } ?: usual}" }, LionButtonStyle.Secondary, LionButtonSize.Medium, icon = UiIcons.Timer
        )
        LionDropDownMenu(open, { open = false }) {
            LionDropdownMenuItem(usual, { open = false; onChange(null) }, selected = seconds == null)
            Rests.forEach { LionDropdownMenuItem(clockText(it.toLong()), { open = false; onChange(it) }, selected = it == seconds) }
        }
    }
}

/** Las series, una por línea: su número, que se toca para cambiarle el tipo, y cada cifra en su píldora. */
@Composable
private fun Sets(sets: List<PlannedSet>, measure: Measure, editor: PlannedEditor) {
    var effortFor by remember { mutableStateOf<Int?>(null) }
    sets.forEachIndexed { index, set ->
        val change = { new: PlannedSet -> editor.onSetChange(index, new) }
        Row(Modifier.fillMaxWidth().padding(vertical = LionSpace.x4), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            SetMenu(set, canDelete = sets.size > 1, { change(set.copy(type = it)) }, { editor.onDeleteSet(index) })
            when (measure) {
                Measure.WEIGHT -> { if (set.percent != null) Percent(set, change) { editor.onPercent(false) } else Kilos(set, change, Units.weight) { editor.onPercent(true) }; Reps(set, change) }
                Measure.BODYWEIGHT -> { Reps(set, change); Kilos(set, change, "+${Units.weight}") }
                Measure.TIME -> { Time(set, false, change); Kilos(set, change, "+${Units.weight}") }
                Measure.DISTANCE -> { Distance(set, change); Time(set, true, change) }
            }
            Effort(set.rpe) { effortFor = index }
        }
    }
    effortFor?.let { index ->
        val set = sets.getOrNull(index) ?: return@let
        EffortSheet(set.rpe, { editor.onSetChange(index, set.copy(rpe = it)); effortFor = null }) { effortFor = null }
    }
}

@Composable
private fun RowScope.Kilos(set: PlannedSet, onChange: (PlannedSet) -> Unit, unit: String, onSwap: (() -> Unit)? = null) = FigureSlot(1f) { focus ->
    FigureField(set.weight?.takeIf { it > 0 }?.weightNumber(appLocale).orEmpty(), stringResource(R.string.plan_weight_of, set.number), focus, KeyboardType.Decimal) { onChange(set.copy(weight = it.toKilosOrNull())) }
    if (onSwap != null) SwapUnit(unit, stringResource(R.string.plan_use_percent), onSwap) else FigureUnit(unit)
}

/** El peso, como parte del máximo de entrenamiento. */
@Composable
private fun RowScope.Percent(set: PlannedSet, onChange: (PlannedSet) -> Unit, onSwap: () -> Unit) = FigureSlot(1f) { focus ->
    FigureField(set.percent?.takeIf { it > 0 }?.toString().orEmpty(), stringResource(R.string.plan_percent_of, set.number), focus) { onChange(set.copy(percent = (it.trim().toIntOrNull() ?: 0).coerceIn(0, MostPercent))) }
    SwapUnit("%", stringResource(R.string.plan_use_weight), onSwap)
}

/** En un peso máximo de verdad a veces se pasa del de entrenamiento. */
private const val MostPercent = 120

/** La unidad, que al tocarla cambia por la otra. */
@Composable
private fun SwapUnit(unit: String, label: String, onClick: () -> Unit) = Row(
    Modifier.clip(LionShapes.Pill).clickable(onClickLabel = label, role = Role.Button, onClick = onClick).padding(horizontal = LionSpace.x4, vertical = LionSpace.x6), verticalAlignment = Alignment.CenterVertically
) {
    FigureUnit(unit)
    Icon(UiIcons.ChevronDown, null, Modifier.padding(start = LionSpace.x2).size(LionSpace.x12), LionTheme.colors.TextTertiary)
}

@Composable
private fun RowScope.Reps(set: PlannedSet, onChange: (PlannedSet) -> Unit) = FigureSlot(1f) { focus ->
    FigureField(set.repsMin?.takeIf { it > 0 }?.toString().orEmpty(), stringResource(R.string.plan_reps_min_of, set.number), focus) { onChange(set.copy(repsMin = it.toRepsOrNull())) }
    FigureUnit(stringResource(R.string.create_reps_to))
    FigureField(set.repsMax?.toString().orEmpty(), stringResource(R.string.plan_reps_max_of, set.number), remember { FocusRequester() }) { onChange(set.copy(repsMax = it.toRepsOrNull())) }
}

@Composable
private fun RowScope.Time(set: PlannedSet, inMinutes: Boolean, onChange: (PlannedSet) -> Unit) = FigureSlot(1f) { focus ->
    FigureField(set.durationSeconds?.takeIf { it > 0 }?.let { clockText(it.toLong()) }.orEmpty(), stringResource(R.string.plan_time_of, set.number), focus) { onChange(set.copy(durationSeconds = it.toSecondsOrNull(inMinutes))) }
    if (inMinutes) FigureUnit("min")
}

@Composable
private fun RowScope.Distance(set: PlannedSet, onChange: (PlannedSet) -> Unit) = FigureSlot(1f) { focus ->
    FigureField(set.distance?.takeIf { it > 0 }?.let { (it / 1000).toLocalText(appLocale) }.orEmpty(), stringResource(R.string.plan_distance_of, set.number), focus, KeyboardType.Decimal) {
        onChange(set.copy(distance = it.toDecimalOrNull()?.let { km -> km * 1000 }))
    }
    FigureUnit("km")
}

/** La píldora de una cifra. Tocarla por cualquier sitio lleva al número. */
@Composable
internal fun RowScope.FigureSlot(weight: Float, content: @Composable RowScope.(FocusRequester) -> Unit) {
    val focus = remember { FocusRequester() }
    Row(
        Modifier.weight(weight).height(LionSize.Medium).clip(LionShapes.Pill).background(LionTheme.colors.Track).clickable(remember { MutableInteractionSource() }, indication = null) { focus.requestFocus() }.padding(horizontal = LionSpace.x4),
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x4, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically
    ) { content(focus) }
}

@Composable
internal fun FigureUnit(text: String) = Text(text, style = LionType.control.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextSecondary, maxLines = 1)

/** Un número que se escribe. Mientras se escribe muestra lo tecleado, no el valor ya interpretado. */
@Composable
internal fun FigureField(text: String, description: String, focus: FocusRequester, keyboardType: KeyboardType = KeyboardType.Number, onType: (String) -> Unit) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    var draft by remember { mutableStateOf(TextFieldValue(text)) }
    LaunchedEffect(focused) { if (focused) draft = TextFieldValue(text, TextRange(0, text.length)) }
    val shown = if (focused) draft else TextFieldValue(text)
    val color = if (focused) LionTheme.colors.AccentText else LionTheme.colors.TextPrimary
    val style = LionType.number.copy(textAlign = TextAlign.Center, color = color, fontWeight = FontWeight.Bold)
    BasicTextField(
        value = shown,
        onValueChange = {
            // Una tecla de más no se escribe
            if (!fitsFigure(it.text, keyboardType == KeyboardType.Decimal)) return@BasicTextField
            val typed = it.text != draft.text
            draft = it
            if (typed) onType(it.text)
        },
        singleLine = true, textStyle = style, cursorBrush = SolidColor(LionTheme.colors.AccentText), interactionSource = source,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        modifier = Modifier.width(IntrinsicSize.Min).widthIn(min = LeastFigure).focusRequester(focus).semantics { contentDescription = description },
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.Center) {
                if (shown.text.isEmpty()) Text("–", style = style, color = LionTheme.colors.TextTertiary)
                inner()
            }
        }
    )
}

/** Un número sin escribir también se tiene que poder tocar. */
private val LeastFigure = 16.dp

@Composable
private fun RowScope.Effort(rpe: Float?, onClick: () -> Unit) {
    val color = rpe?.let { effortColor(it) } ?: LionTheme.colors.TextTertiary
    Box(
        Modifier.weight(0.86f).pressable(onClick).height(LionSize.Medium).clip(LionShapes.Pill).background(LionTheme.colors.Track), contentAlignment = Alignment.Center
    ) { Text(rpe?.let { effortText(it) } ?: if (LocalEffortAsRir.current) "RIR –" else "RPE –", style = LionType.control.copy(fontWeight = FontWeight.Bold), color = color, maxLines = 1) }
}

@Composable
private fun SetMenu(set: PlannedSet, canDelete: Boolean, onTypeChange: (SetType) -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    val label = stringResource(R.string.train_set, set.number) + ", " + set.type.toDisplayName()
    Box {
        Box(Modifier.pressable({ open = true }).size(LionSize.Small, LionSize.Medium).semantics { contentDescription = label }, contentAlignment = Alignment.Center) { SetNumber(set) }
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            Eyebrow(stringResource(R.string.train_set_type), Modifier.padding(horizontal = LionSpace.x16, vertical = LionSpace.x8))
            SetType.entries.forEach { type -> LionDropdownMenuItem(type.toDisplayName(), { onTypeChange(type); open = false }, selected = type == set.type) }
            if (canDelete) {
                Hairline()
                LionDropdownMenuItem(stringResource(R.string.train_delete_set), { open = false; onDelete() }, icon = UiIcons.Trash, textColor = LionTheme.colors.NegativeText, iconColor = LionTheme.colors.NegativeText)
            }
        }
    }
}

/** Lo que une a dos ejercicios en superserie, entre uno y otro. Tocarlo los separa. */
@Composable
fun SupersetLink(onUnlink: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.create_unlink)
    val color = LionTheme.colors.AccentText
    Row(
        modifier.pressable(onUnlink).height(LinkHeight).clip(LionShapes.Pill).background(color.copy(alpha = LionVeil.Light).compositeOver(LionTheme.colors.CardBackground)).semantics(mergeDescendants = true) { contentDescription = label }.padding(horizontal = LionSpace.x14),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        Icon(UiIcons.Link, null, tint = color, modifier = Modifier.size(LionIcon.Medium))
        Text(stringResource(R.string.train_superset), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = color)
    }
}

val LinkHeight = 34.dp
