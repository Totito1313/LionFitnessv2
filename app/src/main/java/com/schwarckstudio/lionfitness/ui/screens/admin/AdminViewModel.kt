package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.SupplementCatalog
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsSnapshot
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.domain.logic.MenuItems
import com.schwarckstudio.lionfitness.domain.logic.MenuLayout
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.BodyFont
import com.schwarckstudio.lionfitness.ui.theme.ColorToken
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.TitleFont
import com.schwarckstudio.lionfitness.ui.theme.appearance
import com.schwarckstudio.lionfitness.ui.theme.design
import com.schwarckstudio.lionfitness.ui.theme.saveDesign
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.ui.theme.with
import com.schwarckstudio.lionfitness.util.Edited
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AdminUiState(
    val tokens: DesignTokens = DesignTokens(),
    val look: Appearance = Appearance(),
    val island: List<Destination> = IslandLayout.default,
    val menu: MenuItems = MenuLayout.read(null, IslandLayout.default),
    val coach: CoachRules = CoachRules(),
    /** Todos los ajustes, para llevarlos a otro teléfono. */
    val settings: SettingsSnapshot = SettingsSnapshot(),
    val ready: Boolean = false
)

/** Cada cambio se guarda y la app entera lo muestra en el momento. */
@HiltViewModel
class AdminViewModel @Inject constructor(private val settings: SettingsRepository, supplements: SupplementCatalog) : ViewModel() {
    /** Lo que está en revisión solo se abre donde vienen sus datos. */
    val hasSupplements: Boolean = supplements.isHere

    /** Lo que se está moviendo: el deslizador no puede esperar a que se escriba en el teléfono. */
    private val edited = MutableStateFlow<DesignTokens?>(null)

    /** Una fila que se suelta en su sitio nuevo tampoco: volvería atrás un instante. */
    private val island = Edited(settings.island.map(IslandLayout::read))
    private val menu = Edited(settings.menu.map { MenuLayout.read(it, emptyList()) })

    val uiState: StateFlow<AdminUiState> = combine(settings.design, settings.appearance, island.flow, settings.coachRules, edited) { saved, look, island, coach, mine ->
        AdminUiState(mine ?: saved, look, island, coach = coach, ready = true)
    }.combine(menu.flow) { state, menu -> state.copy(menu = MenuItems(menu.shown - state.island.toSet(), menu.hidden - state.island.toSet())) }
        .combine(settings.preset) { state, preset -> state.copy(settings = preset) }.stateIn(viewModelScope, SharingStarted.Eagerly, AdminUiState())

    init {
        Factory = DesignTokens.fromJson(settings.factory.strings["design"])
        viewModelScope.launch {
            edited.filterNotNull().conflate().collect { withContext(NonCancellable) { settings.saveDesign(it) } }
        }
    }

    fun update(change: (DesignTokens) -> DesignTokens) {
        // Hasta leer lo guardado no se toca nada: se escribiría encima
        if (uiState.value.ready) edited.value = change(edited.value ?: uiState.value.tokens)
    }

    fun setColor(token: ColorToken, dark: Boolean, hex: String?) = update { it.copy(colors = it.colors.with(token, dark, hex)) }

    fun setBackdrop(style: Backdrop) = save { setBackdrop(style.name) }
    fun setBackdropMoves(on: Boolean) = save { setBackdropMoves(on) }
    fun setBackdropTrains(on: Boolean) = save { setBackdropTrains(on) }
    fun setFrost(on: Boolean) = save { setFrost(on) }
    fun setEdges(style: EdgeStyle) = save { setEdgeStyle(style.name) }
    fun setTitleFont(font: TitleFont) = save { setTitleFont(font.label) }
    fun setBodyFont(font: BodyFont) = save { setBodyFont(font.label) }

    /** Lo que lleva la isla. La de fábrica no se guarda. */
    fun setIsland(items: List<Destination>) {
        island.set(items)
        save { setIsland(IslandLayout.write(items).takeIf { items != IslandLayout.default }) }
    }

    /** Lo que lleva el menú. Lo que va en la isla se guarda con ello: al quitarlo de allí vuelve a su sitio. */
    fun setMenu(items: MenuItems) {
        val inIsland = uiState.value.island
        val whole = MenuItems(items.shown.let { shown -> inIsland.filter { it !in shown } + shown }, items.hidden)
        menu.set(whole)
        save { setMenu(MenuLayout.write(whole)) }
    }

    /** Todo vuelve a como sale la app. */
    fun reset() {
        update { Factory }
        applyPreset(settings.factory)
    }

    /** Los ajustes de una vez; lo que se está moviendo aquí se pone igual, para que no vuelva a escribirse encima. */
    private fun applyPreset(preset: SettingsSnapshot) {
        val items = IslandLayout.read(preset.strings["island"])
        island.set(items)
        menu.set(MenuLayout.read(preset.strings["menu"], emptyList()))
        save { applyPreset(preset) }
    }

    /** Pone una configuración entera, la que llegó de otro teléfono. */
    internal fun apply(setup: AdminSetup) {
        update { setup.design }
        setup.settings?.let { return applyPreset(it) }
        // De antes de que viajaran los ajustes: solo trae el aspecto
        setIsland(IslandLayout.read(setup.island))
        save {
            val look = setup.appearance
            setAccent(look.accent.name)
            setOwnAccent(look.ownAccent?.toHex())
            setAccentReach(look.accentReach.name)
            setBackdrop(look.backdrop.name)
            setBackdropMoves(look.backdropMoves)
            setBackdropTrains(look.backdropTrains)
            setFrost(look.frost)
            setEdgeStyle(look.edges.name)
            setFigureDrop(look.figures.name)
            setTitleFont(look.titleFont.label)
            setBodyFont(look.bodyFont.label)
            setCoachRules(setup.coach)
        }
    }

    private fun save(change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settings.change() }
    }
}
