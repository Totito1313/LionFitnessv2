package com.schwarckstudio.lionfitness.ui.screens.auth

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.exceptions.RestException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MIN_PASSWORD = 6

data class AuthState(
    val isSignUp: Boolean = false,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    /** Lo último que pasó: un error o, tras crear la cuenta, que hay que confirmar el correo. */
    @StringRes val message: Int? = null,
    val isError: Boolean = false
) {
    val canSubmit: Boolean
        get() = isEmail(email.trim()) && (if (isSignUp) name.isNotBlank() && password.length >= MIN_PASSWORD else password.isNotEmpty())
}

private fun isEmail(text: String): Boolean = Regex("\\S+@\\S+\\.\\S+").matches(text)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    /** También avisa al volver del navegador después de entrar con Google. */
    val isAuthenticated: Flow<Boolean> = repository.sessionStatus

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun edit(change: AuthState.() -> AuthState) = _state.update { it.change().copy(message = null) }

    fun submit() {
        val form = _state.value
        if (!form.canSubmit || form.isLoading) return
        attempt {
            if (!form.isSignUp) repository.signIn(form.email.trim(), form.password).getOrThrow()
            else {
                repository.signUp(form.email.trim(), form.password, form.name.trim()).getOrThrow()
                // Si el servidor pide confirmar el correo, la cuenta existe pero aún no hay sesión
                if (repository.getCurrentUser() == null) _state.update { it.copy(isSignUp = false, message = R.string.auth_confirm_email, isError = false) }
            }
            _state.update { it.copy(password = "") }
        }
    }

    /** Con el correo escrito basta. Se dice lo mismo tenga cuenta o no: así nadie averigua quién la tiene. */
    fun recover() {
        val email = _state.value.email.trim()
        if (!isEmail(email)) return _state.update { it.copy(message = R.string.auth_recover_needs_email, isError = true) }
        attempt {
            repository.sendRecovery(email)
            _state.update { it.copy(message = R.string.auth_recover_sent, isError = false) }
        }
    }

    fun signInWithGoogle() = attempt { repository.loginWithGoogle() }

    fun continueAsGuest(onDone: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.setGuest(true)
            onDone()
        }
    }

    private fun attempt(action: suspend () -> Unit) {
        _state.update { it.copy(isLoading = true, message = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(message = authErrorText(e), isError = true) }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}

/** Los errores del servidor vienen en inglés y con detalles técnicos. */
@StringRes
internal fun authErrorText(error: Throwable): Int {
    if (error !is RestException) return R.string.auth_error_network
    val text = "${error.error} ${error.message}".lowercase()
    return when {
        "invalid_credentials" in text || "invalid login" in text -> R.string.auth_error_credentials
        "already" in text || "user_already_exists" in text -> R.string.auth_error_exists
        "weak_password" in text -> R.string.auth_error_weak
        "not_confirmed" in text || "not confirmed" in text -> R.string.auth_confirm_email
        "rate_limit" in text || "rate limit" in text -> R.string.auth_error_rate
        else -> {
            // El código, para saber qué fue. Ni el correo ni nada de la persona
            Log.w("Auth", "Error sin traducir: ${error.error}, ${error.statusCode}")
            R.string.auth_error_generic
        }
    }
}
