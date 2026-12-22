package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthRouterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    /** Después de entrar: completar el perfil la primera vez, o directo a la bienvenida. */
    fun determineDestination(onOnboarding: () -> Unit, onWelcome: () -> Unit, onLogin: () -> Unit) {
        viewModelScope.launch {
            val account = authRepository.getCurrentUser()
            when {
                account != null -> {
                    settingsRepository.setGuest(false)
                    userRepository.refreshUserProfile(account.id)
                    userRepository.adoptGuestProfile(account.id)
                }
                !settingsRepository.isGuest.first() -> return@launch onLogin()
            }
            if (userRepository.profile.first().isOnboarded) onWelcome() else onOnboarding()
        }
    }
}
