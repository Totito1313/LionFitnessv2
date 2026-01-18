package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DayWithRoutines(
    val dayName: String,
    val dayIndex: Int,
    val routines: List<RoutineEntity>
)

data class WeeklyRoutineDetailUiState(
    val weeklyRoutine: WeeklyRoutineEntity? = null,
    val daysWithRoutines: List<DayWithRoutines> = emptyList(),
    val totalRoutines: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class WeeklyRoutineDetailViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(WeeklyRoutineDetailUiState())
    val uiState: StateFlow<WeeklyRoutineDetailUiState> = _uiState.asStateFlow()
    
    private val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
    
    fun loadWeeklyRoutine(weeklyRoutineId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                combine(
                    routinesRepository.getWeeklyRoutineWithRoutines(weeklyRoutineId),
                    routinesRepository.getWeeklyRoutineCrossRefs(weeklyRoutineId)
                ) { weeklyWithRoutines: WeeklyRoutineWithRoutines?, crossRefs: List<WeeklyRoutineRoutineCrossRef> ->
                    Pair(weeklyWithRoutines, crossRefs)
                }.collect { (weeklyWithRoutines, crossRefs) ->
                    if (weeklyWithRoutines != null) {
                        // Map routines by ID for easy lookup
                        val routineMap = weeklyWithRoutines.routines.associateBy { it.id }
                        
                        val daysWithRoutines = dayNames.mapIndexed { index, dayName ->
                            // Find refs for this day index.
                            // Day codes: 0->L, 1->M, 2->X, 3->J, 4->V, 5->S, 6->D
                            // This must match CreateWeeklyRoutineViewModel logic
                            val targetCode = when(index) {
                                0 -> "L"
                                1 -> "M"
                                2 -> "X"
                                3 -> "J"
                                4 -> "V"
                                5 -> "S"
                                6 -> "D"
                                else -> "L"
                            }
                            
                            val dayRefs = crossRefs.filter { it.dayOfWeek == targetCode }
                                .sortedBy { it.orderInDay }
                                
                            val routinesForDay = dayRefs.mapNotNull { ref ->
                                routineMap[ref.routineId]
                            }

                            DayWithRoutines(
                                dayName = dayName,
                                dayIndex = index,
                                routines = routinesForDay
                            )
                        }
                        
                        _uiState.update {
                            it.copy(
                                weeklyRoutine = weeklyWithRoutines.weeklyRoutine,
                                daysWithRoutines = daysWithRoutines,
                                totalRoutines = weeklyWithRoutines.routines.size,
                                isLoading = false,
                                error = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Rutina semanal no encontrada"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconocido"
                    )
                }
            }
        }
    }
}
