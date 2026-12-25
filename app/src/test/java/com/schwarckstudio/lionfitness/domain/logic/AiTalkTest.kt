package com.schwarckstudio.lionfitness.domain.logic

import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiTalkTest {
    private val talk = listOf(AiMessage(true, "¿Qué me falta?"), AiMessage(false, "Espalda."), AiMessage(true, "¿Cuánta?"))

    @Test
    fun `claude gets its data apart and the talk in turns`() {
        val asked = aiRequest(AiProvider.Claude, "claude-opus-5-6", "Eres su entrenador", "{datos}", talk)
        assertEquals(listOf("user", "assistant", "user"), asked.getValue("messages").jsonArray.map { it.jsonObject.getValue("role").jsonPrimitive.content })
        val system = asked.getValue("system").jsonArray.map { it.jsonObject }
        assertEquals(listOf("Eres su entrenador", "{datos}"), system.map { it.getValue("text").jsonPrimitive.content })
        assertEquals("only the data is kept between questions", listOf(false, true), system.map { "cache_control" in it })
        assertEquals("default", asked.getValue("fallbacks").jsonPrimitive.content)
        assertTrue("sampling is not accepted any more", listOf("temperature", "top_p", "top_k").none { it in asked })
        assertFalse("fallbacks" in aiRequest(AiProvider.Claude, "claude-haiku-4-5", "r", "d", talk))
        assertEquals(setOf("x-api-key", "anthropic-version"), aiHeaders(AiProvider.Claude, "k", "claude-haiku-4-5").keys)
    }

    @Test
    fun `the others get the system first`() {
        val asked = aiRequest(AiProvider.OpenRouter, "any/model", "role", "data", talk)
        assertEquals(listOf("system", "user", "assistant", "user"), asked.getValue("messages").jsonArray.map { it.jsonObject.getValue("role").jsonPrimitive.content })
        assertEquals(mapOf("Authorization" to "Bearer k"), aiHeaders(AiProvider.ChatGpt, "k", "m"))
        assertEquals("https://openrouter.ai/api/v1/chat/completions", aiChatUrl(AiSetup(AiProvider.OpenRouter)))
        assertEquals("https://api.anthropic.com/v1/messages", aiChatUrl(AiSetup()))
    }

    @Test
    fun `an answer arrives in pieces from both`() {
        val claude = listOf(
            "event: message_start", """data: {"type":"message_start","message":{"id":"m"}}""", """data: {"type":"content_block_start","index":0,"content_block":{"type":"thinking","thinking":""}}""",
            """data: {"type":"content_block_delta","index":0,"delta":{"type":"thinking_delta","thinking":"hmm"}}""", """data: {"type":"content_block_delta","index":1,"delta":{"type":"text_delta","text":"Hola"}}""",
            "", """data: {"type":"message_delta","delta":{"stop_reason":"end_turn"},"usage":{"output_tokens":12}}""", """data: {"type":"message_stop"}"""
        )
        assertEquals(listOf(AiEvent.Text("Hola"), AiEvent.End()), claude.mapNotNull { aiEvent(AiProvider.Claude, it) })
        val other = listOf("""data: {"choices":[{"delta":{"role":"assistant","content":""}}]}""", """data: {"choices":[{"delta":{"content":"Hola"}}]}""", """data: {"choices":[{"delta":{},"finish_reason":"length"}]}""", "data: [DONE]", ": ping")
        assertEquals(listOf(AiEvent.Text("Hola"), AiEvent.End(cut = true), AiEvent.End()), other.mapNotNull { aiEvent(AiProvider.ChatGpt, it) })
        assertEquals(AiEvent.End(refused = true), aiEvent(AiProvider.Claude, """data: {"type":"message_delta","delta":{"stop_reason":"refusal"}}"""))
        assertEquals(AiEvent.Failed(AiProblem.Busy), aiEvent(AiProvider.Claude, """data: {"type":"error","error":{"type":"overloaded_error","message":"Overloaded"}}"""))
    }

    @Test
    fun `each failure is told apart`() {
        assertEquals(AiProblem.Key, aiProblem(401, """{"error":{"type":"authentication_error","message":"invalid x-api-key"}}"""))
        assertEquals("no credit is not a wrong request", AiProblem.Limit, aiProblem(400, """{"error":{"type":"invalid_request_error","message":"Your credit balance is too low"}}"""))
        assertEquals(AiProblem.Limit, aiProblem(429, ""))
        assertEquals(AiProblem.Model, aiProblem(404, """{"error":{"type":"not_found_error","message":"model: x"}}"""))
        assertEquals(AiProblem.Busy, aiProblem(529, "<html>"))
        assertEquals(AiProblem.Other, aiProblem(400, "{}"))
    }

    @Test
    fun `the routine is not read as text, not even halfway`() {
        val whole = "Te falta espalda.\n\n```json\n{\"routines\":[]}\n```\nSuerte."
        assertEquals("Te falta espalda.\n\n\nSuerte.", readableAnswer(whole))
        assertEquals("Te falta espalda.", readableAnswer(whole.take(40)))
        assertEquals("Usa `RIR 2` y ```así```", readableAnswer("Usa `RIR 2` y ```así```"))
    }

    @Test
    fun `only safe places and models to talk with`() {
        assertTrue(AiSetup().isSafe)
        assertFalse(AiSetup(AiProvider.Other, "http://192.168.1.5:11434/v1").isSafe)
        assertFalse(AiSetup(AiProvider.Other, "").isSafe)
        assertEquals("https://mi.casa/v1/chat/completions", aiChatUrl(AiSetup(AiProvider.Other, " https://mi.casa/v1/ ")))
        assertEquals(listOf("gemini-x", "chat-y"), aiModels("""{"data":[{"id":"models/gemini-x"},{"id":"text-embedding-3"},{"id":"chat-y"},{"id":"tts-1"}]}"""))
        assertEquals(emptyList<String>(), aiModels("nada"))
        assertNull(aiEvent(AiProvider.Claude, "data: nada"))
    }
}
