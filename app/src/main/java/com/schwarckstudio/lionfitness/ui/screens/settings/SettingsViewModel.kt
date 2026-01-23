package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.data.model.UserTier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val exerciseRepository: com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val combinedUserFlow = authRepository.currentUser.flatMapLatest { authUser ->
        if (authUser != null) {
            userRepository.getUserProfile(authUser.id).map { localUser ->
                authUser to localUser
            }
        } else {
            flowOf(null to null)
        }
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.language,
        repository.unitSystem,
        repository.themeMode
    ) { language, unitSystem, themeMode ->
        Triple(language, unitSystem, themeMode)
    }.combine(
        combine(
            repository.keepScreenOn,
            repository.notificationsEnabled,
            repository.soundEffects
        ) { keep, notif, sound -> Triple(keep, notif, sound) }
    ) { (language, unitSystem, themeMode), (keepScreenOn, notificationsEnabled, soundEffects) ->
        SettingsData(
            language,
            UnitSystem.from(unitSystem),
            ThemeMode.from(themeMode),
            keepScreenOn,
            notificationsEnabled,
            soundEffects
        )
    }.combine(repository.hapticFeedback) { data, hapticFeedback ->
        data to hapticFeedback
    }.combine(repository.titleFont) { (data, hapticFeedback), titleFont ->
        Triple(data, hapticFeedback, titleFont)
    }.combine(repository.bodyFont) { (data, hapticFeedback, titleFont), bodyFont ->
        SettingsIntermediateState(data, hapticFeedback, titleFont, bodyFont)
    }.combine(combinedUserFlow) { intermediate, (authUser, localUser) ->
        val userTier = try {
            val tierStr = localUser?.tier ?: "FREE"
            // Handle legacy "PLUS" if necessary, otherwise straight map
            if (tierStr == "PLUS") UserTier.PRO else UserTier.valueOf(tierStr)
        } catch (e: Exception) {
            UserTier.FREE
        }
        
        // Fallback logic similar to WelcomeViewModel
        val displayName = localUser?.displayName 
            ?: authUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
            ?: "Usuario"
            
        val photoUrl = localUser?.photoUrl 
            ?: authUser?.userMetadata?.get("avatar_url")?.toString()?.replace("\"", "")
        
        SettingsUiState(
            language = intermediate.data.language,
            unitSystem = intermediate.data.unitSystem,
            themeMode = intermediate.data.themeMode,
            keepScreenOn = intermediate.data.keepScreenOn,
            notificationsEnabled = intermediate.data.notificationsEnabled,
            soundEffects = intermediate.data.soundEffects,
            hapticFeedback = intermediate.hapticFeedback,
            titleFont = intermediate.titleFont,
            bodyFont = intermediate.bodyFont,
            userName = displayName,
            userEmail = localUser?.email ?: authUser?.email ?: "",
            userTier = userTier,
            userProfileUrl = photoUrl
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onComplete()
        }
    }

    fun updateLanguage(language: String) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun updateUnitSystem(unitSystem: UnitSystem) {
        viewModelScope.launch { repository.setUnitSystem(unitSystem.value) }
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(themeMode.value) }
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { repository.setKeepScreenOn(enabled) }
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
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

    fun downloadGifs(onComplete: () -> Unit) {
        viewModelScope.launch {
            // Trigger download for current language (assuming "es" or get from state)
            val language = uiState.value.language
            exerciseRepository.downloadMissingGifs(language)
            withContext(kotlinx.coroutines.Dispatchers.Main) {
                onComplete()
            }
        }
    }
}

data class SettingsData(
    val language: String,
    val unitSystem: UnitSystem,
    val themeMode: ThemeMode,
    val keepScreenOn: Boolean,
    val notificationsEnabled: Boolean,
    val soundEffects: Boolean
)

data class SettingsIntermediateState(
    val data: SettingsData,
    val hapticFeedback: Boolean,
    val titleFont: String,
    val bodyFont: String
)

data class SettingsUiState(
    val language: String = "fr",
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val keepScreenOn: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val soundEffects: Boolean = true,
    val hapticFeedback: Boolean = true,
    val titleFont: String = "Anton",
    val bodyFont: String = "Open Sans",
    val userName: String = "",
    val userEmail: String = "",
    val userTier: UserTier = UserTier.FREE,
    val userProfileUrl: String? = null
)

enum class UnitSystem(val value: String) {
    METRIC("metric"),
    IMPERIAL("imperial");

    companion object {
        fun from(value: String): UnitSystem {
            return entries.find { it.value == value } ?: METRIC
        }
    }
}

enum class ThemeMode(val value: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun from(value: String): ThemeMode {
            return entries.find { it.value == value } ?: SYSTEM
        }
    }
}
