package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCalendar
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.LionTimeWheel
import com.schwarckstudio.lionfitness.ui.components.kit.OpenArrow
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.routines.creation.EditorScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.creation.FigureField
import com.schwarckstudio.lionfitness.ui.components.routines.creation.FigureSlot
import com.schwarckstudio.lionfitness.ui.components.routines.creation.FigureUnit
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.screens.training.components.color as typeColor
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toKilosOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.toRepsOrNull
import com.schwarckstudio.lionfitness.util.toSecondsOrNull
import com.schwarckstudio.lionfitness.util.weightNumber
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Corregir un entreno guardado. */
@Composable
fun EditWorkoutScreen(workoutId: String, viewModel: EditWorkoutViewModel = hiltViewModel()) {
    val navigator = LocalNavigator.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(workoutId) { viewModel.open(workoutId) }
    DisposableEffect(workoutId) { onDispose(viewModel::close) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    var choosingDay by rememberSaveable { mutableStateOf(false) }
    val look = remember(state.exercises, state.ownColor) { RoutineLook("", state.name, ownColor = state.ownColor, exercises = state.exercises.map { one -> PlannedLine(one.id, one.name, one.work, one.measure, one.sets.map { RoutineSetEntity(routineId = "", exerciseId = one.id, setNumber = it.setNumber, type = it.type) }) }) }
    if (choosingDay) WhenSheet(state, viewModel::change) { choosingDay = false }
    EditorScaffold(
        title = stringResource(R.string.log_edit_title), saveText = stringResource(R.string.common_save), missing = if (state.name.isBlank()) stringResource(R.string.editor_missing_name) else null, isSaving = state.isSaving || !state.isReady,
        onSave = { viewModel.save { navigator.back() } }, onClose = { navigator.back() }
    ) { padding ->
        if (!state.isReady) return@EditorScaffold
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            item(key = "name") {
                LionPill {
                    RoutineMedal(look)
                    val name = stringResource(R.string.editor_routine_name_hint)
                    BasicTextField(
                        state.name, { text -> viewModel.change { copy(name = text) } }, Modifier.weight(1f).padding(horizontal = LionSpace.x12).semantics { contentDescription = name }, singleLine = true,
                        textStyle = LionType.title.copy(color = LionTheme.colors.TextPrimary, fontWeight = FontWeight.Bold), cursorBrush = SolidColor(LionTheme.colors.AccentText), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done)
                    )
                    Icon(UiIcons.Edit, null, tint = LionTheme.colors.TextSecondary, modifier = Modifier.size(LionIcon.Row))
                }
            }
            item(key = "when") {
                LionPill(onClick = { choosingDay = true }) {
                    val time = state.time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(appLocale))
                    PillHeader(state.day.text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() }, "$time, ${durationText(state.minutes * 60L)}", leading = { IconCircle(UiIcons.Calendar, size = LionSize.Thumb) }, trailing = { Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Medium)) })
                }
            }
            items(state.exercises, key = { it.id }) { exercise ->
                val locale = appLocale
                LionPill(
                    opened == exercise.id, { opened = if (opened == exercise.id) null else exercise.id }, Modifier.animateItem(),
                    header = {
                        PillHeader(exercise.name, exercise.sets.joinToString(", ") { it.mark.text(locale) }, leading = { ExerciseMark(exercise.name, exercise.work, look.color, size = LionSize.Thumb) }, trailing = { OpenArrow(opened == exercise.id) })
                    }
                ) {
                    Column(Modifier.fillMaxWidth().clip(LionShapes.Cell).background(LionTheme.colors.Cell).padding(horizontal = LionSpace.x10, vertical = LionSpace.x8)) {
                        exercise.sets.forEachIndexed { index, set -> DoneSet(index, set, exercise.measure, { viewModel.setSet(exercise.id, index, it) }) { viewModel.removeSet(exercise.id, index) } }
                        LionButton(stringResource(R.string.create_set), { viewModel.addSet(exercise.id) }, Modifier.padding(top = LionSpace.x4), LionButtonStyle.Secondary, LionButtonSize.Medium, icon = UiIcons.Plus)
                    }
                }
            }
        }
    }
}

@Composable
private fun DoneSet(index: Int, set: WorkoutSetEntity, measure: Measure, onChange: (WorkoutSetEntity) -> Unit, onRemove: () -> Unit) {
    val number = index + 1
    Row(Modifier.fillMaxWidth().padding(vertical = LionSpace.x4), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Text(number.toString(), Modifier.width(LionSize.Dot), if (set.type == SetType.NORMAL) LionTheme.colors.TextSecondary else set.type.typeColor(), style = LionType.control.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
        if (measure == Measure.DISTANCE) FigureSlot(1f) { focus ->
            FigureField(set.distance?.takeIf { it > 0 }?.let { (it / 1000).toLocalText(appLocale) }.orEmpty(), stringResource(R.string.plan_distance_of, number), focus, KeyboardType.Decimal) { onChange(set.copy(distance = it.toDecimalOrNull()?.let { km -> km * 1000 })) }
            FigureUnit("km")
        } else FigureSlot(1f) { focus ->
            FigureField(set.weight.takeIf { it > 0 }?.weightNumber(appLocale).orEmpty(), stringResource(R.string.plan_weight_of, number), focus, KeyboardType.Decimal) { onChange(set.copy(weight = it.toKilosOrNull() ?: 0.0)) }
            FigureUnit(if (measure == Measure.WEIGHT) Units.weight else "+${Units.weight}")
        }
        if (measure.hasReps) FigureSlot(1f) { focus ->
            FigureField(set.reps.takeIf { it > 0 }?.toString().orEmpty(), stringResource(R.string.plan_reps_of, number), focus) { onChange(set.copy(reps = it.toRepsOrNull() ?: 0)) }
            FigureUnit("reps")
        } else FigureSlot(1f) { focus ->
            FigureField(set.timeDuration?.takeIf { it > 0 }?.let { clockText(it.toLong()) }.orEmpty(), stringResource(R.string.plan_time_of, number), focus) { onChange(set.copy(timeDuration = it.toSecondsOrNull(measure == Measure.DISTANCE))) }
        }
        LionIconButton(UiIcons.Trash, stringResource(R.string.train_delete_set), onRemove, size = LionSize.Medium, background = Color.Transparent, tint = LionTheme.colors.TextSecondary)
    }
}

/** El día, la hora y lo que duró. */
@Composable
private fun WhenSheet(state: EditWorkoutState, onChange: (EditWorkoutState.() -> EditWorkoutState) -> Unit, onDismiss: () -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.log_when)) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        LionCalendar(state.day, { onChange { copy(day = it) } }, LocalDate.now(), to = LocalDate.now())
        LionTimeWheel(state.time, { onChange { copy(time = it) } })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.routine_duration_label), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body)
            LionStepper(state.minutes, { onChange { copy(minutes = it) } }, 1..MostMinutes, stringResource(R.string.routine_duration_label), unit = "min")
        }
        LionButton(stringResource(R.string.share_ink_done), onDismiss, Modifier.fillMaxWidth())
    }
}

private const val MostMinutes = 480
