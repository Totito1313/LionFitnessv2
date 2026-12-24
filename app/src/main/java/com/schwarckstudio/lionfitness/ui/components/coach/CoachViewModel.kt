package com.schwarckstudio.lionfitness.ui.components.coach

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.Advice
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.Tip
import com.schwarckstudio.lionfitness.domain.logic.TipKind
import com.schwarckstudio.lionfitness.domain.logic.restAdvice
import com.schwarckstudio.lionfitness.domain.logic.tipsOf
import com.schwarckstudio.lionfitness.domain.usecase.GetCoachFactsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SaveFeelingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CoachUiState(
    val isLoading: Boolean = true,
    /** Lo de descansar y volver, que va antes que nada. */
    val rests: List<Advice> = emptyList(),
    val tips: List<Tip> = emptyList(),
    /** Si la app hace rutinas. */
    val makesRoutines: Boolean = false
) {
    /** Lo que va en una pantalla: poco, para que se lea. */
    fun shownIn(page: BlockPage): Pair<List<Advice>, List<Tip>> {
        val first = if (page == BlockPage.Home) rests.take(1) else emptyList()
        return first to tips.filter { page in it.kind.pages }.take(SHOWN - first.size)
    }

    /** El músculo al que le falta trabajo, si es de lo que habla lo primero que se dice en esa pantalla. */
    fun shortMuscleIn(page: BlockPage): Muscle? = shownIn(page).let { (rests, tips) ->
        tips.firstOrNull()?.takeIf { rests.none { it is Advice.RestPain || it is Advice.WatchPain } && (it.kind == TipKind.Behind || it.kind == TipKind.Untouched) }?.muscles?.firstOrNull()
    }

    fun hasSomethingFor(page: BlockPage): Boolean = shownIn(page).let { it.first.isNotEmpty() || it.second.isNotEmpty() } || page == BlockPage.Home && makesRoutines

    private companion object {
        const val SHOWN = 2
    }
}

@HiltViewModel
class CoachViewModel @Inject constructor(getFacts: GetCoachFactsUseCase, private val saveFeeling: SaveFeelingUseCase) : ViewModel() {
    val uiState: StateFlow<CoachUiState> = getFacts().map { context ->
        val rules = context.rules
        val facts = context.facts
        if (!rules.enabled) CoachUiState(false) else CoachUiState(
            false, if (rules.rests) restAdvice(facts.reports, facts.entries, facts.today, rules) else emptyList(), if (rules.tips) tipsOf(facts, context.series, rules.tip) else emptyList(), rules.routines
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CoachUiState())

    fun painIsGone() { viewModelScope.launch { saveFeeling.painIsGone() } }
}
