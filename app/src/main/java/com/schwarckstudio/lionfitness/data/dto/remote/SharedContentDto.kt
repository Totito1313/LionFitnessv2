package com.schwarckstudio.lionfitness.data.dto.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class SharedContentDto(
    val id: String? = null, // Null for insert
    @SerialName("created_at")
    val createdAt: String? = null,
    val type: String,
    @SerialName("content_json")
    val contentJson: JsonElement, // Keep as JsonElement to flexible storage
    @SerialName("exporter_id")
    val exporterId: String,
    val title: String?,
    val description: String?,
    val difficulty: String?,
    @SerialName("item_count")
    val itemCount: Int?
)

@Serializable
data class SharedContentWithProfileDto(
    val id: String,
    @SerialName("created_at")
    val createdAt: String,
    val type: String,
    @SerialName("content_json")
    val contentJson: JsonElement,
    @SerialName("exporter_id")
    val exporterId: String,
    val title: String?,
    val description: String?,
    val difficulty: String?,
    @SerialName("item_count")
    val itemCount: Int?,
    // We will join with profile/auth data manually or via view if needed.
    // For now, simpler to fetch content and then fetch profile if needed, 
    // or just assume we might want to store minimal profile snapshot?
    // The plan said "fetchContent returns SharedContentDto + Exporter Profile info".
    // I'll stick to basic DTO first.
)
