package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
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
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.training.components.EffortSheet
import com.schwarckstudio.lionfitness.ui.screens.training.components.color
import com.schwarckstudio.lionfitness.ui.screens.training.components.effortColor
import com.schwarckstudio.lionfitness.ui.screens.training.components.effortText
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.setText
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.toSecondsOrNull

/** Una serie planificada: a qué se apunta. Qué cifras cuentan depende de en qué se mida el ejercicio. */
data class PlannedSet(
    val number: Int,
    val type: SetType = SetType.NORMAL,
    val weight: Double? = null,
    val repsMin: Int? = null,
    /** Con un máximo mayor que el mínimo es un rango ("8-12"); sin él, un número fijo. */
    val repsMax: Int? = null,
    val rpe: Float? = null,
    /** El tiempo a aguantar o, si es de distancia, en el que hacerla. */
    val durationSeconds: Int? = null,
    /** En metros. */
    val distance: Double? = null,
    // No se edita aquí, pero no se puede perder al guardar
    val restSeconds: Int? = null
) {
    val repsType: RepsTargetType get() = if (repsRange != null) RepsTargetType.RANGE else RepsTargetType.FIXED
    private val repsRange: Int? get() = repsMax?.takeIf { it > (repsMin ?: 0) }
    val repsText: String? get() = when {
        repsMin == null || repsMin == 0 -> repsRange?.toString()
        repsRange != null -> "$repsMin-$repsRange"
        else -> repsMin.toString()
    }
}

/** Lo que se planificó en una serie, para enseñarlo o editarlo. */
internal fun RoutineSetEntity.toPlannedSet(number: Int) = PlannedSet(
    number = number,
    type = type,
    weight = targetWeight?.takeIf { it > 0 },
    repsMin = repsMin.takeIf { it > 0 },
    repsMax = repsMax,
    rpe = targetRpe,
    durationSeconds = timeDuration,
    distance = distance
)

data class PlannedExercise(
    val name: String,
    val muscleGroup: String = "",
    val gifUrl: String? = null,
    val localMediaPath: String? = null,
    val measure: Measure = Measure.WEIGHT,
    val sets: List<PlannedSet> = emptyList(),
    val work: BodyWork? = null
)

/** Lo que se puede cambiar de un ejercicio al crear o editar una rutina. */
class PlannedExerciseEditor(
    val onSetChange: (index: Int, PlannedSet) -> Unit,
    val onAddSet: () -> Unit,
    val onDeleteSet: (index: Int) -> Unit,
    val onRemoveExercise: () -> Unit,
    /** Superserie con el de abajo. Null si no hay con quién, o si ya van juntos. */
    val onLink: (() -> Unit)? = null,
    /** Null si no está en una superserie. */
    val onUnlink: (() -> Unit)? = null
)

/**
 * Un ejercicio de una rutina con sus series. Con [editor] se edita; sin él se lee.
 * [dragHandle] es el modificador que hace arrastrable el asa.
 */
@Composable
fun RoutineExerciseCard(
    exercise: PlannedExercise,
    modifier: Modifier = Modifier,
    editor: PlannedExerciseEditor? = null,
    dragHandle: Modifier? = null,
    onClick: (() -> Unit)? = null
) {
    var expanded by rememberSaveable { mutableStateOf(editor != null) }
    LionCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x12)) {
        Row(
            modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseThumb(exercise.gifUrl, exercise.localMediaPath, exercise.muscleGroup, size = LionSize.Thumb, work = exercise.work)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(
                    text = exercise.name,
                    style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
                    color = LionTheme.colors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(
                        pluralStringResource(R.plurals.train_sets_count, exercise.sets.size, exercise.sets.size),
                        MuscleGroup.labelOf(exercise.muscleGroup)
                    ).filter { it.isNotBlank() }.joinToString("  ·  "),
                    style = LionType.secondary,
                    color = LionTheme.colors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (dragHandle != null) {
                Box(dragHandle.size(LionSize.Medium), contentAlignment = Alignment.Center) {
                    Icon(UiIcons.Drag, stringResource(R.string.plan_reorder), tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Row))
                }
            }
            LionIconButton(
                icon = UiIcons.ChevronDown,
                contentDescription = stringResource(if (expanded) R.string.plan_collapse else R.string.plan_expand),
                onClick = { expanded = !expanded },
                size = LionSize.Small,
                expanded = expanded
            )
        }
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(top = LionSpace.x10)) {
                if (editor == null) ReadOnlySets(exercise.sets) else EditableSets(exercise.sets, exercise.measure, editor)
            }
        }
    }
}

@Composable
internal fun ReadOnlySets(sets: List<PlannedSet>) {
    sets.forEach { set ->
        Row(Modifier.fillMaxWidth().heightIn(min = 38.dp), verticalAlignment = Alignment.CenterVertically) {
            SetNumber(set, Modifier.width(52.dp))
            Spacer(Modifier.width(LionSpace.x12))
            Text(
                text = setText(appLocale, set.weight, set.repsText, set.durationSeconds, set.distance).ifEmpty { "—" },
                style = LionType.number,
                color = LionTheme.colors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            if (set.type != SetType.NORMAL) LionTag(set.type.toDisplayName(), color = set.type.color())
            if (set.rpe != null) {
                Text(
                    effortText(set.rpe),
                    style = LionType.caption,
                    color = LionTheme.colors.TextSecondary,
                    modifier = Modifier.padding(start = LionSpace.x8)
                )
            }
            Spacer(Modifier.width(LionSpace.x4))
        }
    }
}

@Composable
private fun SetNumber(set: PlannedSet, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.size(LionSize.Dot).background(set.type.color().copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
            Text(
                text = set.number.toString(),
                style = LionType.caption.copy(fontWeight = FontWeight.SemiBold),
                color = set.type.color()
            )
        }
    }
}

// Columnas de la tabla editable: serie, sus cifras (dos, según en qué se mida) y esfuerzo
private val SetColumn = 52.dp
private val EffortColumn = 52.dp

/** Una columna de la tabla: su título, lo que ocupa y la casilla de cada serie. */
private class PlanColumn(@StringRes val title: Int, val weight: Float, val cell: @Composable (PlannedSet, (PlannedSet) -> Unit, Modifier) -> Unit)

private fun columns(measure: Measure): List<PlanColumn> {
    val extra = PlanColumn(R.string.train_extra_weight_label, 1f) { set, change, modifier -> WeightCell(set, change, modifier) }
    val reps = PlanColumn(R.string.plan_reps_range, 1.7f) { set, change, modifier -> RepsCell(set, change, modifier) }
    return when (measure) {
        Measure.WEIGHT -> listOf(PlanColumn(R.string.train_weight_label, 1f, extra.cell), reps)
        Measure.BODYWEIGHT -> listOf(reps, extra)
        Measure.TIME -> listOf(PlanColumn(R.string.train_time_label, 1f) { set, change, modifier -> TimeCell(set, false, change, modifier) }, extra)
        Measure.DISTANCE -> listOf(
            PlanColumn(R.string.train_distance_label, 1f) { set, change, modifier -> DistanceCell(set, change, modifier) },
            PlanColumn(R.string.train_minutes_label, 1f) { set, change, modifier -> TimeCell(set, true, change, modifier) }
        )
    }
}

@Composable
private fun WeightCell(set: PlannedSet, onChange: (PlannedSet) -> Unit, modifier: Modifier) = PlanField(
    text = set.weight?.takeIf { it > 0 }?.toLocalText(appLocale) ?: "",
    description = stringResource(R.string.plan_weight_of, set.number),
    keyboardType = KeyboardType.Decimal,
    modifier = modifier
) { onChange(set.copy(weight = it.toDecimalOrNull())) }

@Composable
private fun RepsCell(set: PlannedSet, onChange: (PlannedSet) -> Unit, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        PlanField(
            text = set.repsMin?.takeIf { it > 0 }?.toString() ?: "",
            description = stringResource(R.string.plan_reps_min_of, set.number),
            modifier = Modifier.weight(1f)
        ) { onChange(set.copy(repsMin = it.toIntOrNull())) }
        Text("–", style = LionType.body, color = LionTheme.colors.TextTertiary)
        PlanField(
            text = set.repsMax?.toString() ?: "",
            description = stringResource(R.string.plan_reps_max_of, set.number),
            modifier = Modifier.weight(1f)
        ) { onChange(set.copy(repsMax = it.toIntOrNull())) }
    }
}

@Composable
private fun TimeCell(set: PlannedSet, inMinutes: Boolean, onChange: (PlannedSet) -> Unit, modifier: Modifier) = PlanField(
    text = set.durationSeconds?.takeIf { it > 0 }?.let { clockText(it.toLong()) } ?: "",
    description = stringResource(R.string.plan_time_of, set.number),
    modifier = modifier
) { onChange(set.copy(durationSeconds = it.toSecondsOrNull(inMinutes))) }

@Composable
private fun DistanceCell(set: PlannedSet, onChange: (PlannedSet) -> Unit, modifier: Modifier) = PlanField(
    text = set.distance?.takeIf { it > 0 }?.let { (it / 1000).toLocalText(appLocale) } ?: "",
    description = stringResource(R.string.plan_distance_of, set.number),
    keyboardType = KeyboardType.Decimal,
    modifier = modifier
) { onChange(set.copy(distance = it.toDecimalOrNull()?.let { km -> km * 1000 })) }

@Composable
private fun EditableSets(sets: List<PlannedSet>, measure: Measure, editor: PlannedExerciseEditor) {
    var effortFor by remember { mutableStateOf<Int?>(null) }
    val columns = remember(measure) { columns(measure) }

    Row(Modifier.fillMaxWidth().padding(bottom = LionSpace.x6), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        ColumnLabel(stringResource(R.string.plan_set), Modifier.width(SetColumn))
        columns.forEach { ColumnLabel(stringResource(it.title), Modifier.weight(it.weight)) }
        ColumnLabel(if (LocalEffortAsRir.current) "RIR" else "RPE", Modifier.width(EffortColumn))
    }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        sets.forEachIndexed { index, set ->
            val change = { new: PlannedSet -> editor.onSetChange(index, new) }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
                SetMenu(set, canDelete = sets.size > 1, { change(set.copy(type = it)) }, { editor.onDeleteSet(index) })
                columns.forEach { it.cell(set, change, Modifier.weight(it.weight)) }
                EffortCell(set.rpe, Modifier.width(EffortColumn)) { effortFor = index }
            }
        }
    }
    Spacer(Modifier.height(LionSpace.x6))
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        LionButton(
            text = stringResource(R.string.train_add_set),
            onClick = editor.onAddSet,
            style = LionButtonStyle.Ghost,
            size = LionButtonSize.Medium,
            icon = UiIcons.Plus,
            modifier = Modifier.weight(1f)
        )
        SupersetButton(editor.onLink, editor.onUnlink)
        LionIconButton(
            icon = UiIcons.Trash,
            contentDescription = stringResource(R.string.plan_remove_exercise),
            onClick = editor.onRemoveExercise,
            background = LionTheme.colors.NegativeText.copy(alpha = 0.15f),
            tint = LionTheme.colors.NegativeText
        )
    }

    effortFor?.let { index ->
        val set = sets.getOrNull(index) ?: return@let
        EffortSheet(
            current = set.rpe,
            onSelect = { editor.onSetChange(index, set.copy(rpe = it)); effortFor = null },
            onDismiss = { effortFor = null }
        )
    }
}

@Composable
private fun SupersetButton(onLink: (() -> Unit)?, onUnlink: (() -> Unit)?) {
    if (onLink == null && onUnlink == null) return
    var open by remember { mutableStateOf(false) }
    val choose = { action: () -> Unit -> open = false; action() }
    Box {
        LionIconButton(
            icon = UiIcons.Layers,
            contentDescription = stringResource(R.string.train_superset),
            onClick = { open = true },
            background = if (onUnlink != null) LionTheme.colors.PurpleText.copy(alpha = 0.15f) else null,
            tint = if (onUnlink != null) LionTheme.colors.PurpleText else LionTheme.colors.TextPrimary
        )
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            onLink?.let { LionDropdownMenuItem(stringResource(R.string.train_superset_link), { choose(it) }, icon = UiIcons.Layers) }
            onUnlink?.let { LionDropdownMenuItem(stringResource(R.string.train_superset_unlink), { choose(it) }, icon = UiIcons.Undo) }
        }
    }
}

@Composable
private fun ColumnLabel(text: String, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) { Eyebrow(text) }
}

@Composable
private fun SetMenu(set: PlannedSet, canDelete: Boolean, onTypeChange: (SetType) -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    val label = stringResource(R.string.train_set, set.number) + ", " + set.type.toDisplayName()
    Box {
        Row(
            modifier = Modifier
                .pressable({ open = true })
                .size(SetColumn, 44.dp)
                .semantics { contentDescription = label },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            SetNumber(set)
            Spacer(Modifier.width(LionSpace.x4))
            Icon(UiIcons.ChevronDown, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(10.dp))
        }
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
private fun EffortCell(rpe: Float?, modifier: Modifier, onClick: () -> Unit) {
    val color = rpe?.let { effortColor(it) } ?: LionTheme.colors.TextTertiary
    Box(
        modifier = modifier
            .pressable(onClick)
            .height(LionSize.Large)
            .clip(LionShapes.Field)
            .background(if (rpe == null) LionTheme.colors.Cell else color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Text(rpe?.let { if (LocalEffortAsRir.current) 10 - it else it }?.toDouble()?.localText(1) ?: "—", style = LionType.number, color = color)
    }
}

/** Una casilla de la tabla. Mientras se escribe muestra lo tecleado, no el valor ya interpretado. */
@Composable
private fun PlanField(
    text: String,
    description: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
    onType: (String) -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    var draft by remember { mutableStateOf(TextFieldValue(text)) }
    LaunchedEffect(focused) {
        if (focused) draft = TextFieldValue(text, TextRange(0, text.length))
    }
    val shown = if (focused) draft else TextFieldValue(text)
    val background by animateColorAsState(
        if (focused) LionTheme.colors.InfoText.copy(alpha = 0.12f) else LionTheme.colors.Cell, label = "planField"
    )
    val style = LionType.number.copy(textAlign = TextAlign.Center, color = LionTheme.colors.TextPrimary)
    BasicTextField(
        value = shown,
        onValueChange = {
            val typed = it.text != draft.text
            draft = it
            if (typed) onType(it.text)
        },
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(LionTheme.colors.TextPrimary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        interactionSource = source,
        modifier = modifier.semantics { contentDescription = description },
        decorationBox = { inner ->
            Box(
                Modifier.fillMaxWidth().height(LionSize.Large).clip(LionShapes.Field).background(background).padding(horizontal = LionSpace.x4),
                contentAlignment = Alignment.Center
            ) {
                if (shown.text.isEmpty()) Text("—", style = style, color = LionTheme.colors.TextTertiary)
                inner()
            }
        }
    )
}
