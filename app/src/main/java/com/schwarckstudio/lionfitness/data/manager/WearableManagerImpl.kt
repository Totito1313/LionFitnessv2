package com.schwarckstudio.lionfitness.data.manager

import android.content.Context
import android.os.SystemClock
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.Node
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.wearable.WearableConstants
import com.schwarckstudio.lionfitness.domain.manager.WearableManager
import com.schwarckstudio.lionfitness.watch.WatchPaths
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Singleton
class WearableManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context, private val settings: SettingsRepository
) : WearableManager {

    private val dataClient: DataClient = Wearable.getDataClient(context)
    private val messageClient = Wearable.getMessageClient(context)
    private val nodeClient = Wearable.getNodeClient(context)
    private val capabilityClient = Wearable.getCapabilityClient(context)

    /** Si hay un reloj con la app al alcance. Sin él no se manda nada: con un entreno en marcha era una llamada por segundo para nadie. */
    @Volatile
    private var hasWatch = false
    private var lookedAt = -LOOK_AGAIN
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun lookForWatch() {
        val now = SystemClock.elapsedRealtime()
        if (now - lookedAt < LOOK_AGAIN) return
        lookedAt = now
        capabilityClient.getCapability(WatchPaths.CAPABILITY_WATCH, CapabilityClient.FILTER_REACHABLE)
            .addOnSuccessListener { found ->
                hasWatch = found.nodes.isNotEmpty()
                if (hasWatch) scope.launch { if (!settings.hasWatch.first()) settings.setHasWatch(true) }
            }.addOnFailureListener { hasWatch = false }
    }

    override fun look() = lookForWatch()

    override fun sendActiveWorkoutData(sessionId: String, routineName: String, elapsedSeconds: Long) {
        lookForWatch()
        if (!hasWatch) return
        val putDataMapRequest = PutDataMapRequest.create(WearableConstants.PATH_ACTIVE_WORKOUT).apply {
            dataMap.putString(WearableConstants.KEY_SESSION_ID, sessionId)
            dataMap.putString(WearableConstants.KEY_ROUTINE_NAME, routineName)
            dataMap.putLong(WearableConstants.KEY_ELAPSED_SECONDS, elapsedSeconds)
            // Timestamp to force update even if data is same
            dataMap.putLong("timestamp", System.currentTimeMillis())
        }
        val request = putDataMapRequest.asPutDataRequest()
        dataClient.putDataItem(request)
    }

    override fun requestHeartRateUpdates(): Flow<Int> = callbackFlow {
        val listener = DataClient.OnDataChangedListener { dataEvents ->
            dataEvents.forEach { event ->
                if (event.type == com.google.android.gms.wearable.DataEvent.TYPE_CHANGED) {
                    val item = event.dataItem
                    if (item.uri.path == WearableConstants.PATH_HEART_RATE) {
                        val dataMap = com.google.android.gms.wearable.DataMapItem.fromDataItem(item).dataMap
                        val hr = dataMap.getInt(WearableConstants.KEY_CURRENT_HEART_RATE)
                        trySend(hr)
                    }
                }
            }
        }

        dataClient.addListener(listener)
        awaitClose { dataClient.removeListener(listener) }
    }

    override fun sendCommand(action: String) {
       // Send message to all connected nodes
       // This is simplified, arguably we should look for specific nodes
       scope.launch {
           try {
               val nodes: List<Node> = nodeClient.connectedNodes.await()
               nodes.forEach { node ->
                   messageClient.sendMessage(
                       node.id,
                       WearableConstants.PATH_COMMAND,
                       action.toByteArray()
                   ).await()
               }
           } catch (e: Exception) {
               e.printStackTrace()
           }
       }
    }

    private companion object {
        const val LOOK_AGAIN = 60_000L
    }
}
