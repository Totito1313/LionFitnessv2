package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.domain.logic.ReadyFilter
import com.schwarckstudio.lionfitness.domain.model.ReadyItem
import com.schwarckstudio.lionfitness.domain.model.readyItems
import com.schwarckstudio.lionfitness.domain.usecase.GetCoachFactsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetRoutineLooksUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SaveRoutineDraftUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReadyRoutinesUiState(val isLoading: Boolean = true, val items: List<ReadyItem> = emptyList(), val filter: ReadyFilter = ReadyFilter.All)

@HiltViewModel
class ReadyRoutinesViewModel @Inject constructor(getFacts: GetCoachFactsUseCase, getLooks: GetRoutineLooksUseCase, private val saveDraft: SaveRoutineDraftUseCase) : ViewModel() {
    private val filter = MutableStateFlow(ReadyFilter.All)
    private var isSaving = false

    val uiState: StateFlow<ReadyRoutinesUiState> = combine(getFacts(), getLooks(), filter) { context, looks, filter ->
        ReadyRoutinesUiState(false, readyItems(context.facts, context.rules, looks.byId.values).filter { filter.accepts(it.draft) }, filter)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadyRoutinesUiState())

    fun show(filter: ReadyFilter) {
        this.filter.value = filter
    }

    /** La guarda como una rutina más, si no lo estaba, y dice cuál es. */
    fun save(item: ReadyItem, onSaved: (id: String) -> Unit) {
        if (item.savedAs != null) return onSaved(item.savedAs)
        if (isSaving) return
        isSaving = true
        viewModelScope.launch {
            try { onSaved(saveDraft(item.draft, byAi = false)) } finally { isSaving = false }
        }
    }
}
