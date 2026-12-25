package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.logic.BodyRatio
import com.schwarckstudio.lionfitness.domain.logic.Sides
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.inShownLength
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.signedText
import kotlin.math.abs

/** Lo que se exagera la diferencia entre lados al pintarla: un centímetro en un brazo no se vería. */
private const val Zoom = 6f

/** Cada lado de lo que se mide por partida doble, para ver si uno se queda atrás. */
@Composable
internal fun SidesCard(sides: List<Sides>, onOpen: (BodyMetric) -> Unit) {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        sides.forEachIndexed { index, one ->
            if (index > 0) Hairline()
            Column(Modifier.fillMaxWidth().pressable({ onOpen(one.metric) }).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(one.left.value.localText(1), Modifier.weight(1f), style = LionType.number, color = LionTheme.colors.TextPrimary)
                    Text(one.metric.label(), style = LionType.title, color = LionTheme.colors.TextPrimary)
                    Text(one.right.value.localText(1), Modifier.weight(1f), style = LionType.number, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.End)
                }
                // Cada barra sale del centro hacia su lado, y la del menor se queda corta
                val more = (one.percent.toFloat() / 100 * Zoom).coerceAtMost(0.8f)
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                    Bar(if (one.difference > 0) 1f - more else 1f, LionTheme.colors.Chart, Alignment.CenterEnd)
                    Bar(if (one.difference < 0) 1f - more else 1f, LionTheme.colors.ChartSecond, Alignment.CenterStart)
                }
                Text(one.text(), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
        }
        Text(stringResource(R.string.side_note), Modifier.padding(top = LionSpace.x2), style = LionType.caption, color = LionTheme.colors.TextSecondary)
    }
}

@Composable
private fun RowScope.Bar(share: Float, color: Color, from: Alignment) {
    Box(Modifier.weight(1f).height(LionSpace.x8).clip(LionShapes.Pill).background(LionTheme.colors.Cell), contentAlignment = from) {
        Box(Modifier.fillMaxWidth(share).height(LionSpace.x8).clip(LionShapes.Pill).background(color))
    }
}

/** «El derecho mide 0,6 cm más (1,6 %).» */
@Composable
internal fun Sides.text(): String = when {
    isEven -> stringResource(R.string.side_even)
    else -> stringResource(if (difference > 0) R.string.side_more_right else R.string.side_more_left, "${abs(difference).inShownLength().localText(1)} ${Units.length}", percent.localText(1))
}

/** Unos perímetros frente a otros. Se dice lo que son, no cuáles habría que tener. */
@Composable
internal fun RatiosCard(ratios: List<BodyRatio>) {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        ratios.forEachIndexed { index, ratio ->
            if (index > 0) Hairline()
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                Text("${ratio.kind.top.label()} / ${ratio.kind.base.label().lowercase()}", Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
                val change = ratio.before?.let { ratio.value - it }
                if (change != null && abs(change) >= 0.005) Text(change.signedText(2), Modifier.padding(end = LionSpace.x10), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                Text(ratio.value.localText(2), style = LionType.stat, color = LionTheme.colors.TextPrimary)
            }
        }
        Text(stringResource(R.string.ratios_note), style = LionType.caption, color = LionTheme.colors.TextSecondary)
    }
}
