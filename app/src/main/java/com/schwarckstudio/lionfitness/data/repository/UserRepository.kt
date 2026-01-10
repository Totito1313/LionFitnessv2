package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.dao.UserDao
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.manager.SubscriptionManager
import com.schwarckstudio.lionfitness.data.model.UserTier
import com.schwarckstudio.lionfitness.data.remote.SupabaseSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val supabaseSource: SupabaseSource
) {

    /**
     * Offline-First Strategy:
     * 1. Return Local Data immediately (Flow).
     * 2. Trigger Network Refresh in background.
     * 3. Update Local Data (which updates the Flow).
     */
    fun getUserProfile(userId: String): Flow<UserEntity?> {
        return userDao.getUser(userId).onEach {
             // Side-effect: You might want to update the SubscriptionManager based on the local data
             it?.let { user ->
                 val tier = try { UserTier.valueOf(user.tier) } catch (e: Exception) { UserTier.FREE }
                 SubscriptionManager.setTier(tier)
             }
        }
    }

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
                        tier = remoteUser.tier
                    )
                )
            }
        } catch (e: Exception) {
            // Log error or handle offline case (silent fail is often okay for background sync)
            e.printStackTrace()
        }
    }
}
