package com.schwarckstudio.lionfitness.ui.screens.exercises

import kotlinx.coroutines.flow.filterNotNull
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.usecase.GetExercisesUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SyncExercisesUseCase
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

/** Qué ejercicios se ven. */
sealed interface ExerciseFilter {
    data object All : ExerciseFilter

    /** Los creados por la persona. */
    data object Mine : ExerciseFilter
    data class Muscle(val group: MuscleGroup) : ExerciseFilter
}

data class ExercisesUiState(
    val isLoading: Boolean = true,
    /** Se están bajando del servidor. Con el catálogo vacío, es lo único que hay que esperar. */
    val isSyncing: Boolean = false,
    /** Cuántos hay en total, sin filtrar. */
    val catalogSize: Int = 0,
    val exercises: List<ExerciseItem> = emptyList(),
    val filters: List<ExerciseFilter> = emptyList()
)

data class ExerciseItem(val exercise: Exercise, val muscle: MuscleGroup) {
    val id: String get() = exercise.id
    val searchText: String = exercise.name.forSearch()
}

@HiltViewModel
class ExercisesViewModel @Inject constructor(
    getExercises: GetExercisesUseCase,
    private val syncExercises: SyncExercisesUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _filter = MutableStateFlow<ExerciseFilter>(ExerciseFilter.All)
    val filter: StateFlow<ExerciseFilter> = _filter.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()

    private val isSyncing = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val catalog: StateFlow<List<ExerciseItem>?> = settingsRepository.language
        .flatMapLatest { getExercises(it) }
        .map { exercises -> exercises.map { ExerciseItem(it, it.muscleGroup()) } }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val uiState: StateFlow<ExercisesUiState> = combine(catalog, _query, _filter, isSyncing) { catalog, query, filter, syncing ->
        if (catalog == null) return@combine ExercisesUiState(isSyncing = syncing)
        val words = query.forSearch().split(' ').filter { it.isNotBlank() }
        val muscles = catalog.map { it.muscle }.toSet()
        ExercisesUiState(
            isLoading = false,
            isSyncing = syncing,
            catalogSize = catalog.size,
            exercises = catalog.filter { item ->
                val fits = when (filter) {
                    ExerciseFilter.All -> true
                    ExerciseFilter.Mine -> item.exercise.isCustom
                    is ExerciseFilter.Muscle -> item.muscle == filter.group
                }
                fits && words.all { it in item.searchText }
            },
            filters = listOf(ExerciseFilter.All, ExerciseFilter.Mine) + MuscleGroup.entries.filter { it in muscles }.map { ExerciseFilter.Muscle(it) }
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExercisesUiState())

    init {
        sync()
    }

    /** Lo que ya está en el teléfono se ve desde el principio; esto solo lo pone al día. */
    fun sync() {
        if (!isSyncing.compareAndSet(expect = false, update = true)) return
        viewModelScope.launch {
            try {
                syncExercises(settingsRepository.language.first())
            } finally {
                isSyncing.value = false
            }
        }
    }

    fun setQuery(query: String) {
        _query.value = query
    }

    fun setFilter(filter: ExerciseFilter) {
        _filter.value = filter
    }

    fun toggleSelection(exerciseId: String) = _selectedIds.update { if (exerciseId in it) it - exerciseId else it + exerciseId }

    /** Se entregan en el orden en que se marcaron. */
    fun confirmSelection() = deliver(_selectedIds.value)

    /** Elige uno solo. */
    fun pick(exerciseId: String) = deliver(setOf(exerciseId))

    private fun deliver(ids: Set<String>) {
        val byId = catalog.value.orEmpty().associateBy { it.id }
        NavigationResultManager.setResult(ids.mapNotNull { byId[it]?.exercise })
    }

    /** Para cambiar un ejercicio se empieza por los del mismo músculo. */
    fun suggestInsteadOf(exerciseId: String) {
        viewModelScope.launch {
            val muscle = catalog.filterNotNull().first().find { it.id == exerciseId }?.muscle ?: return@launch
            _filter.value = ExerciseFilter.Muscle(muscle)
        }
    }

    /** Al salir de la lista: la próxima vez se empieza de cero. */
    fun reset() {
        _query.value = ""
        _filter.value = ExerciseFilter.All
        _selectedIds.value = emptySet()
    }
}

fun Exercise.muscleGroup(): MuscleGroup = MuscleGroup.parse(target).takeIf { it != MuscleGroup.OTHER } ?: MuscleGroup.parse(bodyPart)

/** Para buscar sin que importen las mayúsculas ni las tildes. */
internal fun String.forSearch(): String = Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
