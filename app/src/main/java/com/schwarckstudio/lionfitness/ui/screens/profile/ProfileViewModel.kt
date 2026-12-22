package com.schwarckstudio.lionfitness.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.ui.components.workouts.weekStreak
import com.schwarckstudio.lionfitness.ui.screens.onboarding.OnboardingUiState
import com.schwarckstudio.lionfitness.util.toLocalDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ProfileUiState(val profile: UserEntity? = null, val workouts: Int = 0, val hours: Double = 0.0, val streakWeeks: Int = 0)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(userRepository.profile, getReports()) { profile, reports ->
        ProfileUiState(
            profile = profile,
            workouts = reports.size,
            hours = reports.sumOf { it.seconds } / 3600.0,
            streakWeeks = weekStreak(reports.map { it.startTime.toLocalDate() }.toSet(), LocalDate.now())
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun save(name: String, fields: OnboardingUiState) {
        viewModelScope.launch {
            userRepository.updateProfile {
                copy(
                    displayName = name.trim().ifEmpty { null }, goal = fields.goal?.value, gender = fields.gender?.value,
                    age = fields.ageValue, height = fields.heightValue
                )
            }
        }
    }
}
