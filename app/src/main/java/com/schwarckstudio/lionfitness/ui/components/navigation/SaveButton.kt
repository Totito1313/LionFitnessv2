package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild

@Composable
fun SaveButton(
    onClick: () -> Unit,
    hazeState: HazeState? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, label = "scale")

    val isBlurEnabled = LionTheme.blurEnabled
    val bgAlpha = if (isBlurEnabled) 0.8f else 1f

    Box(
        modifier = modifier
            .scale(scale)
            .advancedShadow(
                color = LionTheme.colors.AccentBlue,
                alpha = 0.3f,
                cornersRadius = 25.dp,
                shadowBlurRadius = 15.dp,
                offsetY = 3.dp
            )
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(25.dp))
                .then(
                    if (hazeState != null && isBlurEnabled) {
                        Modifier.hazeChild(
                            state = hazeState,
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.AccentBlue.copy(alpha = 0.1f), 
                                blurRadius = 30.dp,
                                tint = null
                            )
                        )
                    } else Modifier
                )
                .background(LionTheme.colors.AccentBlue.copy(alpha = 0.15f)) // Fondo suave azulado
                .border(1.dp, LionTheme.colors.AccentBlue.copy(alpha = 0.3f), RoundedCornerShape(25.dp))
                .bounceClick(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.common_save),
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = LionTheme.colors.AccentBlue
            )
        }
    }
}
