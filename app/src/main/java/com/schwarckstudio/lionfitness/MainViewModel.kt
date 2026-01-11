package com.schwarckstudio.lionfitness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: com.schwarckstudio.lionfitness.data.repository.AuthRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()
    
    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination = _startDestination.asStateFlow()

    val themeMode = settingsRepository.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "system"
        )

    init {
        viewModelScope.launch {
            // Wait for splash delay
            delay(2000) 
            
            // Check First Run
            val isFirstRun = settingsRepository.isFirstRun.first()
            
            if (isFirstRun) {
                _startDestination.value = "get_started" // Screen.GetStarted.route
            } else {
                // Check for active session
                val session = authRepository.getCurrentUser()
                _startDestination.value = if (session != null) {
                    "home" // Screen.Home.route
                } else {
                    "login" // Screen.Login.route
                }
            }

            _isLoading.value = false
        }
    }
}
