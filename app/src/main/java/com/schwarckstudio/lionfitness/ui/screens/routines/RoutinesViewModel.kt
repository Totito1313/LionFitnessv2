package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.model.ReadyItem
import com.schwarckstudio.lionfitness.domain.model.Suggestion
import com.schwarckstudio.lionfitness.domain.model.readyItems
import com.schwarckstudio.lionfitness.domain.model.suggestionFor
import com.schwarckstudio.lionfitness.domain.usecase.GetCoachFactsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SaveRoutineDraftUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RoutinesUiState(
    val isLoading: Boolean = true,
    val plans: Plans = Plans(),
    /** Si la app hace rutinas recomendadas. */
    val makesRoutines: Boolean = false,
    /** Lo que conviene hoy por lo que falta esta semana. */
    val suggestion: Suggestion? = null,
    val ready: List<ReadyItem> = emptyList()
)

/** Lo que propone la app, que tarda más en calcularse que las listas de la persona. */
private class Proposals(val makesRoutines: Boolean = false, val suggestion: Suggestion? = null, val ready: List<ReadyItem> = emptyList())

@HiltViewModel
class RoutinesViewModel @Inject constructor(
    getPlans: GetPlansUseCase, getFacts: GetCoachFactsUseCase, private val repository: RoutinesRepository, settings: SettingsRepository, private val saveDraft: SaveRoutineDraftUseCase
) : ViewModel() {
    /** Los ejercicios de las propuestas que no convencieron. */
    private val seen = MutableStateFlow(emptySet<String>())
    private var isSaving = false

    private val plans = getPlans()
    private val proposals = combine(getFacts(), settings.coachWish, seen, plans) { context, wish, seen, plans ->
        Proposals(context.rules.enabled && context.rules.routines, suggestionFor(context.facts, wish, context.rules, seen), readyItems(context.facts, context.rules, plans.routines.map { it.look }))
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<RoutinesUiState> = combine(plans, proposals.onStart { emit(Proposals()) }) { plans, made -> RoutinesUiState(false, plans, made.makesRoutines, made.suggestion, made.ready) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RoutinesUiState())

    fun pause(programId: String) = launchOn { pauseProgram(programId) }
    fun resume(programId: String) = launchOn { resumeProgram(programId) }

    /** Otra distinta: lo que se acaba de ver espera a que se acaben las demás. */
    fun another() = seen.update { it + uiState.value.suggestion?.draft?.exercises.orEmpty().map { exercise -> exercise.exercise.id } }

    /** Guarda la que conviene como una rutina más y dice cuál es. */
    fun keepSuggestion(onSaved: (id: String) -> Unit) {
        val draft = uiState.value.suggestion?.draft ?: return
        if (isSaving) return
        isSaving = true
        viewModelScope.launch {
            try { onSaved(saveDraft(draft, byAi = false)) } finally { isSaving = false }
        }
    }

    private fun launchOn(action: suspend RoutinesRepository.() -> Unit) {
        viewModelScope.launch { repository.action() }
    }
}
