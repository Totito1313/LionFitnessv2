package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Lift
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.strengthChange
import com.schwarckstudio.lionfitness.domain.logic.zones
import com.schwarckstudio.lionfitness.ui.components.blocks.BlockGrid
import com.schwarckstudio.lionfitness.ui.components.blocks.Titled
import com.schwarckstudio.lionfitness.ui.components.challenges.ChallengesCard
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCards
import com.schwarckstudio.lionfitness.ui.components.coach.CoachViewModel
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionBarChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.glow
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderExtra
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.components.workouts.HeavyNote
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.share.ShareMenu
import com.schwarckstudio.lionfitness.ui.screens.share.ShareSubject
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

/** Si se va mejorando: la fuerza primero, y después la constancia, cuánto se entrena y los récords. */
@Composable
fun StatisticsScreen(viewModel: StatisticsScreenViewModel = hiltViewModel(), coach: CoachViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val stats = state.stats
    if (stats == null || !state.hasWorkouts) {
        ConfigureTopBar(stringResource(R.string.nav_statistics_short))
        if (stats != null) {
            Box(Modifier.fillMaxSize().padding(barsPadding(BottomBar.Island)), contentAlignment = Alignment.Center) {
                LionEmpty(UiIcons.Trend, stringResource(R.string.stats_empty_title), stringResource(R.string.stats_empty_message), hero = true)
            }
        }
        return
    }

    var metric by rememberSaveable { mutableStateOf(StatsMetric.Volume) }
    var selected by remember(state.range) { mutableStateOf<Int?>(null) }
    val today = remember(state) { LocalDate.now() }
    val header = rememberFigureHeaderState(extraHeight = 46.dp)
    var sharing by rememberSaveable { mutableStateOf(false) }
    if (sharing) ShareMenu(listOf(ShareSubject(ShareTopic.Progress, state.range.starts(today).first().toString())), { sharing = false })
    ConfigureTopBar(
        stringResource(R.string.nav_statistics_short), actions = listOf(TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { sharing = true }),
        header = TopBarHeader(header, progressFigure(state.lifts, stats, state.range, viewModel::setRange))
    )
    val coached by coach.uiState.collectAsStateWithLifecycle()
    BlockGrid(
        BlockPage.Progress, barsPadding(BottomBar.Island), Modifier.morphingContent(header),
        hasContent = {
            when (it) {
                Block.ProgressMuscles, Block.ProgressZones -> stats.muscles.isNotEmpty()
                Block.ProgressCoach -> coached.hasSomethingFor(BlockPage.Progress)
                Block.ProgressHighlights -> state.highlights.isNotEmpty()
                else -> true
            }
        }
    ) { block, _ ->
        val openExercise: (String) -> Unit = { navigator.navigate(Screen.ExerciseDetail(it)) }
        when (block) {
            Block.ProgressStrength -> Titled(block) { StrengthCard(state.lifts, openExercise) }
            Block.ProgressHighlights -> Titled(block) { HighlightsCard(state.highlights, openExercise) { navigator.replace(Screen.Muscles) } }
            Block.ProgressCoach -> Titled(block, { LionButton(stringResource(R.string.home_see_all), { navigator.navigate(Screen.Coach) }, style = LionButtonStyle.Link, size = LionButtonSize.Small) }) { CoachCards(BlockPage.Progress, coached, coach::painIsGone) }
            Block.ProgressConsistency -> Titled(block) { ConsistencyCard(state.habit, today) }
            Block.ProgressChallenges -> Titled(block) { ChallengesCard(state.challenges, today, badges = state.badges) { navigator.navigate(Screen.Challenges) } }
            Block.ProgressSummary -> Titled(block) { SummaryCard(stats, state.range, metric, { metric = it }, selected, { selected = it }) }
            Block.ProgressZones -> Titled(block) { ZonesCard(stats) { navigator.replace(Screen.Muscles) } }
            Block.ProgressMuscles -> Titled(block) { MusclesCard(stats.muscles, stats.muscleWork) { navigator.replace(Screen.Muscles) } }
            Block.ProgressRecords -> Titled(block) { RecordsCard(stats.records, openExercise) }
            else -> Unit
        }
    }
}

/** La cifra del encabezado: cuánto cambió la fuerza o, si aún no hay con qué compararla, cuánto se ha entrenado. */
@Composable
private fun progressFigure(lifts: List<Lift>, stats: Stats, range: StatsRange, onRangeChange: (StatsRange) -> Unit): HeaderFigure {
    val change = lifts.strengthChange()
    val compared = lifts.count { it.change != null }
    val volume = StatsMetric.Volume
    return HeaderFigure(
        key = "progress",
        label = if (change != null) stringResource(R.string.stats_strength) else volume.label(),
        value = change?.signedText() ?: stats.totals.getValue(volume).localText(0),
        unit = if (change != null) "%" else volume.unit(),
        detail = if (change != null) pluralStringResource(R.plurals.stats_strength_of, compared, compared) else changeText(stats, volume),
        detailColor = if (change == null && stats.grew(volume)) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary,
        extra = HeaderExtra(height = 46.dp, collapsedWidth = 236.dp) {
            LionTabs(
                options = listOf(stringResource(R.string.stats_month), stringResource(R.string.stats_quarter), stringResource(R.string.stats_year)),
                selectedIndex = range.ordinal,
                onSelect = { onRangeChange(StatsRange.entries[it]) }
            )
        }
    )
}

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
        HeavyNote(shown.getValue(StatsMetric.Volume))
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
private fun MusclesCard(muscles: List<Pair<MuscleGroup, Int>>, work: BodyWork, onClick: () -> Unit) {
    val max = muscles.first().second
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12), onClick = onClick) {
        BodyMap(work, Modifier.align(Alignment.CenterHorizontally).height(240.dp).glow(LionTheme.colors.Chart))
        muscles.forEach { (muscle, sets) ->
            Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    muscle.label, Modifier.width(92.dp), style = LionType.body, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                LionProgressBar(sets / max.toFloat(), Modifier.weight(1f), color = LionTheme.colors.Chart, height = 10.dp)
                Text(sets.toString(), Modifier.width(40.dp), style = LionType.number, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.End)
            }
        }
        val missing = MAIN_MUSCLES - muscles.map { it.first }.toSet()
        if (missing.isNotEmpty()) {
            Hairline()
            Text(
                stringResource(R.string.stats_missing_muscles, missing.joinToString(", ") { it.label }),
                style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
        }
    }
}

@Composable
private fun RecordsCard(records: List<LiftRecord>, onOpenExercise: (String) -> Unit) {
    if (records.isEmpty()) {
        LionCard(Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.stats_no_records), style = LionType.body, color = LionTheme.colors.TextSecondary)
        }
        return
    }
    val locale = appLocale
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
        records.take(8).forEachIndexed { index, record ->
            if (index > 0) Hairline()
            Row(
                Modifier.fillMaxWidth().heightIn(min = LionSize.Row).pressable({ onOpenExercise(record.exercise.exerciseId) }, scaleDown = LionTheme.tokens.motion.pressWide)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExerciseThumb(record.exercise.gifUrl, record.exercise.localMediaPath, record.exercise.target, size = LionSize.Large, work = record.exercise.work)
                Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                    Text(
                        record.exercise.displayName(), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(dayText(record.date, locale), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                Text(
                    record.mark.text(), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.GoldText
                )
            }
        }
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
