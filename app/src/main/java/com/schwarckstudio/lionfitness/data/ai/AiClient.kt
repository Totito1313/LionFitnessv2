package com.schwarckstudio.lionfitness.data.ai

import com.schwarckstudio.lionfitness.domain.logic.AiEvent
import com.schwarckstudio.lionfitness.domain.logic.AiMessage
import com.schwarckstudio.lionfitness.domain.logic.AiProblem
import com.schwarckstudio.lionfitness.domain.logic.AiSetup
import com.schwarckstudio.lionfitness.domain.logic.aiChatUrl
import com.schwarckstudio.lionfitness.domain.logic.aiEvent
import com.schwarckstudio.lionfitness.domain.logic.aiHeaders
import com.schwarckstudio.lionfitness.domain.logic.aiModels
import com.schwarckstudio.lionfitness.domain.logic.aiProblem
import com.schwarckstudio.lionfitness.domain.logic.aiRequest
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.utils.io.readLine
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/** Habla con la IA que eligió la persona, del teléfono a ella y sin pasar por ningún servidor nuestro. */
@Singleton
class AiClient @Inject constructor() {
    private val http by lazy {
        HttpClient(OkHttp) {
            // Pensar puede llevar minutos: solo se corta si deja de llegar nada
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000
                socketTimeoutMillis = 180_000
                requestTimeoutMillis = 600_000
            }
        }
    }

    /** La respuesta, según llega. Acaba siempre en [AiEvent.End] o en [AiEvent.Failed]. */
    fun ask(setup: AiSetup, key: String, model: String, role: String, data: String, talk: List<AiMessage>): Flow<AiEvent> = flow {
        http.preparePost(aiChatUrl(setup)) {
            aiHeaders(setup.provider, key, model).forEach { (name, value) -> header(name, value) }
            contentType(ContentType.Application.Json)
            setBody(aiRequest(setup.provider, model, role, data, talk).toString())
        }.execute { response ->
            if (!response.status.isSuccess()) return@execute emit(AiEvent.Failed(aiProblem(response.status.value, response.bodyAsText())))
            val lines = response.bodyAsChannel()
            while (true) {
                val event = aiEvent(setup.provider, lines.readLine() ?: break) ?: continue
                emit(event)
                if (event !is AiEvent.Text) return@execute
            }
            emit(AiEvent.End())
        }
    }.catch { e -> if (e is IOException) emit(AiEvent.Failed(AiProblem.Offline)) else throw e }.flowOn(Dispatchers.IO)

    /** Los modelos que da esa clave. De paso dice si vale. */
    suspend fun models(setup: AiSetup, key: String): Result<List<String>> = try {
        val answer = http.get("${setup.url}/models") { aiHeaders(setup.provider, key, "").forEach { (name, value) -> header(name, value) } }
        val body = answer.bodyAsText()
        if (answer.status.isSuccess()) Result.success(aiModels(body)) else Result.failure(AiException(aiProblem(answer.status.value, body)))
    } catch (e: IOException) {
        Result.failure(AiException(AiProblem.Offline))
    }
}

class AiException(val problem: AiProblem) : Exception(problem.name)
