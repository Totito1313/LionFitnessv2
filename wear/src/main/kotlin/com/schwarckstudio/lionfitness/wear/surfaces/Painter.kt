package com.schwarckstudio.lionfitness.wear.surfaces

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.ui.Anton
import com.schwarckstudio.lionfitness.wear.ui.Coal
import com.schwarckstudio.lionfitness.wear.ui.Gold
import com.schwarckstudio.lionfitness.wear.ui.Look
import com.schwarckstudio.lionfitness.wear.ui.Quicksand
import com.schwarckstudio.lionfitness.wear.ui.Weigh
import com.schwarckstudio.lionfitness.wear.ui.asWeight
import com.schwarckstudio.lionfitness.wear.ui.closeUp
import com.schwarckstudio.lionfitness.wear.ui.grouped
import com.schwarckstudio.lionfitness.wear.ui.standing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle as DayStyle
import java.util.Locale

/**
 * Dibuja los widgets con lo mismo que las pantallas: el cuerpo, los colores y las letras. Van como una imagen, que es la única manera de llevar allí las letras de la app; lo que dicen se
 * escribe aparte, para TalkBack. Un punto es un píxel, y se dibuja para 464 de ancho.
 */
class Painter(private val context: Context) {
    private val words = TextMeasurer(createFontFamilyResolver(context), Density(1f), LayoutDirection.Ltr)

    private fun paint(size: Size, draw: DrawScope.() -> Unit): Bitmap {
        val image = ImageBitmap(size.width.toInt(), size.height.toInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), size, draw)
        return image.asAndroidBitmap()
    }

    private fun DrawScope.say(text: String, x: Float, y: Float, size: Float, color: Color = Color.White, isFigure: Boolean = false, wide: Float = this.size.width - x, centred: Boolean = false): Size {
        val style = TextStyle(color, size.sp, if (isFigure) FontWeight.Normal else FontWeight.Bold, fontFamily = if (isFigure) Anton else Quicksand)
        val laid = words.measure(text, style, TextOverflow.Ellipsis, softWrap = false, maxLines = 1, constraints = Constraints(maxWidth = wide.toInt().coerceAtLeast(1)))
        drawText(laid, topLeft = Offset(if (centred) x - laid.size.width / 2f else x, y))
        return Size(laid.size.width.toFloat(), laid.size.height.toFloat())
    }

    /** El tamaño al que cabe un nombre a lo ancho. */
    private fun fitting(text: String, most: Float, wide: Float): Float {
        val natural = words.measure(text, TextStyle(fontSize = most.sp, fontFamily = Anton), softWrap = false, maxLines = 1).size.width
        return if (natural <= wide) most else (most * wide / natural).coerceAtLeast(most * 0.5f)
    }

    /** El cuerpo a la derecha, fundido hacia la izquierda para que lo escrito se lea. */
    private fun DrawScope.beside(glance: AtAGlance, look: Look, at: Offset, wide: Float) = drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(Offset.Zero, size), Paint())
        closeUp(glance.parts, glance.isWoman, glance.isBack, look, at, wide)
        drawRect(Brush.horizontalGradient(0.36f to Color.Transparent, 0.72f to Color.Black), blendMode = BlendMode.DstIn)
        canvas.restore()
    }

    /** Lo que toca, o por dónde va el entreno. */
    fun next(glance: AtAGlance?, size: Size): Bitmap = paint(size) {
        if (glance == null) return@paint nothing()
        val look = Look(Color(glance.color))
        val isSmall = size.height < size.width * 0.5f
        drawRect(Brush.linearGradient(listOf(look.accent, look.deep), Offset.Zero, Offset(size.width, size.height * 1.4f)))
        beside(glance, look, Offset(size.width * 0.8f, size.height * 0.5f), if (isSmall) size.height * 1.5f else size.height * 1.1f)
        val left = size.width * 0.08f
        val wide = size.width * 0.6f
        if (isSmall) {
            say(glance.label, left, size.height * 0.12f, 25f, look.pale, wide = wide)
            val big = fitting(glance.title, 58f, wide)
            say(glance.title, left, size.height * 0.5f - big * 0.72f, big, isFigure = true, wide = wide)
            say(glance.detail, left, size.height * 0.7f, 24f, wide = wide)
            return@paint
        }
        val top = (size.height - 288f) / 2
        say(glance.label, left, top + 26f, 27f, look.pale, wide = wide)
        val big = fitting(glance.title, 76f, wide)
        say(glance.title, left, top + 100f - big * 0.66f, big, isFigure = true, wide = wide)
        say(glance.detail, left, top + 146f, 26f, wide = wide)
        pill(context.getString(if (glance.isTraining) R.string.go_back_in else R.string.start), left, top + 198f, look)
    }

    private fun DrawScope.pill(text: String, x: Float, y: Float, look: Look) {
        val wide = words.measure(text, TextStyle(fontSize = 27f.sp, fontWeight = FontWeight.Bold, fontFamily = Quicksand)).size.width
        drawLine(Color.White, Offset(x + 31f, y + 31f), Offset(x + 31f + wide + 44f, y + 31f), 62f, StrokeCap.Round)
        drawPath(Path().apply { moveTo(x + 26f, y + 20f); lineTo(x + 45f, y + 31f); lineTo(x + 26f, y + 42f); close() }, look.accent)
        drawPath(Path().apply { moveTo(x + 26f, y + 20f); lineTo(x + 45f, y + 31f); lineTo(x + 26f, y + 42f); close() }, look.accent, style = Stroke(6f, join = StrokeJoin.Round))
        say(text, x + 60f, y + 13f, 27f, Coal)
    }

    /** La semana, con el cuerpo de cada día. */
    fun week(plan: WatchPlan?, size: Size): Bitmap = paint(size) {
        val week = plan?.week ?: return@paint nothing()
        val look = Look(Color(plan.today?.color ?: week.days.firstNotNullOfOrNull { it?.color } ?: 0xFF2468F2.toInt()))
        val isSmall = size.height < size.width * 0.5f
        drawRect(Brush.linearGradient(listOf(look.middle, look.deep), Offset.Zero, Offset(size.width, size.height)))
        val top = if (isSmall) 0f else (size.height - 288f) / 2
        val left = size.width * 0.07f
        val count = if (week.planned > 0) context.getString(R.string.your_week, week.done, week.planned) else context.getString(R.string.your_week_free)
        say(count, left, top + if (isSmall) 16f else 28f, if (isSmall) 25f else 29f, wide = size.width * 0.86f)
        val step = (size.width - left * 2) / 7
        val round = step * 0.86f
        val y = top + if (isSmall) 88f else 126f
        val today = LocalDate.now().dayOfWeek
        val isWoman = plan.routines.firstOrNull()?.isWoman == true
        DayOfWeek.entries.forEachIndexed { index, day ->
            val x = left + step * (index + 0.5f)
            val one = week.days.getOrNull(index)
            val isLit = one != null && (one.isDone || day == today)
            if (one == null) drawCircle(Color.White.copy(alpha = 0.12f), round / 2, Offset(x, y)) else {
                val tone = Look(Color(one.color))
                drawIntoCanvas { canvas ->
                    canvas.saveLayer(Rect(Offset.Zero, this.size), Paint().apply { alpha = if (isLit) 1f else 0.42f })
                    clipPath(Path().apply { addOval(Rect(Offset(x, y), round / 2)) }) {
                        drawCircle(tone.accent, round / 2, Offset(x, y))
                        closeUp(one.parts, isWoman, one.isBack, tone, Offset(x, y), round)
                    }
                    canvas.restore()
                }
            }
            if (day == today) drawCircle(Color.White, round / 2 + 4f, Offset(x, y), style = Stroke(4f))
            say(day.getDisplayName(DayStyle.NARROW, Locale.getDefault()), x, y + round / 2 + 6f, 21f, if (day == today) Color.White else look.pale, centred = true)
        }
        if (isSmall) return@paint
        val facts = listOf(grouped(week.kilos) to context.getString(Weigh.word), "${week.sets}" to context.resources.getQuantityString(R.plurals.sets_word, week.sets), "${week.minutes}" to context.getString(R.string.minutes_word))
        facts.forEachIndexed { index, (figure, word) ->
            val x = size.width * (0.2f + index * 0.3f)
            say(figure, x, top + 186f, 40f, isFigure = true, centred = true, wide = size.width * 0.3f)
            say(word, x, top + 240f, 21f, look.pale, centred = true, wide = size.width * 0.3f)
        }
    }

    /** El fondo de los que hablan de la persona y no de una rutina, y su rótulo. [draw] recibe dónde empieza lo suyo. */
    private fun about(plan: WatchPlan?, size: Size, label: Int, color: Int? = null, draw: DrawScope.(look: Look, isSmall: Boolean, left: Float, top: Float) -> Unit): Bitmap = paint(size) {
        if (plan == null || plan.routines.isEmpty()) return@paint nothing()
        val look = Look(Color(color ?: (plan.today ?: plan.routines.first()).color))
        val isSmall = size.height < size.width * 0.5f
        drawRect(Brush.linearGradient(listOf(look.middle, look.deep), Offset.Zero, Offset(size.width, size.height)))
        val top = if (isSmall) 0f else (size.height - 288f) / 2
        val left = size.width * 0.08f
        say(context.getString(label), left, top + if (isSmall) 20f else 26f, if (isSmall) 25f else 28f, look.pale, wide = size.width * 0.6f)
        draw(look, isSmall, left, top)
    }

    /** Lo trabajado esta semana, de frente y de espaldas. */
    fun body(plan: WatchPlan?, size: Size): Bitmap = about(plan, size, R.string.this_week) { look, isSmall, left, top ->
        val stats = plan!!.stats
        val sets = plan.week?.sets ?: 0
        val isWoman = plan.routines.first().isWoman
        say("$sets", left, top + if (isSmall) 48f else 70f, if (isSmall) 56f else 86f, isFigure = true)
        say(context.resources.getQuantityString(R.plurals.sets_word, sets), left, top + if (isSmall) 120f else 190f, 25f)
        val tall = this.size.height * if (isSmall) 1.5f else 0.92f
        for ((x, isBack) in listOf(0.6f to false, 0.85f to true)) standing(stats.body, isWoman, isBack, look, this.size.width * x, this.size.height * if (isSmall) 0.1f else 0.04f, tall)
    }

    /** Los kilos de esta semana, contra los de las anteriores. */
    fun kilos(plan: WatchPlan?, size: Size): Bitmap = about(plan, size, if (Weigh.inPounds) R.string.pounds_moved else R.string.kilos_moved) { look, isSmall, left, top ->
        val weeks = plan!!.stats.kilos
        val now = grouped(weeks.lastOrNull() ?: 0.0)
        say(now, left, top + if (isSmall) 52f else 66f, fitting(now, if (isSmall) 62f else 78f, this.size.width * 0.44f), isFigure = true)
        val most = weeks.maxOrNull()?.takeIf { it > 0 } ?: return@about
        val area = if (isSmall) Rect(this.size.width * 0.54f, 34f, this.size.width * 0.93f, 138f) else Rect(left, top + 170f, this.size.width - left, top + 258f)
        val step = area.width / weeks.size
        weeks.forEachIndexed { index, kilos ->
            val x = area.left + step * (index + 0.5f)
            val wide = step * 0.56f
            val high = maxOf(wide, (area.height * kilos / most).toFloat())
            drawLine(if (index == weeks.lastIndex) Color.White else look.pale.copy(alpha = 0.55f), Offset(x, area.bottom - wide / 2), Offset(x, area.bottom - high + wide / 2), wide, StrokeCap.Round)
        }
    }

    /** Las semanas seguidas entrenando. */
    fun streak(plan: WatchPlan?, size: Size): Bitmap = about(plan, size, R.string.streak) { look, isSmall, left, top ->
        val weeks = plan!!.stats.streak
        say("$weeks", left, top + if (isSmall) 44f else 62f, if (isSmall) 66f else 108f, isFigure = true)
        say(context.resources.getQuantityString(R.plurals.weeks_in_row, weeks), left, top + if (isSmall) 122f else 208f, 25f, wide = this.size.width * 0.62f)
        val big = if (isSmall) 124f else 200f
        icon(UiIcons.Flame, Offset(this.size.width * 0.76f - big / 2, (this.size.height - big) / 2), big, if (weeks > 0) Gold else look.muscle)
    }

    /** La última marca superada. */
    fun record(plan: WatchPlan?, size: Size): Bitmap = about(plan, size, R.string.last_record, plan?.stats?.record?.color?.takeIf { it != 0 }) { look, isSmall, left, top ->
        val made = plan!!.stats.record
        if (made == null) {
            say(context.getString(R.string.no_record), left, top + if (isSmall) 74f else 120f, 30f, wide = this.size.width * 0.84f)
            return@about
        }
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(Offset.Zero, this.size), Paint())
            closeUp(made.parts, plan.routines.first().isWoman, made.isBack, look, Offset(this.size.width * 0.82f, this.size.height * 0.5f), this.size.height * if (isSmall) 1.4f else 1f)
            drawRect(Brush.horizontalGradient(0.42f to Color.Transparent, 0.76f to Color.Black), blendMode = BlendMode.DstIn)
            canvas.restore()
        }
        val wide = this.size.width * if (isSmall) 0.52f else 0.54f
        val mark = when {
            made.weight > 0 -> "${made.weight.asWeight()} ${context.getString(Weigh.unit)} × ${made.reps}"
            made.reps > 0 -> "${made.reps} ${context.getString(R.string.reps)}"
            else -> "${made.seconds ?: 0} ${context.getString(R.string.seconds_short)}"
        }
        val big = fitting(mark, if (isSmall) 54f else 66f, wide)
        say(mark, left, top + (if (isSmall) 84f else 116f) - big * 0.72f, big, isFigure = true, wide = wide)
        say(made.exercise, left, top + if (isSmall) 120f else 172f, 25f, wide = wide)
        if (!isSmall) icon(UiIcons.Trophy, Offset(left, top + 214f), 44f, Gold)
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
    private fun DrawScope.nothing() {
        val look = Look(Color(0xFF2468F2))
        drawRect(Brush.linearGradient(listOf(look.accent, look.deep), Offset.Zero, Offset(size.width, size.height * 1.4f)))
        say("LionFitness", size.width / 2, size.height / 2 - 62f, 46f, isFigure = true, centred = true)
        say(context.getString(R.string.widget_empty), size.width / 2, size.height / 2 + 10f, 24f, look.pale, centred = true, wide = size.width * 0.86f)
    }

    /** La rutina en un círculo, para las complicaciones con imagen. */
    fun medal(glance: AtAGlance, wide: Int): Bitmap = paint(Size(wide.toFloat(), wide.toFloat())) {
        val look = Look(Color(glance.color))
        clipPath(Path().apply { addOval(Rect(Offset.Zero, size)) }) {
            drawRect(look.accent)
            closeUp(glance.parts, glance.isWoman, glance.isBack, look, center, size.width)
        }
    }

    /** El cuerpo de lo que toca, a la derecha y sobre nada: es el fondo de la carátula «Cuerpo». Se apaga por donde va la hora y por abajo. */
    fun face(glance: AtAGlance): Bitmap = paint(Size(450f, 450f)) {
        val look = Look(Color(glance.color))
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(Offset.Zero, size), Paint())
            closeUp(glance.parts, glance.isWoman, glance.isBack, look, Offset(328f, 208f), 372f, look.shade(0.44f), look.shade(0.3f), least = 330f)
            drawRect(Brush.horizontalGradient(0.3f to Color.Transparent, 0.52f to Color.Black), blendMode = BlendMode.DstIn)
            drawRect(Brush.verticalGradient(0.66f to Color.Black, 0.86f to Color.Transparent), blendMode = BlendMode.DstIn)
            canvas.restore()
        }
    }

    companion object {
        val Small = Size(448f, 168f)
        val Large = Size(464f, 288f)
    }
}
