package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            val session = authRepository.getCurrentUser()
            if (session != null) {
                // Try to get detailed profile if available
                val profile = userRepository.getUserProfile(session.id).firstOrNull()
                
                // Use profile data if available, otherwise fallback to session metadata (Supabase UserInfo)
                val displayName = profile?.displayName 
                    ?: session.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
                    ?: "Usuario"
                
                // Extract first name
                val firstName = displayName.split(" ").firstOrNull() ?: displayName

                val photoUrl = profile?.photoUrl 
                    ?: session.userMetadata?.get("avatar_url")?.toString()?.replace("\"", "")

                _uiState.value = WelcomeUiState(
                    userName = firstName,
                    photoUrl = photoUrl
                )
            }
        }
    }
}

data class WelcomeUiState(
    val userName: String = "Usuario",
    val photoUrl: String? = null
)
