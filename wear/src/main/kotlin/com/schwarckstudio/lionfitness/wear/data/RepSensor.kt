package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.schwarckstudio.lionfitness.watch.Motion
import com.schwarckstudio.lionfitness.watch.RepSeen
import com.schwarckstudio.lionfitness.watch.RepTally
import com.schwarckstudio.lionfitness.wear.BuildConfig
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

/** Lo que se lleva contado de la serie, y hace cuánto que no hay otra. Escucha solo mientras alguien lo mira. */
class RepSensor(context: Context) {
    private val sensors = context.getSystemService(SensorManager::class.java)
    private val files = context.getExternalFilesDir("motion")
    private val wrist: Sensor? = sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val exists: Boolean get() = wrist != null
    /** Esta versión guarda el movimiento para afinar la cuenta. */
    val keeps: Boolean get() = BuildConfig.KEEPS_MOTION

    fun reps(goal: IntRange?): Flow<RepSeen> {
        val manager = sensors ?: return emptyFlow()
        val sensor = wrist ?: return emptyFlow()
        val tally = RepTally(goal)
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
                if (BuildConfig.KEEPS_MOTION) record(kept.toList(), tally.reps)
            }
        }.conflate().filter { tally.hear(it) }.onEach {
            // Al cerrarse la cuenta está la serie entera a la vista; si luego se tarda en darla por hecha, ya se habría ido
            if (BuildConfig.KEEPS_MOTION && tally.isOver && tally.maybe == 0) record(it, tally.reps)
        }.map { tally.seen }.flowOn(Dispatchers.Default)
    }

    /** Solo en las versiones de prueba, y sin salir del reloj: el movimiento de la serie y lo que se contó, para afinar la cuenta con series de verdad. */
    private fun record(motions: List<Motion>, told: Int) = runCatching {
        // Con las últimas basta, y no se llena el reloj
        files?.listFiles()?.sortedByDescending { it.name }?.drop(Kept - 1)?.forEach { it.delete() }
        if (motions.size > 100) File(files, "${System.currentTimeMillis()}-$told.csv").writeText(motions.joinToString("\n") { "${it.millis},${it.x},${it.y},${it.z}" })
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
