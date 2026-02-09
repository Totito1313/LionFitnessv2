package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import kotlinx.coroutines.delay

@Composable
fun RestTimer(
    initialSeconds: Int,
    onClose: () -> Unit,
    onFinish: () -> Unit
) {
    var seconds by remember { mutableStateOf(initialSeconds) }
    var totalSeconds by remember { mutableStateOf(initialSeconds) }
    var isRunning by remember { mutableStateOf(true) }

    LaunchedEffect(isRunning, seconds) {
        if (isRunning && seconds > 0) {
            delay(1000L)
            seconds -= 1
            if (seconds == 0) {
                isRunning = false
                onFinish()
            }
        }
    }

    val progress = if (totalSeconds > 0) (totalSeconds - seconds).toFloat() / totalSeconds else 1f
    
    // Gradient Background
    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0381FE), // Blue start
            Color(0xFF0066CC)  // Blue end
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LionTheme.spacing.md, vertical = LionTheme.spacing.sm)
            .clip(RoundedCornerShape(LionTheme.radius.xl))
            .background(gradientBrush)
            .padding(LionTheme.spacing.md)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rest Timer",
                    style = LionTypography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(28.dp).background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(LionTheme.spacing.sm))

            // Content
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.md)) {
                    // Circular Progress
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgress(
                            progress = 1f - progress, // Invert to show remaining or elapsed? React shows elapsed strokeDashoffset...
                            // React: circumference - (progress/100) * circumference. So it shrinks.
                            // If progress is (total-current)/total, it goes from 0 to 1.
                            // React logic: progress = ...
                            // Wait, React: strokeDashoffset = circumference - (progress/100) * circumference
                            // If start: progress = 0. Offset = C. Circle empty? No, usually empty.
                            // Let's stick to simple: Filling up or emptying down.
                            // React visual implies emptying.
                            modifier = Modifier.size(64.dp),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.15f)
                        )
                        Text(
                            text = formatTime(seconds.toLong()),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    // Controls (+/-)
                    Column(verticalArrangement = Arrangement.spacedBy(LionTheme.spacing.xs)) {
                        TimeAdjustButton(icon = Icons.Default.Add, label = "15s") {
                            totalSeconds = maxOf(10, totalSeconds + 15)
                            seconds += 15
                        }
                        TimeAdjustButton(icon = Icons.Default.Remove, label = "15s") {
                            totalSeconds = maxOf(10, totalSeconds - 15)
                            seconds = maxOf(0, seconds - 15)
                        }
                    }
                }

                // Main Actions
                Row(horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm)) {
                    IconButton(
                        onClick = { 
                            seconds = totalSeconds
                            isRunning = true
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, "Reset", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    
                    Button(
                        onClick = { isRunning = !isRunning },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0381FE)
                        ),
                        shape = CircleShape,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = if (seconds == 0) "Done" else if (isRunning) "Pause" else "Resume",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    trackColor: Color = Color.White.copy(alpha = 0.2f),
    strokeWidth: Float = 6f
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1000, easing = androidx.compose.animation.core.LinearEasing),
        label = "progress"
    )

    Canvas(modifier = modifier) {
        val size = size.minDimension
        val radius = (size - strokeWidth) / 2
        
        drawCircle(
            color = trackColor,
            radius = radius,
            style = Stroke(width = strokeWidth.dp.toPx())
        )
        
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress,
            useCenter = false,
            style = Stroke(width = strokeWidth.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun TimeAdjustButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.1f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(12.dp))
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

private fun formatTime(seconds: Long): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%d:%02d", minutes, secs)
}
