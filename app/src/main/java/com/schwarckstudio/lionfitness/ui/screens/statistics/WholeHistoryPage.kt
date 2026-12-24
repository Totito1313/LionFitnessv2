package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.Milestone
import com.schwarckstudio.lionfitness.domain.logic.WholeHistory
import com.schwarckstudio.lionfitness.domain.logic.strengthChange
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.ui.components.blocks.StrengthWidget
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionHint
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTimeline
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.TimelineEntry
import com.schwarckstudio.lionfitness.ui.components.workouts.VehicleDrawing
import com.schwarckstudio.lionfitness.ui.components.workouts.countText
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.components.workouts.drawingRatio
import com.schwarckstudio.lionfitness.ui.components.workouts.isDrawn
import com.schwarckstudio.lionfitness.ui.components.workouts.vehicleColors
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle

/** Todo lo entrenado desde el primer día: cuánto, qué meses y lo que ha ido pasando. */
@Composable
internal fun WholeHistoryPage(history: WholeHistory, state: StatisticsUiState, years: List<Int>, padding: PaddingValues) {
    val navigator = LocalNavigator.current
    val list = rememberLazyListState()
    LazyColumn(Modifier.fillMaxSize(), list, contentPadding = padding, verticalArrangement = Arrangement.spacedBy(LionTheme.tokens.card.gap.dp)) {
        item(key = "hint") { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { LionHint("progress_all", stringResource(R.string.history_hint_title), stringResource(R.string.history_hint_text), Modifier.fillMaxWidth(0.72f), tail = 0.84f) } }
        item(key = "total") { Total(history) }
        item(key = "months") { Months(history) }
        items(years, key = { "year $it" }) { year ->
            LionPill(onClick = { navigator.navigate(Screen.Year(year)) }) {
                IconCircle(UiIcons.Trophy, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = LionTheme.colors.RoutineOchre)
                Column(Modifier.weight(1f).padding(horizontal = LionSpace.x14)) {
                    PillTitle(stringResource(R.string.year_title, year))
                    Text(stringResource(R.string.year_note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Small), LionTheme.colors.TextTertiary)
            }
        }
        item(key = "strength") { StrengthWidget(BlockSize.Wide, state.lifts.strengthChange(), state.strength, state.lifts, isChart = true, told = stringResource(R.string.history_since_start)) { state.lifts.firstOrNull()?.let { navigator.navigate(Screen.ExerciseDetail(it.exercise.exerciseId)) } } }
        item(key = "story") {
            LionCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.history_story), Modifier.padding(bottom = LionSpace.x4), LionTheme.colors.TextPrimary, style = LionType.title)
                LionTimeline(history.milestones.map { it.entry(navigator::navigate) })
            }
        }
    }
}

@Composable
private fun Total(history: WholeHistory) {
    val colors = LionTheme.colors
    val heavy = HeavyThing.of(history.kilos)
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x20)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.history_since, history.since.text("dMMMMy", appLocale)), style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = colors.TextSecondary)
                BasicText(
                    pluralStringResource(R.plurals.share_total_workouts_short, history.workouts, history.workouts), style = LionType.display.copy(color = colors.TextPrimary), maxLines = 1,
                    autoSize = TextAutoSize.StepBased(LionType.section.fontSize, LionType.display.fontSize)
                )
            }
            if (heavy != null && heavy.first.isDrawn) repeat(if (heavy.first.drawingRatio < 1f) heavy.second.coerceAtMost(MostDrawn) else 1) {
                VehicleDrawing(heavy.first, vehicleColors(), if (heavy.first.drawingRatio < 1f) Modifier.height(DrawingHeight) else Modifier.width(DrawingWidth))
            }
        }
        val kilos = stringResource(R.string.log_kilos, history.kilos.localText(0))
        Text(heavy?.let { (thing, count) -> "$kilos: ${thing.countText(count).replaceFirstChar { it.lowercase() }}" } ?: kilos, Modifier.padding(top = LionSpace.x4), colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Bold))
        Text(stringResource(R.string.history_time, durationText(history.seconds)), style = LionType.secondary, color = colors.TextSecondary)
    }
}

private const val MostDrawn = 3
private val DrawingHeight = 96.dp
private val DrawingWidth = 132.dp

/** Un año por fila y un mes por columna, más oscuro cuanto más se levantó. */
@Composable
private fun Months(history: WholeHistory) {
    val colors = LionTheme.colors
    val levels = listOf(colors.HeatLevel1, colors.HeatLevel2, colors.HeatLevel3, colors.HeatLevel4)
    val years = history.months.keys.map { it.year }.distinct().sortedDescending().take(MostYears).reversed()
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Text(stringResource(R.string.history_each_month), Modifier.padding(bottom = LionSpace.x2), colors.TextPrimary, style = LionType.title)
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Spacer(Modifier.width(YearWidth))
            (1..12).forEach { Text(Month.of(it).getDisplayName(TextStyle.NARROW, appLocale), Modifier.weight(1f), colors.TextSecondary, style = LionType.caption, textAlign = TextAlign.Center) }
        }
        years.forEach { year ->
            Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(year.toString(), Modifier.width(YearWidth), colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold))
                (1..12).forEach { month -> Box(Modifier.weight(1f).height(MonthHeight).clip(LionShapes.Tile).background(history.months[YearMonth.of(year, month)]?.let { levels[it - 1] } ?: colors.Cell)) }
            }
        }
    }
}

private const val MostYears = 6
private val YearWidth = 42.dp
private val MonthHeight = 30.dp

/** Una de las cosas que pasaron, con lo que la enseña entera si la hay. */
@Composable
private fun Milestone.entry(onOpen: (Screen) -> Unit): TimelineEntry {
    val (title, note) = told()
    val screen = when (this) {
        is Milestone.First -> Screen.WorkoutDetail(report.id)
        is Milestone.Record -> Screen.ExerciseDetail(exercise.exerciseId)
        is Milestone.Lifted -> Screen.ExerciseDetail(lift.exercise.exerciseId)
        else -> null
    }
    val date = if (this is Milestone.Streak && isNow) stringResource(R.string.history_now) else day.text("dMMMy", appLocale).replace(".", "")
    return TimelineEntry(title, date, note, onClick = screen?.let { { onOpen(it) } }, mark = { MilestoneMark(this) })
}

@Composable
private fun MilestoneMark(milestone: Milestone) {
    val colors = LionTheme.colors
    @Composable
    fun Circle(icon: ImageVector, color: Color) = IconCircle(icon, color = colors.OnDark, size = LionSize.Large, background = color)
    when (milestone) {
        is Milestone.Record -> ExerciseMark(milestone.exercise.displayName(), milestone.exercise.work, colors.RoutineOchre)
        is Milestone.Lifted -> ExerciseMark(milestone.lift.exercise.displayName(), milestone.lift.exercise.work, colors.RoutinePush)
        is Milestone.Streak -> Circle(UiIcons.Flame, colors.RoutineLegs)
        is Milestone.Kilos -> Circle(UiIcons.Weight, colors.RoutineCore)
        is Milestone.Workouts -> Circle(UiIcons.Trophy, colors.RoutineOchre)
        is Milestone.First -> Circle(UiIcons.Barbell, colors.RoutinePush)
    }
}

@Composable
private fun Milestone.told(): Pair<String, String> = when (this) {
    is Milestone.First -> stringResource(R.string.history_first) to "${durationText(report.seconds)}, ${report.volumeKg.localText(0)} kg"
    is Milestone.Workouts -> pluralStringResource(R.plurals.share_total_workouts_short, count, count) to stringResource(R.string.history_with, name)
    is Milestone.Kilos -> stringResource(R.string.log_kilos, kilos.localText(0)) to (HeavyThing.of(kilos)?.let { (thing, count) -> thing.countText(count) } ?: "")
    is Milestone.Record -> "${exercise.displayName()}, ${exercise.record?.mark?.text().orEmpty()}" to stringResource(R.string.history_last_record)
    is Milestone.Lifted -> stringResource(R.string.history_lifted, lift.exercise.displayName(), lift.points.maxOf { it.max }.localText(0)) to stringResource(R.string.history_started_with, lift.points.first().max.localText(0))
    is Milestone.Streak -> stringResource(R.string.history_streak) to pluralStringResource(if (isNow) R.plurals.history_weeks_now else R.plurals.history_weeks, weeks, weeks)
}
