package com.schwarckstudio.lionfitness.data.repository

import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<UserInfo?>
    val sessionStatus: Flow<Boolean>
    val initialSessionStatus: Flow<io.github.jan.supabase.auth.status.SessionStatus>

    suspend fun signUp(email: String, password: String, fullName: String): Result<Unit>
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun signOut()
    suspend fun loginWithGoogle()
    suspend fun getCurrentUser(): UserInfo?
}
