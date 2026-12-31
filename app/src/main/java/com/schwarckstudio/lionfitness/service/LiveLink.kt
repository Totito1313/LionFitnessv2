package com.schwarckstudio.lionfitness.service

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.toActive
import com.schwarckstudio.lionfitness.domain.logic.toLive
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.FinishWorkoutUseCase
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.LiveEnd
import com.schwarckstudio.lionfitness.watch.LiveLedger
import com.schwarckstudio.lionfitness.watch.LiveSet
import com.schwarckstudio.lionfitness.watch.LiveShape
import com.schwarckstudio.lionfitness.watch.LiveWorkout
import com.schwarckstudio.lionfitness.watch.PulseSoFar
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPaths
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.packed
import com.schwarckstudio.lionfitness.watch.unpacked
import com.schwarckstudio.lionfitness.watch.yields
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

/**
 * El entreno en marcha es uno solo en el teléfono y en el reloj. Cada cambio de aquí se le cuenta al momento, y lo que se hace allí aparece aquí: empezar, cada serie, el descanso, la pausa,
 * por dónde se va y el final. Cómo se juntan los dos lo dice [LiveLedger].
 */
@Singleton
class LiveLink @Inject constructor(
    @ApplicationContext private val context: Context, private val manager: ActiveWorkoutManager, private val finish: FinishWorkoutUseCase, private val sync: WatchSync, private val exercises: ExerciseRepository,
    private val workouts: WorkoutRepository, private val settings: SettingsRepository
) {
    private val data = Wearable.getDataClient(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val turn = Mutex()
    private val ledger = LiveLedger()
    private var shapes = emptyMap<String, WatchExercise>()
    private var style: Pair<String?, WatchSync.Style>? = null
    private var following: Job? = null
    private val _closed = MutableStateFlow<Closed?>(null)

    /** Un entreno que se terminó en el reloj, y a qué hora. */
    class Closed(val sessionId: String, val at: Long)

    /** El último, hasta que alguien enseña su resumen. */
    val closed: StateFlow<Closed?> = _closed.asStateFlow()

    private val _shared = MutableStateFlow<String?>(null)

    /** El entreno que el reloj también lleva: ha contestado algo de él. */
    val shared: StateFlow<String?> = _shared.asStateFlow()

    fun closedSeen() {
        _closed.value = null
    }
    private var ready: Job? = null

    /** Se puede llamar las veces que haga falta: solo la primera hace algo. */
    fun start() {
        if (following != null) return
        ready = scope.launch { recover() }
        following = scope.launch {
            ready?.join()
            data.addListener { events -> events.filter { it.type == DataEvent.TYPE_CHANGED && it.dataItem.uri.path == WatchPaths.LIVE_WATCH }.mapNotNull { it.dataItem.data?.copyOf() }.lastOrNull()?.let { scope.launch { hear(it) } } }
            manager.state.map(::Seen).distinctUntilChanged().collectLatest {
                // Dar una serie por hecha son varios cambios seguidos: se cuentan juntos
                delay(TOGETHER)
                turn.withLock { tell() }
            }
        }
    }

    /** Lo que cuenta como un cambio: el segundero no. */
    private data class Seen(val isActive: Boolean, val id: String?, val exercises: List<ActiveWorkoutExercise>, val openId: String?, val isPaused: Boolean, val restEndsAt: Long?) {
        constructor(state: ActiveWorkoutState) : this(state.isActive, state.sessionId, state.exercises, state.openId, state.isPaused, state.restEndsAt.takeIf { state.isRestTimerRunning })
    }

    /** Al abrirse la app: lo que se había contado, y lo que pasó en el reloj mientras estaba cerrada. */
    private suspend fun recover() = calmly {
        manager.restore()
        val mine = read(WatchPaths.LIVE_PHONE)
        val theirs = read(WatchPaths.LIVE_WATCH)
        turn.withLock {
            if (mine != null && mine.end == null && mine.id == manager.state.value.sessionId) ledger.recall(mine)
            // Contado por aquí pero sin rastro en el teléfono: se guardó, se descartó o se perdió al cerrarse. Con lo del reloj se sabe
            val known = if (mine != null && mine.id == theirs?.id) mine.with(theirs) else theirs
            if (known != null) take(known)
        }
    }

    /** Llega algo del reloj. Vuelve cuando ya está puesto aquí. */
    suspend fun hear(bytes: ByteArray) {
        val theirs = parse(bytes) ?: return
        if (!isOn()) return
        start()
        ready?.join()
        calmly { turn.withLock { take(theirs) } }
    }

    private suspend fun take(theirs: LiveWorkout): Unit = withContext(Dispatchers.Main.immediate) {
        val state = manager.state.value
        _shared.value = theirs.id.takeIf { theirs.end == null }
        if (state.isActive && state.sessionId == theirs.id) {
            // Primero lo que se acaba de tocar aquí, para que no se pise
            tell()
            val merged = ledger.remote(theirs) ?: return@withContext
            grow(merged)
            manager.follow(merged)
            when {
                merged.end == LiveEnd.Saved -> {
                    finish()
                    _closed.value = Closed(theirs.id, System.currentTimeMillis())
                }
                // Allí se salió sin nada hecho, pero aquí ya había una serie que no le había llegado: aquí se sigue
                merged.end == LiveEnd.Dropped && (merged.setsDone == 0 || theirs.setsDone > 0) -> manager.cancelWorkout()
                else -> ledger.applied(project(manager.state.value))
            }
            return@withContext
        }
        if (theirs.end != null || System.currentTimeMillis() - theirs.touchedAt > FORGOTTEN || workouts.getSessionWithSets(theirs.id).first() != null) return@withContext
        // Lo cerró el teléfono y el reloj aún no se ha enterado
        if (ledger.known?.let { it.id == theirs.id && it.end != null } == true || read(WatchPaths.LIVE_PHONE)?.let { it.id == theirs.id && it.end != null } == true) return@withContext
        if (state.isActive && !yields(project(state), theirs)) return@withContext
        if (!manager.join(theirs, activeOf(theirs), insteadOf = state.sessionId)) return@withContext
        ledger.recall(theirs)
        ledger.applied(project(manager.state.value))
        // Con la app cerrada Android puede no dejar: el entreno sigue igual, solo que sin su notificación hasta que se abra
        ActiveWorkoutService.start(context)
    }

    /** El entreno terminado del reloj, con todas sus series: es el que manda sobre lo que faltara por llegar. False si no era el que hay en marcha. */
    suspend fun close(done: DoneOnWatch): Boolean {
        start()
        ready?.join()
        return turn.withLock {
            withContext(Dispatchers.Main.immediate) {
                val state = manager.state.value
                if (!state.isActive || state.sessionId != done.id) return@withContext false
                val made = done.sets.map { LiveSet(it.exerciseId, it.number, true, it.weight, it.reps, it.seconds, it.meters, it.rpe, it.at, it.counted, it.pulse) }.associateBy { it.key }
                // Lo que se añadió allí y no llegó a contarse aquí también es del entreno
                grow(project(state).copy(
                    shape = LiveShape(done.sets.groupBy { it.exerciseId }.map { (id, sets) -> WatchExercise(id, "", "", superset = sets.first().superset, sets = sets.map { WatchSet(it.number, it.type) }) }), sets = made.values.toList()
                ))
                val here = project(manager.state.value)
                manager.follow(here.copy(sets = here.sets.map { set -> made[set.key]?.takeIf { !set.isDone } ?: set }))
                if (done.averagePulse > 0) manager.measured(PulseSoFar(done.averagePulse.toLong(), 1, done.topPulse, done.zones.map { it * 1000 }, line = done.line), done.calories)
                finish()
                // Antes de que nadie lo olvide: que conste que se guardó
                tell()
                _closed.value = Closed(done.id, System.currentTimeMillis())
                true
            }
        }
    }

    /** Los ejercicios y las series que se añadieron en el reloj. */
    private suspend fun grow(live: LiveWorkout) {
        val here = manager.state.value.exercises.map { it.exerciseId }.toSet()
        manager.grow(live, activeOf(live.copy(shape = LiveShape(live.shape.exercises.filter { it.id !in here }))))
    }

    /** Con el reloj apagado en Ajustes cada aparato va por su cuenta. */
    private suspend fun isOn() = Module.Watch !in settings.modulesOff.first()

    /** Mira lo de aquí y, si algo cambió, lo cuenta. */
    private suspend fun tell() {
        if (!isOn()) return
        val state = manager.state.value
        val news = when {
            state.isActive -> ledger.local(project(state))
            ledger.known == null -> null
            else -> ledger.ended(if (state.isFinished && state.sessionId == ledger.known?.id) LiveEnd.Saved else LiveEnd.Dropped)
        } ?: return
        calmly { data.putDataItem(PutDataRequest.create(WatchPaths.LIVE_PHONE).setData(packed(WatchJson.encodeToString(LiveWorkout.serializer(), news))).setUrgent()).await() }
    }

    private suspend fun project(state: ActiveWorkoutState): LiveWorkout {
        if (state.exercises.any { it.exerciseId !in shapes }) shapes = sync.shapesOf(state.exercises)
        val own = style?.takeIf { it.first == state.sessionId }?.second ?: sync.styleOf(state.routineId).also { style = state.sessionId to it }
        return state.toLive(System.currentTimeMillis(), own.color, own.isWoman, shapes)
    }

    private suspend fun activeOf(live: LiveWorkout): List<ActiveWorkoutExercise> = live.shape.exercises.mapNotNull { one ->
        exercises.getExerciseById(one.id).first()?.let { exercise -> one.toActive(exercise, live.sets.filter { it.exerciseId == one.id }) }
    }

    private suspend fun read(path: String): LiveWorkout? {
        val items = data.getDataItems("wear://*$path".toUri(), DataClient.FILTER_LITERAL).await()
        return try { items.mapNotNull { item -> item.data?.let(::parse) }.maxByOrNull { it.touchedAt } } finally { items.release() }
    }

    private fun parse(bytes: ByteArray): LiveWorkout? = try { WatchJson.decodeFromString(LiveWorkout.serializer(), unpacked(bytes)) } catch (_: SerializationException) { null }

    /** Sin los servicios del reloj el teléfono entrena igual. */
    private suspend fun calmly(work: suspend () -> Unit) = try {
        work()
    } catch (problem: ApiException) {
        Log.i("LiveLink", "Sin hablar con el reloj: ${problem.statusCode}")
        Unit
    }

    private companion object {
        const val TOGETHER = 40L
        /** Uno que nadie toca en tres horas se quedó olvidado: no se revive en el otro aparato. */
        const val FORGOTTEN = 3 * 3_600_000L
    }
}
