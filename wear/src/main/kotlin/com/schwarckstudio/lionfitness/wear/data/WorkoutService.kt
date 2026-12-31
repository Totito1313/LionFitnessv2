package com.schwarckstudio.lionfitness.wear.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.wear.ongoing.OngoingActivity
import androidx.wear.ongoing.Status
import com.schwarckstudio.lionfitness.watch.PulseZone
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.wear.MainActivity
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchApp
import kotlin.math.max
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Mantiene el entreno con la pantalla apagada: el reloj no se duerme a mitad de una serie, vibra al acabar el descanso y lo enseña fuera de la app.
 * Vive mientras haya entreno; en pausa, deja dormir al reloj.
 */
class WorkoutService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val app by lazy { application as WatchApp }
    private val store by lazy { app.store }
    private val sounds by lazy { (application as WatchApp).sounds }
    private val awake by lazy { getSystemService(PowerManager::class.java).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "LionFitness:workout") }
    private var following: Job? = null
    private var bell: Job? = null
    private var bellAt = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val isShown = runCatching { ServiceCompat.startForeground(this, Id, notificationOf(store.workout.value), if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH else 0) }.isSuccess
        if (!isShown || store.workout.value == null) {
            leave()
            return START_NOT_STICKY
        }
        if (following == null) following = scope.launch { follow() }
        return START_STICKY
    }

    @OptIn(FlowPreview::class)
    private suspend fun follow() = coroutineScope {
        launch { store.workout.map { it?.takeUnless(WatchWorkout::isPaused)?.restUntil }.distinctUntilChanged().collect(::setBell) }
        launch { store.workout.map { it != null && !it.isPaused }.distinctUntilChanged().collect { if (it) awake.acquire(LongestWorkout) else if (awake.isHeld) awake.release() } }
        // El pulso va con el entreno: empieza, para y termina con él
        launch { combine(store.workout.map { it != null }.distinctUntilChanged(), app.looks.now.map { it.pulse }) { isTraining, isWanted -> isTraining && isWanted }.distinctUntilChanged().collect { if (it) app.heart.start() else app.heart.stop() } }
        launch { store.workout.map { it?.isPaused }.distinctUntilChanged().collect { if (it != null) app.heart.pause(it) } }
        launch { app.heart.beat.filterNotNull().collect { beat ->
            store.workout.value?.let { store.setWorkout(it.beat(beat.beats, beat.at, store.plan.value?.topPulse ?: PulseZone.UsualTop)) }
            app.phone.tellBeat(beat)
        } }
        // Girar el bisel cambia el peso muchas veces por segundo: se enseña donde se para
        launch { store.workout.debounce(300).collect { if (it == null) leave() else getSystemService(NotificationManager::class.java).notify(Id, notificationOf(it)) } }
    }

    /** Suena cuando se cumple el descanso. Si lo da por acabado la pantalla justo a la vez, suena igual. */
    private fun setBell(until: Long?) {
        if (until == null && bellAt != 0L && System.currentTimeMillis() >= bellAt - 300) ring()
        bell?.cancel()
        bellAt = until ?: 0
        if (until != null) bell = scope.launch {
            // Los tres últimos segundos se notan: da tiempo a ponerse en posición
            for (left in 3 downTo 1) {
                delay(max(0, until - left * 1_000L - System.currentTimeMillis()))
                if (until - System.currentTimeMillis() > left * 1_000L - 500) {
                    nudge()
                    sounds.play(Sounds.Kind.Tick)
                }
            }
            delay(max(0, until - System.currentTimeMillis()))
            bellAt = 0
            ring()
        }
    }

    private fun ring() {
        buzz(RestOver)
        sounds.play(Sounds.Kind.RestOver)
    }

    private fun notificationOf(workout: WatchWorkout?): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(Channel, getString(R.string.workout_channel), NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val builder = NotificationCompat.Builder(this, Channel).setSmallIcon(R.drawable.ic_stat_lion).setCategory(NotificationCompat.CATEGORY_WORKOUT).setOngoing(true).setOnlyAlertOnce(true).setContentIntent(open)
            .setContentTitle(workout?.exercise?.name ?: workout?.name ?: getString(R.string.app_name))
        if (workout == null) return builder.build()
        val now = System.currentTimeMillis()
        val until = workout.restUntil?.takeIf { it > now && !workout.isPaused }
        val at = workout.now
        val where = if (at == null) getString(R.string.workout_done, workout.name) else getString(R.string.set_of, at.set + 1, workout.exercises[at.exercise].sets.size)
        builder.setContentText(where).setColor(workout.color).setRequestPromotedOngoing(true)
        if (until != null) builder.setUsesChronometer(true).setChronometerCountDown(true).setWhen(until) else if (!workout.isPaused) builder.setUsesChronometer(true).setWhen(now - workout.seconds(now) * 1000)

        // Las horas de aquí se cuentan desde que se encendió el reloj
        val sinceBoot = SystemClock.elapsedRealtime()
        val began = sinceBoot - workout.seconds(now) * 1000
        val status = Status.Builder().addTemplate("#what# #time#").addPart("what", Status.TextPart(getString(if (until != null) R.string.resting else R.string.training))).addPart(
            "time", if (until != null) Status.TimerPart(sinceBoot + until - now) else if (workout.isPaused) Status.StopwatchPart(began, sinceBoot) else Status.StopwatchPart(began)
        ).build()
        OngoingActivity.Builder(this, Id, builder).setStaticIcon(R.drawable.ic_stat_lion).setTouchIntent(open).setStatus(status).build().apply(this)
        return builder.build()
    }

    private fun leave() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        app.scope.launch { app.heart.stop() }
        scope.cancel()
        if (awake.isHeld) awake.release()
        super.onDestroy()
    }

    companion object {
        private const val Channel = "workout"
        private const val Id = 1
        /** Un tope, por si algo se queda colgado: nadie entrena tanto. */
        private const val LongestWorkout = 5 * 3_600_000L

        /** Solo desde la app a la vista: Android no deja empezarlo desde atrás. */
        fun start(context: Context) = runCatching { ContextCompat.startForegroundService(context, Intent(context, WorkoutService::class.java)) }.let { }
    }
}

/** Tres toques, el último largo: se acabó el descanso. */
val RestOver = longArrayOf(0, 180, 90, 180, 90, 320)
/** Dos toques: se llegó al tiempo que se pedía. */
val GoalReached = longArrayOf(0, 180, 90, 320)

/** Como una alarma: tiene que notarse también con el reloj en silencio. */
fun Context.buzz(pattern: LongArray) {
    val vibrator = getSystemService(Vibrator::class.java) ?: return
    val effect = VibrationEffect.createWaveform(pattern, -1)
    if (Build.VERSION.SDK_INT >= 33) vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM)) else vibrator.vibrate(effect)
}

/** Un toque suelto y firme, que se nota con la mancuerna en la mano y también con la pantalla apagada. */
fun Context.nudge() {
    val vibrator = getSystemService(Vibrator::class.java) ?: return
    val effect = VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
    if (Build.VERSION.SDK_INT >= 33) vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM)) else vibrator.vibrate(effect)
}
