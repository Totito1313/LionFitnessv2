package com.schwarckstudio.lionfitness.data.manager

import android.content.Context
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.data.wearable.WearableConstants
import com.schwarckstudio.lionfitness.domain.manager.WearableManager
import dagger.hilt.android.qualifiers.ApplicationContext
import com.google.android.gms.wearable.Node
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WearableManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : WearableManager {

    private val dataClient: DataClient = Wearable.getDataClient(context)
    private val messageClient = Wearable.getMessageClient(context)
    private val nodeClient = Wearable.getNodeClient(context)

    override fun sendActiveWorkoutData(sessionId: String, routineName: String, elapsedSeconds: Long) {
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
       kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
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
}
