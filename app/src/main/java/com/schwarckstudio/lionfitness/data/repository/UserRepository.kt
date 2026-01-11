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
                        tier = remoteUser.tier,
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

    suspend fun updateUserOnboarding(
        userId: String,
        gender: String?,
        age: Int?,
        weight: Double?,
        height: Double?,
        goal: String?,
        isOnboarded: Boolean
    ) {
        var currentUser = userDao.getUserSync(userId)
        
        // If user not found locally, try to refresh from remote first
        if (currentUser == null) {
            refreshUserProfile(userId)
            currentUser = userDao.getUserSync(userId)
        }
        
        // If still null, we iterate on a basic user entity if possible, or just fail cleanly (but allow proceed in logic)
        if (currentUser == null) {
            println("UserRepository Warning: User $userId not found locally even after refresh.")
            return 
        }

        val updatedUser = currentUser.copy(
            gender = gender,
            age = age,
            weight = weight,
            height = height,
            goal = goal,
            isOnboarded = isOnboarded
        )
        // 1. Update Local (Offline-first)
        userDao.insertUser(updatedUser)
        
        // 2. Sync to Remote (Supabase)
        try {
            supabaseSource.updateUserProfile(
                com.schwarckstudio.lionfitness.data.remote.UserProfileDto(
                    id = updatedUser.id,
                    email = updatedUser.email,
                    displayName = updatedUser.displayName,
                    photoUrl = updatedUser.photoUrl,
                    tier = updatedUser.tier,
                    isOnboarded = updatedUser.isOnboarded,
                    gender = updatedUser.gender,
                    age = updatedUser.age,
                    weight = updatedUser.weight,
                    height = updatedUser.height,
                    goal = updatedUser.goal
                )
            )
        } catch (e: Exception) {
            println("UserRepository Error: Failed to sync onboarding data to Supabase. ${e.message}")
            e.printStackTrace()
            // In a real offline-first app, we would mark this record as "dirty" / "needs_sync"
        }
    }
}
