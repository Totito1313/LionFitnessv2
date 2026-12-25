package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.recordsAfterFix
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.wholeMinutes
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Un ejercicio del entreno que se corrige, con las series tal como se guardaron. */
data class EditedExercise(val id: String, val name: String, val work: BodyWork, val measure: Measure, val sets: List<WorkoutSetEntity>)

data class EditWorkoutState(
    val isReady: Boolean = false, val name: String = "", val day: LocalDate = LocalDate.now(), val time: LocalTime = LocalTime.NOON, val minutes: Int = 0, val exercises: List<EditedExercise> = emptyList(), val ownColor: String? = null, val isSaving: Boolean = false
)

/** Corregir un entreno guardado: un peso mal escrito, una serie de más, el día que no era. Los récords se vuelven a mirar desde ese día. */
@HiltViewModel
class EditWorkoutViewModel @Inject constructor(private val getReports: GetWorkoutReportsUseCase, private val workouts: WorkoutRepository) : ViewModel() {
    private val _state = MutableStateFlow(EditWorkoutState())
    val state: StateFlow<EditWorkoutState> = _state
    private var original: WorkoutReport? = null

    fun open(workoutId: String) {
        if (original?.id == workoutId) return
        original = null
        _state.value = EditWorkoutState()
        viewModelScope.launch {
            val report = getReports().first().find { it.id == workoutId } ?: return@launch
            original = report
            val start = Instant.ofEpochMilli(report.startTime).atZone(ZoneId.systemDefault())
            _state.value = EditWorkoutState(
                true, report.name, start.toLocalDate(), start.toLocalTime(), wholeMinutes(report.seconds).toInt(), report.exercises.map { EditedExercise(it.exerciseId, it.name.orEmpty(), it.work, it.measure, it.sets) }, report.ownColor
            )
        }
    }

    /** Al irse: la próxima vez se lee de nuevo. */
    fun close() { original = null }

    fun change(change: EditWorkoutState.() -> EditWorkoutState) = _state.update(change)

    fun setSet(exerciseId: String, index: Int, set: WorkoutSetEntity) = editSets(exerciseId) { sets -> sets.mapIndexed { at, old -> if (at == index) set else old } }

    /** Quitar la última serie de un ejercicio lo quita de ese día. */
    fun removeSet(exerciseId: String, index: Int) = editSets(exerciseId) { sets -> sets.filterIndexed { at, _ -> at != index } }

    fun addSet(exerciseId: String) = editSets(exerciseId) { sets -> sets + sets.last().copy(id = 0, setNumber = sets.size + 1, isPersonalRecord = false) }

    private fun editSets(exerciseId: String, change: (List<WorkoutSetEntity>) -> List<WorkoutSetEntity>) = _state.update { state ->
        state.copy(exercises = state.exercises.map { if (it.id == exerciseId) it.copy(sets = change(it.sets)) else it }.filter { it.sets.isNotEmpty() })
    }

    fun save(onSaved: () -> Unit) {
        val report = original ?: return
        val state = _state.value
        if (state.isSaving || state.name.isBlank() || state.exercises.isEmpty()) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val start = state.day.atTime(state.time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val moved = start - report.startTime
            val sets = state.exercises.flatMap { one -> one.sets.mapIndexed { index, set -> set.copy(setNumber = index + 1, completedAt = set.completedAt + moved) } }
            val before = report.exercises.associateBy { it.exerciseId }
            val volume = sets.filter { it.type != SetType.WARMUP }.sumOf { set -> before[set.exerciseId]?.let { it.load.volume(set.mark, it.bodyKg) } ?: (set.weight * set.reps) }
            val fixed = recordsAfterFix(report.id, start, sets, getReports().first())
            val seconds = if (state.minutes == wholeMinutes(report.seconds).toInt()) report.seconds else state.minutes * 60L
            workouts.updateWorkout(
                report.session.copy(name = state.name.trim(), startTime = start, endTime = start + seconds * 1000, durationSeconds = seconds, totalVolumeKg = volume), fixed.sets, fixed.others
            )
            original = null
            onSaved()
        }
    }
}
