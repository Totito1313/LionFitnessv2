package com.schwarckstudio.lionfitness.domain.manager

import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActiveWorkoutManager @Inject constructor(
    private val workoutRepository: com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository,
    private val exerciseRepository: com.schwarckstudio.lionfitness.data.repository.ExerciseRepository,
    private val wearableManager: WearableManager,
    private val settingsRepository: SettingsRepository
) {

    private val _state = MutableStateFlow(ActiveWorkoutState())
    val state: StateFlow<ActiveWorkoutState> = _state.asStateFlow()
    
    private var timerJob: Job? = null
    private var restTimerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    fun startWorkout(routineName: String, exercises: List<ActiveWorkoutExercise>, routineId: String? = null) {
        if (_state.value.isActive) return 

        scope.launch {
            // 1. Fetch History for each exercise
            val exercisesWithHistory = exercises.map { exercise ->
                val lastSession = workoutRepository.getLastSessionForExercise(exercise.exerciseId)
                
                if (lastSession != null) {
                    // Map history sets to current sets based on index
                    // (Simple heuristic: match by index 0->0, 1->1, etc)
                    val historySets = lastSession.sets.filter { it.exerciseId == exercise.exerciseId }.sortedBy { it.setNumber }
                    
                    val updatedSets = exercise.sets.mapIndexed { index, set ->
                        val historySet = historySets.getOrNull(index)
                        set.copy(
                            previousWeight = historySet?.weight,
                            previousReps = historySet?.reps
                        )
                    }
                    exercise.copy(sets = updatedSets)
                } else {
                    exercise
                }
            }
            
            _state.value = ActiveWorkoutState(
                isActive = true,
                sessionId = UUID.randomUUID().toString(),
                routineId = routineId,
                routineName = routineName,
                startTime = System.currentTimeMillis(),
                exercises = exercisesWithHistory
            )
            
            recalculateStats()
            startGlobalTimer()
        }
    }

    /**
     * Start a workout by copying exercises from a previous session.
     * This creates a new workout with the same exercises but fresh sets.
     */
    fun startFromPreviousSession(sessionId: String) {
        if (_state.value.isActive) return
        
        scope.launch {
            val sessionWithSets = workoutRepository.getSessionWithSets(sessionId).firstOrNull()
            if (sessionWithSets == null) return@launch
            
            val session = sessionWithSets.session
            
            // Get unique exerciseIds from the session's sets
            val exerciseIds = sessionWithSets.sets
                .map { it.exerciseId }
                .distinct()
            
            // Build exercises with their sets from the previous session
            val exercises = exerciseIds.mapNotNull { exerciseId ->
                val exercise = exerciseRepository.getExerciseById(exerciseId).firstOrNull()
                    ?: return@mapNotNull null
                
                // Get sets for this exercise from the previous session as targets
                val previousSets = sessionWithSets.sets
                    .filter { it.exerciseId == exerciseId }
                    .sortedBy { it.setNumber }
                
                // Create new sets copying the previous for reference
                val sets = previousSets.mapIndexed { index, prevSet ->
                    ActiveWorkoutSet(
                        exerciseId = exerciseId,
                        setNumber = index + 1,
                        type = prevSet.type,
                        weight = null, // Fresh input
                        reps = null,   // Fresh input
                        targetWeight = prevSet.weight,  // Previous as target
                        targetReps = prevSet.reps.toString(), // Previous as target
                        previousWeight = prevSet.weight,
                        previousReps = prevSet.reps
                    )
                }.ifEmpty {
                    // Fallback: one default set
                    listOf(ActiveWorkoutSet(
                        exerciseId = exerciseId, 
                        setNumber = 1, 
                        type = SetType.NORMAL,
                        weight = null,
                        reps = null
                    ))
                }
                
                ActiveWorkoutExercise(
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    exerciseImageUrl = exercise.gifUrl,
                    localMediaPath = exercise.localMediaPath,
                    sets = sets
                )
            }
            
            if (exercises.isEmpty()) return@launch
            
            _state.value = ActiveWorkoutState(
                isActive = true,
                sessionId = UUID.randomUUID().toString(),
                routineId = session.routineId, // Keep the same routine reference
                routineName = session.name,
                startTime = System.currentTimeMillis(),
                exercises = exercises
            )
            
            recalculateStats()
            startGlobalTimer()
        }
    }

    fun addExercise(exerciseId: String) {
        scope.launch {
            val exercise = exerciseRepository.getExerciseById(exerciseId).firstOrNull() ?: return@launch
            
            // Create ActiveWorkoutExercise with one default set
            val activeExercise = ActiveWorkoutExercise(
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                exerciseImageUrl = exercise.gifUrl,
                localMediaPath = exercise.localMediaPath,
                sets = listOf(
                    ActiveWorkoutSet(
                        exerciseId = exercise.id,
                        setNumber = 1,
                        type = SetType.NORMAL,
                        weight = null,
                        reps = null
                    )
                )
            )
            
            _state.update { 
                it.copy(exercises = it.exercises + activeExercise) 
            }
            recalculateStats()
        }
    }
    
    fun pauseWorkout() {
        _state.update { it.copy(isPaused = !it.isPaused) }
    }
    
    fun pauseResumeTimer() {
        if (_state.value.isActive) {
             _state.update { it.copy(isPaused = !it.isPaused) }
        }
    }

    fun finishWorkout() {
        stopTimers()
        _state.update { it.copy(isFinished = true, isActive = false) }
        // Note: Saving to DB will be handled by UseCase observing this or calling separate method
    }
    
    fun cancelWorkout() {
        stopTimers()
        _state.value = ActiveWorkoutState() // Reset
    }

    // --- Set Management ---

    fun completeSet(exerciseId: String, setIndex: Int, weight: Double, reps: Int, rpe: Float?) {
        // 1. Optimistic Update
        _state.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.exerciseId == exerciseId) {
                    val updatedSets = exercise.sets.toMutableList()
                    if (setIndex in updatedSets.indices) {
                        val oldSet = updatedSets[setIndex]
                        updatedSets[setIndex] = oldSet.copy(
                            isCompleted = !oldSet.isCompleted, // Toggle
                            weight = weight,
                            reps = reps,
                            rpe = rpe,
                            completedAt = if (!oldSet.isCompleted) System.currentTimeMillis() else null,
                            isPersonalRecord = false // Reset initially
                        )
                        
                        // Start rest timer if checking (not unchecking)
                        if (!oldSet.isCompleted) {
                            scope.launch {
                                val restTime = settingsRepository.restTimerDuration.first()
                                startRestTimer(restTime)
                            }
                        } else {
                            cancelRestTimer()
                        }
                    }
                    exercise.copy(sets = updatedSets)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
        
        recalculateStats()

        // 2. Async Check for PR
        checkPersonalRecord(exerciseId, setIndex)
    }

    /**
     * Stores the values typed for a set without changing whether it is completed.
     * A completed set always keeps a value: clearing the field leaves the last one logged.
     */
    fun updateSetValues(exerciseId: String, setIndex: Int, weight: Double?, reps: Int?, rpe: Float?) {
        _state.update { currentState ->
            currentState.copy(
                exercises = currentState.exercises.map { exercise ->
                    if (exercise.exerciseId != exerciseId) return@map exercise
                    exercise.copy(
                        sets = exercise.sets.mapIndexed { index, set ->
                            if (index != setIndex) return@mapIndexed set
                            set.copy(
                                weight = weight ?: set.weight.takeIf { set.isCompleted },
                                reps = reps ?: set.reps.takeIf { set.isCompleted },
                                rpe = rpe,
                                isPersonalRecord = false
                            )
                        }
                    )
                }
            )
        }
        recalculateStats()
        checkPersonalRecord(exerciseId, setIndex)
    }

    private fun checkPersonalRecord(exerciseId: String, setIndex: Int) {
        scope.launch {
            // Only completed sets can be a record
            val exercise = _state.value.exercises.find { it.exerciseId == exerciseId }
            val set = exercise?.sets?.getOrNull(setIndex)
            
            if (set?.isCompleted == true && set.weight != null) {
                try {
                    // Fetch existing max weight (excluding current session)
                    val maxWeight = workoutRepository.getMaxWeight(exerciseId) ?: 0.0
                    
                    // Check if current weight is greater than historical max
                    if (set.weight > maxWeight) {
                        markSetAsPR(exerciseId, setIndex)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    private fun markSetAsPR(exerciseId: String, setIndex: Int) {
         _state.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.exerciseId == exerciseId) {
                    val updatedSets = exercise.sets.toMutableList()
                    if (setIndex in updatedSets.indices) {
                        updatedSets[setIndex] = updatedSets[setIndex].copy(isPersonalRecord = true)
                        exercise.copy(sets = updatedSets)
                    } else {
                        exercise
                    }
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }
    
    fun addSet(exerciseId: String, type: SetType = SetType.NORMAL) {
         _state.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.exerciseId == exerciseId) {
                    val newSet = ActiveWorkoutSet(
                        exerciseId = exerciseId,
                        setNumber = exercise.sets.size + 1,
                        type = type,
                        weight = null,
                        reps = null
                    )
                    exercise.copy(sets = exercise.sets + newSet)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
        recalculateStats()
    }

    fun removeSet(exerciseId: String, setIndex: Int) {
         _state.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.exerciseId == exerciseId) {
                    val updatedSets = exercise.sets.toMutableList()
                    if (setIndex in updatedSets.indices) {
                        updatedSets.removeAt(setIndex)
                        // Re-number sets
                        val reindexedSets = updatedSets.mapIndexed { index, set ->
                             set.copy(setNumber = index + 1)
                        }
                        exercise.copy(sets = reindexedSets)
                    } else {
                        exercise
                    }
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
        recalculateStats()
    }

    fun updateSetType(exerciseId: String, setIndex: Int, type: SetType) {
        _state.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.exerciseId == exerciseId) {
                    val updatedSets = exercise.sets.toMutableList()
                    if (setIndex in updatedSets.indices) {
                        updatedSets[setIndex] = updatedSets[setIndex].copy(type = type)
                        exercise.copy(sets = updatedSets)
                    } else {
                        exercise
                    }
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
        // No stats impact unless type affects volume calculation rules
    }

    fun updateExerciseNote(exerciseId: String, note: String) {
        // 1. Update State
        _state.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.exerciseId == exerciseId) {
                    exercise.copy(note = note)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }

        // 2. Persist to DB (Fire and Forget)
        scope.launch {
            val exercise = exerciseRepository.getExerciseById(exerciseId).firstOrNull()
            if (exercise != null) {
                exerciseRepository.upsertExercise(exercise.copy(userNotes = note))
            }
        }
    }

    // --- Stats Calculation ---
    
    private fun recalculateStats() {
        val s = _state.value
        var totalVolume = 0.0
        var totalSets = 0
        var totalReps = 0
        
        s.exercises.forEach { ex ->
            ex.sets.forEach { set ->
                if (set.isCompleted) {
                    val w = set.weight ?: 0.0
                    val r = set.reps ?: 0
                    if (set.type != SetType.WARMUP) {
                        totalVolume += (w * r)
                        totalSets++
                        totalReps += r
                    }
                }
            }
        }
        
        // Simple calorie heuristic if no watch: ~5 kcal per heavy set? Or based on time?
        // For now, let's keep it simple or rely on watch.
        // If watch is not connected, maybe we estimate?
        var kcal = s.liveStats.calories 
        if (!s.isWatchConnected) {
             // Heuristic: 0.1 kcal per kg lifted? Or 350kcal/hr * duration?    
             // Let's use duration if no volume, or simple volume factor.
             // (Simple Heuristic for user feedback)
             kcal = (totalVolume * 0.05).toInt() 
        }

        _state.update { 
            it.copy(
                liveStats = it.liveStats.copy(
                    totalVolumeKg = totalVolume,
                    totalSets = totalSets,
                    totalReps = totalReps,
                    calories = kcal
                )
            ) 
        }
    }

    // --- Timers ---
    
    private fun startGlobalTimer() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive) {
                delay(1000)
                if (!_state.value.isPaused) {
                    _state.update { 
                        it.copy(
                            liveStats = it.liveStats.copy(durationSeconds = it.liveStats.durationSeconds + 1)
                        ) 
                    }
                    
                    // Sync with WearOS
                    val s = _state.value
                    if (s.sessionId != null) {
                        wearableManager.sendActiveWorkoutData(
                            s.sessionId!!,
                            s.routineName,
                            s.liveStats.durationSeconds
                        )
                    }
                }
            }
        }
    }
    
    private fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        _state.update { it.copy(isRestTimerRunning = true, restTimeRemaining = seconds) }
        
        restTimerJob = scope.launch {
            while (_state.value.restTimeRemaining > 0) {
                delay(1000)
                _state.update { it.copy(restTimeRemaining = it.restTimeRemaining - 1) }
            }
            _state.update { it.copy(isRestTimerRunning = false) }
        }
    }
    
    fun cancelRestTimer() {
        restTimerJob?.cancel()
        _state.update { it.copy(isRestTimerRunning = false, restTimeRemaining = 0) }
    }

    fun addRestTime(seconds: Int) {
        _state.update { it.copy(restTimeRemaining = it.restTimeRemaining + seconds) }
    }
    
    private fun stopTimers() {
        timerJob?.cancel()
        restTimerJob?.cancel()
    }
    
    // --- WearOS Updates ---
    
    fun updateBiometrics(hr: Int, kcal: Int) {
        _state.update { 
            it.copy(
                liveStats = it.liveStats.copy(
                    heartRate = hr,
                    calories = kcal
                )
            ) 
        }
    }
}
