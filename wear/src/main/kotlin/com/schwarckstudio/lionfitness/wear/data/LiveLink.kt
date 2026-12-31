package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.LiveEnd
import com.schwarckstudio.lionfitness.watch.LiveLedger
import com.schwarckstudio.lionfitness.watch.LiveWorkout
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPaths
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.watch.packed
import com.schwarckstudio.lionfitness.watch.toLive
import com.schwarckstudio.lionfitness.watch.toWatch
import com.schwarckstudio.lionfitness.watch.unpacked
import com.schwarckstudio.lionfitness.watch.yields
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

/** El entreno en marcha, a la vez que en el teléfono: la otra mitad de la pieza del mismo nombre que hay allí. */
class LiveLink(private val context: Context, private val store: WatchStore) {
    /** Lo que terminó en el teléfono, para enseñar su resumen. */
    class Closed(val done: DoneOnWatch, val from: WatchWorkout)

    private val data = Wearable.getDataClient(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val turn = Mutex()
    private val ledger = LiveLedger()
    private var following: Job? = null
    private var ready: Job? = null
    private val _moved = MutableSharedFlow<Unit>(extraBufferCapacity = 16)
    private val _closed = MutableSharedFlow<Closed>(extraBufferCapacity = 4)

    /** El teléfono cambió algo y ya está puesto en el reloj. */
    val moved: SharedFlow<Unit> = _moved.asSharedFlow()
    val closed: SharedFlow<Closed> = _closed.asSharedFlow()

    /** Se puede llamar las veces que haga falta: solo la primera hace algo. */
    fun start() {
        if (following != null) return
        ready = scope.launch { recover() }
        following = scope.launch {
            ready?.join()
            data.addListener { events -> events.filter { it.type == DataEvent.TYPE_CHANGED && it.dataItem.uri.path == WatchPaths.LIVE_PHONE }.mapNotNull { it.dataItem.data?.copyOf() }.lastOrNull()?.let { scope.launch { hear(it) } } }
            store.workout.collectLatest {
                // Girando un número se cuenta donde se para
                delay(TOGETHER)
                turn.withLock { tell() }
            }
        }
    }

    private suspend fun recover() = calmly {
        val mine = read(WatchPaths.LIVE_WATCH)
        val theirs = read(WatchPaths.LIVE_PHONE)
        turn.withLock {
            if (mine != null && mine.end == null && mine.id == store.workout.value?.id) ledger.recall(mine)
            val known = if (mine != null && mine.id == theirs?.id) mine.with(theirs) else theirs
            if (known != null) take(known)
        }
    }

    /** Llega algo del teléfono. Vuelve cuando ya está puesto aquí. */
    suspend fun hear(bytes: ByteArray) {
        val theirs = parse(bytes) ?: return
        start()
        ready?.join()
        calmly { turn.withLock { take(theirs) } }
    }

    private suspend fun take(theirs: LiveWorkout): Unit = withContext(Dispatchers.Main.immediate) {
        val now = System.currentTimeMillis()
        val here = store.workout.value
        if (here?.id == theirs.id) {
            tell()
            val merged = ledger.remote(theirs) ?: return@withContext
            val next = merged.toWatch(here, now)
            when {
                merged.end == LiveEnd.Saved -> {
                    // Ya está en el historial del teléfono: aquí solo queda enseñarlo
                    next.finish(now)?.let { _closed.tryEmit(Closed(it, next)) }
                    store.keepWorkout(null)
                }
                merged.end == LiveEnd.Dropped && (merged.setsDone == 0 || theirs.setsDone > 0) -> store.keepWorkout(null)
                else -> put(next)
            }
            return@withContext
        }
        if (theirs.end != null || now - theirs.touchedAt > FORGOTTEN || store.waiting.value.any { it.id == theirs.id }) return@withContext
        if (ledger.known?.let { it.id == theirs.id && it.end != null } == true || read(WatchPaths.LIVE_WATCH)?.let { it.id == theirs.id && it.end != null } == true) return@withContext
        if (here != null && !yields(told(here), theirs)) return@withContext
        ledger.recall(theirs)
        put(theirs.toWatch(null, now, store.plan.value?.restSeconds ?: 90))
        WorkoutService.start(context)
    }

    private suspend fun put(workout: WatchWorkout) {
        store.setWorkout(workout)
        ledger.applied(told(workout))
        _moved.tryEmit(Unit)
        store.saveWorkout()
    }

    private suspend fun tell() {
        val here = store.workout.value
        val news = when {
            here != null -> ledger.local(told(here))
            ledger.known == null -> null
            else -> ledger.ended(if (store.finishedId == ledger.known?.id) LiveEnd.Saved else LiveEnd.Dropped)
        } ?: return
        calmly { data.putDataItem(PutDataRequest.create(WatchPaths.LIVE_WATCH).setData(packed(WatchJson.encodeToString(LiveWorkout.serializer(), news))).setUrgent()).await() }
    }

    private fun told(workout: WatchWorkout) = workout.toLive(System.currentTimeMillis(), store.plan.value?.routines?.find { it.id == workout.routineId }?.isWoman ?: ledger.known?.isWoman ?: false)

    private suspend fun read(path: String): LiveWorkout? {
        val items = data.getDataItems("wear://*$path".toUri(), DataClient.FILTER_LITERAL).await()
        return try { items.mapNotNull { item -> item.data?.let(::parse) }.maxByOrNull { it.touchedAt } } finally { items.release() }
    }

    private fun parse(bytes: ByteArray): LiveWorkout? = try { WatchJson.decodeFromString(LiveWorkout.serializer(), unpacked(bytes)) } catch (_: SerializationException) { null }

    /** Sin teléfono el reloj entrena igual. */
    private suspend fun calmly(work: suspend () -> Unit) = try {
        work()
    } catch (problem: ApiException) {
        Log.i("LiveLink", "Sin hablar con el teléfono: ${problem.statusCode}")
        Unit
    }

    private companion object {
        const val TOGETHER = 60L
        const val FORGOTTEN = 3 * 3_600_000L
    }
}
