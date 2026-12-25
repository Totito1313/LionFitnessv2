package com.schwarckstudio.lionfitness.domain.logic

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** Con quién se habla. Claude tiene su propio formato; los demás entienden el de OpenAI. [base]: dónde está; vacío, lo escribe la persona. [keys]: dónde se consigue la clave. */
enum class AiProvider(val label: String, val base: String, val keys: String, val model: String = "") {
    Claude("Claude", "https://api.anthropic.com/v1", "https://platform.claude.com/settings/keys", "claude-opus-5-6"),
    ChatGpt("ChatGPT", "https://api.openai.com/v1", "https://platform.openai.com/api-keys"),
    Gemini("Gemini", "https://generativelanguage.googleapis.com/v1beta/openai", "https://aistudio.google.com/apikey"),
    OpenRouter("OpenRouter", "https://openrouter.ai/api/v1", "https://openrouter.ai/keys"),
    Other("Otra", "", "");

    val isClaude: Boolean get() = this == Claude
}

/** La clave no está aquí: va cifrada y aparte. [parts]: lo que se le cuenta. */
@Serializable
data class AiSetup(val provider: AiProvider = AiProvider.Claude, val base: String = "", val model: String = "", val parts: Set<AiPart> = AiPart.entries.toSet() - AiPart.Journal, val span: AiSpan = AiSpan.Quarter) {
    val url: String get() = provider.base.ifEmpty { base.trim().trimEnd('/') }

    /** Sin cifrar, cualquiera en la misma red leería los datos y la clave. */
    val isSafe: Boolean get() = url.startsWith("https://") && url.length > "https://".length
}

data class AiMessage(val isMine: Boolean, val text: String)

/** Lo que va llegando de una respuesta. */
sealed interface AiEvent {
    data class Text(val text: String) : AiEvent

    /** Se acabó. [cut]: por largo, y falta un trozo; [refused]: no quiso contestar. */
    data class End(val cut: Boolean = false, val refused: Boolean = false) : AiEvent
    data class Failed(val problem: AiProblem) : AiEvent
}

enum class AiProblem { Offline, Key, Limit, Busy, Model, Other }

/** Los de Claude que aceptan que otro modelo conteste si el elegido se niega sin motivo. */
private val WithFallback = setOf("claude-fable-5-2", "claude-fable-5-1", "claude-opus-5-6", "claude-opus-5-5", "claude-opus-5", "claude-sonnet-5-6", "claude-sonnet-5-5")

private const val LONGEST_ANSWER = 16_000

/** Las cabeceras de cada uno. */
fun aiHeaders(provider: AiProvider, key: String, model: String): Map<String, String> = if (!provider.isClaude) mapOf("Authorization" to "Bearer $key")
else mapOf("x-api-key" to key, "anthropic-version" to "2026-10-21") + if (model in WithFallback) mapOf("anthropic-beta" to "server-side-fallback-2026-07-01") else emptyMap()

fun aiChatUrl(setup: AiSetup): String = setup.url + if (setup.provider.isClaude) "/messages" else "/chat/completions"

/** Lo que se manda: quién es, los datos de la persona y la conversación. Los datos van primero y no cambian: así no se cobran enteros en cada pregunta. */
fun aiRequest(provider: AiProvider, model: String, role: String, data: String, talk: List<AiMessage>): JsonObject {
    fun text(value: String) = JsonPrimitive(value)
    val turns = talk.map { JsonObject(mapOf("role" to text(if (it.isMine) "user" else "assistant"), "content" to text(it.text))) }
    if (!provider.isClaude) return JsonObject(mapOf("model" to text(model), "stream" to JsonPrimitive(true), "messages" to JsonArray(listOf(JsonObject(mapOf("role" to text("system"), "content" to text("$role\n\n$data")))) + turns)))
    val system = JsonArray(
        listOf(
            JsonObject(mapOf("type" to text("text"), "text" to text(role))),
            JsonObject(mapOf("type" to text("text"), "text" to text(data), "cache_control" to JsonObject(mapOf("type" to text("ephemeral")))))
        )
    )
    return JsonObject(
        mapOf("model" to text(model), "max_tokens" to JsonPrimitive(LONGEST_ANSWER), "stream" to JsonPrimitive(true), "system" to system, "messages" to JsonArray(turns)) +
            if (model in WithFallback) mapOf("fallbacks" to text("default")) else emptyMap()
    )
}

/** Una línea de la respuesta, que llega por trozos. Null si no dice nada que enseñar. */
fun aiEvent(provider: AiProvider, line: String): AiEvent? {
    val data = line.takeIf { it.startsWith("data:") }?.removePrefix("data:")?.trim() ?: return null
    if (data == "[DONE]") return AiEvent.End()
    val json = parsed(data) ?: return null
    json.objectAt("error")?.let { return AiEvent.Failed(aiProblem(null, it)) }
    if (provider.isClaude) return when (json.textAt("type")) {
        "content_block_delta" -> json.objectAt("delta")?.takeIf { it.textAt("type") == "text_delta" }?.textAt("text")?.let { AiEvent.Text(it) }
        "message_delta" -> json.objectAt("delta")?.textAt("stop_reason")?.let { AiEvent.End(cut = it == "max_tokens", refused = it == "refusal") }
        else -> null
    }
    val choice = (json["choices"] as? JsonArray)?.firstOrNull() as? JsonObject ?: return null
    choice.objectAt("delta")?.textAt("content")?.takeIf { it.isNotEmpty() }?.let { return AiEvent.Text(it) }
    return choice.textAt("finish_reason")?.let { AiEvent.End(cut = it == "length", refused = it == "content_filter") }
}

/** Qué falló, por el número de la respuesta o por lo que dice. */
fun aiProblem(status: Int?, error: JsonObject? = null): AiProblem {
    val said = listOfNotNull(error?.textAt("type"), error?.textAt("code"), error?.textAt("message")).joinToString(" ").lowercase()
    return when {
        status == 401 || status == 403 || "authentication" in said || "invalid_api_key" in said || "api key not valid" in said -> AiProblem.Key
        "credit balance" in said || "insufficient_quota" in said || status == 402 || status == 429 || "rate_limit" in said -> AiProblem.Limit
        status == 404 || "model_not_found" in said || "not_found_error" in said -> AiProblem.Model
        status == 529 || "overloaded" in said || status != null && status >= 500 -> AiProblem.Busy
        else -> AiProblem.Other
    }
}

/** El error que trae una respuesta que no salió. */
fun aiProblem(status: Int, body: String): AiProblem = aiProblem(status, parsed(body)?.objectAt("error"))

/** Los modelos que ofrece, en el orden en que los da. Los que no son para hablar no se enseñan. */
fun aiModels(body: String): List<String> = (parsed(body)?.get("data") as? JsonArray).orEmpty().mapNotNull { (it as? JsonObject)?.textAt("id")?.removePrefix("models/") }
    .filter { id -> NotForTalk.none { it in id.lowercase() } }

private val NotForTalk = listOf("embed", "tts", "whisper", "image", "dall-e", "moderation", "audio", "realtime", "transcribe", "veo", "imagen", "aqa", "sora")

/** Lo que se lee de una respuesta: sin el bloque de la rutina, que se enseña como una rutina. También mientras llega a medias. */
fun readableAnswer(text: String): String {
    val open = Regex("```(?:json)?\\s*\\n?\\s*[\\[{]").find(text) ?: return text.trim()
    val close = text.indexOf("```", open.range.last)
    return (text.substring(0, open.range.first) + if (close < 0) "" else text.substring(close + 3)).trim()
}

private fun parsed(text: String): JsonObject? = try { Json.parseToJsonElement(text) as? JsonObject } catch (e: IllegalArgumentException) { null }
private fun JsonObject.objectAt(key: String): JsonObject? = get(key) as? JsonObject
private fun JsonObject.textAt(key: String): String? = (get(key) as? JsonPrimitive)?.takeIf { it.isString || it.contentOrNull != null }?.contentOrNull
private fun JsonArray?.orEmpty(): List<JsonElement> = this ?: emptyList()
