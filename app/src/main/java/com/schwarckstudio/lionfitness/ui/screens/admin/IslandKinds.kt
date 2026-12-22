package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.NavigationBars
import com.schwarckstudio.lionfitness.ui.components.navigation.QuickAction
import com.schwarckstudio.lionfitness.ui.components.navigation.faces
import com.schwarckstudio.lionfitness.ui.theme.ActionPlace
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.IslandStyle
import com.schwarckstudio.lionfitness.ui.theme.IslandTokens
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalDesignTokens
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlinx.coroutines.delay

/** Las barras entre las que se elige. Cada una fija unos pocos valores de la isla; el resto se queda como esté. */
internal enum class IslandKind(@param:StringRes val title: Int, @param:StringRes val note: Int, val apply: (IslandTokens) -> IslandTokens) {
    Names(R.string.island_kind_names, R.string.island_kind_names_note, {
        it.copy(style = IslandStyle.Above, action = ActionPlace.Start, labels = true, height = 64f)
    }),
    Plain(R.string.island_kind_plain, R.string.island_kind_plain_note, {
        it.copy(style = IslandStyle.Above, action = ActionPlace.Round, labels = false, height = 58f)
    }),
    Nested(R.string.island_kind_nested, R.string.island_kind_nested_note, {
        it.copy(style = IslandStyle.Nested, action = ActionPlace.End, labels = false, height = 64f)
    }),
    Mitosis(R.string.island_kind_mitosis, R.string.island_kind_mitosis_note, {
        it.copy(style = IslandStyle.Mitosis, action = ActionPlace.End, labels = false, height = 58f)
    });

    companion object {
        /** A cuál se parece la isla de ahora, aunque se le haya cambiado algo después. */
        fun of(island: IslandTokens): IslandKind = when (island.style) {
            IslandStyle.Nested -> Nested
            IslandStyle.Mitosis -> Mitosis
            IslandStyle.Above -> if (island.action == ActionPlace.Round) Plain else Names
        }
    }
}

/** Las barras de navegación para elegir, cada una dibujada con las piezas de verdad. La elegida se puede tocar. */
@Composable
internal fun IslandKinds(tokens: DesignTokens, items: List<Destination>, update: ((DesignTokens) -> DesignTokens) -> Unit) {
    val chosen = IslandKind.of(tokens.island)
    Column(verticalArrangement = Arrangement.spacedBy(LionTheme.tokens.card.gap.dp)) {
        SectionTitle(stringResource(R.string.island_kind))
        IslandKind.entries.forEach { kind ->
            KindCard(kind, kind == chosen, tokens, items, { update { it.copy(island = kind.apply(it.island)) } }) {
                if (kind == IslandKind.Nested && kind == chosen) {
                    Hairline()
                    LionSwitchRow(
                        stringResource(R.string.island_wide), tokens.island.nestedWide,
                        { wide -> update { it.copy(island = it.island.copy(nestedWide = wide)) } }, subtitle = stringResource(R.string.island_wide_note)
                    )
                }
            }
        }
    }
}

@Composable
private fun KindCard(kind: IslandKind, chosen: Boolean, tokens: DesignTokens, items: List<Destination>, onChoose: () -> Unit, extra: @Composable () -> Unit) {
    val colors = LionTheme.colors
    LionCard(
        Modifier.fillMaxWidth()
            .then(if (chosen) Modifier.border(2.dp, colors.Primary, LionShapes.Card) else Modifier)
            .then(if (chosen) Modifier else Modifier.pressable(onChoose, role = Role.RadioButton, haptic = { tick() }))
            .semantics { selected = chosen }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(kind.title), style = LionType.title, color = colors.TextPrimary)
                Text(stringResource(kind.note), style = LionType.secondary, color = colors.TextSecondary)
            }
            if (chosen) Icon(UiIcons.Check, null, tint = colors.AccentText, modifier = Modifier.size(LionIcon.Large))
        }
        Demo(chosen, onChoose, tokens.copy(island = if (chosen) tokens.island else kind.apply(tokens.island)), items)
        extra()
    }
}

/** Una barra en pequeño. Al elegirla hace el recorrido de Inicio a Rutinas, y después se deja tocar. */
@Composable
private fun Demo(live: Boolean, onChoose: () -> Unit, tokens: DesignTokens, items: List<Destination>) {
    val section = items.firstOrNull { it.faces.isNotEmpty() } ?: Destination.Home
    val moves = LocalMotionEnabled.current
    var current by remember(section) { mutableStateOf(section) }
    var face by remember { mutableIntStateOf(1) }
    LaunchedEffect(live, section) {
        if (!live || !moves) return@LaunchedEffect
        current = Destination.Home
        face = 0
        delay(DemoPause)
        current = section
        delay(DemoPause)
        face = 1
    }
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDesignTokens provides tokens, LocalDensity provides Density(density.density * DemoScale, density.fontScale)) {
        Box(Modifier.fillMaxWidth().heightIn(min = (tokens.island.height + tokens.island.rowHeight + tokens.island.rowGap).dp).padding(vertical = LionSpace.x12), contentAlignment = Alignment.BottomCenter) {
            NavigationBars(
                items, current, isMenuOpen = false, onNavigate = { current = it; face = 0 }, onMenuClick = {}, hazeState = null,
                modifier = Modifier.clearAndSetSemantics {}, face = face, onFace = { face = it },
                action = if (current == section) QuickAction(stringResource(R.string.quick_new_feminine), UiIcons.Plus) {} else null
            )
            // Mientras no es la elegida, tocarla la elige
            if (!live) Box(Modifier.matchParentSize().clearAndSetSemantics {}.pressable(onChoose))
        }
    }
}

private const val DemoScale = 0.82f
private const val DemoPause = 700L
