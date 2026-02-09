package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.usecase.GetExercisesUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SyncExercisesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

import com.schwarckstudio.lionfitness.data.repository.SettingsRepository

@HiltViewModel
class ExercisesViewModel @Inject constructor(
    private val getExercisesUseCase: GetExercisesUseCase,
    private val syncExercisesUseCase: SyncExercisesUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedFilter = MutableStateFlow<String?>(null)
    val selectedFilter: StateFlow<String?> = _selectedFilter

    // Persistence State
    var scrollIndex: Int = 0
    var scrollOffset: Int = 0
    
    // Chip Persistence
    var chipScrollIndex: Int = 0
    var chipScrollOffset: Int = 0

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive

    private val _showFilters = MutableStateFlow(false)
    val showFilters: StateFlow<Boolean> = _showFilters

    fun setSearchActive(active: Boolean) {
        _isSearchActive.value = active
    }

    fun setShowFilters(show: Boolean) {
        _showFilters.value = show
    }

    fun updateScrollState(index: Int, offset: Int) {
        scrollIndex = index
        scrollOffset = offset
    }
    
    fun updateChipScrollState(index: Int, offset: Int) {
        chipScrollIndex = index
        chipScrollOffset = offset
    }
    
    fun resetPersistence() {
        scrollIndex = 0
        scrollOffset = 0
        chipScrollIndex = 0
        chipScrollOffset = 0
        _isSearchActive.value = false
        _showFilters.value = false
        _searchQuery.value = ""
        _selectedFilter.value = null
        _selectedIds.value = emptySet()
    }
    


    // Correct approach with flatMapLatest for Language-dependent UseCase if needed,
    // Shared flow of exercises based on language
    private val exercisesFlow = settingsRepository.language.flatMapLatest { language ->
        syncExercisesUseCase(language)
        getExercisesUseCase(language)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val distinctTargets: StateFlow<List<String>> = exercisesFlow.map { exercises ->
        exercises.map { it.target.lowercase() }
            .distinct()
            .filter { it.isNotEmpty() }
            .sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<ExercisesUiState> = combine(
        _searchQuery,
        _selectedFilter,
        settingsRepository.language,
        exercisesFlow
    ) { query, filter, language, exercises ->
        val filtered = exercises.filter { exercise ->
            val matchesSearch = exercise.name.contains(query, ignoreCase = true)
            // Filter by TARGET
            val matchesTarget = filter == null || exercise.target.equals(filter, ignoreCase = true)
            matchesSearch && matchesTarget
        }
        ExercisesUiState(
            isLoading = exercises.isEmpty() && query.isNotEmpty(), // simple loading logic
            exercises = filtered,
            language = language
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExercisesUiState(isLoading = true))

    private fun filterExercises(
        exercises: List<Exercise>,
        query: String,
        filter: String?
    ): ExercisesUiState {
        val filtered = exercises.filter { exercise ->
            val matchesSearch = exercise.name.contains(query, ignoreCase = true)
            // Filter by TARGET instead of BodyPart
            val matchesTarget = filter == null || exercise.target.equals(filter, ignoreCase = true)
            matchesSearch && matchesTarget
        }
        return ExercisesUiState(
            isLoading = exercises.isEmpty() && query.isNotEmpty(),
            exercises = filtered
        )
    }

    // Selection Persistence
    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds: StateFlow<Set<String>> = _selectedIds

    fun toggleSelection(exerciseId: String) {
        _selectedIds.value = if (_selectedIds.value.contains(exerciseId)) {
            _selectedIds.value - exerciseId
        } else {
            _selectedIds.value + exerciseId
        }
    }

    fun confirmSelection() {
        val allExercises = exercisesFlow.value
        val selected = allExercises.filter { it.id in _selectedIds.value }
        com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager.setResult(selected)
        _selectedIds.value = emptySet()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterSelected(filter: String?) {
        _selectedFilter.value = filter
    }
}

data class ExercisesUiState(
    val isLoading: Boolean = false,
    val exercises: List<Exercise> = emptyList(),
    val language: String = "es"
)
