package com.schwarckstudio.lionfitness.data.repository

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepositoryImpl @Inject constructor(
    private val auth: Auth
) : AuthRepository {

    override val currentUser: Flow<UserInfo?> = auth.sessionStatus.map {
        auth.currentUserOrNull()
    }

    override val sessionStatus: Flow<Boolean> = auth.sessionStatus.map {
        it is SessionStatus.Authenticated
    }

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
        return auth.currentUserOrNull()
    }

    override suspend fun loginWithGoogle() {
        auth.signInWith(Google)
    }
}
