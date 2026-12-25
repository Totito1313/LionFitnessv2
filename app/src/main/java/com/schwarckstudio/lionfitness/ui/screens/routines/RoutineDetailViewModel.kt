package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.dto.export.ExportType
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.LoadReason
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.usecase.GetNextLoadUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetRoutineLooksUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.weekDayIndex
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Un plan semanal que lleva la rutina, y qué días. */
data class UsedIn(val id: String, val name: String, val isActive: Boolean, val days: List<Int>)

data class RoutineDetailUiState(
    val routine: RoutineEntity? = null,
    val look: RoutineLook? = null,
    /** El que se sigue, primero. */
    val usedIn: List<UsedIn> = emptyList(),
    /** Qué peso probar la próxima vez, y en qué ejercicio. */
    val nextLoad: Pair<String, NextLoad>? = null,
    /** Las carpetas que ya hay, por si va a una de ellas. */
    val folders: List<String> = emptyList(),
    /** Las veces que se hizo, de la más reciente a la más antigua. */
    val history: List<WorkoutSessionEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RoutineDetailViewModel @Inject constructor(
    private val repository: RoutinesRepository, private val getLooks: GetRoutineLooksUseCase,
    private val getNextLoad: GetNextLoadUseCase, private val sharing: PlanSharing, private val getReports: GetWorkoutReportsUseCase
) : ViewModel() {

    private val shownId = MutableStateFlow<String?>(null)

    /** Al borrarla se sale de aquí: hasta entonces se queda como estaba. */
    private var leaving = false

    val uiState: StateFlow<RoutineDetailUiState> = shownId.filterNotNull().flatMapLatest { id ->
        combine(
            repository.getRoutineWithExercises(id), getLooks(), repository.getAllWeeklyRoutines(), repository.getAllWeeklyRoutineCrossRefs(), getReports()
        ) { routine, looks, weekly, refs, reports ->
            val look = looks.byId[id]
            if (routine == null || look == null) return@combine RoutineDetailUiState(isLoading = false, error = inLanguage("Quizá la borraste. Mira en la papelera.", "Maybe you deleted it. Check the trash."))
            val daysIn = refs.filter { it.routineId == id }.groupBy({ it.weeklyRoutineId }, { weekDayIndex(it.dayOfWeek) })
            RoutineDetailUiState(
                routine.routine, look,
                usedIn = weekly.map { it.weeklyRoutine }.filter { it.id in daysIn }.map { UsedIn(it.id, it.name, it.isActive, daysIn.getValue(it.id).filterNotNull().sorted()) }.sortedByDescending { it.isActive },
                nextLoad = nextLoadOf(look),
                folders = looks.byId.values.mapNotNull { it.folder }.distinct().sorted(),
                // Los kilos se cuentan de sus series, y no de lo que se guardó aquel día
                history = reports.filter { it.session.routineId == id }.map { it.session.copy(totalVolumeKg = it.volumeKg) }.sortedByDescending { it.startTime },
                isLoading = false
            )
        }
    }.filter { !leaving }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RoutineDetailUiState())

    /** El primer ejercicio al que ya le toca subir; si no hay, el primero del que se sabe algo. */
    private suspend fun nextLoadOf(routine: RoutineLook): Pair<String, NextLoad>? {
        val loads = routine.exercises.mapNotNull { line ->
            val asked = line.main?.let { set -> set.repsMin.takeIf { it > 0 }?.let { it..maxOf(it, set.repsMax ?: it) } }
            getNextLoad(line.exerciseId, asked)?.let { line.name to it }
        }
        return loads.firstOrNull { it.second.reason == LoadReason.Up } ?: loads.firstOrNull()
    }

    val shareState: StateFlow<ShareState?> = sharing.state

    fun loadRoutine(routineId: String) {
        shownId.value = routineId
    }

    fun shareRoutine(routineId: String) = sharing.share(viewModelScope, routineId, ExportType.ROUTINE)

    fun clearShareState() = sharing.dismiss()

    fun softDeleteRoutine(routineId: String, onDeleted: () -> Unit) {
        leaving = true
        viewModelScope.launch {
            repository.softDeleteRoutine(routineId)
            onDeleted()
        }
    }

    fun setFolder(routineId: String, folder: String?) {
        viewModelScope.launch { repository.setRoutineFolder(routineId, folder) }
    }

    /** Null le devuelve el de lo que más trabaja. */
    fun setColor(routineId: String, color: String?) {
        viewModelScope.launch { repository.setRoutineColor(routineId, color) }
    }

    fun toggleFavorite(routineId: String) {
        viewModelScope.launch { repository.toggleRoutineFavorite(routineId) }
    }
}
