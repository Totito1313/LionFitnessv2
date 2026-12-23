package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.util.weekDayIndex
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Lo que tienen en común una rutina, un plan semanal y un programa dentro de su lista. */
interface PlanItem {
    val id: String
    val name: String
    val iconKey: String?
    val isFavorite: Boolean
    val isImported: Boolean
    val isActive: Boolean
}

data class RoutineItem(
    override val id: String,
    override val name: String,
    override val iconKey: String?,
    override val isFavorite: Boolean,
    override val isImported: Boolean,
    val exercises: Int,
    val minutes: Int,
    val muscles: List<String>
) : PlanItem {
    override val isActive get() = false
}

data class WeeklyItem(
    override val id: String,
    override val name: String,
    override val iconKey: String?,
    override val isFavorite: Boolean,
    override val isImported: Boolean,
    override val isActive: Boolean,
    val difficulty: Difficulty,
    /** Nombre de la rutina de cada día, de lunes a domingo; null es descanso. */
    val days: List<String?>
) : PlanItem

data class ProgramItem(
    override val id: String,
    override val name: String,
    override val iconKey: String?,
    override val isFavorite: Boolean,
    override val isImported: Boolean,
    override val isActive: Boolean,
    val difficulty: Difficulty,
    val weeks: Int,
    /** 0 si no se está siguiendo. */
    val currentWeek: Int,
    /** Cada fase con las semanas que dura, en orden. */
    val phases: List<Pair<String, Int>>
) : PlanItem

data class RoutinesUiState(
    val isLoading: Boolean = true,
    val routines: List<RoutineItem> = emptyList(),
    val weekly: List<WeeklyItem> = emptyList(),
    val programs: List<ProgramItem> = emptyList(),
    /** Si la app hace rutinas recomendadas. */
    val makesRoutines: Boolean = false
)

@HiltViewModel
class RoutinesViewModel @Inject constructor(repository: RoutinesRepository, settings: SettingsRepository) : ViewModel() {

    private val programs = combine(repository.getAllPrograms(), repository.getAllProgramWeeklyRoutineCrossRefs()) { programs, refs ->
        val byProgram = refs.groupBy { it.programId }
        programs.map { it.program.toItem(byProgram[it.program.id].orEmpty()) }
    }

    val uiState: StateFlow<RoutinesUiState> = combine(
        repository.getAllIndividualRoutines(),
        repository.getAllWeeklyRoutines(),
        repository.getAllWeeklyRoutineCrossRefs(),
        programs,
        settings.coachRules
    ) { routines, weekly, days, programs, rules ->
        val byWeekly = days.groupBy { it.weeklyRoutineId }
        RoutinesUiState(
            isLoading = false,
            routines = routines.map { it.toItem() },
            weekly = weekly.map { it.toItem(byWeekly[it.weeklyRoutine.id].orEmpty()) },
            programs = programs,
            makesRoutines = rules.enabled && rules.routines
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RoutinesUiState())
}

fun RoutineWithExercises.toItem() = RoutineItem(
    id = routine.id,
    name = routine.name,
    iconKey = routine.iconKey,
    isFavorite = routine.isFavorite,
    isImported = routine.isImported,
    exercises = exercises.size,
    minutes = (routine.suggestedDuration / 60_000).toInt(),
    muscles = exercises.groupingBy { MuscleGroup.labelOf(it.target) }.eachCount().entries.sortedByDescending { it.value }.map { it.key }
)

fun WeeklyRoutineWithRoutines.toItem(refs: List<WeeklyRoutineRoutineCrossRef>): WeeklyItem {
    val names = routines.associate { it.id to it.name }
    return WeeklyItem(
        id = weeklyRoutine.id,
        name = weeklyRoutine.name,
        iconKey = weeklyRoutine.iconKey,
        isFavorite = weeklyRoutine.isFavorite,
        isImported = weeklyRoutine.isImported,
        isActive = weeklyRoutine.isActive,
        difficulty = weeklyRoutine.difficulty,
        days = (0..6).map { day ->
            refs.filter { weekDayIndex(it.dayOfWeek) == day }.sortedBy { it.orderInDay }.firstNotNullOfOrNull { names[it.routineId] }
        }
    )
}

fun ProgramEntity.toItem(refs: List<ProgramWeeklyRoutineCrossRef>, now: Long = System.currentTimeMillis()): ProgramItem {
    val weeks = refs.maxOfOrNull { it.weekNumber } ?: 0
    return ProgramItem(
        id = id,
        name = name,
        iconKey = iconKey,
        isFavorite = isFavorite,
        isImported = isImported,
        isActive = isActive,
        difficulty = difficulty,
        weeks = weeks,
        currentWeek = if (isActive && startDate > 0) ((now - startDate) / WEEK_MILLIS + 1).toInt().coerceIn(1, weeks.coerceAtLeast(1)) else 0,
        phases = refs.groupBy { it.phaseNumber }.toSortedMap().map { (number, list) ->
            list.first().phaseName.ifBlank { number.toString() } to list.map { it.weekNumber }.distinct().size
        }
    )
}

const val WEEK_MILLIS = 7L * 24 * 60 * 60 * 1000
