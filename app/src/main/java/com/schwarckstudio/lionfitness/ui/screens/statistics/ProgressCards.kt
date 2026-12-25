package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Highlight
import com.schwarckstudio.lionfitness.domain.logic.Lift
import com.schwarckstudio.lionfitness.domain.logic.LiftState
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.shortNames
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.workouts.ActivityCalendar
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.figure
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalDate
import kotlin.math.abs

/** Cuántos ejercicios se ven sin pedir más. */
private const val LIFTS_SHOWN = 5

/** Lo que tiene que cambiar un ejercicio para que su línea llene el alto: un 10 % de lo que se levanta. */
private const val LINE_SHARE = 0.1

/** Cada ejercicio en su píldora: quién es, cuánto ha cambiado, cómo ha ido y dónde está. */
@Composable
internal fun StrengthCard(lifts: List<Lift>, onOpenExercise: (String) -> Unit) {
    var showsAll by rememberSaveable { mutableStateOf(false) }
    val motion = LionTheme.tokens.motion
    if (lifts.isEmpty()) return LionPill { Text(stringResource(R.string.stats_lifts_empty), Modifier.padding(horizontal = LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.body) }
    Column(Modifier.fillMaxWidth().animateContentSize(spring(motion.slideDamping, motion.slideStiffness)), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        val names = lifts.associate { it.exercise.exerciseId to it.exercise.displayName() }
        val short = remember(names) { shortNames(names.values.toList()) }
        lifts.take(if (showsAll) lifts.size else LIFTS_SHOWN).forEach { lift ->
            val name = names.getValue(lift.exercise.exerciseId)
            LiftPill(lift, short[name] ?: name) { onOpenExercise(lift.exercise.exerciseId) }
        }
        if (lifts.size > LIFTS_SHOWN) LionButton(
            stringResource(if (showsAll) R.string.stats_lifts_less else R.string.stats_lifts_all, lifts.size), { showsAll = !showsAll }, Modifier.align(Alignment.CenterHorizontally), LionButtonStyle.Secondary, LionButtonSize.Medium
        )
        Text(stringResource(R.string.stats_lifts_note), Modifier.padding(horizontal = LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.caption)
    }
}

@Composable
private fun LiftPill(lift: Lift, name: String, onClick: () -> Unit) {
    LionPill(onClick = onClick) {
        // La figura sale del nombre entero: del corto no siempre se sabe cuál es
        ExerciseMark(lift.exercise.displayName(), lift.exercise.work, kindOf(listOf(lift.exercise.work to 1)).color, size = LionSize.Thumb)
        Column(Modifier.weight(1f).padding(start = LionSpace.x12, end = LionSpace.x8)) {
            PillTitle(name)
            Text(lift.stateText(), style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = lift.state.color(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (lift.points.size > 1) LionSparkline(lift.points.map { it.max }, "", Modifier.width(SparkWidth).height(LionSize.Dot).clearAndSetSemantics {}, days = lift.points.map { it.day.toEpochDay() }, color = lift.state.lineColor())
        Text(lift.figure(appLocale).let { (number, unit) -> figureWithUnit(number, unit) }, Modifier.widthIn(min = LionSize.Tile).padding(start = LionSpace.x8), LionTheme.colors.TextPrimary, style = LionType.number, textAlign = TextAlign.End, maxLines = 1)
    }
}

private val SparkWidth = 54.dp

@Composable
private fun Lift.stateText(): String = when (state) {
    LiftState.New -> stringResource(R.string.lift_new)
    LiftState.Rising -> stringResource(R.string.lift_rising, (change ?: 0.0).localText(1))
    LiftState.Falling -> stringResource(R.string.lift_falling, abs(change ?: 0.0).localText(1))
    LiftState.Steady -> stringResource(R.string.lift_steady)
    LiftState.Stalled -> pluralStringResource(R.plurals.lift_stalled, weeksSinceBest, weeksSinceBest)
}

/** Bajar va neutro: puede ser una descarga o una mala semana, no un error. */
@Composable
private fun LiftState.color(): Color = when (this) {
    LiftState.Rising -> LionTheme.colors.PositiveText
    LiftState.Stalled -> LionTheme.colors.WarningText
    else -> LionTheme.colors.TextSecondary
}

@Composable
private fun LiftState.lineColor(): Color = when (this) {
    LiftState.Rising -> LionTheme.colors.Chart
    LiftState.Stalled -> LionTheme.colors.WarningText
    else -> LionTheme.colors.TextTertiary
}

/** Lo que ha pasado, cada cosa en su píldora y con el color de lo que cuenta. */
@Composable
internal fun HighlightsCard(highlights: List<Highlight>, onOpenExercise: (String) -> Unit, onOpenBody: () -> Unit) {
    val colors = LionTheme.colors
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        highlights.forEach { highlight ->
            val open: (() -> Unit)? = when (highlight) {
                is Highlight.Rising -> ({ onOpenExercise(highlight.lift.exercise.exerciseId) })
                is Highlight.Stalled -> ({ onOpenExercise(highlight.lift.exercise.exerciseId) })
                is Highlight.Records -> ({ onOpenExercise(highlight.last.exerciseId) })
                is Highlight.Resting -> onOpenBody
                is Highlight.WeightAndStrength, is Highlight.Away -> null
            }
            HighlightPill(highlight.icon, highlight.color(), highlight.told(), open)
        }
    }
}

/** Lo que ha pasado, dicho en una frase. */
@Composable
internal fun Highlight.told(): String = when (this) {
    is Highlight.Rising -> stringResource(R.string.insight_rising, lift.exercise.displayName(), (lift.change ?: 0.0).localText(1))
    is Highlight.Stalled -> pluralStringResource(R.plurals.insight_stalled, lift.weeksSinceBest, lift.exercise.displayName(), lift.weeksSinceBest)
    is Highlight.WeightAndStrength -> text()
    is Highlight.Resting -> pluralStringResource(R.plurals.insight_resting, days, zone.label, days)
    is Highlight.Away -> pluralStringResource(R.plurals.insight_away, days, days)
    is Highlight.Records -> pluralStringResource(R.plurals.insight_records, count, count, last.displayName())
}

internal val Highlight.icon: ImageVector
    get() = when (this) { is Highlight.Rising -> UiIcons.Trend; is Highlight.Stalled -> UiIcons.Pause; is Highlight.WeightAndStrength -> UiIcons.Scale; is Highlight.Records -> UiIcons.Trophy; is Highlight.Resting, is Highlight.Away -> UiIcons.Clock }

@Composable
internal fun Highlight.color(): Color = when (this) {
    is Highlight.Rising -> LionTheme.colors.SuccessFill
    is Highlight.WeightAndStrength -> LionTheme.colors.RoutinePush
    is Highlight.Records -> LionTheme.colors.RoutineOchre
    is Highlight.Stalled, is Highlight.Resting, is Highlight.Away -> LionTheme.colors.RoutineLegs
}

@Composable
private fun HighlightPill(icon: ImageVector, color: Color, text: String, onClick: (() -> Unit)? = null) = LionPill(onClick = onClick) {
    IconCircle(icon, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = color)
    Text(text, Modifier.weight(1f).padding(horizontal = LionSpace.x12), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.SemiBold))
    if (onClick != null) Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Small), LionTheme.colors.TextTertiary)
}

/** Menos que esto, en kg o en porcentaje, es seguir igual. */
private const val SAME = 0.5

/** «Bajaste 2,2 kg y tu fuerza subió un 5,8 %». */
@Composable
private fun Highlight.WeightAndStrength.text(): String {
    val kilos = abs(weight).weighed(1)
    val percent = abs(strength).localText(1)
    return stringResource(
        R.string.insight_crossed,
        if (abs(weight) < SAME) stringResource(R.string.insight_weight_same)
        else stringResource(if (weight < 0) R.string.insight_weight_down else R.string.insight_weight_up, kilos),
        if (abs(strength) < SAME) stringResource(R.string.insight_strength_same)
        else stringResource(if (strength < 0) R.string.insight_strength_down else R.string.insight_strength_up, percent)
    )
}

/** Las semanas seguidas, cuántos entrenos por semana y el calendario. */
@Composable
internal fun ConsistencyCard(habit: Habit, today: LocalDate) {
    ActivityCalendar(habit.setsByDay, today) {
        Row(Modifier.padding(bottom = LionSpace.x14), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            StatCell(
                stringResource(R.string.block_streak), habit.streakWeeks.toString(), Modifier.weight(1f),
                unit = pluralStringResource(R.plurals.home_streak_unit, habit.streakWeeks), icon = UiIcons.Flame,
                iconColor = if (habit.streakWeeks > 0) LionTheme.colors.ChartSecond else LionTheme.colors.TextSecondary
            )
            StatCell(
                stringResource(R.string.stats_per_week), habit.perWeek.localText(1), Modifier.weight(1f),
                unit = pluralStringResource(R.plurals.workouts_unit, if (habit.perWeek == 1.0) 1 else 2), icon = UiIcons.Calendar
            )
        }
    }
}
