package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TrashBinUiState(
    val deletedRoutines: List<RoutineEntity> = emptyList(),
    val deletedWeeklyRoutines: List<WeeklyRoutineEntity> = emptyList(),
    val deletedPrograms: List<ProgramEntity> = emptyList(),
    val totalItems: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class TrashBinViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrashBinUiState())
    val uiState: StateFlow<TrashBinUiState> = _uiState.asStateFlow()

    fun loadDeletedItems() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            combine(
                routinesRepository.getDeletedRoutines(),
                routinesRepository.getDeletedWeeklyRoutines(),
                routinesRepository.getDeletedPrograms()
            ) { routines, weeklyRoutines, programs ->
                Triple(routines, weeklyRoutines, programs)
            }.collect { (routines, weeklyRoutines, programs) ->
                _uiState.update {
                    it.copy(
                        deletedRoutines = routines,
                        deletedWeeklyRoutines = weeklyRoutines,
                        deletedPrograms = programs,
                        totalItems = routines.size + weeklyRoutines.size + programs.size,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun restoreRoutine(id: String) {
        viewModelScope.launch {
            routinesRepository.restoreRoutine(id)
        }
    }

    fun restoreWeeklyRoutine(id: String) {
        viewModelScope.launch {
            routinesRepository.restoreWeeklyRoutine(id)
        }
    }

    fun restoreProgram(id: String) {
        viewModelScope.launch {
            routinesRepository.restoreProgram(id)
        }
    }

    fun permanentlyDeleteRoutine(id: String) {
        viewModelScope.launch {
            routinesRepository.permanentlyDeleteRoutine(id)
        }
    }

    fun permanentlyDeleteWeeklyRoutine(id: String) {
        viewModelScope.launch {
            routinesRepository.permanentlyDeleteWeeklyRoutine(id)
        }
    }

    fun permanentlyDeleteProgram(id: String) {
        viewModelScope.launch {
            routinesRepository.permanentlyDeleteProgram(id)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            _uiState.value.deletedRoutines.forEach {
                routinesRepository.permanentlyDeleteRoutine(it.id)
            }
            _uiState.value.deletedWeeklyRoutines.forEach {
                routinesRepository.permanentlyDeleteWeeklyRoutine(it.id)
            }
            _uiState.value.deletedPrograms.forEach {
                routinesRepository.permanentlyDeleteProgram(it.id)
            }
        }
    }
}
