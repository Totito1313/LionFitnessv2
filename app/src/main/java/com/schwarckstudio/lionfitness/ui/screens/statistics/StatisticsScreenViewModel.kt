package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseStatsDao
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.StatisticsScreenRepository
import com.schwarckstudio.lionfitness.domain.logic.RadarStatsCalculator
import com.schwarckstudio.lionfitness.ui.components.statistics.RadarDataPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class StatisticsSection {
    TIME_SUMMARY,
    WORKOUTS_SUMMARY,
    WEEKLY_BALANCE,
    BEST_RECORDS,
    CONSISTENCY,
    // VOLUME_CHART, LOAD_PROGRESS, ACHIEVEMENTS removed
    CALORIES_METRIC,
    BPM_METRIC,
    DISTANCE_METRIC,
    SETS_METRIC
}

data class StatisticsUiState(
    val sections: List<StatisticsSection> = listOf(
        StatisticsSection.TIME_SUMMARY,
        StatisticsSection.WORKOUTS_SUMMARY,
        StatisticsSection.WEEKLY_BALANCE,
        StatisticsSection.BEST_RECORDS,
        StatisticsSection.CONSISTENCY,
        // Removed sections
        StatisticsSection.CALORIES_METRIC,
        StatisticsSection.BPM_METRIC,
        StatisticsSection.DISTANCE_METRIC,
        StatisticsSection.SETS_METRIC
    ),
    val isEditMode: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val radarData: List<RadarDataPoint> = emptyList(),
    val ghostData: List<RadarDataPoint>? = null,
    val radarScore: Int = 0
)

@HiltViewModel
class StatisticsScreenViewModel @Inject constructor(
    private val repository: StatisticsScreenRepository,
    private val exerciseStatsDao: ExerciseStatsDao,
    private val exerciseRepository: ExerciseRepository,
    private val routinesRepository: RoutinesRepository,
    private val radarCalculator: RadarStatsCalculator
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Load Widget Order
            launch {
                repository.statisticsWidgetOrder.collect { orderIds ->
                    val sections = orderIds.mapNotNull { id ->
                        try {
                            StatisticsSection.valueOf(id)
                        } catch (e: IllegalArgumentException) {
                            null
                        }
                    }
                    
                    // Ensure all sections are present
                    val allSections = StatisticsSection.values().toList()
                    val missingSections = allSections.filter { !sections.contains(it) }
                    val finalSections = sections + missingSections
                    
                    _uiState.update { it.copy(sections = finalSections) }
                }
            }

            // Load Radar Data
            launch {
                loadRadarData()
            }
        }
    }

    private suspend fun loadRadarData() {
        // 1. Fetch Exercises (Need metadata for categories)
        // Using "es" as default language for categories logic for now, or match user settings if available.
        // Assuming localized names don't affect the category/bodyPart keys which should be consistent.
        val exercises = exerciseRepository.getExercises("es").first() 
        
        // 2. Fetch Stats
        val stats = exerciseStatsDao.getAllStats().first()

        // 3. Fetch Active Weekly Routine (Ghost Data Source)
        // Logic: Find a weekly routine that covers TODAY.
        val allWeeklyRoutines = routinesRepository.getAllWeeklyRoutines().first()
        val today = LocalDate.now().toEpochDay() // Or timestamp depending on format. 
        // WeeklyRoutineEntity uses `startDate` and `endDate` as Long timestamps (ms).
        val nowMs = System.currentTimeMillis()
        
        val activeRoutine = allWeeklyRoutines.find { 
            // Simple check if now is within range. If start/end are 0, might be permanent or invalid.
            nowMs >= it.weeklyRoutine.startDate && nowMs <= it.weeklyRoutine.endDate
        } ?: allWeeklyRoutines.maxByOrNull { it.weeklyRoutine.endDate } // Fallback to latest if no active found

        // 4. Calculate
        val (actual, ghost) = radarCalculator.calculateWeeklyRadarData(exercises, stats, activeRoutine)
        
        // 5. Calculate Score
        // Simple placeholder score calculation logic
        val score = if (actual.isNotEmpty()) {
            (actual.map { it.value }.average() * 100).toInt().coerceIn(0, 100)
        } else 0

        _uiState.update { 
            it.copy(
                radarData = actual,
                ghostData = ghost,
                radarScore = score
            ) 
        }
    }

    fun toggleEditMode() {
        if (_uiState.value.isEditMode) {
            // Exiting edit mode - save
            saveOrder()
        }
        _uiState.update { it.copy(isEditMode = !it.isEditMode) }
    }

    fun moveItem(from: Int, to: Int) {
        val currentList = _uiState.value.sections.toMutableList()
        if (from in currentList.indices && to in currentList.indices) {
            // Move item from 'from' to 'to'
            val item = currentList.removeAt(from)
            currentList.add(to, item)
            _uiState.update { it.copy(sections = currentList, hasUnsavedChanges = true) }
        }
    }

    fun saveOrder() {
        viewModelScope.launch {
            repository.saveStatisticsWidgetOrder(
                _uiState.value.sections.map { it.name }
            )
            _uiState.update { it.copy(hasUnsavedChanges = false) }
        }
    }
}
