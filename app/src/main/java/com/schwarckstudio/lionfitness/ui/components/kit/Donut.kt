package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.donutPartAt
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Una parte de una [LionDonut]. */
@Immutable
class DonutPart(val label: String, val value: Double, val color: Color, val valueText: String)

/**
 * Un total repartido en partes. En el centro, el total o la parte que se toque, en el aro o en su lista. Con [legend] la lista va
 * al lado: el color nunca es lo único que dice cuál es cuál.
 */
@Composable
fun LionDonut(parts: List<DonutPart>, total: String, totalLabel: String, modifier: Modifier = Modifier, legend: Boolean = true) {
    val tokens = LionTheme.tokens.data
    val motion = LionTheme.tokens.motion
    val haptics = rememberLionHaptics()
    val values = remember(parts) { parts.map { it.value } }
    val sum = values.sum()
    var chosen by remember(parts) { mutableStateOf<Int?>(null) }
    val grown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { grown.animateTo(1f, tween(motion.long, easing = LionEasing)) }
    val shades = parts.indices.map { animateFloatAsState(if (chosen == null || chosen == it) 1f else 0.28f, tween(motion.short), label = "donutPart").value }
    val track = LionTheme.colors.Track
    val summary = parts.joinToString { "${it.label} ${it.valueText}" }
    fun choose(index: Int?) {
        haptics.tick()
        chosen = index.takeIf { it != chosen }
    }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
        Box(Modifier.size(tokens.donut.dp), contentAlignment = Alignment.Center) {
            Canvas(
                Modifier.fillMaxSize().semantics { contentDescription = summary }.pointerInput(values) {
                    detectTapGestures { tap ->
                        val outer = size.width / 2f
                        choose(donutPartAt(tap.x - outer, tap.y - outer, outer - tokens.donutStroke.dp.toPx() * 1.5f, outer, values))
                    }
                }
            ) {
                val stroke = tokens.donutStroke.dp.toPx()
                val radius = (size.minDimension - stroke) / 2
                if (sum <= 0.0) return@Canvas drawCircle(track, radius, style = Stroke(stroke))
                val gap = if (values.count { it > 0 } > 1) Math.toDegrees(tokens.donutGap.dp.toPx() / radius.toDouble()).toFloat() else 0f
                var from = -90f
                parts.forEachIndexed { index, part ->
                    val turn = (part.value / sum * 360).toFloat() * grown.value
                    // Una parte más fina que su separación igual se ve
                    if (turn > 0f) drawArc(
                        part.color.copy(alpha = shades[index]), from + gap / 2, (turn - gap).coerceAtLeast(1f), false,
                        Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2), style = Stroke(stroke)
                    )
                    from += turn
                }
            }
            val shown = chosen?.let(parts::getOrNull)
            Column(Modifier.padding(tokens.donutStroke.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(shown?.valueText ?: total, style = LionType.tile, color = LionTheme.colors.TextPrimary, maxLines = 1)
                Text(shown?.label ?: totalLabel, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (legend) Column(Modifier.weight(1f)) {
            parts.forEachIndexed { index, part ->
                Row(
                    Modifier.alpha(shades[index].coerceAtLeast(0.5f)).pressable({ choose(index) }, scaleDown = LionTheme.tokens.motion.pressWide, haptic = null)
                        .semantics { selected = index == chosen }.fillMaxWidth().heightIn(min = LionSize.Small),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
                ) {
                    Box(Modifier.size(tokens.pageDot.dp).background(part.color, CircleShape))
                    Text(part.label, Modifier.weight(1f), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(part.valueText, style = LionType.number, color = LionTheme.colors.TextPrimary, maxLines = 1)
                }
            }
        }
    }
}

/** Cuánto va de algo que tiene un tope: su nombre, su cifra y la barra. [mark], entre 0 y 1, es la raya de la meta. */
@Composable
fun LionMeter(label: String, progress: Float, valueText: String, modifier: Modifier = Modifier, color: Color = LionTheme.colors.AccentText, mark: Float? = null) {
    val ink = LionTheme.colors.TextPrimary
    Column(modifier.semantics(mergeDescendants = true) { stateDescription = valueText }, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = LionType.control, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(valueText, Modifier.clearAndSetSemantics {}, style = LionType.number, color = LionTheme.colors.TextPrimary, maxLines = 1)
        }
        LionProgressBar(progress, Modifier.drawWithContent {
            drawContent()
            if (mark != null) {
                val x = size.width * mark.coerceIn(0f, 1f)
                drawLine(ink, Offset(x, -size.height / 2), Offset(x, size.height * 1.5f), 2.dp.toPx(), StrokeCap.Round)
            }
        }, color = color)
    }
}

/** Por qué página se va: el punto de la que se ve se estira. */
@Composable
fun LionPageDots(count: Int, current: Int, modifier: Modifier = Modifier, color: Color = LionTheme.colors.AccentText, rest: Color = LionTheme.colors.Track) {
    val dot = LionTheme.tokens.data.pageDot.dp
    val motion = LionTheme.tokens.motion
    val state = stringResource(R.string.kit_page, current + 1, count)
    Row(modifier.semantics { contentDescription = state }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        repeat(count) {
            val width by animateDpAsState(if (it == current) dot * 3 else dot, spring(motion.slideDamping, motion.slideStiffness), label = "dotWidth")
            val fill by animateColorAsState(if (it == current) color else rest, tween(motion.short), label = "dotColor")
            Box(Modifier.width(width).height(dot).background(fill, CircleShape))
        }
    }
}
