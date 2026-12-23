package com.schwarckstudio.lionfitness.ui.screens.muscles

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.logic.BodyLevel
import com.schwarckstudio.lionfitness.domain.logic.ExerciseSets
import com.schwarckstudio.lionfitness.domain.logic.TrainedSets
import com.schwarckstudio.lionfitness.domain.logic.exercisesFor
import com.schwarckstudio.lionfitness.domain.logic.shades
import com.schwarckstudio.lionfitness.domain.logic.total
import com.schwarckstudio.lionfitness.ui.components.exercises.MiniBody
import com.schwarckstudio.lionfitness.ui.components.exercises.heatOf
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.muscles.setsText
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekDayName

/** Lo alto que se dibuja el cuerpo de cada día. */
private val DayBody = 84.dp

/**
 * La semana en calor: un cuerpo pequeño por día. Tocar uno lo lleva al dibujo de arriba y [onSum] los va sumando ahí de lunes en
 * adelante, para ver cómo se fue llenando la semana.
 */
@Composable
internal fun WeekCard(
    state: MusclesUiState, day: Int?, upTo: Int?, summing: Boolean, shown: List<TrainedSets>,
    onDay: (Int) -> Unit, onSum: () -> Unit, onOlder: () -> Unit, onNewer: () -> Unit, onOpenExercise: (String) -> Unit
) {
    val motion = LionTheme.tokens.motion
    // Todos los días con la misma escala: así se ve cuál fue el más fuerte
    val days = remember(state.sets) {
        val shades = List(7) { index -> state.sets.filter { it.day == index }.shades(BodyLevel.Parts) }
        val most = shades.maxOf { it.values.max() }
        shades.map { one -> one.mapValues { if (most > 0f) heatOf(it.value / most) else 0f } }
    }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(weekText(state), Modifier.weight(1f), style = LionType.title, color = LionTheme.colors.TextPrimary)
            LionIconButton(UiIcons.Back, stringResource(R.string.muscles_older_week), onOlder, size = LionSize.Large, enabled = state.hasOlder)
            LionIconButton(UiIcons.ChevronRight, stringResource(R.string.muscles_newer_week), onNewer, size = LionSize.Large, enabled = state.today == null)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
            days.forEachIndexed { index, heat ->
                DayCell(
                    index, state.sets.filter { it.day == index }.sumOf { it.sets }, { heat[it] ?: 0f },
                    isToday = index == state.today, isAhead = state.today != null && index > state.today,
                    isChosen = if (upTo != null) index <= upTo else index == day, modifier = Modifier.weight(1f)
                ) { onDay(index) }
            }
        }
        Column(Modifier.fillMaxWidth().animateContentSize(spring(motion.slideDamping, motion.slideStiffness))) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                Column(Modifier.weight(1f)) {
                    Text(periodText(state, day, upTo), style = LionType.title, color = LionTheme.colors.TextPrimary)
                    Text(doneText(shown, byExercise = day != null, weekIsEmpty = state.sets.isEmpty()), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                if (state.sets.isNotEmpty()) LionButton(
                    stringResource(if (summing) R.string.muscles_stop else R.string.muscles_sum), onSum, style = LionButtonStyle.Secondary, size = LionButtonSize.Small,
                    icon = if (summing) UiIcons.Pause else UiIcons.Play
                )
            }
            if (day != null) shown.exercisesFor().forEachIndexed { index, exercise ->
                if (index > 0) Hairline()
                val muscles = shown.filter { it.exerciseId == exercise.exerciseId }.total().muscles
                val main = muscles.filterValues { it == muscles.values.max() }.keys
                ExerciseRow(exercise, exercise.counted, main.joinToString(", ") { it.label }.ifEmpty { null }, onOpenExercise)
            }
        }
    }
}

@Composable
private fun DayCell(
    index: Int, sets: Int, heat: (MusclePart) -> Float, isToday: Boolean, isAhead: Boolean, isChosen: Boolean, modifier: Modifier, onClick: () -> Unit
) {
    val colors = LionTheme.colors
    val fill by animateColorAsState(if (isChosen) colors.Cell else colors.Cell.copy(alpha = 0f), tween(LionTheme.tokens.motion.short), label = "day")
    val description = weekDayName(index) + ", " + setsText(sets.toFloat())
    Column(
        modifier.pressable(onClick, enabled = sets > 0, role = Role.Tab).semantics { contentDescription = description; selected = isChosen }
            .clip(LionShapes.Cell).background(fill).padding(vertical = LionSpace.x8).alpha(if (isAhead) 0.4f else 1f),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        Text(
            weekDayLetter(index), Modifier.clearAndSetSemantics { }, style = LionType.label, color = if (isToday || isChosen) colors.TextPrimary else colors.TextTertiary
        )
        MiniBody(heat, Modifier.height(DayBody))
        Text(
            if (sets > 0) sets.toString() else "–", Modifier.clearAndSetSemantics { }, style = LionType.caption, color = if (sets > 0) colors.TextPrimary else colors.TextTertiary
        )
    }
}

/** Un ejercicio y las series que aporta; lleva a su ficha si sigue en el catálogo. */
@Composable
internal fun ExerciseRow(exercise: ExerciseSets, sets: Float, note: String?, onOpen: (String) -> Unit) {
    LionRow(
        exercise.name?.replaceFirstChar { it.uppercase() } ?: stringResource(R.string.report_unknown_exercise), Modifier.padding(horizontal = LionSpace.x4),
        subtitle = note, value = setsText(sets), onClick = if (exercise.name != null) ({ onOpen(exercise.exerciseId) }) else null
    )
}

/** «Martes, Tirón», «De lunes a jueves» o «Toda la semana». */
@Composable
internal fun periodText(state: MusclesUiState, day: Int?, upTo: Int?): String = when {
    upTo == 0 -> weekDayName(0)
    upTo != null -> stringResource(R.string.muscles_days_range, midSentence(weekDayName(0)), midSentence(weekDayName(upTo)))
    day == null -> stringResource(R.string.muscles_whole_week)
    else -> (listOf(weekDayName(day)) + state.workouts[day].distinct()).joinToString(", ")
}

/** En español los días van en minúscula; en inglés, no. */
@Composable
private fun midSentence(day: String): String = if (appLocale.language == "es") day.lowercase(appLocale) else day

/** «13 series en 4 ejercicios»; de más de un día, en cuántos. */
@Composable
private fun doneText(shown: List<TrainedSets>, byExercise: Boolean, weekIsEmpty: Boolean): String {
    if (shown.isEmpty()) return stringResource(if (weekIsEmpty) R.string.muscles_week_empty else R.string.muscles_nothing_yet)
    val days = shown.map { it.day }.toSet().size
    val exercises = shown.map { it.exerciseId }.toSet().size
    return stringResource(
        R.string.muscles_sets_in, setsText(shown.sumOf { it.sets }.toFloat()),
        if (byExercise) pluralStringResource(R.plurals.detail_exercises, exercises, exercises) else pluralStringResource(R.plurals.muscles_days, days, days)
    )
}

/** «Esta semana, 21 dic – 27 dic». Con [short], la de hoy va sin sus días. */
@Composable
internal fun weekText(state: MusclesUiState, short: Boolean = false): String {
    if (short && state.today != null) return stringResource(R.string.muscle_this_week)
    val range = stringResource(R.string.muscles_week_range, state.monday.text("dMMM", appLocale), state.monday.plusDays(6).text("dMMM", appLocale))
    return if (state.today != null) stringResource(R.string.muscles_this_week, range) else range
}
