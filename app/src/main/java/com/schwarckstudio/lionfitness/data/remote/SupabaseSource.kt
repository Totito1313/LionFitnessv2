package com.schwarckstudio.lionfitness.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

class SupabaseSource @Inject constructor(
    private val supabase: SupabaseClient
) {
    suspend fun getUserProfile(userId: String): UserProfileDto? {
        // Example: fetching from 'profiles' table
        // return supabase.from("profiles").select { filter { eq("id", userId) } }.decodeSingleOrNull<UserProfileDto>()
        
        // Simulating network call for now as we don't have the table schema on Supabase yet
        return UserProfileDto(
            id = userId,
            email = "user@example.com",
            displayName = "Lion User",
            photoUrl = null,
            tier = "PLUS" // Simulating a PLUS user from cloud
        )
    }
}

@kotlinx.serialization.Serializable
data class UserProfileDto(
    val id: String,
    val email: String,
    val displayName: String?,
    val photoUrl: String?,
    val tier: String
)
