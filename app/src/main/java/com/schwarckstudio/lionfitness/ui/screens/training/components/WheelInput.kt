package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import kotlin.math.abs

/** Lo que hay que mover el dedo para pasar a la cifra siguiente. */
private val Notch = 34.dp

/**
 * Una cifra como en una rueda: encima, la anterior; debajo, la siguiente. Se tocan, se arrastra o se escribe, que con las manos
 * cansadas cada uno acierta con lo suyo. [less] y [more] son lo que saldría, o null si por ahí no hay nada. [onStep] devuelve lo que quedó.
 */
@Composable
internal fun WheelInput(
    label: String, unit: String, text: String, less: String?, more: String?, lessDescription: String, moreDescription: String,
    keyboardType: KeyboardType, imeAction: ImeAction, onType: (String) -> Unit, onStep: (direction: Int) -> String, modifier: Modifier = Modifier,
    error: Boolean = false, readOnly: Boolean = false
) {
    val colors = LionTheme.colors
    val haptics = rememberLionHaptics()
    val draft = remember { NumberDraft(text) }
    var focused by remember { mutableStateOf(false) }
    val step by rememberUpdatedState { direction: Int -> draft.put(onStep(direction)) }
    val canLess by rememberUpdatedState(less != null)
    val canMore by rememberUpdatedState(more != null)
    val notch = with(LocalDensity.current) { Notch.toPx() }
    val moved = remember { floatArrayOf(0f) }
    val drag = rememberDraggableState { delta ->
        moved[0] += delta
        // La de abajo es la mayor: subirla con el dedo es sumar
        while (abs(moved[0]) >= notch) {
            val direction = if (moved[0] < 0) 1 else -1
            moved[0] += direction * notch
            if (if (direction > 0) canMore else canLess) {
                haptics.step()
                step(direction)
            }
        }
    }
    val fill by animateColorAsState(if (error) colors.NegativeText.copy(alpha = 0.14f) else if (focused) colors.InfoText.copy(alpha = 0.14f) else colors.Cell, label = "wheel")
    val big = LionType.display.copy(textAlign = TextAlign.Center, color = if (error) colors.NegativeText else colors.TextPrimary)
    val long = LionType.figure.copy(textAlign = TextAlign.Center, color = big.color)
    Column(
        modifier.draggable(drag, Orientation.Vertical, enabled = !readOnly && !focused, onDragStarted = { moved[0] = 0f }), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Neighbour(less, lessDescription) { step(-1) }
        NumberField(
            text, draft, label, { if (it.length > 5) long else big }, onType, Modifier.fillMaxWidth(), keyboardType, imeAction, readOnly, { focused = it }
        ) { isEmpty, style, inner ->
            Row(
                Modifier.fillMaxWidth().height(LionSize.Row).clip(LionShapes.Card).background(fill).padding(horizontal = LionSpace.x10),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4, Alignment.CenterHorizontally)
            ) {
                Box(Modifier.width(IntrinsicSize.Min).weight(1f, fill = false), contentAlignment = Alignment.Center) {
                    if (isEmpty) Text("—", style = style, color = colors.TextTertiary.copy(alpha = 0.6f), maxLines = 1)
                    inner()
                }
                Text(unit, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.TextSecondary, maxLines = 1)
            }
        }
        Neighbour(more, moreDescription) { step(1) }
    }
}

@Composable
private fun Neighbour(text: String?, description: String, onTap: () -> Unit) {
    if (text == null) return Spacer(Modifier.height(LionSize.Medium))
    Box(
        Modifier.fillMaxWidth().pressable(onTap, haptic = { step() }).height(LionSize.Medium).semantics { contentDescription = "$description, $text" }, contentAlignment = Alignment.Center
    ) { Text(text, Modifier.clearAndSetSemantics { }, LionTheme.colors.TextTertiary, style = LionType.section, maxLines = 1) }
}
