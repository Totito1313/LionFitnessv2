package com.schwarckstudio.lionfitness.service

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import com.schwarckstudio.lionfitness.data.wearable.WearableConstants
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.usecase.SaveWatchWorkoutUseCase
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPaths
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.SerializationException

@AndroidEntryPoint
class PhoneWearableListenerService : WearableListenerService() {

    @Inject
    lateinit var activeWorkoutManager: ActiveWorkoutManager

    @Inject
    lateinit var saveWatchWorkout: SaveWatchWorkoutUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == WearableConstants.PATH_COMMAND) {
            val command = String(messageEvent.data)
            handleCommand(command)
        }
    }

    /** Un entreno terminado en el reloj. Se borra cuando ya está en el historial: así sabe el reloj que puede olvidarlo. */
    override fun onDataChanged(events: DataEventBuffer) {
        events.filter { it.type == DataEvent.TYPE_CHANGED && it.dataItem.uri.path.orEmpty().startsWith("${WatchPaths.DONE}/") }.forEach { event ->
            val bytes = event.dataItem.data?.copyOf() ?: return@forEach
            val where = event.dataItem.uri
            serviceScope.launch {
                val done = try { WatchJson.decodeFromString(DoneOnWatch.serializer(), bytes.decodeToString()) } catch (_: SerializationException) { return@launch }
                saveWatchWorkout(done)
                Wearable.getDataClient(this@PhoneWearableListenerService).deleteDataItems(where).await()
            }
        }
    }

    private fun handleCommand(command: String) {
        serviceScope.launch {
            when (command) {
                WearableConstants.COMMAND_PAUSE -> activeWorkoutManager.pauseWorkout()
                WearableConstants.COMMAND_RESUME -> activeWorkoutManager.pauseWorkout()
                WearableConstants.COMMAND_FINISH -> {
                     // Finish logic might be complex to trigger from background, 
                     // usually we prefer the UI to handle it or show a notification.
                     // identifying if we can just stop the timer directly.
                     // For now, let's keep simple commands.
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
