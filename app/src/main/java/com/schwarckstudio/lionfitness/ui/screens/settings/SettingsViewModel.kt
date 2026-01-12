package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val authRepository: com.schwarckstudio.lionfitness.data.repository.AuthRepository
) : ViewModel() {

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onComplete()
        }
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.language,
        repository.unitSystem,
        repository.themeMode,
        repository.keepScreenOn,
        repository.soundEffects
    ) { language, unitSystem, themeMode, keepScreenOn, soundEffects ->
        SettingsData(language, unitSystem, themeMode, keepScreenOn, soundEffects)
    }.combine(repository.hapticFeedback) { data, hapticFeedback ->
        data to hapticFeedback
    }.combine(repository.titleFont) { (data, hapticFeedback), titleFont ->
        Triple(data, hapticFeedback, titleFont)
    }.combine(repository.bodyFont) { (data, hapticFeedback, titleFont), bodyFont ->
        SettingsUiState(
            language = data.language,
            unitSystem = data.unitSystem,
            themeMode = data.themeMode,
            keepScreenOn = data.keepScreenOn,
            soundEffects = data.soundEffects,
            hapticFeedback = hapticFeedback,
            titleFont = titleFont,
            bodyFont = bodyFont
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    private data class SettingsData(
        val language: String,
        val unitSystem: String,
        val themeMode: String,
        val keepScreenOn: Boolean,
        val soundEffects: Boolean
    )

    fun updateLanguage(language: String) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun updateUnitSystem(unitSystem: String) {
        viewModelScope.launch { repository.setUnitSystem(unitSystem) }
    }

    fun updateThemeMode(themeMode: String) {
        viewModelScope.launch { repository.setThemeMode(themeMode) }
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { repository.setKeepScreenOn(enabled) }
    }

    fun updateSoundEffects(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEffects(enabled) }
    }

    fun updateHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticFeedback(enabled) }
    }

    fun updateTitleFont(fontName: String) {
        viewModelScope.launch {
            repository.setTitleFont(fontName)
        }
    }

    fun updateBodyFont(fontName: String) {
        viewModelScope.launch {
            repository.setBodyFont(fontName)
        }
    }
}

data class SettingsUiState(
    val language: String = "es",
    val unitSystem: String = "metric",
    val themeMode: String = "system",
    val keepScreenOn: Boolean = false,
    val soundEffects: Boolean = true,
    val hapticFeedback: Boolean = true,
    val titleFont: String = "Anton",
    val bodyFont: String = "One UI Sans"
)
