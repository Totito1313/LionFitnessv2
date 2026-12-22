package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.clockText

/**
 * El descanso, acoplado abajo: se ve de lejos y no tapa la serie que viene. Es oscuro en los dos
 * temas para que no se confunda con una tarjeta más.
 */
@Composable
fun RestDock(
    secondsLeft: Int,
    totalSeconds: Int,
    next: String?,
    onAddSeconds: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = LionShapes.Card
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(LionTheme.tokens.sheet.shadow.dp, shape, clip = false)
            .clip(shape)
            .background(LionTheme.colors.Dock)
            .padding(LionSpace.x16)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                Eyebrow(stringResource(R.string.train_rest), color = LionTheme.colors.OnDark.copy(alpha = 0.65f))
                Text(clockText(secondsLeft.toLong()), style = LionType.display, color = LionTheme.colors.OnDark)
            }
            Spacer(Modifier.weight(1f))
            if (next != null) {
                Column(Modifier.widthIn(max = 210.dp), horizontalAlignment = Alignment.End) {
                    Eyebrow(stringResource(R.string.train_next), color = LionTheme.colors.OnDark.copy(alpha = 0.65f))
                    Spacer(Modifier.height(LionSpace.x4))
                    Text(
                        text = next,
                        style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
                        color = LionTheme.colors.OnDark,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(LionSpace.x10))
        LionProgressBar(
            progress = if (totalSeconds > 0) secondsLeft / totalSeconds.toFloat() else 0f,
            color = LionTheme.colors.OnDark,
            track = LionTheme.colors.OnDark.copy(alpha = 0.18f),
            height = 4.dp
        )
        Spacer(Modifier.height(LionSpace.x14))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            DockButton(stringResource(R.string.train_rest_less), stringResource(R.string.train_rest_less_desc), Modifier.weight(1f)) { onAddSeconds(-15) }
            DockButton(stringResource(R.string.train_rest_more), stringResource(R.string.train_rest_more_desc), Modifier.weight(1f)) { onAddSeconds(15) }
            DockButton(stringResource(R.string.train_rest_skip), null, Modifier.weight(1.3f), filled = true, onClick = onSkip)
        }
    }
}

@Composable
private fun DockButton(text: String, description: String?, modifier: Modifier, filled: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .pressable(onClick)
            .height(LionSize.Large)
            .clip(LionShapes.Pill)
            .background(if (filled) LionTheme.colors.OnDark else LionTheme.colors.OnDark.copy(alpha = 0.14f))
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
            color = if (filled) LionTheme.colors.Ink else LionTheme.colors.OnDark,
            maxLines = 1
        )
    }
}
