package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanOption
import com.schwarckstudio.lionfitness.ui.components.routines.detail.groupMuscles
import com.schwarckstudio.lionfitness.ui.navigation.EditorSession
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.util.WEEK_DAY_CODES
import com.schwarckstudio.lionfitness.util.weekDayIndex
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import com.schwarckstudio.lionfitness.util.inLanguage

/** Una rutina que se puede poner en un día. */
data class RoutineOption(
    override val id: String,
    override val name: String,
    val minutes: Int,
    val exercises: Int,
    val sets: Int,
    val difficulty: Difficulty,
    /** Series por músculo. */
    val muscles: Map<String, Float>
) : PlanOption {
    override val summary: String get() = "$minutes min  ·  " +
        (if (exercises == 1) inLanguage("1 ejercicio", "1 exercise") else inLanguage("$exercises ejercicios", "$exercises exercises")) + "  ·  ${difficulty.label}"
}

data class CreateWeeklyState(
    val name: String = "",
    val iconKey: String? = null,
    /** De lunes a domingo. Un día sin rutinas es de descanso. */
    val days: List<List<RoutineOption>> = List(WEEK_DAY_CODES.size) { emptyList() },
    val isSaving: Boolean = false
) {
    val routines: List<RoutineOption> get() = days.flatten()
    val trainingDays: Int get() = days.count { it.isNotEmpty() }
    val minutes: Int get() = routines.sumOf { it.minutes }
    val difficulty: Difficulty get() = routines.groupingBy { it.difficulty }.eachCount().maxByOrNull { it.value }?.key ?: Difficulty.INTERMEDIATE
    val muscleFocus: Map<String, Float>
        get() = routines.flatMap { it.muscles.entries }.groupBy({ it.key }, { it.value }).mapValues { it.value.sum() }
}

@HiltViewModel
class CreateWeeklyRoutineViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CreateWeeklyState())
    val state: StateFlow<CreateWeeklyState> = _state.asStateFlow()

    val options: StateFlow<List<RoutineOption>> = routinesRepository.getAllIndividualRoutines()
        .map { all -> all.map { it.toOption() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val session = EditorSession {
        loading?.cancel()
        original = null
        dayWaiting = null
        _state.value = CreateWeeklyState()
    }
    private var loading: Job? = null
    private var original: WeeklyRoutineEntity? = null

    /** El día que espera la rutina que se fue a crear. */
    private var dayWaiting: Int? = null

    fun open(screen: Screen.CreateWeeklyRoutine) {
        val created = NavigationResultManager.consumeRoutineResult()
        if (session.open(screen)) {
            if (screen.weeklyRoutineId != null) loading = viewModelScope.launch { load(screen.weeklyRoutineId, screen.isEditMode) }
        } else {
            val day = dayWaiting
            if (created != null && day != null) addById(day, created)
            dayWaiting = null
        }
    }

    fun close(screen: Screen) = session.close(screen)

    fun waitForRoutine(day: Int) {
        dayWaiting = day
    }

    private suspend fun load(id: String, isEdit: Boolean) {
        val withRoutines = routinesRepository.getWeeklyRoutineWithRoutines(id).first() ?: return
        val weekly = withRoutines.weeklyRoutine
        val refs = routinesRepository.getWeeklyRoutineCrossRefs(id).first().sortedBy { it.orderInDay }
        val byId = refs.map { it.routineId }.distinct()
            .mapNotNull { routinesRepository.getRoutineWithExercises(it).first()?.toOption() }
            .associateBy { it.id }
        original = weekly.takeIf { isEdit }
        _state.value = CreateWeeklyState(
            name = if (isEdit) weekly.name else "${weekly.name} (${inLanguage("copia", "copy")})",
            iconKey = weekly.iconKey,
            days = WEEK_DAY_CODES.indices.map { day -> refs.filter { weekDayIndex(it.dayOfWeek) == day }.mapNotNull { byId[it.routineId] } }
        )
    }

    private suspend fun RoutineWithExercises.toOption(): RoutineOption {
        val sets = routinesRepository.getRoutineSets(routine.id).first().groupingBy { it.exerciseId }.eachCount()
        return RoutineOption(
            id = routine.id,
            name = routine.name,
            minutes = (routine.suggestedDuration / 60_000).toInt(),
            exercises = exercises.size,
            sets = sets.values.sum(),
            difficulty = routine.difficulty,
            muscles = groupMuscles(exercises.groupBy { it.target.lowercase() }
                .mapValues { (_, list) -> list.sumOf { sets[it.id] ?: 1 }.toFloat() })
        )
    }

    fun onNameChange(name: String) = _state.update { it.copy(name = name) }

    fun onIconSelected(iconKey: String) = _state.update { it.copy(iconKey = iconKey) }

    /** Pone la rutina de ese día en lugar de la que hubiera: una semana lleva hasta siete, una por día, y es la que luego toca y se cuenta. */
    fun addToDay(day: Int, routine: RoutineOption) = editDay(day) { listOf(routine) }

    /** Pasa una rutina de un día a otro. Si allí ya había una, se cambian el sitio. */
    fun move(from: Int, to: Int, routineId: String) = _state.update { state ->
        val routine = state.days.getOrNull(from)?.find { it.id == routineId }
        if (routine == null || from == to || to !in state.days.indices) return@update state
        state.copy(days = state.days.mapIndexed { day, there -> when (day) { to -> listOf(routine); from -> (there - routine + state.days[to]).take(1); else -> there } })
    }

    fun addById(day: Int, routineId: String) {
        viewModelScope.launch {
            routinesRepository.getRoutineWithExercises(routineId).first()?.let { addToDay(day, it.toOption()) }
        }
    }

    fun removeFromDay(day: Int, routineId: String) = editDay(day) { list -> list.filter { it.id != routineId } }

    private fun editDay(day: Int, change: (List<RoutineOption>) -> List<RoutineOption>) = _state.update { state ->
        state.copy(days = state.days.mapIndexed { index, list -> if (index == day) change(list) else list })
    }

    /** Con [use], además empieza a seguirse esta semana. */
    fun save(use: Boolean = false, onSaved: () -> Unit) {
        val state = _state.value
        if (state.isSaving || state.name.isBlank() || state.trainingDays == 0) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val id = original?.id ?: UUID.randomUUID().toString()
            val total = state.muscleFocus.values.sum().coerceAtLeast(1f)
            val focus = state.muscleFocus.mapValues { it.value / total }
            val weekly = (original ?: newWeekly(id)).copy(
                name = state.name.trim(),
                difficulty = state.difficulty,
                muscleFocusStats = focus,
                compositionQuality = balanceOf(focus),
                totalTime = state.minutes * 60_000L,
                setVolume = state.routines.sumOf { it.sets },
                daysPerWeek = state.trainingDays,
                iconKey = state.iconKey,
                isSynced = false
            )
            val days = state.days.flatMapIndexed { day, routines ->
                routines.mapIndexed { order, routine -> WeeklyRoutineRoutineCrossRef(weeklyRoutineId = id, routineId = routine.id, dayOfWeek = WEEK_DAY_CODES[day], orderInDay = order) }
            }
            try {
                routinesRepository.saveWeeklyRoutine(weekly, days)
            } catch (problem: Exception) {
                // Sin sitio en el teléfono, por ejemplo: lo hecho sigue ahí para volver a intentarlo
                _state.update { it.copy(isSaving = false) }
                throw problem
            }
            if (use) routinesRepository.setWeeklyRoutineActive(id)
            NavigationResultManager.setWeeklyResult(id)
            onSaved()
        }
    }

    /** Qué tan repartido está el trabajo entre músculos, de 0 a 1. */
    private fun balanceOf(focus: Map<String, Float>): Float {
        if (focus.isEmpty()) return 0f
        val mean = focus.values.average()
        val variance = focus.values.map { (it - mean) * (it - mean) }.average()
        return (1 - variance / 0.25).coerceIn(0.0, 1.0).toFloat()
    }

    private fun newWeekly(id: String): WeeklyRoutineEntity {
        val now = System.currentTimeMillis()
        return WeeklyRoutineEntity(
            id = id,
            name = "",
            description = "",
            difficulty = Difficulty.INTERMEDIATE,
            muscleFocusStats = emptyMap(),
            totalTime = 0,
            compositionQuality = 0f,
            isActive = false,
            isAiCreated = false,
            setVolume = 0,
            isProgramExecution = false,
            isIndividualExecution = false,
            isSynced = false,
            aiAnalysis = "",
            executionCount = 0,
            userNotes = "",
            startDate = now,
            endDate = now + 7L * 24 * 60 * 60 * 1000,
            lastPerformed = null,
            recordsInRoutine = emptyList(),
            weightVolume = 0.0,
            dailyCalories = emptyMap(),
            weeklyBpm = emptyMap(),
            avgRir = 0f
        )
    }
}
