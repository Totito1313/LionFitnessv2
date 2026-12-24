package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.domain.logic.YearRecap
import com.schwarckstudio.lionfitness.domain.logic.yearRecapOf
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class YearUiState(val isLoading: Boolean = true, val recap: YearRecap? = null)

@HiltViewModel(assistedFactory = YearViewModel.Factory::class)
class YearViewModel @AssistedInject constructor(@Assisted year: Int, getReports: GetWorkoutReportsUseCase) : ViewModel() {
    val uiState: StateFlow<YearUiState> = getReports().map { YearUiState(false, yearRecapOf(it, year, LocalDate.now())) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), YearUiState())

    @AssistedFactory
    interface Factory {
        fun create(year: Int): YearViewModel
    }
}
