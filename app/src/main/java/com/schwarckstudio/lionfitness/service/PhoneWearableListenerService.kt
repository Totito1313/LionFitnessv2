package com.schwarckstudio.lionfitness.service

import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.schwarckstudio.lionfitness.data.wearable.WearableConstants
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PhoneWearableListenerService : WearableListenerService() {

    @Inject
    lateinit var activeWorkoutManager: ActiveWorkoutManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == WearableConstants.PATH_COMMAND) {
            val command = String(messageEvent.data)
            handleCommand(command)
        }
    }

    private fun handleCommand(command: String) {
        serviceScope.launch {
            when (command) {
                WearableConstants.COMMAND_PAUSE -> activeWorkoutManager.pauseResumeTimer() // Assuming toggle logic or add explicit pause
                WearableConstants.COMMAND_RESUME -> activeWorkoutManager.pauseResumeTimer()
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
