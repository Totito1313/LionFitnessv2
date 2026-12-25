package com.schwarckstudio.lionfitness.ui.screens.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.CloudRepository
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.domain.logic.AiFacts
import com.schwarckstudio.lionfitness.domain.logic.AiPart
import com.schwarckstudio.lionfitness.domain.logic.AiPlan
import com.schwarckstudio.lionfitness.domain.logic.AiSpan
import com.schwarckstudio.lionfitness.domain.logic.RoutineDraft
import com.schwarckstudio.lionfitness.domain.logic.aiPackage
import com.schwarckstudio.lionfitness.domain.logic.has
import com.schwarckstudio.lionfitness.domain.logic.readAiPlan
import com.schwarckstudio.lionfitness.domain.usecase.GetAiFactsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SaveRoutineDraftUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AiUiState(
    val isLoading: Boolean = true,
    /** Las partes que tienen algo que contar. */
    val possible: List<AiPart> = emptyList(),
    val chosen: Set<AiPart> = emptySet(),
    val span: AiSpan = AiSpan.Quarter,
    val request: String = "",
    /** El archivo ya escrito. */
    val text: String = "",
    val workouts: Int = 0,
    /** Si lo entrenado está también en la nube, que es de donde lee un enlace. */
    val hasCloud: Boolean = false
)

private data class AiChoice(val left: Set<AiPart> = setOf(AiPart.Journal), val span: AiSpan = AiSpan.Quarter, val request: String = "")

@HiltViewModel
class AiViewModel @Inject constructor(private val getFacts: GetAiFactsUseCase, cloud: CloudRepository) : ViewModel() {
    private val facts = MutableStateFlow<AiFacts?>(null)

    // Lo que se escribe de uno mismo no va si no se pide
    private val choice = MutableStateFlow(AiChoice())

    val uiState: StateFlow<AiUiState> = combine(facts, choice, cloud.status.map { it.isActive }.distinctUntilChanged()) { facts, choice, hasCloud ->
        if (facts == null) return@combine AiUiState(request = choice.request)
        val possible = AiPart.entries.filter(facts::has)
        val chosen = possible.toSet() - choice.left
        val file = aiPackage(facts, chosen, choice.span, LocalDate.now(), choice.request)
        AiUiState(false, possible, chosen, choice.span, choice.request, file.toString(), (file["workouts"] as? List<*>)?.size ?: 0, hasCloud)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AiUiState())

    init {
        viewModelScope.launch { facts.value = withContext(Dispatchers.Default) { getFacts() } }
    }

    fun setPart(part: AiPart, told: Boolean) = choice.update { it.copy(left = if (told) it.left - part else it.left + part) }
    fun setSpan(span: AiSpan) = choice.update { it.copy(span = span) }
    fun setRequest(request: String) = choice.update { it.copy(request = request) }
}

data class AiPlanUiState(val text: String = "", val plan: AiPlan? = null, val isSaving: Boolean = false) {
    /** Se pegó algo y no hay ninguna rutina dentro. */
    val isUnreadable: Boolean get() = text.isNotBlank() && plan == null
}

/** La respuesta de la IA, de vuelta: se lee, se enseña y, si gusta, se guarda. */
@HiltViewModel
class AiPlanViewModel @Inject constructor(private val exercises: ExerciseRepository, private val saveDraft: SaveRoutineDraftUseCase) : ViewModel() {
    private val state = MutableStateFlow(AiPlanUiState())
    val uiState: StateFlow<AiPlanUiState> = state

    fun read(text: String) {
        viewModelScope.launch {
            val plan = if (text.isBlank()) null else withContext(Dispatchers.Default) { readAiPlan(text, exercises.getAllExercises().first()) }
            state.value = AiPlanUiState(text, plan)
        }
    }

    /** [onSaved] recibe la rutina guardada si es una sola. */
    fun save(drafts: List<RoutineDraft>, onSaved: (String?) -> Unit) {
        if (state.value.isSaving) return
        state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val ids = drafts.map { saveDraft(it, byAi = true) }
            state.value = AiPlanUiState()
            onSaved(ids.singleOrNull())
        }
    }
}
