package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.BodyFont
import com.schwarckstudio.lionfitness.ui.theme.ColorToken
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.TitleFont
import com.schwarckstudio.lionfitness.ui.theme.appearance
import com.schwarckstudio.lionfitness.ui.theme.design
import com.schwarckstudio.lionfitness.ui.theme.saveDesign
import com.schwarckstudio.lionfitness.ui.theme.with
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class AdminUiState(val tokens: DesignTokens = DesignTokens(), val look: Appearance = Appearance(), val ready: Boolean = false)

/** Cada cambio se guarda y la app entera lo muestra en el momento. */
@HiltViewModel
class AdminViewModel @Inject constructor(private val settings: SettingsRepository) : ViewModel() {
    /** Lo que se está moviendo: el deslizador no puede esperar a que se escriba en el teléfono. */
    private val edited = MutableStateFlow<DesignTokens?>(null)

    val uiState: StateFlow<AdminUiState> = combine(settings.design, settings.appearance, edited) { saved, look, mine ->
        AdminUiState(mine ?: saved, look, ready = true)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AdminUiState())

    init {
        viewModelScope.launch {
            edited.filterNotNull().conflate().collect { withContext(NonCancellable) { settings.saveDesign(it) } }
        }
    }

    fun update(change: (DesignTokens) -> DesignTokens) {
        // Hasta leer lo guardado no se toca nada: se escribiría encima
        if (uiState.value.ready) edited.value = change(edited.value ?: uiState.value.tokens)
    }

    fun setColor(token: ColorToken, dark: Boolean, hex: String?) = update { it.copy(colors = it.colors.with(token, dark, hex)) }

    fun setFrost(on: Boolean) = save { setFrost(on) }
    fun setEdges(style: EdgeStyle) = save { setEdgeStyle(style.name) }
    fun setTitleFont(font: TitleFont) = save { setTitleFont(font.label) }
    fun setBodyFont(font: BodyFont) = save { setBodyFont(font.label) }

    /** Pone un aspecto entero: el que se pegó, o el de fábrica. */
    internal fun apply(setup: AdminSetup) {
        update { setup.design }
        save {
            val look = setup.appearance
            setAccent(look.accent.name)
            setBackdrop(look.backdrop.name)
            setBackdropMoves(look.backdropMoves)
            setFrost(look.frost)
            setEdgeStyle(look.edges.name)
            setTitleFont(look.titleFont.label)
            setBodyFont(look.bodyFont.label)
        }
    }

    private fun save(change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settings.change() }
    }
}
