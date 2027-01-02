package com.schwarckstudio.lionfitness.data.repository

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepositoryImpl @Inject constructor(
    private val auth: Auth
) : AuthRepository {

    override val currentUser: Flow<UserInfo?> = auth.sessionStatus.map { auth.knownUser() }.distinctUntilChanged()

    override val sessionStatus: Flow<Boolean> = auth.sessionStatus.map {
        it is SessionStatus.Authenticated
    }

    override val hasAccount: Flow<Boolean> = auth.sessionStatus.map { !it.isSignedOut }.distinctUntilChanged()

    override val initialSessionStatus: Flow<SessionStatus> = auth.sessionStatus

    override suspend fun signUp(email: String, password: String, fullName: String): Result<Unit> {
        return try {
            auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = buildJsonObject {
                    put("full_name", fullName)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private val recovering = MutableStateFlow(false)
    override val isRecovering: StateFlow<Boolean> = recovering.asStateFlow()

    private val rejected = MutableStateFlow(0)
    override val badLinks: StateFlow<Int> = rejected.asStateFlow()

    override fun rejectLink() {
        rejected.value++
    }

    override suspend fun sendRecovery(email: String) = auth.resetPasswordForEmail(email)

    override fun beginRecovery() {
        recovering.value = true
    }

    override fun endRecovery() {
        recovering.value = false
    }

    override suspend fun changePassword(password: String) {
        auth.updateUser { this.password = password }
        endRecovery()
    }

    override suspend fun signOut() {
        try {
            auth.signOut()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sin servidor la sesión se cierra igual en el teléfono
            auth.clearSession()
        }
    }

    override suspend fun getCurrentUser(): UserInfo? {
        return auth.knownUser()
    }

    override suspend fun loginWithGoogle() {
        auth.signInWith(Google)
    }
}
