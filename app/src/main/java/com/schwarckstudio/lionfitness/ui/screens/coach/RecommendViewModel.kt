package com.schwarckstudio.lionfitness.ui.screens.coach

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.CoachPlan
import com.schwarckstudio.lionfitness.domain.logic.CoachWish
import com.schwarckstudio.lionfitness.domain.logic.DraftExercise
import com.schwarckstudio.lionfitness.domain.logic.RoutineDraft
import com.schwarckstudio.lionfitness.domain.logic.alternativesFor
import com.schwarckstudio.lionfitness.domain.logic.recommendRoutine
import com.schwarckstudio.lionfitness.domain.usecase.CoachContext
import com.schwarckstudio.lionfitness.domain.usecase.GetCoachFactsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SaveRoutineDraftUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecommendUiState(
    val isLoading: Boolean = true,
    /** Se puede apagar en Administración. */
    val isOn: Boolean = true,
    val wish: CoachWish = CoachWish(),
    /** Null si con lo pedido no sale ninguna. */
    val plan: CoachPlan? = null,
    /** La del plan o, si se ha tocado, como la dejó la persona. */
    val draft: RoutineDraft? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class RecommendViewModel @Inject constructor(getFacts: GetCoachFactsUseCase, private val settings: SettingsRepository, private val saveDraft: SaveRoutineDraftUseCase) : ViewModel() {
    private class Made(val context: CoachContext, val wish: CoachWish, val plan: CoachPlan?)

    private val muscle = MutableStateFlow<Muscle?>(null)
    private val seen = MutableStateFlow(emptySet<String>())
    private val edited = MutableStateFlow<RoutineDraft?>(null)
    private val saving = MutableStateFlow(false)

    private val made: StateFlow<Made?> = combine(getFacts(), settings.coachWish, muscle, seen) { context, wish, muscle, seen ->
        val asked = wish.copy(muscle = muscle)
        // Cuando ya se han visto todas, se vuelve a empezar
        Made(context, asked, recommendRoutine(context.facts, asked, context.rules, seen) ?: recommendRoutine(context.facts, asked, context.rules))
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val uiState: StateFlow<RecommendUiState> = combine(made, edited, saving) { made, edited, saving ->
        if (made == null) RecommendUiState() else RecommendUiState(false, made.context.rules.let { it.enabled && it.routines }, made.wish, made.plan, edited ?: made.plan?.draft, saving)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RecommendUiState())

    fun start(muscle: Muscle?) { this.muscle.value = muscle }

    fun wish(change: CoachWish.() -> CoachWish) {
        val now = uiState.value.wish
        val next = now.change()
        edited.value = null
        seen.value = emptySet()
        if (next.focus != now.focus) muscle.value = null
        viewModelScope.launch { settings.setCoachWish(next) }
    }

    /** Otra distinta: lo que se acaba de ver espera a que se acaben las demás. */
    fun another() {
        seen.update { it + uiState.value.draft?.exercises.orEmpty().map { exercise -> exercise.exercise.id } }
        edited.value = null
    }

    fun alternatives(index: Int): List<DraftExercise> {
        val made = made.value ?: return emptyList()
        return uiState.value.draft?.let { alternativesFor(it, index, made.context.facts, made.wish, made.context.rules) }.orEmpty()
    }

    /** Null lo quita. */
    fun set(index: Int, exercise: DraftExercise?) {
        val draft = uiState.value.draft ?: return
        edited.value = draft.copy(exercises = draft.exercises.mapIndexedNotNull { at, old -> if (at == index) exercise else old })
    }

    fun save(onSaved: (String) -> Unit) {
        val draft = uiState.value.draft?.takeIf { it.exercises.isNotEmpty() } ?: return
        if (saving.value) return
        saving.value = true
        viewModelScope.launch {
            try { onSaved(saveDraft(draft, byAi = false)) } finally { saving.value = false }
        }
    }
}
