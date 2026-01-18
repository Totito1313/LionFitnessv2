package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProgramPhaseUi(
    val number: Int,
    val name: String,
    val weekRange: String,
    val focus: String,
    val weeklyRoutines: List<WeeklyRoutineEntity>
)

data class ProgramDetailUiState(
    val program: ProgramEntity? = null,
    val phases: List<ProgramPhaseUi> = emptyList(),
    val totalWeeks: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ProgramDetailViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProgramDetailUiState())
    val uiState: StateFlow<ProgramDetailUiState> = _uiState.asStateFlow()
    
    fun loadProgram(programId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                combine(
                    routinesRepository.getProgramWithWeeklyRoutines(programId),
                    routinesRepository.getProgramWeeklyRoutineCrossRefs(programId)
                ) { programWithWeekly: ProgramWithWeeklyRoutines?, crossRefs: List<ProgramWeeklyRoutineCrossRef> ->
                    Pair(programWithWeekly, crossRefs)
                }.collect { (programWithWeekly, crossRefs) ->
                    if (programWithWeekly != null) {
                        // Calculate duration in weeks based on crossRefs or dates
                        val maxWeek = crossRefs.maxOfOrNull { it.weekNumber } ?: 0
                        val totalWeeksFromRefs = maxWeek
                        
                        // Use dates as fallback or primary if refs are empty?
                        // Let's use maxWeek from refs as it's more accurate to structure.
                        // Or existing date logic if refs empty.
                        val durationMs = programWithWeekly.program.endDate - programWithWeekly.program.startDate
                        val estimatedWeeks = (durationMs / (7L * 24L * 60L * 60L * 1000L)).toInt().coerceAtLeast(1)
                        
                        val totalWeeks = if (totalWeeksFromRefs > 0) totalWeeksFromRefs else estimatedWeeks

                        // Build phases from cross-refs
                        val weeklyMap = programWithWeekly.weeklyRoutines.associateBy { it.id }
                        
                        // Sort routines by week number
                        val sortedRoutines = crossRefs.sortedBy { it.weekNumber }.mapNotNull { ref ->
                             weeklyMap[ref.weeklyRoutineId]
                        }.distinctBy { it.id } // Avoid duplicates if referenced multiple times in different weeks?
                        // Actually, users might repeat weeks. Distinct might be wrong. 
                        // But UI expects List<WeeklyRoutineEntity>. 
                        // If same WeeklyRoutine is used in Week 1 and Week 2, it's the same object ID.
                        
                        val phases = if (sortedRoutines.isNotEmpty()) {
                            listOf(
                                ProgramPhaseUi(
                                    number = 1,
                                    name = "Fase Principal",
                                    weekRange = "Semanas 1-$totalWeeks",
                                    focus = "General",
                                    weeklyRoutines = sortedRoutines
                                )
                            )
                        } else {
                            emptyList()
                        }
                        
                        _uiState.update {
                            it.copy(
                                program = programWithWeekly.program,
                                phases = phases,
                                totalWeeks = totalWeeks,
                                isLoading = false,
                                error = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Programa no encontrado"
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
