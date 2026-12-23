package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/**
 * Una fila de lista con forma de píldora que, al tocarla, se abre y enseña lo suyo sin salir de la lista. [header] es lo que se ve
 * siempre, casi siempre un [PillHeader].
 */
@Composable
fun LionPill(open: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, header: @Composable RowScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val motion = LionTheme.tokens.motion
    val state = stringResource(if (open) R.string.kit_open else R.string.kit_closed)
    LionCard(modifier.fillMaxWidth().touchable(onToggle), shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x12)) {
        Row(
            Modifier.fillMaxWidth().pressable(onToggle, scaleDown = motion.pressWide, onLongClick = onToggle, onClickLabel = stringResource(if (open) R.string.plan_collapse else R.string.plan_expand))
                .semantics(mergeDescendants = true) { stateDescription = state }.heightIn(min = LionSize.Thumb).padding(end = LionSpace.x6),
            verticalAlignment = Alignment.CenterVertically, content = header
        )
        AnimatedVisibility(
            open,
            enter = expandVertically(spring(motion.slideDamping, motion.slideStiffness)) + fadeIn(tween(motion.short)),
            exit = shrinkVertically(tween(motion.short, easing = LionEasing)) + fadeOut(tween(motion.quick))
        ) { Column(Modifier.fillMaxWidth().padding(top = LionSpace.x12), content = content) }
    }
}

/**
 * Toda la tarjeta responde al dedo, no solo su encabezado: un toque o mantenerla. Lo que lleve botón propio se queda con el suyo, y
 * el lector de pantalla sigue teniendo un solo botón, el encabezado.
 */
@Composable
private fun Modifier.touchable(onTouch: () -> Unit): Modifier {
    val touch by rememberUpdatedState(onTouch)
    val haptics = rememberLionHaptics()
    return pointerInput(Unit) {
        val act = { _: Offset -> haptics.tick(); touch() }
        detectTapGestures(onLongPress = act, onTap = act)
    }
}

/** Una píldora que no se abre: lleva a otra parte o, sin [onClick], solo cuenta algo. */
@Composable
fun LionPill(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, header: @Composable RowScope.() -> Unit) {
    LionCard(modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x12), onClick = onClick) {
        Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Thumb).padding(end = LionSpace.x6), verticalAlignment = Alignment.CenterVertically, content = header)
    }
}

/** Lo que lleva una píldora: el círculo, qué es, y a la derecha su cifra con una nota debajo. */
@Composable
fun RowScope.PillHeader(
    title: String, subtitle: String?, value: String? = null, note: String? = null, noteColor: Color = LionTheme.colors.TextSecondary,
    trailing: @Composable (RowScope.() -> Unit)? = null, leading: @Composable () -> Unit
) {
    leading()
    Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
        PillTitle(title)
        if (!subtitle.isNullOrBlank()) Text(subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    if (value != null) Column(horizontalAlignment = Alignment.End) {
        Text(value, style = LionType.number, color = LionTheme.colors.TextPrimary, maxLines = 1)
        if (note != null) Text(note, style = LionType.secondary.copy(fontWeight = FontWeight.Medium), color = noteColor, textAlign = TextAlign.End, maxLines = 1)
    }
    trailing?.invoke(this)
}

@Composable
fun PillTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, LionTheme.colors.TextPrimary, style = LionType.title, maxLines = 1, overflow = TextOverflow.Ellipsis)

/** La flecha que dice que algo se abre y da media vuelta al abrirse. Va dentro de lo que se toca: no se toca ella. */
@Composable
fun OpenArrow(open: Boolean, modifier: Modifier = Modifier) {
    val motion = LionTheme.tokens.motion
    val turn by animateFloatAsState(if (open) 180f else 0f, spring(motion.slideDamping, motion.slideStiffness), label = "openArrow")
    Icon(UiIcons.ChevronDown, null, tint = LionTheme.colors.TextTertiary, modifier = modifier.size(LionIcon.Row).rotate(turn))
}

/** El rótulo de una parte de la lista y, a la derecha, cuántos hay o de dónde salen. */
@Composable
fun ListLabel(text: String, modifier: Modifier = Modifier, note: String? = null) {
    Row(modifier.fillMaxWidth().padding(horizontal = LionSpace.x12), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Text(text, Modifier.weight(1f).semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
        if (note != null) Text(note, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
