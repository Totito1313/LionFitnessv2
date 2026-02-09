package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.schwarckstudio.lionfitness.ui.components.ConfettiEffect
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography

/**
 * Data class containing workout completion statistics.
 */
data class WorkoutCompletionStats(
    val totalSets: Int,
    val totalVolumeKg: Double,
    val durationMinutes: Int,
    val personalRecords: Int = 0
)

/**
 * WorkoutCompletionOverlay - Fullscreen celebration dialog shown when workout finishes.
 * 
 * Features:
 * - Confetti animation
 * - Trophy icon with gold gradient
 * - Stats summary: Sets (Blue), Volume (Orange), Duration (Green)
 * - "Done" button with blue gradient
 */
@Composable
fun WorkoutCompletionOverlay(
    isVisible: Boolean,
    stats: WorkoutCompletionStats,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Dialog(
            onDismissRequest = { /* Prevent dismiss by tap outside */ },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LionTheme.colors.Background.copy(alpha = 0.95f)),
                contentAlignment = Alignment.Center
            ) {
                // Confetti layer
                ConfettiEffect(modifier = Modifier.fillMaxSize())
                
                // Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(LionTheme.spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Trophy icon with scale animation
                    val scale by animateFloatAsState(
                        targetValue = if (isVisible) 1f else 0.5f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "trophyScale"
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .scale(scale)
                            .clip(RoundedCornerShape(60.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFFD700), // Gold
                                        Color(0xFFFFA500)  // Orange-gold
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SamsungIcons.Bolt,
                            contentDescription = "Trophy",
                            tint = Color.White,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(LionTheme.spacing.lg))
                    
                    // Title
                    Text(
                        text = "¡Entrenamiento Completado!",
                        style = LionTypography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = LionTheme.colors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
                    
                    Text(
                        text = "¡Excelente trabajo! Sigue así.",
                        style = LionTypography.bodyMedium,
                        color = LionTheme.colors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(LionTheme.spacing.xl))
                    
                    // Stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Sets (Blue)
                        StatItem(
                            value = stats.totalSets.toString(),
                            label = "Series",
                            color = LionTheme.colors.AccentBlue
                        )
                        
                        // Volume (Orange)
                        StatItem(
                            value = formatVolume(stats.totalVolumeKg),
                            label = "Volumen",
                            color = LionTheme.colors.Primary
                        )
                        
                        // Duration (Green)
                        StatItem(
                            value = formatDuration(stats.durationMinutes),
                            label = "Duración",
                            color = LionTheme.colors.AccentGreen
                        )
                    }
                    
                    // Personal records badge (if any)
                    if (stats.personalRecords > 0) {
                        Spacer(modifier = Modifier.height(LionTheme.spacing.md))
                        
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(LionTheme.colors.AccentOrange.copy(alpha = 0.2f))
                                .padding(horizontal = LionTheme.spacing.md, vertical = LionTheme.spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = SamsungIcons.EnergyScore,
                                contentDescription = null,
                                tint = LionTheme.colors.AccentOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
                            Text(
                                text = "${stats.personalRecords} Récord${if (stats.personalRecords > 1) "s" else ""} Personal${if (stats.personalRecords > 1) "es" else ""}",
                                style = LionTypography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = LionTheme.colors.AccentOrange
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(LionTheme.spacing.xxl))
                    
                    // Done button
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LionTheme.colors.AccentBlue
                        ),
                        shape = RoundedCornerShape(LionTheme.radius.md)
                    ) {
                        Text(
                            text = "Continuar",
                            style = LionTypography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual stat item for the completion overlay.
 */
@Composable
private fun StatItem(
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary
        )
    }
}

private fun formatVolume(kg: Double): String {
    return if (kg >= 1000) {
        String.format("%.1fk", kg / 1000)
    } else {
        String.format("%.0f kg", kg)
    }
}

private fun formatDuration(minutes: Int): String {
    return if (minutes >= 60) {
        val hours = minutes / 60
        val mins = minutes % 60
        "${hours}h ${mins}m"
    } else {
        "${minutes}m"
    }
}

// TODO: Add share functionality
// TODO: Add workout comparison with previous sessions
