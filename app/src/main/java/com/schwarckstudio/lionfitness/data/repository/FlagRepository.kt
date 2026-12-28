package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.domain.model.ReportReason
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.rpc
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Denunciar lo que no es una publicación de Comunidad. Solo sale lo denunciado y el motivo. Lanza [ServerException] si no llega. */
@Singleton
class FlagRepository @Inject constructor(private val postgrest: Postgrest) {
    /** Lo que contestó una IA. Se puede sin cuenta. [by]: cuál, y su modelo. */
    suspend fun answer(by: String, text: String, reason: ReportReason) = flag("ai_answer", reason, "[$by] $text".take(MOST))

    suspend fun gymPost(id: String, reason: ReportReason) = flag("gym_post", reason, id)

    private suspend fun flag(what: String, reason: ReportReason, about: String) {
        serverCall { postgrest.rpc("flag", buildJsonObject { put("what", what); put("why", reason.key); put("about", about) }) }
    }

    private companion object {
        /** Lo que admite el servidor. */
        const val MOST = 6000
    }
}
