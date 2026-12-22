package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.logic.Composition
import com.schwarckstudio.lionfitness.domain.logic.compositionOf
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText
import java.time.LocalDate

/** De qué está hecho el peso: grasa y todo lo demás, y si al cambiar de peso cambia lo que se busca. */
@Composable
fun CompositionScreen(viewModel: BodyMeasurementsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isMeasuring by remember { mutableStateOf(false) }
    ConfigureTopBar(stringResource(R.string.nav_body_composition))
    if (state.isLoading) return
    if (isMeasuring) MeasureSheet(state, { isMeasuring = false }, { viewModel.save(it); isMeasuring = false })

    val points = remember(state.series) { compositionOf(state.series[BodyMetric.WEIGHT].orEmpty(), state.series[BodyMetric.FAT].orEmpty()) }
    if (points.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(barsPadding(BottomBar.IslandAndRow)), contentAlignment = Alignment.Center) {
            LionEmpty(UiIcons.Scale, stringResource(R.string.composition_empty_title), stringResource(R.string.composition_empty_message), hero = true) {
                LionButton(stringResource(R.string.body_log), { isMeasuring = true }, icon = UiIcons.Plus)
            }
        }
        return
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.IslandAndRow)), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        BreakdownCard(points.last())
        PartCard(stringResource(R.string.composition_lean), points, { it.lean })
        PartCard(stringResource(R.string.composition_fat), points, { it.fat })
        Text(
            stringResource(R.string.composition_note), Modifier.padding(horizontal = LionSpace.x8, vertical = LionSpace.x6),
            style = LionType.caption, color = LionTheme.colors.TextSecondary
        )
    }
}

@Composable
private fun BreakdownCard(point: Composition) {
    val lean = LionTheme.colors.Chart
    val fat = LionTheme.colors.ChartSecond
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16)) {
        Text(LocalDate.ofEpochDay(point.day).text("dMMMMy", appLocale), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Text(figureWithUnit(point.weight.localText(1), "kg"), style = LionType.display, color = LionTheme.colors.TextPrimary)
        Spacer(Modifier.height(LionSpace.x14))
        Row(Modifier.fillMaxWidth().height(28.dp), horizontalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
            Box(Modifier.weight(point.lean.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(lean, RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 3.dp, bottomEnd = 3.dp)))
            Box(Modifier.weight(point.fat.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(fat, RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 10.dp, bottomEnd = 10.dp)))
        }
        Spacer(Modifier.height(LionSpace.x14))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Part(lean, stringResource(R.string.composition_lean), point.lean, 100 - point.fatPercent, Modifier.weight(1f))
            Part(fat, stringResource(R.string.composition_fat), point.fat, point.fatPercent, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Part(color: Color, label: String, kilos: Double, percent: Double, modifier: Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Box(Modifier.size(10.dp).background(color, CircleShape))
            Text(label, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        Text(figureWithUnit(kilos.localText(1), "kg"), style = LionType.section, color = LionTheme.colors.TextPrimary)
        Text("${percent.localText(1)} %", style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}

/** Una de las dos partes en el tiempo. Con una sola medida no hay nada que dibujar. */
@Composable
private fun PartCard(title: String, points: List<Composition>, value: (Composition) -> Double) {
    if (points.size < 2) return
    var selected by remember(points) { mutableStateOf<Int?>(null) }
    val locale = appLocale
    val shown = points[selected ?: points.lastIndex]
    fun date(point: Composition) = LocalDate.ofEpochDay(point.day).text("dMMM", locale)
    val delta = value(points.last()) - value(points.first())
    val change = stringResource(R.string.body_change, (if (delta < 0) "−" else "+") + kotlin.math.abs(delta).localText(1), "kg", date(points.first()))
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16)) {
        Text(title, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Text(figureWithUnit(value(shown).localText(1), "kg"), style = LionType.figure, color = LionTheme.colors.TextPrimary)
        Text(if (selected == null) change else date(shown), style = LionType.body, color = LionTheme.colors.TextSecondary)
        Spacer(Modifier.height(LionSpace.x12))
        LionLineChart(
            values = points.map(value), days = points.map { it.day }, startLabel = date(points.first()), endLabel = date(points.last()),
            selected = selected, onSelect = { selected = it }, description = "$title. $change", format = { it.toLocalText(locale, 1) }
        )
    }
}
