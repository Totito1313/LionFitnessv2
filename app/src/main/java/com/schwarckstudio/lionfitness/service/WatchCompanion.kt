package com.schwarckstudio.lionfitness.service

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.watchName
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.watch.PulseZone
import com.schwarckstudio.lionfitness.watch.WatchBeat
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchLooks
import com.schwarckstudio.lionfitness.watch.WatchPaths
import com.schwarckstudio.lionfitness.watch.WatchState
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException

/** El reloj, visto desde el teléfono. [hasApp]: lleva LionFitness. [isNear]: ahora mismo se hablan. */
data class WatchNow(val name: String, val hasApp: Boolean, val isNear: Boolean, val state: WatchState? = null) {
    /** Listo para entrenar con él. */
    val isReady: Boolean get() = hasApp && isNear
}

/** Lo que se sabe del reloj: si está, cuánta batería tiene, cómo se quiere ver y el pulso que manda. Cada reloj habla solo con el teléfono al que está vinculado. */
@Singleton
class WatchCompanion @Inject constructor(
    @ApplicationContext private val context: Context, private val settings: SettingsRepository, private val manager: ActiveWorkoutManager, private val users: UserRepository
) {
    private val data = Wearable.getDataClient(context)
    private val nodes = Wearable.getNodeClient(context)
    private val capabilities = Wearable.getCapabilityClient(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Si se quiere usar el reloj. Apagado, los dos entrenan por su cuenta, pero lo que se termine en el reloj se sigue guardando. */
    val isOn: Flow<Boolean> = settings.modulesOff.map { Module.Watch !in it }.distinctUntilChanged()

    val looks: Flow<WatchLooks> = settings.watchLooks

    /** Se mira cada pocos segundos, y solo mientras alguien lo enseña. Null: no hay ninguno vinculado. */
    val now: StateFlow<WatchNow?> = flow {
        while (true) {
            emit(look())
            delay(LookEvery)
        }
    }.distinctUntilChanged().stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private suspend fun look(): WatchNow? = quietly {
        val withApp = capabilities.getCapability(WatchPaths.CAPABILITY_WATCH, CapabilityClient.FILTER_ALL).await().nodes
        val near = nodes.connectedNodes.await()
        val one = near.firstOrNull { node -> withApp.any { it.id == node.id } } ?: near.firstOrNull() ?: withApp.firstOrNull() ?: return@quietly null
        val hasApp = withApp.any { it.id == one.id }
        if (hasApp && !settings.hasWatch.first()) settings.setHasWatch(true)
        WatchNow(watchName(one.displayName), hasApp, near.any { it.id == one.id }, if (hasApp) read(WatchPaths.STATE, WatchState.serializer()) else null)
    }

    /** Los cambia la persona en el teléfono. */
    suspend fun use(looks: WatchLooks) {
        val next = looks.copy(stamp = System.currentTimeMillis())
        settings.setWatchLooks(next)
        quietly { data.putDataItem(PutDataRequest.create(WatchPaths.LOOKS_PHONE).setData(WatchJson.encodeToString(WatchLooks.serializer(), next).encodeToByteArray()).setUrgent()).await() }
    }

    /** Los cambió en el reloj. */
    suspend fun hearLooks(bytes: ByteArray) = keep(parse(bytes, WatchLooks.serializer()))

    /** Al abrir la app: lo que se cambió en el reloj mientras estaba cerrada. */
    suspend fun catchUp() {
        quietly { keep(read(WatchPaths.LOOKS_WATCH, WatchLooks.serializer())) }
    }

    private suspend fun keep(theirs: WatchLooks?) {
        val mine = looks.first()
        val newer = mine.newer(theirs)
        if (newer != mine) settings.setWatchLooks(newer)
    }

    /** Un latido del reloj, para el entreno en marcha. */
    suspend fun hearBeat(bytes: ByteArray) {
        val beat = parse(bytes, WatchBeat.serializer()) ?: return
        if (isOn.first()) manager.beat(beat, PulseZone.topFor(users.profile.first().age))
    }

    /** Abre en el reloj la ficha de la app, para ponerla. False: no se pudo, y hay que buscarla allí a mano. */
    suspend fun openStoreThere(): Boolean = quietly {
        val near = nodes.connectedNodes.await().firstOrNull() ?: return@quietly false
        val page = Intent(Intent.ACTION_VIEW, "market://details?id=${context.packageName}".toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
        RemoteActivityHelper(context).startRemoteActivity(page, near.id).await()
        true
    } ?: false

    /** Abre LionFitness en el reloj. */
    suspend fun openThere(): Boolean = quietly {
        val near = capabilities.getCapability(WatchPaths.CAPABILITY_WATCH, CapabilityClient.FILTER_REACHABLE).await().nodes.firstOrNull() ?: return@quietly false
        RemoteActivityHelper(context).startRemoteActivity(Intent(Intent.ACTION_VIEW, WatchPaths.OPEN.toUri()).addCategory(Intent.CATEGORY_BROWSABLE), near.id).await()
        true
    } ?: false

    private suspend fun <T> read(path: String, how: KSerializer<T>): T? {
        val items = data.getDataItems("wear://*$path".toUri()).await()
        return try { items.firstNotNullOfOrNull { item -> item.data?.let { parse(it, how) } } } finally { items.release() }
    }

    private fun <T> parse(bytes: ByteArray, how: KSerializer<T>): T? = try { WatchJson.decodeFromString(how, bytes.decodeToString()) } catch (_: SerializationException) { null }

    /** Sin los servicios del reloj el teléfono sirve igual. */
    private suspend fun <T> quietly(work: suspend () -> T): T? = try {
        work()
    } catch (problem: ApiException) {
        Log.i("WatchCompanion", "Sin hablar con el reloj: ${problem.statusCode}")
        null
    } catch (problem: CancellationException) {
        throw problem
    } catch (problem: Exception) {
        Log.i("WatchCompanion", "El reloj no contestó", problem)
        null
    }

    private companion object { const val LookEvery = 10_000L }
}
