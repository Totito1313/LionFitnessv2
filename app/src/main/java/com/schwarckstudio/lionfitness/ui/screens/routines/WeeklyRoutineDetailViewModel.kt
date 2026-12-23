package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.dto.export.ExportType
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.ui.components.routines.detail.groupMuscles
import com.schwarckstudio.lionfitness.util.WEEK_DAY_CODES
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.weekDayIndex
import com.schwarckstudio.lionfitness.util.weekDayName
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DayWithRoutines(
    val dayName: String,
    val dayIndex: Int,
    val routines: List<RoutineEntity>
)

data class WeeklyRoutineDetailUiState(
    val weeklyRoutine: WeeklyRoutineEntity? = null,
    val daysWithRoutines: List<DayWithRoutines> = emptyList(),
    val totalRoutines: Int = 0,
    val muscleFocus: Map<String, Float> = emptyMap(), // For Radar Chart
    val totalTime: Long = 0L, // Estimated weekly time
    val compositionQuality: Float = 0f, // Balance score
    val executions: List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity> = emptyList(),
    val usedIn: List<com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class WeeklyRoutineDetailViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository,
    private val sharing: PlanSharing
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(WeeklyRoutineDetailUiState())
    val uiState: StateFlow<WeeklyRoutineDetailUiState> = _uiState.asStateFlow()
    
    val shareState: StateFlow<ShareState?> = sharing.state

    val inUse: StateFlow<InUse> = routinesRepository.inUse.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), InUse())

    fun shareWeeklyRoutine(weeklyRoutineId: String) = sharing.share(viewModelScope, weeklyRoutineId, ExportType.WEEKLY_ROUTINE)

    fun clearShareState() = sharing.dismiss()
    
    
    private var loading: Job? = null

    fun loadWeeklyRoutine(weeklyRoutineId: String) {
        loading?.cancel()
        loading = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.weeklyRoutine?.id != weeklyRoutineId, error = null) }
            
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
                        
                        val daysWithRoutines = WEEK_DAY_CODES.indices.map { index ->
                            val dayRefs = crossRefs.filter { weekDayIndex(it.dayOfWeek) == index }
                                .sortedBy { it.orderInDay }
                                
                            val routinesForDay = dayRefs.mapNotNull { ref ->
                                routineMap[ref.routineId]
                            }

                            DayWithRoutines(
                                dayName = weekDayName(index),
                                dayIndex = index,
                                routines = routinesForDay
                            )
                        }
                        
                        // Calculate totalTime from routines if stored value is 0
                        val storedTotalTime = weeklyWithRoutines.weeklyRoutine.totalTime
                        val calculatedTotalTime = if (storedTotalTime > 0) {
                            storedTotalTime
                        } else {
                            // Sum suggestedDuration of all routines across days
                            daysWithRoutines.flatMap { it.routines }
                                .sumOf { it.suggestedDuration }
                        }
                        
                        // Calculate compositionQuality if stored value is 0
                        val storedQuality = weeklyWithRoutines.weeklyRoutine.compositionQuality
                        val calculatedQuality = if (storedQuality > 0f) {
                            storedQuality
                        } else {
                            // Calculate based on muscle group distribution
                            val muscleFocus = weeklyWithRoutines.weeklyRoutine.muscleFocusStats
                            if (muscleFocus.isNotEmpty()) {
                                // More balanced = higher quality (inverse of variance)
                                val avg = muscleFocus.values.average().toFloat()
                                val variance = muscleFocus.values.map { (it - avg) * (it - avg) }.average().toFloat()
                                (1f - variance.coerceIn(0f, 1f)).coerceIn(0f, 1f)
                            } else {
                                0.5f // Default if no data
                            }
                        }
                        
                        // Calculate muscleFocus if stored is empty
                        val storedMuscleFocus = weeklyWithRoutines.weeklyRoutine.muscleFocusStats
                        val calculatedMuscleFocus = if (storedMuscleFocus.isNotEmpty()) {
                            storedMuscleFocus
                        } else {
                            // Aggregate from all routines' muscleGroups
                            val muscleGroups = mutableMapOf<String, Int>()
                            weeklyWithRoutines.routines.forEach { routine ->
                                routine.muscleGroups.forEach { group ->
                                    val key = group.id
                                    muscleGroups[key] = muscleGroups.getOrDefault(key, 0) + 1
                                }
                            }
                            val total = muscleGroups.values.sum().toFloat().coerceAtLeast(1f)
                            muscleGroups.mapValues { (_, count) -> count / total }
                        }.let(::groupMuscles)
                        
                        _uiState.update {
                            it.copy(
                                weeklyRoutine = weeklyWithRoutines.weeklyRoutine,
                                daysWithRoutines = daysWithRoutines,
                                totalRoutines = weeklyWithRoutines.routines.size,
                                muscleFocus = calculatedMuscleFocus,
                                totalTime = calculatedTotalTime,
                                compositionQuality = calculatedQuality,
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
                                error = inLanguage("Quizá lo borraste. Mira en la papelera.", "Maybe you deleted it. Check the trash.")
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e // Se pasó a ver otro: no es un error
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = inLanguage("No se pudo abrir. Vuelve a intentarlo.", "It could not be opened. Try again.")
                    )
                }
            }
        }
    }

    fun start(weeklyRoutineId: String) {
        viewModelScope.launch {
            routinesRepository.setWeeklyRoutineActive(weeklyRoutineId)
            loadWeeklyRoutine(weeklyRoutineId)
        }
    }

    /** Si lo lleva un programa, el programa se queda en pausa. */
    fun stop(weeklyRoutineId: String, reason: String?) {
        viewModelScope.launch {
            routinesRepository.setWeeklyRoutineInactive(weeklyRoutineId, reason)
            loadWeeklyRoutine(weeklyRoutineId)
        }
    }

    fun softDeleteWeeklyRoutine(weeklyRoutineId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            routinesRepository.softDeleteWeeklyRoutine(weeklyRoutineId)
            onDeleted()
        }
    }

    fun toggleFavorite(weeklyRoutineId: String) {
        viewModelScope.launch {
            routinesRepository.toggleWeeklyRoutineFavorite(weeklyRoutineId)
        }
    }
}
