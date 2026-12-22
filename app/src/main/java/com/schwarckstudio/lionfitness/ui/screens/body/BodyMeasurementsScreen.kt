package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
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

/** El peso, la composición y las medidas del cuerpo, con su historia. */
@Composable
fun BodyMeasurementsScreen(isMeasuring: Boolean, onMeasuringChange: (Boolean) -> Unit, viewModel: BodyMeasurementsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var opened by rememberSaveable { mutableStateOf<BodyMetric?>(null) }
    val weights = state.series[BodyMetric.WEIGHT].orEmpty()
    // Con un solo peso no hay historia que contar: va en una tarjeta, como los demás
    val hasHistory = weights.size > 1
    var selected by remember(weights) { mutableStateOf<Int?>(null) }
    val header = rememberFigureHeaderState()
    ConfigureTopBar(
        stringResource(R.string.body_title),
        header = if (hasHistory) TopBarHeader(header, metricFigure(BodyMetric.WEIGHT, weights, selected)) else null
    )
    if (state.isLoading) return

    if (isMeasuring) MeasureSheet(state, { onMeasuringChange(false) }, { viewModel.save(it); onMeasuringChange(false) })
    opened?.let { metric ->
        MetricSheet(metric, state.series[metric].orEmpty(), { opened = null }, { viewModel.save(mapOf(metric to it)) }, viewModel::delete)
    }

    LazyColumn(
        Modifier.fillMaxSize().then(if (hasHistory) Modifier.morphingContent(header) else Modifier),
        contentPadding = barsPadding(BottomBar.IslandAndRow),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "weight") {
            if (weights.isEmpty()) {
                LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 28.dp, horizontal = 16.dp)) {
                    LionEmpty(UiIcons.Scale, stringResource(R.string.body_empty_title), stringResource(R.string.body_empty_message)) {
                        LionButton(stringResource(R.string.body_log), { onMeasuringChange(true) }, icon = UiIcons.Plus)
                    }
                }
            } else LionCard(Modifier.fillMaxWidth(), onClick = { opened = BodyMetric.WEIGHT }) {
                if (hasHistory) MetricChart(BodyMetric.WEIGHT, weights, selected) { selected = it } else MetricHistory(BodyMetric.WEIGHT, weights)
            }
        }
        item(key = "composition") {
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(stringResource(R.string.nav_body_composition))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(BodyMetric.FAT, state, Modifier.weight(1f)) { opened = it }
                    MetricTile(BodyMetric.MUSCLE, state, Modifier.weight(1f)) { opened = it }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(BodyMetric.WATER, state, Modifier.weight(1f)) { opened = it }
                    Tile(
                        stringResource(R.string.body_bmi_label), UiIcons.Ruler, state.bmi?.localText(1), null,
                        stringResource(if (state.height == null) R.string.body_bmi_needs_height else if (state.bmi == null) R.string.body_bmi_needs_weight else R.string.body_bmi_note),
                        Modifier.weight(1f)
                    )
                }
            }
        }
        item(key = "perimeters_title") { SectionTitle(stringResource(R.string.nav_body_metrics), Modifier.padding(top = 10.dp)) }
        item(key = "perimeters") {
            LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                BodyMetric.PERIMETERS.forEachIndexed { index, metric ->
                    if (index > 0) Hairline()
                    PerimeterRow(metric, state.series[metric].orEmpty()) { opened = metric }
                }
            }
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
    Text(figureWithUnit(figure.value, figure.unit), style = LionType.display(44.sp, 52.sp), color = LionTheme.colors.TextPrimary)
    Text(figure.detail.orEmpty(), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextSecondary)
    if (entries.size > 1) {
        Spacer(Modifier.height(12.dp))
        MetricChart(metric, entries, selected) { selected = it }
    }
}

@Composable
private fun MetricChart(metric: BodyMetric, entries: List<BodyMeasurementEntity>, selected: Int?, onSelect: (Int?) -> Unit) {
    val locale = appLocale
    LionLineChart(
        values = entries.map { it.value },
        days = entries.map { it.day },
        startLabel = entries.first().date.text("dMMM", locale),
        endLabel = entries.last().date.text("dMMM", locale),
        selected = selected,
        onSelect = onSelect,
        description = "${metric.label()}. ${entries.changeText(metric, locale).orEmpty()}",
        format = { it.toLocalText(locale, 1) }
    )
}

@Composable
private fun MetricTile(metric: BodyMetric, state: BodyUiState, modifier: Modifier, onOpen: (BodyMetric) -> Unit) {
    val entries = state.series[metric].orEmpty()
    val locale = appLocale
    Tile(
        metric.label(), if (metric == BodyMetric.WATER) UiIcons.Drop else if (metric == BodyMetric.FAT) UiIcons.Flame else UiIcons.Barbell,
        entries.lastOrNull()?.value?.localText(1), metric.unit,
        entries.changeText(metric, locale) ?: entries.lastOrNull()?.date?.text("dMMM", locale) ?: stringResource(R.string.body_add),
        modifier
    ) { onOpen(metric) }
}

@Composable
private fun Tile(label: String, icon: ImageVector, value: String?, unit: String?, note: String, modifier: Modifier, onClick: (() -> Unit)? = null) {
    LionCard(modifier.heightIn(min = 124.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, tint = LionTheme.colors.TextSecondary, modifier = Modifier.size(15.dp))
            Text(label, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            figureWithUnit(value ?: "—", unit.takeIf { value != null }), style = LionType.display(28.sp, 34.sp),
            color = if (value != null) LionTheme.colors.TextPrimary else LionTheme.colors.TextTertiary
        )
        Text(note, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 2)
    }
}

@Composable
private fun PerimeterRow(metric: BodyMetric, entries: List<BodyMeasurementEntity>, onClick: () -> Unit) {
    val last = entries.lastOrNull()
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).pressable(onClick, scaleDown = 0.98f).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(metric.label(), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
            if (last != null) {
                Text(
                    entries.changeText(metric, appLocale) ?: last.date.text("dMMM", appLocale), style = LionType.secondary, color = LionTheme.colors.TextSecondary
                )
            }
        }
        if (last != null) Text(figureWithUnit(last.value.localText(1), metric.unit), style = LionType.display(20.sp, 26.sp), color = LionTheme.colors.TextPrimary)
        else Text(stringResource(R.string.body_add), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.InfoText)
        Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.padding(start = 8.dp).size(16.dp))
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
