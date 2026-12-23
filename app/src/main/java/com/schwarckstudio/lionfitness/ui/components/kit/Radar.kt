package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val Rings = 4

/**
 * Varias cifras de lo mismo alrededor de un centro: de un vistazo se ve hacia dónde tira y qué falta. [axes] son sus nombres,
 * desde arriba y en el sentido del reloj, y [values] van de 0 a 1. [before] es otra figura detrás, de puntos, para comparar.
 */
@Composable
fun LionRadar(
    axes: List<String>, values: List<Float>, description: String, modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.Chart, before: List<Float>? = null, height: Dp = 216.dp, beforeColor: Color = LionTheme.colors.TextTertiary
) {
    val moves = LocalMotionEnabled.current
    val grow = remember { Animatable(if (moves) 0f else 1f) }
    val motion = LionTheme.tokens.motion
    LaunchedEffect(values) { grow.animateTo(1f, tween(motion.long, easing = LionEasing)) }
    val colors = LionTheme.colors
    val measurer = rememberTextMeasurer()
    val label = LionType.caption.copy(color = colors.TextSecondary)
    Canvas(modifier.fillMaxWidth().height(height).semantics { contentDescription = description }) {
        val names = axes.map { measurer.measure(it, label) }
        val gap = 8.dp.toPx()
        val radius = minOf(size.height / 2 - names.maxOf { it.size.height } - gap, size.width / 2 - names.maxOf { it.size.width } - gap)
        if (axes.size < 3 || radius <= 0f) return@Canvas
        fun at(index: Int, share: Float): Offset {
            val angle = 2 * PI * index / axes.size - PI / 2
            return center + Offset(cos(angle).toFloat(), sin(angle).toFloat()) * (radius * share)
        }
        (1..Rings).forEach { ring -> drawPath(shape(axes.size) { at(it, ring / Rings.toFloat()) }, colors.Hairline, style = Stroke(1.dp.toPx())) }
        axes.indices.forEach { drawLine(colors.Hairline, center, at(it, 1f), 1.dp.toPx()) }
        val figure = shape(axes.size) { at(it, values[it].coerceIn(0f, 1f) * grow.value) }
        drawPath(figure, color, alpha = 0.24f)
        drawPath(figure, color, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
        if (before != null) drawPath(
            shape(axes.size) { at(it, before[it].coerceIn(0f, 1f)) }, beforeColor,
            style = Stroke(1.5.dp.toPx(), join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())))
        )
        axes.indices.forEach { index ->
            if (values[index] > 0f) drawCircle(color, 3.5.dp.toPx(), at(index, values[index].coerceIn(0f, 1f) * grow.value))
            val name = names[index]
            val tip = at(index, 1f)
            val side = (tip.x - center.x) / radius
            val away = (tip.y - center.y) / radius
            // Arriba y abajo van centrados sobre su punta; los de los lados, hacia fuera
            val x = if (abs(side) < 0.1f) tip.x - name.size.width / 2f else if (side > 0) tip.x + gap else tip.x - gap - name.size.width
            val y = if (abs(side) < 0.1f) (if (away < 0) tip.y - gap / 2 - name.size.height else tip.y + gap / 2) else tip.y - name.size.height / 2f
            drawText(name, topLeft = Offset(x, y))
        }
    }
}

private inline fun DrawScope.shape(corners: Int, at: (Int) -> Offset): Path = Path().apply {
    repeat(corners) { index -> at(index).let { if (index == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
    close()
}
