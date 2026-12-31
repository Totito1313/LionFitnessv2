package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor

/** Con el largo del borde en píxeles, cuánto se aplica al principio y al final: 0, nada; 1, entero. */
private typealias EdgeAmounts = (length: Float) -> Pair<Float, Float>

/**
 * Lo que queda sin ver no se corta en seco contra el borde: se tapa con el color de lo que hay detrás, se desvanece o
 * se desenfoca, según lo elegido en Apariencia ([EdgeStyle]). Cuanto menos queda por ver de ese lado, menos se nota, y
 * en el tope nada. Va justo antes de `verticalScroll` y se lee al dibujar: desplazar no recompone.
 */
@Composable
fun Modifier.fadingEdges(scroll: ScrollState, vertical: Boolean = true): Modifier = edges(vertical) { length ->
    val max = scroll.maxValue
    if (max == 0 || max == Int.MAX_VALUE) 0f to 0f else scroll.value / length to (max - scroll.value) / length
}

@Composable
fun Modifier.fadingEdges(list: LazyListState, vertical: Boolean = true): Modifier = edges(vertical) { length ->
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

@Composable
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

/** Las páginas: la que queda a un lado se pierde en el borde. */
@Composable
fun Modifier.fadingEdges(pager: PagerState): Modifier = edges(vertical = false) {
    val at = pager.currentPage + pager.currentPageOffsetFraction
    at to pager.pageCount - 1 - at
}

@Composable
private fun Modifier.edges(vertical: Boolean, amounts: EdgeAmounts): Modifier {
    val tokens = LionTheme.tokens.edges
    val color = LocalEdgeColor.current
    val length = tokens.length.dp
    return when (LocalAppearance.current.edges) {
        EdgeStyle.Shadow -> if (color.isSpecified) edgeShadow(vertical, length, color, amounts) else edgeFade(vertical, length, amounts)
        EdgeStyle.Fade -> edgeFade(vertical, length, amounts)
        EdgeStyle.Blur -> edgeBlur(vertical, length * tokens.blurReach, tokens.blur.dp, amounts)
    }
}

/** Borra el contenido en vez de pintar encima: sirve sobre cualquier fondo. */
private fun Modifier.edgeFade(vertical: Boolean, edge: Dp, amounts: EdgeAmounts): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawEdges(vertical, edge.toPx(), amounts, BlendMode.DstIn) { listOf(Mask.copy(alpha = 1f - it), Mask) }
    }

/** El color de lo que hay detrás, entero en el borde y nada hacia dentro. */
private fun Modifier.edgeShadow(vertical: Boolean, edge: Dp, color: Color, amounts: EdgeAmounts): Modifier = drawWithContent {
    drawContent()
    drawEdges(vertical, edge.toPx(), amounts, BlendMode.SrcOver) { listOf(color.copy(alpha = color.alpha * it), color.copy(alpha = 0f)) }
}

/** Nítido hacia dentro y borroso en el borde. */
private fun Modifier.edgeBlur(vertical: Boolean, edge: Dp, radius: Dp, amounts: EdgeAmounts): Modifier = blur {
    val total = (if (vertical) size.height else size.width).toPx()
    val length = edge.toPx().coerceAtMost(total / 2f)
    val (start, end) = if (length > 0f) amounts(length) else 0f to 0f
    if (start <= 0f && end <= 0f) {
        blurRadiusSpec = BlurRadiusSpec.uniform(0.dp)
        return@blur
    }
    val reach = length / total
    val stops = listOf(
        BlurStop(0f, radius * start.coerceIn(0f, 1f)), BlurStop(reach, 0.dp), BlurStop(1f - reach, 0.dp), BlurStop(1f, radius * end.coerceIn(0f, 1f))
    )
    blurRadiusSpec = if (vertical) BlurRadiusSpec.verticalGradient(stops) else BlurRadiusSpec.horizontalGradient(stops)
    edgeTreatment = BlurredEdgeTreatment.Rectangle
}

/** [colors] da, según cuánto se aplica, el color en el borde mismo y el de donde termina hacia dentro. */
private fun DrawScope.drawEdges(vertical: Boolean, edge: Float, amounts: EdgeAmounts, mode: BlendMode, colors: (amount: Float) -> List<Color>) {
    val total = if (vertical) size.height else size.width
    val length = edge.coerceAtMost(total / 2f)
    if (length <= 0f) return
    val (start, end) = amounts(length)
    val band = if (vertical) Size(size.width, length) else Size(length, size.height)
    fun side(amount: Float, from: Float, colors: List<Color>) {
        if (amount <= 0f) return
        val brush = if (vertical) Brush.verticalGradient(colors, from, from + length) else Brush.horizontalGradient(colors, from, from + length)
        drawRect(brush, if (vertical) Offset(0f, from) else Offset(from, 0f), band, blendMode = mode)
    }
    side(start, 0f, colors(start.coerceIn(0f, 1f)))
    side(end, total - length, colors(end.coerceIn(0f, 1f)).asReversed())
}

/**
 * Una lista bajo un encabezado sin fondo propio: al subir se apaga justo antes de llegar a él. [header] es lo
 * que el encabezado tapa de la lista; 0 si está fuera de ella.
 */
@Composable
fun Modifier.fadeTop(list: LazyListState, header: Dp = 0.dp): Modifier {
    val edge = LionTheme.tokens.edges.length.dp
    return graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        val length = edge.toPx()
        val amount = if (list.firstVisibleItemIndex > 0) 1f else (list.firstVisibleItemScrollOffset / length).coerceAtMost(1f)
        if (amount <= 0f) return@drawWithContent
        val from = header.toPx()
        val hidden = Mask.copy(alpha = 1f - amount)
        drawRect(
            Brush.verticalGradient(0f to hidden, from / (from + length) to hidden, 1f to Mask, startY = 0f, endY = from + length),
            size = Size(size.width, from + length), blendMode = BlendMode.DstIn
        )
    }
}

/** Lo que se desliza por debajo de un encabezado sin fondo se apaga en sus primeros [edge], según [moved]: 0, quieto y entero. */
fun Modifier.fadeUnder(edge: Dp, moved: () -> Float): Modifier = graphicsLayer { compositingStrategy = if (moved() > 0f) CompositingStrategy.Offscreen else CompositingStrategy.Auto }.drawWithContent {
    drawContent()
    val amount = (moved() * 8f).coerceIn(0f, 1f)
    if (amount > 0f) drawRect(Brush.verticalGradient(listOf(Mask.copy(alpha = 1f - amount), Mask), 0f, edge.toPx()), size = Size(size.width, edge.toPx()), blendMode = BlendMode.DstIn)
}

@Composable
fun Modifier.fadingVerticalScroll(state: ScrollState = rememberScrollState()): Modifier = fadingEdges(state).verticalScroll(state)

@Composable
fun Modifier.fadingHorizontalScroll(state: ScrollState = rememberScrollState()): Modifier =
    fadingEdges(state, vertical = false).horizontalScroll(state)

/** Una fila que se desplaza de lado llega hasta los bordes de la pantalla, aunque la lista tenga [margin]. */
fun Modifier.bleed(margin: Dp): Modifier = layout { measurable, constraints ->
    val extra = margin.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth + extra * 2, maxWidth = constraints.maxWidth + extra * 2))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra, 0) }
}
