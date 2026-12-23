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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.HueStops
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionColorPicker
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.lionBackdrop
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.admin.EdgeOptions
import com.schwarckstudio.lionfitness.ui.theme.Accent
import com.schwarckstudio.lionfitness.ui.theme.AccentReach
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalLionColors
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn
import com.schwarckstudio.lionfitness.ui.theme.toHsv
import com.schwarckstudio.lionfitness.ui.theme.visibleAsAccent
import com.schwarckstudio.lionfitness.ui.theme.withAccent

/** Los ocho acentos y el propio, a la vista: se elige con un toque y la app entera cambia en el momento. Debajo, hasta dónde llega. */
@Composable
internal fun AccentPicker(look: Appearance, onSelect: (Accent) -> Unit, onOwn: () -> Unit, onReach: (AccentReach) -> Unit) {
    val dark = LionTheme.isDark
    Column(Modifier.padding(top = LionSpace.x12, bottom = LionSpace.x14)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.settings_accent), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
            Text(look.accentLabel, style = LionType.body, color = LionTheme.colors.TextSecondary)
        }
        Spacer(Modifier.height(LionSpace.x4))
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
            Accent.entries.forEach { accent ->
                AccentDot(accent.label, accent.color(dark), look.ownAccent == null && accent == look.accent, { onSelect(accent) }, Modifier.weight(1f))
            }
            AccentDot(stringResource(R.string.settings_accent_own), look.ownAccent?.let { look.accentColor(dark) }, look.ownAccent != null, onOwn, Modifier.weight(1f))
        }
        Spacer(Modifier.height(LionSpace.x10))
        Text(stringResource(R.string.settings_accent_reach), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
        LionTabs(AccentReach.entries.map { it.label }, look.accentReach.ordinal, { onReach(AccentReach.entries[it]) }, Modifier.padding(vertical = LionSpace.x8))
        Text(look.accentReach.note, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}

/** Un acento. Sin [color] es el de «el que quieras»: un aro con todos los tonos y un «+». */
@Composable
internal fun AccentDot(label: String, color: Color?, chosen: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val size by animateDpAsState(if (chosen) 34.dp else 26.dp, LionTheme.tokens.motion.let { spring(it.popDamping, it.popStiffness) }, label = "accent")
    Box(
        modifier.height(LionSize.Large).pressable(onClick, role = Role.RadioButton).semantics { contentDescription = label; selected = chosen },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(size).then(if (color == null) Modifier.border(3.dp, Brush.sweepGradient(HueStops), CircleShape) else Modifier.background(color, CircleShape)),
            contentAlignment = Alignment.Center
        ) {
            if (color == null) Icon(UiIcons.Plus, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Tiny))
            else if (chosen) Icon(UiIcons.Check, null, tint = contentColorOn(color), modifier = Modifier.size(LionIcon.Small))
        }
    }
}

/** El acento que cada quien quiera, arrastrando un punto. Las piezas de muestra son las de verdad, con ese color puesto. */
@Composable
internal fun AccentSheet(look: Appearance, onPick: (Color) -> Unit, onDismiss: () -> Unit) {
    val dark = LionTheme.isDark
    var hsv by remember { mutableStateOf((look.ownAccent ?: look.accent.color(dark)).toHsv()) }
    val colors = LionTheme.colors
    LionSheet(onDismiss, title = stringResource(R.string.settings_accent_own)) {
        LionColorPicker(hsv, { hsv = it })
        Spacer(Modifier.height(LionSpace.x18))
        CompositionLocalProvider(LocalLionColors provides remember(hsv, colors) { colors.withAccent(hsv.toColor().visibleAsAccent(dark)) }) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12), verticalAlignment = Alignment.CenterVertically) {
                IconCircle(UiIcons.Play, color = LionTheme.colors.OnPrimary, background = LionTheme.colors.Primary)
                LionTag(stringResource(R.string.settings_accent_sample), color = LionTheme.colors.AccentText, icon = UiIcons.Flame)
                LionProgressBar(0.62f, Modifier.weight(1f), color = LionTheme.colors.Primary)
            }
            Text(
                stringResource(R.string.settings_accent_note), Modifier.padding(vertical = LionSpace.x14), style = LionType.secondary,
                color = LionTheme.colors.TextSecondary
            )
            LionButton(stringResource(R.string.settings_accent_use), { onPick(hsv.toColor()); onDismiss() }, Modifier.fillMaxWidth(), icon = UiIcons.Check)
        }
    }
}

/** Los fondos se eligen viéndolos, con el acento puesto y en marcha. */
@Composable
internal fun BackdropSheet(appearance: Appearance, onSelect: (Backdrop) -> Unit, onMoves: (Boolean) -> Unit, onTrains: (Boolean) -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.settings_backdrop), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll()) { BackdropPicker(appearance.backdrop, onSelect) }
        Spacer(Modifier.height(LionSpace.x8))
        BackdropSwitches(appearance, onMoves, onTrains)
    }
}

/** Si el fondo se mueve por la app y si acompaña al entrenamiento: una cosa no obliga a la otra. */
@Composable
internal fun BackdropSwitches(appearance: Appearance, onMoves: (Boolean) -> Unit, onTrains: (Boolean) -> Unit) {
    val hasBackdrop = appearance.backdrop != Backdrop.Clean
    LionSwitchRow(
        stringResource(R.string.settings_backdrop_moves), appearance.backdropMoves, onMoves, subtitle = stringResource(R.string.settings_backdrop_moves_note), enabled = hasBackdrop
    )
    LionSwitchRow(
        stringResource(R.string.settings_backdrop_trains), appearance.backdropTrains, onTrains, subtitle = stringResource(R.string.settings_backdrop_trains_note), enabled = hasBackdrop
    )
}

/** Primero los que ocupan solo la parte de arriba y después los de pantalla completa. */
@Composable
internal fun BackdropPicker(selected: Backdrop, onSelect: (Backdrop) -> Unit) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Backdrop.entries.partition { !it.fullScreen }.toList().forEach { group ->
            Eyebrow(stringResource(if (group.first().fullScreen) R.string.settings_backdrop_full else R.string.settings_backdrop_top))
            group.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    row.forEach { BackdropOption(it, it == selected, { onSelect(it) }, Modifier.weight(1f)) }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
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
            Modifier.fillMaxWidth().height(if (style.fullScreen) 164.dp else 116.dp).clip(LionShapes.Tile).lionBackdrop(colors.Primary, style = style)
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
