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
    val executions: List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity> = emptyList(),
    val usedIn: List<com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class WeeklyRoutineDetailViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository,
    private val shareContentUseCase: com.schwarckstudio.lionfitness.domain.usecase.sharing.ShareContentUseCase,
    private val qrCodeGenerator: com.schwarckstudio.lionfitness.util.QrCodeGenerator
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(WeeklyRoutineDetailUiState())
    val uiState: StateFlow<WeeklyRoutineDetailUiState> = _uiState.asStateFlow()
    
    // Sharing State
    private val _shareState = MutableStateFlow<com.schwarckstudio.lionfitness.data.model.Resource<android.graphics.Bitmap>?>(null)
    val shareState: StateFlow<com.schwarckstudio.lionfitness.data.model.Resource<android.graphics.Bitmap>?> = _shareState.asStateFlow()

    fun clearShareState() {
        _shareState.value = null
    }

    fun shareWeeklyRoutine(weeklyRoutineId: String) {
        viewModelScope.launch {
            _shareState.value = com.schwarckstudio.lionfitness.data.model.Resource.Loading()
            
            val linkResult = shareContentUseCase(weeklyRoutineId, com.schwarckstudio.lionfitness.data.dto.export.ExportType.WEEKLY_ROUTINE)
            
            if (linkResult is com.schwarckstudio.lionfitness.data.model.Resource.Success) {
                // Generate QR from Link
                val qrResult = qrCodeGenerator.generateQrCode(linkResult.data!!)
                _shareState.value = qrResult
            } else {
                _shareState.value = com.schwarckstudio.lionfitness.data.model.Resource.Error((linkResult as com.schwarckstudio.lionfitness.data.model.Resource.Error).message ?: "Error generando enlace")
            }
        }
    }
    
    private val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
    
    fun loadWeeklyRoutine(weeklyRoutineId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Fetch usage once
                val usedInList = routinesRepository.getProgramsUsingWeeklyRoutine(weeklyRoutineId)

                combine(
                    routinesRepository.getWeeklyRoutineWithRoutines(weeklyRoutineId),
                    routinesRepository.getWeeklyRoutineCrossRefs(weeklyRoutineId)
                ) { weeklyWithRoutines: WeeklyRoutineWithRoutines?, crossRefs: List<WeeklyRoutineRoutineCrossRef> ->
                    Pair(weeklyWithRoutines, crossRefs)
                }.collect { (weeklyWithRoutines, crossRefs) ->
                    if (weeklyWithRoutines != null) {
                        // Load Execution History
                        val history = routinesRepository.getWeeklyRoutineExecutionHistory(weeklyRoutineId)

                        // Map routines by ID for easy lookup
                        val routineMap = weeklyWithRoutines.routines.associateBy { it.id }
                        
                        val daysWithRoutines = dayNames.mapIndexed { index, dayName ->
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
                                executions = history,
                                usedIn = usedInList,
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
