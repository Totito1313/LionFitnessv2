package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.mapper.howMeasured
import com.schwarckstudio.lionfitness.data.mapper.work
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.DraftExercise
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.logic.Supersets
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.routines.PlannedSet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineExercise
import com.schwarckstudio.lionfitness.ui.components.routines.detail.groupMuscles
import com.schwarckstudio.lionfitness.ui.navigation.EditorSession
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.util.inLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateRoutineState(
    val name: String = "",
    val iconKey: String? = null,
    /** El que le puso la persona; null si es el de lo que más trabaja. */
    val color: String? = null,
    val exercises: List<RoutineExercise> = emptyList(),
    val isSaving: Boolean = false
) {
    /** Cómo se verá en las listas. */
    val look: RoutineLook
        get() = RoutineLook("", name, iconKey, color, exercises = exercises.map { PlannedLine(it.exerciseId, it.name, it.work, it.measure, it.toEntities("")) })

    val totalSets: Int get() = exercises.sumOf { it.sets.size }

    /** Cada serie, lo que dure (un minuto si no se sabe) y tres de descanso. Tras correr no se descansa para otra serie. */
    val minutes: Int
        get() = exercises.sumOf { exercise ->
            val rest = if (exercise.measure == Measure.DISTANCE) 0 else REST_SECONDS
            exercise.sets.sumOf { (it.durationSeconds ?: SET_SECONDS) + rest }
        } / 60

    /** La dificultad que más se repite entre sus ejercicios. */
    val difficulty: Difficulty? get() = exercises.groupingBy { difficultyOf(it.difficulty) }.eachCount().maxByOrNull { it.value }?.key

    val muscleFocus: Map<String, Float>
        get() = groupMuscles(exercises.groupBy { it.muscleGroup.lowercase() }.mapValues { (_, list) -> list.sumOf { it.sets.size }.toFloat() })

    val muscleWork: BodyWork get() = exercises.map { it.work to it.sets.size }.totalWork()

    private companion object {
private const val SET_SECONDS = 60
private const val REST_SECONDS = 180

        fun difficultyOf(text: String): Difficulty = when {
            text.contains("beginner", ignoreCase = true) || text.contains("principiante", ignoreCase = true) -> Difficulty.BEGINNER
            text.contains("advanced", ignoreCase = true) || text.contains("avanzado", ignoreCase = true) -> Difficulty.ADVANCED
            else -> Difficulty.INTERMEDIATE
        }
    }
}

@HiltViewModel
class CreateRoutineViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CreateRoutineState())
    val state: StateFlow<CreateRoutineState> = _state.asStateFlow()

    private val session = EditorSession {
        loading?.cancel()
        original = null
        _state.value = CreateRoutineState()
    }
    private var loading: Job? = null

    /** La rutina que se edita. Null si se crea una nueva o se copia otra. */
    private var original: RoutineEntity? = null

    /** [onPreload] recibe los ejercicios con los que se abre, para ponerlos con sus pesos. */
    fun open(screen: Screen.CreateRoutine, onPreload: suspend (List<Exercise>) -> Unit = ::addExercises) {
        if (!session.open(screen)) return
        val withExercises = screen.preloadedExerciseIds.takeIf { it.isNotEmpty() && screen.routineId == null }
        loading = viewModelScope.launch {
            if (screen.routineId != null) load(screen.routineId, screen.isEditMode)
            // Con lo que se levanta en cada uno si ya se sabe; si no, vacíos
            else if (withExercises != null) onPreload(withExercises.mapNotNull { exerciseRepository.getExerciseById(it).firstOrNull() })
        }
    }

    fun close(screen: Screen) = session.close(screen)

    private suspend fun load(routineId: String, isEdit: Boolean) {
        val withExercises = routinesRepository.getRoutineWithExercises(routineId).first() ?: return
        val details = routinesRepository.getRoutineExercisesDetails(routineId).first()
        val sets = routinesRepository.getRoutineSets(routineId).first()
        val routine = withExercises.routine
        val byId = withExercises.exercises.associateBy { it.id }

        original = routine.takeIf { isEdit }
        val exercises = details.map { detail ->
            val exercise = byId[detail.exercise.id] ?: detail.exercise
            val planned = sets.filter { it.exerciseId == exercise.id }.sortedBy { it.setNumber }.mapIndexed { index, set ->
                PlannedSet(
                    number = index + 1,
                    type = set.type,
                    weight = set.targetWeight,
                    repsMin = set.repsMin.takeIf { it > 0 },
                    repsMax = set.repsMax,
                    rpe = set.targetRpe,
                    restSeconds = set.restTimeSeconds,
                    durationSeconds = set.timeDuration,
                    distance = set.distance,
                    percent = set.percent
                )
            }
            RoutineExercise(
                id = UUID.randomUUID().toString(),
                exerciseId = exercise.id,
                name = exercise.name,
                difficulty = exercise.difficulty,
                muscleGroup = exercise.target,
                work = exercise.work,
                measure = exercise.howMeasured,
                // Las rutinas antiguas solo guardaban cuántas series y un texto de repeticiones
                sets = planned.ifEmpty { List(detail.sets.coerceAtLeast(1)) { PlannedSet(it + 1, repsMin = detail.reps.toIntOrNull()) } },
                gifUrl = exercise.gifUrl,
                localMediaPath = exercise.localMediaPath,
                supersetId = detail.supersetGroupId,
                interval = Interval.read(detail.timing)
            )
        }
        _state.value = CreateRoutineState(
            name = if (isEdit) routine.name else "${routine.name} (${inLanguage("copia", "copy")})",
            iconKey = routine.iconKey,
            color = routine.color,
            exercises = exercises
        )
    }

    fun onNameChange(name: String) = _state.update { it.copy(name = name) }

    fun onIconSelected(iconKey: String) = _state.update { it.copy(iconKey = iconKey) }

    fun onColorSelected(color: String?) = _state.update { it.copy(color = color) }

    fun addExercises(new: List<Exercise>) = _state.update { state ->
        val added = new.map {
            RoutineExercise(
                id = UUID.randomUUID().toString(),
                exerciseId = it.id,
                name = it.name,
                difficulty = it.difficulty,
                muscleGroup = it.target,
                work = it.work,
                measure = it.measure,
                gifUrl = it.gifUrl,
                localMediaPath = it.localMediaPath
            )
        }
        // Las series se guardan por ejercicio: repetirlo mezclaría las de uno con las del otro
        state.copy(exercises = (state.exercises + added).distinctBy { it.exerciseId })
    }

    /** Con lo que se le pide a cada uno: series, repeticiones y el peso que ya se levanta. */
    fun addDrafts(new: List<DraftExercise>) = _state.update { state ->
        val added = new.map { draft ->
            val one = draft.exercise
            RoutineExercise(
                id = UUID.randomUUID().toString(), exerciseId = one.id, name = one.name, difficulty = one.difficulty, muscleGroup = one.target, work = one.work, measure = one.measure, gifUrl = one.gifUrl, localMediaPath = one.localMediaPath,
                sets = List(draft.sets.coerceAtLeast(1)) {
                    PlannedSet(
                        it + 1, weight = draft.kilos, repsMin = draft.reps?.first, repsMax = draft.reps?.last?.takeIf { last -> last > draft.reps.first }, rpe = draft.rpe, durationSeconds = draft.seconds, distance = draft.meters,
                        // El de siempre no se escribe: si se cambia en Ajustes, aquí también
                        restSeconds = draft.restSeconds.takeIf { rest -> rest != DraftExercise.USUAL_REST }
                    )
                }
            )
        }
        state.copy(exercises = (state.exercises + added).distinctBy { it.exerciseId })
    }

    /** Los que se llaman así en el catálogo, no en la rutina. */
    fun removeByExercise(exerciseIds: Set<String>) {
        if (exerciseIds.isEmpty()) return
        _state.update { state -> state.copy(exercises = state.exercises.filter { it.exerciseId !in exerciseIds }) }
        tidySupersets()
    }

    /** El peso de todas sus series, en kilos o como parte del máximo. */
    fun setPercent(id: String, on: Boolean) = editSets(id) { sets -> sets.map { if (on) it.copy(percent = it.percent ?: 0, weight = null) else it.copy(percent = null) } }

    /** Le pone reloj a un ejercicio, y a los que van con él en superserie las vueltas que les tocan. Null se lo quita. */
    fun setInterval(id: String, interval: Interval?) = _state.update { state ->
        val leader = state.exercises.find { it.id == id } ?: return@update state
        val members = if (leader.supersetId == null) listOf(id) else state.exercises.filter { it.supersetId == leader.supersetId }.map { it.id }
        state.copy(exercises = state.exercises.map { exercise ->
            val member = members.indexOf(exercise.id).takeIf { it >= 0 } ?: return@map exercise
            val sets = if (interval == null) exercise.sets else List(interval.setsOf(member, members.size)) { at -> (exercise.sets.getOrNull(at) ?: exercise.sets.last()).copy(number = at + 1) }
            exercise.copy(interval = interval.takeIf { member == 0 }, sets = sets)
        })
    }

    fun setRest(id: String, seconds: Int?) = editSets(id) { sets -> sets.map { it.copy(restSeconds = seconds) } }

    fun removeExercise(id: String) {
        _state.update { state -> state.copy(exercises = state.exercises.filter { it.id != id }) }
        tidySupersets()
    }

    /** Superserie con el ejercicio de abajo. */
    fun linkWithNext(id: String) = editSupersets { ids -> Supersets.link(ids, indexOf(id)) { UUID.randomUUID().toString() } }

    fun unlink(id: String) = editSupersets { ids -> Supersets.unlink(ids, indexOf(id)) }

    /** Al soltar un ejercicio, y no mientras se arrastra: pasar por encima de una superserie no la rompe. */
    fun tidySupersets() = editSupersets(Supersets::tidy)

    private fun indexOf(id: String) = _state.value.exercises.indexOfFirst { it.id == id }

    private fun editSupersets(change: (List<String?>) -> List<String?>) = _state.update { state ->
        val ids = change(state.exercises.map { it.supersetId })
        state.copy(exercises = state.exercises.mapIndexed { index, it -> it.copy(supersetId = ids[index]) })
    }

    fun moveExercise(fromId: String, toId: String) = _state.update { state ->
        val from = state.exercises.indexOfFirst { it.id == fromId }
        val to = state.exercises.indexOfFirst { it.id == toId }
        if (from < 0 || to < 0) state
        else state.copy(exercises = state.exercises.toMutableList().apply { add(to, removeAt(from)) })
    }

    fun updateSet(id: String, index: Int, set: PlannedSet) = editSets(id) { sets ->
        sets.mapIndexed { i, old -> if (i == index) set else old }
    }

    /** La serie nueva parte de la anterior: casi siempre es igual. */
    fun addSet(id: String) = editSets(id) { sets -> sets + (sets.lastOrNull() ?: PlannedSet(1)) }

    fun removeSet(id: String, index: Int) = editSets(id) { sets -> sets.filterIndexed { i, _ -> i != index } }

    private fun editSets(id: String, change: (List<PlannedSet>) -> List<PlannedSet>) = _state.update { state ->
        state.copy(exercises = state.exercises.map { exercise ->
            if (exercise.id != id) exercise
            else exercise.copy(sets = change(exercise.sets).mapIndexed { index, set -> set.copy(number = index + 1) })
        })
    }

    fun save(onSaved: (routineId: String) -> Unit) {
        val state = _state.value
        if (state.isSaving || state.name.isBlank() || state.exercises.isEmpty()) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val old = original
            val id = old?.id ?: UUID.randomUUID().toString()
            val base = old ?: newRoutine(id)
            val names = state.exercises.take(3).joinToString(", ") { it.name }
            val routine = base.copy(
                name = state.name.trim(),
                description = if (state.exercises.size > 3) "$names..." else names,
                muscleGroups = state.exercises.map { MuscleGroup.parse(it.muscleGroup) }.distinct(),
                difficulty = state.difficulty ?: Difficulty.INTERMEDIATE,
                setVolume = state.totalSets,
                caloriesBurned = calories(state),
                suggestedDuration = state.minutes * 60_000L,
                iconKey = state.iconKey,
                color = state.color,
                isSynced = false
            )
            val supersets = Supersets.tidy(state.exercises.map { it.supersetId })
            routinesRepository.saveRoutine(
                routine,
                state.exercises.mapIndexed { order, exercise ->
                    RoutineExerciseCrossRef(
                        routineId = id,
                        exerciseId = exercise.exerciseId,
                        orderIndex = order,
                        sets = exercise.sets.size,
                        reps = exercise.sets.firstOrNull()?.repsText ?: "0",
                        supersetGroupId = supersets[order],
                        timing = exercise.interval?.write()
                    )
                },
                state.exercises.flatMap { it.toEntities(id) }
            )
            NavigationResultManager.setRoutineResult(id)
            onSaved(id)
        }
    }

    private fun newRoutine(id: String) = RoutineEntity(
        id = id,
        name = "",
        description = "",
        isAiCreated = false,
        isSynced = false,
        executionCount = 0,
        userNotes = "",
        equipmentUsed = emptyList(),
        muscleGroups = emptyList(),
        lastPerformed = null,
        difficulty = Difficulty.INTERMEDIATE,
        recordsInRoutine = emptyList(),
        weightVolume = 0.0,
        setVolume = 0,
        achievedRecords = emptyList(),
        caloriesBurned = 0,
        userBpm = 0,
        avgRir = 0f,
        activeDuration = 0,
        userDuration = 0,
        suggestedDuration = 0,
        iconKey = null,
        isImported = false
    )

    /** Unas 5 kcal por minuto de fuerza y 8 si hay cardio. */
    private fun calories(state: CreateRoutineState): Int {
        val hasCardio = state.exercises.any { MuscleGroup.parse(it.muscleGroup) == MuscleGroup.CARDIO }
        return state.minutes * if (hasCardio) 8 else 5
    }
}
