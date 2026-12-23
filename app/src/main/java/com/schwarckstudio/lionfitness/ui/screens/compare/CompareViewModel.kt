package com.schwarckstudio.lionfitness.ui.screens.compare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.domain.logic.ExerciseNumbers
import com.schwarckstudio.lionfitness.domain.logic.bestPair
import com.schwarckstudio.lionfitness.domain.logic.numbersOf
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class CompareUiState(
    val isLoading: Boolean = true, val first: ExerciseNumbers? = null, val second: ExerciseNumbers? = null,
    /** Los que se han hecho alguna vez, del más hecho al menos, con cuántas veces. */
    val options: List<Pair<ExerciseReport, Int>> = emptyList()
)

@HiltViewModel
class CompareViewModel @Inject constructor(getReports: GetWorkoutReportsUseCase, journal: JournalDao) : ViewModel() {
    private val chosen = MutableStateFlow<Pair<String?, String?>?>(null)

    val uiState: StateFlow<CompareUiState> = combine(getReports(), journal.getEntries(), chosen) { reports, entries, chosen ->
        val options = reports.flatMap { it.exercises }.filter { it.workingSets.isNotEmpty() }.groupBy { it.exerciseId }.values.map { it.first() to it.size }.sortedByDescending { it.second }
        // Sin elegir, los dos que más sentido tiene comparar; con uno solo, el que más se le parece
        val pair = bestPair(reports)
        val first = chosen?.first ?: pair?.first?.exerciseId
        val second = chosen?.second ?: if (chosen?.first == null) pair?.second?.exerciseId else alike(chosen.first!!, options)
        CompareUiState(false, first?.let { numbersOf(it, reports, entries) }, second?.let { numbersOf(it, reports, entries) }, options)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CompareUiState())

    /** Los de la entrada; lo que se elija después manda. */
    fun start(first: String?, second: String?) { if (chosen.value == null) chosen.value = first to second }

    fun choose(first: String?, second: String?) { chosen.value = first to second }

    private fun alike(id: String, options: List<Pair<ExerciseReport, Int>>): String? {
        val own = options.find { it.first.exerciseId == id }?.first ?: return null
        return options.map { it.first }.filter { it.exerciseId != id }.map { other -> other to own.work.muscles.entries.sumOf { (muscle, share) -> minOf(share, other.work.muscles[muscle] ?: 0f).toDouble() } }
            .filter { it.second > 0 }.maxByOrNull { it.second }?.first?.exerciseId
    }
}
