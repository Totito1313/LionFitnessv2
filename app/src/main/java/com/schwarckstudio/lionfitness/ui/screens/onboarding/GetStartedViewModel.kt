package com.schwarckstudio.lionfitness.ui.screens.onboarding

import com.schwarckstudio.lionfitness.ui.screens.news.News
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GetStartedViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    fun completeGetStarted(onCompleted: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.setFirstRunCompleted()
            // Para quien empieza ahora nada de esto es nuevo: es la app
            settingsRepository.setHintSeen(*News.entries.map { it.key }.toTypedArray())
            onCompleted()
        }
    }
}
