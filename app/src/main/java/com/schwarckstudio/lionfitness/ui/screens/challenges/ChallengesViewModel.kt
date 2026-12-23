package com.schwarckstudio.lionfitness.ui.screens.challenges

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.badgesOf
import com.schwarckstudio.lionfitness.domain.logic.challengesOf
import com.schwarckstudio.lionfitness.domain.logic.pastChallenges
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ChallengesUiState(
    val isLoading: Boolean = true, val month: List<Challenge> = emptyList(), val badges: List<Badge> = emptyList(),
    /** Los meses ya terminados, del más reciente al más antiguo. */
    val past: List<Pair<YearMonth, List<Challenge>>> = emptyList()
)

@HiltViewModel
class ChallengesViewModel @Inject constructor(getReports: GetWorkoutReportsUseCase) : ViewModel() {
    val uiState: StateFlow<ChallengesUiState> = getReports().map { reports ->
        val today = LocalDate.now()
        ChallengesUiState(false, challengesOf(reports, YearMonth.from(today)), badgesOf(reports), pastChallenges(reports, today))
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChallengesUiState())
}
