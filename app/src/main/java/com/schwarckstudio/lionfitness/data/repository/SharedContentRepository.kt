package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.dto.remote.SharedContentDto
import com.schwarckstudio.lionfitness.data.model.Resource

interface SharedContentRepository {
    suspend fun uploadContent(content: SharedContentDto): Resource<String> // Returns UUID
    suspend fun fetchContent(id: String): Resource<SharedContentDto>
}
