package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthRouterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    fun determineDestination(
        onOnboarding: () -> Unit,
        onWelcome: (Boolean) -> Unit,
        onLogin: () -> Unit
    ) {
        viewModelScope.launch {
            // Get Auth User ID including session check
            val session = authRepository.getCurrentUser()
            if (session == null) {
                // If no session found, we must go back to login
                onLogin()
                return@launch
            }
            
            // Sync Profile (Network -> Local)
            userRepository.refreshUserProfile(session.id)
            
            // Get Local Profile
            val user = userRepository.getUserProfile(session.id).firstOrNull()
            
            if (user != null && user.isOnboarded) {
                // Returning user
                onWelcome(false) // isFirstTime = false
            } else {
                // New user or incomplete onboarding
                onOnboarding()
            }
        }
    }
}
