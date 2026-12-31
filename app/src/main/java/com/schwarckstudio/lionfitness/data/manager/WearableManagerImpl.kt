package com.schwarckstudio.lionfitness.data.manager

import android.content.Context
import android.os.SystemClock
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.manager.WearableManager
import com.schwarckstudio.lionfitness.watch.WatchPaths
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Singleton
class WearableManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context, private val settings: SettingsRepository
) : WearableManager {

    private val capabilityClient = Wearable.getCapabilityClient(context)

    private var lookedAt = -LOOK_AGAIN
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Si hay un reloj con la app, se recuerda: con eso se empieza a contarle qué toca. */
    private fun lookForWatch() {
        val now = SystemClock.elapsedRealtime()
        if (now - lookedAt < LOOK_AGAIN) return
        lookedAt = now
        capabilityClient.getCapability(WatchPaths.CAPABILITY_WATCH, CapabilityClient.FILTER_REACHABLE)
            .addOnSuccessListener { found ->
                if (found.nodes.isNotEmpty()) scope.launch { if (!settings.hasWatch.first()) settings.setHasWatch(true) }
            }
    }

    override fun look() = lookForWatch()

    private companion object {
        const val LOOK_AGAIN = 60_000L
    }
}
