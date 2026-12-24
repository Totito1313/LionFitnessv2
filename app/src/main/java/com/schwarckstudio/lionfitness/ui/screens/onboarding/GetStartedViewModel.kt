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

    /** Con [asGuest], se sigue sin cuenta. Con [isDone] deja de ser la primera vez: si se va a contestar las preguntas, lo será al acabarlas. */
    fun begin(asGuest: Boolean, isDone: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            if (asGuest) settingsRepository.setGuest(true)
            if (isDone) settingsRepository.setFirstRunCompleted()
            // Para quien empieza ahora nada de esto es nuevo: es la app
            settingsRepository.setHintSeen(*News.entries.map { it.key }.toTypedArray())
            onDone()
        }
    }
}
