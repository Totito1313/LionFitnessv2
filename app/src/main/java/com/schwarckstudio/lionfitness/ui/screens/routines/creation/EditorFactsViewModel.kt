package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.domain.logic.CoachPlan
import com.schwarckstudio.lionfitness.domain.logic.CoachWish
import com.schwarckstudio.lionfitness.domain.logic.recommendRoutine
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.usecase.CoachContext
import com.schwarckstudio.lionfitness.domain.usecase.GetCoachFactsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Lo que se sabe de la persona mientras arma una rutina, una semana o un programa: su historial, sus metas y lo que ya tiene hecho. */
@HiltViewModel
class EditorFactsViewModel @Inject constructor(getFacts: GetCoachFactsUseCase, getPlans: GetPlansUseCase) : ViewModel() {
    val context: StateFlow<CoachContext?> = getFacts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val plans: StateFlow<Plans?> = getPlans().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _wish = MutableStateFlow(CoachWish())
    val wish: StateFlow<CoachWish> = _wish

    /** Los ejercicios de las que no convencieron. */
    private val seen = MutableStateFlow(emptySet<String>())

    /** La que haría la app con lo que se pide. Cuando ya se han visto todas, se vuelve a empezar. */
    val made: StateFlow<CoachPlan?> = combine(context.filterNotNull(), _wish, seen) { context, wish, seen ->
        recommendRoutine(context.facts, wish, context.rules, seen) ?: recommendRoutine(context.facts, wish, context.rules)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun ask(wish: CoachWish) {
        seen.value = emptySet()
        _wish.value = wish
    }

    fun another() {
        val shown = made.value?.draft?.exercises.orEmpty().map { it.exercise.id }
        seen.update { it + shown }
    }
}
