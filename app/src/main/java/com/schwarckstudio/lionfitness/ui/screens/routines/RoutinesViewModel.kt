package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCardData
import com.schwarckstudio.lionfitness.ui.components.routines.Routine
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineData
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineWorkout
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class RoutinesViewModel @Inject constructor(private val routinesRepository: RoutinesRepository) :
        ViewModel() {

    private val _uiState = MutableStateFlow(RoutinesUiState())

    val uiState: StateFlow<RoutinesUiState> =
            combine(
                            routinesRepository.getAllIndividualRoutines(),
                            routinesRepository.getAllWeeklyRoutines(),
                            routinesRepository.getAllPrograms(),
                            routinesRepository.getAllProgramWeeklyRoutineCrossRefs(),
                            routinesRepository.getAllWeeklyRoutineCrossRefs(),
                            routinesRepository.getAllRoutineExerciseCrossRefs()
                    ) { args ->
                        @Suppress("UNCHECKED_CAST")
                        val routines = args[0] as List<RoutineWithExercises>
                        @Suppress("UNCHECKED_CAST")
                        val weeklyRoutines = args[1] as List<WeeklyRoutineWithRoutines>
                        @Suppress("UNCHECKED_CAST")
                        val programs = args[2] as List<ProgramWithWeeklyRoutines>
                        @Suppress("UNCHECKED_CAST")
                        val programCrossRefs =
                                args[3]
                                        as List<
                                                com.schwarckstudio.lionfitness.data.local.entity
                                                .ProgramWeeklyRoutineCrossRef>
                        @Suppress("UNCHECKED_CAST")
                        val weeklyCrossRefs =
                                args[4]
                                        as List<
                                                com.schwarckstudio.lionfitness.data.local.entity
                                                .WeeklyRoutineRoutineCrossRef>
                        @Suppress("UNCHECKED_CAST")
                        val routineCrossRefs =
                                args[5]
                                        as List<
                                                com.schwarckstudio.lionfitness.data.local.entity
                                                .RoutineExerciseCrossRef>

                        RoutinesUiState(
                                routines = routines.map { it.toUiModel(routineCrossRefs) },
                                weeklyRoutines =
                                        weeklyRoutines.map { it.toUiModel(weeklyCrossRefs) },
                                programs =
                                        programs.map { programData ->
                                            val currentProgramCrossRefs =
                                                    programCrossRefs.filter {
                                                        it.programId == programData.program.id
                                                    }

                                            programData.toUiModel(
                                                    currentProgramCrossRefs,
                                                    weeklyCrossRefs
                                            )
                                        }
                        )
                    }
                    .stateIn(
                            scope = viewModelScope,
                            started = SharingStarted.WhileSubscribed(5000),
                            initialValue = RoutinesUiState()
                    )

    // --- Mappers ---

    private fun RoutineWithExercises.toUiModel(
        allCrossRefs: List<com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef>
    ): Routine {
        // Map pseudo-random colors based on ID for visual consistency
        val accentColor =
                when (routine.id.hashCode() % 4) {
                    0 -> Color(0xFF6366F1) // Indigo
                    1 -> Color(0xFFEC4899) // Pink
                    2 -> Color(0xFF10B981) // Emerald
                    else -> Color(0xFFF59E0B) // Amber
                }
        
        // Map exercises with sets/reps from CrossRef
        val myCrossRefs = allCrossRefs.filter { it.routineId == routine.id }
        val exerciseSummaries = exercises.mapNotNull { exercise ->
            val crossRef = myCrossRefs.find { it.exerciseId == exercise.id }
            if (crossRef != null) {
                com.schwarckstudio.lionfitness.ui.components.routines.RoutineExerciseSummary(
                    id = exercise.id,
                    name = exercise.name,
                    sets = crossRef.sets,
                    reps = crossRef.reps
                ) to crossRef.orderIndex
            } else {
                null
            }
        }.sortedBy { it.second }.map { it.first }

        return Routine(
                id = routine.id,
                name = routine.name,
                description = routine.description ?: "Sin descripción",
                imageUrl = "",
                exercisesCount = exercises.size,
                estimatedMinutes = (routine.suggestedDuration / 60000).toInt(), // assuming ms
                accentColor = accentColor,
                difficulty = routine.difficulty.label,
                isActive =
                        routine.lastPerformed?.let {
                            System.currentTimeMillis() - it <
                                    24 * 60 * 60 * 1000 // Activa si se usó en las últimas 24 horas
                        }
                                ?: false,
                muscleFocus = calculateMuscleFocus(exercises),
                isImported = routine.isImported,
                iconKey = routine.iconKey,
                exercises = exerciseSummaries,
                isFavorite = routine.isFavorite
        )
    }

    private fun calculateMuscleFocus(
            exercises: List<com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity>
    ): Map<String, Float> {
        if (exercises.isEmpty()) return emptyMap()

        // Count exercises per body part
        val counts = exercises.groupBy { it.bodyPart }.mapValues { it.value.size.toFloat() }

        // Normalize (divide by total exercises to get percentage/ratio)
        val total = exercises.size.toFloat()
        return counts.mapValues { it.value / total }
    }

    /**
     * Calcula el promedio de días por semana de un programa basándose en sus rutinas semanales. Usa
     * el campo daysPerWeek de cada WeeklyRoutineEntity.
     */
    private fun calculateProgramDaysPerWeek(
            weeklyRoutines:
                    List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity>,
            allWeeklyRoutineCrossRefs:
                    List<
                            com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef>
    ): Int {
        if (weeklyRoutines.isEmpty()) return 0

        // Calculate days per week for each weekly routine DYNAMICALLY checking the cross refs
        val daysPerWeeklyRoutine =
                weeklyRoutines.map { routine ->
                    allWeeklyRoutineCrossRefs
                            .filter { it.weeklyRoutineId == routine.id }
                            .map { it.dayOfWeek }
                            .distinct()
                            .size
                }

        // Use the average of days of all weekly routines
        val totalDays = daysPerWeeklyRoutine.sum()
        return if (weeklyRoutines.isNotEmpty()) {
            // Use Math.round to get nearest integer instead of flooring
            (totalDays.toFloat() / weeklyRoutines.size).let { Math.round(it) }.coerceAtLeast(1)
        } else 0
    }

    private fun WeeklyRoutineWithRoutines.toUiModel(
            allCrossRefs:
                    List<
                            com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef>
    ): WeeklyRoutineData {
        // Helper to convert day string to int order
        // Supports: names (Lunes, Martes...), abbreviations (L, M, X...), 
        // 0-indexed numbers (0=Mon, 1=Tue...) which is the DB format
        fun dayOrder(day: String): Int {
            return when (day.uppercase()) {
                "LUNES", "LUN", "L", "0" -> 1      // 0-indexed: 0 = Monday
                "MARTES", "MAR", "M", "1" -> 2    // 0-indexed: 1 = Tuesday
                "MIÉRCOLES", "MIERCOLES", "MIE", "MIÉ", "X", "MX", "2" -> 3
                "JUEVES", "JUE", "J", "3" -> 4
                "VIERNES", "VIE", "V", "4" -> 5
                "SÁBADO", "SABADO", "SAB", "S", "5" -> 6
                "DOMINGO", "DOM", "D", "6" -> 7
                else -> 8 // Unknown
            }
        }

        // Filter cross refs for this weekly routine
        val myCrossRefs =
                allCrossRefs
                        .filter { it.weeklyRoutineId == weeklyRoutine.id }
                        .sortedWith(compareBy({ dayOrder(it.dayOfWeek) }, { it.orderInDay }))

        // Map workouts respecting the schedule order
        val workoutsList =
                myCrossRefs.map { ref ->
                    val routine = routines.find { it.id == ref.routineId }
                    // Day Mapping
                    val letter =
                            when (dayOrder(ref.dayOfWeek)) {
                                1 -> "L"
                                2 -> "M"
                                3 -> "X"
                                4 -> "J"
                                5 -> "V"
                                6 -> "S"
                                7 -> "D"
                                else -> ref.dayOfWeek.take(1).uppercase()
                            }

                    WeeklyRoutineWorkout(
                            id = routine?.id ?: "unknown",
                            letter = letter,
                            title = routine?.name ?: "Rutina desconocida",
                            subtitle = routine?.description?.takeIf { it.isNotBlank() }
                                            ?: "${(routine?.suggestedDuration ?: 0) / 60000} min"
                    )
                }

        val distinctDays = myCrossRefs.map { it.dayOfWeek }.distinct().size

        return WeeklyRoutineData(
                id = weeklyRoutine.id,
                title = weeklyRoutine.name,
                tag = if (weeklyRoutine.isActive) "EN USO" else "Inactivo",
                isActive = weeklyRoutine.isActive,
                workouts = workoutsList,
                daysPerWeek = distinctDays,
                totalWorkouts = workoutsList.size,
                difficulty =
                        (weeklyRoutine.difficulty.value + 1)
                                .toFloat(), // BEGINNER=1, INTERMEDIATE=2, ADVANCED=3
                quality = weeklyRoutine.compositionQuality,
                isImported = weeklyRoutine.isImported,
                iconKey = weeklyRoutine.iconKey
        )
    }

    private fun ProgramWithWeeklyRoutines.toUiModel(
            crossRefs:
                    List<
                            com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef>,
            allWeeklyRoutineCrossRefs:
                    List<
                            com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef>
    ): ProgramCardData {

        // Organize Phases
        // 1. Group by phaseName or phaseNumber if names are weak
        val phasesMap = crossRefs.groupBy { it.phaseNumber }.toSortedMap()

        val phasesList =
                phasesMap.map { (phaseNum, refs) ->
                    val phaseName =
                            refs.firstOrNull()?.phaseName?.takeIf { it.isNotBlank() }
                                    ?: "Fase $phaseNum"

                    // Build routines list with "xN" logic
                    // Sort by week number to ensure order
                    val sortedRefs = refs.sortedBy { it.weekNumber }

                    // We need to map WeeklyRoutineId to Name.
                    // The refs don't have the NAME of the weekly routine, only ID.
                    // But 'weeklyRoutines' (from ProgramWithWeeklyRoutines) has the Entity with
                    // names.
                    val routinesSummary =
                            mutableListOf<
                                    com.schwarckstudio.lionfitness.ui.components.routines.PhaseRoutineSummary>()

                    // Group consecutive identical routines
                    // Since we iterate sorted weeks, we can check if next one is same ID
                    if (sortedRefs.isNotEmpty()) {
                        var currentId = sortedRefs[0].weeklyRoutineId
                        var count = 0

                        sortedRefs.forEach { ref ->
                            if (ref.weeklyRoutineId == currentId) {
                                count++
                            } else {
                                // Push previous
                                val routineName =
                                        weeklyRoutines.find { it.id == currentId }?.name
                                                ?: "Rutina Semanal"
                                routinesSummary.add(
                                        com.schwarckstudio.lionfitness.ui.components.routines
                                                .PhaseRoutineSummary(
                                                        name = routineName,
                                                        repeatCount = count
                                                )
                                )
                                currentId = ref.weeklyRoutineId
                                count = 1
                            }
                        }
                        // Push last
                        val routineName =
                                weeklyRoutines.find { it.id == currentId }?.name ?: "Rutina Semanal"
                        routinesSummary.add(
                                com.schwarckstudio.lionfitness.ui.components.routines
                                        .PhaseRoutineSummary(
                                                name = routineName,
                                                repeatCount = count
                                        )
                        )
                    }

                    com.schwarckstudio.lionfitness.ui.components.routines.ProgramPhaseSummary(
                            id = "phase_$phaseNum",
                            name = phaseName,
                            routines = routinesSummary
                    )
                }

        return ProgramCardData(
                id = program.id,
                name = program.name,
                weeksDuration = crossRefs.maxOfOrNull { it.weekNumber } ?: 0,
                daysPerWeek =
                        calculateProgramDaysPerWeek(weeklyRoutines, allWeeklyRoutineCrossRefs),
                level = program.difficulty.label,
                isActive = program.isActive,
                phases = phasesList,
                difficulty =
                        (program.difficulty.value + 1)
                                .toFloat(), // BEGINNER=1, INTERMEDIATE=2, ADVANCED=3
                isImported = program.isImported,
                currentWeek =
                        if (program.isActive) {
                            val diff = System.currentTimeMillis() - program.startDate
                            val weeks = (diff / (7L * 24 * 60 * 60 * 1000)) + 1
                            weeks.toInt()
                                    .coerceIn(1, (crossRefs.maxOfOrNull { it.weekNumber } ?: 1))
                        } else 0,
                focus = crossRefs.mapNotNull { it.phaseFocus }.distinct().joinToString(" • "),
                iconKey = program.iconKey
        )
    }
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage = _userMessage.asSharedFlow()

    fun onActivateProgram(programId: String) {
        viewModelScope.launch { routinesRepository.activateProgram(programId) }
    }

    fun onStopProgram(
            programId: String,
            reason: String? = null,
            endWeek: Int? = null,
            endDay: Int? = null
    ) {
        viewModelScope.launch { routinesRepository.stopProgram(programId, reason, endWeek, endDay) }
    }

    fun onToggleActiveWeeklyRoutine(id: String, isActive: Boolean, reason: String? = null) {
        viewModelScope.launch {
            if (!isActive) {
                // Check if this routine is part of an active program
                val programs = routinesRepository.getAllPrograms().firstOrNull() ?: emptyList()
                val activeProgram = programs.find { it.program.isActive }

                if (activeProgram != null) {
                    val crossRefs =
                            routinesRepository
                                    .getProgramWeeklyRoutineCrossRefs(activeProgram.program.id)
                                    .firstOrNull()
                                    ?: emptyList()
                    if (crossRefs.any { it.weeklyRoutineId == id }) {
                        _userMessage.emit(
                                "No se puede desactivar una rutina gestionada por un programa activo."
                        )
                        return@launch
                    }
                }
            }

            if (isActive) {
                routinesRepository.setWeeklyRoutineActive(id)
            } else {
                routinesRepository.setWeeklyRoutineInactive(id, reason)
            }
        }
    }

    fun onDeleteWeeklyRoutine(id: String) {
        viewModelScope.launch { routinesRepository.softDeleteWeeklyRoutine(id) }
    }

    fun onDeleteRoutine(id: String) {
        viewModelScope.launch { routinesRepository.softDeleteRoutine(id) }
    }

    fun onDeleteProgram(id: String) {
        viewModelScope.launch { routinesRepository.softDeleteProgram(id) }
    }
    fun onScanResult(url: String) {
        // Expected format: lionfitness://share/<uuid>
        val prefix = "lionfitness://share/"
        if (url.startsWith(prefix)) {
            val uuid = url.removePrefix(prefix)
            viewModelScope.launch { _shareImportEvent.emit(uuid) }
        } else {
            viewModelScope.launch { _userMessage.emit("Código QR no válido para LionFitness") }
        }
    }

    private val _shareImportEvent = MutableSharedFlow<String>()
    val shareImportEvent = _shareImportEvent.asSharedFlow()

    private val _deletionWarningEvent = MutableSharedFlow<DeletionWarning>()
    val deletionWarningEvent = _deletionWarningEvent.asSharedFlow()

    fun onTryDeleteRoutine(routineId: String, routineName: String) {
        viewModelScope.launch {
            val parents = routinesRepository.getWeeklyRoutinesUsingRoutine(routineId)
            if (parents.isNotEmpty()) {
                _deletionWarningEvent.emit(
                        DeletionWarning(
                                itemId = routineId,
                                itemName = routineName,
                                itemType = DeletionItemType.INDIVIDUAL_ROUTINE,
                                usedIn = parents.map { it.name }
                        )
                )
            } else {
                onDeleteRoutine(routineId)
            }
        }
    }

    fun onTryDeleteWeeklyRoutine(weeklyRoutineId: String, routineName: String) {
        viewModelScope.launch {
            val parents = routinesRepository.getProgramsUsingWeeklyRoutine(weeklyRoutineId)
            if (parents.isNotEmpty()) {
                _deletionWarningEvent.emit(
                        DeletionWarning(
                                itemId = weeklyRoutineId,
                                itemName = routineName,
                                itemType = DeletionItemType.WEEKLY_ROUTINE,
                                usedIn = parents.map { it.name }
                        )
                )
            } else {
                onDeleteWeeklyRoutine(weeklyRoutineId)
            }
        }
    }

    fun onToggleRoutineFavorite(routineId: String) {
        viewModelScope.launch {
            routinesRepository.toggleRoutineFavorite(routineId)
        }
    }
}

data class DeletionWarning(
        val itemId: String,
        val itemName: String,
        val itemType: DeletionItemType,
        val usedIn: List<String>
)

enum class DeletionItemType {
    INDIVIDUAL_ROUTINE,
    WEEKLY_ROUTINE
}

data class RoutinesUiState(
        val routines: List<Routine> = emptyList(),
        val weeklyRoutines: List<WeeklyRoutineData> = emptyList(),
        val programs: List<ProgramCardData> = emptyList()
)
