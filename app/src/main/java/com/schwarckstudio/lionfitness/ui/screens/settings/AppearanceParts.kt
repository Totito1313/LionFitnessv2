package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.lionBackdrop
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.admin.EdgeOptions
import com.schwarckstudio.lionfitness.ui.theme.Accent
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn

/** Los ocho acentos, a la vista: se elige con un toque y la app entera cambia en el momento. */
@Composable
internal fun AccentPicker(selected: Accent, onSelect: (Accent) -> Unit) {
    val dark = LionTheme.isDark
    Column(Modifier.padding(top = LionSpace.x12, bottom = LionSpace.x10)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.settings_accent), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
            Text(selected.label, style = LionType.body, color = LionTheme.colors.TextSecondary)
        }
        Spacer(Modifier.height(LionSpace.x4))
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
            Accent.entries.forEach { accent ->
                val chosen = accent == selected
                val color = accent.color(dark)
                val size by animateDpAsState(if (chosen) 34.dp else 26.dp, LionTheme.tokens.motion.let { spring(it.popDamping, it.popStiffness) }, label = "accent")
                Box(
                    Modifier.weight(1f).height(LionSize.Large).pressable({ onSelect(accent) }, role = Role.RadioButton)
                        .semantics { contentDescription = accent.label; this.selected = chosen },
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(size).background(color, CircleShape), contentAlignment = Alignment.Center) {
                        if (chosen) Icon(UiIcons.Check, null, tint = contentColorOn(color), modifier = Modifier.size(LionIcon.Small))
                    }
                }
            }
        }
    }
}

/** Los fondos se eligen viéndolos, con el acento puesto y en marcha. */
@Composable
internal fun BackdropSheet(appearance: Appearance, onSelect: (Backdrop) -> Unit, onMoves: (Boolean) -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.settings_backdrop)) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            Backdrop.entries.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    row.forEach { BackdropOption(it, it == appearance.backdrop, { onSelect(it) }, Modifier.weight(1f)) }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(LionSpace.x8))
        LionSwitchRow(
            stringResource(R.string.settings_backdrop_moves), appearance.backdropMoves, onMoves,
            subtitle = stringResource(R.string.settings_backdrop_moves_note), enabled = appearance.backdrop != Backdrop.Clean
        )
    }
}

@Composable
private fun BackdropOption(style: Backdrop, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = LionTheme.colors
    Column(
        modifier.pressable(onClick, role = Role.RadioButton).semantics(mergeDescendants = true) { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        Box(
            Modifier.fillMaxWidth().height(116.dp).clip(LionShapes.Tile).lionBackdrop(colors.Primary, style = style)
                .border(if (selected) 2.dp else 1.dp, if (selected) colors.AccentText else colors.Hairline, LionShapes.Tile)
        )
        Text(
            style.label, style = LionType.secondary.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
            color = if (selected) colors.TextPrimary else colors.TextSecondary
        )
    }
}

/** El borde de lo que se desplaza, con una muestra de cada uno. */
@Composable
internal fun EdgeSheet(selected: EdgeStyle, onSelect: (EdgeStyle) -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.settings_edges), subtitle = stringResource(R.string.settings_edges_note)) {
        EdgeOptions(selected, onSelect)
    }
}
