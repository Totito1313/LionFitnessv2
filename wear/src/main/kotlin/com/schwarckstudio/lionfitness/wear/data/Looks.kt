package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import androidx.core.net.toUri
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.watch.SetLook
import com.schwarckstudio.lionfitness.watch.ShelfLook
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchLooks
import com.schwarckstudio.lionfitness.watch.WatchPaths
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.SerializationException

/** Los ajustes del reloj. Se cambian aquí o en el teléfono, y vale el último cambio. */
class Looks(context: Context, private val scope: CoroutineScope) {
    private val data = Wearable.getDataClient(context)
    private val kept = context.getSharedPreferences("looks", Context.MODE_PRIVATE)
    private val _now = MutableStateFlow(read(kept.getString(All, null)) ?: older(context))
    val now: StateFlow<WatchLooks> = _now.asStateFlow()

    /** Lo cambia la persona en el reloj. */
    fun use(looks: WatchLooks) {
        val next = looks.copy(stamp = System.currentTimeMillis())
        keep(next)
        scope.launch {
            try {
                data.putDataItem(PutDataRequest.create(WatchPaths.LOOKS_WATCH).setData(WatchJson.encodeToString(WatchLooks.serializer(), next).encodeToByteArray()).setUrgent()).await()
            } catch (problem: ApiException) {
                Log.i("Looks", "Sin contárselo al teléfono: ${problem.statusCode}")
            }
        }
    }

    /** Llega del teléfono. */
    fun hear(bytes: ByteArray) {
        val next = _now.value.newer(read(bytes.decodeToString()))
        if (next != _now.value) keep(next)
    }

    /** Lo que se cambió en el teléfono con la app del reloj cerrada. */
    suspend fun catchUp() = try {
        val items = data.getDataItems("wear://*${WatchPaths.LOOKS_PHONE}".toUri()).await()
        try { items.forEach { item -> item.data?.let(::hear) } } finally { items.release() }
    } catch (problem: ApiException) {
        Log.i("Looks", "Sin teléfono: ${problem.statusCode}")
        Unit
    }

    private fun keep(looks: WatchLooks) {
        kept.edit { putString(All, WatchJson.encodeToString(WatchLooks.serializer(), looks)) }
        _now.value = looks
    }

    private fun read(text: String?): WatchLooks? = try { text?.let { WatchJson.decodeFromString(WatchLooks.serializer(), it) } } catch (_: SerializationException) { null }

    /** Lo que se eligió antes de que los ajustes fueran en una sola pieza. */
    private fun older(context: Context) = WatchLooks(
        set = SetLook.entries.find { it.name == kept.getString("set", null) } ?: SetLook.Body, shelf = ShelfLook.entries.find { it.name == kept.getString("shelf", null) } ?: ShelfLook.Cards,
        countsReps = kept.getBoolean("counts", true), advances = kept.getBoolean("advances", false), sounds = context.getSharedPreferences("feel", Context.MODE_PRIVATE).getBoolean("sounds", true)
    )

    private companion object { const val All = "all" }
}
