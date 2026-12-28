package com.schwarckstudio.lionfitness.ui.screens.trainer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.ai.AiClient
import com.schwarckstudio.lionfitness.data.ai.AiException
import com.schwarckstudio.lionfitness.data.ai.AiKeyStore
import com.schwarckstudio.lionfitness.data.repository.FlagRepository
import com.schwarckstudio.lionfitness.data.repository.ServerException
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.AiEvent
import com.schwarckstudio.lionfitness.domain.logic.AiFacts
import com.schwarckstudio.lionfitness.domain.logic.AiMessage
import com.schwarckstudio.lionfitness.domain.logic.AiPart
import com.schwarckstudio.lionfitness.domain.logic.AiProblem
import com.schwarckstudio.lionfitness.domain.logic.AiSetup
import com.schwarckstudio.lionfitness.domain.logic.aiPackage
import com.schwarckstudio.lionfitness.domain.logic.has
import com.schwarckstudio.lionfitness.domain.logic.readAiPlan
import com.schwarckstudio.lionfitness.domain.model.ReportReason
import com.schwarckstudio.lionfitness.domain.usecase.GetAiFactsUseCase
import com.schwarckstudio.lionfitness.util.inLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Algo que se ha dicho. [plan]: trae una rutina que se puede guardar. [flagged]: se ha denunciado. */
data class Said(val message: AiMessage, val plan: Boolean = false, val cut: Boolean = false, val flagged: Boolean = false)

data class TrainerUiState(
    val isLoading: Boolean = true, val setup: AiSetup? = null, val hasKey: Boolean = false, val said: List<Said> = emptyList(),
    /** Lo que va llegando de la respuesta. Null si no se espera ninguna. */
    val answering: String? = null, val problem: AiProblem? = null, val refused: Boolean = false, val possible: List<AiPart> = emptyList(),
    val models: List<String> = emptyList(), val isChecking: Boolean = false, val keyProblem: AiProblem? = null
) {
    val isReady: Boolean get() = setup != null && hasKey
}

/** El entrenador con IA. La conversación no se guarda: al salir de la app se va. */
@HiltViewModel
class TrainerViewModel @Inject constructor(private val client: AiClient, private val keys: AiKeyStore, private val settings: SettingsRepository, private val getFacts: GetAiFactsUseCase, private val flags: FlagRepository) : ViewModel() {
    private val _state = MutableStateFlow(TrainerUiState())
    val state: StateFlow<TrainerUiState> = _state.asStateFlow()
    private var facts: AiFacts? = null

    /** Los datos no cambian a mitad de una conversación: así la IA no los vuelve a cobrar enteros. */
    private var data: String? = null
    private var asking: Job? = null

    init {
        viewModelScope.launch {
            val setup = settings.aiSetup.first()
            val known = withContext(Dispatchers.Default) { getFacts() }.also { facts = it }
            _state.update { it.copy(isLoading = false, setup = setup, hasKey = setup != null && keys.read(setup.provider) != null, possible = AiPart.entries.filter(known::has)) }
        }
    }

    fun ask(question: String) {
        val setup = _state.value.setup ?: return
        if (question.isBlank() || _state.value.answering != null) return
        _state.update { it.copy(said = it.said + Said(AiMessage(true, question.trim())), answering = "", problem = null, refused = false) }
        answer(setup)
    }

    /** Lo último que se preguntó, otra vez. */
    fun retry() {
        val setup = _state.value.setup ?: return
        if (_state.value.said.lastOrNull()?.message?.isMine != true) return
        _state.update { it.copy(answering = "", problem = null, refused = false) }
        answer(setup)
    }

    fun stop() {
        asking?.cancel()
        _state.update { it.copy(answering = null, said = if (it.answering.isNullOrBlank()) it.said else it.said + Said(AiMessage(false, it.answering), cut = true)) }
    }

    fun startOver() {
        asking?.cancel()
        data = null
        _state.update { it.copy(said = emptyList(), answering = null, problem = null, refused = false) }
    }

    /** Denuncia una respuesta: sale ella sola, sin lo que se preguntó ni los datos. [onDone]: si llegó. */
    fun flag(said: Said, reason: ReportReason, onDone: (Boolean) -> Unit) {
        val setup = _state.value.setup ?: return
        viewModelScope.launch {
            try {
                flags.answer("${setup.provider.name} ${setup.model.ifEmpty { setup.provider.model }}", said.message.text, reason)
                _state.update { state -> state.copy(said = state.said.map { if (it === said) it.copy(flagged = true) else it }) }
                onDone(true)
            } catch (e: ServerException) {
                Log.w("Trainer", "La denuncia no llegó", e)
                onDone(false)
            }
        }
    }

    private fun answer(setup: AiSetup) {
        asking = viewModelScope.launch {
            val key = keys.read(setup.provider) ?: return@launch _state.update { it.copy(hasKey = false, answering = null, problem = AiProblem.Key) }
            val known = facts ?: withContext(Dispatchers.Default) { getFacts() }.also { facts = it }
            val told = data ?: withContext(Dispatchers.Default) { aiPackage(known, setup.parts.filter(known::has).toSet(), setup.span, LocalDate.now()).toString() }.also { data = it }
            var text = ""
            client.ask(setup, key, setup.model.ifEmpty { setup.provider.model }, ROLE, told, _state.value.said.map { it.message }).collect { event ->
                when (event) {
                    is AiEvent.Text -> {
                        text += event.text
                        _state.update { it.copy(answering = text) }
                    }
                    is AiEvent.End -> {
                        val hasPlan = withContext(Dispatchers.Default) { readAiPlan(text, known.catalog) } != null
                        _state.update { it.copy(answering = null, refused = event.refused || text.isBlank(), said = if (text.isBlank()) it.said else it.said + Said(AiMessage(false, text), hasPlan, event.cut)) }
                    }
                    is AiEvent.Failed -> _state.update { it.copy(answering = null, problem = event.problem) }
                }
            }
        }
    }

    // Con quién se habla

    /** Prueba la clave y trae los modelos que da. */
    fun check(setup: AiSetup, key: String) {
        _state.update { it.copy(isChecking = true, keyProblem = null, models = emptyList()) }
        viewModelScope.launch {
            val used = key.trim().ifEmpty { keys.read(setup.provider).orEmpty() }
            val found = client.models(setup, used)
            _state.update { it.copy(isChecking = false, models = found.getOrDefault(emptyList()), keyProblem = (found.exceptionOrNull() as? AiException)?.problem) }
        }
    }

    /** Sin [key], se queda la que había. */
    fun save(setup: AiSetup, key: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            if (key.isNotBlank()) keys.save(setup.provider, key)
            settings.setAiSetup(setup)
            data = null
            _state.update { it.copy(setup = setup, hasKey = keys.read(setup.provider) != null, models = emptyList(), keyProblem = null, problem = null) }
            onSaved()
        }
    }

    /** Se va la clave y todo lo dicho. */
    fun forget(onForgotten: () -> Unit) {
        viewModelScope.launch {
            _state.value.setup?.let { keys.save(it.provider, "") }
            settings.setAiSetup(null)
            startOver()
            _state.update { it.copy(setup = null, hasKey = false) }
            onForgotten()
        }
    }

    suspend fun hasKeyFor(setup: AiSetup): Boolean = keys.read(setup.provider) != null

    private companion object {
        val ROLE: String
            get() = inLanguage(
                "Eres el entrenador de fuerza de la persona, dentro de LionFitness. Lee en la pantalla de un teléfono: contesta en pocas frases, empezando por lo que importa, y sin tablas. Debajo tienes sus datos. " +
                    "Cuando propongas una rutina, acaba con el bloque JSON de routine_format y no lo expliques: la app lo enseña como una rutina que la persona puede guardar.",
                "You are the person’s strength coach, inside LionFitness. They read on a phone screen: answer in a few sentences, starting with what matters, and without tables. Their data is below. " +
                    "When you suggest a routine, end with the JSON block in routine_format and do not explain it: the app shows it as a routine the person can save."
            )
    }
}
