package com.schwarckstudio.lionfitness.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.schwarckstudio.lionfitness.MainActivity
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class ActiveWorkoutService : Service() {

    @Inject
    lateinit var activeWorkoutManager: ActiveWorkoutManager

    private val serviceScope = CoroutineScope(Dispatchers.Main)
    private var stateJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startForegroundService()
            ACTION_STOP -> stopForegroundService()
            ACTION_PAUSE -> activeWorkoutManager.pauseWorkout()
            ACTION_RESUME -> activeWorkoutManager.pauseWorkout() // Toggle
        }
        return START_NOT_STICKY
    }

    private fun startForegroundService() {
        createNotificationChannel()
        
        // Start observing state to update notification
        stateJob?.cancel()
        stateJob = activeWorkoutManager.state.onEach { state ->
            if (!state.isActive) {
                stopForegroundService()
                return@onEach
            }
            updateNotification(state.liveStats.durationSeconds, state.isPaused)
        }.launchIn(serviceScope)

        startForeground(NOTIFICATION_ID, buildNotification("00:00", false))
    }

    private fun stopForegroundService() {
        stopForeground(true)
        stopSelf()
        stateJob?.cancel()
    }

    private fun updateNotification(durationSeconds: Long, isPaused: Boolean) {
        val formattedTime = formatTime(durationSeconds)
        val notification = buildNotification(formattedTime, isPaused)
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(time: String, isPaused: Boolean): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val pauseResumeAction = if (isPaused) {
            NotificationCompat.Action(
                android.R.drawable.ic_media_play, "Reanudar",
                getServicePendingIntent(ACTION_RESUME)
            )
        } else {
            NotificationCompat.Action(
                android.R.drawable.ic_media_pause, "Pausar",
                getServicePendingIntent(ACTION_PAUSE)
            )
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Entrenamiento Activo")
            .setContentText("Tiempo: $time")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Use appropriate icon
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .addAction(pauseResumeAction)
            .setOnlyAlertOnce(true)
            .build()
    }
    
    private fun getServicePendingIntent(action: String): PendingIntent {
        val intent = Intent(this, ActiveWorkoutService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Entrenamiento Activo",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
    
    private fun formatTime(seconds: Long): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%02d:%02d".format(m, s)
    }

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESUME = "ACTION_RESUME"
        
        const val CHANNEL_ID = "active_workout_channel"
        const val NOTIFICATION_ID = 101
    }
}
