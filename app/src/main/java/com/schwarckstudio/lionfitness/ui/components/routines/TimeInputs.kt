package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import kotlinx.coroutines.delay

/**
 * TimeInput - A time picker/input for duration-based fields.
 * 
 * Displays time in MM:SS format and allows editing via:
 * - Direct text input
 * - +/- 15s buttons (optional)
 * 
 * @param durationSeconds Current duration in seconds
 * @param onDurationChange Callback when duration changes
 * @param isEditable Whether input is editable
 * @param showAdjustButtons Show +15s/-15s buttons
 */
@Composable
fun TimeInput(
    durationSeconds: Int,
    onDurationChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isEditable: Boolean = true,
    showAdjustButtons: Boolean = false,
    width: Dp = 80.dp
) {
    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    var textValue by remember(durationSeconds) { 
        mutableStateOf(String.format("%02d:%02d", minutes, seconds))
    }
    
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Minus button
        if (showAdjustButtons && isEditable) {
            AdjustButton(
                icon = { Text("-15", style = LionTypography.labelSmall, color = LionTheme.colors.TextSecondary) },
                onClick = { onDurationChange((durationSeconds - 15).coerceAtLeast(0)) }
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        
        // Time display/input
        Box(
            modifier = Modifier
                .width(width)
                .height(36.dp)
                .clip(RoundedCornerShape(LionTheme.radius.sm))
                .background(LionTheme.colors.SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (isEditable) {
                BasicTextField(
                    value = textValue,
                    onValueChange = { newValue ->
                        // Allow only digits and colon
                        val filtered = newValue.filter { it.isDigit() || it == ':' }
                        if (filtered.length <= 5) {
                            textValue = filtered
                            // Try to parse MM:SS
                            parseTimeString(filtered)?.let { seconds ->
                                onDurationChange(seconds)
                            }
                        }
                    },
                    textStyle = LionTypography.bodyMedium.copy(
                        color = LionTheme.colors.TextPrimary,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(LionTheme.colors.Primary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    decorationBox = { innerTextField ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            innerTextField()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = textValue,
                    style = LionTypography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        // Plus button
        if (showAdjustButtons && isEditable) {
            Spacer(modifier = Modifier.width(4.dp))
            AdjustButton(
                icon = { Text("+15", style = LionTypography.labelSmall, color = LionTheme.colors.AccentBlue) },
                onClick = { onDurationChange(durationSeconds + 15) }
            )
        }
    }
}

/**
 * DistanceInput - An input for distance-based fields.
 * 
 * @param distanceMeters Distance in meters (or km if > 1000)
 * @param onDistanceChange Callback when distance changes
 * @param isEditable Whether input is editable
 * @param showUnit Show "km" or "m" suffix
 */
@Composable
fun DistanceInput(
    distanceMeters: Double,
    onDistanceChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    isEditable: Boolean = true,
    width: Dp = 70.dp
) {
    // Display in km if >= 1000m, otherwise meters
    val (displayValue, unit) = if (distanceMeters >= 1000) {
        Pair(String.format("%.2f", distanceMeters / 1000), "km")
    } else {
        Pair(distanceMeters.toInt().toString(), "m")
    }
    
    var textValue by remember(distanceMeters) { mutableStateOf(displayValue) }
    
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(36.dp)
                .clip(RoundedCornerShape(LionTheme.radius.sm))
                .background(LionTheme.colors.SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (isEditable) {
                BasicTextField(
                    value = textValue,
                    onValueChange = { newValue ->
                        // Allow digits and decimal point
                        val filtered = newValue.filter { it.isDigit() || it == '.' }
                        textValue = filtered
                        filtered.toDoubleOrNull()?.let { value ->
                            // Convert back to meters if displaying in km
                            val meters = if (unit == "km") value * 1000 else value
                            onDistanceChange(meters)
                        }
                    },
                    textStyle = LionTypography.bodyMedium.copy(
                        color = LionTheme.colors.TextPrimary,
                        textAlign = TextAlign.Center
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(LionTheme.colors.Primary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    decorationBox = { innerTextField ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            innerTextField()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = displayValue,
                    style = LionTypography.bodyMedium,
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        Spacer(modifier = Modifier.width(4.dp))
        
        Text(
            text = unit,
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary
        )
    }
}

/**
 * StopwatchDisplay - A live stopwatch display with start/stop/reset controls.
 * 
 * Used for time-based exercises where user measures actual time.
 */
@Composable
fun StopwatchDisplay(
    isRunning: Boolean,
    elapsedSeconds: Int,
    onToggleRunning: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60
    
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(LionTheme.radius.md))
            .background(LionTheme.colors.SurfaceVariant)
            .padding(horizontal = LionTheme.spacing.sm, vertical = LionTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.xs)
    ) {
        // Time display
        Text(
            text = String.format("%02d:%02d", minutes, seconds),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = if (isRunning) LionTheme.colors.AccentGreen else LionTheme.colors.TextPrimary
        )
        
        // Play/Pause button
        IconButton(
            onClick = onToggleRunning,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = if (isRunning) SamsungIcons.Stop else SamsungIcons.Play,
                contentDescription = if (isRunning) "Pausar" else "Iniciar",
                tint = if (isRunning) LionTheme.colors.AccentRed else LionTheme.colors.AccentGreen,
                modifier = Modifier.size(20.dp)
            )
        }
        
        // Reset button
        IconButton(
            onClick = onReset,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = SamsungIcons.Time,
                contentDescription = "Reiniciar",
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * TimerCountdown - A countdown timer display for timed sets.
 * 
 * Counts down from target duration, with visual feedback.
 */
@Composable
fun TimerCountdown(
    targetSeconds: Int,
    isRunning: Boolean,
    remainingSeconds: Int,
    onToggleRunning: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (targetSeconds > 0) remainingSeconds.toFloat() / targetSeconds else 0f
    val progressColor = when {
        progress > 0.5f -> LionTheme.colors.AccentGreen
        progress > 0.2f -> LionTheme.colors.Primary // Orange
        else -> LionTheme.colors.AccentRed
    }
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Circular progress with time
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            // Background circle
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(LionTheme.colors.SurfaceVariant)
            )
            
            // Progress arc (simplified - could use Canvas for actual arc)
            Box(
                modifier = Modifier
                    .size((64 * progress).coerceAtLeast(0f).dp)
                    .clip(CircleShape)
                    .background(progressColor.copy(alpha = 0.2f))
            )
            
            // Time text
            Text(
                text = formatSecondsToMinSec(remainingSeconds),
                style = LionTypography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = progressColor
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.xs)
        ) {
            IconButton(
                onClick = onToggleRunning,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) SamsungIcons.Stop else SamsungIcons.Play,
                    contentDescription = null,
                    tint = progressColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Adjust button (+/- 15s style).
 */
@Composable
private fun AdjustButton(
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        label = "adjustScale"
    )
    
    Box(
        modifier = Modifier
            .size(28.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(LionTheme.colors.SurfaceVariant)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}

/**
 * Parse time string in MM:SS or M:SS format to seconds.
 */
private fun parseTimeString(input: String): Int? {
    return try {
        val parts = input.split(":")
        when (parts.size) {
            1 -> parts[0].toIntOrNull()
            2 -> {
                val min = parts[0].toIntOrNull() ?: return null
                val sec = parts[1].toIntOrNull() ?: return null
                min * 60 + sec
            }
            else -> null
        }
    } catch (e: Exception) {
        null
    }
}

/**
 * Format seconds to MM:SS string.
 */
private fun formatSecondsToMinSec(seconds: Int): String {
    val min = seconds / 60
    val sec = seconds % 60
    return String.format("%d:%02d", min, sec)
}

// TODO: Add haptic feedback on timer completion
// TODO: Add sound option for timer completion
