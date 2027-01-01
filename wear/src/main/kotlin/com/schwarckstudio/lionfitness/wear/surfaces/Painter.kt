package com.schwarckstudio.lionfitness.wear.surfaces

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchWeek
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.ui.Anton
import com.schwarckstudio.lionfitness.wear.ui.Coal
import com.schwarckstudio.lionfitness.wear.ui.Gold
import com.schwarckstudio.lionfitness.wear.ui.Look
import com.schwarckstudio.lionfitness.wear.ui.Night
import com.schwarckstudio.lionfitness.wear.ui.Quicksand
import com.schwarckstudio.lionfitness.wear.ui.StrongVeil
import com.schwarckstudio.lionfitness.wear.ui.Weigh
import com.schwarckstudio.lionfitness.wear.ui.asWeight
import com.schwarckstudio.lionfitness.wear.ui.closeUp
import com.schwarckstudio.lionfitness.wear.ui.figured
import com.schwarckstudio.lionfitness.wear.ui.grouped
import com.schwarckstudio.lionfitness.wear.ui.heavy
import com.schwarckstudio.lionfitness.wear.ui.seenFromBehind
import com.schwarckstudio.lionfitness.wear.ui.standing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle as DayStyle
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dibuja los widgets con lo mismo que las pantallas: el cuerpo, los colores y las letras. Van como una imagen, que es la única manera de llevar allí las letras de la app; lo que dicen se
 * escribe aparte, para TalkBack.
 *
 * El reloj los mete en una píldora: las dos puntas son medio círculo, y lo que se escriba en una esquina se pierde. Todo se coloca en un lienzo de [Wide] de ancho y se pinta al tamaño que pida.
 */
class Painter(private val context: Context) {
    private val words = TextMeasurer(createFontFamilyResolver(context), Density(1f), LayoutDirection.Ltr)

    /** Dónde cayó cada texto del último widget, en el lienzo de [Wide]: para comprobar que ninguno se sale de la píldora. */
    internal val written = mutableListOf<Rect>()

    /** Los que no cupieron enteros. */
    internal val cut = mutableListOf<String>()

    /** El sitio que hay: siempre [Wide] de ancho; de alto, lo que toque. [top]: donde empieza lo escrito, centrado. */
    private class Room(val tall: Float) {
        val isSmall = tall < Wide * 0.5f
        val top = (tall - if (isSmall) 180f else 333f) / 2
        /** Lo más a la izquierda que se puede escribir de arriba abajo sin tocar la curva. */
        val left = if (isSmall) 44f else 58f
        val all = Rect(0f, 0f, Wide, tall)
    }

    private fun widget(size: Size, draw: DrawScope.(Room) -> Unit): Bitmap = paint(size) {
        written.clear()
        cut.clear()
        val grown = size.width / Wide
        withTransform({ scale(grown, grown, Offset.Zero) }) { draw(Room(size.height / grown)) }
    }

    private fun paint(size: Size, draw: DrawScope.() -> Unit): Bitmap {
        val image = ImageBitmap(size.width.toInt(), size.height.toInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), size, draw)
        return image.asAndroidBitmap()
    }

    private fun DrawScope.say(text: String, x: Float, y: Float, size: Float, color: Color = Color.White, isFigure: Boolean = false, wide: Float = Wide - x, centred: Boolean = false): Size {
        val style = TextStyle(color, size.sp, if (isFigure) FontWeight.Normal else FontWeight.Bold, fontFamily = if (isFigure) Anton else Quicksand)
        val laid = words.measure(text, style, TextOverflow.Ellipsis, softWrap = false, maxLines = 1, constraints = Constraints(maxWidth = wide.toInt().coerceAtLeast(1)))
        val at = Offset(if (centred) x - laid.size.width / 2f else x, y)
        drawText(laid, topLeft = at)
        if (laid.isLineEllipsized(0)) cut += text
        written += Rect(at, Size(laid.size.width.toFloat(), laid.size.height.toFloat()))
        return Size(laid.size.width.toFloat(), laid.size.height.toFloat())
    }

    /** El tamaño al que cabe un nombre a lo ancho. */
    private fun fitting(text: String, most: Float, wide: Float, isFigure: Boolean = true, least: Float = 0.5f): Float {
        val style = TextStyle(fontSize = most.sp, fontWeight = if (isFigure) FontWeight.Normal else FontWeight.Bold, fontFamily = if (isFigure) Anton else Quicksand)
        val natural = words.measure(text, style, softWrap = false, maxLines = 1).size.width
        return if (natural <= wide) most else (most * wide / natural).coerceAtLeast(most * least)
    }

    /** Hasta dónde llega un texto que empieza en [x]. */
    private fun endOf(text: String, x: Float, size: Float, isFigure: Boolean = false): Float =
        x + words.measure(text, TextStyle(fontSize = size.sp, fontWeight = if (isFigure) FontWeight.Normal else FontWeight.Bold, fontFamily = if (isFigure) Anton else Quicksand), softWrap = false, maxLines = 1).size.width

    /** El cuerpo a la derecha. Se funde donde acaba lo escrito, en [clear]: un músculo encendido es blanco, y las letras también. */
    private fun DrawScope.beside(parts: Map<String, Float>, isWoman: Boolean, isBack: Boolean, look: Look, room: Room, clear: Float) = drawIntoCanvas { canvas ->
        canvas.saveLayer(room.all, Paint())
        closeUp(parts, isWoman, isBack, look, Offset(Wide * 0.8f, room.tall * 0.5f), if (room.isSmall) 240f else 310f)
        drawRect(Brush.horizontalGradient(0f to Color.Transparent, 1f to Color.Black, startX = clear - 14f, endX = clear + 76f), Offset.Zero, room.all.size, blendMode = BlendMode.DstIn)
        canvas.restore()
    }

    private fun DrawScope.fill(from: Color, to: Color, room: Room) = drawRect(Brush.linearGradient(listOf(from, to), Offset.Zero, Offset(Wide, room.tall)), Offset.Zero, room.all.size)

    /** Lo que toca, o por dónde va el entreno. */
    fun next(glance: AtAGlance?, size: Size): Bitmap = widget(size) { room ->
        if (glance == null) return@widget nothing(room)
        val look = Look(Color(glance.color))
        fill(look.accent, look.deep, room)
        val left = room.left
        val wide = Wide * 0.54f
        val big = fitting(glance.title, if (room.isSmall) 56f else 76f, wide)
        val note = fitting(glance.detail, if (room.isSmall) 24f else 27f, wide, false, 0.75f)
        beside(glance.parts, glance.isWoman, glance.isBack, look, room, minOf(left + wide, maxOf(endOf(glance.title, left, big, true), endOf(glance.detail, left, note))))
        if (room.isSmall) {
            say(glance.label, left, room.top + 26f, fitting(glance.label, 25f, LabelWide, false, 0.8f), look.pale, wide = LabelWide)
            say(glance.title, left, room.top + 88f - big * 0.72f, big, isFigure = true, wide = wide)
            say(glance.detail, left, room.top + 122f, note, wide = wide)
            return@widget
        }
        say(glance.label, left, room.top + 54f, fitting(glance.label, 28f, LabelWide, false, 0.75f), look.pale, wide = LabelWide)
        say(glance.title, left, room.top + 129f - big * 0.72f, big, isFigure = true, wide = wide)
        say(glance.detail, left, room.top + 176f, note, wide = wide)
        pill(context.getString(if (glance.isTraining) R.string.go_back_in else R.string.start), left, room.top + 226f, look)
    }

    private fun DrawScope.pill(text: String, x: Float, y: Float, look: Look) {
        val wide = words.measure(text, TextStyle(fontSize = 27f.sp, fontWeight = FontWeight.Bold, fontFamily = Quicksand)).size.width
        drawLine(Color.White, Offset(x + 31f, y + 31f), Offset(x + 31f + wide + 44f, y + 31f), 62f, StrokeCap.Round)
        drawPath(Path().apply { moveTo(x + 26f, y + 20f); lineTo(x + 45f, y + 31f); lineTo(x + 26f, y + 42f); close() }, look.accent)
        drawPath(Path().apply { moveTo(x + 26f, y + 20f); lineTo(x + 45f, y + 31f); lineTo(x + 26f, y + 42f); close() }, look.accent, style = Stroke(6f, join = StrokeJoin.Round))
        say(text, x + 60f, y + 13f, 27f, Coal)
    }

    /** La semana, con el cuerpo de cada día. */
    fun week(plan: WatchPlan?, size: Size): Bitmap = widget(size) { room ->
        val week = plan?.week ?: return@widget nothing(room)
        val look = Look(Color(plan.today?.color ?: week.days.firstNotNullOfOrNull { it?.color } ?: 0xFF2468F2.toInt()))
        fill(look.middle, look.deep, room)
        val count = if (week.planned > 0) context.getString(R.string.your_week, week.done, week.planned) else context.getString(R.string.your_week_free)
        val title = if (room.isSmall) 25f else 29f
        say(count, Wide / 2, room.top + if (room.isSmall) 18f else 48f, fitting(count, title, 300f, false, 0.75f), centred = true, wide = 300f)
        val left = 30f
        val step = (Wide - left * 2) / 7
        val round = step * 0.84f
        val y = room.top + if (room.isSmall) 88f else 145f
        val today = LocalDate.now().dayOfWeek
        val isWoman = plan.routines.firstOrNull()?.isWoman == true
        DayOfWeek.entries.forEachIndexed { index, day ->
            val x = left + step * (index + 0.5f)
            val one = week.days.getOrNull(index)
            val isLit = one != null && (one.isDone || day == today)
            if (one == null) drawCircle(Color.White.copy(alpha = 0.12f), round / 2, Offset(x, y)) else {
                val tone = Look(Color(one.color))
                drawIntoCanvas { canvas ->
                    canvas.saveLayer(room.all, Paint().apply { alpha = if (isLit) 1f else 0.42f })
                    clipPath(Path().apply { addOval(Rect(Offset(x, y), round / 2)) }) {
                        drawCircle(tone.accent, round / 2, Offset(x, y))
                        closeUp(one.parts, isWoman, one.isBack, tone, Offset(x, y), round)
                    }
                    canvas.restore()
                }
            }
            if (day == today) drawCircle(Color.White, round / 2 + 3f, Offset(x, y), style = Stroke(4f))
            say(day.getDisplayName(DayStyle.NARROW, Locale.getDefault()), x, y + round / 2 + 5f, 21f, if (day == today) Color.White else look.pale, centred = true)
        }
        if (room.isSmall) return@widget
        val facts = listOf(grouped(week.kilos) to context.getString(Weigh.word), "${week.sets}" to context.resources.getQuantityString(R.plurals.sets_word, week.sets), "${week.minutes}" to context.getString(R.string.minutes_word))
        facts.forEachIndexed { index, (figure, word) ->
            val x = Wide * (0.24f + index * 0.26f)
            say(figure, x, room.top + 208f, fitting(figure, 40f, 112f), isFigure = true, centred = true, wide = 118f)
            say(word, x, room.top + 259f, 21f, look.pale, centred = true, wide = 110f)
        }
    }

    /** El fondo de los que hablan de la persona y no de una rutina, y su rótulo. */
    private fun about(plan: WatchPlan?, size: Size, label: Int, color: Int? = null, centred: Boolean = false, draw: DrawScope.(look: Look, room: Room) -> Unit): Bitmap = widget(size) { room ->
        if (plan == null || plan.routines.isEmpty()) return@widget nothing(room)
        val look = Look(Color(color ?: (plan.today ?: plan.routines.first()).color))
        fill(look.middle, look.deep, room)
        val text = context.getString(label)
        val most = if (centred) 250f else 176f
        say(text, if (centred) Wide / 2 else room.left, room.top + if (room.isSmall) 26f else if (centred) 38f else 60f, fitting(text, if (room.isSmall) 25f else 27f, most, false, 0.75f), look.pale, wide = most, centred = centred)
        draw(look, room)
    }

    /** Lo trabajado esta semana, de frente y de espaldas. */
    fun body(plan: WatchPlan?, size: Size): Bitmap = about(plan, size, R.string.this_week) { look, room ->
        val stats = plan!!.stats
        val sets = plan.week?.sets ?: 0
        val isWoman = plan.routines.first().isWoman
        say("$sets", room.left, room.top + if (room.isSmall) 50f else 94f, if (room.isSmall) 54f else 88f, isFigure = true)
        say(context.resources.getQuantityString(R.plurals.sets_word, sets), room.left, room.top + if (room.isSmall) 121f else 214f, if (room.isSmall) 24f else 27f)
        val tall = if (room.isSmall) 250f else 252f
        val y = if (room.isSmall) room.top + 16f else (room.tall - tall) / 2
        for ((x, isBack) in listOf(0.61f to false, 0.82f to true)) standing(stats.body, isWoman, isBack, look, Wide * x, y, tall)
    }

    /** Los kilos de esta semana, contra los de las anteriores. */
    fun kilos(plan: WatchPlan?, size: Size): Bitmap = about(plan, size, if (Weigh.inPounds) R.string.pounds_moved else R.string.kilos_moved, centred = size.height > size.width * 0.5f) { look, room ->
        val weeks = plan!!.stats.kilos
        val now = grouped(weeks.lastOrNull() ?: 0.0)
        if (room.isSmall) say(now, room.left, room.top + 58f, fitting(now, 64f, Wide * 0.4f), isFigure = true)
        else say(now, Wide / 2, room.top + 68f, fitting(now, 80f, 250f), isFigure = true, centred = true, wide = 260f)
        val most = weeks.maxOrNull()?.takeIf { it > 0 } ?: return@about
        val area = if (room.isSmall) Rect(Wide * 0.54f, room.top + 42f, Wide - 40f, room.top + 138f) else Rect(82f, room.top + 188f, Wide - 82f, room.top + 286f)
        val step = area.width / weeks.size
        weeks.forEachIndexed { index, kilos ->
            val x = area.left + step * (index + 0.5f)
            val wide = step * 0.56f
            val high = maxOf(wide, (area.height * kilos / most).toFloat())
            drawLine(if (index == weeks.lastIndex) Color.White else look.pale.copy(alpha = 0.55f), Offset(x, area.bottom - wide / 2), Offset(x, area.bottom - high + wide / 2), wide, StrokeCap.Round)
        }
    }

    /** Las semanas seguidas entrenando. */
    fun streak(plan: WatchPlan?, size: Size): Bitmap = about(plan, size, R.string.streak) { look, room ->
        val weeks = plan!!.stats.streak
        val said = context.resources.getQuantityString(R.plurals.weeks_in_row, weeks)
        val wide = Wide * 0.5f
        say("$weeks", room.left, room.top + if (room.isSmall) 45f else 86f, if (room.isSmall) 60f else 100f, isFigure = true)
        say(said, room.left, room.top + if (room.isSmall) 121f else 220f, fitting(said, if (room.isSmall) 24f else 27f, wide, false, 0.7f), wide = wide)
        val big = if (room.isSmall) 122f else 184f
        icon(UiIcons.Flame, Offset(Wide * 0.77f - big / 2, (room.tall - big) / 2), big, if (weeks > 0) Gold else look.muscle)
    }

    /** La última marca superada. */
    fun record(plan: WatchPlan?, size: Size): Bitmap = about(plan, size, R.string.last_record, plan?.stats?.record?.color?.takeIf { it != 0 }) { look, room ->
        val made = plan!!.stats.record
        if (made == null) {
            say(context.getString(R.string.no_record), room.left, room.top + if (room.isSmall) 74f else 140f, fitting(context.getString(R.string.no_record), 30f, Wide - room.left * 2, false, 0.7f), wide = Wide - room.left * 2)
            return@about
        }
        val wide = Wide * 0.5f
        val mark = when {
            made.weight > 0 -> "${made.weight.asWeight()} ${context.getString(Weigh.unit)} × ${made.reps}"
            made.reps > 0 -> "${made.reps} ${context.getString(R.string.reps)}"
            else -> "${made.seconds ?: 0} ${context.getString(R.string.seconds_short)}"
        }
        val big = fitting(mark, if (room.isSmall) 52f else 66f, wide)
        val note = fitting(made.exercise, if (room.isSmall) 24f else 27f, wide, false, 0.75f)
        beside(made.parts, plan.routines.first().isWoman, made.isBack, look, room, minOf(room.left + wide, maxOf(endOf(mark, room.left, big, true), endOf(made.exercise, room.left, note))))
        say(mark, room.left, room.top + (if (room.isSmall) 88f else 142f) - big * 0.72f, big, isFigure = true, wide = wide)
        say(made.exercise, room.left, room.top + if (room.isSmall) 122f else 184f, note, wide = wide)
        if (!room.isSmall) icon(UiIcons.Trophy, Offset(room.left, room.top + 226f), 46f, Gold)
    }

    /** Un icono de la app, trazo a trazo: fuera de una pantalla no hay quien lo pinte. */
    private fun DrawScope.icon(vector: ImageVector, at: Offset, wide: Float, color: Color) = withTransform({ translate(at.x, at.y); scale(wide / vector.viewportWidth, wide / vector.viewportHeight, Offset.Zero) }) {
        fun draw(node: VectorNode) {
            when (node) {
                is VectorGroup -> node.forEach(::draw)
                is VectorPath -> {
                    val path = node.pathData.toPath().apply { fillType = node.pathFillType }
                    if (node.fill != null) drawPath(path, color)
                    if (node.stroke != null) drawPath(path, color, style = Stroke(node.strokeLineWidth, cap = node.strokeLineCap, join = node.strokeLineJoin))
                }
            }
        }
        draw(vector.root)
    }

    /** Sin rutinas todavía. */
    private fun DrawScope.nothing(room: Room) {
        val look = Look(Color(0xFF2468F2))
        fill(look.accent, look.deep, room)
        val said = context.getString(R.string.widget_empty)
        say("LionFitness", Wide / 2, room.tall / 2 - 62f, 46f, isFigure = true, centred = true)
        say(said, Wide / 2, room.tall / 2 + 10f, fitting(said, 24f, 370f, false, 0.7f), look.pale, centred = true, wide = 370f)
    }

    // Las burbujas de la carátula. Son imágenes, y no textos con un icono, para que se vean igual en cualquiera: también en las de Samsung

    /** Un círculo de 200 de lado, pintado a [BubbleWide]. */
    private fun bubble(look: Look, draw: DrawScope.() -> Unit): Bitmap = paint(Size(BubbleWide, BubbleWide)) {
        withTransform({ scale(BubbleWide / 200f, BubbleWide / 200f, Offset.Zero) }) {
            val all = Rect(0f, 0f, 200f, 200f)
            clipPath(Path().apply { addOval(all) }) {
                drawRect(Brush.linearGradient(listOf(look.middle, look.deep), all.topLeft, all.bottomRight), all.topLeft, all.size)
                draw()
            }
        }
    }

    /** Un texto con el centro en [y], que se encoge antes de cortarse. */
    private fun DrawScope.centred(text: String, y: Float, size: Float, color: Color = Color.White, isFigure: Boolean = false, wide: Float = 150f, x: Float = 100f) {
        val style = TextStyle(color, fitting(text, size, wide, isFigure).sp, if (isFigure) FontWeight.Normal else FontWeight.Bold, fontFamily = if (isFigure) Anton else Quicksand)
        val laid = words.measure(text, style, softWrap = false, maxLines = 1)
        drawText(laid, topLeft = Offset(x - laid.size.width / 2f, y - laid.size.height / 2f))
    }

    /** Una rutina: el cuerpo, con lo que trabaja encendido. Entrenando, por qué serie se va. */
    fun medal(glance: AtAGlance): Bitmap = bubble(Look(Color(glance.color))) {
        val look = Look(Color(glance.color))
        drawRect(look.accent, Offset.Zero, Size(200f, 200f))
        // Un solo músculo de cerca no se reconoce: se deja ver el cuerpo de alrededor. Y con la serie debajo, sube para que no lo tape
        closeUp(glance.parts, glance.isWoman, glance.isBack, look, Offset(100f, if (glance.mark.isEmpty()) 100f else 78f), 200f, least = 215f)
        if (glance.mark.isEmpty()) return@bubble
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to look.shade(0.3f), startY = 84f, endY = 136f), Offset(0f, 84f), Size(200f, 116f))
        centred(glance.mark, 146f, 66f, isFigure = true, wide = 130f)
    }

    /** La semana: un trozo de anillo por entreno, los hechos encendidos. */
    fun weekBubble(plan: WatchPlan): Bitmap = bubble(lookOf(plan)) {
        val look = lookOf(plan)
        val week = plan.week
        val done = week?.done ?: 0
        val asked = maxOf(week?.planned ?: 0, done, 1)
        val gap = if (asked == 1) 0f else 15f
        val step = 360f / asked
        repeat(asked) { drawArc(if (it < done) look.pale else StrongVeil, -90f + step * it + gap / 2, step - gap, false, Offset(16f, 16f), Size(168f, 168f), style = Stroke(16f, cap = StrokeCap.Round)) }
        centred("$done/$asked", 92f, 68f, isFigure = true, wide = 116f)
        centred(context.getString(R.string.week_word), 141f, 25f, look.pale, wide = 104f)
    }

    /** Los kilos de esta semana y, debajo, los de las de antes. */
    fun kilosBubble(plan: WatchPlan): Bitmap = bubble(lookOf(plan)) {
        val look = lookOf(plan)
        val (figure, unit) = heavy(plan.stats.kilos.lastOrNull() ?: 0.0)
        centred(figure, 68f, 64f, isFigure = true, wide = 132f)
        bars(plan.stats.kilos.takeLast(6), Rect(46f, 112f, 154f, 156f), look)
        centred(context.getString(unit), 174f, 22f, look.pale, wide = 70f)
    }

    private fun DrawScope.bars(weeks: List<Double>, area: Rect, look: Look) {
        val most = weeks.maxOrNull()?.takeIf { it > 0 } ?: return
        val step = area.width / weeks.size
        weeks.forEachIndexed { index, kilos ->
            val x = area.left + step * (index + 0.5f)
            val wide = step * 0.58f
            val high = maxOf(wide, (area.height * kilos / most).toFloat())
            drawLine(if (index == weeks.lastIndex) Color.White else look.pale.copy(alpha = 0.55f), Offset(x, area.bottom - wide / 2), Offset(x, area.bottom - high + wide / 2), wide, StrokeCap.Round)
        }
    }

    /** Las semanas seguidas. */
    fun streakBubble(plan: WatchPlan): Bitmap = bubble(lookOf(plan)) {
        val weeks = plan.stats.streak
        icon(UiIcons.Flame, Offset(52f, 20f), 82f, if (weeks > 0) Gold else lookOf(plan).muscle)
        centred("$weeks", 142f, 66f, isFigure = true, wide = 120f)
    }

    /** La última marca superada. */
    fun recordBubble(plan: WatchPlan): Bitmap = bubble(lookOf(plan)) {
        val made = plan.stats.record
        icon(UiIcons.Trophy, Offset(61f, 20f), 64f, if (made != null) Gold else lookOf(plan).muscle)
        val (figure, word) = when {
            made == null -> "0" to ""
            made.weight > 0 -> made.weight.asWeight() to "${context.getString(Weigh.unit)} × ${made.reps}"
            made.reps > 0 -> "${made.reps}" to context.getString(R.string.reps)
            else -> "${made.seconds ?: 0}" to context.getString(R.string.seconds_short)
        }
        centred(figure, 114f, 56f, isFigure = true, wide = 140f)
        centred(word, 157f, 25f, lookOf(plan).pale, wide = 110f)
    }

    /** Los músculos de la semana, de frente y de espaldas. */
    fun musclesBubble(plan: WatchPlan): Bitmap = bubble(lookOf(plan)) {
        val isWoman = plan.routines.firstOrNull()?.isWoman == true
        for ((x, isBack) in listOf(68f to false, 132f to true)) standing(plan.stats.body, isWoman, isBack, Look(lookOf(plan).accent.vivid()), x, 26f, 168f)
    }

    /** El icono de un hueco del borde, que la carátula tiñe a su gusto. */
    fun glyph(vector: ImageVector): Bitmap = paint(Size(GlyphWide, GlyphWide)) {
        // Entero aunque sea más alto que ancho
        val grown = GlyphWide * 0.94f / maxOf(vector.viewportWidth, vector.viewportHeight)
        val wide = vector.viewportWidth * grown
        icon(vector, Offset((GlyphWide - wide) / 2, (GlyphWide - vector.viewportHeight * grown) / 2), wide, Color.White)
    }

    /** El mismo color con luz bastante para dibujar un cuerpo sobre negro: con un azul o un verde muy oscuros no se vería. */
    private fun Color.vivid(): Color = maxOf(red, green, blue).let { if (it >= Brightest || it == 0f) this else Color(red / it * Brightest, green / it * Brightest, blue / it * Brightest) }

    private fun lookOf(plan: WatchPlan) = Look(Color((plan.today ?: plan.routines.firstOrNull())?.color ?: 0xFF2468F2.toInt()))

    // Los dibujos de nuestras carátulas

    /** El cuerpo de «Cuerpo»: lo que toca, a la derecha y sobre nada. Se apaga por los cuatro lados: por ahí van la hora, los días, el borde y el botón. */
    fun face(glance: AtAGlance): Bitmap = paint(Size(450f, 450f)) {
        val look = Look(Color(glance.color).vivid())
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(Offset.Zero, size), Paint())
            closeUp(glance.parts, glance.isWoman, glance.isBack, look, Offset(304f, 236f), 330f, look.shade(0.44f), look.shade(0.3f), least = 330f)
            drawRect(Brush.horizontalGradient(0.44f to Color.Transparent, 0.58f to Color.Black, 0.79f to Color.Black, 0.88f to Color.Transparent), blendMode = BlendMode.DstIn)
            drawRect(Brush.verticalGradient(0.15f to Color.Transparent, 0.22f to Color.Black, 0.6f to Color.Black, 0.73f to Color.Transparent), blendMode = BlendMode.DstIn)
            canvas.restore()
        }
    }

    /** Los siete días por el borde de arriba de «Cuerpo»: llenos los hechos, con aro los que tocan y el de hoy, más claro. */
    fun days(week: WatchWeek, color: Int): Bitmap = paint(Size(450f, 450f)) { daysAround(week, Look(Color(color))) }

    private fun DrawScope.daysAround(week: WatchWeek, look: Look) = DayOfWeek.entries.forEachIndexed { index, day ->
        val angle = Math.toRadians(-45.0 + index * 15.0)
        val at = Offset(225f + 200f * sin(angle).toFloat(), 225f - 200f * cos(angle).toFloat())
        val isToday = day == LocalDate.now().dayOfWeek
        val one = week.days.getOrNull(index)
        val isDone = one?.isDone == true
        if (isDone) drawCircle(Color.White, 17f, at)
        if (isToday || !isDone) drawCircle(if (isToday) look.pale else Color.White.copy(alpha = if (one != null) 0.6f else 0.22f), if (isDone) 20f else 16f, at, style = Stroke(if (isToday) 4f else 2.5f))
        centred(day.getDisplayName(DayStyle.NARROW, Locale.getDefault()), at.y, 19f, if (isDone) Coal else if (isToday) look.pale else Color.White.copy(alpha = if (one != null) 1f else 0.6f), wide = 30f, x = at.x)
    }

    /** El cuerpo entero de «Silueta», con la semana encendida: cuanto más se trabajó, más blanco. Del lado que más enseñe. */
    fun figure(plan: WatchPlan?): Bitmap = paint(Size(FigureWide * 2, FigureTall * 2)) {
        withTransform({ scale(2f, 2f, Offset.Zero) }) {
            val look = if (plan == null) Look(Color(0xFF2468F2)) else Look(lookOf(plan).accent.vivid())
            val parts = plan?.stats?.body.orEmpty()
            val isWoman = plan?.routines?.firstOrNull()?.isWoman == true
            // La luz de detrás, alta y estrecha: redonda se cortaría contra los lados
            withTransform({ scale(1f, FigureTall / FigureWide, Offset.Zero) }) {
                drawCircle(Brush.radialGradient(listOf(look.shade(0.4f), look.shade(0.4f).copy(alpha = 0f)), Offset(FigureWide / 2, FigureWide / 2), FigureWide / 2), FigureWide / 2, Offset(FigureWide / 2, FigureWide / 2))
            }
            standing(parts, isWoman, seenFromBehind(parts, isWoman), look, FigureWide / 2, 4f, FigureTall - 8f)
        }
    }

    /** El fondo de «Profundidad»: la luz del color de hoy, por detrás de la hora. */
    fun depth(glance: AtAGlance): Bitmap = paint(Size(450f, 450f)) {
        val look = Look(Color(glance.color).vivid())
        drawCircle(Brush.radialGradient(0f to look.accent, 0.5f to look.shade(0.52f), 1f to Night, center = Offset(225f, 160f), radius = 300f), 225f, Offset(225f, 225f))
    }

    /** Y el cuerpo, por delante de la hora: la cabeza la tapa. */
    fun depthBody(glance: AtAGlance): Bitmap = paint(Size(450f, 450f)) {
        val look = Look(Color(glance.color).vivid())
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(Offset.Zero, size), Paint())
            figured(glance.parts, glance.isWoman, glance.isBack, 225f, 104f, 334f, look.shade(0.46f), look.shade(0.32f), Color.White)
            drawRect(Brush.verticalGradient(0.72f to Color.Black, 0.92f to Color.Transparent), blendMode = BlendMode.DstIn)
            canvas.restore()
        }
    }

    /** Lo que se ve por dentro de los números de «Hierro»: claro entero, para que se lean, con el cuerpo dibujado encima. */
    fun iron(glance: AtAGlance): Bitmap = paint(Size(450f, 450f)) {
        val look = Look(Color(glance.color))
        val skin = lerp(Color.White, look.accent, 0.62f)
        drawRect(skin)
        figured(glance.parts, glance.isWoman, glance.isBack, 225f, -40f, 480f, lerp(Color.White, look.accent, 0.7f), lerp(Color.White, look.accent, 0.92f), Color.White)
    }

    /** El mes de «Mes»: un cuadro por día, más claro cuanto más se movió, y el de hoy con aro. Encima, cuántos entrenos van. */
    fun month(plan: WatchPlan?): Bitmap = paint(Size(MonthWide * 2, MonthTall * 2)) {
        withTransform({ scale(2f, 2f, Offset.Zero) }) {
            val look = if (plan == null) Look(Color(0xFF2468F2)) else lookOf(plan)
            val today = LocalDate.now()
            // De otro mes no se pinta nada: el teléfono aún no ha mandado el de ahora
            val heat = plan?.stats?.takeIf { it.heatMonth == today.year * 12 + today.monthValue }?.heat.orEmpty()
            val name = today.month.getDisplayName(DayStyle.FULL_STANDALONE, Locale.getDefault()).replaceFirstChar { it.titlecase(Locale.getDefault()) }
            val trained = heat.count { it > 0 }
            centred("$name, ${context.resources.getQuantityString(R.plurals.workouts, trained, trained)}", 13f, 22f, look.pale, wide = MonthWide - 20f, x = MonthWide / 2)
            val first = today.withDayOfMonth(1).dayOfWeek.value - 1
            val step = MonthWide / 7
            val rows = (first + today.lengthOfMonth() + 6) / 7
            val tall = (MonthTall - 36f) / rows
            for (day in 1..today.lengthOfMonth()) {
                val at = first + day - 1
                val cell = Rect(Offset(at % 7 * step + 3f, 36f + at / 7 * tall + 2.5f), Size(step - 6f, tall - 5f))
                val level = heat.getOrElse(day - 1) { 0 }
                val round = CornerRadius(12f)
                drawRoundRect(if (level > 0) look.pale.copy(alpha = 0.25f + 0.1875f * level) else Color.White.copy(alpha = if (day > today.dayOfMonth) 0.05f else 0.1f), cell.topLeft, cell.size, round)
                if (day != today.dayOfMonth) continue
                drawRoundRect(Color.White, cell.topLeft, cell.size, round, style = Stroke(3.5f))
                centred("$day", cell.center.y, 19f, if (level > 2) Coal else Color.White, wide = step, x = cell.center.x)
            }
        }
    }

    /** Los siete días de «Semana»: una píldora por día, tan alta como sus kilos, con el cuerpo de lo que se hizo o de lo que toca. */
    fun pills(plan: WatchPlan?): Bitmap = paint(Size(PillsWide * 2, PillsTall * 2)) {
        withTransform({ scale(2f, 2f, Offset.Zero) }) {
            val look = if (plan == null) Look(Color(0xFF2468F2)) else lookOf(plan)
            val isWoman = plan?.routines?.firstOrNull()?.isWoman == true
            val days = plan?.week?.days ?: List(7) { null }
            val most = days.maxOf { it?.kilos ?: 0.0 }.coerceAtLeast(1.0)
            val step = PillsWide / 7
            val wide = step * 0.9f
            val ground = PillsTall - 30f
            DayOfWeek.entries.forEachIndexed { index, day ->
                val one = days.getOrNull(index)
                val isToday = day == LocalDate.now().dayOfWeek
                val tall = if (one == null) wide else ground * (0.62f + 0.38f * (one.kilos / most).toFloat())
                val pill = Rect(Offset(step * (index + 0.5f) - wide / 2, ground - tall), Size(wide, tall))
                val tone = Look(Color(one?.color ?: 0xFF1B1D23.toInt()))
                drawIntoCanvas { canvas ->
                    canvas.saveLayer(pill, Paint().apply { alpha = if (one == null || one.isDone || isToday) 1f else 0.5f })
                    clipPath(Path().apply { addRoundRect(RoundRect(pill, CornerRadius(wide / 2))) }) {
                        drawRect(if (one == null) Color(0xFF1B1D23) else if (one.isDone) tone.accent else tone.shade(0.4f), pill.topLeft, pill.size)
                        if (one != null) closeUp(one.parts, isWoman, one.isBack, tone, Offset(pill.center.x, pill.center.y + 4f), wide * 1.7f, least = 190f)
                    }
                    canvas.restore()
                }
                if (isToday) drawRoundRect(Color.White, pill.topLeft, pill.size, CornerRadius(wide / 2), style = Stroke(3f))
                centred(day.getDisplayName(DayStyle.NARROW, Locale.getDefault()), ground + 17f, 19f, if (isToday) Color.White else look.pale, wide = step, x = step * (index + 0.5f))
            }
        }
    }

    /** Los kilos de cada semana, para la mitad de abajo de «Tablero». */
    fun board(plan: WatchPlan?): Bitmap = paint(Size(BoardWide * 2, BoardTall * 2)) {
        withTransform({ scale(2f, 2f, Offset.Zero) }) {
            val look = if (plan == null) Look(Color(0xFF2468F2)) else lookOf(plan)
            val weeks = plan?.stats?.kilos.orEmpty()
            val now = grouped(weeks.lastOrNull() ?: 0.0)
            say(context.getString(R.string.this_week), 0f, 0f, 21f, look.pale, wide = 150f)
            val wide = words.measure(now, TextStyle(fontSize = 21f.sp, fontWeight = FontWeight.Bold, fontFamily = Quicksand)).size.width + words.measure(" ${context.getString(Weigh.unit)}", TextStyle(fontSize = 21f.sp, fontWeight = FontWeight.Bold, fontFamily = Quicksand)).size.width
            say("$now ${context.getString(Weigh.unit)}", BoardWide - wide - 1f, 0f, 21f, wide = wide + 4f)
            repeat(3) { drawRect(Color.White.copy(alpha = 0.08f), Offset(0f, 32f + it * 19f), Size(BoardWide, 10f)) }
            bars(weeks, Rect(0f, 32f, BoardWide, BoardTall), look)
        }
    }

    companion object {
        /** El ancho del lienzo en el que se colocan las cosas: el del widget en un Watch9 de 44 mm. */
        const val Wide = 459f
        /** El rótulo cae sobre los hombros, que van apagados: puede ser más largo que lo demás. */
        private const val LabelWide = 306f
        /** Lo que miden en ese reloj. En los demás se pinta a lo que pidan. */
        val Small = Size(459f, 180f)
        val Large = Size(459f, 333f)
        /** Lo que miden las burbujas: más que ningún hueco, para que no salgan borrosas. */
        const val BubbleWide = 240f
        private const val GlyphWide = 48f
        private const val Brightest = 0.8f
        /** El hueco de abajo de «Tablero», en el lienzo de 450 de la carátula. */
        const val BoardWide = 258f
        const val BoardTall = 88f
        /** Y los de «Silueta», «Mes» y «Semana». */
        const val FigureWide = 184f
        const val FigureTall = 410f
        const val MonthWide = 318f
        const val MonthTall = 232f
        const val PillsWide = 350f
        const val PillsTall = 222f
    }
}
