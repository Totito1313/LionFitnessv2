package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RoutinesUiState(
    val isLoading: Boolean = true,
    val plans: Plans = Plans(),
    /** Si la app hace rutinas recomendadas. */
    val makesRoutines: Boolean = false
)

@HiltViewModel
class RoutinesViewModel @Inject constructor(getPlans: GetPlansUseCase, private val repository: RoutinesRepository, settings: SettingsRepository) : ViewModel() {

    val uiState: StateFlow<RoutinesUiState> = combine(getPlans(), settings.coachRules) { plans, rules -> RoutinesUiState(false, plans, rules.enabled && rules.routines) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RoutinesUiState())

    fun pause(programId: String) = launchOn { pauseProgram(programId) }
    fun resume(programId: String) = launchOn { resumeProgram(programId) }

    private fun launchOn(action: suspend RoutinesRepository.() -> Unit) {
        viewModelScope.launch { repository.action() }
    }
}
