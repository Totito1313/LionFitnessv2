package com.schwarckstudio.lionfitness.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.domain.logic.LiveMoment
import com.schwarckstudio.lionfitness.domain.logic.LivePlan
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.ui.components.exercises.loadBody
import com.schwarckstudio.lionfitness.util.AppLanguage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Mantiene vivo el entrenamiento con la app en segundo plano y la pantalla apagada: la notificación
 * con la serie que toca, el descanso y su aviso. Se cierra solo cuando el entrenamiento termina.
 */
@AndroidEntryPoint
class ActiveWorkoutService : Service() {

    @Inject lateinit var manager: ActiveWorkoutManager
    @Inject lateinit var restAlert: RestAlert
    @Inject lateinit var settings: SettingsRepository
    @Inject lateinit var routines: RoutinesRepository
    @Inject lateinit var users: UserRepository
    @Inject lateinit var live: LiveLink

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var notification: WorkoutNotification
    private var wakeLock: PowerManager.WakeLock? = null
    private var isWatching = false

    /** Lo último que se supo de cómo enseñarla: cada botón la vuelve a publicar, y sin esto saldría un instante con otra forma. */
    private var plan = LivePlan()
    private var colors = emptyMap<String, String>()

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(AppLanguage.wrap(newBase))

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        notification = WorkoutNotification(this)
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "lionfitness:rest").apply { setReferenceCounted(false) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!goToForeground()) return START_NOT_STICKY
        watch()
        when (intent?.action) {
            ACTION_COMPLETE -> manager.completeNextSet()
            ACTION_TOGGLE_PAUSE -> manager.pauseWorkout()
            ACTION_SKIP_REST -> manager.cancelRestTimer()
            ACTION_MORE_REST -> manager.addRestTime(15)
        }
        return START_STICKY
    }

    /** Si Android no lo permite (lo reinició él, con la app cerrada), el entrenamiento espera a que se abra la app. */
    private fun goToForeground(): Boolean = try {
        startForeground(WorkoutNotification.ID, manager.state.value.let { notification.build(it, plan, it.routineId?.let(colors::get)) }, ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH)
        true
    } catch (e: RuntimeException) {
        Log.w("ActiveWorkoutService", "Could not go to the foreground", e)
        stopSelf()
        false
    }

    private fun watch() {
        if (isWatching) return
        isWatching = true
        scope.launch {
            // Si el sistema reinició la app, el entrenamiento está en el archivo y no en memoria
            manager.restore()
            live.start()
            launch {
                val form = combine(settings.bodyForm, users.profile) { chosen, profile -> BodyForm.of(chosen, profile.gender) }.first()
                withContext(Dispatchers.Default) { loadBody(form) }
                notification.pictures = LivePictures(this@ActiveWorkoutService, form)
                combine(manager.state.map { WorkoutNotification.key(it) }.distinctUntilChanged(), settings.livePlan.map(LivePlan::read), routines.routineColors) { _, plan, colors -> plan to colors }.collectLatest { (chosen, own) ->
                    plan = chosen
                    colors = own
                    // La barra del descanso no la mueve el sistema: se la vuelve a publicar cada poco mientras dure
                    do {
                        val state = manager.state.value
                        if (!state.isActive) return@collectLatest stop()
                        notification.show(state, plan, state.routineId?.let(colors::get))
                        val moment = LiveMoment.of(state.isRestTimerRunning, state.isPaused)
                        val again = moment == LiveMoment.Resting && plan[moment] == LiveLook.Filling
                        if (again) delay(FILL_EVERY)
                    } while (again)
                }
            }
            launch {
                manager.state.map { if (it.isRestTimerRunning) it.restEndsAt else it.intervalEndsAt }.distinctUntilChanged().collect { endsAt ->
                    val left = (endsAt ?: 0) - System.currentTimeMillis()
                    if (left > 0) wakeLock?.acquire(left + 5_000) else releaseWakeLock()
                }
            }
            launch {
                var cued = manager.state.value.intervalCues
                manager.state.map { it.intervalCues }.distinctUntilChanged().collect {
                    if (it > cued) restAlert.cue()
                    cued = it
                }
            }
            var announced = manager.state.value.restsFinished
            manager.state.map { it.restsFinished }.distinctUntilChanged().collect {
                if (it > announced) restAlert.play()
                announced = it
            }
        }
    }

    private fun stop() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) it.release() }
    }

    override fun onDestroy() {
        scope.cancel()
        releaseWakeLock()
        super.onDestroy()
    }

    companion object {
        /** Con menos, el teléfono empieza a saltarse publicaciones. */
        private const val FILL_EVERY = 2_000L

        const val ACTION_COMPLETE = "complete"
        const val ACTION_TOGGLE_PAUSE = "toggle_pause"
        const val ACTION_SKIP_REST = "skip_rest"
        const val ACTION_MORE_REST = "more_rest"

        /** Con la app abierta: Android no deja arrancarlo desde el fondo. */
        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, ActiveWorkoutService::class.java))
            } catch (e: IllegalStateException) {
                Log.w("ActiveWorkoutService", "Could not start", e)
            }
        }
    }
}
