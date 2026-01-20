package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.dto.remote.SharedContentDto
import com.schwarckstudio.lionfitness.data.model.Resource
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.auth.Auth
import javax.inject.Inject

class SharedContentRepositoryImpl @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth
) : SharedContentRepository {

    override suspend fun uploadContent(content: SharedContentDto): Resource<String> {
        return try {
            val user = auth.currentUserOrNull()
            if (user == null) return Resource.Error("User not logged in")

            val contentWithUser = content.copy(exporterId = user.id)
            
            // Supabase returns the inserted row
            val result = postgrest.from("shared_content").insert(contentWithUser) {
                select()
            }.decodeSingle<SharedContentDto>()

            if (result.id != null) {
                Resource.Success(result.id)
            } else {
                Resource.Error("Failed to retrieve ID after upload")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown upload error")
        }
    }

    override suspend fun fetchContent(id: String): Resource<SharedContentDto> {
        return try {
            val result = postgrest.from("shared_content")
                .select {
                    filter {
                        eq("id", id)
                    }
                }.decodeSingleOrNull<SharedContentDto>()

            if (result != null) {
                Resource.Success(result)
            } else {
                Resource.Error("Content not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown delete error")
        }
    }
}
