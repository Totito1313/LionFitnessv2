package com.schwarckstudio.lionfitness.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.schwarckstudio.lionfitness.MainActivity
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.nextRing
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * El aviso de los días de entreno. Suena una vez al día a la hora que se eligió, y solo si el plan pone algo hoy y aún no se ha hecho:
 * los días de descanso no molesta.
 */
@Singleton
class TrainingReminder @Inject constructor(@ApplicationContext private val context: Context, private val settings: SettingsRepository, private val getPlans: GetPlansUseCase) {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    /** Pone la próxima alarma, o la quita si se apagó. */
    suspend fun schedule() {
        val minutes = settings.reminder.first() ?: return alarms.cancel(ring())
        val at = nextRing(LocalDateTime.now(), minutes).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        // Sin exigir el minuto exacto: unos pocos de más dan igual, y así no hay que pedir otro permiso
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, ring())
    }

    suspend fun remind() {
        if (settings.reminder.first() == null) return
        getPlans().first().next?.takeIf { it.daysAhead == 0 }?.let { show(it.what) }
    }

    private fun show(routine: RoutineLook) {
        val words = AppLanguage.wrap(context)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, words.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT))
        val exercises = words.resources.getQuantityString(R.plurals.detail_exercises, routine.exercises.size, routine.exercises.size)
        val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        manager.notify(
            ID, Notification.Builder(context, CHANNEL).setSmallIcon(R.drawable.ic_stat_lion).setColor(context.getColor(R.color.notification_accent)).setCategory(Notification.CATEGORY_REMINDER)
                .setContentTitle(words.getString(R.string.reminder_today, routine.name)).setContentText(listOfNotNull("${routine.minutes} min".takeIf { routine.minutes > 0 }, exercises).joinToString(", "))
                .setContentIntent(PendingIntent.getActivity(context, ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).setAutoCancel(true).build()
        )
    }

    private fun ring(): PendingIntent =
        PendingIntent.getBroadcast(context, 0, Intent(context, ReminderReceiver::class.java).setAction(ACTION_RING), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    companion object {
        const val ACTION_RING = "com.schwarckstudio.lionfitness.REMIND"
        private const val CHANNEL = "training_days"
        private const val ID = 7
    }
}

/** Suena la alarma, o el teléfono se reinició o cambió de hora y hay que volver a ponerla. */
class ReminderReceiver : BroadcastReceiver() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Needs {
        fun reminder(): TrainingReminder
        fun supplements(): SupplementReminder
        fun surfaces(): PhoneSurfaces
    }

    override fun onReceive(context: Context, intent: Intent) {
        val needs = EntryPointAccessors.fromApplication(context.applicationContext, Needs::class.java)
        val reminder = needs.reminder()
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                when (intent.action) {
                    TrainingReminder.ACTION_RING -> reminder.remind()
                    // Avisa y pone la siguiente en schedule(), aquí abajo
                    SupplementReminder.ACTION_RING -> Unit
                    SupplementReminder.ACTION_TAKEN -> needs.supplements().take(intent)
                    // Otro día u otra hora: lo de fuera de la app también cambia
                    else -> needs.surfaces().refresh()
                }
                reminder.schedule()
                needs.supplements().schedule()
            } finally {
                pending.finish()
            }
        }
    }
}
