package com.schwarckstudio.lionfitness.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.schwarckstudio.lionfitness.MainActivity
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.GymException
import com.schwarckstudio.lionfitness.data.repository.GymRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.GymAlert
import com.schwarckstudio.lionfitness.domain.logic.gymAlerts
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

/**
 * Dos veces al día pregunta a los gimnasios de la persona si hay algo nuevo, les pone al día lo que quiso enseñarles y avisa de lo que toque: un anuncio, o que se acaba la membresía. Sin
 * conexión avisa igual de lo que ya sabía. A quien no va a ningún gimnasio no le corre nada.
 */
class GymWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Needs {
        fun gyms(): GymRepository
        fun settings(): SettingsRepository
    }

    override suspend fun doWork(): Result {
        val needs = EntryPointAccessors.fromApplication<Needs>(applicationContext)
        val repository = needs.gyms()
        val settings = needs.settings()
        try {
            repository.refresh()
            repository.sendShares()
        } catch (e: GymException) {
            // Mañana será otro día: lo guardado basta para avisar del vencimiento
        }
        val gyms = repository.gyms.first()
        val told = settings.gymTold.first()
        val alerts = gymAlerts(gyms, told, settings.gymsMuted.first(), Instant.now(), LocalDate.now())
        alerts.forEach { show(applicationContext, it) }
        if (alerts.isNotEmpty()) settings.setGymTold(alerts.map { it.key }.toSet())
        if (gyms.isEmpty()) WorkManager.getInstance(applicationContext).cancelUniqueWork(NAME)
        return Result.success()
    }

    companion object {
        private const val NAME = "gyms"
        private const val MEMBERSHIP = "gym_membership"
        private const val NEWS = "gym_news"

        /** Con el primer gimnasio empieza; se puede llamar las veces que sea. */
        fun follow(context: Context) = WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NAME, ExistingPeriodicWorkPolicy.KEEP, PeriodicWorkRequestBuilder<GymWorker>(12, TimeUnit.HOURS).setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED, requiresBatteryNotLow = true)).build()
        )

        /** Al abrir la app, para no esperar medio día por un aviso. Como mucho una vez cada tres horas. */
        fun look(context: Context) {
            val now = SystemClock.elapsedRealtime()
            if (lastLook != 0L && now - lastLook < LOOK_AGAIN) return
            lastLook = now
            WorkManager.getInstance(context).enqueueUniqueWork("$NAME-now", ExistingWorkPolicy.KEEP, OneTimeWorkRequestBuilder<GymWorker>().setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED)).build())
        }

        private const val LOOK_AGAIN = 3 * 60 * 60_000L
        private var lastLook = 0L

        private fun show(context: Context, alert: GymAlert) {
            val words = AppLanguage.wrap(context)
            val manager = context.getSystemService(NotificationManager::class.java)
            // Dos canales: se pueden callar los anuncios sin perder el aviso de que se acaba
            manager.createNotificationChannel(NotificationChannel(MEMBERSHIP, words.getString(R.string.gym_channel_membership), NotificationManager.IMPORTANCE_DEFAULT))
            manager.createNotificationChannel(NotificationChannel(NEWS, words.getString(R.string.gym_channel_news), NotificationManager.IMPORTANCE_DEFAULT))
            val (gymId, title, text) = when (alert) {
                is GymAlert.Ending -> Triple(alert.gymId, if (alert.daysLeft == 0) words.getString(R.string.gym_ends_today) else words.resources.getQuantityString(R.plurals.gym_ends_in, alert.daysLeft, alert.daysLeft), alert.gymName)
                is GymAlert.Ended -> Triple(alert.gymId, words.getString(R.string.gym_ended), alert.gymName)
                is GymAlert.Posted -> Triple(alert.gymId, alert.post.title, listOfNotNull(alert.gymName, alert.post.body).joinToString(". "))
            }
            val open = Intent(context, MainActivity::class.java).setAction(MainActivity.ACTION_OPEN_GYM).putExtra(MainActivity.GYM, gymId).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            val id = alert.key.hashCode()
            manager.notify(
                alert.key, id, Notification.Builder(context, if (alert is GymAlert.Posted) NEWS else MEMBERSHIP).setSmallIcon(R.drawable.ic_stat_workout).setColor(context.getColor(R.color.notification_accent))
                    .setCategory(if (alert is GymAlert.Posted) Notification.CATEGORY_SOCIAL else Notification.CATEGORY_REMINDER).setContentTitle(title).setContentText(text).setStyle(Notification.BigTextStyle().bigText(text))
                    .setContentIntent(PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).setAutoCancel(true).build()
            )
        }
    }
}
