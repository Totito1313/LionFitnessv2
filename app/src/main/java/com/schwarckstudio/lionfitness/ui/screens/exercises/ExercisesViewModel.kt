package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.isStaple
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetExercisesUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SyncExercisesUseCase
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.util.equipmentLabel
import com.schwarckstudio.lionfitness.util.forSearch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Qué ejercicios se ven. */
sealed interface ExerciseFilter {
    data object All : ExerciseFilter

    /** Los últimos que se entrenaron, del más reciente al más antiguo. */
    data object Recent : ExerciseFilter

    data object Favorites : ExerciseFilter

    /** Los creados por la persona. */
    data object Mine : ExerciseFilter
    data class Group(val group: MuscleGroup) : ExerciseFilter
}

data class ExercisesUiState(
    val isLoading: Boolean = true,
    /** Se están bajando del servidor. Con el catálogo vacío, es lo único que hay que esperar. */
    val isSyncing: Boolean = false,
    /** Cuántos hay en total, sin filtrar. */
    val catalogSize: Int = 0,
    val exercises: List<ExerciseItem> = emptyList(),
    val filters: List<ExerciseFilter> = emptyList(),
    /** Con qué búsqueda y filtro se hizo [exercises]: si cambia, la lista es otra y se ve desde arriba. */
    val shownFor: Any? = null
)

data class ExerciseItem(val exercise: Exercise, val muscle: MuscleGroup) {
    val id: String get() = exercise.id
    val work: BodyWork = exercise.work

    /** También se encuentra por músculo y por equipo: "pecho mancuernas". */
    val searchText: String = listOf(exercise.name, muscle.label, Muscle.parse(exercise.target)?.label.orEmpty(), equipmentLabel(exercise.equipment)).joinToString(" ").forSearch()
}

@HiltViewModel
class ExercisesViewModel @Inject constructor(
    getExercises: GetExercisesUseCase,
    private val syncExercises: SyncExercisesUseCase,
    private val settingsRepository: SettingsRepository,
    workoutRepository: WorkoutRepository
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

    /** Los entrenados, del más reciente al más antiguo. */
    private val recent: Flow<List<String>> = workoutRepository.getAllSessionsWithSets()
        .map { sessions -> sessions.sortedByDescending { it.session.startTime }.flatMap { (_, sets) -> sets.sortedBy { it.completedAt }.map { it.exerciseId } }.distinct() }
        .onStart { emit(emptyList()) }

    /** Al cambiar un ejercicio, los del mismo músculo van primero. */
    private val alike = MutableStateFlow<Set<Muscle>>(emptySet())

    val uiState: StateFlow<ExercisesUiState> = combine(catalog, _query, _filter, combine(recent, alike, ::Pair), isSyncing) { catalog, query, filter, (recent, alike), syncing ->
        if (catalog == null) return@combine ExercisesUiState(isSyncing = syncing)
        val words = query.forSearch().split(' ').filter { it.isNotBlank() }
        val muscles = catalog.map { it.muscle }.toSet()
        ExercisesUiState(
            isLoading = false,
            isSyncing = syncing,
            catalogSize = catalog.size,
            exercises = (if (filter == ExerciseFilter.Recent) recent.mapNotNull(catalog.associateBy { it.id }::get) else catalog).filter { item ->
                val fits = when (filter) {
                    ExerciseFilter.All, ExerciseFilter.Recent -> true
                    ExerciseFilter.Favorites -> item.exercise.isFavorite
                    ExerciseFilter.Mine -> item.exercise.isCustom
                    is ExerciseFilter.Group -> item.muscle == filter.group
                }
                fits && words.all { it in item.searchText }
            }.let { list ->
                // Al buscar, primero los que la persona hace y luego los de toda la vida: «press» no empieza por el que nadie conoce
                if (words.isEmpty() || filter == ExerciseFilter.Recent) list
                else recent.withIndex().associate { it.value to it.index }.let { last -> list.sortedWith(compareBy<ExerciseItem> { last[it.id] ?: Int.MAX_VALUE }.thenByDescending { it.exercise.isStaple }) }
            }.let { list -> if (alike.isEmpty()) list else list.sortedByDescending { Muscle.parse(it.exercise.target) in alike } },
            filters = listOfNotNull(ExerciseFilter.All, ExerciseFilter.Recent.takeIf { recent.isNotEmpty() },
                ExerciseFilter.Favorites.takeIf { catalog.any { it.exercise.isFavorite } || filter == ExerciseFilter.Favorites }, ExerciseFilter.Mine) +
                MuscleGroup.entries.filter { it in muscles }.map { ExerciseFilter.Group(it) },
            shownFor = Triple(query, filter, alike)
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
        reset()
        viewModelScope.launch {
            val item = catalog.filterNotNull().first().find { it.id == exerciseId } ?: return@launch
            alike.value = Muscle.allIn(item.exercise.target)
            _filter.value = ExerciseFilter.Group(item.muscle)
        }
    }

    /** Al salir de la lista: la próxima vez se empieza de cero. */
    fun reset() {
        _query.value = ""
        _filter.value = ExerciseFilter.All
        alike.value = emptySet()
        _selectedIds.value = emptySet()
    }
}

fun Exercise.muscleGroup(): MuscleGroup = MuscleGroup.parse(target).takeIf { it != MuscleGroup.OTHER } ?: MuscleGroup.parse(bodyPart)
