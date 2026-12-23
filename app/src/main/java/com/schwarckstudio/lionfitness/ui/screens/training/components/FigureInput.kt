package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Una cifra grande que se escribe o se ajusta con − y +. [onStep] devuelve el texto nuevo. */
@Composable
internal fun FigureInput(
    label: String,
    text: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    lessDescription: String,
    moreDescription: String,
    canGoLower: Boolean,
    onType: (String) -> Unit,
    onStep: (direction: Int) -> String,
    modifier: Modifier = Modifier,
    error: Boolean = false,
    canGoHigher: Boolean = true,
    readOnly: Boolean = false,
    background: Color = LionTheme.colors.CardBackground
) {
    val colors = LionTheme.colors
    val draft = remember { NumberDraft(text) }
    var focused by remember { mutableStateOf(false) }
    val step = { direction: Int -> draft.put(onStep(direction)) }
    val edge by animateColorAsState(
        when {
            error -> colors.NegativeText.copy(alpha = 0.14f)
            focused -> colors.InfoText.copy(alpha = 0.12f)
            else -> background
        }, label = "figure"
    )
    val ink = if (error) colors.NegativeText else colors.TextPrimary
    val big = LionType.display.copy(textAlign = TextAlign.Center, color = ink)
    val long = LionType.figure

    Column(
        modifier = modifier
            .clip(LionShapes.Tile)
            .background(edge)
            .padding(LionSpace.x8),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(LionSpace.x4))
        Eyebrow(label, color = if (error) colors.NegativeText else colors.TextTertiary)
        NumberField(
            text, draft, label, { if (it.length > 5) long else big }, onType, Modifier.fillMaxWidth(), keyboardType, imeAction, readOnly, { focused = it }
        ) { isEmpty, style, inner ->
            Box(Modifier.fillMaxWidth().height(58.dp), contentAlignment = Alignment.Center) {
                if (isEmpty) Text("—", style = style, color = colors.TextTertiary.copy(alpha = 0.5f))
                inner()
            }
        }
        Spacer(Modifier.height(LionSpace.x6))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            StepButton(UiIcons.Minus, lessDescription, canGoLower, Modifier.weight(1f)) { step(-1) }
            StepButton(UiIcons.Plus, moreDescription, canGoHigher, Modifier.weight(1f)) { step(1) }
        }
    }
}

@Composable
private fun StepButton(icon: ImageVector, description: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color = LionTheme.colors.TextPrimary.copy(alpha = if (enabled) 1f else 0.3f)
    Box(
        modifier = modifier
            .pressable(onClick, enabled = enabled)
            .height(LionSize.Large)
            .clip(LionShapes.Pill)
            .background(LionTheme.colors.Cell)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(LionIcon.Row))
    }
}
