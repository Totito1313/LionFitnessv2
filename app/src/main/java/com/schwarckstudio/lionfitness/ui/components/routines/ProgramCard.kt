package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import androidx.compose.ui.res.painterResource

data class ProgramCardData(
    val id: String,
    val name: String,
    val level: String, // "Principiante", "Intermedio", "Avanzado"
    val isActive: Boolean,
    val phases: List<ProgramPhaseSummary>,
    val weeksDuration: Int,
    val daysPerWeek: Int,
    val difficulty: Float,
    val isImported: Boolean = false,
    val currentWeek: Int = 0, // New field for progress
    val focus: String = "", // New field for program focus (e.g. from phases)
    val iconKey: String? = null // Custom icon for program
)

data class ProgramPhaseSummary(
    val id: String,
    val name: String,
    val routines: List<PhaseRoutineSummary>
)

data class PhaseRoutineSummary(
    val name: String,
    val repeatCount: Int = 1 // 1 = singular, >1 = "xN"
)

@Composable
fun ProgramCard(
    data: ProgramCardData,
    onDetailsClick: () -> Unit,
    onActionClick: () -> Unit, // Start or Stop
    onEditClick: (String) -> Unit = {},
    onCopyClick: (String) -> Unit = {},
    onDeleteClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (data.isActive) LionTheme.colors.Primary else LionTheme.colors.CardBackground
    val contentColor = if (data.isActive) LionTheme.colors.OnPrimary else LionTheme.colors.TextPrimary
    val subTextColor = if (data.isActive) LionTheme.colors.OnPrimary.copy(alpha = 0.7f) else LionTheme.colors.TextSecondary
    
    var isMenuExpanded by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if(data.isActive) 8.dp else 2.dp,
                shape = RoundedCornerShape(28.dp),
                spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.15f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(backgroundColor)
            .clickable { onDetailsClick() }
            .padding(Spacing.lg)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            // --- HEADER ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon
                    val iconResId = data.iconKey?.let { LionIcons.getDrawableResId(it) }
                    if (iconResId != null) {
                        Icon(
                            painter = painterResource(id = iconResId),
                            contentDescription = null,
                            tint = if (data.isActive) LionTheme.colors.OnPrimary else LionTheme.colors.AccentUser,
                            modifier = Modifier.size(36.dp)
                        )
                    } else {
                        Icon(
                            imageVector = SamsungIcons.Workout,
                            contentDescription = null,
                            tint = if (data.isActive) LionTheme.colors.OnPrimary else LionTheme.colors.AccentUser,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                    if (data.isActive) {
                        Surface(
                            color = LionTheme.colors.OnPrimary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = data.level.uppercase(),
                                style = LionTypography.labelSmall,
                                color = LionTheme.colors.OnPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = Spacing.md, vertical = 6.dp)
                            )
                        }
                    } else {
                        Text(
                            text = data.level.uppercase(),
                            style = LionTypography.labelSmall,
                            color = subTextColor
                        )
                    }

                    Text(
                        text = data.name,
                        style = LionTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = contentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    }
                }

                Box {
                    IconButton(
                        onClick = { isMenuExpanded = true },
                        modifier = Modifier
                            .size(24.dp)
                            .offset(x = 0.dp, y = (-4).dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "Opciones",
                            tint = subTextColor
                        )
                    }

                    LionDropDownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                        offset = androidx.compose.ui.unit.DpOffset(x = 0.dp, y = 0.dp)
                    ) {
                        LionDropdownMenuItem(
                            text = "Editar",
                            icon = SamsungIcons.EditOutline,
                            textColor = LionTheme.colors.TextPrimary,
                            iconColor = LionTheme.colors.TextPrimary,
                            onClick = {
                                isMenuExpanded = false
                                onEditClick(data.id)
                            }
                        )
                        LionDropdownMenuItem(
                            text = "Duplicar",
                            icon = SamsungIcons.Copy,
                            textColor = LionTheme.colors.TextPrimary,
                            iconColor = LionTheme.colors.TextPrimary,
                            onClick = {
                                isMenuExpanded = false
                                onCopyClick(data.id)
                            }
                        )
                        LionDropdownMenuItem(
                            text = "Eliminar",
                            icon = SamsungIcons.DeleteOutline,
                            textColor = LionTheme.colors.AccentRed,
                            iconColor = LionTheme.colors.AccentRed,
                            onClick = {
                                isMenuExpanded = false
                                onDeleteClick(data.id)
                            }
                        )
                    }
                }
            }

            // --- BODY (Phases & Routines) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (data.isActive) LionTheme.colors.OnPrimary.copy(alpha = 0.1f) else LionTheme.colors.Background,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(Spacing.md)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                // Show only first phase if not expanded, or limited phases
                val phasesToShow = if (isExpanded) data.phases else data.phases.take(1)
                
                phasesToShow.forEach { phase ->
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text(
                            text = phase.name,
                            style = LionTypography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (data.isActive) LionTheme.colors.OnPrimary else LionTheme.colors.Primary
                        )
                        
                        phase.routines.forEach { routine ->
                             Row(
                                 verticalAlignment = Alignment.CenterVertically, 
                                 horizontalArrangement = Arrangement.spacedBy(6.dp)
                             ) {
                                 Box(
                                     modifier = Modifier
                                         .size(4.dp)
                                         .background(
                                             color = if (data.isActive) LionTheme.colors.OnPrimary.copy(alpha = 0.6f) else LionTheme.colors.TextSecondary,
                                             shape = CircleShape
                                         )
                                 )
                                 Text(
                                     text = if (routine.repeatCount > 1) "${routine.name} x${routine.repeatCount}" else routine.name,
                                     style = LionTypography.bodyMedium,
                                     color = if (data.isActive) LionTheme.colors.OnPrimary.copy(alpha = 0.9f) else LionTheme.colors.TextPrimary
                                 )
                             }
                        }
                    }
                }

                if (data.phases.size > 1) {
                     val remaining = data.phases.size - 1
                     Box(
                         modifier = Modifier
                             .fillMaxWidth()
                             .clickable { isExpanded = !isExpanded }
                             .padding(vertical = 4.dp),
                         contentAlignment = Alignment.Center
                     ) {
                         Text(
                             text = if (isExpanded) "Ver menos" else "+ $remaining fases más",
                             style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Medium),
                             color = subTextColor
                         )
                     }
                }
            }

            // --- PROGRESS BAR (Active Only) ---
            if (data.isActive && data.weeksDuration > 0) {
                 Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                     Row(
                         modifier = Modifier.fillMaxWidth(),
                         horizontalArrangement = Arrangement.SpaceBetween
                     ) {
                         Text(
                             text = "Progreso",
                             style = LionTypography.labelSmall,
                             color = subTextColor
                         )
                         Text(
                             text = "Semana ${data.currentWeek} de ${data.weeksDuration}",
                             style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                             color = contentColor
                         )
                     }
                     LinearProgressIndicator(
                         progress = { (data.currentWeek.toFloat() / data.weeksDuration).coerceIn(0f, 1f) },
                         modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                         color = LionTheme.colors.OnPrimary,
                         trackColor = LionTheme.colors.OnPrimary.copy(alpha = 0.3f),
                     )
                 }
            }

            // --- FOOTER ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stats
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Primary Stats
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        // Duration
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(
                                imageVector = SamsungIcons.Calendar,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${data.weeksDuration} Semanas",
                                style = LionTypography.bodyMedium,
                                color = subTextColor
                            )
                        }

                        // Days/Week
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(
                                imageVector = SamsungIcons.Bolt,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${data.daysPerWeek} d/sem",
                                style = LionTypography.bodyMedium,
                                color = subTextColor
                            )
                        }
                    }

                    // Secondary Stats (Details)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Phases
                        Text(
                            text = "${data.phases.size} Fases",
                            style = LionTypography.labelSmall,
                            color = subTextColor
                        )

                        Box(modifier = Modifier.size(3.dp).background(subTextColor, CircleShape))

                        // Level
                        Text(
                            text = data.level,
                            style = LionTypography.labelSmall,
                            color = subTextColor
                        )

                        if (data.focus.isNotBlank()) {
                            Box(modifier = Modifier.size(3.dp).background(subTextColor, CircleShape))
                            Text(
                                text = data.focus,
                                style = LionTypography.labelSmall,
                                color = subTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 100.dp)
                            )
                        }
                    }
                }

                // Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    if (data.isActive) {
                        Button(
                            onClick = onActionClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LionTheme.colors.AccentRed.copy(alpha = 0.15f),
                                contentColor = LionTheme.colors.AccentRed
                            ),
                            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = 0.dp),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = SamsungIcons.Stop, 
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(Spacing.xs))
                            Text(
                                text = "Detener",
                                style = LionTypography.labelMedium
                            )
                        }
                    } else {
                        Button(
                            onClick = onActionClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LionTheme.colors.Primary,
                                contentColor = LionTheme.colors.OnPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = 0.dp),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = SamsungIcons.Play,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(Spacing.xs))
                            Text(
                                text = "Iniciar",
                                style = LionTypography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewProgramCardActive() {
    LionTheme.colors.run {
        val data = ProgramCardData(
            id = "1",
            name = "Hipertrofia - Fases",
            level = "Avanzado",
            isActive = true,
            weeksDuration = 12,
            daysPerWeek = 5,
            difficulty = 4.5f,
            phases = listOf(
                ProgramPhaseSummary("p1", "Fase 1: Acumulación", listOf(
                    PhaseRoutineSummary("Upper Body", 2),
                    PhaseRoutineSummary("Lower Body", 2)
                )),
                ProgramPhaseSummary("p2", "Fase 2: Intensificación", listOf(
                    PhaseRoutineSummary("Push Pull Legs", 2)
                ))
            )
        )
        Box(modifier = Modifier.padding(16.dp)) {
            ProgramCard(
                data = data,
                onDetailsClick = {},
                onActionClick = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewProgramCardInactive() {
    LionTheme.colors.run {
        val data = ProgramCardData(
            id = "2",
            name = "Fuerza Básica",
            level = "Principiante",
            isActive = false,
            weeksDuration = 8,
            daysPerWeek = 3,
            difficulty = 2.0f,
            phases = listOf(
                ProgramPhaseSummary("p1", "Adaptación", listOf(
                    PhaseRoutineSummary("Full Body A", 4),
                    PhaseRoutineSummary("Full Body B", 4)
                ))
            )
        )
        Box(modifier = Modifier.padding(16.dp)) {
            ProgramCard(
                data = data,
                onDetailsClick = {},
                onActionClick = {}
            )
        }
    }
}
