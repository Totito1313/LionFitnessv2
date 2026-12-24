package com.schwarckstudio.lionfitness.data.sync

import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.rpc
import javax.inject.Inject
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.put

/** La nube de verdad: dos llamadas, subir y bajar. Las reglas están en el servidor, en `supabase/migrations`. */
class SupabaseCloud @Inject constructor(private val postgrest: Postgrest) : CloudStore {

    override suspend fun pull(after: Long): CloudPage =
        postgrest.rpc("pull_items", buildJsonObject { put("after", after) }).decodeAs<Page>().let { CloudPage(it.docs, it.until, it.more) }

    override suspend fun push(docs: List<SyncDoc>): CloudReceipt =
        postgrest.rpc("push_items", buildJsonObject { put("docs", json.encodeToJsonElement(docs)) }).decodeAs<Receipt>().let { CloudReceipt(it.before, it.until) }

    @Serializable
    private data class Page(val docs: List<SyncDoc>, val until: Long, val more: Boolean)

    @Serializable
    private data class Receipt(val before: Long, val until: Long)

    private companion object {
        val json = Json { explicitNulls = false }
    }
}
