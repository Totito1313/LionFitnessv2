package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.LocalTitleFontFamily
import androidx.compose.material.icons.filled.CalendarMonth

/**
 * Program Card Component
 * Updated for Premium Design
 */

data class ProgramCardData(
    val id: String,
    val name: String,
    val description: String,
    val weeksDuration: Int,
    val daysPerWeek: Int,
    val level: String, // "Principiante", "Intermedio", "Avanzado"
    val accentColor: Color, // Used for gradient fallback
    val progress: Float = 0f, // 0f to 1f
    val isActive: Boolean = false,
    val caloriesBurned: Int = 0, // New field based on requirements
    val imageRes: Int? = null // Optional background image
)

@Composable
fun ProgramCard(
    program: ProgramCardData,
    onClick: () -> Unit = {},
    onStopClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accentUser = LionTheme.colors.AccentUser
    
    // Generate a consistent gradient if no image is present based on program ID
    val fallbackBrush = remember(program.id, accentUser) {
        Brush.linearGradient(
            colors = listOf(
                accentUser,
                accentUser.copy(alpha = 0.6f),
                Color.Black.copy(alpha = 0.8f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min) // Adapt height to content, but minimum constraint
            .heightIn(min = 280.dp) // Minimum height for the premium look
            .shadow(
                elevation = LionTheme.elevation.card,
                shape = RoundedCornerShape(28.dp),
                spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.2f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(LionTheme.colors.Surface) // Solid background to prevent shadow artifacts
            .clickable { onClick() }
    ) {
        // 1. Background (Image or Gradient)
        if (program.imageRes != null) {
            Image(
                painter = painterResource(id = program.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Dark Overlay for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.4f),
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fallbackBrush)
            )
        }

        // 2. Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Duration Badge & Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Duration Badge
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(32.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                        modifier = Modifier.padding(horizontal = Spacing.md)
                    ) {
                        // Using SamsungIcons Calendar as requested
                        Icon(
                            imageVector = SamsungIcons.Calendar, 
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${program.weeksDuration} Semanas",
                            style = LionTypography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Right Side Stats: Calories & Days
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    // Calories Burned
                    if (program.caloriesBurned > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(
                                imageVector = SamsungIcons.EnergyScore,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "~${program.caloriesBurned}",
                                style = LionTypography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    // Days per week
                    Text(
                        text = "${program.daysPerWeek} días/sem",
                        style = LionTypography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))

            // Footer: Title, Description, Actions
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                // Texts
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = program.name,
                        style = LionTypography.displaySmall, // Using larger Anton style
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = program.description,
                        style = LionTypography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.sm))

                // Actions
                if (program.isActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        // Progress Bar + Text
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Progreso",
                                    style = LionTypography.labelSmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${(program.progress * 100).toInt()}%",
                                    style = LionTypography.labelSmall,
                                    color = Color.White
                                )
                            }
                            // Custom Thin Progress Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(program.progress)
                                        .fillMaxHeight()
                                        .background(Color.White)
                                )
                            }
                        }

                        // Stop Button
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier
                                .size(44.dp)
                                .clickable { onStopClick() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = SamsungIcons.Stop,
                                    contentDescription = "Detener",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                } else {
                    // Start Button
                    Button(
                        onClick = onClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = "Empezar Programa",
                            style = LionTypography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewProgramCardActive() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1E1E1E))
                .padding(16.dp)
        ) {
            ProgramCard(
                program = ProgramCardData(
                    id = "1",
                    name = "Hipertrofia Total",
                    description = "Un programa diseñado científicamente para maximizar el crecimiento.",
                    weeksDuration = 12,
                    daysPerWeek = 4,
                    level = "Avanzado",
                    accentColor = Color(0xFFFFC107), // Premium Goldish
                    progress = 0.45f,
                    caloriesBurned = 2500,
                    isActive = true
                )
            )
        }
    }
}

@Preview
@Composable
private fun PreviewProgramCardInactive() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1E1E1E))
                .padding(16.dp)
        ) {
            ProgramCard(
                program = ProgramCardData(
                    id = "2",
                    name = "Fuerza Bruta",
                    description = "Desarrolla tu fuerza máxima con este programa de powerlifting.",
                    weeksDuration = 8,
                    daysPerWeek = 5,
                    level = "Intermedio",
                    accentColor = Color(0xFFEF4444),
                    isActive = false,
                    caloriesBurned = 1800
                )
            )
        }
    }
}
