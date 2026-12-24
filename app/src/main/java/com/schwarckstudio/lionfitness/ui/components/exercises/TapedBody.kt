package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.logic.musclesBehind
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlin.math.roundToInt

/** Por dónde pasa la cinta: a qué altura y de qué borde a qué borde, en las medidas de [BodyShapes]. */
internal class TapeSpot(val y: Float, val from: Float, val to: Float) {
    val center: Float get() = (from + to) / 2
    /** Lo que baja por delante: la cinta rodea, no corta. */
    val dip: Float get() = (to - from) * 0.09f
}

/** Sacado del contorno de cada cuerpo. En brazos y piernas, el de la izquierda del dibujo. */
internal fun BodyMetric.tapeOn(form: BodyForm): TapeSpot? {
    val isMale = form != BodyForm.Female
    return when (this) {
        BodyMetric.NECK -> if (isMale) TapeSpot(114f, 171f, 229f) else TapeSpot(146f, 177f, 223f)
        BodyMetric.SHOULDERS -> if (isMale) TapeSpot(200f, 61f, 339f) else TapeSpot(212f, 113f, 287f)
        BodyMetric.CHEST -> if (isMale) TapeSpot(258f, 109f, 291f) else TapeSpot(276f, 130f, 270f)
        BodyMetric.ARM -> if (isMale) TapeSpot(300f, 45f, 97f) else TapeSpot(300f, 94f, 124f)
        BodyMetric.WAIST -> if (isMale) TapeSpot(358f, 140f, 260f) else TapeSpot(362f, 150f, 250f)
        BodyMetric.HIPS -> if (isMale) TapeSpot(462f, 104f, 296f) else TapeSpot(478f, 114f, 286f)
        BodyMetric.THIGH -> if (isMale) TapeSpot(522f, 96f, 194f) else TapeSpot(522f, 111f, 195f)
        BodyMetric.CALF -> if (isMale) TapeSpot(708f, 111f, 183f) else TapeSpot(712f, 129f, 182f)
        else -> null
    }
}

/** El grosor de la cinta, y las marcas que lleva, en las medidas del dibujo. */
private const val TapeWidth = 8f
private const val TapeMark = 1.2f
private const val TapeMarkGap = 5f
private const val DashOn = 7f
private const val DashOff = 6f

/** La cinta alrededor de esa parte: con sus marcas si ya se midió y, si no, solo por dónde iría. */
private fun DrawScope.drawTape(spot: TapeSpot, isMeasured: Boolean, color: Color, marks: Color) {
    val path = Path().apply {
        moveTo(spot.from, spot.y)
        quadraticTo(spot.center, spot.y + spot.dip * 2, spot.to, spot.y)
    }
    if (!isMeasured) {
        drawPath(path, marks, style = Stroke(TapeWidth / 3, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(DashOn, DashOff))))
        return
    }
    drawPath(path, color, style = Stroke(TapeWidth))
    drawPath(path, marks, style = Stroke(TapeWidth / 2, pathEffect = PathEffect.dashPathEffect(floatArrayOf(TapeMark, TapeMarkGap))))
}

/** Cuánto se tiñen los músculos que hay bajo la cinta en [TapeCloseUp]. */
private const val UnderTape = 0.45f

/** Lo más cerca que se mira, en las medidas del dibujo. */
private const val ClosestTape = 150f

/** La parte del cuerpo que se mide, de cerca, con la cinta puesta. */
@Composable
fun TapeCloseUp(metric: BodyMetric, modifier: Modifier = Modifier) {
    val form = LocalBodyForm.current
    val side = BodyShapes.front(form)
    val spot = metric.tapeOn(form) ?: return
    val colors = bodyColors()
    val marks = LionTheme.colors.Sheet
    val behind = remember(metric) { metric.musclesBehind.toSet() }
    Canvas(modifier.drawnOnce()) {
        val window = Rect(Offset(spot.center, spot.y + spot.dip), ((spot.to - spot.from) * 1.25f).coerceAtLeast(ClosestTape) / 2)
        drawBody(side, window, colors, fibers = true) { if (it.muscle in behind) UnderTape else 0f }
        onBody(window) { drawTape(spot, isMeasured = true, colors.worked, marks) }
    }
}

/** El torso con una cinta en cada una de [metrics]: la primera, encendida. Dale ancho y alto en [modifier]. */
@Composable
fun TapedTorso(metrics: List<BodyMetric>, modifier: Modifier = Modifier) {
    val form = LocalBodyForm.current
    val side = BodyShapes.front(form)
    val colors = bodyColors()
    val marks = LionTheme.colors.CardBackground
    val other = LionTheme.colors.TextPrimary
    val first = LionTheme.colors.ChartSecond
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val waist = metrics.firstOrNull()?.tapeOn(form)?.y ?: TorsoAt
        val window = Rect(Offset(BodyShapes.WIDTH / 2, waist.coerceIn(TorsoAt - 40f, TorsoAt + 260f)), TorsoWide / 2)
        drawBody(side, window, colors, fibers = true) { 0f }
        onBody(window) { metrics.forEachIndexed { index, metric -> metric.tapeOn(form)?.let { drawTape(it, isMeasured = true, if (index == 0) first else other, marks) } } }
    }
}

/** Dónde se centra el torso y cuánto se ve de ancho, en las medidas del dibujo. */
private const val TorsoAt = 320f
private const val TorsoWide = 300f

/** Dibuja en las medidas del cuerpo lo que se ve por [window], igual que [drawBody]. */
private fun DrawScope.onBody(window: Rect, draw: DrawScope.() -> Unit) {
    val scale = minOf(size.width / window.width, size.height / window.height)
    withTransform({
        translate(size.width / 2, size.height / 2)
        scale(scale, scale, pivot = Offset.Zero)
        translate(-window.center.x, -window.center.y)
    }, draw)
}

/** Las que se apuntan a la izquierda del dibujo; las demás, a la derecha. */
private val LeftSide = setOf(BodyMetric.SHOULDERS, BodyMetric.ARM, BodyMetric.THIGH, BodyMetric.CALF)

private val LeaderWidth = 1.dp
private val LeaderDot = 2.5.dp

/** Qué parte del ancho ocupa el cuerpo entre las dos columnas de cifras. */
private const val BodyShare = 0.54f

/**
 * El cuerpo de frente con la cinta en cada sitio que se mide, y a los lados el [label] de cada uno, unido con una línea.
 * [measured] son los que ya tienen medida; [least], lo mínimo que mide de alto.
 */
@Composable
fun TapedBody(metrics: List<BodyMetric>, measured: Set<BodyMetric>, modifier: Modifier = Modifier, least: Dp = LionTheme.tokens.blocks.tape.dp, label: @Composable (BodyMetric, isLeft: Boolean) -> Unit) {
    val form = LocalBodyForm.current
    val side = BodyShapes.front(form)
    val colors = bodyColors()
    val marks = LionTheme.colors.Background
    val guide = LionTheme.colors.TextTertiary
    val space = LionSpace.x4
    var leaders by remember { mutableStateOf(emptyList<Leader>()) }
    Layout(
        contents = listOf(
            {
                Canvas(Modifier.fillMaxSize().drawnOnce()) {
                    drawBody(side, side.whole, colors, fibers = true) { 0f }
                    onBody(side.whole) { metrics.forEach { metric -> metric.tapeOn(form)?.let { drawTape(it, metric in measured, colors.worked, if (metric in measured) marks else guide) } } }
                    leaders.forEach { leader ->
                        val line = Path().apply {
                            moveTo(leader.from.x, leader.from.y)
                            // Sale recta del texto y se inclina al llegar al cuerpo
                            lineTo(leader.from.x + (leader.to.x - leader.from.x) * 0.3f, leader.from.y)
                            lineTo(leader.to.x, leader.to.y)
                        }
                        drawPath(line, guide, style = Stroke(LeaderWidth.toPx(), cap = StrokeCap.Round))
                        drawCircle(guide, LeaderDot.toPx(), leader.to)
                    }
                }
            },
            { metrics.forEach { label(it, it in LeftSide) } }
        ),
        modifier = modifier
    ) { (body, labels), constraints ->
        val width = constraints.maxWidth
        val center = (width * BodyShare).roundToInt()
        val column = (width - center) / 2
        val texts = labels.map { it.measure(Constraints(maxWidth = column)) }
        val gap = space.roundToPx()
        // Si los textos son grandes, el cuerpo crece con ellos: nunca se pisan
        val height = maxOf(least.roundToPx(), listOf(true, false).maxOf { left -> metrics.indices.filter { (metrics[it] in LeftSide) == left }.sumOf { texts[it].height + gap } })
        val scale = minOf(center / side.whole.width, height / side.whole.height)
        fun onScreen(x: Float, y: Float) = Offset(center / 2f + (x - side.whole.center.x) * scale, height / 2f + (y - side.whole.center.y) * scale)
        val tops = IntArray(metrics.size)
        listOf(true, false).forEach { left ->
            val mine = metrics.indices.filter { (metrics[it] in LeftSide) == left }
            val places = stacked(mine.map { onScreen(0f, metrics[it].tapeOn(form)?.y ?: 0f).y.roundToInt() - texts[it].height / 2 }, mine.map { texts[it].height + gap }, height)
            mine.forEachIndexed { index, at -> tops[at] = places[index] }
        }
        // El dibujo ocupa solo su columna; las líneas salen de ella hacia los textos
        val drawing = body.first().measure(Constraints.fixed(center, height))
        leaders = metrics.mapIndexedNotNull { index, metric ->
            val spot = metric.tapeOn(form) ?: return@mapIndexedNotNull null
            val isLeft = metric in LeftSide
            Leader(
                Offset(if (isLeft) texts[index].width + space.toPx() - column else center + column - texts[index].width - space.toPx(), tops[index] + texts[index].height / 2f),
                onScreen(if (isLeft) spot.from else spot.to, spot.y)
            )
        }
        layout(width, height) {
            drawing.place((width - center) / 2, 0)
            texts.forEachIndexed { index, text -> text.place(if (metrics[index] in LeftSide) 0 else width - text.width, tops[index]) }
        }
    }
}

/** Coloca cosas de alto [heights] lo más cerca posible de donde quieren ir, [wanted], sin pisarse ni salirse de [height]. */
internal fun stacked(wanted: List<Int>, heights: List<Int>, height: Int): List<Int> {
    val places = IntArray(wanted.size)
    var free = 0
    wanted.forEachIndexed { index, top ->
        places[index] = maxOf(top, free)
        free = places[index] + heights[index]
    }
    var limit = height
    for (index in places.indices.reversed()) {
        places[index] = minOf(places[index], limit - heights[index])
        limit = places[index]
    }
    return places.toList()
}

private class Leader(val from: Offset, val to: Offset)
