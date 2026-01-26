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
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateWeeklyRoutineViewModel @Inject constructor(
    private val routinesRepository: com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
) : ViewModel() {

    private val _routineName = MutableStateFlow("")
    val routineName: StateFlow<String> = _routineName.asStateFlow()

    fun onRoutineNameChange(newName: String) {
        _routineName.value = newName
    }

    private var _editingId: String? = null

    // Changed to List<Routine> to support multiple blocks/routines per day
    private val _weeklySchedule = MutableStateFlow<Map<Int, List<Routine>>>(emptyMap())
    val weeklySchedule: StateFlow<Map<Int, List<Routine>>> = _weeklySchedule.asStateFlow()

    private val _isRestDay = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val isRestDay: StateFlow<Map<Int, Boolean>> = _isRestDay.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.INTERMEDIATE)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()
    
    // Icon selection for weekly routine
    private val _selectedIconKey = MutableStateFlow<String?>(null)
    val selectedIconKey: StateFlow<String?> = _selectedIconKey.asStateFlow()
    
    fun onIconSelected(iconKey: String) {
        _selectedIconKey.value = iconKey
    }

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
        
        // Simple muscle focus calculation using specific targets
        val exercises = routineWithEx.exercises
        val totalEx = exercises.size.toFloat()
        val muscleFocus = if (totalEx > 0) {
            exercises.groupBy { it.target.lowercase() } // Use detailed target
                .mapValues { it.value.size.toFloat() / totalEx }
        } else {
            emptyMap()
        }

        return Routine(
            id = entity.id,
            name = entity.name,
            description = entity.description ?: "",
            imageUrl = entity.imageUrl ?: "",
            exercisesCount = routineWithEx.exercises.size,
            estimatedMinutes = (entity.suggestedDuration / 60000).toInt(),
            accentColor = when (entity.id.hashCode() % 4) {
                0 -> androidx.compose.ui.graphics.Color(0xFF6366F1) // Indigo
                1 -> androidx.compose.ui.graphics.Color(0xFFEC4899) // Pink
                2 -> androidx.compose.ui.graphics.Color(0xFF10B981) // Emerald
                else -> androidx.compose.ui.graphics.Color(0xFFF59E0B) // Amber
            },
            difficulty = entity.difficulty.label,
            muscleFocus = muscleFocus
        )
    }

    fun setRestDay(dayIndex: Int, isRest: Boolean) {
        val currentRestDays = _isRestDay.value.toMutableMap()
        currentRestDays[dayIndex] = isRest
        _isRestDay.value = currentRestDays
        recalculateStats()
    }

    fun addRoutineToDay(dayIndex: Int, routine: Routine) {
        val currentSchedule = _weeklySchedule.value.toMutableMap()
        val dayRoutines = currentSchedule[dayIndex]?.toMutableList() ?: mutableListOf()
        if (!dayRoutines.any { it.id == routine.id }) {
             dayRoutines.add(routine)
             currentSchedule[dayIndex] = dayRoutines
             _weeklySchedule.value = currentSchedule
             recalculateStats()
        }
    }

    fun removeRoutineFromDay(dayIndex: Int, routineId: String) {
        val currentSchedule = _weeklySchedule.value.toMutableMap()
        val dayRoutines = currentSchedule[dayIndex]?.toMutableList() ?: return
        dayRoutines.removeAll { it.id == routineId }
        if (dayRoutines.isEmpty()) {
            currentSchedule.remove(dayIndex)
        } else {
            currentSchedule[dayIndex] = dayRoutines
        }
        _weeklySchedule.value = currentSchedule
        recalculateStats()
    }

    fun loadWeeklyRoutine(id: String, forEdit: Boolean = true) {
        // Only set editingId if we're editing (not copying)
        _editingId = if (forEdit) id else null
        viewModelScope.launch {
             val weeklyWithRoutines = routinesRepository.getWeeklyRoutineWithRoutines(id).firstOrNull()
             if (weeklyWithRoutines != null) {
                 val entity = weeklyWithRoutines.weeklyRoutine
                 // Append "(copia)" to name if copying
                 _routineName.value = if (forEdit) entity.name else "${entity.name} (copia)"
                 _selectedDifficulty.value = entity.difficulty
                 _selectedIconKey.value = entity.iconKey
                 // _isRestDay.value = emptyMap() // Logic for rest days could be improved
                 
                 val crossRefs = routinesRepository.getWeeklyRoutineCrossRefs(id).firstOrNull() ?: emptyList()
                 val schedule = mutableMapOf<Int, MutableList<Routine>>()
                 
                 crossRefs.forEach { ref ->
                     val routineWithEx = routinesRepository.getRoutineWithExercises(ref.routineId).firstOrNull()
                     if (routineWithEx != null) {
                         val routine = mapToRoutine(routineWithEx)
                         val dayList = schedule.getOrPut(ref.dayOfWeek.toIntOrNull() ?: 0) { mutableListOf() }
                         dayList.add(routine)
                     }
                 }
                 
                 _weeklySchedule.value = schedule.mapValues { it.value.toList() }
                 recalculateStats()
             }
        }
    }

    fun saveRoutine(onSuccess: () -> Unit) {
        if (_routineName.value.isBlank()) return

        viewModelScope.launch {
            val stats = calculateMuscleFocusForSave()
            val totalSetVolume = calculateTotalSetVolume()
            val quality = calculateCompositionQuality()
            val daysPerWeek = _weeklySchedule.value.filter { (day, _) -> _isRestDay.value[day] != true }.keys.size

            val id = _editingId ?: UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            
            val entity = WeeklyRoutineEntity(
                id = id,
                name = _routineName.value,
                description = "",
                difficulty = _selectedDifficulty.value,
                // creationDate removed as it doesn't exist in entity
                muscleFocusStats = stats,
                totalTime = (_totalDurationMinutes.value * 60000).toLong(),
                compositionQuality = quality,
                isActive = false,
                isAiCreated = false,
                setVolume = totalSetVolume,
                daysPerWeek = daysPerWeek,
                imageUrl = null,
                iconKey = _selectedIconKey.value,
                
                // Missing fields required by entity
                isProgramExecution = false,
                isIndividualExecution = false,
                isSynced = false,
                isImported = false,
                aiAnalysis = "",
                executionCount = 0,
                userNotes = "",
                startDate = now,
                endDate = now + 604800000L, // 7 days in millis
                lastPerformed = null,
                recordsInRoutine = emptyList(),
                weightVolume = 0.0,
                dailyCalories = emptyMap(),
                weeklyBpm = emptyMap(),
                avgRir = 0f
            )

            if (_editingId != null) {
                routinesRepository.clearWeeklyRoutineCrossRefs(id)
                routinesRepository.insertWeeklyRoutine(entity)
            } else {
                routinesRepository.insertWeeklyRoutine(entity)
            }

            _weeklySchedule.value.forEach { (day, routines) ->
                if (_isRestDay.value[day] != true) {
                    routines.forEachIndexed { index, routine ->
                        val crossRef = WeeklyRoutineRoutineCrossRef(
                            weeklyRoutineId = id,
                            routineId = routine.id,
                            dayOfWeek = day.toString(), // Convert Int to String
                            orderInDay = index // Check parameter name in CrossRef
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
        
        // Aggregate muscle focus dynamically from all active routines
        // We use detailed targets now (e.g. "upper chest", "lats")
        val aggregatedIdx = mutableMapOf<String, Float>()
        
        allActiveRoutines.forEach { routine ->
            routine.muscleFocus.forEach { (target, score) ->
                aggregatedIdx[target] = (aggregatedIdx[target] ?: 0f) + score
            }
        }
        
        val totalRoutines = allActiveRoutines.size.toFloat()

        // Create RadarDataPoints (taking top 6 for clarity)
        val normalizedData = aggregatedIdx.entries
            .map { (target, totalScore) ->
                 // Capitalize label
                 val label = target.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
                 RadarDataPoint(label, if(totalRoutines > 0) totalScore / totalRoutines else 0f)
            }
            .sortedByDescending { it.value }
            .take(6)
            
        _radarData.value = normalizedData
    }

    /**
     * Calcula muscleFocusStats para persistir en la entidad.
     * Agrega el enfoque muscular de todas las rutinas activas y normaliza.
     */
    private fun calculateMuscleFocusForSave(): Map<String, Float> {
        val allActiveRoutines = _weeklySchedule.value
            .filter { (day, _) -> _isRestDay.value[day] != true }
            .values.flatten()
        
        if (allActiveRoutines.isEmpty()) return emptyMap()
        
        val aggregated = mutableMapOf<String, Float>()
        allActiveRoutines.forEach { routine ->
            routine.muscleFocus.forEach { (muscle, score) ->
                aggregated[muscle] = (aggregated[muscle] ?: 0f) + score
            }
        }
        
        // Normalizar para que sumen 1.0
        val total = aggregated.values.sum()
        return if (total > 0) {
            aggregated.mapValues { it.value / total }
        } else emptyMap()
    }

    /**
     * Calcula la calidad de composición basada en el balance muscular.
     * Una distribución más equilibrada = mayor calidad.
     */
    private fun calculateCompositionQuality(): Float {
        val stats = calculateMuscleFocusForSave()
        if (stats.isEmpty()) return 0f
        
        // Calcular varianza - menor varianza = mejor balance
        val mean = stats.values.average().toFloat()
        val variance = stats.values.map { (it - mean) * (it - mean) }.average().toFloat()
        
        // Convertir varianza a score de calidad (0-100)
        // Varianza máxima teórica con N grupos sería ~0.25
        val maxVariance = 0.25f
        val quality = (1f - (variance / maxVariance).coerceIn(0f, 1f)) * 100f
        
        return quality
    }

    /**
     * Calcula el volumen total de series de todas las rutinas de la semana.
     */
    private fun calculateTotalSetVolume(): Int {
        // Como no tenemos acceso directo al setVolume de cada rutina aquí,
        // estimamos basándonos en la cantidad de ejercicios típica
        val allActiveRoutines = _weeklySchedule.value
            .filter { (day, _) -> _isRestDay.value[day] != true }
            .values.flatten()
        
        // Asumiendo ~4 series por ejercicio promedio
        return allActiveRoutines.sumOf { it.exercisesCount * 4 }
    }
}
