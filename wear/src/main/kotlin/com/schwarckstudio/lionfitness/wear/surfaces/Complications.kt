package com.schwarckstudio.lionfitness.wear.surfaces

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationText
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.CountDownTimeReference
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PhotoImageComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.data.TimeDifferenceComplicationText
import androidx.wear.watchface.complications.data.TimeDifferenceStyle
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.WatchDay
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRecord
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchStats
import com.schwarckstudio.lionfitness.watch.WatchWeek
import com.schwarckstudio.lionfitness.wear.MainActivity
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchApp
import com.schwarckstudio.lionfitness.wear.ui.Weigh
import com.schwarckstudio.lionfitness.wear.ui.grouped
import com.schwarckstudio.lionfitness.wear.ui.heavy
import java.time.Instant

// Lo que LionFitness pone en cualquier carátula: el 1 × 1 del reloj.

internal fun plain(text: String) = PlainComplicationText.Builder(text).build()

internal fun Context.open(): PendingIntent = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

/** El icono de los huecos que llevan texto: la carátula es de quien la lleva, sin logo de la app. */
internal fun Context.play() = MonochromaticImage.Builder(Icon.createWithBitmap(Painter(this).glyph(UiIcons.Play))).build()

internal fun weekSaid(context: Context, plan: WatchPlan?): String =
    plan?.week?.let { if (it.planned > 0) context.getString(R.string.your_week, it.done, it.planned) else context.getString(R.string.your_week_free) } ?: context.getString(R.string.widget_empty)

/** Sin rutinas todavía: el cuerpo sin nada encendido, y la puerta a la app. */
internal fun nothingYet(context: Context) = AtAGlance(context.getString(R.string.app_name), context.getString(R.string.start), "", 0xFF2468F2.toInt(), emptyMap(), false, false)

/** Una semana de muestra: lo que se enseña al elegir una burbuja, antes de ponerla. */
internal fun samplePlan(context: Context): WatchPlan {
    val chest = sample(context).parts
    val back = mapOf("LATISSIMUS" to 1f, "RHOMBOIDS" to 1f, "TRAPS_MIDDLE" to 1f)
    val legs = mapOf("RECTUS_FEMORIS" to 1f, "VASTUS_LATERALIS" to 1f, "VASTUS_MEDIALIS" to 1f)
    fun day(color: Long, parts: Map<String, Float>, isDone: Boolean, isBack: Boolean = false) = WatchDay("", color.toInt(), parts, isBack, 5, 60, isDone)
    return WatchPlan(
        System.currentTimeMillis(), listOf(WatchRoutine("sample", context.getString(R.string.sample_routine), 0xFF2468F2.toInt(), "PressFlatBb", minutes = 60, exercises = emptyList(), parts = chest)), "sample",
        week = WatchWeek(listOf(day(0xFF2468F2, chest, true), null, day(0xFF8A3BC9, back, true, true), day(0xFFC2560A, legs, false), null, day(0xFF2468F2, chest, false), null), kilos = 11_950.0, sets = 31, minutes = 107),
        stats = WatchStats(6, listOf(6_200.0, 8_100.0, 7_400.0, 9_300.0, 10_100.0, 9_800.0, 11_950.0), chest + back + legs.mapValues { 0.5f }, WatchRecord("", 82.5, 5))
    )
}

private fun sample(context: Context) = AtAGlance(
    context.getString(R.string.today_is), context.getString(R.string.sample_routine), "", 0xFF2468F2.toInt(), mapOf("CHEST_MIDDLE" to 1f, "CHEST_LOWER" to 1f, "CHEST_UPPER" to 1f, "DELT_FRONT" to 0.6f), false, false
)

/** Lo que enseña una burbuja: su imagen, de qué habla y, en los huecos largos, lo que pone. */
internal class Shown(val image: Bitmap, val label: String, val text: String, val restUntil: Long? = null)

/**
 * Una burbuja. En el manifiesto solo ofrece imagen y texto largo: con texto corto, casi todas las carátulas lo prefieren a la imagen y lo pintan a su manera, y la misma burbuja cambiaba
 * de una a otra. Si una carátula de antes sigue pidiendo el corto, se le contesta.
 */
abstract class Bubble : SuspendingComplicationDataSourceService() {
    internal abstract fun shown(painter: Painter, plan: WatchPlan): Shown

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? = dataOf(request.complicationType, (application as WatchApp).store.plan.value)

    override fun getPreviewData(type: ComplicationType): ComplicationData? = dataOf(type, samplePlan(this))

    private fun dataOf(type: ComplicationType, plan: WatchPlan?): ComplicationData? =
        bubbleOf(type, plan?.takeIf { it.routines.isNotEmpty() }?.let { shown(Painter(this), it) } ?: nothingYet(this).let { Shown(Painter(this).medal(it), it.label, it.title) }, open())
}

internal fun Context.bubbleOf(type: ComplicationType, shown: Shown, tap: PendingIntent): ComplicationData? {
    val said = plain("${shown.label}, ${shown.text}")
    val image = SmallImage.Builder(Icon.createWithBitmap(shown.image), SmallImageType.PHOTO).build()
    // La cuenta atrás la lleva la carátula: no hay que mandarle nada cada segundo
    val left: ComplicationText? = shown.restUntil?.let { TimeDifferenceComplicationText.Builder(TimeDifferenceStyle.STOPWATCH, CountDownTimeReference(Instant.ofEpochMilli(it))).build() }
    return when (type) {
        ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(image, said).setTapAction(tap).build()
        ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(left ?: plain(shown.text), said).setTitle(plain(shown.label)).setMonochromaticImage(play()).setSmallImage(image).setTapAction(tap).build()
        ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(left ?: plain(shown.text.take(ShortMost)), said).setMonochromaticImage(play()).setSmallImage(image).setTapAction(tap).build()
        else -> null
    }
}

/** Lo que cabe en un texto corto. */
private const val ShortMost = 7

/** Lo que toca hoy. Entrenando, la serie por la que se va y, donde cabe, lo que queda de descanso. */
class NextComplication : Bubble() {
    override fun shown(painter: Painter, plan: WatchPlan): Shown {
        val glance = glanceOf(this, plan, (application as WatchApp).store.workout.value) ?: nothingYet(this)
        return Shown(painter.medal(glance), glance.label, glance.title, glance.restUntil)
    }
}

/** Los entrenos de la semana, contra los que tocan. */
class WeekComplication : Bubble() {
    override fun shown(painter: Painter, plan: WatchPlan) = Shown(painter.weekBubble(plan), getString(R.string.widget_week), weekSaid(this, plan))
}

/** Los kilos de la semana. */
class KilosComplication : Bubble() {
    override fun shown(painter: Painter, plan: WatchPlan) = Shown(painter.kilosBubble(plan), getString(R.string.this_week), "${grouped(plan.stats.kilos.lastOrNull() ?: 0.0)} ${getString(Weigh.unit)}")
}

/** Las semanas seguidas. */
class StreakComplication : Bubble() {
    override fun shown(painter: Painter, plan: WatchPlan) = Shown(painter.streakBubble(plan), getString(R.string.streak), "${plan.stats.streak} ${resources.getQuantityString(R.plurals.weeks_in_row, plan.stats.streak)}")
}

/** La última marca. */
class RecordComplication : Bubble() {
    override fun shown(painter: Painter, plan: WatchPlan) = Shown(painter.recordBubble(plan), getString(R.string.last_record), plan.stats.record?.exercise ?: getString(R.string.no_record))
}

/** Los músculos de la semana. */
class MusclesComplication : Bubble() {
    override fun shown(painter: Painter, plan: WatchPlan) = Shown(painter.musclesBubble(plan), getString(R.string.widget_body), getString(R.string.this_week))
}

/** El dibujo de una de nuestras carátulas: ocupa un hueco entero y no se elige en las demás. */
abstract class Scene : SuspendingComplicationDataSourceService() {
    internal abstract fun paint(plan: WatchPlan?): Pair<Bitmap, String>

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? = dataOf((application as WatchApp).store.plan.value)
    override fun getPreviewData(type: ComplicationType): ComplicationData? = dataOf(samplePlan(this))

    private fun dataOf(plan: WatchPlan?) = paint(plan).let { (image, said) -> PhotoImageComplicationData.Builder(Icon.createWithBitmap(image), plain(said)).setTapAction(open()).build() }
}

/** El cuerpo de lo que toca, para la carátula «Cuerpo»: por eso cambia sola cada día. */
class BodyComplication : Scene() {
    override fun paint(plan: WatchPlan?): Pair<Bitmap, String> {
        val glance = glanceOf(this, plan, (application as WatchApp).store.workout.value) ?: nothingYet(this)
        return Painter(this).face(glance) to "${glance.label}, ${glance.title}"
    }
}

/** Los siete días, por el borde de arriba de «Cuerpo». */
class DaysComplication : Scene() {
    override fun paint(plan: WatchPlan?) = Painter(this).days(plan?.week ?: WatchWeek(List(7) { null }), (plan?.today ?: plan?.routines?.firstOrNull())?.color ?: nothingYet(this).color) to weekSaid(this, plan)
}

/** Los kilos de cada semana, para la carátula «Tablero». */
class BoardComplication : Scene() {
    override fun paint(plan: WatchPlan?) = Painter(this).board(plan) to "${getString(R.string.this_week)}, ${grouped(plan?.stats?.kilos?.lastOrNull() ?: 0.0)} ${getString(Weigh.unit)}"
}

/** El cuerpo entero con la semana, para «Silueta». */
class FigureComplication : Scene() {
    override fun paint(plan: WatchPlan?) = Painter(this).figure(plan) to "${getString(R.string.widget_body)}, ${getString(R.string.this_week)}"
}

/** La luz de detrás de la hora, en «Profundidad». */
class DepthComplication : Scene() {
    override fun paint(plan: WatchPlan?) = (glanceOf(this, plan, (application as WatchApp).store.workout.value) ?: nothingYet(this)).let { Painter(this).depth(it) to "${it.label}, ${it.title}" }
}

/** Y el cuerpo de delante. */
class DepthBodyComplication : Scene() {
    override fun paint(plan: WatchPlan?) = (glanceOf(this, plan, (application as WatchApp).store.workout.value) ?: nothingYet(this)).let { Painter(this).depthBody(it) to "${it.label}, ${it.title}" }
}

/** Lo que se ve por dentro de los números de «Hierro». */
class IronComplication : Scene() {
    override fun paint(plan: WatchPlan?) = (glanceOf(this, plan, (application as WatchApp).store.workout.value) ?: nothingYet(this)).let { Painter(this).iron(it) to "${it.label}, ${it.title}" }
}

/** El mes en calor, para «Mes». */
class MonthComplication : Scene() {
    override fun paint(plan: WatchPlan?) = Painter(this).month(plan) to getString(R.string.face_month)
}

/** Los siete días en píldoras, para «Semana». */
class PillsComplication : Scene() {
    override fun paint(plan: WatchPlan?) = Painter(this).pills(plan) to weekSaid(this, plan)
}

/** Algo que se llena: para los huecos del borde, y los anillos de las demás carátulas. */
abstract class Gauge : SuspendingComplicationDataSourceService() {
    /** Cuánto se lleva y de cuánto; su cifra, corta; su icono, y cómo se lee. */
    internal class Level(val now: Float, val most: Float, val text: String, val icon: ImageVector, val said: String)

    internal abstract fun level(plan: WatchPlan): Level

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? = (application as WatchApp).store.plan.value?.let { dataOf(request.complicationType, level(it)) }
    override fun getPreviewData(type: ComplicationType): ComplicationData? = dataOf(type, level(samplePlan(this)))

    private fun dataOf(type: ComplicationType, level: Level): ComplicationData? {
        val icon = MonochromaticImage.Builder(Icon.createWithBitmap(Painter(this).glyph(level.icon))).build()
        val most = level.most.coerceAtLeast(1f)
        return when (type) {
            ComplicationType.RANGED_VALUE -> RangedValueComplicationData.Builder(level.now.coerceIn(0f, most), 0f, most, plain(level.said)).setText(plain(level.text)).setMonochromaticImage(icon).setTapAction(open()).build()
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(plain(level.text), plain(level.said)).setMonochromaticImage(icon).setTapAction(open()).build()
            else -> null
        }
    }
}

class WeekGauge : Gauge() {
    override fun level(plan: WatchPlan): Level {
        val done = plan.week?.done ?: 0
        val asked = maxOf(plan.week?.planned ?: 0, done)
        return Level(done.toFloat(), asked.toFloat(), "$done/$asked", UiIcons.Week, weekSaid(this, plan))
    }
}

/** Las series de la semana, contra la que más. */
class SetsGauge : Gauge() {
    override fun level(plan: WatchPlan): Level {
        val now = plan.week?.sets ?: 0
        return Level(now.toFloat(), maxOf(plan.stats.sets.maxOrNull() ?: 0, now).toFloat(), "$now", UiIcons.Repeat, "$now ${resources.getQuantityString(R.plurals.sets_word, now)}")
    }
}

/** Los kilos de la semana, contra la que más. */
class KilosGauge : Gauge() {
    override fun level(plan: WatchPlan): Level {
        val now = plan.stats.kilos.lastOrNull() ?: 0.0
        val (figure, unit) = heavy(now)
        return Level(now.toFloat(), (plan.stats.kilos.maxOrNull() ?: 0.0).toFloat(), "$figure ${getString(unit)}", UiIcons.Barbell, "${getString(R.string.this_week)}, $figure ${getString(unit)}")
    }
}

/** La racha, hasta la siguiente marca redonda. */
class StreakGauge : Gauge() {
    override fun level(plan: WatchPlan): Level {
        val weeks = plan.stats.streak
        return Level(weeks.toFloat(), (Rounds.firstOrNull { it > weeks } ?: weeks).toFloat(), "$weeks ${getString(R.string.weeks_short)}", UiIcons.Flame, "${getString(R.string.streak)}, $weeks ${resources.getQuantityString(R.plurals.weeks_in_row, weeks)}")
    }

    private companion object { val Rounds = listOf(4, 8, 12, 26, 52, 104) }
}
