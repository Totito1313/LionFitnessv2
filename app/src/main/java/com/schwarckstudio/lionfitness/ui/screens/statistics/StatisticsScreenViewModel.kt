package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.StatisticsScreenRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Collections
import javax.inject.Inject

enum class StatisticsSection {
    TIME_SUMMARY,
    WORKOUTS_SUMMARY,
    WEEKLY_BALANCE,
    BEST_RECORDS,
    CONSISTENCY,
    VOLUME_CHART,
    LOAD_PROGRESS,
    CALORIES_METRIC,
    BPM_METRIC,
    DISTANCE_METRIC,
    SETS_METRIC,
    ACHIEVEMENTS
}

data class StatisticsUiState(
    val sections: List<StatisticsSection> = listOf(
        StatisticsSection.TIME_SUMMARY,
        StatisticsSection.WORKOUTS_SUMMARY,
        StatisticsSection.WEEKLY_BALANCE,
        StatisticsSection.BEST_RECORDS,
        StatisticsSection.CONSISTENCY,
        StatisticsSection.VOLUME_CHART,
        StatisticsSection.LOAD_PROGRESS,
        StatisticsSection.CALORIES_METRIC,
        StatisticsSection.BPM_METRIC,
        StatisticsSection.DISTANCE_METRIC,
        StatisticsSection.SETS_METRIC,
        StatisticsSection.ACHIEVEMENTS
    ),
    val isEditMode: Boolean = false,
    val hasUnsavedChanges: Boolean = false
)

@HiltViewModel
class StatisticsScreenViewModel @Inject constructor(
    private val repository: StatisticsScreenRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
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
