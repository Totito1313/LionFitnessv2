package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel(assistedFactory = ExerciseHistoryViewModel.Factory::class)
class ExerciseHistoryViewModel @AssistedInject constructor(
    @Assisted exerciseId: String,
    workoutRepository: WorkoutRepository
) : ViewModel() {

    /** Del más reciente al más antiguo. Null mientras carga. */
    val sessions: StateFlow<List<ExerciseSession>?> = workoutRepository.getAllSessionsWithSets()
        .map { all ->
            all.mapNotNull { (session, sets) ->
                val own = sets.filter { it.exerciseId == exerciseId }.sortedBy { it.setNumber }
                if (own.isEmpty()) null else ExerciseSession(session.id, session.name, session.startTime, own)
            }.sortedByDescending { it.date }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @AssistedFactory
    interface Factory {
        fun create(exerciseId: String): ExerciseHistoryViewModel
    }
}
