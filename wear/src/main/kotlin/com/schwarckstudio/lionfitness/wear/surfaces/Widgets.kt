package com.schwarckstudio.lionfitness.wear.surfaces

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.remote.creation.compose.action.rememberPendingIntentAction
import androidx.compose.remote.creation.compose.layout.RemoteBox
import androidx.compose.remote.creation.compose.layout.RemoteContentScale
import androidx.compose.remote.creation.compose.layout.RemoteImage
import androidx.compose.remote.creation.compose.modifier.RemoteModifier
import androidx.compose.remote.creation.compose.modifier.clickable
import androidx.compose.remote.creation.compose.modifier.fillMaxSize
import androidx.compose.remote.creation.compose.state.RemoteImageBitmap
import androidx.compose.remote.creation.compose.state.rs
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.glance.wear.AssociateWithGlanceWearWidget
import androidx.glance.wear.GlanceWearWidget
import androidx.glance.wear.GlanceWearWidgetService
import androidx.glance.wear.WearWidgetData
import androidx.glance.wear.WearWidgetDocument
import androidx.glance.wear.core.ContainerInfo
import androidx.glance.wear.core.WearWidgetParams
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.wear.MainActivity
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchApp
import com.schwarckstudio.lionfitness.wear.ui.grouped
import kotlin.math.roundToInt
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged

/** Una imagen que ocupa el widget entero y abre la app al tocarla. [said]: lo que lee TalkBack. */
private fun picture(image: Bitmap, said: String): WearWidgetData = WearWidgetDocument(
    background = { RemoteImage(RemoteImageBitmap(image.asImageBitmap()), said.rs, RemoteModifier.fillMaxSize(), contentScale = RemoteContentScale.Crop) }
) {
    val open = rememberPendingIntentAction { context -> PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT) }
    RemoteBox(RemoteModifier.fillMaxSize().clickable(open)) { }
}

/**
 * Lo que mide de verdad en este reloj: pintado a otra proporción, el sistema lo recorta por los lados y se come lo escrito. El sistema dice lo que queda dentro de sus márgenes, y el fondo llega
 * hasta el borde.
 */
private fun WearWidgetParams.sizeIn(context: Context): Size {
    val density = context.resources.displayMetrics.density
    fun whole(inside: Float, edge: Float) = ((inside + edge * 2) * density).roundToInt().toFloat()
    return when {
        widthDp > 0 && heightDp > 0 -> Size(whole(widthDp, horizontalPaddingDp), whole(heightDp, verticalPaddingDp))
        containerType == ContainerInfo.CONTAINER_TYPE_SMALL -> Painter.Small
        containerType == ContainerInfo.CONTAINER_TYPE_LARGE -> Painter.Large
        else -> Size(Painter.Wide, Painter.Wide)
    }
}

/** Lo que toca hoy y, entrenando, por dónde se va. */
class NextWidget : GlanceWearWidget() {
    override suspend fun provideWidgetData(context: Context, params: WearWidgetParams): WearWidgetData {
        val store = (context.applicationContext as WatchApp).store
        val glance = glanceOf(context, store.plan.value, store.workout.value)
        return picture(Painter(context).next(glance, params.sizeIn(context)), listOfNotNull(glance?.label, glance?.title, glance?.detail).joinToString(", "))
    }
}

@AssociateWithGlanceWearWidget(NextWidget::class)
class NextWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = NextWidget()
}

/** Uno que sale solo del plan que manda el teléfono. */
abstract class PlanWidget(private val paint: Painter.(WatchPlan?, Size) -> Bitmap, private val say: (Context, WatchPlan?) -> String) : GlanceWearWidget() {
    override suspend fun provideWidgetData(context: Context, params: WearWidgetParams): WearWidgetData {
        val plan = (context.applicationContext as WatchApp).store.plan.value
        return picture(Painter(context).paint(plan, params.sizeIn(context)), say(context, plan))
    }
}

/** La semana, con el cuerpo de cada día. */
class WeekWidget : PlanWidget(Painter::week, { context, plan -> weekSaid(context, plan) })

@AssociateWithGlanceWearWidget(WeekWidget::class)
class WeekWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = WeekWidget()
}

/** Los músculos trabajados esta semana. */
class BodyWidget : PlanWidget(Painter::body, { context, _ -> context.getString(R.string.widget_body) })

@AssociateWithGlanceWearWidget(BodyWidget::class)
class BodyWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = BodyWidget()
}

/** Los kilos de esta semana. */
class KilosWidget : PlanWidget(Painter::kilos, { context, plan -> "${context.getString(R.string.kilos_week)}, ${grouped(plan?.stats?.kilos?.lastOrNull() ?: 0.0)}" })

@AssociateWithGlanceWearWidget(KilosWidget::class)
class KilosWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = KilosWidget()
}

/** Las semanas seguidas. */
class StreakWidget : PlanWidget(Painter::streak, { context, plan -> "${context.getString(R.string.streak)}, ${plan?.stats?.streak ?: 0}" })

@AssociateWithGlanceWearWidget(StreakWidget::class)
class StreakWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = StreakWidget()
}

/** La última marca. */
class RecordWidget : PlanWidget(Painter::record, { context, plan -> listOfNotNull(context.getString(R.string.last_record), plan?.stats?.record?.exercise).joinToString(", ") })

@AssociateWithGlanceWearWidget(RecordWidget::class)
class RecordWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = RecordWidget()
}

/** Mantiene al día lo que se ve fuera de la app. */
class Surfaces(private val app: WatchApp) {
    private val widgets = listOf(NextWidget(), WeekWidget(), BodyWidget(), KilosWidget(), StreakWidget(), RecordWidget())

    @OptIn(FlowPreview::class)
    suspend fun follow() = combine(app.store.plan, app.store.workout) { plan, workout ->
        // El pulso y girar el peso cambian el entreno sin parar: solo cuenta lo que se enseña
        listOf(plan?.sentAt, workout?.id, workout?.now, workout?.restUntil, workout?.isPaused)
    }.distinctUntilChanged().debounce(Settles).collect { refresh() }

    private suspend fun refresh() {
        widgets.forEach { widget ->
            try {
                widget.triggerUpdateAll(app)
            } catch (slow: TimeoutCancellationException) {
                Log.i("Surfaces", "El carrusel no contestó", slow)
            } catch (problem: IllegalStateException) {
                Log.i("Surfaces", "Sin carrusel que poner al día", problem)
            }
        }
        complications.forEach { ComplicationDataSourceUpdateRequester.create(app, ComponentName(app, it)).requestUpdateAll() }
    }

    private val complications = listOf(
        NextComplication::class.java, RoutineComplication::class.java, WeekComplication::class.java, KilosComplication::class.java, StreakComplication::class.java, RecordComplication::class.java, MusclesComplication::class.java,
        BodyComplication::class.java, DaysComplication::class.java, BoardComplication::class.java, FigureComplication::class.java,
        DepthComplication::class.java, DepthBodyComplication::class.java, IronComplication::class.java, MonthComplication::class.java, PillsComplication::class.java, WeekGauge::class.java, SetsGauge::class.java, KilosGauge::class.java, StreakGauge::class.java
    )

    private companion object { const val Settles = 1_500L }
}
