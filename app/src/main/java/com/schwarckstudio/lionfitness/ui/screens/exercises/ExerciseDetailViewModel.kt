package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.CompetitorData
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.relation.WorkoutSessionWithSets
import com.schwarckstudio.lionfitness.data.mapper.toEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Gender
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.Care
import com.schwarckstudio.lionfitness.domain.logic.CompetitorPlace
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.MOST_REPS
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.SimilarExercise
import com.schwarckstudio.lionfitness.domain.logic.competitionLift
import com.schwarckstudio.lionfitness.domain.logic.estimatedOneRepMax
import com.schwarckstudio.lionfitness.domain.logic.place
import com.schwarckstudio.lionfitness.domain.logic.similarTo
import com.schwarckstudio.lionfitness.domain.logic.strains
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetExerciseDetailUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetExercisesUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetNextLoadUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetRoutineLooksUseCase
import com.schwarckstudio.lionfitness.domain.usecase.LoadBase
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.screens.training.components.sessionsOf
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** [sessions] va de la más reciente a la más antigua; [routines] son las que lo llevan, y [similar], otros que trabajan lo mismo. */
data class ExerciseDetailUiState(
    val exercise: Exercise? = null, val sessions: List<ExerciseSession>? = null, val nextLoad: NextLoad? = null,
    val base: LoadBase? = null, val routines: List<RoutineLook> = emptyList(), val similar: List<SimilarExercise> = emptyList(),
    /** La zona que la persona cuida y este ejercicio carga, y otro parecido que no la carga. */
    val care: Care? = null, val instead: Exercise? = null,
    /** Solo en los tres de competición: dónde queda uno. [lacksBody]: falta saber cuánto pesa la persona, o con quién compararla. */
    val rivals: CompetitorPlace? = null, val lacksBody: Boolean = false
)

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    getExercise: GetExerciseDetailUseCase,
    private val workouts: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    getNextLoad: GetNextLoadUseCase,
    getExercises: GetExercisesUseCase,
    private val settings: SettingsRepository,
    private val competitors: CompetitorData,
    private val body: BodyDao,
    private val users: UserRepository,
    getLooks: GetRoutineLooksUseCase
) : ViewModel() {

    private val exerciseId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ExerciseDetailUiState> = exerciseId.filterNotNull()
        .flatMapLatest { id ->
            // Lo suyo sale enseguida; lo que hay que buscar entre todo lo demás se añade cuando está
            val catalog = settings.language.flatMapLatest { getExercises(it) }
            val around = combine(getExercise(id).filterNotNull(), catalog, getLooks(), workouts.getAllSessionsWithSets(), settings.coachWish) { exercise, all, looks, sessions, wish ->
                val times = sessions.flatMap { (_, sets) -> sets.map { it.exerciseId }.distinct() }.groupingBy { it }.eachCount()
                looks.byId.values.filter { look -> look.exercises.any { it.exerciseId == id } } to similarTo(exercise, all, times, gear = wish.gear)
            }.flowOn(Dispatchers.Default).onStart { emit(emptyList<RoutineLook>() to emptyList()) }
            combine(getExercise(id), workouts.getAllSessionsWithSets(), around, settings.care) { exercise, all, (routines, similar), cares ->
                val care = exercise?.let { one -> cares.firstOrNull { one.strains(listOf(it)) } }
                val (rivals, lacksBody) = rivalsOf(id, all)
                ExerciseDetailUiState(exercise, all.sessionsOf(id), getNextLoad(id), exercise?.let { baseOf(it) }, routines, similar, care, if (care == null) null else similar.firstOrNull { !it.exercise.strains(cares) }?.exercise, rivals, lacksBody)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseDetailUiState())

    /** El máximo es el calculado de su mejor serie: quien entrena no suele probar una sola repetición. */
    private suspend fun rivalsOf(id: String, all: List<WorkoutSessionWithSets>): Pair<CompetitorPlace?, Boolean> {
        val lift = competitionLift(id) ?: return null to false
        val max = all.flatMap { it.sets }.filter { it.exerciseId == id && it.weight > 0 && it.reps > 0 }.maxOfOrNull { estimatedOneRepMax(it.weight, it.reps.coerceAtMost(MOST_REPS)) } ?: return null to false
        val profile = users.profile.first()
        val isFemale = when (Gender.from(profile.gender)) { Gender.FEMALE -> true; Gender.MALE -> false; else -> null }
        val weight = body.getAll().first().filter { it.metric == BodyMetric.WEIGHT }.maxByOrNull { it.day }?.value ?: profile.weight
        if (isFemale == null || weight == null || weight <= 0) return null to true
        return withContext(Dispatchers.IO) { competitors.table }.place(isFemale, weight, lift, max) to false
    }

    /** La etiqueta que ya traía la máquina: se recuerda de qué ejercicio es. */
    fun linkSticker(tag: String) {
        val exercise = uiState.value.exercise ?: return
        viewModelScope.launch { settings.linkSticker(tag, exercise.id) }
    }

    fun toggleFavorite() {
        val exercise = uiState.value.exercise ?: return
        viewModelScope.launch { exerciseRepository.setFavorite(exercise.id, !exercise.isFavorite) }
    }

    /** De dónde salen sus porcentajes, si levanta peso. */
    private suspend fun baseOf(exercise: Exercise): LoadBase? =
        if (exercise.measure != Measure.WEIGHT) null else LoadBase.of(exercise.toEntity(), workouts.getWorkingSets(exercise.id), settings.availablePlates.first(), System.currentTimeMillis())

    fun setTrainingMax(kilos: Double?) {
        val exercise = uiState.value.exercise ?: return
        viewModelScope.launch { exerciseRepository.setTrainingMax(exercise.id, kilos) }
    }

    fun setLoadRule(rule: LoadRule?) {
        val exercise = uiState.value.exercise ?: return
        viewModelScope.launch { exerciseRepository.setLoadRule(exercise.id, rule) }
    }

    fun setExerciseId(id: String) {
        exerciseId.value = id
    }
}
