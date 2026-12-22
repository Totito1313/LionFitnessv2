package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val EdgeLength = 24.dp

/**
 * Lo que queda sin ver se pierde en el borde, bajo el color de lo que haya detrás, en vez de cortarse en seco. Se
 * hace borrando el contenido y no pintando encima: sobre el Frost, un color pintado dejaría ver el corte. Crece con lo
 * que falta: arriba del todo no hay nada arriba, y abajo del todo, nada abajo. Se lee al dibujar, así que desplazar no
 * recompone.
 */
fun Modifier.fadingEdges(scroll: ScrollState, vertical: Boolean = true): Modifier = edges(vertical) { length ->
    val max = scroll.maxValue
    if (max == 0 || max == Int.MAX_VALUE) 0f to 0f else scroll.value / length to (max - scroll.value) / length
}

fun Modifier.fadingEdges(list: LazyListState): Modifier = edges(vertical = true) { length ->
    val info = list.layoutInfo
    val last = info.visibleItemsInfo.lastOrNull()
    val start = if (list.firstVisibleItemIndex > 0) 1f else list.firstVisibleItemScrollOffset / length
    val end = when {
        !list.canScrollForward || last == null -> 0f
        last.index < info.totalItemsCount - 1 -> 1f
        else -> (last.offset + last.size - info.viewportEndOffset + info.afterContentPadding) / length
    }
    start to end
}

fun Modifier.fadingEdges(grid: LazyGridState): Modifier = edges(vertical = true) { length ->
    val info = grid.layoutInfo
    val last = info.visibleItemsInfo.lastOrNull()
    val start = if (grid.firstVisibleItemIndex > 0) 1f else grid.firstVisibleItemScrollOffset / length
    val end = when {
        !grid.canScrollForward || last == null -> 0f
        last.index < info.totalItemsCount - 1 -> 1f
        else -> (last.offset.y + last.size.height - info.viewportEndOffset + info.afterContentPadding) / length
    }
    start to end
}

/** [amounts] dice, con el largo del borde en píxeles, cuánto se borra al principio y al final. */
private fun Modifier.edges(vertical: Boolean, amounts: (length: Float) -> Pair<Float, Float>): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val length = EdgeLength.toPx().coerceAtMost((if (vertical) size.height else size.width) / 2)
        if (length <= 0f) return@drawWithContent
        val (start, end) = amounts(length)
        fadeEdge(vertical, length, atStart = true, amount = start.coerceIn(0f, 1f))
        fadeEdge(vertical, length, atStart = false, amount = end.coerceIn(0f, 1f))
    }

/**
 * Una lista bajo un encabezado sin fondo propio: al subir se apaga justo antes de llegar a él. [header] es lo
 * que el encabezado tapa de la lista; 0 si está fuera de ella.
 */
fun Modifier.fadeTop(list: LazyListState, header: Dp = 0.dp, edge: Dp = 20.dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val length = edge.toPx()
        val amount = if (list.firstVisibleItemIndex > 0) 1f else (list.firstVisibleItemScrollOffset / length).coerceAtMost(1f)
        if (amount <= 0f) return@drawWithContent
        val from = header.toPx()
        val hidden = Color.Black.copy(alpha = 1f - amount)
        drawRect(
            Brush.verticalGradient(0f to hidden, from / (from + length) to hidden, 1f to Color.Black, startY = 0f, endY = from + length),
            size = Size(size.width, from + length), blendMode = BlendMode.DstIn
        )
    }

private fun DrawScope.fadeEdge(vertical: Boolean, length: Float, atStart: Boolean, amount: Float) {
    if (amount <= 0f) return
    val total = if (vertical) size.height else size.width
    val outer = Color.Black.copy(alpha = 1f - amount)
    val colors = if (atStart) listOf(outer, Color.Black) else listOf(Color.Black, outer)
    val from = if (atStart) 0f else total - length
    if (vertical) drawRect(Brush.verticalGradient(colors, from, from + length), Offset(0f, from), Size(size.width, length), blendMode = BlendMode.DstIn)
    else drawRect(Brush.horizontalGradient(colors, from, from + length), Offset(from, 0f), Size(length, size.height), blendMode = BlendMode.DstIn)
}

@Composable
fun Modifier.fadingVerticalScroll(state: ScrollState = rememberScrollState()): Modifier = fadingEdges(state).verticalScroll(state)

@Composable
fun Modifier.fadingHorizontalScroll(state: ScrollState = rememberScrollState()): Modifier =
    fadingEdges(state, vertical = false).horizontalScroll(state)
