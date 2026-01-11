package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    var state by mutableStateOf(AuthState())
        private set

    // Expose authentication status directly for UI to observe (especially after returning from browser)
    // Expose authentication status directly for UI to observe (especially after returning from browser)
    val isAuthenticated = repository.sessionStatus
        .onEach { android.util.Log.d("DEBUG_AUTH", "AuthViewModel sessionStatus update: $it") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )
    
    private val _authEventChannel = Channel<AuthEvent>(Channel.BUFFERED)
    val authEvent = _authEventChannel.receiveAsFlow()

    fun onEvent(event: AuthFormEvent) {
        when (event) {
            is AuthFormEvent.EmailChanged -> {
                state = state.copy(email = event.email)
            }
            is AuthFormEvent.PasswordChanged -> {
                state = state.copy(password = event.password)
            }
            is AuthFormEvent.FullNameChanged -> {
                state = state.copy(fullName = event.fullName)
            }
            is AuthFormEvent.PasswordVisibilityChanged -> {
                state = state.copy(isPasswordVisible = event.isVisible)
            }
             is AuthFormEvent.ConfirmPasswordChanged -> {
                state = state.copy(confirmPassword = event.confirmPassword)
            }
            is AuthFormEvent.Login -> {
                login()
            }
            is AuthFormEvent.SignUp -> {
                signUp()
            }
            is AuthFormEvent.ToggleAuthMode -> {
                state = state.copy(authMode = event.mode)
            }
            is AuthFormEvent.GoogleLogin -> {
                loginWithGoogle()
            }
        }
    }

    private fun loginWithGoogle() {
        viewModelScope.launch {
            try {
                // Initialize Google Login flow
                repository.loginWithGoogle()
            } catch (e: Exception) {
                _authEventChannel.send(AuthEvent.AuthError(e.message ?: "Google Sign In Failed"))
            }
        }
    }

    fun checkAuthStatus() {
        viewModelScope.launch {
            // Race condition fix: Supabase parsing happens on the main thread but session update is async.
            // We poll for a few seconds to catch the update.
            val maxRetries = 10
            var retryCount = 0
            while (retryCount < maxRetries) {
                if (repository.getCurrentUser() != null) {
                    android.util.Log.d("DEBUG_AUTH", "checkAuthStatus: User found on attempt ${retryCount + 1}, emitting AuthSuccess")
                    _authEventChannel.send(AuthEvent.AuthSuccess)
                    return@launch
                }
                android.util.Log.d("DEBUG_AUTH", "checkAuthStatus: No user found, retrying... (${retryCount + 1}/$maxRetries)")
                kotlinx.coroutines.delay(500) // Wait 500ms before next check (total 5s wait)
                retryCount++
            }
            android.util.Log.d("DEBUG_AUTH", "checkAuthStatus: Timed out waiting for user session.")
        }
    }

    init {
        viewModelScope.launch {
            repository.sessionStatus.collect { isAuthenticated ->
                if (isAuthenticated) {
                    _authEventChannel.send(AuthEvent.AuthSuccess)
                }
            }
        }
    }

    private fun login() {
        viewModelScope.launch {
            state = state.copy(isLoading = true)
            val result = repository.signIn(state.email, state.password)
            state = state.copy(isLoading = false)
            result.onSuccess {
                _authEventChannel.send(AuthEvent.AuthSuccess)
            }.onFailure {
                _authEventChannel.send(AuthEvent.AuthError(it.message ?: "Login failed"))
            }
        }
    }

    private fun signUp() {
        if (state.password != state.confirmPassword) {
            viewModelScope.launch {
                _authEventChannel.send(AuthEvent.AuthError("Las contraseñas no coinciden"))
            }
            return
        }

        viewModelScope.launch {
            state = state.copy(isLoading = true)
            val result = repository.signUp(state.email, state.password, state.fullName)
            state = state.copy(isLoading = false)
            result.onSuccess {
                _authEventChannel.send(AuthEvent.AuthSuccess)
            }.onFailure {
                 _authEventChannel.send(AuthEvent.AuthError(it.message ?: "Sign up failed"))
            }
        }
    }
}

data class AuthState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val fullName: String = "",
    val isLoading: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val authMode: AuthMode = AuthMode.LOGIN
)

enum class AuthMode {
    LOGIN, SIGN_UP
}

sealed class AuthFormEvent {
    data class EmailChanged(val email: String) : AuthFormEvent()
    data class PasswordChanged(val password: String) : AuthFormEvent()
    data class ConfirmPasswordChanged(val confirmPassword: String) : AuthFormEvent()
    data class FullNameChanged(val fullName: String) : AuthFormEvent()
    data class PasswordVisibilityChanged(val isVisible: Boolean) : AuthFormEvent()
    object Login : AuthFormEvent()
    object SignUp : AuthFormEvent()
    data class ToggleAuthMode(val mode: AuthMode) : AuthFormEvent()
    data object GoogleLogin : AuthFormEvent()
}

sealed class AuthEvent {
    object AuthSuccess : AuthEvent()
    data class AuthError(val message: String) : AuthEvent()
}
