package com.schwarckstudio.lionfitness.ui.components.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.schwarckstudio.lionfitness.ui.theme.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.HazeStyle

@Composable
fun LionInputDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    maxWords: Int = 30,
    hazeState: HazeState? = null
) {
    var text by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val wordCount by remember(text) {
        derivedStateOf { 
            if (text.isBlank()) 0 else text.trim().split("\\s+".toRegex()).size
        }
    }

    LaunchedEffect(wordCount) {
        isError = wordCount > maxWords
    }

    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(28.dp)
        val bgAlpha = if (LionTheme.blurEnabled && hazeState != null) 0.6f else 0.95f
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (LionTheme.blurEnabled && hazeState != null) {
                        Modifier.hazeChild(
                            state = hazeState,
                            shape = shape,
                            style = HazeStyle(
                                backgroundColor = LionTheme.colors.GlassBackground,
                                blurRadius = LionTheme.effects.blurMedium,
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
                    style = LionTypography.headlineSmall,
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = message,
                    style = LionTypography.bodyMedium,
                    color = LionTheme.colors.TextSecondary,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Motivo") },
                    supportingText = {
                        Text(
                            text = "$wordCount/$maxWords palabras",
                            color = if (isError) LionTheme.colors.Error else LionTheme.colors.TextSecondary
                        )
                    },
                    isError = isError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        errorContainerColor = Color.Transparent,
                        focusedBorderColor = LionTheme.colors.Primary,
                        unfocusedBorderColor = LionTheme.colors.InactiveColor,
                        errorBorderColor = LionTheme.colors.Error
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Spacing.xs))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    // Cancel Button
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LionTheme.colors.SurfaceVariant,
                            contentColor = LionTheme.colors.TextSecondary
                        )
                    ) {
                        Text(text = cancelText, style = LionTypography.labelLarge)
                    }

                    // Confirm Button
                    Button(
                        onClick = { 
                            if (!isError) {
                                onConfirm(text)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isError,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LionTheme.colors.Primary,
                            contentColor = LionTheme.colors.OnPrimary
                        )
                    ) {
                        Text(text = confirmText, style = LionTypography.labelLarge)
                    }
                }
            }
        }
    }
}
