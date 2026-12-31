package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.schwarckstudio.lionfitness.watch.Motion
import com.schwarckstudio.lionfitness.watch.RepCount
import com.schwarckstudio.lionfitness.watch.RepCounter
import com.schwarckstudio.lionfitness.wear.BuildConfig
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** Lo que se lleva contado de la serie, y hace cuánto que no hay otra. Escucha solo mientras alguien lo mira. */
class RepSensor(context: Context) {
    private val sensors = context.getSystemService(SensorManager::class.java)
    private val files = context.getExternalFilesDir("motion")
    private val wrist: Sensor? = sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val exists: Boolean get() = wrist != null

    fun reps(): Flow<RepCount> {
        val manager = sensors ?: return flowOf(RepCount.None)
        val sensor = wrist ?: return flowOf(RepCount.None)
        return callbackFlow {
            val kept = ArrayDeque<Motion>()
            var told = 0L
            val ear = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val now = event.timestamp / 1_000_000
                    kept += Motion(now, event.values[0], event.values[1], event.values[2])
                    while (kept.first().millis < now - Longest) kept.removeFirst()
                    if (now - told >= Every) {
                        told = now
                        trySend(kept.toList())
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            manager.registerListener(ear, sensor, Period)
            awaitClose {
                manager.unregisterListener(ear)
                if (BuildConfig.KEEPS_MOTION) record(kept.toList())
            }
        }.conflate().map { RepCounter.count(it) }.flowOn(Dispatchers.Default)
    }

    /** Solo en las versiones de prueba, y sin salir del reloj: el movimiento de la serie y lo que se contó, para afinar la cuenta con series de verdad. */
    private fun record(motions: List<Motion>) = runCatching {
        // Con las últimas basta, y no se llena el reloj
        files?.listFiles()?.sortedByDescending { it.name }?.drop(Kept - 1)?.forEach { it.delete() }
        if (motions.size > 100) File(files, "${System.currentTimeMillis()}-${RepCounter.count(motions).reps}.csv").writeText(motions.joinToString("\n") { "${it.millis},${it.x},${it.y},${it.z}" })
    }

    private companion object {
        /** 25 veces por segundo: de sobra para un movimiento de medio segundo, y gasta poco. */
        const val Period = 40_000
        const val Every = 400L
        /** Una serie muy larga. */
        const val Longest = 120_000L
        const val Kept = 40
    }
}
