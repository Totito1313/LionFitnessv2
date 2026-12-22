package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

private val Inset = 2.dp
private val Stretch = 4.dp

/**
 * El interruptor: una píldora que corre por su pista y se estira mientras se presiona. Solo se dibuja; quien
 * responde al toque es la fila entera, con [switchRow] y la misma [source].
 */
@Composable
fun LionSwitch(checked: Boolean, source: InteractionSource, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = LionTheme.colors
    val trackWidth = LionTheme.tokens.toggle.switchWidth.dp
    val trackHeight = LionTheme.tokens.toggle.switchHeight.dp
    val thumbHeight = trackHeight - Inset * 2
    val thumbWidth = thumbHeight * 1.5f
    val pressed by source.collectIsPressedAsState()
    val stretch = if (pressed && enabled) Stretch else 0.dp
    val width by animateDpAsState(thumbWidth + stretch, spring(LionTheme.tokens.motion.slideDamping, LionTheme.tokens.motion.slideStiffness), label = "thumbWidth")
    // Encendido se estira hacia adentro: el borde derecho no se mueve
    val x by animateDpAsState(if (checked) trackWidth - Inset * 2 - thumbWidth - stretch else 0.dp, spring(LionTheme.tokens.motion.slideDamping, LionTheme.tokens.motion.slideStiffness), label = "thumb")
    val track by animateColorAsState(if (checked) colors.Primary else colors.Neutral, tween(LionTheme.tokens.motion.short), label = "track")
    val thumb by animateColorAsState(if (checked) colors.OnPrimary else colors.Thumb, tween(LionTheme.tokens.motion.short), label = "thumbColor")
    Box(
        modifier.alpha(if (enabled) 1f else 0.5f).size(trackWidth, trackHeight).clip(LionShapes.Pill).background(track)
            .focusRing(source, LionShapes.Pill).padding(Inset),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier.offset(x = x).size(width, thumbHeight).shadow(if (checked) 2.dp else 1.dp, LionShapes.Pill).background(thumb, LionShapes.Pill)
        )
    }
}

/** La fila entera es el interruptor: el lector de pantalla dice su rótulo con su estado, y responde en todo su ancho. */
@Composable
fun Modifier.switchRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    source: MutableInteractionSource = remember { MutableInteractionSource() },
    enabled: Boolean = true
): Modifier {
    val haptics = rememberLionHaptics()
    return toggleable(checked, source, indication = null, enabled = enabled, role = Role.Switch) {
        haptics.toggle(it)
        onCheckedChange(it)
    }
}
