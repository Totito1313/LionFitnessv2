package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPaths
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.unpacked
import com.schwarckstudio.lionfitness.wear.WatchApp
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.SerializationException

/** Lo que va y viene del teléfono. Son datos que se quedan: si no está cerca, llegan cuando vuelva. */
class PhoneLink(context: Context, private val store: WatchStore) {
    private val data = Wearable.getDataClient(context)

    /** Al abrir: lo que el teléfono dejó dicho mientras la app no estaba puesta, y otra vez lo que sigue sin entregar. */
    suspend fun catchUp() = calmly {
        val items = data.getDataItems("wear://*${WatchPaths.PLAN}".toUri()).await()
        try { items.forEach { item -> item.data?.let { keepPlan(it) } } } finally { items.release() }
        store.waiting.value.forEach { put(it) }
    }

    suspend fun deliver(done: DoneOnWatch) = calmly { put(done) }

    suspend fun keepPlan(bytes: ByteArray) {
        val plan = try { WatchJson.decodeFromString(WatchPlan.serializer(), unpacked(bytes)) } catch (_: SerializationException) { return }
        store.keepPlan(plan)
    }

    private suspend fun put(done: DoneOnWatch) {
        data.putDataItem(PutDataRequest.create(WatchPaths.done(done.id)).setData(WatchJson.encodeToString(DoneOnWatch.serializer(), done).encodeToByteArray()).setUrgent()).await()
    }

    /** Sin los servicios de Google, o sin teléfono, el reloj sirve igual. */
    private suspend fun calmly(work: suspend () -> Unit) = try {
        work()
    } catch (problem: ApiException) {
        Log.i("PhoneLink", "Sin hablar con el teléfono: ${problem.statusCode}")
        Unit
    }
}

class PhoneListener : WearableListenerService() {
    override fun onDataChanged(events: DataEventBuffer) {
        val app = application as WatchApp
        events.forEach { event ->
            val path = event.dataItem.uri.path.orEmpty()
            when {
                // Se espera a que esté puesto: en cuanto esto acaba, Android puede cerrar la app
                path == WatchPaths.LIVE_PHONE && event.type == DataEvent.TYPE_CHANGED -> event.dataItem.data?.copyOf()?.let { runBlocking { withTimeoutOrNull(10_000) { app.live.hear(it) } } }
                path == WatchPaths.PLAN && event.type == DataEvent.TYPE_CHANGED -> event.dataItem.data?.copyOf()?.let { app.scope.launch { app.phone.keepPlan(it) } }
                path.startsWith("${WatchPaths.DONE}/") && event.type == DataEvent.TYPE_DELETED -> app.scope.launch { app.store.delivered(path.substringAfterLast('/')) }
            }
        }
    }
}
