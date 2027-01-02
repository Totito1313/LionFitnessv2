package com.schwarckstudio.lionfitness.data.repository

import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    /** La cuenta de este teléfono. Sigue siendo la misma sin internet, aunque su sesión haya caducado. */
    val currentUser: Flow<UserInfo?>
    /** Si hay una sesión al día con la que hablar con el servidor. */
    val sessionStatus: Flow<Boolean>
    /** Si hay una cuenta, se pueda hablar ahora con el servidor o no. */
    val hasAccount: Flow<Boolean>
    val initialSessionStatus: Flow<io.github.jan.supabase.auth.status.SessionStatus>

    suspend fun signUp(email: String, password: String, fullName: String): Result<Unit>
    suspend fun signIn(email: String, password: String): Result<Unit>
    /** Se volvió de un enlace para cambiar la contraseña: ya hay sesión y falta poner la nueva. */
    val isRecovering: StateFlow<Boolean>

    /** Manda el correo con el enlace. El servidor no dice si ese correo tiene cuenta. */
    suspend fun sendRecovery(email: String)
    /** Cuántas veces se ha vuelto de un enlace que ya no valía. */
    val badLinks: StateFlow<Int>
    fun beginRecovery()
    fun rejectLink()
    fun endRecovery()
    suspend fun changePassword(password: String)

    suspend fun signOut()
    suspend fun loginWithGoogle()
    suspend fun getCurrentUser(): UserInfo?
}
