package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * Types of training focus for program phases
 */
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
    val durationWeeks: Int = 4,
    val weeklyRoutines: List<WeeklyRoutineUi> = emptyList(),
    val isExpanded: Boolean = true,
    val hasDeloadWeek: Boolean = false,
    val selectedTab: PhaseTab = PhaseTab.TRAINING
)

enum class PhaseTab {
    TRAINING,
    DELOAD
}

@HiltViewModel
class CreateProgramViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {

    private val _programName = MutableStateFlow("")
    val programName: StateFlow<String> = _programName.asStateFlow()

    private val _phases = MutableStateFlow<List<ProgramPhase>>(emptyList())
    val phases: StateFlow<List<ProgramPhase>> = _phases.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.INTERMEDIATE)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()
    
    // Available weekly routines for selection
    private val _availableWeeklyRoutines = MutableStateFlow<List<com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineForSelection>>(emptyList())
    val availableWeeklyRoutines: StateFlow<List<com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineForSelection>> = _availableWeeklyRoutines.asStateFlow()

    // Derived state for total duration
    val totalDurationWeeks = _phases.combine(_phases) { phases, _ ->
        phases.sumOf { it.durationWeeks }
    }
    
    init {
        loadAvailableWeeklyRoutines()
    }
    
    private fun loadAvailableWeeklyRoutines() {
        viewModelScope.launch {
            routinesRepository.getAllWeeklyRoutines().collect { weeklyRoutines ->
                _availableWeeklyRoutines.value = weeklyRoutines.map { wrWithRoutines ->
                    com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineForSelection(
                        id = wrWithRoutines.weeklyRoutine.id,
                        name = wrWithRoutines.weeklyRoutine.name,
                        daysCount = wrWithRoutines.routines.size,
                        difficulty = wrWithRoutines.weeklyRoutine.difficulty.label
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
        
        val newPhase = ProgramPhase(
            name = "Nueva Fase",
            focus = PhaseFocus.HIPERTROFIA,
            startWeek = startWeek,
            durationWeeks = 4
        )
        _phases.value = currentPhases + newPhase
    }

    fun togglePhaseExpansion(phaseId: String) {
        _phases.value = _phases.value.map { 
            if (it.id == phaseId) it.copy(isExpanded = !it.isExpanded) else it
        }
    }
    
    fun updatePhaseFocus(phaseId: String, focus: PhaseFocus) {
        _phases.value = _phases.value.map { 
            if (it.id == phaseId) it.copy(focus = focus) else it
        }
    }
    
    fun updatePhaseName(phaseId: String, name: String) {
        _phases.value = _phases.value.map { 
            if (it.id == phaseId) it.copy(name = name) else it
        }
    }
    
    fun updatePhaseDuration(phaseId: String, weeks: Int) {
        val updatedPhases = _phases.value.toMutableList()
        val index = updatedPhases.indexOfFirst { it.id == phaseId }
        if (index == -1) return
        
        updatedPhases[index] = updatedPhases[index].copy(durationWeeks = weeks)
        
        // Recalculate startWeek for subsequent phases
        for (i in (index + 1) until updatedPhases.size) {
            val prevPhase = updatedPhases[i - 1]
            updatedPhases[i] = updatedPhases[i].copy(startWeek = prevPhase.startWeek + prevPhase.durationWeeks)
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
        
        val duplicatedPhase = originalPhase.copy(
            id = UUID.randomUUID().toString(),
            name = "${originalPhase.name} (Copia)",
            startWeek = startWeek,
            weeklyRoutines = originalPhase.weeklyRoutines.map { it.copy(id = UUID.randomUUID().toString()) }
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
            val newStartWeek = if (prevPhase != null) prevPhase.startWeek + prevPhase.durationWeeks else 1
            currentPhases[i] = currentPhases[i].copy(startWeek = newStartWeek)
        }
        _phases.value = currentPhases
    }
    
    fun togglePhaseTab(phaseId: String, tab: PhaseTab) {
        _phases.value = _phases.value.map { 
            if (it.id == phaseId) it.copy(selectedTab = tab) else it
        }
    }

    fun addWeeklyRoutineToPhase(phaseId: String, routine: com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyRoutineForSelection) {
        _phases.value = _phases.value.map { phase ->
            if (phase.id == phaseId) {
                val newRoutine = WeeklyRoutineUi(
                    id = routine.id,
                    name = routine.name,
                    daysCount = routine.daysCount,
                    focus = routine.difficulty
                )
                phase.copy(weeklyRoutines = phase.weeklyRoutines + newRoutine)
            } else phase
        }
    }
    
    fun removeWeeklyRoutineFromPhase(phaseId: String, routineIndex: Int) {
        _phases.value = _phases.value.map { phase ->
            if (phase.id == phaseId) {
                val mutableList = phase.weeklyRoutines.toMutableList()
                if (routineIndex in mutableList.indices) {
                    mutableList.removeAt(routineIndex)
                }
                phase.copy(weeklyRoutines = mutableList)
            } else phase
        }
    }

    fun saveProgram(onSuccess: () -> Unit) {
        val name = _programName.value
        if (name.isBlank()) return 

        viewModelScope.launch {
            val programId = UUID.randomUUID().toString()
            val entity = ProgramEntity(
                id = programId,
                name = name,
                description = "",
                // imageUrl deleted (not in entity)
                executionCount = 0,
                isActive = false,
                isAiCreated = false,
                isSynced = false,
                userNotes = "",
                aiAnalysis = "",
                compositionQuality = 0f,
                lastPerformed = null,
                startDate = 0L,
                // Store target duration in endDate relative to 0 start, so derived duration works
                endDate = (_phases.value.sumOf { it.durationWeeks } * 7L * 24 * 60 * 60 * 1000), 
                difficulty = _selectedDifficulty.value,
                // durationWeeks deleted (not in entity, derived from dates)
                // tags deleted (not in entity)

                recordsInProgram = emptyList(),
                weightVolume = 0.0,
                setVolume = 0,
                weeklyCalories = emptyMap(),
                programBpm = emptyMap()
            )
            
            routinesRepository.insertProgram(entity)

            // Link Weekly Routines to Program via CrossRefs with phase data
            var currentWeekNumber = 1
            _phases.value.forEachIndexed { phaseIndex, phase ->
                phase.weeklyRoutines.forEach { routineUi ->
                    // For each week in the phase, link the weekly routine
                    for (weekInPhase in 0 until phase.durationWeeks) {
                        val crossRef = ProgramWeeklyRoutineCrossRef(
                            programId = programId,
                            weeklyRoutineId = routineUi.id,
                            weekNumber = currentWeekNumber + weekInPhase,
                            phaseNumber = phaseIndex + 1,
                            phaseName = phase.name,
                            phaseFocus = phase.focus.label
                        )
                        routinesRepository.insertProgramWeeklyRoutineCrossRef(crossRef)
                    }
                }
                currentWeekNumber += phase.durationWeeks
            }

            onSuccess()
        }
    }
}
