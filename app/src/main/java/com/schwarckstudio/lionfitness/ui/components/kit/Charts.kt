package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import kotlin.math.abs

/**
 * Barras de una sola serie. Con el dedo se elige una ([onSelect]); la cifra de la elegida la escribe
 * quien la usa, arriba, y aquí solo se resalta. Una etiqueta vacía no se dibuja.
 */
@Composable
fun LionBarChart(
    values: List<Double>,
    labels: List<String>,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.Chart,
    height: Dp = 150.dp
) {
    val grow = remember { Animatable(0f) }
    val motion = LionTheme.tokens.motion
    LaunchedEffect(values) { grow.snapTo(0f); grow.animateTo(1f, tween(motion.long, easing = LionEasing)) }
    val hairline = LionTheme.colors.Hairline
    val empty = LionTheme.colors.Track
    val measurer = rememberTextMeasurer()
    val label = LionType.label.copy(color = LionTheme.colors.TextTertiary)
    val activeLabel = label.copy(color = LionTheme.colors.TextPrimary)
    Canvas(
        modifier.fillMaxWidth().height(height).semantics { contentDescription = description }.scrub(values.size, selected, onSelect)
    ) {
        if (values.isEmpty()) return@Canvas
        val plot = size.height - 22.dp.toPx()
        val slot = size.width / values.size
        val bar = minOf(slot - 2.dp.toPx(), 26.dp.toPx())
        val max = values.max().takeIf { it > 0 } ?: 1.0
        listOf(0f, 0.5f).forEach { drawLine(hairline, Offset(0f, plot * it), Offset(size.width, plot * it), 1.dp.toPx()) }
        values.forEachIndexed { index, value ->
            val center = slot * (index + 0.5f)
            // Un periodo sin datos deja una marca en la base: no es que falte la barra
            val barHeight = if (value <= 0) 3.dp.toPx() else maxOf((plot * (value / max)).toFloat() * grow.value, 6.dp.toPx())
            val radius = CornerRadius(minOf(5.dp.toPx(), bar / 2))
            val path = Path().apply {
                addRoundRect(RoundRect(Rect(center - bar / 2, plot - barHeight, center + bar / 2, plot), topLeft = radius, topRight = radius))
            }
            drawPath(path, if (value <= 0) empty else if (selected == null || selected == index) color else color.copy(alpha = 0.32f))
            axisLabel(measurer, labels.getOrElse(index) { "" }, center, plot, if (selected == index) activeLabel else label)
        }
    }
}

/**
 * Una línea con su relleno suave. El eje no arranca en cero: aquí importa el cambio (el peso, un
 * récord), y por eso se escriben el máximo y el mínimo. [days] separa los puntos según el tiempo que
 * pasó entre ellos; sin él van a la misma distancia. Con el dedo se recorre punto a punto. [goal] es a dónde se quiere
 * llegar: una línea de puntos que siempre cabe en el dibujo, con [goalLabel] encima.
 */
@Composable
fun LionLineChart(
    values: List<Double>,
    startLabel: String,
    endLabel: String,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    description: String,
    format: (Double) -> String,
    modifier: Modifier = Modifier,
    days: List<Long>? = null,
    color: Color = LionTheme.colors.Chart,
    height: Dp = 160.dp,
    goal: Double? = null,
    goalLabel: String = ""
) {
    val hairline = LionTheme.colors.Hairline
    val surface = LionTheme.colors.CardBackground
    val cursor = LionTheme.colors.TextTertiary
    val goalColor = LionTheme.colors.PositiveText
    val measurer = rememberTextMeasurer()
    val label = LionType.label.copy(color = LionTheme.colors.TextTertiary)
    val positions = remember(values.size, days) {
        val span = days?.let { it.last() - it.first() }?.takeIf { it > 0 }
        values.indices.map { i -> if (span != null) (days[i] - days.first()) / span.toFloat() else if (values.size == 1) 0.5f else i / (values.size - 1f) }
    }
    Column(modifier) {
        Canvas(
            Modifier.fillMaxWidth().height(height).semantics { contentDescription = description }
                .scrub(values.size, selected, onSelect) { x -> positions.indices.minBy { abs(positions[it] - x) } }
        ) {
            if (values.isEmpty()) return@Canvas
            val top = 20.dp.toPx()
            val bottom = size.height - 20.dp.toPx()
            val side = 6.dp.toPx()
            val max = maxOf(values.max(), goal ?: values.max())
            val min = minOf(values.min(), goal ?: values.min())
            val range = (max - min).takeIf { it > 0 } ?: 1.0
            fun point(index: Int) = Offset(
                x = side + (size.width - side * 2) * positions[index],
                y = if (max == min) (top + bottom) / 2 else (bottom - (bottom - top) * ((values[index] - min) / range)).toFloat()
            )
            listOf(top, bottom).forEach { drawLine(hairline, Offset(0f, it), Offset(size.width, it), 1.dp.toPx()) }
            if (max != min) {
                drawText(measurer, format(max), Offset(0f, 1.dp.toPx()), label)
                drawText(measurer, format(min), Offset(0f, bottom + 4.dp.toPx()), label)
            }
            if (goal != null && max != min) {
                val y = (bottom - (bottom - top) * ((goal - min) / range)).toFloat()
                val dots = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 6.dp.toPx()))
                drawLine(goalColor, Offset(1.dp.toPx(), y), Offset(size.width, y), 2.dp.toPx(), StrokeCap.Round, dots)
                val name = measurer.measure(goalLabel, label.copy(color = goalColor), maxLines = 1)
                drawText(name, topLeft = Offset(size.width - name.size.width, (y - name.size.height - 2.dp.toPx()).coerceAtLeast(0f)))
            }
            if (values.size > 1) {
                val line = smoothPath(values.indices.map(::point))
                val fill = Path().apply { addPath(line); lineTo(point(values.lastIndex).x, bottom); lineTo(point(0).x, bottom); close() }
                drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.22f), Color.Transparent), top, bottom))
                drawPath(line, color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            val marked = point((selected ?: values.lastIndex).coerceIn(values.indices))
            if (selected != null) drawLine(cursor, Offset(marked.x, top), Offset(marked.x, bottom), 1.dp.toPx())
            drawCircle(surface, 7.dp.toPx(), marked)
            drawCircle(color, 5.dp.toPx(), marked)
        }
        Row(Modifier.fillMaxWidth().padding(top = LionSpace.x2), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(startLabel, style = LionType.label, color = LionTheme.colors.TextTertiary)
            Text(endLabel, style = LionType.label, color = LionTheme.colors.TextTertiary)
        }
    }
}

private fun DrawScope.axisLabel(measurer: TextMeasurer, text: String, center: Float, plot: Float, style: TextStyle) {
    if (text.isEmpty()) return
    val layout = measurer.measure(text, style, maxLines = 1, softWrap = false)
    val x = (center - layout.size.width / 2f).coerceIn(0f, maxOf(0f, size.width - layout.size.width))
    drawText(layout, topLeft = Offset(x, plot + 6.dp.toPx()))
}

/** Tocar elige un dato (o lo suelta, si ya lo estaba) y arrastrar de lado los recorre. Arrastrar en vertical sigue moviendo la lista. */
@Composable
private fun Modifier.scrub(
    count: Int,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    /** Qué dato hay en un punto del ancho, de 0 a 1. */
    indexAt: (Float) -> Int = { (it * count).toInt() }
): Modifier {
    val haptics = rememberLionHaptics()
    val current by rememberUpdatedState(selected)
    val select by rememberUpdatedState(onSelect)
    val find by rememberUpdatedState(indexAt)
    return pointerInput(count) {
        if (count == 0) return@pointerInput
        fun nearest(x: Float) = find((x / size.width).coerceIn(0f, 1f)).coerceIn(0, count - 1)
        awaitEachGesture {
            val down = awaitFirstDown()
            var last = -1
            fun move(x: Float) {
                val index = nearest(x)
                if (index != last) { last = index; haptics.tick(); select(index) }
            }
            val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume(); move(change.position.x) }
            if (drag != null) {
                horizontalDrag(drag.id) { it.consume(); move(it.position.x) }
            } else if (currentEvent.changes.none { it.isConsumed } && currentEvent.changes.all { !it.pressed }) {
                val index = nearest(down.position.x)
                haptics.tick()
                select(index.takeIf { it != current })
            }
        }
    }
}

/** Una curva suave que pasa por todos los puntos. */
private fun smoothPath(points: List<Offset>): Path = Path().apply {
    points.forEachIndexed { index, p ->
        if (index == 0) moveTo(p.x, p.y) else {
            val before = points[index - 1]
            val middle = (before.x + p.x) / 2
            cubicTo(middle, before.y, middle, p.y, p.x, p.y)
        }
    }
}

/** Las últimas cifras de un vistazo, sin eje ni dedo: la última, la de ahora, va con todo el color. [description] las cuenta. */
@Composable
fun LionMiniBars(values: List<Double>, description: String, modifier: Modifier = Modifier, color: Color = LionTheme.colors.Chart) {
    val empty = LionTheme.colors.Track
    Canvas(modifier.semantics { contentDescription = description }) {
        if (values.isEmpty()) return@Canvas
        val gap = 6.dp.toPx()
        val bar = (size.width - gap * (values.size - 1)) / values.size
        val max = values.max().takeIf { it > 0 } ?: 1.0
        val radius = CornerRadius(minOf(5.dp.toPx(), bar / 2))
        values.forEachIndexed { index, value ->
            val height = if (value <= 0) 3.dp.toPx() else maxOf((size.height * (value / max)).toFloat(), 6.dp.toPx())
            drawRoundRect(
                if (value <= 0) empty else if (index == values.lastIndex) color else color.copy(alpha = 0.32f),
                Offset((bar + gap) * index, size.height - height), Size(bar, height), radius
            )
        }
    }
}

/**
 * La línea de [LionLineChart] sin eje ni dedo: hacia dónde va una cifra. Con [days], separada según el tiempo que pasó.
 * [least] es el cambio que llena la altura como mínimo: sin él, medio kilo parecería una montaña.
 */
@Composable
fun LionSparkline(
    values: List<Double>, description: String, modifier: Modifier = Modifier, days: List<Long>? = null, color: Color = LionTheme.colors.Chart, least: Double = 0.0
) {
    val surface = LionTheme.colors.CardBackground
    Canvas(modifier.semantics { contentDescription = description }) {
        if (values.size < 2) return@Canvas
        val side = 6.dp.toPx()
        val range = maxOf(values.max() - values.min(), least)
        val min = (values.max() + values.min() - range) / 2
        val span = days?.let { it.last() - it.first() }?.takeIf { it > 0 }
        val points = values.mapIndexed { index, value ->
            val along = if (span != null) (days[index] - days.first()) / span.toFloat() else index / (values.size - 1f)
            Offset(
                (size.width - side) * along,
                if (range <= 0) size.height / 2 else size.height - side - (size.height - side * 2) * ((value - min) / range).toFloat()
            )
        }
        val line = smoothPath(points)
        val fill = Path().apply { addPath(line); lineTo(points.last().x, size.height); lineTo(points.first().x, size.height); close() }
        drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.22f), Color.Transparent)))
        drawPath(line, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(surface, 6.dp.toPx(), points.last())
        drawCircle(color, 4.dp.toPx(), points.last())
    }
}

/** Hacia dónde va algo, con su terreno relleno hasta abajo y un punto en lo último. Pensada para llegar a los bordes de una tarjeta. */
@Composable
fun LionArea(values: List<Double>, description: String, modifier: Modifier = Modifier, days: List<Long>? = null, color: Color = LionTheme.colors.Chart, stroke: Dp = 3.dp, least: Double = 0.0) {
    val reveal by rememberReveal()
    Canvas(modifier.semantics { contentDescription = description }.drawnOnce()) {
        if (values.size < 2) return@Canvas
        val dot = stroke.toPx() * 1.7f
        val range = maxOf(values.max() - values.min(), least).takeIf { it > 0 } ?: 1.0
        val low = values.min()
        val span = days?.let { it.last() - it.first() }?.takeIf { it > 0 }
        val points = values.mapIndexed { index, value ->
            val along = if (span != null && days != null) (days[index] - days.first()) / span.toFloat() else index / (values.size - 1f)
            Offset(along * (size.width - dot - EndRoom.toPx()), dot + (1 - ((value - low) / range).toFloat()) * (size.height - dot * 2 - BASE.toPx()))
        }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.zipWithNext { a, b -> ((a.x + b.x) / 2).let { middle -> cubicTo(middle, a.y, middle, b.y, b.x, b.y) } }
        }
        // Hasta el borde: si acabara en el punto, quedaría una franja sin pintar en la esquina de la tarjeta
        val ground = Path().apply { addPath(line); lineTo(size.width, points.last().y); lineTo(size.width, size.height); lineTo(points.first().x, size.height); close() }
        // Se dibuja de izquierda a derecha y, al llegar, sale el punto
        clipRect(right = size.width * reveal) {
            drawPath(ground, Brush.verticalGradient(listOf(color.copy(alpha = 0.3f), color.copy(alpha = 0f)), points.minOf { it.y }, size.height))
            drawPath(line, color, style = Stroke(stroke.toPx(), cap = StrokeCap.Round))
            // Entra poco a poco por la izquierda: la gráfica no empieza de golpe en medio de la tarjeta
            drawRect(Brush.horizontalGradient(listOf(Mask.copy(alpha = 0f), Mask), 0f, size.width * TrailIn), blendMode = BlendMode.DstIn)
        }
        drawCircle(color, dot * ((reveal - 0.8f) / 0.2f).coerceIn(0f, 1f), points.last())
    }
}

/** Lo que se deja a la derecha del punto: abajo del todo, la esquina redonda de la tarjeta lo cortaba. */
private val EndRoom = 12.dp

/** La parte de la izquierda en la que la línea aún se está encendiendo. */
private const val TrailIn = 0.28f

/** Lo que se deja debajo de la línea, para que el relleno se vea aunque baje del todo. */
private val BASE = 4.dp

/** Cuántos bloques están subiendo a la vez. */
private const val BEHIND = 3f

/** Lo de cada semana o cada mes en bloques, con lo de ahora encendido. Con [labels], qué es cada uno. */
@Composable
fun LionBlocks(values: List<Double>, description: String, modifier: Modifier = Modifier, labels: List<String> = emptyList(), color: Color = LionTheme.colors.Chart) {
    val rest = LionTheme.colors.Track
    val most = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
    val reveal by rememberReveal()
    Row(modifier.semantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(if (values.size > 7) LionSpace.x2 else LionSpace.x6), verticalAlignment = Alignment.Bottom) {
        values.forEachIndexed { index, value ->
            // Suben uno detrás de otro
            val risen = (reveal * (values.size + BEHIND) - index).div(BEHIND).coerceIn(0f, 1f)
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4, Alignment.Bottom)) {
                // Nadie se queda en nada: lo poco también se tiene que ver
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight(0.3f + 0.7f * (value / most).toFloat() * risen).clip(RoundedCornerShape(8.dp)).background(if (index == values.lastIndex) color else rest))
                }
                labels.getOrNull(index)?.let { Text(it, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1) }
            }
        }
    }
}
