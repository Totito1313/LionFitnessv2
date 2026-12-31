package com.schwarckstudio.lionfitness.ui.components.watch

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionPageDots
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.watch.PulseLine
import com.schwarckstudio.lionfitness.watch.PulseZone
import kotlin.math.abs

/**
 * El pulso de un entreno, en dos tarjetas que se pasan de lado: su curva y cuánto se estuvo en cada zona. [line] va desde que empezó, y
 * [sets] es a los cuántos milisegundos se acabó cada serie. [margin]: lo que hay hasta el borde de la pantalla, por donde asoma la otra.
 * Sin curva ni zonas, que es lo que dejaban las versiones de antes, queda la píldora con la media.
 */
@Composable
fun PulseCards(average: Int, highest: Int, line: PulseLine?, zones: Map<PulseZone, Long>, sets: List<Long>, modifier: Modifier = Modifier, margin: Dp = 0.dp) {
    val drawn = line?.takeIf { it.isDrawn }
    // Con curva pero sin zonas es que no se llegó a la primera, no que no se midiera
    val spent = zones.ifEmpty { if (drawn != null) PulseZone.entries.associateWith { 0L } else emptyMap() }
    val pages = listOfNotNull(
        drawn?.let {
            PulsePage(stringResource(R.string.pulse_title), stringResource(R.string.pulse_highest, highest), stringResource(R.string.pulse_beats, average), stringResource(R.string.pulse_average)) { PulseChart(it, sets) }
        },
        spent.takeIf { it.isNotEmpty() }?.let {
            val longest = it.maxBy { (_, seconds) -> seconds }
            val note = if (longest.value > 0) stringResource(R.string.zones_mostly, stringResource(longest.key.label).lowercase()) else stringResource(R.string.zones_calm)
            // Sola, dice también lo que diría la otra
            if (drawn == null) PulsePage(stringResource(R.string.pulse_title), stringResource(R.string.pulse_highest, highest), stringResource(R.string.pulse_beats, average), stringResource(R.string.pulse_average)) { ZoneBars(it) }
            else PulsePage(stringResource(R.string.zones_title), note, clockText(it.values.sum()), null) { ZoneBars(it) }
        }
    )
    if (pages.isEmpty()) return LionPill(modifier) { PulseHeader(stringResource(R.string.pulse_title), stringResource(R.string.pulse_highest, highest), stringResource(R.string.pulse_beats, average), stringResource(R.string.pulse_average)) }
    val pager = rememberPagerState { pages.size }
    // Las dos del mismo alto, el de la más alta
    var tallest by remember { mutableIntStateOf(0) }
    val least = with(LocalDensity.current) { tallest.toDp() }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        HorizontalPager(
            pager, Modifier.bleed(margin).fadingEdges(pager), PaddingValues(horizontal = margin), beyondViewportPageCount = 1, pageSpacing = LionSpace.x8, flingBehavior = lionPagerFling(pager), userScrollEnabled = pages.size > 1
        ) { index ->
            val page = pages[index]
            LionCard(Modifier.fillMaxWidth().onSizeChanged { tallest = maxOf(tallest, it.height) }.heightIn(min = least), contentPadding = PaddingValues(LionSpace.x12)) {
                Row(Modifier.fillMaxWidth().padding(end = LionSpace.x6), verticalAlignment = Alignment.CenterVertically) { PulseHeader(page.title, page.note, page.figure, page.under) }
                Column(Modifier.padding(horizontal = LionSpace.x6).padding(top = LionSpace.x14, bottom = LionSpace.x6), content = page.content)
            }
        }
        if (pages.size > 1) LionPageDots(pages.size, pager.currentPage, Modifier.align(Alignment.CenterHorizontally))
    }
}

private class PulsePage(val title: String, val note: String, val figure: String, val under: String?, val content: @Composable ColumnScope.() -> Unit)

@Composable
private fun RowScope.PulseHeader(title: String, note: String, figure: String, under: String?) =
    PillHeader(title, note, figure, under) { IconCircle(UiIcons.HeartFilled, color = LionTheme.colors.NegativeText) }

/**
 * La curva del pulso a lo largo del entreno. Un toque dice el de ese momento, y manteniendo se recorre: arrastrar sin más pasa de tarjeta.
 * Los puntos de abajo son las series.
 */
@Composable
private fun PulseChart(line: PulseLine, sets: List<Long>, height: Dp = 112.dp) {
    val colors = LionTheme.colors
    val color = colors.NegativeText
    val measurer = rememberTextMeasurer()
    val label = LionType.label.copy(color = colors.TextTertiary)
    var picked by remember { mutableStateOf<Int?>(null) }
    val now by rememberUpdatedState(line)
    val haptics = rememberLionHaptics()
    val shown = remember { Animatable(0f) }
    val motion = LionTheme.tokens.motion
    LaunchedEffect(Unit) { shown.animateTo(1f, tween(motion.long, easing = LionEasing)) }
    val range = line.range
    val said = stringResource(R.string.pulse_line_said, line.beats.filter { it > 0 }.min(), line.beats.max())
    val ticks = remember(range) { listOf(range.last, (range.first + range.last) / 2, range.first).map { measurer.measure("$it", label) } }
    val under = LionSpace.x14
    val gutter = ticks.maxOf { it.size.width } + with(LocalDensity.current) { LionSpace.x8.toPx() }
    fun nearest(x: Float) = now.beats.indices.filter { now.beats[it] > 0 }.minBy { abs(now.at(it).first - x) }
    fun pick(index: Int?) { if (index != picked) { picked = index; haptics.tick() } }
    Canvas(
        Modifier.fillMaxWidth().height(height).semantics { contentDescription = said }
            .pointerInput(gutter) { detectTapGestures { place -> pick(nearest(place.x / (size.width - gutter)).takeIf { it != picked }) } }
            .pointerInput(gutter) {
                detectDragGesturesAfterLongPress(onDragStart = { pick(nearest(it.x / (size.width - gutter))) }) { change, _ -> change.consume(); pick(nearest(change.position.x / (size.width - gutter))) }
            }
    ) {
        val wide = size.width - gutter
        val top = ticks.first().size.height / 2f
        val bottom = size.height - under.toPx()
        fun place(index: Int) = line.at(index).let { (x, y) -> Offset(x * wide, bottom - (bottom - top) * y) }
        ticks.forEachIndexed { index, tick ->
            val y = top + (bottom - top) * index / 2
            drawLine(colors.Hairline, Offset(0f, y), Offset(wide, y), 1.dp.toPx())
            drawText(tick, topLeft = Offset(size.width - tick.size.width, y - tick.size.height / 2f))
        }
        clipRect(right = size.width * shown.value) {
            line.pieces().forEach { piece ->
                val points = piece.map(::place)
                if (points.size == 1) return@forEach drawCircle(color, 2.dp.toPx(), points.single())
                val curve = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    line.bends(points.map { it.x to it.y }).forEach { cubicTo(it[0], it[1], it[2], it[3], it[4], it[5]) }
                }
                val fill = Path().apply { addPath(curve); lineTo(points.last().x, bottom); lineTo(points.first().x, bottom); close() }
                drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.26f), Color.Transparent), top, bottom))
                drawPath(curve, color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        sets.filter { it in 0..line.until }.forEach { drawCircle(colors.TextTertiary, 1.75.dp.toPx(), Offset(it / line.until.toFloat() * wide, size.height - 4.dp.toPx())) }
        picked?.takeIf { it in line.beats.indices && line.beats[it] > 0 }?.let(::place)?.let { mark ->
            drawLine(colors.TextTertiary, Offset(mark.x, top), Offset(mark.x, bottom), 1.dp.toPx())
            drawCircle(colors.CardBackground, 7.dp.toPx(), mark)
            drawCircle(color, 5.dp.toPx(), mark)
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = LionSpace.x2).heightIn(min = LionSpace.x22), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(clockText(0), style = label)
        val read = picked?.takeIf { it in line.beats.indices && line.beats[it] > 0 }
        if (read != null) Text("${clockText((line.from + line.step * read) / 1000)}  ·  ${stringResource(R.string.pulse_beats, line.beats[read])}", style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = colors.TextPrimary)
        else if (sets.isNotEmpty()) Text(stringResource(R.string.pulse_sets_note), style = label)
        Text(clockText(line.until / 1000), style = label)
    }
}
