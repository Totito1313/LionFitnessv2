package com.schwarckstudio.lionfitness.ui.screens.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.Advice
import com.schwarckstudio.lionfitness.domain.logic.ExerciseComfort
import com.schwarckstudio.lionfitness.domain.logic.JournalItem
import com.schwarckstudio.lionfitness.domain.logic.JournalSummary
import com.schwarckstudio.lionfitness.domain.logic.comfortOf
import com.schwarckstudio.lionfitness.domain.logic.journalOf
import com.schwarckstudio.lionfitness.domain.logic.restAdvice
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SaveFeelingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class JournalUiState(
    val isLoading: Boolean = true,
    /** Mes a mes, del más reciente al más antiguo. */
    val months: List<Pair<YearMonth, List<JournalItem>>> = emptyList(),
    val comfort: List<ExerciseComfort> = emptyList(), val summary: JournalSummary? = null, val advice: List<Advice> = emptyList(),
    /** Los nombres de los ejercicios hechos alguna vez. */
    val names: Map<String, String> = emptyMap()
) {
    /** Solo lo que se contó. */
    val told: List<Pair<YearMonth, List<JournalItem>>> get() = months.map { (month, items) -> month to items.filter { it.entry != null || it.byExercise.isNotEmpty() || !it.report?.session?.note.isNullOrBlank() } }.filter { it.second.isNotEmpty() }
}

@HiltViewModel
class JournalViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase, journal: JournalDao, settings: SettingsRepository, private val saveFeeling: SaveFeelingUseCase
) : ViewModel() {
    val uiState: StateFlow<JournalUiState> = combine(getReports(), journal.getEntries(), settings.coachRules) { reports, entries, rules ->
        val today = LocalDate.now()
        val items = journalOf(reports, entries)
        JournalUiState(
            false, items.groupBy { YearMonth.from(it.day) }.toList(), comfortOf(items), JournalSummary.of(items, today).takeIf { it.told > 0 },
            if (rules.enabled && rules.rests) restAdvice(reports, entries, today, rules) else emptyList(),
            reports.flatMap { it.exercises }.mapNotNull { exercise -> exercise.name?.let { exercise.exerciseId to it } }.toMap()
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), JournalUiState())

    fun painIsGone() { viewModelScope.launch { saveFeeling.painIsGone() } }
}
