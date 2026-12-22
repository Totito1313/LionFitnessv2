package com.schwarckstudio.lionfitness.ui.screens.statistics

import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderExtra
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionBarChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.training.components.liftText
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import kotlin.math.abs
import kotlin.math.roundToInt
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap

/** Cómo va el entrenamiento con el tiempo: cuánto, qué músculos y qué récords. */
@Composable
fun StatisticsScreen(viewModel: StatisticsScreenViewModel = hiltViewModel()) {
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
    val header = rememberFigureHeaderState(extraHeight = 46.dp)
    ConfigureTopBar(
        stringResource(R.string.nav_statistics_short),
        header = TopBarHeader(header, statsFigure(stats, state.range, metric, selected?.let(stats.buckets::getOrNull), viewModel::setRange))
    )
    LazyColumn(
        Modifier.fillMaxSize().morphingContent(header),
        contentPadding = barsPadding(BottomBar.Island),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "summary") { SummaryCard(stats, state.range, metric, { metric = it }, selected, { selected = it }) }
        if (stats.muscles.isNotEmpty()) {
            item(key = "muscles_title") { SectionTitle(stringResource(R.string.stats_muscles), Modifier.padding(top = 10.dp)) }
            item(key = "muscles") { MusclesCard(stats.muscles, stats.muscleWork) }
        }
        item(key = "records_title") { SectionTitle(stringResource(R.string.stats_records), Modifier.padding(top = 10.dp)) }
        item(key = "records") { RecordsCard(stats.records) { navigator.navigate(Screen.ExerciseDetail(it)) } }
    }
}

/** La cifra del encabezado: el total del periodo o, si se señala una barra, la de esa semana o mes. */
@Composable
private fun statsFigure(stats: Stats, range: StatsRange, metric: StatsMetric, bucket: StatsBucket?, onRangeChange: (StatsRange) -> Unit): HeaderFigure {
    val total = stats.totals.getValue(metric)
    val previous = stats.previous?.getValue(metric)
    return HeaderFigure(
        label = when {
            bucket == null -> metric.label()
            range.monthly -> bucket.start.text("MMMMy", appLocale).replaceFirstChar { it.uppercase() }
            else -> stringResource(R.string.stats_week_of, bucket.start.text("dMMM", appLocale))
        },
        value = (bucket?.values?.get(metric) ?: total).localText(0),
        unit = metric.unit(),
        detail = when {
            bucket != null -> metric.label()
            previous != null -> changeText(total, previous, metric)
            else -> null
        },
        // Más es verde y menos va neutro: entrenar menos un mes no es un error
        detailColor = if (bucket == null && previous != null && total - previous >= 0.5) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary,
        extra = HeaderExtra(height = 46.dp, collapsedWidth = 236.dp) {
            LionTabs(
                options = listOf(stringResource(R.string.stats_month), stringResource(R.string.stats_quarter), stringResource(R.string.stats_year)),
                selectedIndex = range.ordinal,
                onSelect = { onRangeChange(StatsRange.entries[it]) }
            )
        }
    )
}

@Composable
private fun changeText(current: Double, previous: Double, metric: StatsMetric): String {
    val delta = current - previous
    if (abs(delta) < 0.5) return stringResource(R.string.stats_same_as_before)
    val sign = if (delta > 0) "+" else "−"
    val amount = if (metric == StatsMetric.Workouts || previous <= 0) abs(delta).localText(0) else "${(abs(delta) / previous * 100).roundToInt()} %"
    return "$sign$amount ${stringResource(R.string.stats_vs_before)}"
}

/** Una gráfica y cuatro cifras: tocar una cifra la pone en la gráfica y en el encabezado. */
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
    LionCard(Modifier.fillMaxWidth()) {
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
        Spacer(Modifier.height(14.dp))
        StatsMetric.entries.chunked(2).forEachIndexed { index, pair ->
            if (index > 0) Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { item ->
                    MetricOption(item, stats.totals.getValue(item), item == metric, { onMetricChange(item) }, Modifier.weight(1f))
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
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(metric.label(), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1)
        Text(figureWithUnit(value.localText(0), metric.unit()), style = LionType.display(22.sp, 28.sp), color = LionTheme.colors.TextPrimary, maxLines = 1)
    }
}

@Composable
private fun MusclesCard(muscles: List<Pair<MuscleGroup, Int>>, work: Map<Muscle, Float>) {
    val max = muscles.first().second
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BodyMap(work, Modifier.align(Alignment.CenterHorizontally).height(240.dp))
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
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
        records.take(8).forEachIndexed { index, record ->
            if (index > 0) Hairline()
            Row(
                Modifier.fillMaxWidth().heightIn(min = 64.dp).pressable({ onOpenExercise(record.exercise.exerciseId) }, scaleDown = 0.98f)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExerciseThumb(record.exercise.gifUrl, record.exercise.localMediaPath, record.exercise.target, size = 44.dp)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(
                        record.exercise.displayName(), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(dayText(record.date, locale), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                Text(
                    liftText(record.weight, record.reps.toString()), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.GoldText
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
