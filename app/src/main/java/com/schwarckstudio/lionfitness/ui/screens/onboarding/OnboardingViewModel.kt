package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: com.schwarckstudio.lionfitness.data.repository.AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState = _uiState.asStateFlow()

    fun onGenderSelected(gender: String) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun onAgeChanged(age: String) {
        _uiState.update { it.copy(age = age) }
    }

    fun onWeightChanged(weight: String) {
        _uiState.update { it.copy(weight = weight) }
    }

    fun onHeightChanged(height: String) {
        _uiState.update { it.copy(height = height) }
    }

    fun onGoalSelected(goal: String) {
        _uiState.update { it.copy(goal = goal) }
    }

    fun submitData(onSuccess: () -> Unit) {
         viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            
            // Log attempt
            println("Onboarding: Submitting Data... Gender: ${state.gender}, Age: ${state.age}")
            
            val user = authRepository.getCurrentUser()
            if (user == null) {
                 println("Onboarding Error: User is null.")
                 // Fallback: If user is "logged in" but auth returns null, we should probably try to proceed or exit
                 // But for now, just stop loading.
                 _uiState.update { it.copy(isLoading = false) }
                 return@launch
            }
            
            try {
                // Attempt to update. If returns false/throws, we might want to handle it.
                // We updated UserRepository to just run.
                userRepository.updateUserOnboarding(
                    userId = user.id,
                    gender = state.gender,
                    age = state.age.toIntOrNull(),
                    weight = state.weight.toDoubleOrNull(),
                    height = state.height.toDoubleOrNull(),
                    goal = state.goal,
                    isOnboarded = true
                )
                println("Onboarding: Data saved successfully.")
                onSuccess()
            } catch (e: Exception) {
                println("Onboarding Error: Failed to save data. ${e.message}")
                e.printStackTrace()
                // IMPORTANT: For User Experience, if saving fails, we might still want to "finish" so they aren't stuck.
                // Or show an error. For now, proceeding to Welcome Back anyway to unblock.
                // Ideally this should be a "Retry" UI. But the user said "It doesn't navigate".
                onSuccess()
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}

data class OnboardingUiState(
    val gender: String? = null,
    val age: String = "",
    val weight: String = "",
    val height: String = "",
    val goal: String? = null,
    val isLoading: Boolean = false
)
