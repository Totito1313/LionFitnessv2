package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineForSelection
import com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineUi
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Types of training focus for program phases */
enum class PhaseFocus(val label: String) {
    ADAPTACION("Adaptación"),
    HIPERTROFIA("Hipertrofia"),
    FUERZA("Fuerza"),
    POTENCIA("Potencia"),
    RESISTENCIA("Resistencia"),
    DEFINICION("Definición"),
    VOLUMEN("Volumen"),
    RECOMPOSICION("Recomposición"),
    FUNCIONAL("Funcional"),
    DESCARGA("Descarga / Recuperación")
}

data class ProgramPhase(
        val id: String = UUID.randomUUID().toString(),
        val name: String = "",
        val focus: PhaseFocus = PhaseFocus.HIPERTROFIA,
        val startWeek: Int = 1,
        val durationWeeks: Int = 1,
        val weeklyRoutines: List<WeeklyRoutineUi> = emptyList(),
        val isExpanded: Boolean = true,
        val selectedTab: PhaseTab = PhaseTab.TRAINING,
        // Details
        val description: String = "",
        val calories: Int? = null,
        val dietType: String? = null,
        val supplements: List<PhaseSupplement> = emptyList()
)

@Serializable
data class PhaseSupplement(
        val name: String,
        val dose: String = "",
        val timing: String = "" // Pre-entreno, Post-entreno, etc.
)

enum class PhaseTab {
    TRAINING,
    DETAILS
}

@HiltViewModel
class CreateProgramViewModel
@Inject
constructor(private val routinesRepository: RoutinesRepository) : ViewModel() {

    private val _programName = MutableStateFlow("")
    val programName: StateFlow<String> = _programName.asStateFlow()

    private val _phases = MutableStateFlow<List<ProgramPhase>>(emptyList())
    val phases: StateFlow<List<ProgramPhase>> = _phases.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.INTERMEDIATE)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    // Icon selection for program
    private val _selectedIconKey = MutableStateFlow<String?>(null)
    val selectedIconKey: StateFlow<String?> = _selectedIconKey.asStateFlow()

    fun onIconSelected(iconKey: String) {
        _selectedIconKey.value = iconKey
    }

    // Available weekly routines for selection
    private val _availableWeeklyRoutines =
            MutableStateFlow<
                    List<
                            com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineForSelection>>(
                    emptyList()
            )
    val availableWeeklyRoutines:
            StateFlow<
                    List<
                            com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineForSelection>> =
            _availableWeeklyRoutines.asStateFlow()

    // Derived state for total duration
    val totalDurationWeeks =
            _phases.combine(_phases) { phases, _ -> phases.sumOf { it.durationWeeks } }

    init {
        loadAvailableWeeklyRoutines()
    }

    private fun loadAvailableWeeklyRoutines() {
        viewModelScope.launch {
            routinesRepository.getAllWeeklyRoutines().collect { weeklyRoutines ->
                _availableWeeklyRoutines.value =
                        weeklyRoutines.map { wrWithRoutines ->
                            com.schwarckstudio.lionfitness.ui.components.routines.creation
                                    .WeeklyRoutineForSelection(
                                            id = wrWithRoutines.weeklyRoutine.id,
                                            name = wrWithRoutines.weeklyRoutine.name,
                                            daysCount = wrWithRoutines.routines.size,
                                            difficulty =
                                                    wrWithRoutines.weeklyRoutine.difficulty.label
                                    )
                        }
            }
        }
    }

    fun onProgramNameChange(name: String) {
        _programName.value = name
    }

    fun addPhase() {
        val currentPhases = _phases.value
        val lastPhase = currentPhases.lastOrNull()
        val startWeek = if (lastPhase != null) lastPhase.startWeek + lastPhase.durationWeeks else 1

        val newPhase =
                ProgramPhase(
                        name = "Nueva Fase",
                        focus = PhaseFocus.HIPERTROFIA,
                        startWeek = startWeek,
                        durationWeeks = 1
                )
        _phases.value = currentPhases + newPhase
    }

    fun togglePhaseExpansion(phaseId: String) {
        _phases.value =
                _phases.value.map {
                    if (it.id == phaseId) it.copy(isExpanded = !it.isExpanded) else it
                }
    }

    fun updatePhaseFocus(phaseId: String, focus: PhaseFocus) {
        _phases.value = _phases.value.map { if (it.id == phaseId) it.copy(focus = focus) else it }
    }

    fun updatePhaseName(phaseId: String, name: String) {
        _phases.value = _phases.value.map { if (it.id == phaseId) it.copy(name = name) else it }
    }

    fun updatePhaseDuration(phaseId: String, weeks: Int) {
        val updatedPhases = _phases.value.toMutableList()
        val index = updatedPhases.indexOfFirst { it.id == phaseId }
        if (index == -1) return

        updatedPhases[index] = updatedPhases[index].copy(durationWeeks = weeks)

        // Recalculate startWeek for subsequent phases
        for (i in (index + 1) until updatedPhases.size) {
            val prevPhase = updatedPhases[i - 1]
            updatedPhases[i] =
                    updatedPhases[i].copy(startWeek = prevPhase.startWeek + prevPhase.durationWeeks)
        }
        _phases.value = updatedPhases
    }

    fun duplicatePhase(phaseId: String) {
        val currentPhases = _phases.value
        val phaseIndex = currentPhases.indexOfFirst { it.id == phaseId }
        if (phaseIndex == -1) return

        val originalPhase = currentPhases[phaseIndex]
        val lastPhase = currentPhases.lastOrNull()
        val startWeek = if (lastPhase != null) lastPhase.startWeek + lastPhase.durationWeeks else 1

        val duplicatedPhase =
                originalPhase.copy(
                        id = UUID.randomUUID().toString(),
                        name = "${originalPhase.name} (Copia)",
                        startWeek = startWeek,
                        weeklyRoutines =
                                originalPhase.weeklyRoutines.map {
                                    it.copy(listId = UUID.randomUUID().toString())
                                }
                )
        _phases.value = currentPhases + duplicatedPhase
    }

    fun deletePhase(phaseId: String) {
        val currentPhases = _phases.value.toMutableList()
        val index = currentPhases.indexOfFirst { it.id == phaseId }
        if (index == -1) return

        currentPhases.removeAt(index)

        // Recalculate startWeek for all phases after index
        for (i in index until currentPhases.size) {
            val prevPhase = if (i > 0) currentPhases[i - 1] else null
            val newStartWeek =
                    if (prevPhase != null) prevPhase.startWeek + prevPhase.durationWeeks else 1
            currentPhases[i] = currentPhases[i].copy(startWeek = newStartWeek)
        }
        _phases.value = currentPhases
    }

    fun togglePhaseTab(phaseId: String, tab: PhaseTab) {
        _phases.value =
                _phases.value.map { if (it.id == phaseId) it.copy(selectedTab = tab) else it }
    }

    fun addWeeklyRoutineToPhase(
            phaseId: String,
            routine:
                    com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineForSelection
    ) {
        _phases.value =
                _phases.value.map { phase ->
                    if (phase.id == phaseId) {
                        val newRoutine =
                                WeeklyRoutineUi(
                                        id = routine.id,
                                        listId = UUID.randomUUID().toString(),
                                        name = routine.name,
                                        daysCount = routine.daysCount,
                                        focus = routine.difficulty
                                )
                        // Auto-expand duration to match new list size (Sequential Playlist Logic)
                        val updatedRoutines = phase.weeklyRoutines + newRoutine
                        phase.copy(
                                weeklyRoutines = updatedRoutines,
                                durationWeeks = updatedRoutines.size
                        )
                    } else phase
                }
        // Recalculate start weeks for subsequent phases
        recalculateStartWeeks()
    }

    fun removeWeeklyRoutineFromPhase(phaseId: String, routineIndex: Int) {
        _phases.value =
                _phases.value.map { phase ->
                    if (phase.id == phaseId) {
                        val mutableList = phase.weeklyRoutines.toMutableList()
                        if (routineIndex in mutableList.indices) {
                            mutableList.removeAt(routineIndex)
                        }
                        // Sync duration with list size
                        phase.copy(
                                weeklyRoutines = mutableList,
                                durationWeeks =
                                        mutableList.size.coerceAtLeast(
                                                1
                                        ) // Keep at least 1 week duration even if empty? Or 0? 1 is
                                // safer for UI.
                                )
                    } else phase
                }
        recalculateStartWeeks()
    }

    // --- Phase Details Updates ---

    fun updatePhaseDescription(phaseId: String, description: String) {
        _phases.value =
                _phases.value.map {
                    if (it.id == phaseId) it.copy(description = description) else it
                }
    }

    fun updatePhaseCalories(phaseId: String, calories: Int?) {
        _phases.value =
                _phases.value.map { if (it.id == phaseId) it.copy(calories = calories) else it }
    }

    fun updatePhaseDietType(phaseId: String, dietType: String?) {
        _phases.value =
                _phases.value.map { if (it.id == phaseId) it.copy(dietType = dietType) else it }
    }

    fun addPhaseSupplement(phaseId: String) {
        // Creates a default supplement to be edited
        val newSupplement =
                PhaseSupplement(name = "Nuevo Suplemento", dose = "5g", timing = "Pre-entreno")
        _phases.value =
                _phases.value.map {
                    if (it.id == phaseId) it.copy(supplements = it.supplements + newSupplement)
                    else it
                }
    }

    fun updatePhaseSupplement(phaseId: String, index: Int, supplement: PhaseSupplement) {
        _phases.value =
                _phases.value.map { phase ->
                    if (phase.id == phaseId) {
                        if (index in phase.supplements.indices) {
                            val newSupplements = phase.supplements.toMutableList()
                            newSupplements[index] = supplement
                            phase.copy(supplements = newSupplements)
                        } else phase
                    } else phase
                }
    }

    fun removePhaseSupplement(phaseId: String, index: Int) {
        _phases.value =
                _phases.value.map { phase ->
                    if (phase.id == phaseId) {
                        if (index in phase.supplements.indices) {
                            val newSupplements = phase.supplements.toMutableList()
                            newSupplements.removeAt(index)
                            phase.copy(supplements = newSupplements)
                        } else phase
                    } else phase
                }
    }

    private fun recalculateStartWeeks() {
        val updatedPhases = _phases.value.toMutableList()
        if (updatedPhases.isEmpty()) return

        for (i in 1 until updatedPhases.size) {
            val prevPhase = updatedPhases[i - 1]
            updatedPhases[i] =
                    updatedPhases[i].copy(startWeek = prevPhase.startWeek + prevPhase.durationWeeks)
        }
        _phases.value = updatedPhases
    }

    private var currentProgramId: String? = null

    fun loadProgram(id: String, forEdit: Boolean = true) {
        // Only set currentProgramId if we're editing (not copying)
        currentProgramId = if (forEdit) id else null
        viewModelScope.launch {
            val program = routinesRepository.getProgramWithWeeklyRoutines(id).firstOrNull()?.program
            if (program != null) {
                // Append "(copia)" to name if copying
                _programName.value = if (forEdit) program.name else "${program.name} (copia)"
                _selectedDifficulty.value = program.difficulty
                _selectedIconKey.value = program.iconKey
            }

            val crossRefs =
                    routinesRepository.getProgramWeeklyRoutineCrossRefs(id).firstOrNull()
                            ?: emptyList()
            // Map structure
            // Group by phaseNumber
            val phasesMap = crossRefs.groupBy { it.phaseNumber }.toSortedMap()

            val loadedPhases =
                    phasesMap.map { (_, refs) ->
                        val firstRef = refs.first()
                        val sortedRefs = refs.sortedBy { it.weekNumber }
                        val startWeek = sortedRefs.first().weekNumber
                        // Duration is the number of weeks in this phase (max - min + 1)
                        val minWeek = sortedRefs.minOf { it.weekNumber }
                        val maxWeek = sortedRefs.maxOf { it.weekNumber }
                        val duration = maxWeek - minWeek + 1

                        // Map weekly routines
                        val weeklyRoutineUis =
                                sortedRefs.mapNotNull { ref ->
                                    val wrDetails =
                                            routinesRepository
                                                    .getWeeklyRoutineWithRoutines(
                                                            ref.weeklyRoutineId
                                                    )
                                                    .firstOrNull()
                                    if (wrDetails != null) {
                                        com.schwarckstudio.lionfitness.ui.components.routines
                                                .creation.WeeklyRoutineUi(
                                                id = wrDetails.weeklyRoutine.id,
                                                listId = UUID.randomUUID().toString(),
                                                name = wrDetails.weeklyRoutine.name,
                                                daysCount = wrDetails.routines.size,
                                                focus = wrDetails.weeklyRoutine.difficulty.label
                                        )
                                    } else null
                                }

                        // Parse supplements JSON
                        val supplementsList =
                                try {
                                    if (!firstRef.phaseSupplements.isNullOrBlank()) {
                                        kotlinx.serialization.json.Json.decodeFromString<
                                                List<PhaseSupplement>>(firstRef.phaseSupplements)
                                    } else emptyList()
                                } catch (e: Exception) {
                                    emptyList()
                                }

                        ProgramPhase(
                                id = UUID.randomUUID().toString(),
                                name = firstRef.phaseName,
                                focus = PhaseFocus.values().find { it.label == firstRef.phaseFocus }
                                                ?: PhaseFocus.HIPERTROFIA,
                                startWeek = startWeek,
                                durationWeeks = duration,
                                weeklyRoutines = weeklyRoutineUis,
                                description = firstRef.phaseDescription ?: "",
                                calories = firstRef.phaseCalories,
                                dietType = firstRef.phaseDietType,
                                supplements = supplementsList
                        )
                    }
            _phases.value = loadedPhases
        }
    }

    fun saveProgram(onSuccess: () -> Unit) {
        val name = _programName.value
        if (name.isBlank()) return

        viewModelScope.launch {
            val programId = currentProgramId ?: UUID.randomUUID().toString()
            val entity =
                    ProgramEntity(
                            id = programId,
                            name = name,
                            description = "",
                            executionCount = 0,
                            isActive = false,
                            isAiCreated = false,
                            isSynced = false,
                            isImported = false, // If editing, keep original? Or overwrite?
                            // If we are editing, we are likely owner.
                            userNotes = "",
                            aiAnalysis = "",
                            compositionQuality = 0f,
                            lastPerformed = null,
                            startDate = System.currentTimeMillis(),
                            endDate =
                                    System.currentTimeMillis() +
                                            (_phases.value.sumOf { it.durationWeeks } *
                                                    7L *
                                                    24 *
                                                    60 *
                                                    60 *
                                                    1000),
                            difficulty = _selectedDifficulty.value,
                            iconKey = _selectedIconKey.value,
                            recordsInProgram = emptyList(),
                            weightVolume = 0.0,
                            setVolume = 0,
                            weeklyCalories = emptyMap(),
                            programBpm = emptyMap()
                    )

            routinesRepository.insertProgram(entity)

            // If editing, clear old cross refs first
            if (currentProgramId != null) {
                routinesRepository.deleteProgramWeeklyRoutineCrossRefs(programId)
            }

            // Link Weekly Routines to Program via CrossRefs with phase data
            var currentWeekNumber = 1
            _phases.value.forEachIndexed { phaseIndex, phase ->
                // Sequential Playlist Logic:
                // Each routine in the list corresponds to 1 week.
                // We iterate through the list and assign week numbers sequentially.

                phase.weeklyRoutines.forEachIndexed { index, routineUi ->
                    val supplementsJson =
                            if (phase.supplements.isNotEmpty()) {
                                kotlinx.serialization.json.Json.encodeToString(phase.supplements)
                            } else null

                    val crossRef =
                            ProgramWeeklyRoutineCrossRef(
                                    programId = programId,
                                    weeklyRoutineId = routineUi.id,
                                    weekNumber = currentWeekNumber + index,
                                    phaseNumber = phaseIndex + 1,
                                    phaseName = phase.name,
                                    phaseFocus = phase.focus.label,
                                    phaseDescription = phase.description,
                                    phaseCalories = phase.calories,
                                    phaseDietType = phase.dietType,
                                    phaseSupplements = supplementsJson
                            )
                    routinesRepository.insertProgramWeeklyRoutineCrossRef(crossRef)
                }

                // Advance currentWeekNumber by the number of routines (weeks) in this phase
                // Use MAX(1, size) to reserve at least one week if empty?
                // Creating a program with empty phases is edge case.
                // Assuming standard usage:
                currentWeekNumber += phase.weeklyRoutines.size.coerceAtLeast(1)
            }

            onSuccess()
        }
    }
}
