package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NewPasswordState(val isOpen: Boolean = false, val isSaving: Boolean = false, @StringRes val error: Int? = null)

@HiltViewModel
class NewPasswordViewModel @Inject constructor(private val auth: AuthRepository) : ViewModel() {
    private val saving = MutableStateFlow(false)
    private val error = MutableStateFlow<Int?>(null)
    val state: StateFlow<NewPasswordState> = combine(auth.isRecovering, saving, error, ::NewPasswordState).stateIn(viewModelScope, SharingStarted.Eagerly, NewPasswordState())

    val badLinks: StateFlow<Int> = auth.badLinks

    fun close() {
        error.value = null
        auth.endRecovery()
    }

    fun save(password: String) {
        if (saving.value || password.length < MIN_PASSWORD) return
        saving.value = true
        error.value = null
        viewModelScope.launch {
            try {
                auth.changePassword(password)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = authErrorText(e)
            } finally {
                saving.value = false
            }
        }
    }
}
