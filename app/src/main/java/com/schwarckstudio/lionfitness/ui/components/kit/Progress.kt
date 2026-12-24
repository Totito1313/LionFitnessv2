package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionVeil

/** Barra de avance en píldora. [progress] de 0 a 1. */
@Composable
fun LionProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.TextPrimary,
    track: Color = LionTheme.colors.Track,
    height: Dp = 6.dp
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(LionTheme.tokens.motion.long, easing = LionEasing), label = "progress")
    val reveal by rememberReveal()
    Box(modifier.fillMaxWidth().height(height).clip(LionShapes.Pill).background(track)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(animated * reveal).clip(LionShapes.Pill).background(color))
    }
}

/** Una cifra frente a la zona en la que se quiere que esté, de [from] a [to], que se ve sombreada. Lo que se pasa de ella va en [over]. */
@Composable
fun LionGoalBar(
    value: Float,
    from: Float,
    to: Float,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.Chart,
    over: Color = LionTheme.colors.WarningText,
    height: Dp = 10.dp
) {
    val shown by animateFloatAsState(value, tween(LionTheme.tokens.motion.long, easing = LionEasing), label = "goal")
    // La zona queda siempre en el mismo sitio, salvo que uno se pase de largo
    val end = maxOf(to * 1.5f, value, 0.01f)
    val track = LionTheme.colors.Track
    val edge = LionTheme.colors.TextSecondary
    val zone = edge.copy(alpha = LionVeil.Medium)
    Canvas(modifier.fillMaxWidth().height(height + EdgeReach * 2)) {
        fun x(at: Float) = size.width * (at / end).coerceIn(0f, 1f)
        val reach = EdgeReach.toPx()
        val bar = Rect(0f, reach, size.width, size.height - reach)
        clipPath(Path().apply { addRoundRect(RoundRect(bar, CornerRadius(bar.height / 2))) }) {
            drawRect(track, bar.topLeft, bar.size)
            drawRect(zone, Offset(x(from), bar.top), Size(x(to) - x(from), bar.height))
            drawRect(color, bar.topLeft, Size(x(minOf(shown, to)), bar.height))
            if (shown > to) drawRect(over, Offset(x(to), bar.top), Size(x(shown) - x(to), bar.height))
        }
        listOf(from, to).filter { it > 0f }.forEach { drawLine(edge, Offset(x(it), 0f), Offset(x(it), size.height), 1.5.dp.toPx(), StrokeCap.Round) }
    }
}

/** Cuánto sobresalen de la barra las marcas de la zona. */
private val EdgeReach = 3.dp

/** Un total partido en dos: [share] es la parte de la primera. [middle] marca la mitad, para cuando lo que importa es que vayan parejas. */
@Composable
fun LionSplitBar(
    share: Float,
    modifier: Modifier = Modifier,
    first: Color = LionTheme.colors.Chart,
    second: Color = LionTheme.colors.ChartSecond,
    height: Dp = 12.dp,
    middle: Boolean = false
) {
    val shown by animateFloatAsState(share.coerceIn(0f, 1f), tween(LionTheme.tokens.motion.long, easing = LionEasing), label = "split")
    val mark = LionTheme.colors.TextPrimary
    Canvas(modifier.fillMaxWidth().height(if (middle) height + EdgeReach * 2 else height)) {
        val reach = if (middle) EdgeReach.toPx() else 0f
        val bar = Rect(0f, reach, size.width, size.height - reach)
        val at = size.width * shown
        // Con todo a un lado no hay corte que marcar
        val gap = if (shown > 0f && shown < 1f) SplitGap.toPx() / 2 else 0f
        clipPath(Path().apply { addRoundRect(RoundRect(bar, CornerRadius(bar.height / 2))) }) {
            drawRect(first, bar.topLeft, Size((at - gap).coerceAtLeast(0f), bar.height))
            drawRect(second, Offset(at + gap, bar.top), Size((size.width - at - gap).coerceAtLeast(0f), bar.height))
        }
        if (middle) drawLine(mark, Offset(center.x, 0f), Offset(center.x, size.height), 2.dp.toPx(), StrokeCap.Round)
    }
}

private val SplitGap = 3.dp

/** Un tramo por elemento, como en las historias: cada uno se llena con su propio avance. */
@Composable
fun LionSegments(
    progress: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.AccentGreen,
    height: Dp = 5.dp
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (progress.size > 12) LionSpace.x2 else LionSpace.x4)) {
        progress.forEach { LionProgressBar(it, Modifier.weight(1f), color = color, height = height) }
    }
}

/** Anillo de avance con contenido en el centro. */
@Composable
fun LionRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = LionSize.Tile,
    stroke: Dp = 5.dp,
    color: Color = LionTheme.colors.TextPrimary,
    track: Color = LionTheme.colors.Track,
    animationMillis: Int = 500,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(animationMillis, easing = LionEasing), label = "ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val width = stroke.toPx()
            val arc = Size(this.size.width - width, this.size.height - width)
            val topLeft = Offset(width / 2, width / 2)
            drawArc(track, 0f, 360f, false, topLeft, arc, style = Stroke(width))
            if (animated > 0f) {
                drawArc(color, -90f, 360f * animated, false, topLeft, arc, style = Stroke(width, cap = StrokeCap.Round))
            }
        }
        content()
    }
}
