package com.schwarckstudio.lionfitness.ui.screens.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.usecase.FinishWorkoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import androidx.lifecycle.SavedStateHandle
import com.schwarckstudio.lionfitness.domain.usecase.StartRoutineUseCase

@HiltViewModel
class ActiveTrainingViewModel @Inject constructor(
    private val activeWorkoutManager: ActiveWorkoutManager,
    private val finishWorkoutUseCase: FinishWorkoutUseCase,
    private val startRoutineUseCase: StartRoutineUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    init {
        val routineId = savedStateHandle.get<String>("routineId")
        if (routineId != null && !activeWorkoutManager.state.value.isActive) {
            startRoutine(routineId)
        }
    }

    fun startRoutine(routineId: String) {
        viewModelScope.launch {
            startRoutineUseCase(routineId)
        }
    }
    
    /**
     * Start workout by loading exercises from a previous session.
     */
    fun startFromPreviousSession(sessionId: String) {
        activeWorkoutManager.startFromPreviousSession(sessionId)
    }

    val state: StateFlow<ActiveWorkoutState> = activeWorkoutManager.state
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ActiveWorkoutState()
        )

    fun onEvent(event: ActiveTrainingEvent) {
        when (event) {
            is ActiveTrainingEvent.PauseWorkout -> activeWorkoutManager.pauseWorkout()
            is ActiveTrainingEvent.ResumeWorkout -> activeWorkoutManager.pauseWorkout() // Toggle logic inside manager is simple toggle
            is ActiveTrainingEvent.FinishWorkout -> finishWorkout()
            is ActiveTrainingEvent.CancelWorkout -> activeWorkoutManager.cancelWorkout()
            
            is ActiveTrainingEvent.AddSet -> activeWorkoutManager.addSet(event.exerciseId, event.type)
            is ActiveTrainingEvent.RemoveSet -> activeWorkoutManager.removeSet(event.exerciseId, event.setIndex)
            is ActiveTrainingEvent.UpdateSetType -> activeWorkoutManager.updateSetType(event.exerciseId, event.setIndex, event.type)
            is ActiveTrainingEvent.CancelRestTimer -> activeWorkoutManager.cancelRestTimer()
            is ActiveTrainingEvent.AddRestTime -> activeWorkoutManager.addRestTime(event.seconds)
            is ActiveTrainingEvent.UpdateSetValues -> {
                activeWorkoutManager.updateSetValues(
                    exerciseId = event.exerciseId,
                    setIndex = event.setIndex,
                    weight = event.weight,
                    reps = event.reps,
                    rpe = event.rpe
                )
            }
            is ActiveTrainingEvent.CompleteSet -> {
                activeWorkoutManager.completeSet(
                    exerciseId = event.exerciseId,
                    setIndex = event.setIndex,
                    weight = event.weight,
                    reps = event.reps,
                    rpe = event.rpe
                )
            }
            is ActiveTrainingEvent.AddNewExercise -> activeWorkoutManager.addExercise(event.exerciseId)
            is ActiveTrainingEvent.UpdateExerciseNote -> activeWorkoutManager.updateExerciseNote(event.exerciseId, event.note)
        }
    }

    private fun finishWorkout() {
        viewModelScope.launch {
            finishWorkoutUseCase()
        }
    }
}

sealed class ActiveTrainingEvent {
    data object PauseWorkout : ActiveTrainingEvent()
    data object ResumeWorkout : ActiveTrainingEvent()
    data object FinishWorkout : ActiveTrainingEvent()
    data object CancelWorkout : ActiveTrainingEvent()
    
    data class AddSet(val exerciseId: String, val type: SetType = SetType.NORMAL) : ActiveTrainingEvent()
    data class RemoveSet(val exerciseId: String, val setIndex: Int) : ActiveTrainingEvent()
    data object CancelRestTimer : ActiveTrainingEvent()
    data class AddRestTime(val seconds: Int) : ActiveTrainingEvent()
    data class UpdateSetType(val exerciseId: String, val setIndex: Int, val type: SetType) : ActiveTrainingEvent()
    data class UpdateSetValues(
        val exerciseId: String,
        val setIndex: Int,
        val weight: Double?,
        val reps: Int?,
        val rpe: Float?
    ) : ActiveTrainingEvent()
    /** Toggles the set between completed and pending. */
    data class CompleteSet(
        val exerciseId: String, 
        val setIndex: Int, 
        val weight: Double, 
        val reps: Int, 
        val rpe: Float?
    ) : ActiveTrainingEvent()
    
    data class AddNewExercise(val exerciseId: String) : ActiveTrainingEvent()
    data class UpdateExerciseNote(val exerciseId: String, val note: String) : ActiveTrainingEvent()
}
