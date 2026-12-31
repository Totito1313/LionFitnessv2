package com.schwarckstudio.lionfitness.service

import android.util.Log
import com.google.android.gms.wearable.CapabilityInfo
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.watch.WatchPaths
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class PhoneWearableListenerService : WearableListenerService() {

    @Inject
    lateinit var companion: WatchCompanion

    @Inject
    lateinit var inbox: WatchInbox

    @Inject
    lateinit var live: LiveLink

    @Inject
    lateinit var sync: WatchSync

    @Inject
    lateinit var settings: SettingsRepository

    /** El pulso, cada pocos segundos mientras se entrena con el reloj. */
    override fun onMessageReceived(message: MessageEvent) {
        if (message.path == WatchPaths.BEAT) runBlocking { companion.hearBeat(message.data) }
    }

    /** El entreno que va en el reloj, o uno terminado. Se espera a que esté guardado: en cuanto esto acaba, Android puede cerrar el servicio. Ya se está fuera del hilo de la pantalla. */
    override fun onDataChanged(events: DataEventBuffer) {
        val going = events.filter { it.type == DataEvent.TYPE_CHANGED && it.dataItem.uri.path == WatchPaths.LIVE_WATCH }.mapNotNull { it.dataItem.data?.copyOf() }.lastOrNull()
        val arrived = events.filter { it.type == DataEvent.TYPE_CHANGED && it.dataItem.uri.path.orEmpty().startsWith("${WatchPaths.DONE}/") }.mapNotNull { event -> event.dataItem.data?.copyOf()?.let { event.dataItem.uri to it } }
        val looks = events.filter { it.type == DataEvent.TYPE_CHANGED && it.dataItem.uri.path == WatchPaths.LOOKS_WATCH }.mapNotNull { it.dataItem.data?.copyOf() }.lastOrNull()
        runBlocking {
            if (looks != null) companion.hearLooks(looks)
            if (going != null) withTimeoutOrNull(20_000) { live.hear(going) }
            arrived.forEach { (where, bytes) -> runCatching { inbox.take(where, bytes) }.onFailure { Log.w("WatchInbox", "Queda para cuando se abra la app", it) } }
        }
    }

    /** Se acaba de poner la app en el reloj, o vuelve a estar cerca: se le cuenta lo que toca sin tener que abrir la del teléfono. */
    override fun onCapabilityChanged(found: CapabilityInfo) {
        if (found.name != WatchPaths.CAPABILITY_WATCH || found.nodes.isEmpty()) return
        runBlocking {
            settings.setHasWatch(true)
            withTimeoutOrNull(20_000) { sync.tellNow() }
        }
    }
}
