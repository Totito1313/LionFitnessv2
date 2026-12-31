package com.schwarckstudio.lionfitness.ui.components.phone

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.GlanceDay
import com.schwarckstudio.lionfitness.domain.logic.PhoneGlance
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.service.PhonePiece
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyColors
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyShapes
import com.schwarckstudio.lionfitness.ui.components.exercises.bestSide
import com.schwarckstudio.lionfitness.ui.components.exercises.colorIn
import com.schwarckstudio.lionfitness.ui.components.exercises.drawBody
import com.schwarckstudio.lionfitness.ui.components.exercises.focusFor
import com.schwarckstudio.lionfitness.ui.components.exercises.onBody
import com.schwarckstudio.lionfitness.ui.components.exercises.pieces
import com.schwarckstudio.lionfitness.ui.components.exercises.placeIn
import com.schwarckstudio.lionfitness.ui.components.exercises.posterColorsIn
import com.schwarckstudio.lionfitness.ui.components.exercises.strength
import com.schwarckstudio.lionfitness.ui.components.exercises.windowOn
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekDayName
import java.time.YearMonth
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Los widgets del teléfono, con el mismo dibujo que los del reloj: el color de la rutina de hoy, la cifra en grande y el cuerpo. Tienen tres formas, según cómo los estire la persona: en una fila,
 * una píldora; en dos o más, una tarjeta ancha o una cuadrada, con las esquinas de los demás widgets del teléfono para que casen con ellos. [colors] son los de lo oscuro, que es sobre lo que van siempre.
 *
 * Todo se coloca en un lienzo de medida fija y se pinta al tamaño del hueco: así se ve igual en una cuadrícula de cuatro y en una de cinco.
 */
class PillArt(private val context: Context, private val colors: LionColors, private val look: Appearance, private val tokens: DesignTokens, private val form: BodyForm) {
    private enum class Shape { Strip, Wide, Block }

    /** El sitio que hay en el lienzo. [unit]: lo que mide allí un dp. [round]: el radio de las esquinas; [left], desde dónde se escribe. */
    private class Room(val shape: Shape, val wide: Float, val tall: Float, unit: Float) {
        val round = if (shape == Shape.Strip) tall / 2 else Corner * unit
        val left = when (shape) { Shape.Strip -> 44f; Shape.Wide -> 42f; Shape.Block -> 34f }
        val all = Rect(0f, 0f, wide, tall)
        val middle = wide / 2

        /** Lo más corto, dos columnas en una fila: el dibujo se queda con un rincón. */
        val isTight = shape == Shape.Strip && wide < 420f

        /** Un hueco más ancho que el del reloj: caben más cosas a los lados. */
        val isLong = shape != Shape.Block && wide > tall * if (shape == Shape.Strip) 3.1f else 1.7f

        /** Lo que ocupa lo escrito a la izquierda, con el dibujo al otro lado. */
        val words = if (shape == Shape.Block) wide - left * 2 else minOf(wide * 0.54f, 330f)
    }

    /** Un color, y los tonos que salen de él. Como en el reloj, pero menos apagados: aquí van sobre un fondo de pantalla y no sobre negro. */
    private inner class Tone(val accent: Color) {
        val deep = lerp(colors.Ink, accent, 0.3f)
        val middle = lerp(colors.Ink, accent, 0.64f)
        val pale = lerp(colors.OnDark, accent, 0.26f)
    }

    private val measurer = TextMeasurer(createFontFamilyResolver(context), Density(1f), LayoutDirection.Ltr)
    private val screen = Density(context)

    /** Dónde cayó cada texto del último, y los que no cupieron: para comprobar que ninguno se pierde en una esquina. */
    internal val written = mutableListOf<Rect>()
    internal val cut = mutableListOf<String>()

    /** El radio de la forma del último, y su lienzo. */
    internal var canvas = Size.Zero
        private set
    internal var round = 0f
        private set

    private fun widget(size: DpSize, draw: DrawScope.(Room) -> Unit): ImageBitmap {
        val pixels = with(screen) { Size(size.width.toPx().coerceIn(1f, MostPixels), size.height.toPx().coerceIn(1f, MostPixels)) }
        val long = pixels.width / pixels.height
        val room = when {
            long >= PillFrom && size.height < StripUnder.dp -> Room(Shape.Strip, StripTall * long, StripTall, StripTall / size.height.value)
            long >= PillFrom -> Room(Shape.Wide, WideTall * long, WideTall, WideTall / size.height.value)
            // En grande no crece todo a la vez: caben más cosas, y no solo más gordas
            else -> (size.width.value * 2.05f).coerceIn(WideTall, 540f).let { Room(Shape.Block, it, it / long, it / size.width.value) }
        }
        written.clear()
        cut.clear()
        canvas = Size(room.wide, room.tall)
        round = room.round
        val image = ImageBitmap(pixels.width.roundToInt(), pixels.height.roundToInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), pixels) {
            withTransform({ scale(pixels.width / room.wide, pixels.height / room.tall, Offset.Zero) }) {
                clipPath(Path().apply { addRoundRect(RoundRect(room.all, CornerRadius(room.round))) }) { draw(room) }
            }
        }
        return image
    }

    private fun style(size: Float, isFigure: Boolean) =
        if (isFigure) TextStyle(fontFamily = look.titleFont.family, fontWeight = look.titleFont.weight, letterSpacing = look.titleFont.spacing, fontSize = size.sp) else TextStyle(fontFamily = look.bodyFont.family, fontWeight = FontWeight.Bold, fontSize = size.sp)

    /** [text] tan grande como quepa en [wide], sin pasar de [most] ni bajar de [least] veces eso. */
    private fun laid(text: String, most: Float, wide: Float, isFigure: Boolean, least: Float): TextLayoutResult {
        val natural = measurer.measure(text, style(most, isFigure), softWrap = false, maxLines = 1).size.width
        val size = if (natural <= wide) most else (most * wide / natural * 0.99f).coerceAtLeast(most * least)
        return measurer.measure(text, style(size, isFigure), TextOverflow.Ellipsis, softWrap = false, maxLines = 1, constraints = Constraints(maxWidth = wide.toInt().coerceAtLeast(1)))
    }

    /** Escribe con el centro de la línea en [y]: con otra letra puesta en Aspecto sigue en su sitio. Devuelve dónde acaba. */
    private fun DrawScope.say(text: String, x: Float, y: Float, most: Float, wide: Float, color: Color = colors.OnDark, isFigure: Boolean = false, centred: Boolean = false, least: Float = if (isFigure) 0.5f else 0.72f): Float {
        val line = laid(text, most, wide, isFigure, least)
        val at = Offset(if (centred) x - line.size.width / 2f else x, y - line.size.height / 2f)
        drawText(line, color, at)
        if (line.isLineEllipsized(0)) cut += text
        written += Rect(at, Size(line.size.width.toFloat(), line.size.height.toFloat()))
        return at.x + line.size.width
    }

    private fun endOf(text: String, x: Float, most: Float, wide: Float, isFigure: Boolean = false): Float = x + laid(text, most, wide, isFigure, if (isFigure) 0.5f else 0.72f).size.width

    private fun DrawScope.fill(from: Color, to: Color, room: Room) = drawRect(Brush.linearGradient(listOf(from, to), Offset.Zero, Offset(room.wide, room.tall)), Offset.Zero, room.all.size)

    /** El cuerpo, fundido desde [clear], donde acaba lo escrito: un músculo encendido es blanco, y las letras también. */
    private fun DrawScope.body(work: BodyWork, kind: RoutineKind, room: Room, clear: Float) = drawIntoCanvas { under ->
        under.saveLayer(room.all, Paint())
        val main = work.focusFor(kind)
        val side = bestSide(form, main)
        val tall = when (room.shape) { Shape.Strip -> 600f; Shape.Wide -> 800f; Shape.Block -> room.wide * 2.3f }
        val scale = tall / BodyShapes.HEIGHT
        val center = when (room.shape) { Shape.Strip -> room.wide - 92f; Shape.Wide -> room.wide - 104f; Shape.Block -> room.wide * 0.8f }
        onBody(side.placeIn(room.all.size, main, scale, center / room.wide, focusY = if (room.shape == Shape.Block) 0.62f else 0.5f), scale) { pieces(side, posterColorsIn(colors, tokens.poster)) { work.strength(it, tokens.poster.helper) } }
        if (room.shape == Shape.Block) drawRect(Brush.horizontalGradient(0.4f to Color.Transparent, 1f to colors.Ink.copy(alpha = 0.8f), endX = room.wide), Offset.Zero, room.all.size, blendMode = BlendMode.DstIn)
        else drawRect(Brush.horizontalGradient(0f to Color.Transparent, 1f to colors.Ink, startX = clear - 14f, endX = clear + 76f), Offset.Zero, room.all.size, blendMode = BlendMode.DstIn)
        under.restore()
    }

    /** Las dos caras del cuerpo, con lo trabajado. */
    private fun DrawScope.bodies(work: BodyWork, area: Rect) {
        val heat = MusclePart.entries.associateWith { work.shade(it) }
        val most = heat.values.max().coerceAtLeast(1f)
        val inks = BodyColors(colors.OnDark.copy(alpha = 0.16f), colors.OnDark.copy(alpha = 0.1f), colors.OnDark, Color.Transparent)
        listOf(BodyShapes.front(form), BodyShapes.back(form)).forEachIndexed { index, side ->
            val half = area.width / 2
            inset(area.left + half * index, area.top, size.width - area.left - half * (index + 1), size.height - area.bottom) {
                drawBody(side, side.whole, inks, fibers = false) { part -> ((heat[part] ?: 0f) / most).let { if (it > 0f) 0.34f + 0.66f * it else 0f } }
            }
        }
    }

    private fun toneOf(glance: PhoneGlance) = Tone((glance.next?.what ?: glance.days.firstNotNullOfOrNull { it.routine })?.colorIn(colors) ?: colors.RoutineFull)

    /** «Lo que toca», con el botón de empezar si es hoy y cabe. */
    fun next(glance: PhoneGlance, size: DpSize): ImageBitmap = widget(size) { room ->
        val next = glance.next
        val routine = next?.what
        val tone = Tone(routine?.colorIn(colors) ?: colors.RoutineOther)
        fill(tone.accent, tone.deep, room)
        val label = when {
            next == null -> context.getString(R.string.phone_no_plan)
            next.daysAhead == 0 -> context.getString(R.string.phone_today_is)
            next.daysAhead == 1 -> context.getString(R.string.plans_tomorrow)
            else -> weekDayName((glance.today + next.daysAhead) % 7)
        }
        val name = routine?.name ?: context.getString(R.string.train_empty_title)
        val sets = routine?.exercises?.sumOf { it.sets.size }?.takeIf { it > 0 }?.let { context.resources.getQuantityString(R.plurals.phone_sets, it, it) }
        val note = listOfNotNull(sets, routine?.minutes?.takeIf { it > 0 }?.let { "$it min" }).joinToString(", ")
        val starts = startsHere(glance)
        val left = room.left
        val isStrip = room.shape == Shape.Strip
        val big = if (isStrip) 56f else if (room.shape == Shape.Wide) 76f else 72f
        val small = if (isStrip) 24f else 27f
        if (routine != null) body(routine.work, routine.kind, room, minOf(left + room.words, maxOf(endOf(name, left, big, room.words, true), endOf(note, left, small, room.words))))
        when (room.shape) {
            Shape.Strip -> {
                say(label, left, 42f, 25f, room.words, tone.pale)
                say(name, left, 90f, big, room.words, isFigure = true)
                if (note.isNotEmpty()) say(note, left, 137f, small, room.words)
            }
            Shape.Wide -> {
                val top = if (starts) 0f else 34f
                say(label, left, top + 71f, 28f, room.words + 46f, tone.pale)
                say(name, left, top + 130f, big, room.words, isFigure = true)
                if (note.isNotEmpty()) say(note, left, top + 193f, small, room.words)
                if (starts) button(left, 226f, tone)
            }
            Shape.Block -> {
                say(label, left, 56f, 27f, room.words, tone.pale)
                say(name, left, 112f, big, room.words, isFigure = true)
                if (note.isNotEmpty()) say(note, left, 168f, small, room.words)
                if (starts) button(left, room.tall - 102f, tone)
            }
        }
    }

    private fun DrawScope.button(x: Float, y: Float, tone: Tone) {
        val text = context.getString(R.string.quick_train)
        val wide = endOf(text, 0f, 27f, 160f)
        drawLine(colors.OnDark, Offset(x + 31f, y + 31f), Offset(x + 31f + wide + 44f, y + 31f), 62f, StrokeCap.Round)
        icon(UiIcons.Play, tone.accent, Offset(x + 18f, y + 16f), 30f)
        say(text, x + 58f, y + 31f, 27f, 160f, colors.Ink)
    }

    /** «Tu semana»: los siete días y, si hay sitio, los kilos, las series y los minutos. */
    fun week(glance: PhoneGlance, size: DpSize): ImageBitmap = widget(size) { room ->
        val tone = toneOf(glance)
        fill(tone.middle, tone.deep, room)
        val planned = glance.planned?.takeIf { it >= glance.workouts }
        val count = if (planned != null) context.getString(R.string.recap_of, glance.workouts, planned) else context.resources.getQuantityString(R.plurals.phone_workouts, glance.workouts, glance.workouts)
        val title = "${context.getString(R.string.phone_week)}, $count"
        val facts = listOfNotNull(
            (glance.kilos.lastOrNull() ?: 0.0).inShownWeight().said(0) to Units.weight, "${glance.sets}" to context.resources.getQuantityString(R.plurals.phone_sets_word, glance.sets), "${glance.minutes}" to "min",
            ("${glance.streak}" to context.getString(R.string.phone_streak_word)).takeIf { (room.isLong || room.tall > 420f) && glance.streak > 0 }
        )
        when (room.shape) {
            Shape.Strip -> if (room.isLong) {
                say(context.getString(R.string.phone_week), room.left, 56f, 26f, room.wide * 0.24f, tone.pale)
                say(count, room.left, 106f, 56f, room.wide * 0.24f, isFigure = true)
                days(glance, tone, room.left + room.wide * 0.27f, room.wide - 34f, 76f, 58f)
            } else {
                say(title, room.middle, 34f, 25f, room.wide * 0.68f, centred = true)
                days(glance, tone, 26f, room.wide - 26f, 88f, 50f)
            }
            Shape.Wide -> {
                say(title, room.middle, 66f, 29f, room.wide * 0.66f, centred = true)
                days(glance, tone, 26f, room.wide - 26f, 145f, 66f)
                facts(facts, 26f, 246f, room, tone)
            }
            Shape.Block -> {
                val isBig = room.tall > 460f
                say(context.getString(R.string.phone_week), room.left, 56f, 27f, room.words, tone.pale)
                say(count, room.left, 108f, if (isBig) 76f else 62f, room.words, isFigure = true)
                if (room.wide < 420f) {
                    // Los siete en una fila serían puntos: cuatro y tres
                    val step = (room.wide - 52f) / 4
                    val top = if (isBig) 196f else 192f
                    for (row in 0..1) days(glance, tone, 26f + step / 2 * row, room.wide - 26f - step / 2 * row, top + row * (step + if (isBig) 26f else 14f), step * 0.82f, (row * 4) until minOf(7, 4 + row * 4), hasLetters = isBig)
                } else days(glance, tone, 30f, room.wide - 30f, if (isBig) 220f else 205f, 62f)
                if (isBig) facts(facts.take(3), 0f, room.tall - 84f, room, tone)
            }
        }
    }

    private fun DrawScope.facts(facts: List<Pair<String, String>>, side: Float, y: Float, room: Room, tone: Tone) {
        val from = maxOf(side, room.left)
        val step = (room.wide - from * 2) / facts.size
        facts.forEachIndexed { index, (figure, word) ->
            val x = from + step * (index + 0.5f)
            say(figure, x, y, 40f, step - 8f, isFigure = true, centred = true)
            say(word, x, y + 37f, 22f, step - 8f, tone.pale, centred = true)
        }
    }

    /** Los días de [which] en una fila de [from] a [to], con el centro en [y]. */
    private fun DrawScope.days(glance: PhoneGlance, tone: Tone, from: Float, to: Float, y: Float, most: Float, which: IntRange = 0..6, hasLetters: Boolean = true) {
        val count = which.last - which.first + 1
        val step = (to - from) / count
        val side = minOf(step * 0.84f, most)
        which.forEachIndexed { index, day ->
            val center = Offset(from + step * (index + 0.5f), y)
            medal(glance.days[day], day == glance.today, center, side)
            if (hasLetters) say(weekDayLetter(day), center.x, y + side / 2 + 19f, 21f, step, if (day == glance.today) colors.OnDark else tone.pale, centred = true)
        }
    }

    private fun DrawScope.medal(day: GlanceDay, isToday: Boolean, center: Offset, side: Float) {
        val routine = day.routine
        if (routine == null) drawCircle(colors.OnDark.copy(alpha = 0.12f), side / 2, center) else drawIntoCanvas { under ->
            under.saveLayer(Rect(center, side), Paint().apply { alpha = if (day.isDone || isToday) 1f else 0.42f })
            clipPath(Path().apply { addOval(Rect(center, side / 2)) }) {
                drawCircle(routine.colorIn(colors), side / 2, center)
                val main = routine.shape.focusFor(routine.kind)
                if (main.isEmpty()) icon(UiIcons.Barbell, colors.OnDark, Offset(center.x - side * 0.26f, center.y - side * 0.26f), side * 0.52f)
                else inset(center.x - side / 2, center.y - side / 2, size.width - center.x - side / 2, size.height - center.y - side / 2) {
                    val shown = bestSide(form, main)
                    drawBody(shown, shown.windowOn(main), posterColorsIn(colors, tokens.poster), fibers = false) { routine.shape.strength(it, tokens.poster.helper) }
                }
            }
            under.restore()
        }
        if (isToday) drawCircle(colors.OnDark, side / 2 + 3f, center, style = Stroke(4f))
    }

    /** Los kilos de la semana, frente a los de las anteriores. */
    fun kilos(glance: PhoneGlance, size: DpSize): ImageBitmap = figure(glance, size, R.string.phone_kilos, (glance.kilos.lastOrNull() ?: 0.0).inShownWeight().said(0), Units.weight, glance.kilosChange?.let { context.getString(R.string.phone_than_last_week, it.signed()) }) { tone, area ->
        val most = glance.kilos.maxOrNull()?.takeIf { it > 0 } ?: return@figure
        // Ocho barras en un rincón serían rayas
        val shown = glance.kilos.takeLast(if (area.width < 120f) 4 else glance.kilos.size)
        val step = area.width / shown.size
        shown.forEachIndexed { index, value ->
            val wide = minOf(step * 0.56f, 34f)
            val x = area.left + step * (index + 0.5f)
            val high = maxOf(wide, (area.height * value / most).toFloat())
            drawLine(if (index == shown.lastIndex) colors.OnDark else tone.pale.copy(alpha = 0.55f), Offset(x, area.bottom - wide / 2), Offset(x, area.bottom - high + wide / 2), wide, StrokeCap.Round)
        }
    }

    /** Cómo va la fuerza: cuánto ha cambiado y la curva. */
    fun strength(glance: PhoneGlance, size: DpSize): ImageBitmap = figure(
        glance, size, R.string.phone_strength, glance.strengthChange?.signed() ?: "—", null, context.getString(if (glance.strengthChange == null) R.string.phone_strength_empty else R.string.phone_strength_since)
    ) { tone, area ->
        val values = glance.strength.takeIf { it.size > 1 } ?: return@figure
        val low = values.min()
        val span = (values.max() - low).takeIf { it > 0 } ?: 1.0
        val points = values.mapIndexed { index, value -> Offset(area.left + area.width * index / values.lastIndex, area.bottom - area.height * (0.1f + 0.8f * ((value - low) / span).toFloat())) }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.zipWithNext { a, b -> val middle = (a.x + b.x) / 2; cubicTo(middle, a.y, middle, b.y, b.x, b.y) }
        }
        val under = Path().apply { addPath(line); lineTo(area.right, area.bottom); lineTo(area.left, area.bottom); close() }
        drawPath(under, Brush.verticalGradient(listOf(tone.pale.copy(alpha = 0.32f), tone.pale.copy(alpha = 0f)), points.minOf { it.y }, area.bottom))
        drawPath(line, colors.OnDark, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(tone.deep, 13f, points.last())
        drawCircle(colors.OnDark, 9f, points.last())
    }

    /** Una cifra con su dibujo: al lado en la fina, debajo en las demás. */
    private fun figure(glance: PhoneGlance, size: DpSize, label: Int, value: String, unit: String?, note: String?, chart: DrawScope.(Tone, Rect) -> Unit): ImageBitmap = widget(size) { room ->
        val tone = toneOf(glance)
        fill(tone.middle, tone.deep, room)
        val left = room.left
        fun number(x: Float, y: Float, most: Float, wide: Float, centred: Boolean = false) {
            val units = if (unit == null) 0f else endOf(unit, 0f, most * 0.4f, 80f) + 8f
            val long = endOf(value, 0f, most, wide - units, true)
            val from = if (centred) x - (long + units) / 2 else x
            val end = say(value, from, y, most, wide - units, isFigure = true)
            if (unit != null) say(unit, end + 8f, y + most * 0.24f, most * 0.4f, 80f, tone.pale)
        }
        when (room.shape) {
            Shape.Strip -> {
                // En lo más corto el rótulo pasa por encima del dibujo
                val isTight = room.isTight
                val words = if (room.isLong) room.wide * 0.42f else if (isTight) room.wide - left * 2 - 88f else room.words
                val hasNote = note != null && room.isLong
                say(context.getString(label), left, if (hasNote) 42f else 52f, 25f, if (isTight) room.wide - left * 2 else words, tone.pale)
                number(left, if (hasNote) 90f else 108f, if (hasNote) 56f else 64f, words)
                if (hasNote) say(note.orEmpty(), left, 138f, 22f, words, tone.pale)
                chart(tone, Rect(left + words + 22f, if (isTight) 78f else 42f, room.wide - if (isTight) 40f else 44f, 138f))
            }
            Shape.Wide -> {
                say(context.getString(label), room.middle, 56f, 28f, room.wide * 0.5f, tone.pale, centred = true)
                number(room.middle, 112f, 76f, room.wide * 0.6f, centred = true)
                if (note != null) say(note, room.middle, 166f, 23f, room.wide * 0.76f, tone.pale, centred = true)
                chart(tone, Rect(room.left, if (note != null) 200f else 180f, room.wide - room.left, 296f))
            }
            Shape.Block -> {
                say(context.getString(label), left, 56f, 27f, room.words, tone.pale)
                number(left, 112f, 74f, room.words)
                val hasNote = note != null && room.tall > 320f
                if (hasNote) say(note.orEmpty(), left, 168f, 23f, room.words, tone.pale)
                chart(tone, Rect(left, if (hasNote) 200f else 172f, room.wide - left, room.tall - 44f))
            }
        }
    }

    /** Las semanas seguidas. */
    fun streak(glance: PhoneGlance, size: DpSize): ImageBitmap = widget(size) { room ->
        val tone = toneOf(glance)
        fill(tone.middle, tone.deep, room)
        val left = room.left
        val said = context.resources.getQuantityString(if (room.isTight || room.shape == Shape.Block) R.plurals.phone_weeks else R.plurals.phone_weeks_in_row, glance.streak)
        val best = if (glance.bestStreak > 0) context.getString(R.string.phone_streak_best, glance.bestStreak) else null
        val flame = if (glance.streak > 0) colors.WarningText else tone.pale.copy(alpha = 0.4f)
        when (room.shape) {
            Shape.Strip -> {
                say(context.getString(R.string.phone_streak_title), left, 42f, 25f, room.words, tone.pale)
                say("${glance.streak}", left, 89f, 60f, room.words, isFigure = true)
                say(said, left, 137f, 24f, room.words)
                icon(UiIcons.Flame, flame, if (room.isTight) Offset(room.wide - 148f, 36f) else Offset(room.wide - 106f - 58f, 32f), if (room.isTight) 108f else 116f)
            }
            Shape.Wide -> {
                say(context.getString(R.string.phone_streak_title), left, 74f, 28f, room.words, tone.pale)
                say("${glance.streak}", left, 144f, 98f, room.words, isFigure = true)
                say(said, left, 214f, 27f, room.words)
                if (best != null) say(best, left, 254f, 23f, room.words, tone.pale)
                icon(UiIcons.Flame, flame, Offset(room.wide - (if (room.isLong) 198f else 176f), if (room.isLong) 74f else 84f), if (room.isLong) 184f else 158f)
            }
            Shape.Block -> {
                icon(UiIcons.Flame, flame.copy(alpha = flame.alpha * 0.9f), Offset(room.wide - 34f - room.wide * 0.44f, 88f), room.wide * 0.44f)
                say(context.getString(R.string.phone_streak_title), left, 56f, 27f, room.words, tone.pale)
                say("${glance.streak}", left, 136f, 104f, room.wide * 0.4f, isFigure = true)
                say(said, left, 212f, 26f, room.wide * 0.46f)
                weeks(glance.weeks, tone, Rect(left, room.tall - 74f, room.wide - left, room.tall - 44f))
            }
        }
    }

    /** Un punto por semana, las entrenadas encendidas. */
    private fun DrawScope.weeks(weeks: List<Boolean>, tone: Tone, area: Rect) {
        val shown = weeks.takeLast(8)
        if (shown.isEmpty()) return
        val step = area.width / shown.size
        shown.forEachIndexed { index, trained -> drawCircle(if (trained) colors.WarningText else tone.pale.copy(alpha = 0.24f), minOf(step * 0.3f, 13f), Offset(area.left + step * (index + 0.5f), area.center.y)) }
    }

    /** Lo trabajado esta semana, por los dos lados. */
    fun muscles(glance: PhoneGlance, size: DpSize): ImageBitmap = widget(size) { room ->
        val tone = toneOf(glance)
        fill(tone.middle, tone.deep, room)
        val left = room.left
        val sets = context.resources.getQuantityString(R.plurals.phone_sets_word, glance.sets)
        val most = glance.work.muscles.entries.sortedByDescending { it.value }.take(2).joinToString(", ") { it.key.label }
        when (room.shape) {
            Shape.Strip -> {
                val isTight = room.isTight
                say(context.getString(R.string.phone_this_week), left, 42f, 25f, if (isTight) 122f else 150f, tone.pale)
                say("${glance.sets}", left, 90f, 58f, 120f, isFigure = true)
                say(sets, left, 138f, 24f, 140f)
                if (room.isLong && most.isNotEmpty()) say(most, left + 150f, 90f, 24f, room.wide - left - 150f - 240f, tone.pale)
                bodies(glance.work, Rect(room.wide - if (isTight) 176f else 232f, if (isTight) 24f else 18f, room.wide - if (isTight) 24f else 34f, 282f))
            }
            Shape.Wide -> {
                say(context.getString(R.string.phone_this_week), left, 78f, 27f, 176f, tone.pale)
                say("${glance.sets}", left, 146f, 88f, 160f, isFigure = true)
                say(sets, left, 210f, 27f, 160f)
                if (room.isLong && most.isNotEmpty()) say(most, left, 250f, 23f, room.wide - left - 260f, tone.pale)
                bodies(glance.work, Rect(room.wide - 232f, 40f, room.wide - 34f, 294f))
            }
            Shape.Block -> {
                say(context.getString(R.string.phone_this_week), left, 56f, 27f, room.words * 0.6f, tone.pale)
                val end = say("${glance.sets}", left, 106f, 66f, room.words * 0.5f, isFigure = true)
                say(sets, end + 10f, 122f, 26f, room.words * 0.5f)
                bodies(glance.work, Rect(left, 142f, room.wide - left, room.tall - 26f))
            }
        }
    }

    /** El mes, con más color el día que más se movió. */
    fun month(glance: PhoneGlance, size: DpSize): ImageBitmap = widget(size) { room ->
        val tone = toneOf(glance)
        fill(tone.middle, tone.deep, room)
        val month = YearMonth.from(glance.date)
        val name = month.atDay(1).text("MMMM", locale).replaceFirstChar { it.uppercase() }
        val count = glance.heat.size
        val word = context.resources.getQuantityString(R.plurals.phone_workouts_word, count)
        val left = room.left
        val area = when (room.shape) {
            Shape.Strip -> {
                say(name, left, 42f, 25f, room.wide * 0.36f, tone.pale)
                say("$count", left, 90f, 58f, room.wide * 0.3f, isFigure = true)
                say(word, left, 138f, 24f, room.wide * 0.36f)
                Rect(room.wide - (if (room.isTight) 142f else minOf(room.wide * 0.46f, 330f)) - if (room.isTight) 28f else 40f, 26f, room.wide - if (room.isTight) 28f else 40f, 154f)
            }
            Shape.Wide -> if (room.isLong) {
                say(name, left, 92f, 28f, room.wide * 0.3f, tone.pale)
                say("$count", left, 158f, 90f, room.wide * 0.3f, isFigure = true)
                say(word, left, 222f, 27f, room.wide * 0.3f)
                Rect(room.wide * 0.4f, 36f, room.wide - 34f, 298f)
            } else {
                say("$name, $count", room.middle, 52f, 29f, room.wide * 0.6f, centred = true)
                Rect(34f, 82f, room.wide - 34f, 306f)
            }
            Shape.Block -> {
                val end = say(name, left, 58f, 44f, room.words * 0.68f, isFigure = true)
                val told = endOf("$count", 0f, 34f, room.wide - left - end, true)
                say("$count", room.wide - left - told, 58f, 34f, room.wide - left - end, tone.pale, isFigure = true)
                Rect(left - 8f, 96f, room.wide - left + 8f, room.tall - 40f)
            }
        }
        val before = month.atDay(1).dayOfWeek.value - 1
        val rows = ceil((before + month.lengthOfMonth()) / 7f).toInt()
        val wide = area.width / 7
        val tall = area.height / rows
        for (day in 1..month.lengthOfMonth()) {
            val date = month.atDay(day)
            val index = before + day - 1
            val cell = Size(wide - 5f, tall - 5f)
            val corner = Offset(area.left + wide * (index % 7) + 2.5f, area.top + tall * (index / 7) + 2.5f)
            val curve = CornerRadius(minOf(cell.width, cell.height) / 2)
            val heat = glance.heat[date]
            drawRoundRect(if (heat == null) colors.OnDark.copy(alpha = if (date > glance.date) 0.05f else 0.12f) else colors.OnDark.copy(alpha = 0.28f + 0.24f * (heat - 1).coerceIn(0, 3)), corner, cell, curve)
            if (date == glance.date) drawRoundRect(colors.OnDark, corner, cell, curve, Stroke(3f))
        }
    }

    /** La última marca que se superó. */
    fun record(glance: PhoneGlance, size: DpSize): ImageBitmap = widget(size) { room ->
        val made = glance.record
        val tone = made?.let { Tone(kindOf(listOf(it.work to 1)).colorIn(colors)) } ?: toneOf(glance)
        fill(tone.middle, tone.deep, room)
        val left = room.left
        val label = context.getString(R.string.phone_record)
        val isStrip = room.shape == Shape.Strip
        if (made == null) {
            say(label, left, if (isStrip) 60f else room.tall / 2 - 40f, 26f, room.words, tone.pale)
            say(context.getString(R.string.phone_record_empty), left, if (isStrip) 112f else room.tall / 2 + 6f, 30f, room.wide - left * 2)
            return@widget
        }
        val mark = made.mark
        val said = when {
            mark.weight > 0 -> "${mark.weight.inShownWeight().said(1)} ${Units.weight} × ${mark.reps}"
            mark.reps > 0 -> context.resources.getQuantityString(R.plurals.phone_reps, mark.reps, mark.reps)
            else -> "${mark.seconds ?: 0} s"
        }
        val big = if (isStrip) 52f else 64f
        body(made.work, kindOf(listOf(made.work to 1)), room, minOf(left + room.words, maxOf(endOf(said, left, big, room.words, true), endOf(made.exercise, left, 25f, room.words))))
        val top = when (room.shape) { Shape.Strip -> 42f; Shape.Wide -> 82f; Shape.Block -> 56f }
        say(label, left, top, if (isStrip) 25f else 27f, room.words, tone.pale)
        say(said, left, top + if (isStrip) 48f else 60f, big, room.words, isFigure = true)
        say(made.exercise, left, top + if (isStrip) 95f else 114f, if (isStrip) 24f else 27f, room.words)
        if (!isStrip) icon(UiIcons.Trophy, colors.WarningText, Offset(left, if (room.shape == Shape.Wide) 228f else room.tall - 92f), 46f)
    }

    /** Lo mismo que se ve, dicho. */
    fun said(piece: PhonePiece, glance: PhoneGlance): String {
        val value = when (piece) {
            PhonePiece.Week -> context.resources.getQuantityString(R.plurals.phone_workouts, glance.workouts, glance.workouts)
            PhonePiece.Kilos -> "${(glance.kilos.lastOrNull() ?: 0.0).inShownWeight().said(0)} ${Units.weight}"
            PhonePiece.Strength -> glance.strengthChange?.signed() ?: context.getString(R.string.phone_strength_empty)
            PhonePiece.Muscles -> context.resources.getQuantityString(R.plurals.phone_sets, glance.sets, glance.sets)
            PhonePiece.Month -> context.resources.getQuantityString(R.plurals.phone_workouts, glance.heat.size, glance.heat.size)
            PhonePiece.Streak -> context.resources.getQuantityString(R.plurals.phone_streak, glance.streak, glance.streak)
            PhonePiece.Record -> glance.record?.exercise ?: context.getString(R.string.phone_record_empty)
        }
        return "${context.getString(piece.title)}, $value"
    }

    private val locale: Locale get() = context.resources.configuration.locales[0]

    private fun Double.said(decimals: Int) = toLocalText(locale, decimals, grouping = true)

    private fun Double.signed() = "${if (this > 0) "+" else if (this < 0) "−" else ""}${abs(this).said(if (abs(this) < 10) 1 else 0)}".percent()

    private fun DrawScope.icon(icon: ImageVector, color: Color, at: Offset, side: Float) = drawIcon(icon, color, at, side)

    companion object {
        /** Los lienzos: el fino y el grande miden de alto lo mismo que en el reloj. */
        private const val StripTall = 180f
        private const val WideTall = 333f
        /** Las esquinas de un widget de dos filas, en dp: las que les pone Samsung a los suyos. */
        private const val Corner = 28f

        /** Desde qué proporción es ancho, y por debajo de qué alto, en dp, ocupa una fila. */
        private const val PillFrom = 1.28f
        private const val StripUnder = 124
        private const val MostPixels = 1600f

        /** Si el botón de empezar se dibuja: en la fina, tocar en cualquier sitio abre la rutina. */
        fun hasButton(size: DpSize): Boolean = !(size.width / size.height >= PillFrom && size.height < StripUnder.dp)

        /** Se puede empezar ya: es lo de hoy, o no hay plan. */
        fun startsHere(glance: PhoneGlance): Boolean = glance.next == null || glance.next.daysAhead == 0

        /** Lo que mete la curva a la altura [y] en una forma de [tall] de alto y esquinas de [round]. */
        internal fun curveAt(y: Float, tall: Float, round: Float): Float {
            val away = if (y < round) round - y else if (y > tall - round) y - (tall - round) else 0f
            return round - sqrt((round * round - away * away).coerceAtLeast(0f))
        }
    }
}
