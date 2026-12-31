package com.schwarckstudio.lionfitness.service

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.domain.usecase.SaveWatchWorkoutUseCase
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPaths
import com.schwarckstudio.lionfitness.watch.unpacked
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.SerializationException

/** Los entrenos terminados en el reloj, de uno en uno. Cada uno se borra cuando ya está en el historial: así sabe el reloj que puede olvidarlo. */
@Singleton
class WatchInbox @Inject constructor(@ApplicationContext context: Context, private val save: SaveWatchWorkoutUseCase, private val live: LiveLink) {
    private val data = Wearable.getDataClient(context)
    private val turn = Mutex()

    suspend fun take(where: Uri, bytes: ByteArray) {
        val done = try { WatchJson.decodeFromString(DoneOnWatch.serializer(), unpacked(bytes)) } catch (_: SerializationException) { return }
        // Si es el que está en marcha aquí, se cierra aquí, con lo que el teléfono sabe de más; si no, se guarda tal como vino
        turn.withLock { if (!live.close(done)) save(done) }
        data.deleteDataItems(where).await()
    }

    /** Lo que llegó y no se terminó de guardar: Android avisa una sola vez de cada uno. */
    suspend fun catchUp() {
        try {
            val items = data.getDataItems("wear://*${WatchPaths.DONE}/".toUri(), DataClient.FILTER_PREFIX).await()
            val waiting = try { items.mapNotNull { item -> item.data?.copyOf()?.let { item.uri to it } } } finally { items.release() }
            waiting.forEach { (where, bytes) -> take(where, bytes) }
        } catch (problem: ApiException) {
            Log.i("WatchInbox", "Sin servicios del reloj: ${problem.statusCode}")
        }
    }
}
