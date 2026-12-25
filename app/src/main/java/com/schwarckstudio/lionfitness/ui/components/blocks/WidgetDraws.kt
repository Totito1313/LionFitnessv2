package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.exerciseFigure
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.plateColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// Los dibujos de los widgets. Lo que cuentan lo dice el texto que llevan al lado: para TalkBack no existen.

/** Lo que miden un disco de alto y de canto, respecto al alto del dibujo. */
private fun plateShape(weight: Double): Pair<Float, Float> = when {
    weight >= 25 -> 1f to 0.17f
    weight >= 20 -> 1f to 0.15f
    weight >= 15 -> 0.88f to 0.135f
    weight >= 10 -> 0.72f to 0.12f
    weight >= 5 -> 0.5f to 0.105f
    weight >= 2.5 -> 0.4f to 0.09f
    else -> 0.32f to 0.075f
}

private const val PlateGap = 0.022f
private const val Shaft = 0.075f
private const val Sleeve = 0.14f
private const val Collar = 0.3f

private fun DrawScope.bar(color: Color, from: Float, to: Float, thick: Float) = drawRoundRect(color, Offset(from, center.y - thick / 2), Size(to - from, thick), CornerRadius(thick * 0.3f))

private fun DrawScope.plate(color: Color, edge: Color, left: Float, width: Float, height: Float, isPending: Boolean) {
    val corner = CornerRadius(min(width / 2, height * 0.06f))
    val at = Offset(left, center.y - height / 2)
    if (isPending) {
        val line = 1.5.dp.toPx()
        drawRoundRect(edge, at + Offset(line / 2, line / 2), Size(width - line, height - line), corner, Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(line * 2, line * 2))))
    } else {
        drawRoundRect(color, at, Size(width, height), corner)
        // El de 5 es casi blanco: en claro necesita un filo
        drawRoundRect(edge.copy(alpha = edge.alpha * 0.35f), at, Size(width, height), corner, Stroke(0.75.dp.toPx()))
    }
}

/**
 * Una barra con sus discos a escala. [plates]: los de un lado, del más pesado al más ligero. [isHalf]: solo la punta derecha, para que
 * salga del borde de la tarjeta. Los últimos [pending] aún no se ponen: van punteados. Dale ancho y alto en [modifier].
 */
@Composable
internal fun Barbell(plates: List<Double>, modifier: Modifier, isHalf: Boolean = false, pending: Int = 0) {
    val colors = LionTheme.colors
    val steel = colors.TextTertiary
    val edge = colors.TextSecondary
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val tall = size.height
        val natural = plates.sumOf { (plateShape(it).second + PlateGap).toDouble() }.toFloat() * tall
        // Muchos discos no se salen: se estrechan
        val room = (if (isHalf) size.width - tall * 0.5f else size.width / 2 - tall * 0.42f).coerceAtLeast(1f)
        val fit = min(1f, room / natural.coerceAtLeast(1f))
        fun side(start: Float, direction: Int) {
            var x = start
            plates.forEachIndexed { index, weight ->
                val (height, width) = plateShape(weight)
                val thick = width * tall * fit
                plate(colors.plateColor(weight), edge, if (direction > 0) x else x - thick, thick, height * tall, index >= plates.size - pending)
                x += direction * (thick + PlateGap * tall * fit)
            }
        }
        if (isHalf) {
            val stop = tall * 0.32f
            bar(steel, 0f, stop, Shaft * tall)
            bar(steel, stop, size.width, Sleeve * tall)
            bar(steel, stop - tall * 0.03f, stop + tall * 0.06f, Collar * tall)
            side(stop + tall * 0.1f, 1)
        } else {
            val end = natural * fit + tall * 0.34f
            bar(steel, end, size.width - end, Shaft * tall)
            listOf(0f to end, size.width - end to size.width).forEach { (from, to) -> bar(steel, from, to, Sleeve * tall) }
            bar(steel, end - tall * 0.07f, end + tall * 0.02f, Collar * tall)
            bar(steel, size.width - end - tall * 0.02f, size.width - end + tall * 0.07f, Collar * tall)
            side(size.width - end + tall * 0.1f, 1)
            side(end - tall * 0.1f, -1)
        }
    }
}

/**
 * Una barra que se va cargando: hay sitio para todos los [plates] de cada lado y solo se ven los [loaded] primeros. El que se acaba de poner entra desde la
 * punta. El siguiente va punteado, salvo con [marksNext] apagado. Con [onPoster], el acero es del color de la tinta clara.
 */
@Composable
internal fun LoadingBarbell(plates: List<Double>, loaded: Int, modifier: Modifier, marksNext: Boolean = true, onPoster: Boolean = false) {
    val colors = LionTheme.colors
    val steel = if (onPoster) colors.OnDark.copy(alpha = LionVeil.Strong) else colors.TextTertiary
    val edge = if (onPoster) colors.OnDark else colors.TextSecondary
    val motion = LionTheme.tokens.motion
    val put by animateFloatAsState(loaded.toFloat(), tween(motion.long, easing = LionEasing), label = "plates")
    Canvas(modifier.clearAndSetSemantics { }) {
        val tall = size.height
        val natural = plates.sumOf { (plateShape(it).second + PlateGap).toDouble() }.toFloat() * tall
        val fit = min(1f, (size.width / 2 - tall * 0.42f).coerceAtLeast(1f) / natural)
        val end = natural * fit + tall * 0.34f
        bar(steel, end, size.width - end, Shaft * tall)
        listOf(0f to end, size.width - end to size.width).forEach { (from, to) -> bar(steel, from, to, Sleeve * tall) }
        bar(steel, end - tall * 0.07f, end + tall * 0.02f, Collar * tall)
        bar(steel, size.width - end - tall * 0.02f, size.width - end + tall * 0.07f, Collar * tall)
        fun side(start: Float, direction: Int) {
            var x = start
            plates.forEachIndexed { index, weight ->
                val (height, width) = plateShape(weight)
                val thick = width * tall * fit
                val on = (put - index).coerceIn(0f, 1f)
                val left = if (direction > 0) x else x - thick
                if (on > 0f) plate(colors.plateColor(weight).copy(alpha = on), edge.copy(alpha = edge.alpha * on), left + direction * (1f - on) * tall * SlideIn, thick, height * tall, false)
                else if (marksNext && index == loaded) plate(steel, edge, left, thick, height * tall, true)
                x += direction * (thick + PlateGap * tall * fit)
            }
        }
        side(size.width - end + tall * 0.1f, 1)
        side(end - tall * 0.1f, -1)
    }
}

/** Desde cuánto más afuera entra un disco, en alturas del dibujo. */
private const val SlideIn = 0.9f

/** Los colores que se van turnando en la barra de la racha: cuatro semanas de cada uno. */
private val StreakPlates = listOf(25.0, 20.0, 15.0, 10.0)
private const val WeeksPerColor = 4

/** Hasta estas semanas, un disco cada una; más, no se distinguirían: cada disco pasa a ser cuatro. */
private const val MostThin = 20

/** Una semana seguida, un disco. Con [isPending], el de esta semana está por ganar. */
@Composable
internal fun StreakBar(weeks: Int, isPending: Boolean, modifier: Modifier) {
    val colors = LionTheme.colors
    val shown = if (weeks <= MostThin) List(weeks) { colors.plateColor(StreakPlates[it / WeeksPerColor % StreakPlates.size]) } else List(weeks / WeeksPerColor) { colors.plateColor(StreakPlates[it % StreakPlates.size]) }
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val steel = colors.TextTertiary
        val start = size.height * 0.24f
        val slots = (shown.size + if (isPending) 1 else 0).coerceAtLeast(MinSlots)
        val step = min((size.width - start) / (slots + 1), size.height * 0.24f)
        bar(steel, 0f, start * 0.8f, size.height * 0.09f)
        bar(steel, start * 0.7f, size.width, size.height * 0.16f)
        bar(steel, start * 0.55f, start * 0.85f, size.height * 0.4f)
        shown.forEachIndexed { index, color -> plate(color, colors.TextSecondary, start + index * step, step * 0.78f, size.height, false) }
        if (isPending) plate(steel, colors.TextSecondary, start + shown.size * step, step * 0.78f, size.height, true)
    }
}

private const val MinSlots = 8

/** Las semanas seguidas alrededor de un círculo, con lo que vaya en medio. */
@Composable
internal fun StreakRing(weeks: Int, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    val colors = LionTheme.colors
    val count = weeks.coerceIn(1, MostInRing)
    val tones = List(count) { colors.plateColor(StreakPlates[it / WeeksPerColor % StreakPlates.size]) }
    Box(modifier.drawnOnce().drawBehind {
        val line = size.minDimension * 0.12f
        val each = 360f / count
        tones.forEachIndexed { index, color -> if (weeks > 0) drawArc(color, -90f + index * each + each * 0.1f, each * 0.8f, false, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), style = Stroke(line)) }
        if (weeks == 0) drawCircle(colors.Track, (size.minDimension - line) / 2, style = Stroke(line))
    }, Alignment.Center, content = content)
}

private const val MostInRing = 52

/** Una fila de casillas: las primeras [done], hechas; las [missing] que siguen, punteadas. */
@Composable
internal fun RepDots(done: Int, missing: Int, modifier: Modifier = Modifier, height: Dp = 12.dp) {
    val gold = LionTheme.colors.Gold
    val edge = LionTheme.colors.GoldText
    Canvas(modifier.fillMaxWidth().height(height).clearAndSetSemantics { }.drawnOnce()) {
        val count = done + missing
        val gap = min(4.dp.toPx(), size.width / count * 0.25f)
        val each = (size.width - gap * (count - 1)) / count
        val line = 1.5.dp.toPx()
        repeat(count) { index ->
            val left = index * (each + gap)
            if (index < done) drawRoundRect(gold, Offset(left, 0f), Size(each, size.height), CornerRadius(size.height / 2))
            else drawRoundRect(edge, Offset(left + line / 2, line / 2), Size(each - line, size.height - line), CornerRadius(size.height / 2), Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(line * 2.4f, line * 1.8f))))
        }
    }
}

/** Una fila de casillas llenas y vacías, de un mismo color. */
@Composable
internal fun Steps(done: Int, of: Int, color: Color, rest: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) = Row(modifier.fillMaxWidth().height(height), Arrangement.spacedBy(LionSpace.x4)) {
    repeat(of) { Box(Modifier.weight(1f).fillMaxHeight().clip(LionShapes.Pill).background(if (it < done) color else rest)) }
}

/** Una medalla que se llena desde abajo según [progress]. */
@Composable
internal fun FillingMedal(icon: ImageVector, color: Color, progress: Float, size: Dp, modifier: Modifier = Modifier) {
    val track = LionTheme.colors.Track
    Box(modifier.size(size).clip(CircleShape).background(track).drawBehind { (this.size.height * (1 - progress.coerceIn(0f, 1f))).let { drawRect(color, Offset(0f, it), Size(this.size.width, this.size.height - it)) } }, Alignment.Center) {
        // Sobre lo vacío, en claro, el blanco no se vería
        Icon(icon, null, tint = if (progress > 0.5f || LionTheme.isDark) LionTheme.colors.OnDark else LionTheme.colors.TextPrimary, modifier = Modifier.size(size * 0.5f))
    }
}

/** Un disco de oro con lo que se hizo grabado, y otros [behind] asomando detrás. */
@Composable
internal fun GoldPlate(name: String, work: BodyWork, behind: Int, size: Dp, modifier: Modifier = Modifier) {
    val gold = LionTheme.colors.Gold
    val ink = LionTheme.colors.Ink
    val figure = exerciseFigure(name)
    // Los de detrás se salen de su sitio: en una capa propia quedarían cortados
    Box(modifier.size(size).clearAndSetSemantics { }.drawBehind {
        fun disc(at: Offset, color: Color) {
            val radius = this.size.minDimension / 2
            val rim = lerp(color, ink, 0.3f)
            drawCircle(rim, radius, at)
            drawCircle(color, radius * 0.95f, at)
            drawCircle(rim, radius * 0.74f, at, style = Stroke(radius * 0.045f))
            repeat(12) { (it * PI / 6).toFloat().let { angle -> drawCircle(rim, radius * 0.035f, at + Offset(cos(angle), sin(angle)) * (radius * 0.86f)) } }
        }
        val step = this.size.width * 0.22f
        for (index in min(behind, 2) downTo 1) disc(center + Offset(step * index, step * 0.24f * index), lerp(gold, ink, 0.2f + 0.16f * index))
        disc(center, lerp(gold, ink, 0.06f))
    }, Alignment.Center) {
        if (figure != null) Icon(painterResource(figure.drawable), null, tint = ink, modifier = Modifier.size(size * 0.56f))
        else ExerciseMark(name, work, lerp(gold, ink, 0.3f), size = size * 0.6f)
    }
}

/** Una escalera con alguien a [missing] escalones de arriba. */
@Composable
internal fun Stairs(name: String, missing: Int, modifier: Modifier) {
    val colors = LionTheme.colors
    val figure = exerciseFigure(name)
    val onStep = (StairSteps - missing).coerceAtLeast(1)
    Box(modifier.clearAndSetSemantics { }) {
        Canvas(Modifier.fillMaxSize().drawnOnce()) {
            val step = size.width / StairSteps
            repeat(StairSteps) { index ->
                val height = size.height * (0.16f + 0.42f * (index + 1) / StairSteps)
                drawRoundRect(if (index < onStep) colors.Track else if (index == StairSteps - 1) colors.Gold else colors.Gold.copy(alpha = 0.45f), Offset(index * step, size.height - height), Size(step * 0.9f, height + 12.dp.toPx()), CornerRadius(5.dp.toPx()))
            }
        }
        if (figure != null) BoxWithConstraints(Modifier.fillMaxSize()) {
            val step = maxWidth / StairSteps
            val side = maxHeight * 0.34f
            val top = maxHeight * (1 - (0.16f + 0.42f * onStep / StairSteps)) - side
            Icon(painterResource(figure.drawable), null, tint = colors.TextPrimary, modifier = Modifier.offset(step * (onStep - 0.55f) - side / 2, top).size(side))
        }
    }
}

private const val StairSteps = 6

/** Un nivel de burbuja: [lean] va de -1, todo a la izquierda, a 1. Entre las dos rayas, parejo. */
@Composable
internal fun Level(lean: Float, isEven: Boolean, modifier: Modifier) {
    val colors = LionTheme.colors
    val bubble = if (isEven) colors.PositiveText else colors.WarningText
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        drawRoundRect(colors.Track, cornerRadius = CornerRadius(size.height / 2))
        // Las rayas caen justo donde se deja de estar parejo
        listOf(-EvenReach, EvenReach).forEach { reach -> (center.x + reach * (size.width - size.height) / 2).let { drawLine(colors.TextTertiary, Offset(it, 0f), Offset(it, size.height), 1.5.dp.toPx()) } }
        val wide = size.height * 1.3f
        val room = (size.width - wide) / 2 - 3.dp.toPx()
        drawRoundRect(bubble, Offset(center.x + lean.coerceIn(-1f, 1f) * room - wide / 2, 3.dp.toPx()), Size(wide, size.height - 6.dp.toPx()), CornerRadius(size.height / 2))
    }
}

/** Lo que se inclina un reparto de 60 a 40, que aún es parejo. */
internal const val EvenReach = 0.2f

/** Cada parte, un pétalo: cuanto más lleva, más sale. */
@Composable
internal fun RoseChart(shares: List<Float>, tones: List<Color>, modifier: Modifier) = Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
    val most = shares.maxOrNull()?.takeIf { it > 0 } ?: return@Canvas
    val each = 360f / shares.size
    shares.forEachIndexed { index, share ->
        // Por área, no por radio: si no, lo que lleva el doble parecería llevar cuatro veces más
        val radius = size.minDimension / 2 * sqrt(share / most)
        drawArc(tones[index], -90f + index * each + 1.5f, each - 3f, true, center - Offset(radius, radius), Size(radius * 2, radius * 2))
    }
}

/** Media esfera de [from] a [to], con la aguja en [value]. */
@Composable
internal fun Gauge(value: Float, from: Float, to: Float, color: Color, modifier: Modifier) {
    val track = LionTheme.colors.Track
    val dot = LionTheme.colors.TextPrimary
    val card = LionTheme.colors.CardBackground
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val line = size.width * 0.11f
        val along = ((value - from) / (to - from)).coerceIn(0f, 1f)
        val area = Size(size.width - line * 1.4f, size.width - line * 1.4f)
        val at = Offset(line * 0.7f, line * 0.7f)
        drawArc(track, 180f, 180f, false, at, area, style = Stroke(line, cap = StrokeCap.Round))
        if (along > 0f) drawArc(color, 180f, 180f * along, false, at, area, style = Stroke(line, cap = StrokeCap.Round))
        val angle = PI.toFloat() * (1 + along)
        val tip = Offset(size.width / 2 + cos(angle) * area.width / 2, at.y + area.height / 2 + sin(angle) * area.height / 2)
        drawCircle(card, line * 0.7f, tip)
        drawCircle(dot, line * 0.5f, tip)
    }
}

/** Un trozo de una rueda. */
internal class Slice(val value: Float, val color: Color)

/** Lo hecho alrededor de un círculo, cada trozo de su color, y lo que falta hasta [whole] sin él. */
@Composable
internal fun Wheel(slices: List<Slice>, whole: Float, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    val track = LionTheme.colors.Track
    val most = maxOf(whole, slices.sumOf { it.value.toDouble() }.toFloat()).coerceAtLeast(1f)
    Box(modifier.drawnOnce().drawBehind {
        val line = size.minDimension * 0.13f
        val area = Size(size.minDimension - line, size.minDimension - line)
        val at = Offset(line / 2, line / 2)
        drawArc(track, 0f, 360f, false, at, area, style = Stroke(line))
        var from = -90f
        slices.forEach { slice ->
            val sweep = 360f * slice.value / most
            drawArc(slice.color, from, (sweep - 2.5f).coerceAtLeast(1f), false, at, area, style = Stroke(line))
            from += sweep
        }
    }, Alignment.Center, content = content)
}

/** Dos meses sumándose a la vez: el de ahora, con su terreno relleno y hasta hoy; el de antes, entero y de puntos. */
@Composable
internal fun RaceChart(now: List<Double>, before: List<Double>, modifier: Modifier) {
    val colors = LionTheme.colors
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val most = maxOf(now.maxOrNull() ?: 0.0, before.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
        val days = maxOf(before.size, now.size).coerceAtLeast(2)
        val dot = 5.dp.toPx()
        fun point(day: Int, value: Double) = Offset(dot + day * (size.width - dot * 2) / (days - 1), size.height - dot - (value / most).toFloat() * (size.height - dot * 2.6f))
        fun line(values: List<Double>) = Path().apply { values.forEachIndexed { day, value -> point(day, value).let { if (day == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } } }
        if (before.any { it > 0 }) drawPath(line(before), colors.TextTertiary, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 6.dp.toPx()))))
        if (now.isEmpty()) return@Canvas
        val end = point(now.lastIndex, now.last())
        drawPath(line(now).apply { lineTo(end.x, size.height); lineTo(point(0, 0.0).x, size.height); close() }, colors.Chart.copy(alpha = 0.16f))
        drawPath(line(now), colors.Chart, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        before.getOrNull(now.lastIndex)?.let { drawCircle(colors.TextTertiary, 3.5.dp.toPx(), point(now.lastIndex, it)) }
        drawCircle(colors.CardBackground, 7.dp.toPx(), end)
        drawCircle(colors.Chart, dot, end)
    }
}

/** Discos apilados: tantos como diga [count], de abajo arriba. */
@Composable
internal fun PlatePile(count: Float, most: Float, modifier: Modifier) {
    val colors = LionTheme.colors
    val red = colors.plateColor(25.0)
    val blue = colors.plateColor(20.0)
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val slots = most.coerceAtLeast(PileSlots)
        val each = size.height / slots
        repeat(count.toInt()) { index ->
            val inset = if (index % 2 == 0) size.width * 0.03f else 0f
            drawRoundRect(if (index / 2 % 2 == 0) red else blue, Offset(inset, size.height - (index + 1) * each), Size(size.width - inset * 2, each * 0.84f), CornerRadius(each * 0.42f))
        }
    }
}

private const val PileSlots = 6f

/** Las 24 horas en una esfera, con una marca donde se empezó cada entreno y la aguja en la hora de siempre. */
@Composable
internal fun HourDial(starts: Map<Pair<Int, Int>, Int>, usual: Int, modifier: Modifier) {
    val colors = LionTheme.colors
    val warm = colors.ChartSecond
    val byHour = starts.entries.groupBy({ it.key.second }, { it.value }).mapValues { it.value.sum() }
    val most = byHour.values.maxOrNull() ?: 1
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val line = size.minDimension * 0.1f
        val radius = (size.minDimension - line * 1.3f) / 2
        drawCircle(colors.Track, radius, style = Stroke(line))
        // Las doce de la noche arriba; cada hora, quince grados
        byHour.forEach { (hour, times) ->
            drawArc(warm.copy(alpha = 0.35f + 0.65f * times / most), hour * 15f - 90f + 1.5f, 12f, false, center - Offset(radius, radius), Size(radius * 2, radius * 2), style = Stroke(line * (0.9f + 0.4f * times / most)))
        }
        repeat(8) { index -> rotate(index * 45f) { drawLine(colors.TextTertiary, Offset(center.x, center.y - radius + line * 0.95f), Offset(center.x, center.y - radius + line * if (index % 2 == 0) 1.6f else 1.3f), 1.5.dp.toPx(), StrokeCap.Round) } }
        rotate(usual / 4f) { drawLine(colors.TextPrimary, center, Offset(center.x, center.y - radius * 0.52f), 3.dp.toPx(), StrokeCap.Round) }
        drawCircle(colors.TextPrimary, 3.5.dp.toPx())
    }
}

private const val FlamePath = "M55.8 12.6C66.03 28.36 82 39.53 82 64C82 81.67 67.67 96 50 96C32.33 96 18 81.67 18 64C18 54.21 21.42 47.36 25.53 41.38C28.7 37.1 32.51 37.52 34.59 42.39C34.75 42.59 34.9 42.79 35.06 42.99C39.67 45.31 43.92 43.27 45.19 38.12C45.95 31.09 45.41 22.82 46.81 13.58C48.66 6.28 52.44 5.87 55.8 12.6Z"

/** Una llama con lo que vaya dentro. */
@Composable
internal fun FlameShape(color: Color, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    val path = remember { PathParser().parsePathString(FlamePath).toPath() }
    Box(modifier.drawnOnce().drawBehind { scale(size.minDimension / 100f, Offset.Zero) { drawPath(path, color) } }, Alignment.Center, content = content)
}

/** El hueco de algo que falta. */
@Composable
internal fun Modifier.dashed(): Modifier = LionTheme.colors.TextTertiary.let { color ->
    drawnOnce().drawBehind { 1.5.dp.toPx().let { line -> drawRoundRect(color, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), CornerRadius(size.height / 2), Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(line * 3, line * 2.4f)))) } }
}

/** Los kilos en discos a un lado de un balancín y, al otro, en alto, lo que pesa menos. */
@Composable
internal fun Seesaw(modifier: Modifier, vehicle: @Composable (Modifier) -> Unit) {
    val colors = LionTheme.colors
    val plates = listOf(25.0, 25.0, 20.0, 20.0).map { colors.plateColor(it) }
    val tilt = SeesawTilt
    Box(modifier.clearAndSetSemantics { }) {
        Canvas(Modifier.fillMaxSize().drawnOnce()) {
            val pivot = Offset(size.width / 2, size.height * 0.72f)
            drawPath(Path().apply { moveTo(pivot.x, pivot.y); lineTo(pivot.x - size.height * 0.16f, size.height); lineTo(pivot.x + size.height * 0.16f, size.height); close() }, colors.TextTertiary)
            rotate(-tilt, pivot) {
                val thick = size.height * 0.055f
                drawRoundRect(colors.TextTertiary, Offset(0f, pivot.y - thick / 2), Size(size.width, thick), CornerRadius(thick / 2))
                val each = size.height * 0.105f
                plates.forEachIndexed { index, color -> drawRoundRect(color, Offset(size.width * 0.03f, pivot.y - thick / 2 - (index + 1) * each), Size(size.width * 0.3f, each * 0.86f), CornerRadius(each * 0.35f)) }
            }
        }
        vehicle(Modifier.align(Alignment.TopEnd).fillMaxWidth(0.54f).rotate(-tilt))
    }
}

private const val SeesawTilt = 12f
