package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.logic.Sides
import com.schwarckstudio.lionfitness.domain.logic.reference
import com.schwarckstudio.lionfitness.domain.logic.sidesOf
import com.schwarckstudio.lionfitness.ui.components.exercises.TapedBody
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.shown
import com.schwarckstudio.lionfitness.util.shownUnit
import kotlin.math.abs

/** Los perímetros sobre el cuerpo: por dónde pasa cada cinta, cuánto mide y cuánto cambió. */
@Composable
internal fun PerimetersCard(series: Map<BodyMetric, List<BodyMeasurementEntity>>, onOpen: (BodyMetric) -> Unit) {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        TapedBody(BodyMetric.PERIMETERS, BodyMetric.PERIMETERS.filter { !series[it].isNullOrEmpty() }.toSet(), Modifier.fillMaxWidth()) { metric, isLeft ->
            Perimeter(metric, series[metric].orEmpty(), series.sidesOf(metric), isLeft) { onOpen(metric) }
        }
        Text(
            stringResource(if (series.any { it.key in BodyMetric.PERIMETERS && it.value.isNotEmpty() }) R.string.perimeters_note else R.string.perimeters_note_empty), Modifier.fillMaxWidth(),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Perimeter(metric: BodyMetric, entries: List<BodyMeasurementEntity>, sides: Sides?, isLeft: Boolean, onClick: () -> Unit) {
    val last = entries.lastOrNull()
    val align = if (isLeft) TextAlign.Start else TextAlign.End
    Column(
        Modifier.heightIn(min = LionSize.Large).pressable(onClick).semantics(mergeDescendants = true) {}.padding(vertical = LionSpace.x4),
        verticalArrangement = Arrangement.Center, horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End
    ) {
        Text(metric.label(), style = LionType.caption, color = LionTheme.colors.TextSecondary, textAlign = align)
        if (last == null) return@Column Text(
            stringResource(R.string.body_add), style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.InfoText, textAlign = align
        )
        Text(figureWithUnit(metric.shown(last.value).localText(1), metric.shownUnit), style = LionType.stat, color = LionTheme.colors.TextPrimary, textAlign = align, maxLines = 1)
        if (sides != null) Text(
            stringResource(R.string.side_short, metric.shown(sides.left.value).localText(1), metric.shown(sides.right.value).localText(1)), style = LionType.caption, color = LionTheme.colors.TextPrimary, textAlign = align
        )
        entries.shortChange(metric)?.let { Text(it, style = LionType.caption, color = LionTheme.colors.TextSecondary, textAlign = align) }
    }
}

/** «+0,5»: lo que cambió en los últimos 30 días. Sin color, porque subir o bajar depende de lo que se busque. */
@Composable
private fun List<BodyMeasurementEntity>.shortChange(metric: BodyMetric): String? {
    val delta = last().value - (reference() ?: return null).value
    return if (abs(delta) < 0.05) "=" else (if (delta > 0) "+" else "−") + metric.shown(abs(delta)).localText(1)
}

/** Cómo se pone la cinta, dicho en una línea. */
internal val BodyMetric.howToMeasure: Int?
    get() = when (this) {
        BodyMetric.NECK -> R.string.tape_how_neck
        BodyMetric.SHOULDERS -> R.string.tape_how_shoulders
        BodyMetric.CHEST -> R.string.tape_how_chest
        BodyMetric.ARM -> R.string.tape_how_arm
        BodyMetric.WAIST -> R.string.tape_how_waist
        BodyMetric.HIPS -> R.string.tape_how_hips
        BodyMetric.THIGH -> R.string.tape_how_thigh
        BodyMetric.CALF -> R.string.tape_how_calf
        else -> null
    }
