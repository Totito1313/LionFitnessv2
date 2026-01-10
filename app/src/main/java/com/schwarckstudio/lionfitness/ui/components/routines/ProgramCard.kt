package com.schwarckstudio.lionfitness.ui.components.routines

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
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
 * Program Card Component
 * Larger card for training programs (multi-week routines)
 */

data class ProgramCardData(
    val id: String,
    val name: String,
    val description: String,
    val weeksDuration: Int,
    val daysPerWeek: Int,
    val level: String, // "Principiante", "Intermedio", "Avanzado"
    val accentColor: Color,
    val progress: Float = 0f, // 0f to 1f
    val isActive: Boolean = false
)

@Composable
fun ProgramCard(
    program: ProgramCardData,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(Radius.xl),
                spotColor = LionTheme.colors.ShadowColor
            )
            .clip(RoundedCornerShape(Radius.xl))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        program.accentColor,
                        program.accentColor.copy(alpha = 0.7f)
                    )
                )
            )
            .clickable { onClick() }
            .padding(Spacing.lg)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = program.name,
                        style = LionTypography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = program.description,
                        style = LionTypography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Level badge
                Box(
                    modifier = Modifier
                        .background(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(Radius.chip)
                        )
                        .padding(horizontal = Spacing.md, vertical = Spacing.xs)
                ) {
                    Text(
                        text = program.level,
                        style = LionTypography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(Spacing.sm))
            
            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                ProgramStat(
                    icon = Icons.Default.CalendarMonth,
                    value = "${program.weeksDuration} semanas"
                )
                ProgramStat(
                    icon = Icons.Default.Schedule,
                    value = "${program.daysPerWeek} días/sem"
                )
            }
            
            // Progress bar (if active)
            if (program.isActive && program.progress > 0f) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Progreso",
                            style = LionTypography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "${(program.progress * 100).toInt()}%",
                            style = LionTypography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(3.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(program.progress)
                                .fillMaxHeight()
                                .background(
                                    color = Color.White,
                                    shape = RoundedCornerShape(3.dp)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgramStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = value,
            style = LionTypography.bodySmall,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Preview
@Composable
private fun PreviewProgramCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            ProgramCard(
                program = ProgramCardData(
                    id = "1",
                    name = "Hypertrophy Max",
                    description = "Programa avanzado de hipertrofia muscular",
                    weeksDuration = 12,
                    daysPerWeek = 5,
                    level = "Avanzado",
                    accentColor = Color(0xFF6366F1),
                    progress = 0.35f,
                    isActive = true
                )
            )
        }
    }
}

@Preview
@Composable
private fun PreviewProgramCardNew() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            ProgramCard(
                program = ProgramCardData(
                    id = "2",
                    name = "Fuerza Funcional",
                    description = "Mejora tu rendimiento atlético",
                    weeksDuration = 8,
                    daysPerWeek = 4,
                    level = "Intermedio",
                    accentColor = Color(0xFF10B981)
                )
            )
        }
    }
}
