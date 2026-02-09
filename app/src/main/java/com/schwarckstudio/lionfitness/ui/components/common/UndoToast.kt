package com.schwarckstudio.lionfitness.ui.components.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import kotlinx.coroutines.delay

/**
 * UndoToast - Snackbar with undo action and auto-dismiss progress bar.
 * 
 * Features:
 * - Dark surface background
 * - Message label + "Undo" button
 * - Progress bar showing time remaining before auto-dismiss
 * - 4 second default auto-dismiss duration
 * 
 * Used for:
 * - Remove Exercise
 * - Remove Set
 * - Other undoable actions
 */
@Composable
fun UndoToast(
    message: String,
    isVisible: Boolean,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Long = 4000L
) {
    var progress by remember { mutableFloatStateOf(1f) }
    var dismissed by remember { mutableStateOf(false) }
    
    // Countdown and auto-dismiss
    LaunchedEffect(isVisible) {
        if (isVisible) {
            dismissed = false
            progress = 1f
            val stepMs = 50L
            val steps = durationMs / stepMs
            
            repeat(steps.toInt()) {
                if (dismissed) return@LaunchedEffect
                delay(stepMs)
                progress = 1f - ((it + 1).toFloat() / steps.toFloat())
            }
            
            if (!dismissed) {
                onDismiss()
            }
        }
    }
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 50),
        label = "undoProgress"
    )
    
    AnimatedVisibility(
        visible = isVisible && !dismissed,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LionTheme.spacing.md)
                .padding(bottom = LionTheme.spacing.lg)
                .clip(RoundedCornerShape(LionTheme.radius.md))
                .background(LionTheme.colors.TextPrimary.copy(alpha = 0.95f))
        ) {
            Column {
                // Content row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = LionTheme.spacing.md)
                        .padding(top = LionTheme.spacing.sm, bottom = LionTheme.spacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message,
                        style = LionTypography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    
                    TextButton(
                        onClick = {
                            dismissed = true
                            onUndo()
                        }
                    ) {
                        Text(
                            text = "Deshacer",
                            style = LionTypography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = LionTheme.colors.Primary
                        )
                    }
                }
                
                // Progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(3.dp)
                            .background(LionTheme.colors.Primary)
                    )
                }
            }
        }
    }
}

/**
 * State holder for managing UndoToast visibility and actions.
 */
data class UndoAction<T>(
    val message: String,
    val item: T,
    val onUndo: (T) -> Unit
)

/**
 * Convenience composable for showing an UndoToast at the bottom of a screen.
 * Should be placed in a Box with Alignment.BottomCenter.
 */
@Composable
fun <T> UndoToastHost(
    undoAction: UndoAction<T>?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    UndoToast(
        message = undoAction?.message ?: "",
        isVisible = undoAction != null,
        onUndo = {
            undoAction?.let { action ->
                action.onUndo(action.item)
            }
            onDismiss()
        },
        onDismiss = onDismiss,
        modifier = modifier
    )
}

// TODO: Add haptic feedback on undo action
