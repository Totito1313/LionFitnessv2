package com.schwarckstudio.lionfitness.wear.data

import android.util.AtomicFile
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.WatchJson
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException

/**
 * Lo que el reloj guarda, cada cosa en su archivo: el plan del teléfono, el entreno en marcha y los terminados que faltan por entregar.
 * Se escribe entero y de una vez: si el reloj se apaga a mitad, queda lo de antes.
 */
class WatchStore(private val folder: File) {
    private val planFile = File(folder, "plan.json")
    private val workoutFile = File(folder, "workout.json")
    private val waitingFolder = File(folder, "waiting")
    private val turn = Mutex()

    private val _plan = MutableStateFlow(read(planFile, WatchPlan.serializer()))
    private val _workout = MutableStateFlow(read(workoutFile, WatchWorkout.serializer()))
    private val _waiting = MutableStateFlow(waitingFolder.listFiles().orEmpty().sortedBy { it.name }.mapNotNull { read(it, DoneOnWatch.serializer()) })
    private var written: WatchWorkout? = _workout.value
    /** El último que se terminó aquí: así se distingue de uno que se dejó sin guardar. */
    var finishedId: String? = null
        private set
    val plan: StateFlow<WatchPlan?> = _plan.asStateFlow()
    val workout: StateFlow<WatchWorkout?> = _workout.asStateFlow()
    val waiting: StateFlow<List<DoneOnWatch>> = _waiting.asStateFlow()

    /** Uno viejo que llega tarde no pisa al nuevo. */
    suspend fun keepPlan(plan: WatchPlan) = turn.withLock {
        if (plan.sentAt < (_plan.value?.sentAt ?: 0)) return@withLock
        write(planFile, WatchPlan.serializer(), plan)
        _plan.value = plan
    }

    suspend fun keepWorkout(workout: WatchWorkout?) {
        setWorkout(workout)
        saveWorkout()
    }

    /** Lo cambia ya, sin esperar al disco: girar el bisel deprisa no puede ir a trompicones. Hay que llamar después a [saveWorkout]. */
    fun setWorkout(workout: WatchWorkout?) {
        _workout.value = workout
    }

    /** Escribe el de ahora. Si se llama varias veces seguidas, cada una escribe el último: nunca queda uno viejo encima. */
    suspend fun saveWorkout() = turn.withLock {
        val workout = _workout.value
        if (workout === written) return@withLock
        if (workout == null) withContext(Dispatchers.IO) { AtomicFile(workoutFile).delete() } else write(workoutFile, WatchWorkout.serializer(), workout)
        written = workout
    }

    /** Primero se guarda lo hecho y luego se quita lo que iba en marcha: en ningún momento falta de los dos sitios. */
    suspend fun finish(done: DoneOnWatch) {
        finishedId = done.id
        turn.withLock {
            write(File(waitingFolder, "${done.id}.json"), DoneOnWatch.serializer(), done)
            _waiting.value = _waiting.value.filterNot { it.id == done.id } + done
        }
        keepWorkout(null)
    }

    /** El teléfono ya lo tiene en el historial. */
    suspend fun delivered(id: String) = turn.withLock {
        withContext(Dispatchers.IO) { AtomicFile(File(waitingFolder, "$id.json")).delete() }
        _waiting.value = _waiting.value.filterNot { it.id == id }
    }

    private fun <T> read(file: File, format: KSerializer<T>): T? = try {
        WatchJson.decodeFromString(format, AtomicFile(file).readFully().decodeToString())
    } catch (_: IOException) {
        null
    } catch (_: SerializationException) {
        null
    }

    private suspend fun <T> write(file: File, format: KSerializer<T>, value: T) = withContext(Dispatchers.IO) {
        file.parentFile?.mkdirs()
        val target = AtomicFile(file)
        val stream = target.startWrite()
        try {
            stream.write(WatchJson.encodeToString(format, value).encodeToByteArray())
            target.finishWrite(stream)
        } catch (problem: IOException) {
            target.failWrite(stream)
            throw problem
        }
    }
}
