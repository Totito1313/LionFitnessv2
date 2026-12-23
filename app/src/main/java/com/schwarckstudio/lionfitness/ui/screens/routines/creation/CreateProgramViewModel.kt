package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanOption
import com.schwarckstudio.lionfitness.ui.navigation.EditorSession
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.navigation.Screen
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
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import com.schwarckstudio.lionfitness.util.inLanguage

/** Lo que se busca en una fase. Se guarda [stored], el nombre en español, sea cual sea el idioma. */
enum class PhaseFocus(val stored: String, private val en: String) {
    ADAPTACION("Adaptación", "Adaptation"),
    HIPERTROFIA("Hipertrofia", "Hypertrophy"),
    FUERZA("Fuerza", "Strength"),
    POTENCIA("Potencia", "Power"),
    RESISTENCIA("Resistencia", "Endurance"),
    DEFINICION("Definición", "Cutting"),
    VOLUMEN("Volumen", "Bulking"),
    RECOMPOSICION("Recomposición", "Recomposition"),
    FUNCIONAL("Funcional", "Functional"),
    DESCARGA("Descarga / Recuperación", "Deload / Recovery");

    val label: String get() = inLanguage(stored, en)

    companion object {
        fun from(stored: String?): PhaseFocus? = entries.find { it.stored == stored }
    }
}

@Serializable
data class PhaseSupplement(
    val name: String,
    val dose: String = "",
    val timing: String = ""
)

/** Un plan semanal que se puede poner en una fase. */
data class WeeklyOption(
    override val id: String,
    override val name: String,
    val days: Int,
    val difficulty: Difficulty
) : PlanOption {
    override val summary: String get() = (if (days == 1) inLanguage("1 día", "1 day") else inLanguage("$days días", "$days days")) + "  ·  ${difficulty.label}"
}

data class ProgramPhase(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val focus: PhaseFocus = PhaseFocus.HIPERTROFIA,
    /** Un plan por semana, en orden. */
    val weeks: List<WeeklyOption> = emptyList(),
    val description: String = "",
    val calories: Int? = null,
    val dietType: String = "",
    val supplements: List<PhaseSupplement> = emptyList()
)

data class CreateProgramState(
    val name: String = "",
    val iconKey: String? = null,
    val phases: List<ProgramPhase> = listOf(ProgramPhase()),
    val isSaving: Boolean = false
) {
    val totalWeeks: Int get() = phases.sumOf { it.weeks.size }
    val difficulty: Difficulty
        get() = phases.flatMap { it.weeks }.groupingBy { it.difficulty }.eachCount().maxByOrNull { it.value }?.key ?: Difficulty.INTERMEDIATE
}

@HiltViewModel
class CreateProgramViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CreateProgramState())
    val state: StateFlow<CreateProgramState> = _state.asStateFlow()

    val options: StateFlow<List<WeeklyOption>> = routinesRepository.getAllWeeklyRoutines()
        .map { all -> all.map { it.toOption() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val session = EditorSession {
        loading?.cancel()
        original = null
        phaseWaiting = null
        _state.value = CreateProgramState()
    }
    private var loading: Job? = null
    private var original: ProgramEntity? = null

    /** La fase que espera el plan semanal que se fue a crear. */
    private var phaseWaiting: String? = null

    fun open(screen: Screen.CreateProgram) {
        val created = NavigationResultManager.consumeWeeklyResult()
        if (session.open(screen)) {
            if (screen.programId != null) loading = viewModelScope.launch { load(screen.programId, screen.isEditMode) }
        } else {
            val phase = phaseWaiting
            if (created != null && phase != null) viewModelScope.launch {
                routinesRepository.getWeeklyRoutineWithRoutines(created).first()?.let { addWeek(phase, it.toOption()) }
            }
            phaseWaiting = null
        }
    }

    fun close(screen: Screen) = session.close(screen)

    fun waitForWeek(phaseId: String) {
        phaseWaiting = phaseId
    }

    private fun WeeklyRoutineWithRoutines.toOption() = WeeklyOption(
        id = weeklyRoutine.id,
        name = weeklyRoutine.name,
        days = weeklyRoutine.daysPerWeek.takeIf { it > 0 } ?: routines.size,
        difficulty = weeklyRoutine.difficulty
    )

    private suspend fun load(id: String, isEdit: Boolean) {
        val program = routinesRepository.getProgramWithWeeklyRoutines(id).first()?.program ?: return
        val refs = routinesRepository.getProgramWeeklyRoutineCrossRefs(id).first()
        val byId = refs.map { it.weeklyRoutineId }.distinct()
            .mapNotNull { routinesRepository.getWeeklyRoutineWithRoutines(it).first()?.toOption() }
            .associateBy { it.id }
        val phases = refs.groupBy { it.phaseNumber }.toSortedMap().values.map { ofPhase ->
            val first = ofPhase.first()
            ProgramPhase(
                name = first.phaseName,
                focus = PhaseFocus.from(first.phaseFocus) ?: PhaseFocus.HIPERTROFIA,
                weeks = ofPhase.sortedBy { it.weekNumber }.mapNotNull { byId[it.weeklyRoutineId] },
                description = first.phaseDescription.orEmpty(),
                calories = first.phaseCalories,
                dietType = first.phaseDietType.orEmpty(),
                supplements = first.phaseSupplements?.takeIf { it.isNotBlank() }
                    ?.let { runCatching { Json.decodeFromString<List<PhaseSupplement>>(it) }.getOrNull() }.orEmpty()
            )
        }
        original = program.takeIf { isEdit }
        _state.value = CreateProgramState(
            name = if (isEdit) program.name else "${program.name} (${inLanguage("copia", "copy")})",
            iconKey = program.iconKey,
            phases = phases.ifEmpty { listOf(ProgramPhase()) }
        )
    }

    fun onNameChange(name: String) = _state.update { it.copy(name = name) }

    fun onIconSelected(iconKey: String) = _state.update { it.copy(iconKey = iconKey) }

    fun addPhase() = _state.update { it.copy(phases = it.phases + ProgramPhase()) }

    fun duplicatePhase(phaseId: String) = _state.update { state ->
        val index = state.phases.indexOfFirst { it.id == phaseId }
        if (index < 0) state
        else state.copy(phases = state.phases.toMutableList().apply { add(index + 1, get(index).copy(id = UUID.randomUUID().toString())) })
    }

    fun deletePhase(phaseId: String) = _state.update { state -> state.copy(phases = state.phases.filter { it.id != phaseId }) }

    fun updatePhase(phase: ProgramPhase) = _state.update { state -> state.copy(phases = state.phases.map { if (it.id == phase.id) phase else it }) }

    fun addWeek(phaseId: String, week: WeeklyOption) = _state.update { state ->
        state.copy(phases = state.phases.map { if (it.id == phaseId) it.copy(weeks = it.weeks + week) else it })
    }

    fun save(onSaved: () -> Unit) {
        val state = _state.value
        val phases = state.phases.filter { it.weeks.isNotEmpty() }
        if (state.isSaving || state.name.isBlank() || phases.isEmpty()) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val id = original?.id ?: UUID.randomUUID().toString()
            val base = original ?: newProgram(id)
            routinesRepository.insertProgram(
                base.copy(
                    name = state.name.trim(),
                    endDate = base.startDate + state.totalWeeks * WEEK_MILLIS,
                    difficulty = state.difficulty,
                    iconKey = state.iconKey,
                    isSynced = false
                )
            )
            routinesRepository.deleteProgramWeeklyRoutineCrossRefs(id)
            var week = 1
            phases.forEachIndexed { index, phase ->
                phase.weeks.forEach { weekly ->
                    routinesRepository.insertProgramWeeklyRoutineCrossRef(
                        ProgramWeeklyRoutineCrossRef(
                            programId = id,
                            weeklyRoutineId = weekly.id,
                            weekNumber = week++,
                            phaseNumber = index + 1,
                            phaseName = phase.name.trim(),
                            phaseFocus = phase.focus.stored,
                            phaseDescription = phase.description,
                            phaseCalories = phase.calories,
                            phaseDietType = phase.dietType.ifBlank { null },
                            phaseSupplements = phase.supplements.takeIf { it.isNotEmpty() }?.let { Json.encodeToString(it) }
                        )
                    )
                }
            }
            // Si se está siguiendo, puede haber cambiado el plan de esta semana
            routinesRepository.syncPlans()
            onSaved()
        }
    }

    private fun newProgram(id: String): ProgramEntity {
        val now = System.currentTimeMillis()
        return ProgramEntity(
            id = id,
            name = "",
            description = "",
            executionCount = 0,
            isActive = false,
            isAiCreated = false,
            isSynced = false,
            userNotes = "",
            aiAnalysis = "",
            compositionQuality = 0f,
            lastPerformed = null,
            startDate = now,
            endDate = now,
            difficulty = Difficulty.INTERMEDIATE,
            recordsInProgram = emptyList(),
            weightVolume = 0.0,
            setVolume = 0,
            weeklyCalories = emptyMap(),
            programBpm = emptyMap()
        )
    }

    private companion object {
        const val WEEK_MILLIS = 7L * 24 * 60 * 60 * 1000
    }
}
