package com.schwarckstudio.lionfitness.ui.components.routines

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Routine Card Component
 * Displays a single routine in a list
 */

data class RoutineCardData(
    val id: String,
    val name: String,
    val description: String,
    val exerciseCount: Int,
    val estimatedMinutes: Int,
    val accentColor: Color,
    val lastPerformed: String? = null,
    val isActive: Boolean = false
)

@Composable
fun RoutineCard(
    routine: RoutineCardData,
    onClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(Radius.card),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(Radius.card))
            .clip(RoundedCornerShape(Radius.card))
            .clickable { onClick() }
    ) {
        // Accent color bar on the left
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(routine.accentColor)
                .align(Alignment.CenterStart)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Spacing.lg, end = Spacing.sm, top = Spacing.md, bottom = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side - Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                routine.accentColor.copy(alpha = 0.2f),
                                routine.accentColor.copy(alpha = 0.1f)
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = routine.accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(Spacing.md))
            
            // Center - Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Text(
                        text = routine.name,
                        style = LionTypography.titleMedium,
                        color = LionTheme.colors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (routine.isActive) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = LionTheme.colors.AccentGreen.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Activo",
                                style = LionTypography.labelSmall,
                                color = LionTheme.colors.AccentGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                Text(
                    text = routine.description,
                    style = LionTypography.bodySmall,
                    color = LionTheme.colors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Text(
                        text = "${routine.exerciseCount} ejercicios",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                    Text(
                        text = "~${routine.estimatedMinutes} min",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
            }
            
            // Right side - Actions
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onMoreClick) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Más opciones",
                        tint = LionTheme.colors.TextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewRoutineCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            RoutineCard(
                routine = RoutineCardData(
                    id = "1",
                    name = "Push Pull Legs",
                    description = "Programa de 6 días con enfoque en hipertrofia",
                    exerciseCount = 18,
                    estimatedMinutes = 60,
                    accentColor = Color(0xFF6366F1),
                    isActive = true
                )
            )
        }
    }
}

@Preview
@Composable
private fun PreviewRoutineCardInactive() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            RoutineCard(
                routine = RoutineCardData(
                    id = "2",
                    name = "Full Body 3x",
                    description = "Entrenamiento de cuerpo completo",
                    exerciseCount = 8,
                    estimatedMinutes = 45,
                    accentColor = Color(0xFFEC4899)
                )
            )
        }
    }
}
