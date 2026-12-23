package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.WAIST_LIMIT
import com.schwarckstudio.lionfitness.domain.logic.reference
import com.schwarckstudio.lionfitness.ui.components.blocks.BlockGrid
import com.schwarckstudio.lionfitness.ui.components.blocks.FigureTile
import com.schwarckstudio.lionfitness.ui.components.blocks.Titled
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.muscles.MuscleSheet
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs

/** De qué está hecho el peso y hacia dónde va: la meta, la grasa y las medidas del cuerpo, con su historia. */
@Composable
fun BodyMeasurementsScreen(isMeasuring: Boolean, onMeasuringChange: (Boolean) -> Unit, viewModel: BodyMeasurementsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var opened by rememberSaveable { mutableStateOf<BodyMetric?>(null) }
    var muscle by rememberSaveable { mutableStateOf<Muscle?>(null) }
    var hasGoalSheet by rememberSaveable { mutableStateOf(false) }
    var hasPartsSheet by rememberSaveable { mutableStateOf(false) }
    var withTape by rememberSaveable { mutableStateOf(false) }
    val weights = state.series[BodyMetric.WEIGHT].orEmpty()
    // Con un solo peso no hay historia que contar: va en una tarjeta, como los demás
    val hasHistory = weights.size > 1
    var selected by remember(weights) { mutableStateOf<Int?>(null) }
    val header = rememberFigureHeaderState()
    ConfigureTopBar(
        stringResource(R.string.nav_body_composition),
        header = if (hasHistory) TopBarHeader(header, metricFigure(BodyMetric.WEIGHT, weights, selected)) else null
    )
    if (state.isLoading) return

    fun closeMeasuring() {
        withTape = false
        onMeasuringChange(false)
    }
    if (isMeasuring) MeasureSheet(state, ::closeMeasuring, { viewModel.save(it); closeMeasuring() }, withTape)
    opened?.let { metric ->
        MetricSheet(
            metric, state.series[metric].orEmpty(), { opened = null }, { viewModel.save(mapOf(metric to it)) }, viewModel::delete, onMuscle = { opened = null; muscle = it }
        )
    }
    muscle?.let { one -> MuscleSheet(one, { muscle = null }, { muscle = null; navigator.navigate(Screen.ExerciseDetail(it)) }) }
    if (hasGoalSheet) WeightGoalSheet(state.goal, weights.lastOrNull()?.value, state.height, { viewModel.setGoal(it); hasGoalSheet = false }) { hasGoalSheet = false }
    if (hasPartsSheet) CompositionSheet(state.points, { hasPartsSheet = false; opened = BodyMetric.FAT }) { hasPartsSheet = false }

    BlockGrid(
        BlockPage.Body, barsPadding(BottomBar.IslandAndRow), if (hasHistory) Modifier.morphingContent(header) else Modifier,
        hasContent = {
            when (it) {
                Block.BodyGoal -> weights.isNotEmpty()
                Block.BodyChange -> state.points.isNotEmpty()
                else -> true
            }
        }
    ) { block, _ ->
        when (block) {
            Block.BodyWeight -> if (weights.isEmpty()) {
                LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = LionSpace.x28, horizontal = LionSpace.x16)) {
                    LionEmpty(UiIcons.Scale, stringResource(R.string.body_empty_title), stringResource(R.string.body_empty_message)) {
                        LionButton(stringResource(R.string.body_log), { onMeasuringChange(true) }, icon = UiIcons.Plus)
                    }
                }
            } else LionCard(Modifier.fillMaxWidth(), onClick = { opened = BodyMetric.WEIGHT }) {
                if (hasHistory) MetricChart(BodyMetric.WEIGHT, weights, selected, state.goal) { selected = it } else MetricHistory(BodyMetric.WEIGHT, weights)
            }
            Block.BodyGoal -> Titled(block) { WeightGoalCard(state.plan) { hasGoalSheet = true } }
            Block.BodyChange -> Titled(block) { ChangeCard(state.points) { hasPartsSheet = true } }
            Block.BodyWaist -> WaistTile(state) { opened = BodyMetric.WAIST }
            Block.BodyTape -> Titled(block) {
                TapeCard(state, { withTape = true; onMeasuringChange(true) }) { viewModel.save(mapOf(BodyMetric.FAT to it)) }
            }
            Block.BodyFat -> MetricTile(BodyMetric.FAT, state) { opened = it }
            Block.BodyMuscle -> MetricTile(BodyMetric.MUSCLE, state) { opened = it }
            Block.BodyWater -> MetricTile(BodyMetric.WATER, state) { opened = it }
            Block.BodyBmi -> FigureTile(
                stringResource(R.string.body_bmi_label), block.icon, state.bmi?.localText(1), null,
                stringResource(if (state.height == null) R.string.body_bmi_needs_height else if (state.bmi == null) R.string.body_bmi_needs_weight else R.string.body_bmi_note)
            )
            Block.BodyPerimeters -> Titled(block) {
                LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x4)) {
                    BodyMetric.PERIMETERS.forEachIndexed { index, metric ->
                        if (index > 0) Hairline()
                        PerimeterRow(metric, state.series[metric].orEmpty()) { opened = metric }
                    }
                }
            }
            else -> Unit
        }
    }
}

/** La última cifra (o la que se señale en la gráfica) y cuánto cambió. */
@Composable
private fun metricFigure(metric: BodyMetric, entries: List<BodyMeasurementEntity>, selected: Int?): HeaderFigure {
    val shown = entries[selected?.coerceAtMost(entries.lastIndex) ?: entries.lastIndex]
    val date = shown.date.text("dMMMMy", appLocale)
    return HeaderFigure(
        key = "body",
        label = if (selected == null) metric.label() else date,
        value = shown.value.localText(1),
        unit = metric.unit,
        detail = if (selected == null) entries.changeText(metric, appLocale) ?: date else metric.label()
    )
}

/** Lo mismo que [metricFigure], en una tarjeta o una hoja, con su línea en el tiempo. */
@Composable
internal fun MetricHistory(metric: BodyMetric, entries: List<BodyMeasurementEntity>) {
    var selected by remember(entries) { mutableStateOf<Int?>(null) }
    val figure = metricFigure(metric, entries, selected)
    Text(figure.label, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    Text(figureWithUnit(figure.value, figure.unit), style = LionType.display, color = LionTheme.colors.TextPrimary)
    Text(figure.detail.orEmpty(), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextSecondary)
    if (entries.size > 1) {
        Spacer(Modifier.height(LionSpace.x12))
        MetricChart(metric, entries, selected) { selected = it }
    }
}

@Composable
private fun MetricChart(metric: BodyMetric, entries: List<BodyMeasurementEntity>, selected: Int?, goal: Double? = null, onSelect: (Int?) -> Unit) {
    val locale = appLocale
    LionLineChart(
        values = entries.map { it.value },
        days = entries.map { it.day },
        startLabel = entries.first().date.text("dMMM", locale),
        endLabel = entries.last().date.text("dMMM", locale),
        selected = selected,
        onSelect = onSelect,
        description = "${metric.label()}. ${entries.changeText(metric, locale).orEmpty()}",
        format = { it.toLocalText(locale, 1) },
        goal = goal,
        goalLabel = goal?.let { stringResource(R.string.goal_line, it.localText(1)) }.orEmpty()
    )
}

/** La cintura frente a la altura. Se dice qué se recomienda, no si está bien o mal. */
@Composable
private fun WaistTile(state: BodyUiState, onOpen: () -> Unit) {
    val ratio = state.waistToHeight
    val isBelow = ratio != null && ratio < WAIST_LIMIT
    FigureTile(
        stringResource(Block.BodyWaist.title), Block.BodyWaist.icon, ratio?.localText(2), null,
        when {
            state.height == null -> stringResource(R.string.body_bmi_needs_height)
            ratio == null -> stringResource(R.string.waist_missing)
            isBelow -> stringResource(R.string.waist_below, WAIST_LIMIT.localText(1))
            else -> stringResource(R.string.waist_above, WAIST_LIMIT.localText(1))
        },
        noteColor = if (isBelow) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary, onClick = onOpen
    )
}

@Composable
private fun MetricTile(metric: BodyMetric, state: BodyUiState, onOpen: (BodyMetric) -> Unit) {
    val entries = state.series[metric].orEmpty()
    val locale = appLocale
    FigureTile(
        metric.label(), if (metric == BodyMetric.WATER) UiIcons.Drop else if (metric == BodyMetric.FAT) UiIcons.Flame else UiIcons.Barbell,
        entries.lastOrNull()?.value?.localText(1), metric.unit,
        entries.changeText(metric, locale) ?: entries.lastOrNull()?.date?.text("dMMM", locale) ?: stringResource(R.string.body_add),
        onClick = { onOpen(metric) }
    )
}

@Composable
private fun PerimeterRow(metric: BodyMetric, entries: List<BodyMeasurementEntity>, onClick: () -> Unit) {
    val last = entries.lastOrNull()
    Row(
        Modifier.fillMaxWidth().heightIn(min = LionSize.Row).pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(vertical = LionSpace.x8)) {
            Text(metric.label(), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
            if (last != null) {
                Text(
                    entries.changeText(metric, appLocale) ?: last.date.text("dMMM", appLocale), style = LionType.secondary, color = LionTheme.colors.TextSecondary
                )
            }
        }
        if (last != null) Text(figureWithUnit(last.value.localText(1), metric.unit), style = LionType.stat, color = LionTheme.colors.TextPrimary)
        else Text(stringResource(R.string.body_add), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.InfoText)
        Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.padding(start = LionSpace.x8).size(LionIcon.Small))
    }
}

/** "−1,2 kg desde el 3 nov": sin color, porque subir o bajar es bueno o malo según lo que busque cada persona. */
@Composable
private fun List<BodyMeasurementEntity>.changeText(metric: BodyMetric, locale: Locale): String? {
    val before = reference() ?: return null
    val delta = last().value - before.value
    val since = before.date.text("dMMM", locale)
    if (abs(delta) < 0.05) return stringResource(R.string.body_no_change, since)
    return stringResource(R.string.body_change, (if (delta > 0) "+" else "−") + abs(delta).localText(1), metric.unit, since)
}

internal val BodyMeasurementEntity.date: LocalDate get() = LocalDate.ofEpochDay(day)

@Composable
internal fun BodyMetric.label(): String = stringResource(
    when (this) {
        BodyMetric.WEIGHT -> R.string.body_weight
        BodyMetric.FAT -> R.string.body_metric_fat
        BodyMetric.MUSCLE -> R.string.body_metric_muscle
        BodyMetric.WATER -> R.string.body_metric_water
        BodyMetric.NECK -> R.string.body_metric_neck
        BodyMetric.SHOULDERS -> R.string.body_metric_shoulders
        BodyMetric.CHEST -> R.string.body_metric_chest
        BodyMetric.ARM -> R.string.body_metric_arm
        BodyMetric.WAIST -> R.string.body_metric_waist
        BodyMetric.HIPS -> R.string.body_metric_hips
        BodyMetric.THIGH -> R.string.body_metric_thigh
        BodyMetric.CALF -> R.string.body_metric_calf
    }
)
