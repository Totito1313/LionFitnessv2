package com.schwarckstudio.lionfitness.wear.surfaces

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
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
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.wear.MainActivity
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchApp
import java.time.Instant

// Lo que LionFitness pone en cualquier carátula: el 1 × 1 del reloj.

internal fun plain(text: String) = PlainComplicationText.Builder(text).build()

internal fun Context.open(): PendingIntent = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

internal fun Context.lion() = MonochromaticImage.Builder(Icon.createWithResource(this, R.drawable.ic_stat_lion)).build()

internal fun weekSaid(context: Context, plan: WatchPlan?): String =
    plan?.week?.let { if (it.planned > 0) context.getString(R.string.your_week, it.done, it.planned) else context.getString(R.string.your_week_free) } ?: context.getString(R.string.widget_empty)

/** Sin rutinas todavía: el cuerpo sin nada encendido, y la puerta a la app. */
internal fun nothingYet(context: Context) = AtAGlance(context.getString(R.string.app_name), context.getString(R.string.start), "", 0xFF2468F2.toInt(), emptyMap(), false, false)

/** Lo que se enseña al elegirla, antes de ponerla. */
internal fun sample(context: Context) = AtAGlance(
    context.getString(R.string.today_is), context.getString(R.string.sample_routine), "", 0xFF2468F2.toInt(), mapOf("CHEST_MIDDLE" to 1f, "CHEST_LOWER" to 1f, "CHEST_UPPER" to 1f, "DELT_FRONT" to 0.6f), false, false
)

/** Lo que toca hoy. Entrenando, la serie por la que se va y, en el descanso, lo que queda. */
class NextComplication : SuspendingComplicationDataSourceService() {
    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val store = (application as WatchApp).store
        return dataOf(request.complicationType, glanceOf(this, store.plan.value, store.workout.value) ?: nothingYet(this))
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? = dataOf(type, sample(this))

    private fun dataOf(type: ComplicationType, glance: AtAGlance): ComplicationData? {
        val said = plain(listOf(glance.label, glance.title, glance.detail).filter { it.isNotEmpty() }.joinToString(", "))
        // La cuenta atrás la lleva la carátula: no hay que mandarle nada cada segundo
        val left: ComplicationText? = glance.restUntil?.let { TimeDifferenceComplicationText.Builder(TimeDifferenceStyle.STOPWATCH, CountDownTimeReference(Instant.ofEpochMilli(it))).build() }
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(left ?: plain(glance.title.take(ShortMost)), said).setMonochromaticImage(lion()).setTapAction(open()).build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(left ?: plain(glance.title), said).setTitle(plain(glance.label)).setMonochromaticImage(lion()).setTapAction(open()).build()
            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(SmallImage.Builder(Icon.createWithBitmap(Painter(this).medal(glance, 120)), SmallImageType.PHOTO).build(), said).setTapAction(open()).build()
            else -> null
        }
    }

    /** Lo que cabe en una burbuja. */
    private companion object { const val ShortMost = 7 }
}

/** El cuerpo de lo que toca, para la carátula «Cuerpo»: por eso cambia sola cada día. */
class BodyComplication : SuspendingComplicationDataSourceService() {
    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val store = (application as WatchApp).store
        return dataOf(glanceOf(this, store.plan.value, store.workout.value) ?: nothingYet(this))
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? = dataOf(sample(this))

    private fun dataOf(glance: AtAGlance) = PhotoImageComplicationData.Builder(Icon.createWithBitmap(Painter(this).face(glance)), plain("${glance.label}, ${glance.title}")).setTapAction(open()).build()
}

/** Los entrenos de la semana, contra los que tocan. */
class WeekComplication : SuspendingComplicationDataSourceService() {
    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val plan = (application as WatchApp).store.plan.value
        val week = plan?.week ?: return null
        return dataOf(request.complicationType, week.done, week.planned, weekSaid(this, plan))
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? = dataOf(type, 2, 4, getString(R.string.your_week, 2, 4))

    private fun dataOf(type: ComplicationType, done: Int, planned: Int, said: String): ComplicationData? {
        val text = plain(if (planned > 0) "$done/$planned" else "$done")
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(text, plain(said)).setMonochromaticImage(lion()).setTapAction(open()).build()
            ComplicationType.RANGED_VALUE -> RangedValueComplicationData.Builder(done.coerceAtMost(maxOf(planned, 1)).toFloat(), 0f, maxOf(planned, 1).toFloat(), plain(said)).setText(text).setMonochromaticImage(lion()).setTapAction(open()).build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(plain(said), plain(said)).setMonochromaticImage(lion()).setTapAction(open()).build()
            else -> null
        }
    }
}
