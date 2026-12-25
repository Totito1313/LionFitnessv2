package com.schwarckstudio.lionfitness.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import com.schwarckstudio.lionfitness.MainActivity
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.LiveDoor
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.domain.logic.LiveMoment
import com.schwarckstudio.lionfitness.domain.logic.LivePlan
import com.schwarckstudio.lionfitness.domain.logic.NextSet
import com.schwarckstudio.lionfitness.domain.logic.WorkoutOrder
import com.schwarckstudio.lionfitness.domain.logic.liveStretches
import com.schwarckstudio.lionfitness.domain.logic.shortNames
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.distanceText
import com.schwarckstudio.lionfitness.util.planText
import com.schwarckstudio.lionfitness.util.weightNumber
import java.time.Instant

/**
 * La notificación del entrenamiento en curso: qué serie toca, cuánto queda de descanso, y los botones
 * para seguir sin desbloquear el teléfono. Los relojes los mueve el sistema, así que solo se
 * actualiza cuando algo cambia. En Android 16 pide ser una actividad en vivo, y [LivePlan] dice qué forma toma en cada momento.
 */
class WorkoutNotification(private val context: Context, private val isDemo: Boolean = false) {
    /** Los dibujos; null si aún no se han leído los trazos del cuerpo. */
    var pictures: LivePictures? = null

    private val manager = context.getSystemService(NotificationManager::class.java)

    init {
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW).apply {
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
        )
    }

    fun show(state: ActiveWorkoutState, plan: LivePlan = LivePlan(), own: String? = null, id: Int = ID) = manager.notify(id, build(state, plan, own))

    fun build(state: ActiveWorkoutState, plan: LivePlan = LivePlan(), own: String? = null): Notification {
        val next = state.next
        val nextText = next?.let { describe(it, state) }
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
            .addExtras(Bundle().apply {
                putBoolean(Notification.EXTRA_REQUEST_PROMOTED_ONGOING, true)
                // Samsung solo saca arriba las apps de su lista o lo que lleve esta marca, que él firma como «Gemini Intelligence». No está
                // documentada: si un día deja de leerla, se queda dentro de la barra. Con su interruptor encendido sale sin ella, a nuestro nombre
                if (plan.forcesChip && context.liveDoor() != LiveDoor.Open) putBoolean(SAMSUNG_CHIP, true)
            })
        when {
            state.isPaused -> builder
                .setContentTitle(context.getString(R.string.notif_paused))
                .setContentText(nextText)
                .setShowWhen(false)
                .addAction(action(R.string.notif_resume, ActiveWorkoutService.ACTION_TOGGLE_PAUSE))
            state.isRestTimerRunning -> builder
                .setContentTitle(titled(context.getString(R.string.notif_rest)))
                .setContentText(nextText?.let { context.getString(R.string.notif_next, it) })
                .clock(state.restEndsAt, countDown = true)
                .addAction(action(R.string.notif_more_rest, ActiveWorkoutService.ACTION_MORE_REST))
                .addAction(action(R.string.notif_skip_rest, ActiveWorkoutService.ACTION_SKIP_REST))
            else -> {
                builder
                    .setContentTitle(titled(next?.exercise?.exerciseName ?: context.getString(if (state.completedSets > 0) R.string.notif_all_done else R.string.notif_training)))
                    .setContentText(next?.let(::describeSet))
                    .clock(System.currentTimeMillis() - state.liveStats.durationSeconds * 1000, countDown = false)
                if (next != null && !next.mark.isEmpty) builder.addAction(action(R.string.notif_set_done, ActiveWorkoutService.ACTION_COMPLETE))
                builder.addAction(action(R.string.notif_pause, ActiveWorkoutService.ACTION_TOGGLE_PAUSE))
            }
        }
        if (state.isActive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) dress(builder, state, next, plan, own)
        return builder.build()
    }

    /** La forma que se eligió para este momento. Lo que este teléfono no sepa enseñar se queda en la que más se le parece. */
    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    private fun dress(builder: Notification.Builder, state: ActiveWorkoutState, next: NextSet?, plan: LivePlan, own: String?) {
        val moment = LiveMoment.of(state.isRestTimerRunning, state.isPaused)
        val isResting = moment == LiveMoment.Resting
        val look = plan[moment]
        if (next == null) return
        val pictures = pictures
        val color = pictures?.colorOf(state, own) ?: context.getColor(R.color.notification_accent)
        val medal = pictures?.medal(next.exercise, color)
        // El color es de la rutina, no de la forma: al pasar de una a otra no salta
        builder.setColor(color)
        if (look == LiveLook.Clock) return
        // En la barra de estado cabe muy poco: por qué serie se va. Descansando manda el reloj
        if (!isResting && !state.isPaused) builder.setShortCriticalText("${next.index + 1}/${next.exercise.sets.size}")
        when {
            look == LiveLook.Muscle -> {
                builder.setLargeIcon(medal)
                val then = WorkoutOrder.arranged(state.exercises, next.exercise.exerciseId).firstOrNull { !it.isCompleted && it.exerciseId != next.exercise.exerciseId }
                // Con el título ocupado por el descanso o la pausa, el ejercicio se dice aquí
                val lines = listOfNotNull(if (isResting || state.isPaused) describe(next, state) else describeSet(next), then?.let { context.getString(R.string.notif_then, it.exerciseName) })
                builder.setStyle(Notification.BigTextStyle().bigText(lines.joinToString("\n")))
            }
            look == LiveLook.Figures && Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN -> builder.setLargeIcon(medal).setStyle(figures(state, next, isResting))
            look == LiveLook.Filling && isResting -> builder.setStyle(filling(state, color, medal))
            else -> builder.setStyle(stretches(state, next, color, medal))
        }
    }

    /** Un tramo por ejercicio, tan largo como sus series. Lo hecho va entero; lo que falta, apagado. */
    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    private fun stretches(state: ActiveWorkoutState, next: NextSet, color: Int, medal: Icon?): Notification.Style {
        val (stretches, done) = liveStretches(state.exercises, next.exercise.exerciseId)
        return Notification.ProgressStyle().setStyledByProgress(true).setProgress(done * STEP).setProgressTrackerIcon(medal)
            .setProgressSegments(stretches.map { Notification.ProgressStyle.Segment(it.sets * STEP).setColor(color) })
    }

    /** El descanso, que se llena hacia el ejercicio que espera al final. */
    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    private fun filling(state: ActiveWorkoutState, color: Int, medal: Icon?): Notification.Style {
        val total = state.restTimeTotal.coerceAtLeast(1)
        val left = ((state.restEndsAt - System.currentTimeMillis()) / 1000).toInt().coerceIn(0, total)
        return Notification.ProgressStyle().setStyledByProgress(true).setProgress(total - left).setProgressEndIcon(medal)
            .setProgressSegments(listOf(Notification.ProgressStyle.Segment(total).setColor(color)))
    }

    /** Tres cifras: lo que pide la serie, sea peso, tiempo o distancia, y cuál es. Descansando, primero lo que falta. Los relojes los mueve el sistema. */
    @RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
    private fun figures(state: ActiveWorkoutState, next: NextSet, isResting: Boolean): Notification.Style {
        val locale = context.resources.configuration.locales[0]
        fun text(value: String, label: Int, unit: String? = null) = Notification.Metric(Notification.Metric.FixedText(value, unit), context.getString(label))
        val mark = next.mark
        val asked = listOfNotNull(
            mark.weight.takeIf { it > 0 }?.let { text(it.weightNumber(locale), if (isResting) R.string.notif_figure_next else R.string.notif_figure_weight, Units.weight) },
            mark.meters?.takeIf { it > 0 }?.let { text(distanceText(it, locale), R.string.tool_find_distance) },
            mark.seconds?.takeIf { it > 0 }?.let { text(clockText(it.toLong()), R.string.report_time) },
            (next.set.reps?.toString() ?: next.set.targetReps ?: mark.reps.takeIf { it > 0 }?.toString())?.takeIf { next.exercise.measure.hasReps }?.let { text(it, R.string.notif_figure_reps) }
        )
        val style = Notification.MetricStyle()
        if (isResting) style.addMetric(Notification.Metric(Notification.Metric.TimeDifference.forTimer(Instant.ofEpochMilli(state.restEndsAt), Notification.Metric.TimeDifference.FORMAT_CHRONOMETER), context.getString(R.string.notif_rest)))
        asked.take(if (isResting) 1 else 2).forEach(style::addMetric)
        return style.addMetric(text("${next.index + 1}/${next.exercise.sets.size}", R.string.notif_figure_set)).setCriticalMetric(0)
    }

    /** "Press de banca · Serie 2 de 4 · 62,5 kg × 8-12". El nombre va sin el aparato, que con él no cabe en una línea, salvo que haya otro igual. */
    private fun describe(next: NextSet, state: ActiveWorkoutState): String = listOf(shortNames(state.exercises.map { it.exerciseName })[next.exercise.exerciseName] ?: next.exercise.exerciseName, describeSet(next)).joinToString(" · ")

    private fun describeSet(next: NextSet): String {
        val number = context.getString(R.string.train_set_of, next.index + 1, next.exercise.sets.size)
        val locale = context.resources.configuration.locales[0]
        val plan = next.set.planText(next.exercise.measure, locale).ifEmpty { null }
        return listOfNotNull(number, plan).joinToString(" · ")
    }

    /** One UI escribe el reloj pegado al título, sin nada en medio: «Descanso00:07». */
    private fun titled(title: String): String = if (Build.MANUFACTURER.equals("samsung", ignoreCase = true)) "$title\u00A0\u00A0" else title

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
        // En una de muestra los botones están, pero no tocan el entreno que haya en marcha
        if (isDemo) PendingIntent.getBroadcast(context, 0, Intent("${context.packageName}.demo").setPackage(context.packageName), PendingIntent.FLAG_IMMUTABLE)
        else PendingIntent.getService(
            context, 0, Intent(context, ActiveWorkoutService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    ).build()

    /** Lo que, al cambiar, obliga a volver a publicarla. Los segundos no están: los cuenta el sistema. */
    data class Key(
        val isActive: Boolean, val isPaused: Boolean, val restEndsAt: Long?, val name: String,
        val exercise: String?, val index: Int?, val sets: Int?, val mark: Mark?, val target: String?
    )

    companion object {
        internal const val SAMSUNG_CHIP = "android.ongoingActivityNoti.automation"
        const val ID = 101

        /** Lo que mide una serie en la barra: con más, el dibujo que corre por ella no va a saltos. */
        private const val STEP = 10
        private const val CHANNEL = "active_workout_channel"

        fun key(state: ActiveWorkoutState): Key {
            val next = state.next
            return Key(
                state.isActive, state.isPaused, state.restEndsAt.takeIf { state.isRestTimerRunning }, state.routineName,
                next?.exercise?.exerciseName, next?.index, next?.exercise?.sets?.size, next?.mark, next?.set?.targetReps
            )
        }
    }
}
