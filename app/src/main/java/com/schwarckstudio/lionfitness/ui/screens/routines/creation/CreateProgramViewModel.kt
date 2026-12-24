package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.programShape
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanOption
import com.schwarckstudio.lionfitness.ui.navigation.EditorSession
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Lo que se busca en una fase. Se guarda [stored], el nombre en español, sea cual sea el idioma. [aim] es lo que se consigue, en mitad de una frase. */
enum class PhaseFocus(val stored: String, private val en: String, private val aimEs: String, private val aimEn: String, private val noteEs: String, private val noteEn: String) {
    ADAPTACION("Adaptación", "Adaptation", "empezar", "start out", "Poco peso y buena técnica", "Light weight and good form"),
    HIPERTROFIA("Hipertrofia", "Hypertrophy", "ganar músculo", "gain muscle", "Muchas series, dos repeticiones de sobra", "Plenty of sets, two reps in reserve"),
    FUERZA("Fuerza", "Strength", "ganar fuerza", "gain strength", "Menos series y más peso", "Fewer sets and more weight"),
    POTENCIA("Potencia", "Power", "ganar potencia", "gain power", "Pocas repeticiones, rápidas", "Few reps, done fast"),
    RESISTENCIA("Resistencia", "Endurance", "aguantar más", "last longer", "Muchas repeticiones y poco descanso", "Lots of reps and little rest"),
    DEFINICION("Definición", "Cutting", "definir", "cut", "Mantener el peso en la barra mientras se baja", "Keep the load while you lean out"),
    VOLUMEN("Volumen", "Bulking", "ganar volumen", "bulk up", "Más series cada semana", "More sets every week"),
    RECOMPOSICION("Recomposición", "Recomposition", "recomponer", "recomp", "Ganar músculo sin subir de peso", "Gain muscle at the same weight"),
    FUNCIONAL("Funcional", "Functional", "moverte mejor", "move better", "Ejercicios de todo el cuerpo", "Full body movements"),
    DESCARGA("Descarga / Recuperación", "Deload / Recovery", "descansar", "recover", "La mitad de series, para llegar fresco", "Half the sets, to come back fresh");

    val label: String get() = inLanguage(stored, en)
    val aim: String get() = inLanguage(aimEs, aimEn)
    val note: String get() = inLanguage(noteEs, noteEn)

    companion object {
        fun from(stored: String?): PhaseFocus? = entries.find { it.stored == stored }

        /** Lo que se puede buscar con un programa entero. */
        val aims: List<PhaseFocus> = entries - DESCARGA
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
    /** Cuándo empieza, si aún no se sigue; null si ya está en marcha o en pausa: eso no se cambia aquí. */
    val start: LocalDate? = LocalDate.now().weekStart().plusWeeks(1),
    val isSaving: Boolean = false
) {
    /** Lo que se busca: lo de la última fase que no es de descanso. */
    val aim: PhaseFocus get() = phases.lastOrNull { it.focus != PhaseFocus.DESCARGA }?.focus ?: PhaseFocus.HIPERTROFIA

    /**
     * El mismo programa con otras semanas u otra meta: las fases se reparten de nuevo y cada semana conserva su plan. Las que sobran
     * repiten el último o, si no hay ninguno, [filler]. Lo escrito en una fase se queda con la que busca lo mismo.
     */
    fun reshaped(weeks: Int, aim: PhaseFocus, filler: WeeklyOption?): CreateProgramState {
        val now = phases.flatMap { it.weeks }
        val last = now.lastOrNull() ?: filler ?: return copy(phases = listOf((phases.find { it.focus == aim } ?: phases.first()).copy(focus = aim)))
        val shape = programShape(weeks, plain = aim == PhaseFocus.HIPERTROFIA || aim == PhaseFocus.ADAPTACION)
        val parts = listOf(PhaseFocus.HIPERTROFIA to shape.base, aim to shape.goal, PhaseFocus.DESCARGA to shape.deload).filter { it.second > 0 }
        var at = 0
        return copy(phases = parts.map { (focus, length) ->
            val old = phases.find { it.focus == focus } ?: ProgramPhase(focus = focus)
            old.copy(weeks = List(length) { now.getOrNull(at + it) ?: last }).also { at += length }
        })
    }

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
        val isRunning = isEdit && (program.isActive || program.id in routinesRepository.pausedPrograms.first())
        _state.value = CreateProgramState(
            start = if (isRunning) null else LocalDate.now().weekStart().plusWeeks(1),
            name = if (isEdit) program.name else "${program.name} (${inLanguage("copia", "copy")})",
            iconKey = program.iconKey,
            phases = phases.ifEmpty { listOf(ProgramPhase()) }
        )
    }

    fun onNameChange(name: String) = _state.update { it.copy(name = name) }

    fun onIconSelected(iconKey: String) = _state.update { it.copy(iconKey = iconKey) }

    fun onStartSelected(start: LocalDate) = _state.update { it.copy(start = start) }

    fun reshape(weeks: Int, aim: PhaseFocus, filler: WeeklyOption?) = _state.update { it.reshaped(weeks, aim, filler) }

    fun moveWeek(phaseId: String, from: Int, to: Int) = editWeeks(phaseId) { weeks -> weeks.toMutableList().apply { add(to, removeAt(from)) } }

    fun setWeek(phaseId: String, index: Int, week: WeeklyOption) = editWeeks(phaseId) { weeks -> weeks.mapIndexed { at, old -> if (at == index) week else old } }

    fun removeWeek(phaseId: String, index: Int) = editWeeks(phaseId) { weeks -> weeks.filterIndexed { at, _ -> at != index } }

    private fun editWeeks(phaseId: String, change: (List<WeeklyOption>) -> List<WeeklyOption>) = _state.update { state ->
        state.copy(phases = state.phases.map { if (it.id == phaseId) it.copy(weeks = change(it.weeks)) else it })
    }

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

    /** Con [begin], además se pone en marcha el día elegido. */
    fun save(begin: Boolean = false, onSaved: () -> Unit) {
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
            if (begin && state.start != null) routinesRepository.activateProgram(id, state.start)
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
