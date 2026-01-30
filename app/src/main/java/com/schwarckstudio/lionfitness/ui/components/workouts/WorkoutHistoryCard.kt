package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Workout History Card Component
 * Redesigned to visually match WeeklyRutineCard/RoutineCard with expanded capabilities
 */

data class WorkoutExerciseSummary(
    val id: String,
    val name: String,
    val setsCompleted: Int,
    val totalReps: Int,
    val maxWeight: Double?
)

data class WorkoutHistoryData(
    val id: String,
    val routineName: String,
    val date: String,
    val dayOfWeek: String = "",
    val durationMinutes: Int,
    val exerciseCount: Int,
    val setCount: Int,
    val volumeKg: Int,
    val caloriesBurned: Int,
    val accentColor: Color,
    val iconKey: String? = null,
    // Expanded view data
    val exercises: List<WorkoutExerciseSummary> = emptyList(),
    val recordsAchieved: Int = 0,
    val performanceGraphData: List<Float> = emptyList()
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WorkoutHistoryCard(
    workout: WorkoutHistoryData,
    onClick: () -> Unit = {},
    onRepeatClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onCreateRoutineClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    
    // Animation for corner radius: 50dp (collapsed/pill-like) <-> 24dp (expanded/card-like)
    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) 24.dp else 50.dp, 
        label = "cornerRadius"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if(expanded) 4.dp else 0.dp, // Subtle shadow only when expanded or always subtle? RoutineCard has none/subtle.
                shape = RoundedCornerShape(cornerRadius),
                spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.1f)
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(LionTheme.colors.CardBackground)
            .combinedClickable(
                onClick = { onClick() },
                onLongClick = { 
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    expanded = !expanded 
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (expanded) {
            // =================================================================
            // EXPANDED STATE
            // =================================================================
            
            // 1. Header Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Icon
                WorkoutIcon(
                    iconKey = workout.iconKey,
                    accentColor = workout.accentColor,
                    size = 36
                )
                
                // Info
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = workout.routineName,
                        style = LionTypography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = workout.date,
                        style = LionTypography.bodyMedium,
                        color = LionTheme.colors.TextSecondary
                    )
                    
                    if (workout.recordsAchieved > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = SamsungIcons.Star,
                                contentDescription = null,
                                tint = LionTheme.colors.AccentUser, // Gold/User color for records
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${workout.recordsAchieved} Récords",
                                style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = LionTheme.colors.AccentUser
                            )
                        }
                    }
                }
            }
            
            // 2. Body (Graph & List)
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                 // Performance Graph
                if (workout.performanceGraphData.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = LionTheme.colors.Background,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm)
                    ) {
                        Text(
                            text = "Volumen",
                            style = LionTypography.labelSmall.copy(fontSize = 10.sp),
                            color = LionTheme.colors.TextSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        PerformanceGraph(
                            data = workout.performanceGraphData,
                            accentColor = workout.accentColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        )
                    }
                }
                
                // Exercise List Summary (Limit to 3-4 items or show brief)
                if (workout.exercises.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = LionTheme.colors.Background,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                         workout.exercises.take(3).forEach { exercise ->
                            ExerciseListItem(exercise = exercise, accentColor = workout.accentColor)
                        }
                        if (workout.exercises.size > 3) {
                            Text(
                                text = "+ ${workout.exercises.size - 3} ejercicios más...",
                                style = LionTypography.labelSmall,
                                color = LionTheme.colors.TextSecondary,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            }

            // 3. Footer (Stats & Actions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stats Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(LionTheme.colors.Background)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                     // Time
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = SamsungIcons.TimeOutline,
                            contentDescription = null,
                            tint = LionTheme.colors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${workout.durationMinutes} min",
                            style = LionTypography.labelMedium,
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                    // Cals
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = LionTheme.colors.AccentOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${workout.caloriesBurned}",
                            style = LionTypography.labelMedium,
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                }

                // Actions
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Copy/Repeat Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(24.dp)) // Square-ish like RoutineCard
                            .background(LionTheme.colors.Background)
                            .clickable { onRepeatClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SamsungIcons.Copy, // Or Repeat icon if preferred
                            contentDescription = "Repetir",
                            tint = LionTheme.colors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Menu Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(LionTheme.colors.Background)
                            .clickable { showMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Opciones",
                            tint = LionTheme.colors.TextPrimary,
                             modifier = Modifier.size(20.dp)
                        )
                        LionDropDownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                             offset = androidx.compose.ui.unit.DpOffset(x = 0.dp, y = 0.dp)
                        ) {
                            LionDropdownMenuItem(
                                text = "Editar",
                                icon = SamsungIcons.EditOutline,
                                onClick = { showMenu = false; onEditClick() }
                            )
                            LionDropdownMenuItem(
                                text = "Crear Rutina",
                                icon = SamsungIcons.Workout,
                                onClick = { showMenu = false; onCreateRoutineClick() }
                            )
                            LionDropdownMenuItem(
                                text = "Compartir",
                                icon = SamsungIcons.ShareOutline,
                                onClick = { showMenu = false; onShareClick() }
                            )
                            LionDropdownMenuItem(
                                text = "Eliminar",
                                icon = SamsungIcons.DeleteOutline,
                                textColor = LionTheme.colors.AccentRed,
                                iconColor = LionTheme.colors.AccentRed,
                                onClick = { showMenu = false; onDeleteClick() }
                            )
                        }
                    }
                }
            }

        } else {
            // =================================================================
            // COLLAPSED STATE (Compact Row)
            // =================================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Icon
                 WorkoutIcon(
                    iconKey = workout.iconKey,
                    accentColor = workout.accentColor,
                    size = 32
                )
                
                // 2. Info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workout.routineName,
                        style = LionTypography.titleMedium.copy(fontSize = 16.sp),
                        color = LionTheme.colors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = workout.date,
                        style = LionTypography.bodyMedium.copy(fontSize = 14.sp),
                        color = LionTheme.colors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 3. Stats Block (Compact Column)
                Column(
                     modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(LionTheme.colors.Background)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = SamsungIcons.TimeOutline,
                            contentDescription = null,
                            tint = LionTheme.colors.TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${workout.durationMinutes} min",
                            style = LionTypography.labelMedium.copy(fontSize = 12.sp),
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                    
                    // Show Records if any, else Calories
                    if (workout.recordsAchieved > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                             Icon(
                                imageVector = SamsungIcons.Star,
                                contentDescription = null,
                                tint = LionTheme.colors.AccentUser,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${workout.recordsAchieved} PRs",
                                style = LionTypography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                color = LionTheme.colors.AccentUser
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = LionTheme.colors.AccentOrange,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${workout.caloriesBurned}",
                                style = LionTypography.labelMedium.copy(fontSize = 12.sp),
                                color = LionTheme.colors.AccentOrange
                            )
                        }
                    }
                }

                // 4. Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Copy/Repeat Circle
                   Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LionTheme.colors.Background)
                            .clickable { onRepeatClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SamsungIcons.Copy,
                            contentDescription = "Repetir",
                            tint = LionTheme.colors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Menu Circle
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LionTheme.colors.Background)
                            .clickable { showMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = null,
                            tint = LionTheme.colors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        LionDropDownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                             offset = androidx.compose.ui.unit.DpOffset(x = 0.dp, y = 0.dp)
                        ) {
                            LionDropdownMenuItem(
                                text = "Editar",
                                icon = SamsungIcons.EditOutline,
                                onClick = { showMenu = false; onEditClick() }
                            )
                            LionDropdownMenuItem(
                                text = "Crear Rutina",
                                icon = SamsungIcons.Workout,
                                onClick = { showMenu = false; onCreateRoutineClick() }
                            )
                            LionDropdownMenuItem(
                                text = "Compartir",
                                icon = SamsungIcons.ShareOutline,
                                onClick = { showMenu = false; onShareClick() }
                            )
                            LionDropdownMenuItem(
                                text = "Eliminar",
                                icon = SamsungIcons.DeleteOutline,
                                textColor = LionTheme.colors.AccentRed,
                                iconColor = LionTheme.colors.AccentRed,
                                onClick = { showMenu = false; onDeleteClick() }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Helpers

@Composable
private fun ExerciseListItem(
    exercise: WorkoutExerciseSummary,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(accentColor, CircleShape)
            )
            Text(
                text = exercise.name,
                style = LionTypography.bodyMedium,
                color = LionTheme.colors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp)
            )
        }
        
        Text(
            text = "${exercise.setsCompleted} sets • ${exercise.totalReps} rep",
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary
        )
    }
}

@Composable
private fun WorkoutIcon(
    iconKey: String?,
    accentColor: Color,
    size: Int
) {
    val iconResId = iconKey?.let { LionIcons.getDrawableResId(it) }
    
    if (iconResId != null) {
        Image(
            painter = painterResource(id = iconResId),
            contentDescription = null,
            colorFilter = ColorFilter.tint(LionTheme.colors.AccentUser), 
            modifier = Modifier.size(size.dp)
        )
    } else {
        Icon(
            imageVector = SamsungIcons.Workout,
            contentDescription = null,
            tint = LionTheme.colors.AccentUser,
            modifier = Modifier.size(size.dp)
        )
    }
}

@Preview
@Composable
private fun PreviewWorkoutHistoryCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            WorkoutHistoryCard(
                workout = WorkoutHistoryData(
                    id = "1",
                    routineName = "Push Day",
                    date = "4 de Enero, 2026",
                    durationMinutes = 58,
                    exerciseCount = 6,
                    setCount = 24,
                    volumeKg = 4500,
                    caloriesBurned = 320,
                    accentColor = Color(0xFF6366F1),
                    recordsAchieved = 3,
                    performanceGraphData = listOf(10f, 20f, 15f, 25f, 30f, 20f),
                    exercises = listOf(
                        WorkoutExerciseSummary("1", "Press Banca", 4, 32, 80.0),
                        WorkoutExerciseSummary("2", "Press Inclinado", 3, 24, 60.0),
                        WorkoutExerciseSummary("3", "Aperturas", 3, 30, 15.0)
                    )
                )
            )
        }
    }
}
