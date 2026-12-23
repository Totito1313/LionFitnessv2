package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.Highlight
import com.schwarckstudio.lionfitness.domain.logic.Lift
import com.schwarckstudio.lionfitness.domain.logic.LiftState
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.workouts.ActivityCalendar
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import java.time.LocalDate
import kotlin.math.abs

/** Cuántos ejercicios se ven sin pedir más. */
private const val LIFTS_SHOWN = 5

/** Lo que tiene que cambiar un ejercicio para que su línea llene el alto: un 10 % de lo que se levanta. */
private const val LINE_SHARE = 0.1

/** Los ejercicios con peso, uno por fila: hacia dónde van y lo que se podría levantar hoy. */
@Composable
internal fun StrengthCard(lifts: List<Lift>, onOpenExercise: (String) -> Unit) {
    var showsAll by rememberSaveable { mutableStateOf(false) }
    val motion = LionTheme.tokens.motion
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
        if (lifts.isEmpty()) {
            Text(
                stringResource(R.string.stats_lifts_empty), Modifier.padding(vertical = LionSpace.x10), style = LionType.body, color = LionTheme.colors.TextSecondary
            )
            return@LionCard
        }
        Column(Modifier.fillMaxWidth().animateContentSize(spring(motion.slideDamping, motion.slideStiffness))) {
            lifts.take(if (showsAll) lifts.size else LIFTS_SHOWN).forEachIndexed { index, lift ->
                if (index > 0) Hairline()
                LiftRow(lift) { onOpenExercise(lift.exercise.exerciseId) }
            }
        }
        if (lifts.size > LIFTS_SHOWN) LionButton(
            stringResource(if (showsAll) R.string.stats_lifts_less else R.string.stats_lifts_all, lifts.size), { showsAll = !showsAll },
            Modifier.align(Alignment.CenterHorizontally), style = LionButtonStyle.Link, size = LionButtonSize.Small
        )
        Hairline()
        Text(
            stringResource(R.string.stats_lifts_note), Modifier.padding(vertical = LionSpace.x10), style = LionType.caption, color = LionTheme.colors.TextSecondary
        )
    }
}

@Composable
private fun LiftRow(lift: Lift, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).heightIn(min = LionSize.Row).padding(vertical = LionSpace.x8)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                lift.exercise.displayName(), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Text(lift.stateText(), style = LionType.secondary, color = lift.state.color())
        }
        // Lo que dibuja ya lo dice el texto de al lado
        LionSparkline(
            lift.points.map { it.max }, "", Modifier.width(LionSize.Tile).height(LionSize.Small).clearAndSetSemantics { },
            days = lift.points.map { it.day.toEpochDay() }, color = lift.state.lineColor(), least = lift.now * LINE_SHARE
        )
        Text(
            figureWithUnit(lift.now.localText(0), "kg"), Modifier.widthIn(min = LionSize.Tile), style = LionType.stat, color = LionTheme.colors.TextPrimary,
            textAlign = TextAlign.End, maxLines = 1
        )
    }
}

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

/** Lo más importante que ha pasado, dicho con frases. */
@Composable
internal fun HighlightsCard(highlights: List<Highlight>, onOpenExercise: (String) -> Unit, onOpenBody: () -> Unit) {
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
        highlights.forEachIndexed { index, highlight ->
            if (index > 0) Hairline()
            when (highlight) {
                is Highlight.Rising -> HighlightRow(
                    UiIcons.Trend, LionTheme.colors.PositiveText,
                    stringResource(R.string.insight_rising, highlight.lift.exercise.displayName(), (highlight.lift.change ?: 0.0).localText(1))
                ) { onOpenExercise(highlight.lift.exercise.exerciseId) }
                is Highlight.Stalled -> HighlightRow(
                    UiIcons.Pause, LionTheme.colors.WarningText,
                    pluralStringResource(R.plurals.insight_stalled, highlight.lift.weeksSinceBest, highlight.lift.exercise.displayName(), highlight.lift.weeksSinceBest)
                ) { onOpenExercise(highlight.lift.exercise.exerciseId) }
                is Highlight.WeightAndStrength -> HighlightRow(UiIcons.Scale, LionTheme.colors.InfoText, highlight.text())
                is Highlight.Resting -> HighlightRow(
                    UiIcons.Clock, LionTheme.colors.WarningText, pluralStringResource(R.plurals.insight_resting, highlight.days, highlight.zone.label, highlight.days), onOpenBody
                )
                is Highlight.Away -> HighlightRow(UiIcons.Clock, LionTheme.colors.WarningText, pluralStringResource(R.plurals.insight_away, highlight.days, highlight.days))
                is Highlight.Records -> HighlightRow(
                    UiIcons.Trophy, LionTheme.colors.GoldText,
                    pluralStringResource(R.plurals.insight_records, highlight.count, highlight.count, highlight.last.displayName())
                ) { onOpenExercise(highlight.last.exerciseId) }
            }
        }
    }
}

@Composable
private fun HighlightRow(icon: ImageVector, color: Color, text: String, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier)
            .heightIn(min = LionSize.Row).padding(vertical = LionSpace.x8),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        IconCircle(icon, color = color)
        Text(text, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
    }
}

/** Menos que esto, en kg o en porcentaje, es seguir igual. */
private const val SAME = 0.5

/** «Bajaste 2,2 kg y tu fuerza subió un 5,8 %». */
@Composable
private fun Highlight.WeightAndStrength.text(): String {
    val kilos = abs(weight).localText(1)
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

/** Esos kilos, comparados con algo que se puede imaginar. Nada si no llegan ni a lo más ligero. */
@Composable
internal fun HeavyNote(kilos: Double, modifier: Modifier = Modifier) {
    val (thing, count) = HeavyThing.of(kilos) ?: return
    Column(modifier.fillMaxWidth()) {
        Spacer(Modifier.height(LionSpace.x14))
        Hairline()
        Spacer(Modifier.height(LionSpace.x12))
        Text(pluralStringResource(thing.count, count, count), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
        Text(stringResource(thing.note, thing.kilos.localText(0)), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}

@get:PluralsRes
private val HeavyThing.count: Int
    get() = when (this) {
        HeavyThing.Lion -> R.plurals.heavy_lions
        HeavyThing.Car -> R.plurals.heavy_cars
        HeavyThing.Elephant -> R.plurals.heavy_elephants
        HeavyThing.Whale -> R.plurals.heavy_whales
        HeavyThing.Plane -> R.plurals.heavy_planes
        HeavyThing.Tower -> R.plurals.heavy_towers
    }

@get:StringRes
private val HeavyThing.note: Int
    get() = when (this) {
        HeavyThing.Lion -> R.string.heavy_lion_note
        HeavyThing.Car -> R.string.heavy_car_note
        HeavyThing.Elephant -> R.string.heavy_elephant_note
        HeavyThing.Whale -> R.string.heavy_whale_note
        HeavyThing.Plane -> R.string.heavy_plane_note
        HeavyThing.Tower -> R.string.heavy_tower_note
    }
