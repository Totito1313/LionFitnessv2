package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.Insights
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.strengthChange
import com.schwarckstudio.lionfitness.domain.logic.zones
import com.schwarckstudio.lionfitness.ui.components.blocks.ActivityWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.BalanceWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.BlockGrid
import com.schwarckstudio.lionfitness.ui.components.blocks.ChallengesWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.EffortWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.HeavyWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.KilosWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.LiftsWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.MonthWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.MusclesWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.NearWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RecordsWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RestWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RunWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.SaidWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.StrengthWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.SummaryWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.TimeWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.Titled
import com.schwarckstudio.lionfitness.ui.components.blocks.WorkoutsWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.customizeTitle
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCards
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCell
import com.schwarckstudio.lionfitness.ui.components.coach.CoachViewModel
import com.schwarckstudio.lionfitness.ui.components.kit.LionBarChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPinnedHeader
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.share.ShareMenu
import com.schwarckstudio.lionfitness.ui.screens.share.ShareSubject
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Si se va mejorando. Cuatro periodos, que se pasan deslizando: en los tres primeros, los widgets que se quieran; en el último, todo lo
 * entrenado desde el primer día.
 */
@Composable
fun StatisticsScreen(viewModel: StatisticsScreenViewModel = hiltViewModel(), coach: CoachViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    if (state.isLoading || !state.hasWorkouts) {
        ConfigureTopBar(stringResource(R.string.nav_statistics_short))
        if (!state.isLoading) ProgressEmpty(barsPadding(BottomBar.Island)) { navigator.navigate(Screen.ActiveTraining) }
        return
    }
    val today = remember(state) { LocalDate.now() }
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState { StatsRange.entries.size }
    val range = StatsRange.entries[pager.currentPage]
    var sharing by rememberSaveable { mutableStateOf(false) }
    if (sharing) ShareMenu(listOf(ShareSubject(ShareTopic.Progress, range.starts(today, state.history?.since).first().toString())), { sharing = false })
    val tabs = rememberPinnedHeader(estimate = 48.dp) {
        LionTabs(StatsRange.entries.map { stringResource(it.label) }, pager.targetPage, { scope.launch { pager.animateScrollToPage(it) } }, Modifier.padding(start = LionSpace.x16, end = LionSpace.x16, top = LionSpace.x4))
    }
    ConfigureTopBar(
        stringResource(R.string.nav_statistics_short), pinned = tabs,
        actions = listOf(
            TopBarAction(stringResource(BlockPage.Progress.customizeTitle), UiIcons.Widgets) { navigator.navigate(Screen.Customize(BlockPage.Progress)) }, TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { sharing = true }
        )
    )
    val padding = barsPadding(BottomBar.Island, pinned = tabs)
    HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1, flingBehavior = lionPagerFling(pager)) { page ->
        val shown = StatsRange.entries[page]
        val now = state.byRange[shown] ?: return@HorizontalPager
        if (shown == StatsRange.All) state.history?.let { WholeHistoryPage(it, now, state.years, padding) } else Period(now, state.sets, state.insights, today, padding, coach)
    }
}

@get:StringRes
private val StatsRange.label: Int get() = when (this) { StatsRange.Month -> R.string.stats_month; StatsRange.Quarter -> R.string.stats_quarter; StatsRange.Year -> R.string.stats_year; StatsRange.All -> R.string.stats_all }

/** Un periodo, en los widgets que se hayan elegido. */
@Composable
private fun Period(state: StatisticsUiState, sets: List<GoalProgress>, insights: Insights, today: LocalDate, padding: PaddingValues, coach: CoachViewModel) {
    val navigator = LocalNavigator.current
    val stats = state.stats ?: return
    val range = state.range
    val locale = appLocale
    var metric by rememberSaveable { mutableStateOf(StatsMetric.Volume) }
    var selected by remember(range) { mutableStateOf<Int?>(null) }
    val coached by coach.uiState.collectAsStateWithLifecycle()
    val period = stringResource(range.label)
    BlockGrid(
        BlockPage.Progress, padding,
        hasContent = {
            when (it) {
                Block.ProgressZones -> stats.muscles.isNotEmpty()
                Block.ProgressMuscles -> sets.isNotEmpty()
                Block.ProgressCoach -> coached.hasSomethingFor(BlockPage.Progress)
                Block.ProgressHighlights -> state.highlights.isNotEmpty()
                Block.ProgressLifts -> state.lifts.isNotEmpty()
                Block.ProgressHeavy -> HeavyThing.of(stats.totals.getValue(StatsMetric.Volume)) != null
                else -> true
            }
        }
    ) { block, size ->
        val openExercise: (String) -> Unit = { navigator.navigate(Screen.ExerciseDetail(it)) }
        val openWorkouts = { navigator.replace(Screen.Workouts) }
        val kilos = stats.totals.getValue(StatsMetric.Volume)
        when (block) {
            Block.ProgressStrength -> StrengthWidget(size, state.lifts.strengthChange(), state.strength, state.lifts, isChart = true) { state.lifts.firstOrNull()?.let { openExercise(it.exercise.exerciseId) } }
            Block.ProgressVolume -> KilosWidget(
                size, period, kilos, stats.buckets.map { it.values.getValue(StatsMetric.Volume) },
                if (stats.buckets.size > MostLabels) emptyList() else stats.buckets.map { if (range.monthly) it.start.text("MMM", locale).take(1).uppercase() else it.start.dayOfMonth.toString() }, openWorkouts
            )
            Block.ProgressWorkouts -> WorkoutsWidget(size, stats.totals.getValue(StatsMetric.Workouts).toInt(), (stats.totals.getValue(StatsMetric.Time) * 60).toLong(), state.looks, openWorkouts)
            Block.ProgressHeavy -> HeavyWidget(size, kilos) { navigator.navigate(Screen.Share(ShareTopic.Progress, range.starts(today).first().toString())) }
            Block.ProgressRecords -> RecordsWidget(size, stats.records, stringResource(R.string.stats_in, period.lowercase(locale))) { stats.records.firstOrNull()?.let { openExercise(it.exercise.exerciseId) } }
            Block.ProgressMuscles -> MusclesWidget(size, sets, stats.muscleWork) { navigator.replaceAll(Screen.Muscles) }
            Block.ProgressTime -> TimeWidget(size, insights, insights.minutes.indices.map { today.weekStart().minusWeeks(insights.minutes.lastIndex - it.toLong()).dayOfMonth.toString() }, openWorkouts)
            Block.ProgressMonth -> MonthWidget(size, insights, openWorkouts)
            Block.ProgressNear -> NearWidget(size, insights.near, openExercise)
            Block.ProgressRest -> RestWidget(size, insights.resting) { navigator.replaceAll(Screen.Muscles) }
            Block.ProgressEffort -> EffortWidget(size, insights.effort, openWorkouts)
            Block.ProgressRun -> RunWidget(size, insights, openWorkouts)
            Block.ProgressLifts -> if (size != BlockSize.Large) LiftsWidget(size, state.lifts, openExercise) else Titled(block) { StrengthCard(state.lifts, openExercise) }
            Block.ProgressHighlights -> if (size != BlockSize.Large) SaidWidget(size, stringResource(block.title), state.highlights.first().icon, state.highlights.first().color(), state.highlights.first().told(), null) { state.lifts.firstOrNull()?.let { openExercise(it.exercise.exerciseId) } } else Titled(block) { HighlightsCard(state.highlights, openExercise) { navigator.replaceAll(Screen.Muscles) } }
            Block.ProgressCoach -> if (size != BlockSize.Large) CoachCell(size, BlockPage.Progress, coached) else Titled(block, { LionButton(stringResource(R.string.home_see_all), { navigator.navigate(Screen.Coach) }, style = LionButtonStyle.Link, size = LionButtonSize.Small) }) { CoachCards(BlockPage.Progress, coached, coach::painIsGone) }
            Block.ProgressConsistency -> if (size != BlockSize.Large) ActivityWidget(size, state.habit.setsByDay, today, state.habit.perWeek, openWorkouts) else Titled(block) { ConsistencyCard(state.habit, today) }
            Block.ProgressChallenges -> ChallengesWidget(size, state.challenges, today) { navigator.navigate(Screen.Challenges) }
            Block.ProgressSummary -> if (size != BlockSize.Large) SummaryWidget(size, period, listOf(StatsMetric.Volume, StatsMetric.Workouts, StatsMetric.Time, StatsMetric.Sets).map { it.label() to stats.totals.getValue(it).localText(0) }, stats.buckets.map { it.values.getValue(StatsMetric.Volume) }, openWorkouts) else Titled(block) { SummaryCard(stats, range, metric, { metric = it }, selected, { selected = it }) }
            Block.ProgressZones -> if (size != BlockSize.Large) BalanceWidget(size, stats.muscleWork) { navigator.replaceAll(Screen.Muscles) } else Titled(block) { ZonesCard(stats) { navigator.replaceAll(Screen.Muscles) } }
            else -> Unit
        }
    }
}

/** Con más bloques, sus rótulos se pisan. */
private const val MostLabels = 12

/** Más es verde y menos va neutro: entrenar menos un mes no es un error. */
private fun Stats.grew(metric: StatsMetric): Boolean = previous != null && totals.getValue(metric) - previous.getValue(metric) >= 0.5

@Composable
private fun changeText(stats: Stats, metric: StatsMetric): String {
    val current = stats.totals.getValue(metric)
    val previous = stats.previous?.getValue(metric) ?: return stringResource(R.string.stats_nothing_before)
    val delta = current - previous
    if (abs(delta) < 0.5) return stringResource(R.string.stats_same_as_before)
    val sign = if (delta > 0) "+" else "−"
    val amount = if (metric == StatsMetric.Workouts || previous <= 0) abs(delta).localText(0) else "${(abs(delta) / previous * 100).roundToInt()} %"
    return "$sign$amount ${stringResource(R.string.stats_vs_before)}"
}

/** Una gráfica y cuatro cifras: tocar una cifra la pone en la gráfica, y señalar una barra deja las cuatro en esa semana o mes. */
@Composable
private fun SummaryCard(
    stats: Stats,
    range: StatsRange,
    metric: StatsMetric,
    onMetricChange: (StatsMetric) -> Unit,
    selected: Int?,
    onSelect: (Int?) -> Unit
) {
    val locale = appLocale
    val bucket = selected?.let(stats.buckets::getOrNull)
    val shown = bucket?.values ?: stats.totals
    LionCard(Modifier.fillMaxWidth()) {
        Text(
            when {
                bucket == null -> changeText(stats, metric)
                range.monthly -> bucket.start.text("MMMMy", locale).replaceFirstChar { it.uppercase() }
                else -> stringResource(R.string.stats_week_of, bucket.start.text("dMMM", locale))
            },
            Modifier.padding(bottom = LionSpace.x12), style = LionType.secondary,
            color = if (bucket == null && stats.grew(metric)) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary
        )
        val average = stats.totals.getValue(metric) / stats.buckets.size
        LionBarChart(
            values = stats.buckets.map { it.values.getValue(metric) },
            labels = stats.buckets.mapIndexed { index, it ->
                when {
                    range.monthly -> it.start.text("MMM", locale).take(1).uppercase()
                    range == StatsRange.Quarter && (stats.buckets.lastIndex - index) % 3 != 0 -> ""
                    else -> it.start.text("dMMM", locale)
                }
            },
            selected = selected,
            onSelect = onSelect,
            description = stringResource(
                if (range.monthly) R.string.stats_chart_months else R.string.stats_chart_weeks, metric.label(), average.localText(0), metric.unit().orEmpty()
            )
        )
        Spacer(Modifier.height(LionSpace.x14))
        StatsMetric.entries.chunked(2).forEachIndexed { index, pair ->
            if (index > 0) Spacer(Modifier.height(LionSpace.x8))
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                pair.forEach { item ->
                    MetricOption(item, shown.getValue(item), item == metric, { onMetricChange(item) }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MetricOption(metric: StatsMetric, value: Double, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier.pressable(onClick).background(LionTheme.colors.Cell, LionShapes.Cell)
            .then(if (isSelected) Modifier.border(2.dp, LionTheme.colors.Chart, LionShapes.Cell) else Modifier)
            .semantics(mergeDescendants = true) { selected = isSelected; role = Role.Tab }
            .padding(horizontal = LionSpace.x14, vertical = LionSpace.x10)
    ) {
        Text(metric.label(), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1)
        Text(figureWithUnit(value.localText(0), metric.unit()), style = LionType.stat, color = LionTheme.colors.TextPrimary, maxLines = 1)
    }
}

/** En qué se han ido las series del periodo, frente al anterior. */
@Composable
private fun ZonesCard(stats: Stats, onClick: () -> Unit) {
    val now = remember(stats) { stats.muscleWork.zones() }
    val before = remember(stats) { stats.workBefore?.zones() }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10), onClick = onClick) {
        LionRadar(
            now.keys.map { it.label }, now.values.toList(), stringResource(R.string.zones_description, now.entries.sortedByDescending { it.value }.joinToString(", ") { it.key.label }), before = before?.values?.toList()
        )
        Text(stringResource(if (before != null) R.string.zones_note else R.string.zones_first), style = LionType.caption, color = LionTheme.colors.TextSecondary)
    }
}

@Composable
private fun StatsMetric.label(): String = stringResource(
    when (this) {
        StatsMetric.Workouts -> R.string.nav_workouts_short
        StatsMetric.Volume -> R.string.report_volume
        StatsMetric.Time -> R.string.report_time
        StatsMetric.Sets -> R.string.report_sets
    }
)

private fun StatsMetric.unit(): String? = when (this) {
    StatsMetric.Volume -> "kg"
    StatsMetric.Time -> "min"
    else -> null
}
