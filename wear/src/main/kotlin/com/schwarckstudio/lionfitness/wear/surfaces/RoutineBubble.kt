package com.schwarckstudio.lionfitness.wear.surfaces

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.wear.MainActivity
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchApp
import com.schwarckstudio.lionfitness.wear.ui.Clock
import com.schwarckstudio.lionfitness.wear.ui.DefaultAccent
import com.schwarckstudio.lionfitness.wear.ui.Dial
import com.schwarckstudio.lionfitness.wear.ui.LocalFeel
import com.schwarckstudio.lionfitness.wear.ui.Look
import com.schwarckstudio.lionfitness.wear.ui.Rolling
import com.schwarckstudio.lionfitness.wear.ui.RollingPill
import com.schwarckstudio.lionfitness.wear.ui.Say
import com.schwarckstudio.lionfitness.wear.ui.Slate
import com.schwarckstudio.lionfitness.wear.ui.StrongVeil
import com.schwarckstudio.lionfitness.wear.ui.px
import com.schwarckstudio.lionfitness.wear.ui.rememberFeel
import com.schwarckstudio.lionfitness.wear.ui.rolls
import com.schwarckstudio.lionfitness.wear.ui.sizeSaid

/** Qué rutina eligió la persona para cada burbuja. */
private class Picked(context: Context) {
    private val kept = context.getSharedPreferences("bubbles", Context.MODE_PRIVATE)

    operator fun get(bubble: Int): String? = kept.getString(bubble.toString(), null)
    operator fun set(bubble: Int, routine: String?) = kept.edit { if (routine == null) remove(bubble.toString()) else putString(bubble.toString(), routine) }
}

/** Una rutina concreta en la carátula: al tocarla se abre, lista para empezar. Cuál, se elige al ponerla. */
class RoutineComplication : SuspendingComplicationDataSourceService() {
    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val id = Picked(this)[request.complicationInstanceId]
        val routine = (application as WatchApp).store.plan.value?.routines?.find { it.id == id } ?: return dataOf(request.complicationType, nothingYet(this), null)
        return dataOf(request.complicationType, AtAGlance(getString(R.string.start_word), routine.name, "", routine.color, routine.parts, routine.isWoman, routine.isBack), routine)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? = dataOf(type, sample(this), null)

    override fun onComplicationDeactivated(complicationInstanceId: Int) {
        Picked(this)[complicationInstanceId] = null
    }

    private fun dataOf(type: ComplicationType, glance: AtAGlance, routine: WatchRoutine?): ComplicationData? {
        val said = plain("${glance.label}, ${glance.title}")
        val tap = if (routine == null) open() else PendingIntent.getActivity(
            this, routine.id.hashCode(), Intent(this, MainActivity::class.java).putExtra(MainActivity.Routine, routine.id), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return when (type) {
            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(SmallImage.Builder(Icon.createWithBitmap(Painter(this).medal(glance, 120)), SmallImageType.PHOTO).build(), said).setTapAction(tap).build()
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(plain(glance.title.take(7)), said).setMonochromaticImage(lion()).setTapAction(tap).build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(plain(glance.title), said).setTitle(plain(glance.label)).setMonochromaticImage(lion()).setTapAction(tap).build()
            else -> null
        }
    }
}

/** Lo que abre el reloj al poner la burbuja, para elegir la rutina. */
class PickRoutineActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bubble = intent.getIntExtra(ComplicationDataSourceService.EXTRA_CONFIG_COMPLICATION_ID, -1)
        // Si se sale sin elegir, la burbuja no se pone
        setResult(RESULT_CANCELED)
        setContent {
            val plan by (application as WatchApp).store.plan.collectAsStateWithLifecycle()
            CompositionLocalProvider(LocalFeel provides rememberFeel()) {
                Choices(plan?.routines.orEmpty()) { routine ->
                    Picked(this)[bubble] = routine.id
                    setResult(RESULT_OK)
                    finish()
                }
            }
        }
    }
}

@Composable
private fun Choices(routines: List<WatchRoutine>, onPick: (WatchRoutine) -> Unit) = Dial(Look(DefaultAccent), Color.Black) {
    val list = rememberLazyListState()
    Rolling(list) {
        item { Say(stringResource(if (routines.isEmpty()) R.string.none_message else R.string.bubble_which), 27, Modifier.rolls().width(px(360)), lines = 3) }
        items(routines, key = { it.id }) { one -> RollingPill(one.name, one.sizeSaid(), Slate, one.figure, { onPick(one) }, plate = StrongVeil) }
    }
    Clock(with = list)
}
