package com.schwarckstudio.lionfitness.domain.manager

import android.os.SystemClock
import android.util.Log
import com.schwarckstudio.lionfitness.data.mapper.ExportMapper
import com.schwarckstudio.lionfitness.data.pack.PackChannel
import com.schwarckstudio.lionfitness.data.pack.PackChannels
import com.schwarckstudio.lionfitness.data.pack.PackMessage
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.Pack
import com.schwarckstudio.lionfitness.domain.logic.PackMate
import com.schwarckstudio.lionfitness.domain.logic.PackMood
import com.schwarckstudio.lionfitness.domain.logic.PackPlan
import com.schwarckstudio.lionfitness.domain.logic.PackRoar
import com.schwarckstudio.lionfitness.domain.logic.PackStatus
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** La sala en la que se está. [isJoined]: se oye a los demás; si no, se está entrando o se perdió la señal. [plan]: el entreno de quien la abrió. */
data class PackState(val room: String? = null, val isJoined: Boolean = false, val mates: List<PackMate> = emptyList(), val plan: PackPlan? = null) {
    val isActive: Boolean get() = room != null
}

/**
 * Entrenar en manada. Cada teléfono lleva su entreno y lo guarda él, como siempre; la sala solo cuenta por dónde va cada quien. Si se corta no se pierde nada: se sigue solo, y al volver
 * la señal cada uno cuenta otra vez por dónde va.
 */
@Singleton
class PackManager @Inject constructor(private val channels: PackChannels, private val workout: ActiveWorkoutManager, private val routines: RoutinesRepository, private val settings: SettingsRepository) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private val _state = MutableStateFlow(PackState())
    val state: StateFlow<PackState> = _state.asStateFlow()

    private val _roars = MutableSharedFlow<String>(extraBufferCapacity = 4)
    /** Quién acaba de rugir. */
    val roars: SharedFlow<String> = _roars.asSharedFlow()

    private var room: PackChannel? = null
    private var lastRoar = -ROAR_AGAIN

    /** Anima a los demás. Falso si acaba de hacerlo o ahora mismo no hay señal: así no se dice que salió algo que no ha salido. */
    fun roar(): Boolean {
        val channel = room.takeIf { _state.value.isJoined } ?: return false
        val now = SystemClock.elapsedRealtime()
        if (now - lastRoar < ROAR_AGAIN) return false
        lastRoar = now
        scope.launch { channel.tell(PackMessage.Roar(PackRoar(me, settings.packName.first()))) }
        return true
    }

    /** Quién soy en la sala. Cambia en cada una: no sirve para seguir a nadie. */
    private var me = ""
    private var seq = 0L
    private var living: Job? = null
    private var isHost = false

    /** Al cerrar el resumen el entreno se olvida, pero en la sala se sigue como quien ya terminó. */
    private var finished: PackStatus? = null
    private var since = PackMood.Waiting to 0L

    /** Abre una sala nueva y devuelve su código. */
    fun create(): String = Pack.newRoom().also { enter(it, asHost = true) }

    fun join(room: String) = enter(room, asHost = false)

    fun leave() {
        living?.cancel()
        living = null
        _state.value = PackState()
    }

    private fun enter(room: String, asHost: Boolean) {
        if (_state.value.room == room) return
        living?.cancel()
        me = UUID.randomUUID().toString().take(12)
        seq = 0
        finished = null
        since = PackMood.Waiting to System.currentTimeMillis()
        isHost = asHost
        _state.value = PackState(room)
        living = scope.launch {
            var wait = FIRST_WAIT
            while (true) {
                val channel = channels.room(room)
                try {
                    live(channel) { wait = FIRST_WAIT }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.i(TAG, "Se cortó la sala: ${e.javaClass.simpleName}")
                } finally {
                    withContext(NonCancellable) {
                        withTimeoutOrNull(GOODBYE_MILLIS) {
                            say(channel, PackMood.Gone)
                            runCatching { channel.close() }
                        }
                    }
                }
                _state.update { it.copy(isJoined = false) }
                delay(wait)
                wait = (wait * 2).coerceAtMost(LONGEST_WAIT)
            }
        }
    }

    private suspend fun live(channel: PackChannel, onJoined: () -> Unit) = coroutineScope {
        launch { channel.messages.collect { hear(channel, it) } }
        launch { channel.open() }
        channel.isOpen.collectLatest { isOpen ->
            _state.update { it.copy(isJoined = isOpen) }
            if (!isOpen) return@collectLatest
            onJoined()
            room = channel
            channel.tell(PackMessage.Hello)
            coroutineScope {
                // Solo cuando cambia algo que a los demás les importa: el descanso lo cuenta cada teléfono
                launch {
                    combine(workout.state, settings.packShowsWeight, settings.packName) { state, shows, name -> Pack.statusOf(state, me, name, shows, 0).copy(restLeft = 0) to if (state.isRestTimerRunning) state.restEndsAt / 1000 else 0 }
                        .distinctUntilChanged().collect { say(channel) }
                }
                if (isHost) launch { workout.state.map { it.routineId }.distinctUntilChanged().collect { offer(channel) } }
                // Un latido de vez en cuando, para que se note quién sigue ahí
                while (true) {
                    delay(HEARTBEAT)
                    if (Pack.isOver(since.first, System.currentTimeMillis() - since.second)) leave() else say(channel)
                }
            }
        }
    }

    private suspend fun hear(channel: PackChannel, message: PackMessage) {
        when (message) {
            is PackMessage.Status -> _state.update { state ->
                val mates = Pack.hear(state.mates.associateBy { it.status.id }, message.status, me, System.currentTimeMillis())
                state.copy(mates = mates.values.sortedBy { it.status.id })
            }
            PackMessage.Hello -> {
                say(channel)
                if (isHost) offer(channel)
            }
            is PackMessage.Roar -> if (message.roar.id != me) _roars.tryEmit(message.roar.name.trim().take(Pack.LONGEST_NAME))
            is PackMessage.Plan -> if (!isHost && Pack.accepts(message.plan)) _state.update { it.copy(plan = message.plan) }
        }
    }

    private suspend fun offer(channel: PackChannel) {
        val id = workout.state.value.routineId ?: return
        val routine = routines.getRoutineWithExercises(id).first() ?: return
        val plan = ExportMapper.mapToExportDto(routine, routines.getRoutineExercisesDetails(id).first(), routines.getRoutineSets(id).first())
        if (plan.exercises.isNotEmpty()) channel.tell(PackMessage.Plan(PackPlan(me, settings.packName.first(), Pack.bare(plan))))
    }

    /** [mood]: solo para despedirse. */
    private suspend fun say(channel: PackChannel, mood: PackMood? = null) {
        val now = Pack.statusOf(workout.state.value, me, settings.packName.first(), settings.packShowsWeight.first(), ++seq)
        when (now.mood) {
            PackMood.Done -> finished = now
            PackMood.Waiting -> Unit
            else -> finished = null
        }
        val status = (finished ?: now).copy(name = now.name, seq = now.seq)
        if (since.first != status.mood) since = status.mood to System.currentTimeMillis()
        channel.tell(PackMessage.Status(if (mood != null) status.copy(mood = mood) else status))
    }

    /** Que un aviso no salga no rompe nada: el siguiente lo cuenta todo otra vez. */
    private suspend fun PackChannel.tell(message: PackMessage) {
        try {
            say(message)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.i(TAG, "No salió un aviso: ${e.javaClass.simpleName}")
        }
    }

    private companion object {
        const val TAG = "Pack"
        const val HEARTBEAT = 45_000L
        const val ROAR_AGAIN = 4_000L
        const val FIRST_WAIT = 2_000L
        const val LONGEST_WAIT = 60_000L
        const val GOODBYE_MILLIS = 3_000L
    }
}
