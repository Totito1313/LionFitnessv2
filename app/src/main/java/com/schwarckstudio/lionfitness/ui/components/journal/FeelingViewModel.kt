package com.schwarckstudio.lionfitness.ui.components.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.domain.logic.ExerciseComfort
import com.schwarckstudio.lionfitness.domain.logic.FeelingDraft
import com.schwarckstudio.lionfitness.domain.logic.comfortOf
import com.schwarckstudio.lionfitness.domain.logic.draftOf
import com.schwarckstudio.lionfitness.domain.logic.journalOf
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SaveFeelingUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.Serializable
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** De qué se habla: un entreno, un ejercicio, algo ya apuntado o, sin nada, el día de hoy. */
data class FeelingSubject(val sessionId: String? = null, val exerciseId: String? = null, val entryId: String? = null) : Serializable

data class FeelingUiState(
    val subject: FeelingSubject, val report: WorkoutReport?, val exerciseName: String?, val day: LocalDate,
    /** Lo que ya se dijo de esto mismo, para cambiarlo. */
    val told: List<JournalEntryEntity>,
    /** Cómo viene sentando el ejercicio, y lo que se ha escrito de él, de lo más nuevo a lo más viejo. */
    val comfort: ExerciseComfort?, val notes: List<JournalEntryEntity>
) {
    val entry: JournalEntryEntity? get() = told.find { it.exerciseId == subject.exerciseId }
    val draft: FeelingDraft get() = draftOf(told, subject.exerciseId)
}

@HiltViewModel
class FeelingViewModel @Inject constructor(getReports: GetWorkoutReportsUseCase, journal: JournalDao, private val save: SaveFeelingUseCase) : ViewModel() {
    private val subject = MutableStateFlow<FeelingSubject?>(null)

    val uiState: StateFlow<FeelingUiState?> = combine(subject.filterNotNull(), getReports(), journal.getEntries()) { subject, reports, entries ->
        val own = subject.entryId?.let { id -> entries.find { it.id == id } }
        // Algo apuntado de un entreno se cambia con todo lo de ese entreno
        val session = own?.sessionId ?: subject.sessionId
        val exercise = own?.exerciseId?.takeIf { session == null } ?: subject.exerciseId
        val report = reports.find { it.id == session }
        val told = when { session != null -> entries.filter { it.sessionId == session }; else -> listOfNotNull(own) }
        FeelingUiState(
            FeelingSubject(session, exercise, own?.id), report, exercise?.let { id -> reports.firstNotNullOfOrNull { it.exercises.find { done -> done.exerciseId == id }?.name } },
            own?.let { LocalDate.ofEpochDay(it.day) } ?: report?.startTime?.toLocalDate() ?: LocalDate.now(), told,
            exercise?.let { id -> comfortOf(journalOf(reports, entries)).find { it.exercise.exerciseId == id } }, entries.filter { exercise != null && it.exerciseId == exercise }
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun show(subject: FeelingSubject) { this.subject.value = subject }

    fun save(draft: FeelingDraft) {
        viewModelScope.launch {
            val state = uiState.filterNotNull().first()
            save(draft, state.told, state.subject.sessionId, state.subject.exerciseId, state.day)
        }
    }
}
