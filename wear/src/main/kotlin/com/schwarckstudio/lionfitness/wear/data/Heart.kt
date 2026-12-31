package com.schwarckstudio.lionfitness.wear.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.health.services.client.ExerciseClient
import androidx.health.services.client.ExerciseUpdateCallback
import androidx.health.services.client.HealthServices
import androidx.health.services.client.data.Availability
import androidx.health.services.client.data.BatchingMode
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.DataTypeAvailability
import androidx.health.services.client.data.ExerciseConfig
import androidx.health.services.client.data.ExerciseLapSummary
import androidx.health.services.client.data.ExerciseType
import androidx.health.services.client.data.ExerciseUpdate
import com.schwarckstudio.lionfitness.watch.WatchBeat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.guava.await

/**
 * El pulso y las calorías del entreno, de Health Services: sirve en cualquier reloj, sigue con la pantalla apagada y junta las lecturas para gastar menos. Se apunta como un entreno de fuerza, y
 * en el reloj solo puede haber uno: si había otro abierto en otra app, como Samsung Health, se cierra. Aquí manda LionFitness.
 */
class Heart(private val context: Context) {
    private val client: ExerciseClient by lazy { HealthServices.getClient(context).exerciseClient }
    private val _beat = MutableStateFlow<WatchBeat?>(null)
    private var isOn = false
    private var calories = 0

    /** La última lectura; null, sin pulso todavía. */
    val beat: StateFlow<WatchBeat?> = _beat.asStateFlow()

    val isAllowed: Boolean get() = context.checkSelfPermission(Permission) == PackageManager.PERMISSION_GRANTED

    private val ear = object : ExerciseUpdateCallback {
        override fun onExerciseUpdateReceived(update: ExerciseUpdate) {
            update.latestMetrics.getData(DataType.CALORIES_TOTAL)?.let { calories = it.total.toInt() }
            val beats = update.latestMetrics.getData(DataType.HEART_RATE_BPM).lastOrNull()?.value?.toInt() ?: return
            if (beats > 0) _beat.value = WatchBeat(beats, calories, System.currentTimeMillis())
        }

        override fun onLapSummaryReceived(lapSummary: ExerciseLapSummary) = Unit
        override fun onRegistered() = Unit
        override fun onRegistrationFailed(throwable: Throwable) { Log.i(Tag, "Sin pulso", throwable) }

        override fun onAvailabilityChanged(dataType: DataType<*, *>, availability: Availability) {
            // Sin la piel debajo no hay pulso que enseñar: el de antes ya no vale
            if (dataType == DataType.HEART_RATE_BPM && availability is DataTypeAvailability && availability != DataTypeAvailability.AVAILABLE) _beat.value = null
        }
    }

    suspend fun start() {
        if (isOn || !isAllowed) return
        calmly {
            val can = client.getCapabilitiesAsync().await().getExerciseTypeCapabilities(ExerciseType.STRENGTH_TRAINING)
            val asked = setOf(DataType.HEART_RATE_BPM, DataType.CALORIES_TOTAL).filter { it in can.supportedDataTypes }.toSet()
            if (DataType.HEART_RATE_BPM !in asked) return@calmly
            client.setUpdateCallback(ear)
            // Con la muñeca abajo también cada pocos segundos: si no, las zonas llegarían todas juntas al final
            val often = setOf(BatchingMode.HEART_RATE_5_SECONDS).filter { it in client.getCapabilitiesAsync().await().supportedBatchingModeOverrides }.toSet()
            client.startExerciseAsync(ExerciseConfig(ExerciseType.STRENGTH_TRAINING, asked, isAutoPauseAndResumeEnabled = false, isGpsEnabled = false, batchingModeOverrides = often)).await()
            isOn = true
        }
    }

    suspend fun pause(isPaused: Boolean) {
        if (isOn) calmly { (if (isPaused) client.pauseExerciseAsync() else client.resumeExerciseAsync()).await() }
    }

    suspend fun stop() {
        if (!isOn) return
        isOn = false
        _beat.value = null
        calories = 0
        calmly {
            client.endExerciseAsync().await()
            client.clearUpdateCallbackAsync(ear).await()
        }
    }

    /** Sin pulso se entrena igual: que falle el sensor no puede parar nada. */
    private suspend fun calmly(work: suspend () -> Unit) = try {
        work()
    } catch (stop: CancellationException) {
        throw stop
    } catch (problem: Exception) {
        Log.i(Tag, "Sin pulso", problem)
        Unit
    }

    companion object {
        private const val Tag = "Heart"
        val Permission = if (Build.VERSION.SDK_INT >= 36) "android.permission.health.READ_HEART_RATE" else Manifest.permission.BODY_SENSORS
    }
}
