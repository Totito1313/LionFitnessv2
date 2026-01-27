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

    private val _isDownloading = MutableStateFlow(false)
    private val _downloadProgress = MutableStateFlow(0f)
    private val _downloadCount = MutableStateFlow(0)
    private val _downloadTotal = MutableStateFlow(0)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.language,
        repository.unitSystem,
        repository.themeMode,
        repository.keepScreenOn,
        repository.notificationsEnabled,
        repository.soundEffects,
        repository.hapticFeedback,
        repository.titleFont,
        repository.bodyFont,
        combinedUserFlow,
        _isDownloading,
        _downloadProgress,
        _downloadCount,
        _downloadTotal
    ) { args ->
        val language = args[0] as String
        val unitSystem = args[1] as String
        val themeMode = args[2] as String
        val keepScreenOn = args[3] as Boolean
        val notificationsEnabled = args[4] as Boolean
        val soundEffects = args[5] as Boolean
        val hapticFeedback = args[6] as Boolean
        val titleFont = args[7] as String
        val bodyFont = args[8] as String
        val flowResult = args[9] as Pair<io.github.jan.supabase.auth.user.UserInfo?, com.schwarckstudio.lionfitness.data.local.entity.UserEntity?>
        val isDownloading = args[10] as Boolean
        val downloadProgress = args[11] as Float
        val downloadCount = args[12] as Int
        val downloadTotal = args[13] as Int
        
        val authUser = flowResult.first
        val localUser = flowResult.second

        val userTier = try {
            val tierStr = localUser?.tier ?: "FREE"
            if (tierStr == "PLUS") UserTier.PRO else UserTier.valueOf(tierStr)
        } catch (e: Exception) {
            UserTier.FREE
        }
        
        val displayName = localUser?.displayName 
            ?: authUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
            ?: "Usuario"
            
        val photoUrl = localUser?.photoUrl 
            ?: authUser?.userMetadata?.get("avatar_url")?.toString()?.replace("\"", "")
        
        SettingsUiState(
            language = language,
            unitSystem = UnitSystem.from(unitSystem),
            themeMode = ThemeMode.from(themeMode),
            keepScreenOn = keepScreenOn,
            notificationsEnabled = notificationsEnabled,
            soundEffects = soundEffects,
            hapticFeedback = hapticFeedback,
            titleFont = titleFont,
            bodyFont = bodyFont,
            userName = displayName,
            userEmail = localUser?.email ?: authUser?.email ?: "",
            userTier = userTier,
            userProfileUrl = photoUrl,
            isDownloading = isDownloading,
            downloadProgress = downloadProgress,
            downloadCount = downloadCount,
            downloadTotal = downloadTotal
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
            _isDownloading.value = true
            _downloadProgress.value = 0f
            
            val languageCode = uiState.value.language
            exerciseRepository.downloadMissingGifs(languageCode) { progress, current, total ->
                _downloadProgress.value = progress
                _downloadCount.value = current
                _downloadTotal.value = total
            }
            
            _isDownloading.value = false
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
    val userProfileUrl: String? = null,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadCount: Int = 0,
    val downloadTotal: Int = 0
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
