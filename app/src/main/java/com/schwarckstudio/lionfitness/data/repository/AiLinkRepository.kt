package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.BuildConfig
import io.github.jan.supabase.postgrest.Postgrest
import java.time.OffsetDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** El enlace que hay: desde cuándo y la última vez que lo usó una IA. El enlace mismo no se guarda en ningún sitio. */
@Serializable
data class AiLink(val since: String, val used: String? = null) {
    val madeAt get() = OffsetDateTime.parse(since).toInstant()
    val usedAt get() = used?.let { OffsetDateTime.parse(it).toInstant() }
}

/** Un enlace con el que otra IA lee los entrenos guardados en la nube, y nada más. Hay uno por persona: crear otro retira el anterior. Lanza [ServerException] si no se llega al servidor. */
@Singleton
class AiLinkRepository @Inject constructor(private val postgrest: Postgrest) {
    suspend fun current(): AiLink? = serverCall { postgrest.rpc("ai_key_state").data }.takeIf { it.isNotBlank() && it != "null" }?.let { json.decodeFromString<AiLink>(it) }

    /** Lleva la hora de la persona, para que un entreno de noche no salga al día siguiente. */
    suspend fun create(): String = serverCall { postgrest.rpc("new_ai_key").decodeAs<String>() }.let { "${BuildConfig.SUPABASE_URL}/functions/v1/mcp/$it?tz=${ZoneId.systemDefault().id}" }

    suspend fun drop() {
        serverCall { postgrest.rpc("drop_ai_key") }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
