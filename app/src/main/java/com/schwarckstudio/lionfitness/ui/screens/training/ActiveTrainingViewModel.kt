package com.schwarckstudio.lionfitness.ui.screens.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.calculators.PlateCalculator
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.logic.WarmupStep
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.domain.usecase.FinishWorkoutUseCase
import com.schwarckstudio.lionfitness.domain.usecase.StartRoutineUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@HiltViewModel
class ActiveTrainingViewModel @Inject constructor(
    private val activeWorkoutManager: ActiveWorkoutManager,
    private val finishWorkoutUseCase: FinishWorkoutUseCase,
    private val startRoutineUseCase: StartRoutineUseCase,
    private val settingsRepository: SettingsRepository,
    routines: RoutinesRepository
) : ViewModel() {

    // The manager's own flow: a copy of it would replay the previous workout when reopening the screen
    val state: StateFlow<ActiveWorkoutState> = activeWorkoutManager.state

    val isActive: StateFlow<Boolean> = state.map { it.isActive }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    /** La rutina que se está entrenando, para quien no necesita enterarse de cada segundo que pasa. */
    val doing: StateFlow<String?> = state.map { it.routineId.takeIf { _ -> it.isActive } }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** El color que la persona le puso a la rutina en curso. */
    val ownColor: StateFlow<String?> = combine(state.map { it.routineId }.distinctUntilChanged(), routines.routineColors) { id, colors -> colors[id] }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val keepScreenOn: StateFlow<Boolean> = settingsRepository.keepScreenOn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val barWeight: StateFlow<Double> = settingsRepository.barWeight
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlateCalculator.BARS.first())
    val availablePlates: StateFlow<Set<Double>> = settingsRepository.availablePlates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlateCalculator.PLATES.toSet())

    /** Lo que ayuda mientras se entrena y se puede apagar en Ajustes. */
    val help: StateFlow<TrainingHelp> = combine(settingsRepository.barWeight, settingsRepository.availablePlates, settingsRepository.offersWarmup, settingsRepository.bigClock, settingsRepository.restAdapts, ::TrainingHelp)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TrainingHelp())

    fun setBarWeight(weight: Double) {
        viewModelScope.launch { settingsRepository.setBarWeight(weight) }
    }

    fun setAvailablePlates(plates: Set<Double>) {
        viewModelScope.launch { settingsRepository.setAvailablePlates(plates) }
    }

    private val _couldNotStart = MutableStateFlow(false)
    /** The routine or the workout to repeat no longer exists. */
    val couldNotStart: StateFlow<Boolean> = _couldNotStart.asStateFlow()

    private val _otherInProgress = MutableStateFlow(false)
    /** Another workout was opened while one is running: the user decides which one stays. */
    val otherInProgress: StateFlow<Boolean> = _otherInProgress.asStateFlow()

    private val _closedElsewhere = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    /**
     * El reloj descartó el entreno que se estaba viendo: aquí ya no queda nada que enseñar ni que esperar. Es un aviso y no un estado:
     * este modelo dura lo que la app, y guardado cerraría también la pantalla del siguiente entreno nada más abrirla.
     */
    val closedElsewhere: SharedFlow<Unit> = _closedElsewhere.asSharedFlow()

    /** Lo está quitando esta pantalla, que ya sabe a dónde va después. */
    private var isOurs = false

    init {
        viewModelScope.launch {
            var wasActive = false
            activeWorkoutManager.state.collect { now ->
                if (!now.isActive && wasActive && !now.isFinished && !isOurs) _closedElsewhere.tryEmit(Unit)
                if (now.isActive) isOurs = false
                wasActive = now.isActive
            }
        }
    }

    private data class Source(val routineId: String?, val repeatSessionId: String?)
    private var running: Source? = null

    /** Starts from a routine, from an earlier workout or empty. A workout in progress is left as it is. */
    fun start(routineId: String?, repeatSessionId: String?) {
        val source = Source(routineId, repeatSessionId)
        _couldNotStart.value = false
        viewModelScope.launch {
            // Android pudo cerrar la app y devolverla a esta pantalla: primero, el que quedó a medias
            activeWorkoutManager.restore()
            val current = state.value
            val isBack = running == null && current.wasRestored && repeatSessionId == null && routineId == current.routineId
            if (current.isActive && isBack) running = source
            _otherInProgress.value = current.isActive && source != running && source != Source(null, null)
            if (!current.isActive) begin(source)
        }
    }

    /** Throws away the workout in progress and starts the one that was asked for. */
    fun replaceWorkout(routineId: String?, repeatSessionId: String?) {
        _otherInProgress.value = false
        isOurs = true
        activeWorkoutManager.cancelWorkout()
        begin(Source(routineId, repeatSessionId))
    }

    private fun begin(source: Source) {
        running = source
        viewModelScope.launch {
            val found = if (source.repeatSessionId != null) {
                activeWorkoutManager.startFromPreviousSession(source.repeatSessionId)
                true
            } else {
                startRoutineUseCase(source.routineId)
            }
            val started = found && withTimeoutOrNull(START_TIMEOUT_MS) { state.first { it.isActive } } != null
            _couldNotStart.value = !started
        }
    }

    /** Clears a workout that is already saved, so that the next one starts from zero. */
    fun forgetFinishedWorkout() {
        if (state.value.isFinished) activeWorkoutManager.cancelWorkout()
    }

    fun onEvent(event: ActiveTrainingEvent) {
        when (event) {
            is ActiveTrainingEvent.PauseWorkout -> if (!state.value.isPaused) activeWorkoutManager.pauseWorkout()
            is ActiveTrainingEvent.ResumeWorkout -> if (state.value.isPaused) activeWorkoutManager.pauseWorkout()
            is ActiveTrainingEvent.FinishWorkout -> finishWorkout()
            is ActiveTrainingEvent.CancelWorkout -> {
                isOurs = true
                activeWorkoutManager.cancelWorkout()
            }
            
            is ActiveTrainingEvent.AddSet -> activeWorkoutManager.addSet(event.exerciseId, event.type)
            is ActiveTrainingEvent.RemoveSet -> activeWorkoutManager.removeSet(event.exerciseId, event.setIndex)
            is ActiveTrainingEvent.UpdateSetType -> activeWorkoutManager.updateSetType(event.exerciseId, event.setIndex, event.type)
            is ActiveTrainingEvent.CancelRestTimer -> activeWorkoutManager.cancelRestTimer()
            is ActiveTrainingEvent.AddRestTime -> activeWorkoutManager.addRestTime(event.seconds)
            is ActiveTrainingEvent.UpdateSetValues -> activeWorkoutManager.updateSetValues(event.exerciseId, event.setIndex, event.input)
            is ActiveTrainingEvent.UseNextLoad -> activeWorkoutManager.useNextLoad(event.exerciseId)
            is ActiveTrainingEvent.ForgetNextLoad -> activeWorkoutManager.forgetNextLoad(event.exerciseId)
            is ActiveTrainingEvent.AddWarmup -> activeWorkoutManager.addWarmup(event.exerciseId, event.steps)
            is ActiveTrainingEvent.CompleteSet -> activeWorkoutManager.completeSet(event.exerciseId, event.setIndex, event.mark, event.rpe)
            is ActiveTrainingEvent.AddNewExercise -> activeWorkoutManager.addExercise(event.exerciseId)
            is ActiveTrainingEvent.RemoveExercise -> activeWorkoutManager.removeExercise(event.exerciseId)
            is ActiveTrainingEvent.ReplaceExercise -> activeWorkoutManager.replaceExercise(event.exerciseId, event.newExerciseId)
            is ActiveTrainingEvent.OpenExercise -> activeWorkoutManager.openExercise(event.exerciseId)
            is ActiveTrainingEvent.PostponeExercise -> activeWorkoutManager.postponeExercise(event.exerciseId)
            is ActiveTrainingEvent.MoveExercise -> activeWorkoutManager.moveExercise(event.exerciseId, event.toId, event.currentId)
            is ActiveTrainingEvent.StartRest -> activeWorkoutManager.startRest()
            is ActiveTrainingEvent.SetInterval -> activeWorkoutManager.setInterval(event.exerciseId, event.interval)
            is ActiveTrainingEvent.StartInterval -> activeWorkoutManager.startInterval(event.exerciseId)
            is ActiveTrainingEvent.UpdatePendingSets -> activeWorkoutManager.updatePendingSets(event.exerciseId, event.input)
            is ActiveTrainingEvent.PauseInterval -> activeWorkoutManager.pauseInterval()
            is ActiveTrainingEvent.LapInterval -> activeWorkoutManager.lapInterval()
            is ActiveTrainingEvent.StopInterval -> activeWorkoutManager.stopInterval()
            is ActiveTrainingEvent.LinkWithNext -> activeWorkoutManager.linkWithNext(event.exerciseId)
            is ActiveTrainingEvent.Unlink -> activeWorkoutManager.unlink(event.exerciseId)
            is ActiveTrainingEvent.UpdateExerciseNote -> activeWorkoutManager.updateExerciseNote(event.exerciseId, event.note)
        }
    }

    private var isFinishing = false

    /** A second tap while the first one saves would write every set twice. */
    private fun finishWorkout() {
        if (isFinishing) return
        isFinishing = true
        viewModelScope.launch {
            try {
                finishWorkoutUseCase()
            } finally {
                isFinishing = false
            }
        }
    }

    private companion object {
        const val START_TIMEOUT_MS = 5_000L
    }
}

/** Con qué barra y discos se cuenta, y qué ayudas están encendidas. */
data class TrainingHelp(val bar: Double = PlateCalculator.BARS.first(), val plates: Set<Double> = PlateCalculator.PLATES.toSet(), val offersWarmup: Boolean = false, val bigClock: Boolean = false, val restAdapts: Boolean = false)

sealed class ActiveTrainingEvent {
    data object PauseWorkout : ActiveTrainingEvent()
    data class UseNextLoad(val exerciseId: String) : ActiveTrainingEvent()
    data class ForgetNextLoad(val exerciseId: String) : ActiveTrainingEvent()
    data object ResumeWorkout : ActiveTrainingEvent()
    data object FinishWorkout : ActiveTrainingEvent()
    data object CancelWorkout : ActiveTrainingEvent()
    
    data class AddWarmup(val exerciseId: String, val steps: List<WarmupStep>) : ActiveTrainingEvent()
    data class AddSet(val exerciseId: String, val type: SetType = SetType.NORMAL) : ActiveTrainingEvent()
    data class RemoveSet(val exerciseId: String, val setIndex: Int) : ActiveTrainingEvent()
    data object CancelRestTimer : ActiveTrainingEvent()
    data class AddRestTime(val seconds: Int) : ActiveTrainingEvent()
    data class UpdateSetType(val exerciseId: String, val setIndex: Int, val type: SetType) : ActiveTrainingEvent()
    data class UpdateSetValues(val exerciseId: String, val setIndex: Int, val input: SetInput) : ActiveTrainingEvent()
    /** Toggles the set between completed and pending. */
    data class CompleteSet(val exerciseId: String, val setIndex: Int, val mark: Mark, val rpe: Float?) : ActiveTrainingEvent()
    
    data class AddNewExercise(val exerciseId: String) : ActiveTrainingEvent()
    data class RemoveExercise(val exerciseId: String) : ActiveTrainingEvent()
    data class ReplaceExercise(val exerciseId: String, val newExerciseId: String) : ActiveTrainingEvent()
    data class OpenExercise(val exerciseId: String?) : ActiveTrainingEvent()
    data class PostponeExercise(val exerciseId: String) : ActiveTrainingEvent()
    data class MoveExercise(val exerciseId: String, val toId: String, val currentId: String?) : ActiveTrainingEvent()
    data object StartRest : ActiveTrainingEvent()
    /** Null le quita el reloj. */
    data class SetInterval(val exerciseId: String, val interval: Interval?) : ActiveTrainingEvent()
    data class StartInterval(val exerciseId: String) : ActiveTrainingEvent()
    data class UpdatePendingSets(val exerciseId: String, val input: SetInput) : ActiveTrainingEvent()
    data object PauseInterval : ActiveTrainingEvent()
    data object LapInterval : ActiveTrainingEvent()
    data object StopInterval : ActiveTrainingEvent()
    /** Superset with the exercise below. */
    data class LinkWithNext(val exerciseId: String) : ActiveTrainingEvent()
    data class Unlink(val exerciseId: String) : ActiveTrainingEvent()
    data class UpdateExerciseNote(val exerciseId: String, val note: String) : ActiveTrainingEvent()
}
