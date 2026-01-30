package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.ui.components.routines.creation.ExerciseSet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineExercise
import com.schwarckstudio.lionfitness.ui.components.statistics.RadarDataPoint
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CreateRoutineViewModel
@Inject
constructor(
        private val routinesRepository:
                com.schwarckstudio.lionfitness.data.repository.RoutinesRepository,
        private val exerciseRepository:
                com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
) : ViewModel() {

    private val _routineName = MutableStateFlow("")
    val routineName: StateFlow<String> = _routineName.asStateFlow()

    private val _duration = MutableStateFlow("")
    val duration: StateFlow<String> = _duration.asStateFlow()

    private val _level = MutableStateFlow("")
    val level: StateFlow<String> = _level.asStateFlow()

    private val _exercises = MutableStateFlow<List<RoutineExercise>>(emptyList())
    val exercises: StateFlow<List<RoutineExercise>> = _exercises.asStateFlow()

    // Real Data for Radar Chart (Muscle Distribution)
    private val _radarData = MutableStateFlow<List<RadarDataPoint>>(emptyList())
    val radarData: StateFlow<List<RadarDataPoint>> = _radarData.asStateFlow()

    // Selected Icon for Routine
    private val _selectedIconKey = MutableStateFlow<String?>(null)
    val selectedIconKey: StateFlow<String?> = _selectedIconKey.asStateFlow()

    // Edit Mode State
    private var isEditMode: Boolean = false
    private var originalRoutineId: String? = null
    private var loadedIsImported: Boolean = false

    private fun recalculateDuration() {
        val totalSets = _exercises.value.sumOf { it.sets.size }
        // Formula: 1 min execution + 3 min rest per set = 4 mins per set
        val estimatedMinutes = totalSets * 4
        _duration.value = "$estimatedMinutes min"
    }

    private fun updateRadarData() {
        val exercisesList = _exercises.value
        if (exercisesList.isEmpty()) {
            _radarData.value = emptyList()
            return
        }

        val total = exercisesList.size.toFloat()

        // Axis per MuscleGroup (All 10 groups)
        val relevantGroups =
                listOf(
                        MuscleGroup.CHEST,
                        MuscleGroup.BACK,
                        MuscleGroup.LEGS,
                        MuscleGroup.SHOULDERS,
                        MuscleGroup.BICEPS,
                        MuscleGroup.TRICEPS,
                        MuscleGroup.ABS,
                        MuscleGroup.CARDIO,
                        MuscleGroup.FULL_BODY,
                        MuscleGroup.OTHER
                )

        val points =
                relevantGroups.map { group ->
                    val count =
                            exercisesList.count {
                                val parsedGroup = MuscleGroup.parse(it.muscleGroup)
                                parsedGroup == group
                            }
                    RadarDataPoint(group.label, if (total > 0) count / total else 0f)
                }
        _radarData.value = points
    }

    private fun recalculateDifficulty() {
        val exercisesList = _exercises.value
        if (exercisesList.isEmpty()) {
            _level.value = "Principiante" // Default
            return
        }

        // Mode (Most Frequent)
        val modeDifficulty =
                exercisesList.groupingBy { it.difficulty }.eachCount().maxByOrNull { it.value }?.key

        _level.value = modeDifficulty ?: "Intermedio"
    }

    fun onRoutineNameChange(newName: String) {
        _routineName.value = newName
    }

    fun onDurationClick() {
        // Currently calculated automatically based on sets.
        // Optional: Allow manual override or showing details.
    }

    fun onLevelClick() {
        // Recalculate based on exercises instead of hardcoding
        recalculateDifficulty()
    }
    fun onIconSelected(iconKey: String) {
        _selectedIconKey.value = iconKey
    }

    fun addExercises(newExercises: List<com.schwarckstudio.lionfitness.domain.model.Exercise>) {
        val mappedExercises =
                newExercises.map { exercise ->
                    RoutineExercise(
                            id = java.util.UUID.randomUUID().toString(),
                            exerciseId = exercise.id, // Store original ID
                            name = exercise.name,
                            difficulty = exercise.difficulty,
                            muscleGroup = exercise.target,
                            gifUrl = exercise.gifUrl // Map GIF URL
                    )
                }
        _exercises.update { it + mappedExercises }
        recalculateDuration()
        updateRadarData()
        recalculateDifficulty()
    }

    fun removeExercise(id: String) {
        _exercises.update { list -> list.filter { it.id != id } }
        recalculateDuration()
        updateRadarData()
        recalculateDifficulty()
    }

    fun moveExercise(from: Int, to: Int) {
        _exercises.update { list ->
            // Reorder immutable list
            val newList = list.toMutableList()
            if (from in newList.indices && to in newList.indices) {
                val item = newList.removeAt(from)
                newList.add(to, item)
            }
            newList
        }
    }

    /**
     * Load exercises by their IDs when creating routine from workout history.
     * @param exerciseIds List of exercise IDs to preload
     */
    fun preloadExercises(exerciseIds: List<String>) {
        viewModelScope.launch {
            // Set a default name for the new routine
            _routineName.value = "Nueva Rutina"
            
            exerciseIds.forEach { exerciseId ->
                val exerciseFlow = exerciseRepository.getExerciseById(exerciseId)
                exerciseFlow.firstOrNull()?.let { exercise ->
                    val routineExercise = RoutineExercise(
                        id = java.util.UUID.randomUUID().toString(),
                        exerciseId = exercise.id,
                        name = exercise.name,
                        difficulty = exercise.difficulty,
                        muscleGroup = exercise.target,
                        gifUrl = exercise.gifUrl
                        // localMediaPath will be loaded from DB on display
                    )
                    _exercises.update { it + routineExercise }
                }
            }
            
            recalculateDuration()
            updateRadarData()
            recalculateDifficulty()
        }
    }

    /**
     * Load an existing routine for editing or duplicating
     * @param routineId The ID of the routine to load
     * @param forEdit If true, updates will overwrite the original. If false, creates a copy.
     */
    fun loadRoutine(routineId: String, forEdit: Boolean) {
        isEditMode = forEdit
        originalRoutineId = if (forEdit) routineId else null

        viewModelScope.launch {
            val routineFlow = routinesRepository.getRoutineWithExercises(routineId)
            val exercisesFlow = routinesRepository.getRoutineExercisesDetails(routineId)
            val setsFlow = routinesRepository.getRoutineSets(routineId)

            combine(routineFlow, exercisesFlow, setsFlow) {
                            routineWithExercises,
                            exerciseDetails,
                            routineSets ->
                        if (routineWithExercises != null) {
                            val routine = routineWithExercises.routine // Capture routine
                            
                            // Capture IMPORTED state (fix bug: routine leaves IMPORTED section)
                            loadedIsImported = if (forEdit) routine.isImported else false

                            // Populate name
                            _routineName.value =
                                    if (forEdit) routine.name else "${routine.name} (Copia)"

                            // Populate level
                            _level.value =
                                    when (routine.difficulty) {
                                        com.schwarckstudio.lionfitness.data.model.Difficulty
                                                .BEGINNER -> "Principiante"
                                        com.schwarckstudio.lionfitness.data.model.Difficulty
                                                .ADVANCED -> "Avanzado"
                                        else -> "Intermedio"
                                    }

                            // Load icon key if editing (not duplicating)
                            if (forEdit) {
                                _selectedIconKey.value = routine.iconKey
                            }

                            // Create Map for Robust Lookup (Fix missing GIF)
                            val exercisesMap = routineWithExercises.exercises.associateBy { it.id }

                            // Populate exercises using DETAILED data but LOOKUP entity for robustness
                            val mappedExercises =
                                    exerciseDetails.map { detail ->
                                        val exerciseId = detail.exercise.id
                                        val robustExercise = exercisesMap[exerciseId] ?: detail.exercise

                                        // Find sets for this exercise
                                        val specificSets =
                                                routineSets
                                                        .filter { it.exerciseId == exerciseId }
                                                        .sortedBy { it.setNumber }

                                        val setsList =
                                                if (specificSets.isNotEmpty()) {
                                                    specificSets.map { rs ->
                                                        ExerciseSet(
                                                                id = rs.setNumber,
                                                                weight = rs.targetWeight?.let { 
                                                                    if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() 
                                                                } ?: "",
                                                                reps =
                                                                        if (rs.repsType ==
                                                                                        com.schwarckstudio
                                                                                                .lionfitness
                                                                                                .data
                                                                                                .local
                                                                                                .model
                                                                                                .RepsTargetType
                                                                                                .RANGE
                                                                        )
                                                                                ""
                                                                        else rs.repsMin.toString(),
                                                                repsMin = rs.repsMin.toString(),
                                                                repsMax = rs.repsMax?.toString()
                                                                                ?: "",
                                                                type = rs.type,
                                                                repsType = rs.repsType
                                                        )
                                                    }
                                                } else {
                                                    // Fallback to CrossRef data (Legacy)
                                                    (1..detail.sets).map { index ->
                                                        ExerciseSet(
                                                                id = index,
                                                                reps = detail.reps,
                                                                weight = ""
                                                        )
                                                    }
                                                }

                                        RoutineExercise(
                                                id = java.util.UUID.randomUUID().toString(),
                                                exerciseId = robustExercise.id,
                                                name = robustExercise.name,
                                                difficulty = robustExercise.difficulty,
                                                muscleGroup = robustExercise.target,
                                                sets =
                                                        setsList.ifEmpty {
                                                            listOf(ExerciseSet(id = 1))
                                                        },
                                                gifUrl = robustExercise.gifUrl, // Robust URL
                                                localMediaPath = robustExercise.localMediaPath
                                        ).also {
                                            android.util.Log.d("DEBUG_GIF", "Mapped Exercise: ${it.name}, ID: ${it.exerciseId}, GIF: ${it.gifUrl}, LOCAL: ${it.localMediaPath}")
                                        }
                                    }
                            _exercises.value = mappedExercises

                            recalculateDuration()
                            updateRadarData()
                        }
                    }
                    .first()
        }
    }

    fun addSet(exerciseId: String) {
        _exercises.update { list ->
            list.map { exercise ->
                if (exercise.id == exerciseId) {
                    val lastSet = exercise.sets.lastOrNull()
                    val newSetId = exercise.sets.size + 1
                    
                    val newSet = if (lastSet != null) {
                        // Copy previous set configuration
                        ExerciseSet(
                            id = newSetId,
                            repsType = lastSet.repsType,
                            repsMin = lastSet.repsMin,
                            repsMax = lastSet.repsMax,
                            weight = lastSet.weight
                        )
                    } else {
                        ExerciseSet(id = newSetId)
                    }
                    
                    exercise.copy(sets = exercise.sets + newSet)
                } else {
                    exercise
                }
            }
        }
        recalculateDuration()
    }

    fun removeSet(exerciseId: String, setIndex: Int) {
        _exercises.update { list ->
            list.map { exercise ->
                if (exercise.id == exerciseId) {
                    val newSets =
                            exercise.sets.toMutableList().apply {
                                if (size > setIndex) removeAt(setIndex)
                            }
                    exercise.copy(sets = newSets)
                } else {
                    exercise
                }
            }
        }
        recalculateDuration()
    }

    fun updateSet(exerciseId: String, setIndex: Int, updatedSet: ExerciseSet) {
        _exercises.update { list ->
            list.map { exercise ->
                if (exercise.id == exerciseId) {
                    val newSets =
                            exercise.sets.toMutableList().apply { this[setIndex] = updatedSet }
                    exercise.copy(sets = newSets)
                } else {
                    exercise
                }
            }
        }
        // Duration depends on set count, which doesn't change here,
        // but if we track "Rest Time per Set" property individually later, we'd need it.
    }
    fun saveRoutine(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val name = _routineName.value.ifBlank { "Rutina sin nombre" }

            // Convert "60 min" string to millis. Default 60 mins if parsing fails
            val durationStr = _duration.value.filter { it.isDigit() }
            val durationMillis = (durationStr.toLongOrNull() ?: 60) * 60 * 1000L

            val exercisesList = _exercises.value

            // Difficulty Calculation: Mode (Most Frequent)
            // If user selected manually (_level.value), maybe we prioritize it?
            // User request suggests they expect Automatic Calculation.
            // Let's default to calculated, unless _level was explicitly set by user.
            // But _level.value is initialized to "". If user picked something, it's not empty.
            // However, user said "I have 7 beginner and 2 intermediate, why it says intermediate?".
            // This suggests the calculation WASN'T happening (fallback was Intermediate).

            // Calculate mode
            val modeDifficulty =
                    exercisesList
                            .groupingBy { it.difficulty }
                            .eachCount()
                            .maxByOrNull { it.value }
                            ?.key

            // Final decision: Use Mode. If vague/empty, fallbacks.
            // We ignore _level selector mostly now, unless we want to keep it as override.
            // Let's implement smart logic: use Mode.

            val difficultyString = modeDifficulty ?: _level.value

            val difficulty =
                    when {
                        difficultyString.contains("Beginner", ignoreCase = true) ||
                                difficultyString.contains("Principiante", ignoreCase = true) ->
                                com.schwarckstudio.lionfitness.data.model.Difficulty.BEGINNER
                        difficultyString.contains("Advanced", ignoreCase = true) ||
                                difficultyString.contains("Avanzado", ignoreCase = true) ->
                                com.schwarckstudio.lionfitness.data.model.Difficulty.ADVANCED
                        else -> com.schwarckstudio.lionfitness.data.model.Difficulty.INTERMEDIATE
                    }

            val muscleGroupsList =
                    exercisesList
                            .map { exercise -> MuscleGroup.parse(exercise.muscleGroup) }
                            .distinct()

            // Determine the ID to use
            val routineIdToUse =
                    if (isEditMode && originalRoutineId != null) {
                        originalRoutineId!!
                    } else {
                        java.util.UUID.randomUUID().toString()
                    }

            val routineEntity =
                    com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity(
                            id = routineIdToUse,
                            name = name,
                            description =
                                    if (exercisesList.isNotEmpty()) {
                                        exercisesList.take(3).joinToString(", ") { it.name } +
                                                if (exercisesList.size > 3) "..." else ""
                                    } else "Sin ejercicios",
                            isAiCreated = false,
                            isSynced = false,
                            executionCount = 0,
                            userNotes = "",
                            equipmentUsed = emptyList(),
                            muscleGroups = muscleGroupsList,
                            lastPerformed = null,
                            difficulty = difficulty,
                            recordsInRoutine = emptyList(),
                            weightVolume = 0.0,
                            setVolume = exercisesList.sumOf { it.sets.size },
                            achievedRecords = emptyList(),
                            caloriesBurned =
                                    calculateEstimatedCalories(durationMillis, exercisesList),
                            userBpm = 0,
                            avgRir = 0f,
                            activeDuration = 0,
                            userDuration = 0,
                            suggestedDuration = durationMillis,

                            iconKey = _selectedIconKey.value,
                            isImported = loadedIsImported // Use captured state
                    )

            if (isEditMode && originalRoutineId != null) {
                // Update existing routine
                routinesRepository.updateRoutine(routineEntity)
                // Delete old cross refs and insert new ones
                // Delete old cross refs and duplicate sets
                routinesRepository.deleteRoutineExerciseCrossRefs(originalRoutineId!!)
                routinesRepository.deleteRoutineSets(originalRoutineId!!)
            } else {
                // Insert new routine
                routinesRepository.insertRoutine(routineEntity)
            }

            // Insert Cross References AND Detailed Sets
            exercisesList.forEachIndexed { index, routineExercise ->
                val repsString = routineExercise.sets.firstOrNull()?.reps ?: "0"

                // 1. Insert Cross Ref (Compat / Order)
                val crossRef =
                        com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef(
                                routineId = routineIdToUse,
                                exerciseId = routineExercise.exerciseId,
                                orderIndex = index,
                                sets = routineExercise.sets.size,
                                reps = repsString // Fallback string representation
                        )
                routinesRepository.insertRoutineExerciseCrossRef(crossRef)

                // 2. Insert Detailed Routine Sets
                routineExercise.sets.forEach { setUi ->
                    val min = setUi.repsMin.toIntOrNull() ?: setUi.reps.toIntOrNull() ?: 0
                    val max = setUi.repsMax.toIntOrNull()

                    val routineSetEntity =
                            com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity(
                                    routineId = routineIdToUse,
                                    exerciseId = routineExercise.exerciseId,
                                    setNumber = setUi.id,
                                    type = setUi.type,
                                    repsType = setUi.repsType,
                                    repsMin = min,
                                    repsMax = max,
                                    targetWeight = setUi.weight.toDoubleOrNull()
                            )
                    routinesRepository.insertRoutineSet(routineSetEntity)
                }
            }

            // Set Result for Weekly Routine Screen
            NavigationResultManager.setRoutineResult(routineIdToUse)

            onSuccess()
        }
    }

    /**
     * Calcula las calorías estimadas considerando el tipo de ejercicios. Cardio: ~8 cal/min,
     * Fuerza: ~5 cal/min
     */
    private fun calculateEstimatedCalories(
            durationMillis: Long,
            exercises:
                    List<
                            com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineExercise>
    ): Int {
        val durationMinutes = durationMillis / 60000
        val hasCardio = exercises.any { MuscleGroup.parse(it.muscleGroup) == MuscleGroup.CARDIO }
        val multiplier = if (hasCardio) 8 else 5
        return (durationMinutes * multiplier).toInt()
    }
}
