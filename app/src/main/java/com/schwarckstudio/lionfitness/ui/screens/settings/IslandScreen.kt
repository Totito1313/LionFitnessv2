package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.domain.logic.MenuLayout
import com.schwarckstudio.lionfitness.domain.logic.moved
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionOrderRows
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.DestinationIcon
import com.schwarckstudio.lionfitness.ui.components.navigation.FloatingNavBar
import com.schwarckstudio.lionfitness.ui.components.navigation.MenuIcon
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.label
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPinnedHeader
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.screens.admin.AdminViewModel
import com.schwarckstudio.lionfitness.ui.screens.admin.IslandKinds
import com.schwarckstudio.lionfitness.ui.screens.admin.KnobCard
import com.schwarckstudio.lionfitness.ui.screens.admin.KnobGroups
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.changed

/** Qué lleva la isla de navegación, en qué orden y cómo se ve. La de arriba es la de verdad: cambia con cada toque. */
@Composable
fun IslandScreen(viewModel: AdminViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var face by rememberSaveable { mutableIntStateOf(0) }
    var shown by rememberSaveable { mutableStateOf(Destination.Home) }
    var menuShown by rememberSaveable { mutableStateOf(false) }
    val preview = rememberPinnedHeader(estimate = (LionTheme.tokens.island.height + 24f).dp) {
        val island = LionTheme.tokens.island
        Box(Modifier.fillMaxWidth().padding(horizontal = island.side.dp).padding(top = LionSpace.x8, bottom = LionSpace.x16), contentAlignment = Alignment.Center) {
            FloatingNavBar(
                items = state.island, current = shown, isMenuOpen = menuShown,
                onNavigate = { shown = it; face = 0; menuShown = false }, onMenuClick = { menuShown = !menuShown }, hazeState = null,
                face = face, onFace = { face = it }
            )
        }
    }
    ConfigureTopBar(stringResource(R.string.island_title), onBackClick = { navigator.back() }, pinned = preview)
    if (!state.ready) return

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(pinned = preview)),
        verticalArrangement = Arrangement.spacedBy(LionSpace.x22)
    ) {
        Text(stringResource(R.string.island_hint), Modifier.padding(horizontal = LionSpace.x4), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        LionRowGroup(stringResource(R.string.island_inside)) {
            LionOrderRows(state.island, { from, to -> viewModel.setIsland(state.island.moved(from, to)) }) { destination, handle ->
                DestinationRow(destination, stringResource(R.string.island_home_note).takeIf { IslandLayout.isFixed(destination) }) {
                    if (!IslandLayout.isFixed(destination)) LionIconButton(
                        UiIcons.Minus, stringResource(R.string.island_remove, destination.label()),
                        { viewModel.setIsland(IslandLayout.remove(state.island, destination)) }, size = ButtonSize, tint = LionTheme.colors.NegativeText
                    )
                    handle()
                }
            }
            Hairline()
            LionRow(
                stringResource(R.string.nav_menu_short), subtitle = stringResource(R.string.island_menu_note),
                leading = { IconCircle(LionSize.Medium) { MenuIcon(it) } }
            )
        }
        val canAdd = IslandLayout.canAdd(state.island)
        val toIsland: @Composable (Destination) -> Unit = { destination ->
            if (canAdd) LionIconButton(
                UiIcons.Plus, stringResource(R.string.island_add, destination.label()), { viewModel.setIsland(IslandLayout.add(state.island, destination)) }, size = ButtonSize, tint = LionTheme.colors.AccentText
            )
        }
        LionRowGroup(stringResource(R.string.island_in_menu)) {
            LionOrderRows(state.menu.shown, { from, to -> viewModel.setMenu(state.menu.copy(shown = state.menu.shown.moved(from, to))) }) { destination, handle ->
                DestinationRow(destination, stringResource(R.string.menu_settings_note).takeIf { MenuLayout.isFixed(destination) }) {
                    toIsland(destination)
                    if (!MenuLayout.isFixed(destination)) LionIconButton(
                        UiIcons.Eye, stringResource(R.string.menu_hide, destination.label()), { viewModel.setMenu(MenuLayout.hide(state.menu, destination)) }, size = ButtonSize
                    )
                    handle()
                }
            }
            if (!canAdd) {
                Hairline()
                Text(
                    stringResource(R.string.island_full), Modifier.padding(vertical = LionSpace.x14), style = LionType.secondary, color = LionTheme.colors.TextSecondary
                )
            }
        }
        if (state.menu.hidden.isNotEmpty()) LionRowGroup(stringResource(R.string.menu_hidden)) {
            state.menu.hidden.forEachIndexed { index, destination ->
                if (index > 0) Hairline()
                DestinationRow(destination) {
                    toIsland(destination)
                    LionIconButton(UiIcons.EyeOff, stringResource(R.string.menu_show, destination.label()), { viewModel.setMenu(MenuLayout.show(state.menu, destination)) }, size = ButtonSize)
                }
            }
        }
        IslandKinds(state.tokens, state.island, viewModel::update)
        KnobCard(KnobGroups.islandEssentials, state.tokens, viewModel::update)
        if (state.island != IslandLayout.default || MenuLayout.write(state.menu) != null || KnobGroups.islandKind.knobs.any { it.changed(state.tokens) } || KnobGroups.islandEssentials.knobs.any { it.changed(state.tokens) }) {
            LionButton(
                stringResource(R.string.island_reset),
                {
                    viewModel.setIsland(IslandLayout.default)
                    viewModel.setMenu(MenuLayout.read(null, IslandLayout.default))
                    viewModel.update { (KnobGroups.islandKind.knobs + KnobGroups.islandEssentials.knobs).fold(it) { tokens, knob -> knob.reset(tokens) } }
                },
                Modifier.fillMaxWidth(), LionButtonStyle.Danger, icon = UiIcons.Undo
            )
        }
    }
}

private val ButtonSize = 40.dp

@Composable
private fun DestinationRow(destination: Destination, note: String? = null, trailing: @Composable () -> Unit) {
    LionRow(
        destination.label(), subtitle = note,
        leading = { IconCircle(LionSize.Medium) { color: Color -> DestinationIcon(destination, color) } },
        trailing = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) { trailing() } }
    )
}
