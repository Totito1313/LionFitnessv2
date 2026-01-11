package com.schwarckstudio.lionfitness.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

class SupabaseSource @Inject constructor(
    private val supabase: SupabaseClient
) {
    suspend fun getUserProfile(userId: String): UserProfileDto? {
        return try {
            supabase.postgrest["profiles"]
                .select { 
                    filter { eq("id", userId) } 
                }
                .decodeSingleOrNull<UserProfileDto>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun updateUserProfile(dto: UserProfileDto) {
        supabase.postgrest["profiles"]
            .upsert(dto) {
                // Upsert based on ID
                onConflict = "id"
            }
    }
}

@kotlinx.serialization.Serializable
data class UserProfileDto(
    val id: String,
    val email: String,
    @kotlinx.serialization.SerialName("full_name") val displayName: String?,
    @kotlinx.serialization.SerialName("avatar_url") val photoUrl: String?,
    val tier: String = "FREE",
    @kotlinx.serialization.SerialName("is_onboarded") val isOnboarded: Boolean = false,
    val gender: String? = null,
    val age: Int? = null,
    val weight: Double? = null,
    val height: Double? = null,
    val goal: String? = null
)
