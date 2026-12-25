package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.logic.ChangeKind
import com.schwarckstudio.lionfitness.domain.logic.Composition
import com.schwarckstudio.lionfitness.domain.logic.CompositionChange
import com.schwarckstudio.lionfitness.domain.logic.recentChange
import com.schwarckstudio.lionfitness.domain.logic.tapeMetrics
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitBar
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightNumber
import java.time.LocalDate
import kotlin.math.abs

/** De qué está hecho el peso y, si hay con qué compararlo, qué parte de lo que cambió fue grasa. [points] trae al menos uno. */
@Composable
internal fun ChangeCard(points: List<Composition>, onOpen: () -> Unit) {
    val last = points.last()
    val change = remember(points) { points.recentChange() }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14), onClick = if (points.size > 1) onOpen else null) {
        Column {
            Text(change?.sentence() ?: stringResource(R.string.change_none), style = LionType.title, color = LionTheme.colors.TextPrimary)
            Text(
                if (change != null) stringResource(R.string.change_between, dayText(change.from.day), dayText(change.to.day)) else dayText(last.day),
                style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
        }
        LionSplitBar((last.lean / last.weight).toFloat(), height = LionSpace.x24)
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Part(LionTheme.colors.Chart, stringResource(R.string.composition_lean), last.lean, 100 - last.fatPercent, change?.lean, Modifier.weight(1f))
            Part(LionTheme.colors.ChartSecond, stringResource(R.string.composition_fat), last.fat, last.fatPercent, change?.fat, Modifier.weight(1f))
        }
        if (points.size < 2) Text(stringResource(R.string.composition_note), style = LionType.caption, color = LionTheme.colors.TextSecondary)
    }
}

/** «De los 2,2 kg que bajaste, 1,7 fueron grasa». */
@Composable
private fun CompositionChange.sentence(): String {
    val total = abs(weight).weighed(1)
    return when (kind) {
        ChangeKind.Same -> stringResource(R.string.change_same)
        ChangeKind.Recomposed -> stringResource(R.string.change_recomposed)
        ChangeKind.LostFat -> stringResource(R.string.change_lost_fat, total)
        ChangeKind.LostBoth -> stringResource(R.string.change_lost_both, total, abs(fat).localWeight(1))
        ChangeKind.LostLean -> stringResource(R.string.change_lost_lean, total)
        ChangeKind.GainedLean -> stringResource(R.string.change_gained_lean, total)
        ChangeKind.GainedBoth -> stringResource(R.string.change_gained_both, total, abs(fat).localWeight(1))
        ChangeKind.GainedFat -> stringResource(R.string.change_gained_fat, total)
    }
}

@Composable
private fun dayText(day: Long): String = LocalDate.ofEpochDay(day).text("dMMM", appLocale)

@Composable
private fun Part(color: Color, label: String, kilos: Double, percent: Double, change: Double?, modifier: Modifier) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Box(Modifier.size(LionSpace.x10).background(color, LionShapes.Pill))
            Text(label, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        Text(figureWithUnit(kilos.localWeight(1), Units.weight), style = LionType.section, color = LionTheme.colors.TextPrimary)
        val share = "${percent.localText(1)}".percent()
        Text(if (change != null) "$share, ${change.signedWeight()} ${Units.weight}" else share, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}

/** Las dos partes del peso en el tiempo. */
@Composable
internal fun CompositionSheet(points: List<Composition>, onFat: () -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.composition_sheet), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x20)) {
            PartHistory(stringResource(R.string.composition_lean), points, LionTheme.colors.Chart) { it.lean }
            PartHistory(stringResource(R.string.composition_fat), points, LionTheme.colors.ChartSecond) { it.fat }
            Text(stringResource(R.string.composition_note), style = LionType.caption, color = LionTheme.colors.TextSecondary)
            LionButton(stringResource(R.string.composition_fat_history), onFat, Modifier.fillMaxWidth(), style = LionButtonStyle.Secondary)
        }
    }
}

@Composable
private fun PartHistory(title: String, points: List<Composition>, color: Color, value: (Composition) -> Double) {
    if (points.size < 2) return
    var selected by remember(points) { mutableStateOf<Int?>(null) }
    val locale = appLocale
    val shown = points[selected?.coerceAtMost(points.lastIndex) ?: points.lastIndex]
    val change = stringResource(R.string.body_change, (value(points.last()) - value(points.first())).signedWeight(), Units.weight, dayText(points.first().day))
    Column {
        Text(title, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Text(figureWithUnit(value(shown).localWeight(1), Units.weight), style = LionType.figure, color = LionTheme.colors.TextPrimary)
        Text(if (selected == null) change else dayText(shown.day), style = LionType.body, color = LionTheme.colors.TextSecondary)
        Spacer(Modifier.height(LionSpace.x12))
        LionLineChart(
            values = points.map(value), days = points.map { it.day }, startLabel = dayText(points.first().day), endLabel = dayText(points.last().day),
            selected = selected, onSelect = { selected = it }, description = "$title. $change", format = { it.weightNumber(locale, 1) }, color = color, height = ChartHeight
        )
    }
}

private val ChartHeight = 130.dp

/** La grasa que sale de medirse con una cinta. No se guarda sola: es una estimación, y quien se mide decide si la apunta. */
@Composable
internal fun TapeCard(state: BodyUiState, onMeasure: () -> Unit, onHeight: () -> Unit, onSave: (Double) -> Unit) {
    val fat = state.tapeFat
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        if (fat == null) {
            Text(missingText(state), style = LionType.body, color = LionTheme.colors.TextPrimary)
            // La altura se cambia en el perfil: medirse no la pone
            val needsHeight = state.height == null
            LionButton(
                stringResource(if (needsHeight) R.string.body_bmi_needs_height else R.string.tape_measure), if (needsHeight) onHeight else onMeasure,
                style = LionButtonStyle.Secondary, size = LionButtonSize.Small, icon = UiIcons.Ruler
            )
            return@LionCard
        }
        val shown = fat.localText(1)
        val last = state.last(BodyMetric.FAT)
        val isSaved = last != null && last.day == LocalDate.now().toEpochDay() && last.value.localText(1) == shown
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Text(figureWithUnit(shown, BodyMetric.FAT.unit), Modifier.weight(1f), style = LionType.figure, color = LionTheme.colors.TextPrimary)
            LionButton(
                stringResource(if (isSaved) R.string.tape_saved else R.string.tape_save), { onSave(fat) }, style = LionButtonStyle.Secondary, size = LionButtonSize.Small, enabled = !isSaved
            )
        }
        Text(
            stringResource(R.string.tape_note, tapeMetrics(state.form).map { it.label() }.joinToString(", ") { it.lowercase() }), style = LionType.secondary,
            color = LionTheme.colors.TextSecondary
        )
    }
}

/** Lo que falta para poder calcularla. */
@Composable
private fun missingText(state: BodyUiState): String {
    if (state.height == null) return stringResource(R.string.tape_needs_height)
    val missing = tapeMetrics(state.form).filter { state.last(it) == null }.map { it.label() }
    return if (missing.isEmpty()) stringResource(R.string.tape_apart) else stringResource(R.string.tape_missing, missing.joinToString(", ") { it.lowercase() })
}
