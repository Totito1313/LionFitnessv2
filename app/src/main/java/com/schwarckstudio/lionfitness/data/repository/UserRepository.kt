package com.schwarckstudio.lionfitness.data.repository

import android.util.Log
import com.schwarckstudio.lionfitness.data.local.dao.UserDao
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.remote.SupabaseSource
import com.schwarckstudio.lionfitness.data.remote.UserProfileDto
import io.github.jan.supabase.auth.user.UserInfo
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val supabaseSource: SupabaseSource,
    private val authRepository: AuthRepository,
    private val avatar: AvatarStore
) {

    suspend fun refreshUserProfile(userId: String) {
        try {
            val remoteUser = supabaseSource.getUserProfile(userId)
            if (remoteUser != null) {
                userDao.insertUser(
                    UserEntity(
                        id = remoteUser.id,
                        email = remoteUser.email,
                        displayName = remoteUser.displayName,
                        photoUrl = remoteUser.photoUrl,
                        isOnboarded = remoteUser.isOnboarded,
                        gender = remoteUser.gender,
                        age = remoteUser.age,
                        weight = remoteUser.weight,
                        height = remoteUser.height,
                        goal = remoteUser.goal
                    )
                )
            }
        } catch (e: Exception) {
            // Log error or handle offline case (silent fail is often okay for background sync)
            e.printStackTrace()
        }
    }

    /** Quien usa la app: su perfil guardado o, si aún no hay, lo que se sepa de su cuenta. Sin cuenta también hay perfil, solo en el teléfono. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val profile: Flow<UserEntity> = authRepository.currentUser.flatMapLatest { account ->
        userDao.getUser(account?.id ?: GUEST_ID).map { it ?: blankProfile(account) }
    }.combine(avatar.uri) { profile, own -> if (own == null) profile else profile.copy(photoUrl = own) }

    /** Guarda en el teléfono y, si hay cuenta, también en el servidor. */
    suspend fun updateProfile(change: UserEntity.() -> UserEntity) {
        val account = authRepository.getCurrentUser()
        val id = account?.id ?: GUEST_ID
        if (account != null && userDao.getUserSync(id) == null) refreshUserProfile(id)
        val updated = (userDao.getUserSync(id) ?: blankProfile(account)).change()
        userDao.insertUser(updated)
        if (account == null) return
        try {
            supabaseSource.updateUserProfile(
                UserProfileDto(
                    id = updated.id, email = updated.email, displayName = updated.displayName, photoUrl = updated.photoUrl,
                    isOnboarded = updated.isOnboarded, gender = updated.gender, age = updated.age, weight = updated.weight, height = updated.height, goal = updated.goal
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sin conexión se queda en el teléfono; con la nube activa, sube con lo demás
            Log.w("UserRepository", "El perfil no se pudo subir", e)
        }
    }

    /**
     * Quien probó la app sin cuenta y luego crea una conserva lo que ya había contado de sí. Si el
     * perfil de la cuenta no se pudo leer no se toca nada: podría tener uno y se lo pisaríamos.
     */
    suspend fun adoptGuestProfile(accountId: String) {
        val own = userDao.getUserSync(accountId)
        if (own == null || own.isOnboarded) return
        val guest = userDao.getUserSync(GUEST_ID)?.takeIf { it.isOnboarded } ?: return
        updateProfile {
            copy(
                displayName = displayName ?: guest.displayName, photoUrl = photoUrl ?: guest.photoUrl, isOnboarded = true,
                gender = guest.gender, age = guest.age, weight = guest.weight, height = guest.height, goal = guest.goal
            )
        }
    }

    /** Al quedarse sin cuenta, lo contado de sí sigue en el teléfono. */
    suspend fun keepAsGuest(accountId: String) {
        val own = userDao.getUserSync(accountId)?.takeIf { it.isOnboarded } ?: return
        userDao.insertUser(own.copy(id = GUEST_ID, email = ""))
    }

    private fun blankProfile(account: UserInfo?): UserEntity {
        fun metadata(key: String) = (account?.userMetadata?.get(key) as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
        return UserEntity(account?.id ?: GUEST_ID, account?.email.orEmpty(), metadata("full_name"), metadata("avatar_url"))
    }

    companion object {
        /** El perfil de quien no tiene cuenta. */
        const val GUEST_ID = "guest"
    }
}
