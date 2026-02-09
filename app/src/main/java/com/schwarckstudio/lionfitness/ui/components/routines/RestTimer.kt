package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import kotlinx.coroutines.delay

/**
 * RestTimer - Inline card with countdown timer for rest between sets.
 * 
 * Features:
 * - Blue gradient background
 * - Circular progress indicator
 * - Digital time display (mm:ss)
 * - +15s/-15s adjustment buttons
 * - Play/Pause and Reset controls
 * - Auto-starts when shown
 */
@Composable
fun RestTimer(
    initialSeconds: Int,
    modifier: Modifier = Modifier,
    onTimerComplete: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    var remainingSeconds by remember { mutableIntStateOf(initialSeconds) }
    var totalSeconds by remember { mutableIntStateOf(initialSeconds) }
    var isRunning by remember { mutableStateOf(true) }
    
    // Timer countdown logic
    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        } else if (remainingSeconds == 0 && isRunning) {
            onTimerComplete()
            isRunning = false
        }
    }
    
    val progress by animateFloatAsState(
        targetValue = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "timerProgress"
    )
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LionTheme.radius.lg))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        LionTheme.colors.AccentBlue,
                        LionTheme.colors.AccentBlue.copy(alpha = 0.8f)
                    )
                )
            )
            .padding(LionTheme.spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Timer display with circular progress
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm)
            ) {
                // Circular progress
                CircularTimerProgress(
                    progress = progress,
                    size = 56.dp,
                    strokeWidth = 4.dp
                )
                
                // Time text
                Column {
                    Text(
                        text = "Descanso",
                        style = LionTypography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = formatTime(remainingSeconds),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            
            // Right: Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.xs)
            ) {
                // -15s button
                TimerButton(
                    onClick = { 
                        remainingSeconds = (remainingSeconds - 15).coerceAtLeast(0)
                    }
                ) {
                    Text(
                        text = "-15",
                        style = LionTypography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = LionTheme.colors.AccentBlue
                    )
                }
                
                // +15s button
                TimerButton(
                    onClick = { 
                        remainingSeconds += 15
                        totalSeconds = remainingSeconds.coerceAtLeast(totalSeconds)
                    }
                ) {
                    Text(
                        text = "+15",
                        style = LionTypography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = LionTheme.colors.AccentBlue
                    )
                }
                
                Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
                
                // Play/Pause button
                TimerButton(
                    onClick = { isRunning = !isRunning },
                    size = 40.dp
                ) {
                    Icon(
                        imageVector = if (isRunning) SamsungIcons.Stop else SamsungIcons.Play,
                        contentDescription = if (isRunning) "Pausar" else "Reanudar",
                        tint = LionTheme.colors.AccentBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                // Close button
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = SamsungIcons.Delete,
                        contentDescription = "Cerrar",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Circular timer progress indicator.
 */
@Composable
private fun CircularTimerProgress(
    progress: Float,
    size: Dp,
    strokeWidth: Dp
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            // Background circle
            drawArc(
                color = Color.White.copy(alpha = 0.2f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
            
            // Progress arc
            drawArc(
                color = Color.White,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Small circular button for timer controls.
 */
@Composable
private fun TimerButton(
    onClick: () -> Unit,
    size: Dp = 36.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(size - 8.dp)
        ) {
            content()
        }
    }
}

/**
 * Formats seconds into mm:ss format.
 */
private fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%d:%02d".format(mins, secs)
}

// TODO: Add haptic feedback when timer completes
// TODO: Add sound notification option
