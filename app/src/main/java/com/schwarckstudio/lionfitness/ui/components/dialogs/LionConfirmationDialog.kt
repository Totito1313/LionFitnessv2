package com.schwarckstudio.lionfitness.ui.components.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild

@Composable
fun LionConfirmationDialog(
    title: String,
    message: String,
    confirmText: String = "Aceptar",
    cancelText: String = "Cancelar",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    hazeState: HazeState? = null
) {
    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(Radius.cornerMenu)
        val isBlurEnabled = LionTheme.blurEnabled
        val bgAlpha = if (isBlurEnabled) 0.5f else 1f

        Box(
            modifier = Modifier
                .width(320.dp) // Standard dialog width or customizable
                .shadow(
                    elevation = 8.dp,
                    shape = shape,
                    spotColor = LionTheme.colors.ShadowColor,
                    ambientColor = LionTheme.colors.ShadowColor
                )
                .clip(shape)
                .then(
                    if (isBlurEnabled && hazeState != null) {
                        Modifier.hazeChild(
                            state = hazeState,
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.fondoMenus,
                                blurRadius = 50.dp,
                                tints = emptyList()
                            )
                        )
                    } else Modifier
                )
                .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
                .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), shape)
                .padding(Spacing.lg)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    text = title,
                    style = LionTypography.headlineSmall, // Replaced h3
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                // Message
                Text(
                    text = message,
                    style = LionTypography.bodyMedium,
                    color = LionTheme.colors.TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(Spacing.xs))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    // Cancel Button
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = LionTheme.colors.TextSecondary
                        )
                    ) {
                        Text(text = cancelText, style = LionTypography.labelLarge)
                    }

                    // Confirm Button
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LionTheme.colors.Primary,
                            contentColor = Color.White // Usually white on primary
                        )
                    ) {
                        Text(text = confirmText, style = LionTypography.labelLarge)
                    }
                }
            }
        }
    }
}
