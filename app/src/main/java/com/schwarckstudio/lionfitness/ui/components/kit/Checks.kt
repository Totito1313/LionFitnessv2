package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.allChosen
import com.schwarckstudio.lionfitness.domain.logic.toggled
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn

/** La casilla: se llena del acento y la marca salta. A medias ([ToggleableState.Indeterminate]) lleva una raya. Solo se dibuja; responde su fila. */
@Composable
fun LionCheckbox(state: ToggleableState, modifier: Modifier = Modifier, error: Boolean = false, source: InteractionSource? = null) {
    val tokens = LionTheme.tokens.check
    Mark(state != ToggleableState.Off, RoundedCornerShape(tokens.radius.dp), error, source, modifier, filled = true) { ink, size ->
        if (state == ToggleableState.Indeterminate) Box(Modifier.width(size * 0.5f).height(tokens.stroke.dp * 1.2f).background(ink, LionShapes.Pill))
        else Icon(UiIcons.Check, null, tint = ink, modifier = Modifier.size(size * 0.72f))
    }
}

/** El círculo de una sola opción: el punto crece desde el centro. Solo se dibuja; responde su fila. */
@Composable
fun LionRadio(selected: Boolean, modifier: Modifier = Modifier, error: Boolean = false, source: InteractionSource? = null) {
    Mark(selected, CircleShape, error, source, modifier, filled = false) { ink, size -> Box(Modifier.size(size * 0.46f).background(ink, CircleShape)) }
}

@Composable
private fun Mark(
    on: Boolean, shape: Shape, error: Boolean, source: InteractionSource?, modifier: Modifier, filled: Boolean, mark: @Composable (Color, Dp) -> Unit
) {
    val colors = LionTheme.colors
    val tokens = LionTheme.tokens.check
    val motion = LionTheme.tokens.motion
    val accent = if (error) colors.NegativeText else if (filled) colors.Primary else colors.AccentText
    val edge by animateColorAsState(if (on || error) accent else colors.TextTertiary, tween(motion.short), label = "markEdge")
    val fill by animateColorAsState(accent.copy(alpha = if (on && filled) 1f else 0f), tween(motion.short), label = "markFill")
    val shown by animateFloatAsState(if (on) 1f else 0f, tween(motion.short), label = "markShown")
    val grown by animateFloatAsState(if (on) 1f else tokens.from, spring(motion.popDamping, motion.popStiffness), label = "markGrown")
    // La raya y la marca no se borran al apagarse: se van con el fundido
    var last by remember { mutableStateOf(mark) }
    if (on) last = mark
    Box(
        modifier.then(if (source == null) Modifier else Modifier.pressBounce(source)).size(tokens.size.dp).clip(shape).background(fill).border(tokens.stroke.dp, edge, shape),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.graphicsLayer { alpha = shown; scaleX = grown; scaleY = grown }) { last(if (filled) contentColorOn(accent) else accent, tokens.size.dp) }
    }
}

/** Una fila con su casilla. Responde entera. Para encender o apagar algo que pasa al momento, [LionSwitchRow]. */
@Composable
fun LionCheckRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    error: Boolean = false
) = CheckRow(title, ToggleableState(checked), { onCheckedChange(!checked) }, modifier, subtitle, enabled, error)

@Composable
private fun CheckRow(title: String, state: ToggleableState, onClick: () -> Unit, modifier: Modifier, subtitle: String?, enabled: Boolean, error: Boolean) {
    val haptics = rememberLionHaptics()
    val source = remember { MutableInteractionSource() }
    ChoiceRow(
        title, subtitle, enabled, error,
        modifier.triStateToggleable(state, source, null, enabled, Role.Checkbox) { haptics.toggle(state != ToggleableState.On); onClick() }
    ) { LionCheckbox(state, error = error, source = source) }
}

/** Una de varias opciones, de las que solo vale una. */
@Composable
fun LionRadioRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    error: Boolean = false
) {
    val haptics = rememberLionHaptics()
    val source = remember { MutableInteractionSource() }
    ChoiceRow(title, subtitle, enabled, error, modifier.selectable(selected, source, null, enabled, Role.RadioButton) { if (!selected) haptics.tick(); onClick() }) {
        LionRadio(selected, error = error, source = source)
    }
}

@Composable
private fun ChoiceRow(title: String, subtitle: String?, enabled: Boolean, error: Boolean, modifier: Modifier, mark: @Composable () -> Unit) {
    Row(
        modifier.alpha(if (enabled) 1f else 0.5f).fillMaxWidth().heightIn(min = LionSpace.touch).padding(vertical = LionSpace.x6),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        mark()
        Column(Modifier.weight(1f)) {
            Text(title, style = LionType.body.copy(fontWeight = FontWeight.Medium), color = if (error) LionTheme.colors.NegativeText else LionTheme.colors.TextPrimary)
            if (subtitle != null) Text(subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
    }
}

/** Varias casillas. Con [all], una arriba las marca o las quita todas, y se queda a medias si solo hay algunas. [error] dice qué falta. */
@Composable
fun LionCheckGroup(options: List<String>, chosen: Set<Int>, onChange: (Set<Int>) -> Unit, modifier: Modifier = Modifier, all: String? = null, error: String? = null) {
    Column(modifier) {
        if (all != null) {
            val state = when (allChosen(chosen.size, options.size)) {
                true -> ToggleableState.On
                false -> ToggleableState.Off
                null -> ToggleableState.Indeterminate
            }
            CheckRow(all, state, { onChange(if (state == ToggleableState.On) emptySet() else options.indices.toSet()) }, Modifier, null, enabled = true, error = false)
            Hairline()
        }
        options.forEachIndexed { index, it ->
            LionCheckRow(it, index in chosen, { onChange(toggled(chosen, index, multiple = true, required = false)) }, error = error != null)
        }
        ChoiceError(error)
    }
}

/** Varias opciones de las que se elige una. */
@Composable
fun LionRadioGroup(options: List<String>, chosen: Int?, onChoose: (Int) -> Unit, modifier: Modifier = Modifier, error: String? = null) {
    Column(modifier.selectableGroup()) {
        options.forEachIndexed { index, it -> LionRadioRow(it, index == chosen, { onChoose(index) }, error = error != null) }
        ChoiceError(error)
    }
}

@Composable
private fun ChoiceError(error: String?) {
    if (error != null) Text(error, Modifier.padding(top = LionSpace.x4), style = LionType.caption, color = LionTheme.colors.NegativeText)
}
