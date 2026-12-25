package com.schwarckstudio.lionfitness.ui.components.phone

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.GlanceDay
import com.schwarckstudio.lionfitness.domain.logic.PhoneGlance
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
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
import com.schwarckstudio.lionfitness.ui.components.exercises.restingColorsIn
import com.schwarckstudio.lionfitness.ui.components.exercises.strength
import com.schwarckstudio.lionfitness.ui.components.exercises.windowOn
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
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

/**
 * Lo que se ve de la app sin abrirla: sus widgets y los accesos de su ícono. El teléfono lo enseña como una imagen, así que se pinta
 * aquí con las mismas piezas que dentro, pero sin tema ni pantalla a los que preguntar. [context] ya viene en el idioma de la app.
 */
class PhoneArt(private val context: Context, private val colors: LionColors, private val look: Appearance, private val tokens: DesignTokens, private val form: BodyForm) {
    private val screen = Density(context)
    private val measurer = TextMeasurer(createFontFamilyResolver(context), screen, LayoutDirection.Ltr)

    /** «Lo que toca»: el cartel de la rutina, con el botón de empezar si es hoy. Sin plan, un entreno libre. */
    fun next(glance: PhoneGlance, size: DpSize): ImageBitmap = picture(size) {
        val next = glance.next
        val routine = next?.what
        val isWide = size.width >= WideFrom
        rounded(CardCorner.toPx()) {
            val color = routine?.colorIn(colors) ?: colors.RoutineOther
            drawRect(color)
            body(routine, centerX = if (isWide) 0.8f else 0.9f)
            // En pequeño el nombre pasa por encima del cuerpo: sin esto, blanco sobre blanco
            if (!isWide) drawRect(Brush.horizontalGradient(0.3f to color, 1f to color.copy(alpha = 0.25f), endX = this.size.width))
            val left = Edge.toPx()
            val hasButton = next == null || next.daysAhead == 0
            val room = this.size.width * (if (isWide) 0.64f else 1f) - left * if (isWide) 1f else 2f
            val whenText = when {
                next == null -> context.getString(R.string.phone_no_plan)
                next.daysAhead == 0 -> context.getString(R.string.home_today)
                next.daysAhead == 1 -> context.getString(R.string.plans_tomorrow)
                else -> weekDayName((glance.today + next.daysAhead) % 7)
            }
            val kicker = fitted(listOfNotNull(whenText, routine?.minutes?.takeIf { it > 0 && isWide }?.let { "$it min" }).joinToString(" · "), text(14f), room)
            drawText(kicker, colors.OnDark, Offset(left, left))
            val below = left + kicker.size.height
            val bottom = if (hasButton) this.size.height - left - ButtonHeight.toPx() - Gap.toPx() else this.size.height - left
            val name = fitted(routine?.name ?: context.getString(R.string.train_empty_title), title(44f), room, bottom - below, lines = 2)
            drawText(name, colors.OnDark, Offset(left, below))
            if (hasButton) button(context.getString(R.string.quick_train), Offset(left, this.size.height - left - ButtonHeight.toPx()))
        }
    }

    /** «Tu semana»: los siete días, con lo hecho y lo que falta. Si hay alto, también cuántos van y la racha. */
    fun week(glance: PhoneGlance, size: DpSize): ImageBitmap = picture(size) {
        rounded(CardCorner.toPx()) {
            drawRect(colors.CardBackground)
            val left = Edge.toPx()
            val inside = this.size.width - left * 2
            val hasTitle = size.height >= TitleFrom
            val hasStreak = size.height >= StreakFrom && glance.streak > 0
            var top = left * if (hasTitle) 1f else 0.6f
            if (hasTitle) {
                val planned = glance.planned?.takeIf { it >= glance.workouts }
                val count = if (planned != null) context.getString(R.string.recap_of, glance.workouts, planned) else context.resources.getQuantityString(R.plurals.phone_workouts, glance.workouts, glance.workouts)
                val told = fitted(count, text(14f), inside / 2)
                val name = fitted(context.getString(R.string.phone_week), title(20f), inside / 2)
                drawText(name, colors.TextPrimary, Offset(left, top))
                drawText(told, colors.TextSecondary, Offset(left + inside - told.size.width, top + (name.size.height - told.size.height) / 2f))
                top += name.size.height + Gap.toPx()
            }
            var bottom = this.size.height - left * if (hasTitle) 1f else 0.6f
            if (hasStreak) {
                val streak = fitted(context.resources.getQuantityString(R.plurals.phone_streak, glance.streak, glance.streak), text(14f), inside - FlameSide.toPx() - Gap.toPx())
                val side = FlameSide.toPx()
                bottom -= maxOf(side, streak.size.height.toFloat())
                icon(UiIcons.Flame, colors.WarningText, Offset(left, bottom), side)
                drawText(streak, colors.TextPrimary, Offset(left + side + Gap.toPx() / 2, bottom + (side - streak.size.height) / 2))
                bottom -= Gap.toPx()
            }
            days(glance, Rect(left, top, left + inside, bottom))
        }
    }

    /** Los kilos de la semana, frente a los de las anteriores. */
    fun kilos(glance: PhoneGlance, size: DpSize): ImageBitmap = figure(
        size, R.string.phone_kilos, (glance.kilos.lastOrNull() ?: 0.0).inShownWeight().said(0), Units.weight, glance.kilosChange?.let { context.getString(R.string.phone_than_last_week, it.signed()) }, glance.kilosChange
    ) { area -> bars(glance.kilos, area) }

    /** Cómo va la fuerza: cuánto ha cambiado y la curva. */
    fun strength(glance: PhoneGlance, size: DpSize): ImageBitmap = figure(
        size, R.string.phone_strength, glance.strengthChange?.signed() ?: "—", null, context.getString(if (glance.strengthChange == null) R.string.phone_strength_empty else R.string.phone_strength_since), null
    ) { area -> curve(glance.strength, area) }

    /** Las semanas seguidas, con las últimas en puntos. */
    fun streak(glance: PhoneGlance, size: DpSize): ImageBitmap = figure(
        size, R.string.phone_streak_title, glance.streak.toString(), context.resources.getQuantityString(R.plurals.phone_weeks, glance.streak), if (glance.bestStreak > 0) context.getString(R.string.phone_streak_best, glance.bestStreak) else null, null
    ) { area -> weeks(glance.weeks, area) }

    /**
     * Una cifra con su dibujo. En pequeño el dibujo va debajo; en ancho, a la derecha; en grande, debajo y con todo el sitio. [change] pinta
     * la nota en verde si sube.
     */
    private fun figure(size: DpSize, @StringRes label: Int, value: String, unit: String?, note: String?, change: Double?, chart: DrawScope.(Rect) -> Unit): ImageBitmap = picture(size) {
        rounded(CardCorner.toPx()) {
            drawRect(colors.CardBackground)
            val left = Edge.toPx()
            val isWide = size.width >= WideFrom
            val isTall = size.height >= BigFrom
            val besides = isWide && !isTall
            val room = if (besides) this.size.width * 0.5f - left else this.size.width - left * 2
            var top = left
            val name = fitted(context.getString(label), text(13f), room)
            drawText(name, colors.TextSecondary, Offset(left, top))
            top += name.size.height
            val units = unit?.let { fitted(it, text(14f), room / 2) }
            val gap = if (units == null) 0f else Gap.toPx() / 2
            val number = fitted(value, title(if (isTall) 52f else 40f), room - (units?.size?.width ?: 0) - gap)
            drawText(number, colors.TextPrimary, Offset(left, top))
            if (units != null) drawText(units, colors.TextSecondary, Offset(left + number.size.width + gap, top + number.firstBaseline - units.firstBaseline))
            top += number.size.height
            // En pequeño, con poco alto, manda el dibujo
            if (note != null && (besides || isTall || size.height >= NoteFrom)) {
                val told = fitted(note, text(13f), room, lines = 2)
                drawText(told, if (change != null && change > 0) colors.PositiveText else colors.TextSecondary, Offset(left, top))
                top += told.size.height
            }
            val area = if (besides) Rect(this.size.width * 0.52f, left * 1.4f, this.size.width - left, this.size.height - left * 1.2f) else Rect(left, top + Gap.toPx(), this.size.width - left, this.size.height - left)
            if (area.height > Gap.toPx()) chart(area)
        }
    }

    private fun DrawScope.bars(values: List<Double>, area: Rect) {
        val most = values.maxOrNull()?.takeIf { it > 0 } ?: return
        val step = area.width / values.size
        val wide = step * 0.62f
        values.forEachIndexed { index, value ->
            val tall = (area.height * (value / most).toFloat()).coerceAtLeast(wide * 0.35f)
            val color = if (index == values.lastIndex) colors.Chart else colors.Chart.copy(alpha = 0.32f)
            drawRoundRect(color, Offset(area.left + step * index + (step - wide) / 2, area.bottom - tall), Size(wide, tall), CornerRadius(minOf(wide, tall) / 2.4f))
        }
    }

    private fun DrawScope.curve(values: List<Double>, area: Rect) {
        if (values.size < 2) return
        val low = values.min()
        val span = (values.max() - low).takeIf { it > 0 } ?: 1.0
        val points = values.mapIndexed { index, value -> Offset(area.left + area.width * index / values.lastIndex, area.bottom - area.height * (0.12f + 0.8f * ((value - low) / span).toFloat())) }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.zipWithNext { a, b -> val middle = (a.x + b.x) / 2; cubicTo(middle, a.y, middle, b.y, b.x, b.y) }
        }
        val under = Path().apply { addPath(line); lineTo(area.right, area.bottom); lineTo(area.left, area.bottom); close() }
        drawPath(under, Brush.verticalGradient(listOf(colors.Chart.copy(alpha = 0.34f), colors.Chart.copy(alpha = 0f)), startY = points.minOf { it.y }, endY = area.bottom))
        drawPath(line, colors.Chart, style = Stroke(LineWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(colors.CardBackground, LineWidth.toPx() * 2.4f, points.last())
        drawCircle(colors.Chart, LineWidth.toPx() * 1.6f, points.last())
    }

    /** Una llama por semana entrenada, en las filas que quepan. */
    private fun DrawScope.weeks(weeks: List<Boolean>, area: Rect) {
        if (weeks.isEmpty()) return
        val rows = if (area.height > area.width * 0.34f) 2 else 1
        val shown = if (rows == 1 && area.width < WideFrom.toPx() * 0.7f) weeks.takeLast(6) else weeks
        val each = ceil(shown.size / rows.toFloat()).toInt()
        val side = minOf(area.width / each, area.height / rows)
        shown.forEachIndexed { index, trained ->
            val center = Offset(area.left + side * (index % each + 0.5f), area.bottom - side * (rows - index / each - 0.5f))
            drawCircle(if (trained) colors.WarningText.copy(alpha = 0.18f) else colors.Track, side * 0.44f, center)
            icon(UiIcons.Flame, if (trained) colors.WarningText else colors.TextTertiary, Offset(center.x - side * 0.26f, center.y - side * 0.26f), side * 0.52f)
        }
    }

    /** El cuerpo por los dos lados, con lo trabajado esta semana. */
    fun muscles(glance: PhoneGlance, size: DpSize): ImageBitmap = picture(size) {
        rounded(CardCorner.toPx()) {
            drawRect(colors.CardBackground)
            val left = Edge.toPx()
            val isWide = size.width >= WideFrom
            val isTall = size.height >= BigFrom
            val besides = isWide && !isTall
            val worked = glance.work.muscles.filterValues { it >= 1f }.keys
            val count = context.getString(R.string.recap_of, worked.size, Muscle.entries.size)
            val most = glance.work.muscles.entries.sortedByDescending { it.value }.take(3).joinToString(", ") { it.key.label }
            val room = if (besides) this.size.width * 0.5f - left else this.size.width - left * 2
            val at = if (besides) this.size.width * 0.5f else left
            var top = left
            val name = fitted(context.getString(R.string.phone_muscles), text(13f), room)
            drawText(name, colors.TextSecondary, Offset(at, top))
            top += name.size.height
            if (besides || isTall || size.height >= NoteFrom) {
                val number = fitted(count, title(if (isTall) 40f else 32f), room)
                drawText(number, colors.TextPrimary, Offset(at, top))
                top += number.size.height
                if (most.isNotEmpty() && (besides || isTall)) {
                    val told = fitted(most, text(13f), room, lines = 3)
                    drawText(told, colors.TextSecondary, Offset(at, top))
                    top += told.size.height
                }
            }
            val area = if (besides) Rect(left, left, this.size.width * 0.48f, this.size.height - left) else Rect(left, top + Gap.toPx() / 2, this.size.width - left, this.size.height - left * 0.8f)
            val heat = MusclePart.entries.associateWith { glance.work.shade(it) }
            val top1 = heat.values.max().coerceAtLeast(1f)
            listOf(BodyShapes.front(form), BodyShapes.back(form)).forEachIndexed { index, side ->
                val half = area.width / 2
                inset(area.left + half * index, area.top, this.size.width - area.left - half * (index + 1), this.size.height - area.bottom) {
                    drawBody(side, side.whole, BodyColors(colors.TextPrimary.copy(alpha = 0.1f), colors.TextPrimary.copy(alpha = 0.07f), colors.Chart, Color.Transparent), fibers = false) { part ->
                        ((heat[part] ?: 0f) / top1).let { if (it > 0f) 0.3f + 0.7f * it else 0f }
                    }
                }
            }
        }
    }

    /** El mes, con más color el día que más se movió. */
    fun month(glance: PhoneGlance, size: DpSize): ImageBitmap = picture(size) {
        rounded(CardCorner.toPx()) {
            drawRect(colors.CardBackground)
            val left = Edge.toPx()
            val isWide = size.width >= WideFrom
            val isTall = size.height >= BigFrom
            val besides = isWide && !isTall
            val month = YearMonth.from(glance.date)
            val title = month.atDay(1).text("MMMM", locale).replaceFirstChar { it.uppercase() }
            val count = context.resources.getQuantityString(R.plurals.phone_workouts, glance.heat.size, glance.heat.size)
            var top = left
            if (besides) {
                val room = this.size.width * 0.4f - left
                val name = fitted(title, title(30f), room)
                drawText(name, colors.TextPrimary, Offset(left, top))
                drawText(fitted(count, text(13f), room, lines = 2), colors.TextSecondary, Offset(left, top + name.size.height))
            } else {
                val inside = this.size.width - left * 2
                val told = if (isWide) fitted(count, text(13f), inside / 2) else null
                val name = fitted(title, title(if (isTall) 24f else 18f), if (told == null) inside else inside / 2)
                drawText(name, colors.TextPrimary, Offset(left, top))
                if (told != null) drawText(told, colors.TextSecondary, Offset(left + inside - told.size.width, top + (name.size.height - told.size.height) / 2f))
                top += name.size.height + Gap.toPx() / 2
            }
            val area = if (besides) Rect(this.size.width * 0.42f, left, this.size.width - left, this.size.height - left) else Rect(left, top, this.size.width - left, this.size.height - left)
            val before = month.atDay(1).dayOfWeek.value - 1
            val rows = ceil((before + month.lengthOfMonth()) / DAYS.toFloat()).toInt()
            val wide = area.width / DAYS
            val tall = area.height / rows
            val gap = CellGap.toPx()
            val heats = listOf(colors.HeatLevel1, colors.HeatLevel2, colors.HeatLevel3, colors.HeatLevel4)
            for (day in 1..month.lengthOfMonth()) {
                val date = month.atDay(day)
                val index = before + day - 1
                val corner = Offset(area.left + wide * (index % DAYS) + gap / 2, area.top + tall * (index / DAYS) + gap / 2)
                val cell = Size(wide - gap, tall - gap)
                val round = CornerRadius(minOf(cell.width, cell.height) / 2.2f)
                val heat = glance.heat[date]
                drawRoundRect(if (heat == null) colors.TextPrimary.copy(alpha = if (date > glance.date) 0.04f else 0.09f) else heats[(heat - 1).coerceIn(0, 3)], corner, cell, round)
                if (date == glance.date) drawRoundRect(colors.TextPrimary, corner, cell, round, Stroke(TodayRing.toPx()))
                if (isTall && isWide) {
                    val number = fitted(day.toString(), text(12f), cell.width)
                    drawText(number, if (heat == null) colors.TextSecondary else if (heats[(heat - 1).coerceIn(0, 3)].luminance() > 0.3f) colors.Ink else colors.OnDark, Offset(corner.x + (cell.width - number.size.width) / 2, corner.y + (cell.height - number.size.height) / 2))
                }
            }
        }
    }

    /** Lo mismo que se ve, dicho. */
    fun said(piece: PhonePiece, glance: PhoneGlance): String {
        val value = when (piece) {
            PhonePiece.Week -> context.resources.getQuantityString(R.plurals.phone_workouts, glance.workouts, glance.workouts)
            PhonePiece.Kilos -> "${(glance.kilos.lastOrNull() ?: 0.0).inShownWeight().said(0)} ${Units.weight}"
            PhonePiece.Strength -> glance.strengthChange?.signed() ?: context.getString(R.string.phone_strength_empty)
            PhonePiece.Muscles -> context.getString(R.string.recap_of, glance.work.muscles.count { it.value >= 1f }, Muscle.entries.size)
            PhonePiece.Month -> context.resources.getQuantityString(R.plurals.phone_workouts, glance.heat.size, glance.heat.size)
            PhonePiece.Streak -> context.resources.getQuantityString(R.plurals.phone_streak, glance.streak, glance.streak)
        }
        return "${context.getString(piece.title)}, $value"
    }

    private val locale: Locale get() = context.resources.configuration.locales[0]

    private fun Double.said(decimals: Int) = toLocalText(locale, decimals, grouping = true)

    private fun Double.signed() = "${if (this > 0) "+" else if (this < 0) "−" else ""}${abs(this).said(if (abs(this) < 10) 1 else 0)}".percent()

    /** El ícono de un acceso: lo que trabaja la rutina, sobre su color. El teléfono lo recorta a su manera, y solo asegura el centro. */
    fun shortcut(routine: RoutineLook): ImageBitmap = picture(DpSize(ShortcutSide, ShortcutSide)) {
        drawRect(routine.colorIn(colors))
        val margin = ShortcutMargin.toPx()
        inset(margin, margin, margin, margin) { mark(routine, colors.OnDark, posterColorsIn(colors, tokens.poster)) }
    }

    /** Lo que trabaja un ejercicio o una rutina, en su círculo de [color]. */
    fun medal(routine: RoutineLook, color: Color): ImageBitmap = picture(DpSize(ShortcutSide, ShortcutSide)) {
        clipPath(Path().apply { addOval(Rect(Offset.Zero, size)) }) {
            drawRect(color)
            mark(routine, colors.OnDark, posterColorsIn(colors, tokens.poster))
        }
    }

    fun shortcut(icon: ImageVector): ImageBitmap = picture(DpSize(ShortcutSide, ShortcutSide)) {
        drawRect(colors.Ink)
        val side = ShortcutSide.toPx() * 0.3f
        icon(icon, colors.OnDark, Offset((size.width - side) / 2, (size.height - side) / 2), side)
    }

    private fun picture(size: DpSize, draw: DrawScope.() -> Unit): ImageBitmap = with(screen) {
        val pixels = Size(size.width.toPx().coerceIn(1f, MOST_PIXELS), size.height.toPx().coerceIn(1f, MOST_PIXELS))
        val image = ImageBitmap(pixels.width.roundToInt(), pixels.height.roundToInt())
        CanvasDrawScope().draw(screen, LayoutDirection.Ltr, Canvas(image), pixels, draw)
        image
    }

    private inline fun DrawScope.rounded(corner: Float, crossinline draw: DrawScope.() -> Unit) =
        clipPath(Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(corner))) }) { draw() }

    private fun text(size: Float) = TextStyle(fontFamily = look.bodyFont.family, fontWeight = FontWeight.Bold, fontSize = size.sp)

    private fun title(size: Float) = TextStyle(fontFamily = look.titleFont.family, fontWeight = look.titleFont.weight, letterSpacing = look.titleFont.spacing, fontSize = size.sp, lineHeight = 1.12.em)

    /** [text] tan grande como quepa, sin pasar de lo que pide [style]. Si ni en pequeño cabe, se corta con puntos. */
    private fun fitted(text: String, style: TextStyle, width: Float, height: Float = Float.MAX_VALUE, lines: Int = 1): TextLayoutResult {
        val room = Constraints(maxWidth = width.toInt().coerceAtLeast(1))
        fun at(size: TextUnit) = measurer.measure(text, style.copy(fontSize = size), TextOverflow.Ellipsis, maxLines = lines, constraints = room)
        return SHRINKS.firstNotNullOfOrNull { step -> at(style.fontSize * step).takeIf { !it.hasVisualOverflow && it.size.height <= height && !it.breaksWord() } } ?: at(style.fontSize * SHRINKS.last())
    }

    /** Una palabra partida en dos se lee mal: antes, más pequeña. */
    private fun TextLayoutResult.breaksWord(): Boolean = (0 until lineCount - 1).any { line ->
        val end = getLineEnd(line)
        val said = layoutInput.text.text
        end in 1 until said.length && !said[end - 1].isWhitespace() && !said[end].isWhitespace()
    }

    private fun DrawScope.body(routine: RoutineLook?, centerX: Float) {
        val work = routine?.work ?: BodyWork()
        val main = work.focusFor(routine?.kind ?: RoutineKind.Full)
        val side = bestSide(form, main)
        val height = maxOf(BodyHeight.toPx(), size.height * 2.4f)
        val scale = height / BodyShapes.HEIGHT
        onBody(side.placeIn(size, main, scale, centerX, focusY = 0.5f), scale) { pieces(side, posterColorsIn(colors, tokens.poster)) { work.strength(it, tokens.poster.helper) } }
    }

    private fun DrawScope.button(label: String, at: Offset) {
        val size = Size(ButtonWidth.toPx(), ButtonHeight.toPx())
        drawRoundRect(colors.OnDark, at, size, CornerRadius(size.height / 2))
        val side = ButtonIcon.toPx()
        val gap = Gap.toPx() / 2
        val words = fitted(label, text(14f), size.width - side - gap - Edge.toPx() * 2)
        val left = at.x + (size.width - side - gap - words.size.width) / 2
        icon(UiIcons.Play, colors.Ink, Offset(left, at.y + (size.height - side) / 2), side)
        drawText(words, colors.Ink, Offset(left + side + gap, at.y + (size.height - words.size.height) / 2))
    }

    private fun DrawScope.days(glance: PhoneGlance, area: Rect) {
        val column = area.width / DAYS
        val letters = List(DAYS) { fitted(weekDayLetter(it), text(12f), column) }
        val letterHeight = letters.maxOf { it.size.height }
        val gap = Gap.toPx() / 2
        val medal = minOf(column - gap, area.height - letterHeight - gap * 2, MedalMost.toPx()).coerceAtLeast(1f)
        val top = area.top + (area.height - letterHeight - gap - medal) / 2
        val today = area.left + column * glance.today
        drawRoundRect(colors.Cell, Offset(today, top - gap), Size(column, letterHeight + gap * 2.5f + medal), CornerRadius(column / 3))
        glance.days.forEachIndexed { index, day ->
            val center = area.left + column * (index + 0.5f)
            drawText(letters[index], if (index == glance.today) colors.TextPrimary else colors.TextSecondary, Offset(center - letters[index].size.width / 2, top))
            medal(day, Offset(center, top + letterHeight + gap + medal / 2), medal)
        }
    }

    private fun DrawScope.medal(day: GlanceDay, center: Offset, side: Float) {
        val routine = day.routine ?: return drawCircle(colors.TextTertiary, RestDot.toPx(), center)
        val at = Offset(center.x - side / 2, center.y - side / 2)
        clipPath(Path().apply { addOval(Rect(center, side / 2)) }) {
            // Sobre la columna de hoy, que ya va en gris, lo que falta se distingue por el blanco de la tarjeta
            drawCircle(if (day.isDone) routine.colorIn(colors) else colors.Track, side / 2, center)
            inset(at.x, at.y, size.width - at.x - side, size.height - at.y - side) {
                mark(routine, if (day.isDone) colors.OnDark else colors.TextSecondary, if (day.isDone) posterColorsIn(colors, tokens.poster) else restingColorsIn(colors))
            }
        }
        if (day.isDone) {
            val badge = side * 0.42f
            val corner = Offset(center.x + side * 0.36f, center.y + side * 0.36f)
            drawCircle(colors.CardBackground, badge / 2 + BadgeRing.toPx(), corner)
            drawCircle(colors.SuccessFill, badge / 2, corner)
            icon(UiIcons.Check, colors.OnDark, Offset(corner.x - badge * 0.32f, corner.y - badge * 0.32f), badge * 0.64f)
        }
    }

    /** Lo que lleva dentro el círculo de una rutina: su figura, un ícono si no se sabe qué trabaja o el músculo de cerca. */
    private fun DrawScope.mark(routine: RoutineLook, ink: Color, body: BodyColors) {
        val figure = routine.iconKey?.let(LionIcons::getDrawableResId)?.let(context::getDrawable)
        if (figure != null) {
            val margin = (size.width * 0.18f).roundToInt()
            figure.mutate().setTint(ink.toArgb())
            figure.setBounds(margin, margin, size.width.roundToInt() - margin, size.height.roundToInt() - margin)
            drawIntoCanvas { figure.draw(it.nativeCanvas) }
        } else if (routine.kind == RoutineKind.Other) {
            icon(if (routine.exercises.isEmpty()) UiIcons.Barbell else UiIcons.Heart, ink, Offset(size.width * 0.25f, size.height * 0.25f), size.width * 0.5f)
        } else {
            val main = routine.shape.focusFor(routine.kind)
            val side = bestSide(form, main)
            drawBody(side, side.windowOn(main), body, fibers = false) { routine.shape.strength(it, tokens.poster.helper) }
        }
    }

    private fun DrawScope.icon(icon: ImageVector, color: Color, at: Offset, side: Float) = withTransform({
        translate(at.x, at.y)
        scale(side / icon.viewportWidth, side / icon.viewportHeight, Offset.Zero)
    }) { group(icon.root, color) }

    private fun DrawScope.group(group: VectorGroup, color: Color): Unit = withTransform({
        translate(group.translationX, group.translationY)
        scale(group.scaleX, group.scaleY, Offset.Zero)
    }) {
        group.forEach { node ->
            when (node) {
                is VectorGroup -> group(node, color)
                is VectorPath -> {
                    val path = node.pathData.toPath().apply { fillType = node.pathFillType }
                    if (node.fill != null) drawPath(path, color)
                    if (node.stroke != null) drawPath(path, color, style = Stroke(node.strokeLineWidth, cap = node.strokeLineCap, join = node.strokeLineJoin))
                }
            }
        }
    }

    companion object {
        /** El botón de empezar, para poner encima lo que se toca. */
        val Edge = 14.dp
        val ButtonWidth = 116.dp
        val ButtonHeight = 40.dp
        private val ButtonIcon = 18.dp
        private val Gap = 8.dp
        private val CardCorner = 28.dp
        private val BodyHeight = 420.dp
        private val WideFrom = 220.dp
        private val TitleFrom = 108.dp

        /** Desde aquí de alto hay sitio para la versión grande, y desde aquí, para una nota en la pequeña. */
        private val BigFrom = 240.dp
        private val NoteFrom = 170.dp
        private val LineWidth = 2.5.dp
        private val CellGap = 3.dp
        private val TodayRing = 1.5.dp
        private val StreakFrom = 148.dp
        private val FlameSide = 20.dp
        private val MedalMost = 52.dp
        private val RestDot = 2.dp
        private val BadgeRing = 1.5.dp
        private val ShortcutSide = 108.dp
        private val ShortcutMargin = 16.dp
        private const val DAYS = 7
        private const val MOST_PIXELS = 1600f
        private val SHRINKS = listOf(1f, 0.88f, 0.76f, 0.66f, 0.56f, 0.48f)
    }
}
