package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.ui.components.statistics.RadarDataPoint
import com.schwarckstudio.lionfitness.ui.components.routines.Routine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import javax.inject.Inject

@HiltViewModel
class CreateWeeklyRoutineViewModel @Inject constructor(
    private val routinesRepository: com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
) : ViewModel() {

    private val _routineName = MutableStateFlow("")
    val routineName: StateFlow<String> = _routineName.asStateFlow()

    private var _editingId: String? = null

    // Changed to List<Routine> to support multiple blocks/routines per day
    private val _weeklySchedule = MutableStateFlow<Map<Int, List<Routine>>>(emptyMap())
    val weeklySchedule: StateFlow<Map<Int, List<Routine>>> = _weeklySchedule.asStateFlow()

    private val _isRestDay = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val isRestDay: StateFlow<Map<Int, Boolean>> = _isRestDay.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.INTERMEDIATE)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    // Derived duration in minutes (sum of routines)
    private val _totalDurationMinutes = MutableStateFlow(0)
    val totalDurationMinutes: StateFlow<Int> = _totalDurationMinutes.asStateFlow()

    private val _radarData = MutableStateFlow<List<RadarDataPoint>>(emptyList())
    val radarData: StateFlow<List<RadarDataPoint>> = _radarData.asStateFlow()

    private val _pendingDaySelection = MutableStateFlow<Int?>(null)
    val pendingDaySelection: StateFlow<Int?> = _pendingDaySelection.asStateFlow()

    fun setPendingDaySelection(dayIndex: Int?) {
        _pendingDaySelection.value = dayIndex
    }

    // Real data from DB
    private val _availableRoutines = MutableStateFlow<List<Routine>>(emptyList())
    val availableRoutines: StateFlow<List<Routine>> = _availableRoutines.asStateFlow()

    init {
        fetchRoutines()
        observeNewRoutineResult()
    }

    private fun observeNewRoutineResult() {
        viewModelScope.launch {
            com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager.createdRoutineId.collect { id ->
                val dayIndex = _pendingDaySelection.value
                if (dayIndex != null) {
                    val routineWithEx = routinesRepository.getRoutineWithExercises(id).firstOrNull()
                    if (routineWithEx != null) {
                        val routine = mapToRoutine(routineWithEx)
                        addRoutineToDay(dayIndex, routine)
                        _pendingDaySelection.value = null // Clear pending selection to prevent duplicates
                        
                        // Also refresh available routines list as we have a new one
                        fetchRoutines()
                    }
                }
            }
        }
    }

    private fun fetchRoutines() {
        viewModelScope.launch {
            routinesRepository.getAllIndividualRoutines().collect { routinesWithExercises ->
                val mappedRoutines = routinesWithExercises.map { mapToRoutine(it) }
                _availableRoutines.value = mappedRoutines
            }
        }
    }

    private fun mapToRoutine(routineWithEx: RoutineWithExercises): Routine {
        val entity = routineWithEx.routine
        
        // Simple muscle focus calculation
        val exercises = routineWithEx.exercises
        val totalEx = exercises.size.toFloat()
        val muscleFocus = if (totalEx > 0) {
            exercises.groupBy { it.bodyPart }
                .mapValues { it.value.size.toFloat() / totalEx }
        } else {
            emptyMap()
        }

        return Routine(
            id = entity.id,
            name = entity.name,
            description = entity.description ?: "",
            imageUrl = "", // Entity doesn't have image yet
            exercisesCount = routineWithEx.exercises.size,
            estimatedMinutes = (entity.suggestedDuration / 60000).toInt(),
            accentColor = androidx.compose.ui.graphics.Color.Blue, // Placeholder color logic
            difficulty = entity.difficulty.label,
            muscleFocus = muscleFocus
        )
    }

    fun onRoutineNameChange(newName: String) {
        _routineName.value = newName
    }

    fun setDifficulty(difficulty: Difficulty) {
        _selectedDifficulty.value = difficulty
    }

    fun toggleRestDay(dayIndex: Int, isRest: Boolean) {
        val currentRest = _isRestDay.value.toMutableMap()
        currentRest[dayIndex] = isRest
        _isRestDay.value = currentRest
        
        recalculateStats()
    }

    // Adds a routine to the list for the given day (supporting "Blocks")
    fun addRoutineToDay(dayIndex: Int, routine: Routine) {
        val currentSchedule = _weeklySchedule.value.toMutableMap()
        val currentList = currentSchedule[dayIndex]?.toMutableList() ?: mutableListOf()
        currentList.add(routine)
        currentSchedule[dayIndex] = currentList
        _weeklySchedule.value = currentSchedule
        
        // Ensure it's not a rest day
        val currentRest = _isRestDay.value.toMutableMap()
        currentRest[dayIndex] = false
        _isRestDay.value = currentRest

        recalculateStats()
    }

    // Remove a specific routine from the day (e.g. by index or ID)
    // For simplicity, we'll remove by reference or index. Using index is safer if duplicate routines allowed.
    fun removeRoutineFromDay(dayIndex: Int, routineIndex: Int) {
        val currentSchedule = _weeklySchedule.value.toMutableMap()
        val currentList = currentSchedule[dayIndex]?.toMutableList() ?: return
        if (routineIndex in currentList.indices) {
            currentList.removeAt(routineIndex)
            if (currentList.isEmpty()) {
                currentSchedule.remove(dayIndex)
            } else {
                currentSchedule[dayIndex] = currentList
            }
            _weeklySchedule.value = currentSchedule
            recalculateStats()
        }
    }
    
    fun getRoutineById(id: String): Routine? {
        return _availableRoutines.value.find { it.id == id }
    }

    fun loadWeeklyRoutine(id: String) {
        viewModelScope.launch {
            val weeklyRoutineWithRoutines = routinesRepository.getWeeklyRoutineWithRoutines(id).firstOrNull()
            if (weeklyRoutineWithRoutines != null) {
                _editingId = id
                _routineName.value = weeklyRoutineWithRoutines.weeklyRoutine.name
                _selectedDifficulty.value = weeklyRoutineWithRoutines.weeklyRoutine.difficulty
                
                // Map schedule
                val loadedSchedule = mutableMapOf<Int, MutableList<Routine>>()
                val loadedRestDays = mutableMapOf<Int, Boolean>()
                
                // Initialize maps
                for (i in 0..6) {
                    loadedSchedule[i] = mutableListOf()
                    loadedRestDays[i] = true // Default rest
                }
                
                // Fetch CrossRefs to know Schedule (Day and Order)
                val crossRefs = routinesRepository.getWeeklyRoutineCrossRefs(id).firstOrNull() ?: emptyList()

                // Populate routines using CrossRefs
                crossRefs.forEach { crossRef ->
                    val dayIndex = when(crossRef.dayOfWeek) {
                        "L" -> 0
                        "M" -> 1
                        "X" -> 2
                        "J" -> 3
                        "V" -> 4
                        "S" -> 5
                        "D" -> 6
                        else -> 0
                    }
                    
                    // It has routines, so not a rest day
                    loadedRestDays[dayIndex] = false
                    
                    // Fetch full routine details
                    val routineWithEx = routinesRepository.getRoutineWithExercises(crossRef.routineId).firstOrNull()
                    if (routineWithEx != null) {
                        val mappedRoutine = mapToRoutine(routineWithEx)
                        loadedSchedule[dayIndex]?.add(mappedRoutine)
                    }
                }
                
                _weeklySchedule.value = loadedSchedule
                _isRestDay.value = loadedRestDays
                recalculateStats()
            }
        }
    }

    fun saveRoutine(isEditMode: Boolean = false, existingId: String? = null, onSuccess: () -> Unit) {
        val name = _routineName.value
        if (name.isBlank()) return // Basic validation

        viewModelScope.launch {
            val weeklyRoutineId = if (isEditMode && existingId != null) existingId else java.util.UUID.randomUUID().toString()

            // If editing, we might want to preserve some existing fields like executionCount
            // For now, we overwrite the main config fields
            
            // TODO: If editing, we should probably delete old CrossRefs first to avoid duplicates/zombies
            if (isEditMode && existingId != null) {
                 routinesRepository.clearWeeklyRoutineCrossRefs(existingId)
            }

            val entity = com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity(
                id = weeklyRoutineId,
                name = name,
                isProgramExecution = false,
                isIndividualExecution = false,
                isSynced = false,
                isAiCreated = false,
                aiAnalysis = "",
                executionCount = 0,
                userNotes = "",
                description = "", 
                isActive = false, // Default to inactive
                startDate = 0,
                endDate = 0,
                lastPerformed = null,
                difficulty = _selectedDifficulty.value,
                recordsInRoutine = emptyList(),
                muscleFocusStats = emptyMap(),
                compositionQuality = 0f, 
                weightVolume = 0.0,
                totalTime = _totalDurationMinutes.value.toLong(), // Note: totalTime usually means elapsed time, but for plan it might be estimated
                setVolume = 0,
                dailyCalories = emptyMap(),
                weeklyBpm = emptyMap(),
                avgRir = 0f
            )

            routinesRepository.insertWeeklyRoutine(entity)

            // Insert Cross Refs for all routines in the list
            _weeklySchedule.value.forEach { (dayIndex, routinesList) ->
                val isRest = _isRestDay.value[dayIndex] == true
                if (!isRest) {
                    val dayCode = when(dayIndex) {
                        0 -> "L"
                        1 -> "M"
                        2 -> "X"
                        3 -> "J"
                        4 -> "V"
                        5 -> "S"
                        6 -> "D"
                        else -> "L"
                    }
                    
                    routinesList.forEachIndexed { index, routine ->
                         val crossRef = com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef(
                            weeklyRoutineId = weeklyRoutineId,
                            routineId = routine.id,
                            dayOfWeek = dayCode,
                            orderInDay = index // Save order (0 = Block 1, 1 = Block 2)
                        )
                        routinesRepository.insertWeeklyRoutineRoutineCrossRef(crossRef)
                    }
                }
            }

            onSuccess()
        }
    }

    private fun recalculateStats() {
        // Recalculate derived data (Radar, Duration, etc)
        val activeRoutinesLists = _weeklySchedule.value.filter { (day, _) ->
            _isRestDay.value[day] != true
        }.values
        
        val allActiveRoutines = activeRoutinesLists.flatten()

        // 1. Duration
        _totalDurationMinutes.value = allActiveRoutines.sumOf { it.estimatedMinutes }

        // 2. Radar Data
        if (allActiveRoutines.isEmpty()) {
             _radarData.value = emptyList()
            return
        }
        
        // Aggregate muscle focus from all active routines using standard MuscleGroup axes
        val relevantGroups = listOf(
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

        val totalRoutines = allActiveRoutines.size.toFloat()
        
        val normalizedData = relevantGroups.map { group ->
            var sumScore = 0f
            allActiveRoutines.forEach { routine ->
                routine.muscleFocus.forEach { (muscleKey, score) ->
                    if (MuscleGroup.parse(muscleKey) == group) {
                        sumScore += score
                    }
                }
            }
            
            // Normalize by total routines to show average intensity/focus distribution
            RadarDataPoint(group.label, if(totalRoutines > 0) sumScore / totalRoutines else 0f)
        }
        _radarData.value = normalizedData
    }
}
