package com.schwarckstudio.lionfitness.service

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpSize
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.PhoneGlance
import com.schwarckstudio.lionfitness.ui.components.phone.PillArt
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Un widget de la pantalla de inicio del teléfono. Lo que enseña lo pinta [PhoneSurfaces]; aquí solo se le avisa de que hace falta. */
abstract class PhoneWidget : AppWidgetProvider() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Needs {
        fun surfaces(): PhoneSurfaces
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEW_DAY) refresh(context)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refresh(context)

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) = refresh(context)

    private fun refresh(context: Context) {
        val surfaces = EntryPointAccessors.fromApplication(context.applicationContext, Needs::class.java).surfaces()
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                surfaces.refresh()
            } finally {
                pending?.finish()
            }
        }
    }

    companion object {
        /** Pasó la medianoche: «mañana» ya es «hoy». */
        const val ACTION_NEW_DAY = "com.schwarckstudio.lionfitness.NEW_DAY"
    }
}

/** «Lo que toca». El teléfono guarda el nombre de la clase de cada widget puesto: no se cambia. */
class NextWorkoutWidget : PhoneWidget()

/** «Tu semana». El nombre tampoco se cambia, ni el de los de abajo. */
class TrainingWeekWidget : PhoneWidget()

/** Los kilos de la semana. */
class KilosWidget : PhoneWidget()

/** Cómo va la fuerza. */
class StrengthWidget : PhoneWidget()

/** El cuerpo, con lo trabajado esta semana. */
class MusclesWidget : PhoneWidget()

/** El mes, día a día. */
class MonthWidget : PhoneWidget()

/** Las semanas seguidas. */
class StreakWidget : PhoneWidget()

/** La última marca superada. */
class RecordWidget : PhoneWidget()

/** Los que solo cuentan algo: qué clase los lleva, cómo se llaman, adónde llevan y cómo se pintan. */
enum class PhonePiece(val widget: Class<out PhoneWidget>, @StringRes val title: Int, @StringRes val note: Int, val icon: ImageVector, val door: Door, val paint: PillArt.(PhoneGlance, DpSize) -> ImageBitmap) {
    Week(TrainingWeekWidget::class.java, R.string.phone_week, R.string.phone_week_note, UiIcons.Calendar, Door.Week, PillArt::week),
    Kilos(KilosWidget::class.java, R.string.phone_kilos, R.string.phone_kilos_note, UiIcons.Barbell, Door.Progress, PillArt::kilos),
    Strength(StrengthWidget::class.java, R.string.phone_strength, R.string.phone_strength_note, UiIcons.Trend, Door.Progress, PillArt::strength),
    Muscles(MusclesWidget::class.java, R.string.phone_muscles, R.string.phone_muscles_note, UiIcons.Target, Door.Muscles, PillArt::muscles),
    Month(MonthWidget::class.java, R.string.phone_month, R.string.phone_month_note, UiIcons.History, Door.Week, PillArt::month),
    Streak(StreakWidget::class.java, R.string.phone_streak_title, R.string.phone_streak_note, UiIcons.Flame, Door.Progress, PillArt::streak),
    Record(RecordWidget::class.java, R.string.phone_record, R.string.phone_record_note, UiIcons.Trophy, Door.Progress, PillArt::record)
}
