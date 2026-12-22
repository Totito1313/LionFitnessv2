package com.schwarckstudio.lionfitness.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Bundle
import com.schwarckstudio.lionfitness.MainActivity
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.NextSet
import com.schwarckstudio.lionfitness.domain.logic.WorkoutOrder
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.util.toLocalText

/**
 * La notificación del entrenamiento en curso: qué serie toca, cuánto queda de descanso, y los botones
 * para seguir sin desbloquear el teléfono. Los relojes los mueve el sistema, así que solo se
 * actualiza cuando algo cambia. En Android 16 pide ser una actividad en vivo.
 */
class WorkoutNotification(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    init {
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW).apply {
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
        )
    }

    fun show(state: ActiveWorkoutState) = manager.notify(ID, build(state))

    fun build(state: ActiveWorkoutState): Notification {
        val next = WorkoutOrder.next(state.exercises)
        val nextText = next?.let(::describe)
        val builder = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_workout)
            .setColor(context.getColor(R.color.notification_accent))
            .setCategory(Notification.CATEGORY_WORKOUT)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior()
            .setContentIntent(openWorkout())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSubText(state.routineName.ifBlank { null })
            .addExtras(Bundle().apply { putBoolean(REQUEST_PROMOTED_ONGOING, true) })
        when {
            state.isPaused -> builder
                .setContentTitle(context.getString(R.string.notif_paused))
                .setContentText(nextText)
                .setShowWhen(false)
                .addAction(action(R.string.notif_resume, ActiveWorkoutService.ACTION_TOGGLE_PAUSE))
            state.isRestTimerRunning -> builder
                .setContentTitle(context.getString(R.string.notif_rest))
                .setContentText(nextText?.let { context.getString(R.string.notif_next, it) })
                .clock(state.restEndsAt, countDown = true)
                .addAction(action(R.string.notif_more_rest, ActiveWorkoutService.ACTION_MORE_REST))
                .addAction(action(R.string.notif_skip_rest, ActiveWorkoutService.ACTION_SKIP_REST))
            else -> {
                builder
                    .setContentTitle(next?.exercise?.exerciseName ?: context.getString(if (state.completedSets > 0) R.string.notif_all_done else R.string.notif_training))
                    .setContentText(next?.let(::describeSet))
                    .clock(System.currentTimeMillis() - state.liveStats.durationSeconds * 1000, countDown = false)
                if (next != null && next.set.repsToLog > 0) builder.addAction(action(R.string.notif_set_done, ActiveWorkoutService.ACTION_COMPLETE))
                builder.addAction(action(R.string.notif_pause, ActiveWorkoutService.ACTION_TOGGLE_PAUSE))
            }
        }
        return builder.build()
    }

    /** "Press de banca · Serie 2 de 4 · 62,5 kg × 8-12" */
    private fun describe(next: NextSet): String = listOf(next.exercise.exerciseName, describeSet(next)).joinToString(" · ")

    private fun describeSet(next: NextSet): String {
        val number = context.getString(R.string.train_set_of, next.index + 1, next.exercise.sets.size)
        val locale = context.resources.configuration.locales[0]
        val reps = next.set.reps?.toString() ?: next.set.targetReps ?: next.set.previousReps?.toString()
        val weight = next.set.weightToLog.takeIf { it > 0 }?.let { "${it.toLocalText(locale)} kg" }
        val plan = when {
            reps != null && weight != null -> "$weight × $reps"
            reps != null -> context.getString(R.string.train_reps_target, reps)
            else -> weight
        }
        return listOfNotNull(number, plan).joinToString(" · ")
    }

    private fun Notification.Builder.clock(at: Long, countDown: Boolean) =
        setWhen(at).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(countDown)

    private fun Notification.Builder.setForegroundServiceBehavior() = apply {
        if (android.os.Build.VERSION.SDK_INT >= 31) setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
    }

    private fun openWorkout(): PendingIntent = PendingIntent.getActivity(
        context, 0,
        Intent(context, MainActivity::class.java).setAction(MainActivity.ACTION_OPEN_WORKOUT)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun action(label: Int, action: String): Notification.Action = Notification.Action.Builder(
        Icon.createWithResource(context, R.drawable.ic_stat_workout),
        context.getString(label),
        PendingIntent.getService(
            context, 0, Intent(context, ActiveWorkoutService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    ).build()

    /** Lo que, al cambiar, obliga a volver a publicarla. Los segundos no están: los cuenta el sistema. */
    data class Key(
        val isActive: Boolean, val isPaused: Boolean, val restEndsAt: Long?, val name: String,
        val exercise: String?, val index: Int?, val sets: Int?, val weight: Double?, val reps: String?
    )

    companion object {
        const val ID = 101
        private const val CHANNEL = "active_workout_channel"

        /** Lo que hace setRequestPromotedOngoing(), que el SDK con el que se compila aún no trae. */
        private const val REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing"

        fun key(state: ActiveWorkoutState): Key {
            val next = WorkoutOrder.next(state.exercises)
            return Key(
                state.isActive, state.isPaused, state.restEndsAt.takeIf { state.isRestTimerRunning }, state.routineName,
                next?.exercise?.exerciseName, next?.index, next?.exercise?.sets?.size, next?.set?.weightToLog,
                next?.set?.let { it.reps?.toString() ?: it.targetReps }
            )
        }
    }
}
