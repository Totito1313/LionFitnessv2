package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import kotlin.Boolean

data class RoutineExerciseSummary(
    val id: String, 
    val name: String, 
    val sets: Int, 
    val reps: String
)

data class Routine(
        val id: String,
        val name: String,
        val description: String,
        val imageUrl:
                String, // Kept for compatibility, though not used in this specific card design
        val exercisesCount: Int,
        val estimatedMinutes: Int,
        val accentColor: Color, // Not used in this specific card design but kept for data model
        val difficulty: String = "Intermedio", // Now populated from DB
        val isActive: Boolean = false,
        val isImported: Boolean = false,
        val muscleFocus: Map<String, Float> =
                emptyMap(), // key: Muscle Name (e.g. "Pecho"), value: 0-1 normalized score
        val iconKey: String? = null, // Custom icon key for routine
        val exercises: List<RoutineExerciseSummary> = emptyList(), // Added for expanded view
        val isFavorite: Boolean = false // Added favorite field
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoutineCard(
        routine: Routine,
        onClick: () -> Unit = {},
        onCopyClick: () -> Unit = {},
        onEditClick: () -> Unit = {},
        onStartRoutineClick: () -> Unit = {},
        onDeleteClick: () -> Unit = {},
        onToggleFavorite: () -> Unit = {}, // Added callback
        modifier: Modifier = Modifier,
        isExpandedDefault: Boolean = false
) {
    var expanded by remember { mutableStateOf(isExpandedDefault) }
    var showMenu by remember { mutableStateOf(false) }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val cornerRadius by
            animateDpAsState(targetValue = if (expanded) 32.dp else 50.dp, label = "cornerRadius")

    Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(cornerRadius),
            color = LionTheme.colors.CardBackground,
            shadowElevation = 0.dp
    ) {
        Column(
                modifier =
                        Modifier
                                .combinedClickable(
                                        onClick = onClick,
                                        onLongClick = { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); expanded = !expanded }
                                )
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                                .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (expanded) {
                // =================================================================
                // EXPANDED STATE
                // =================================================================
                Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon
                    val iconResId1 = routine.iconKey?.let { LionIcons.getDrawableResId(it) }
                    if (iconResId1 != null) {
                        Icon(
                                painter = painterResource(id = iconResId1),
                                contentDescription = null,
                                tint = LionTheme.colors.AccentUser,
                                modifier = Modifier.size(48.dp)
                        )
                    } else {
                        Icon(
                                imageVector = SamsungIcons.Workout,
                                contentDescription = null,
                                tint = LionTheme.colors.AccentUser,
                                modifier = Modifier.size(48.dp)
                        )
                    }

                    // Info
                    Column(
                        modifier = Modifier.weight(1f),

                    ) {
                        Text(
                                text = routine.name,
                                style =
                                        LionTypography.titleMedium.copy(
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold
                                        ),
                                color = LionTheme.colors.TextPrimary
                        )
                         // Difficulty Tag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(LionTheme.colors.Surface) // Light gray
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Signal Icon for difficulty?
                                Icon(
                                    imageVector = SamsungIcons.Graph, // Using Graph or similar
                                    contentDescription = null, 
                                    tint = LionTheme.colors.TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = routine.difficulty,
                                    style = LionTypography.bodySmall,
                                    color = LionTheme.colors.TextSecondary
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))

                // Exercises List
                if (routine.exercises.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        routine.exercises.take(3).forEach { exercise ->
                            RoutineExerciseRowItem(exercise = exercise)
                        }
                        if (routine.exercises.size > 3) {
                            Text(
                                text = "+${routine.exercises.size - 3} ejercicios más...",
                                style = LionTypography.bodySmall,
                                color = LionTheme.colors.TextSecondary,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Muscle Tags Row
                if (routine.muscleFocus.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        routine.muscleFocus.keys.take(3).forEach { muscle ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(LionTheme.colors.Surface)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = muscle,
                                    style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = LionTheme.colors.TextSecondary
                                )
                            }
                        }
                    }
                }

                // Footer (Stats & Actions)
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    // Stats Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(LionTheme.colors.Surface)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                            // Active Time
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = SamsungIcons.TimeOutline,
                                    contentDescription = null,
                                    tint = LionTheme.colors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${routine.estimatedMinutes} min",
                                    style = LionTypography.bodyMedium,
                                    color = LionTheme.colors.TextSecondary
                                )
                            }

                            // Exercises Count
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = SamsungIcons.Workout, // Using person/workout icon
                                    contentDescription = null,
                                    tint = LionTheme.colors.TextSecondary,
                                    modifier = Modifier.size(18.dp) // Slightly larger than prev
                                )
                                Text(
                                    text = "${routine.exercisesCount} ${stringResource(R.string.nav_exercises)}",
                                    style = LionTypography.bodyMedium,
                                    color = LionTheme.colors.TextSecondary
                                )
                            }
                        }

                    // Actions
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                                modifier =
                                        Modifier.size(44.dp)
                                                .clip(
                                                        CircleShape
                                                ) 
                                                .background(LionTheme.colors.Surface)
                                                .clickable { onCopyClick() },
                                contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                    imageVector = SamsungIcons.Copy,
                                    contentDescription = stringResource(R.string.common_copy),
                                    tint = LionTheme.colors.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                                modifier =
                                        Modifier.size(44.dp)
                                                .clip(CircleShape)
                                                .background(LionTheme.colors.Surface)
                                                .clickable { showMenu = true },
                                contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.common_more),
                                    tint = LionTheme.colors.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                            )
                            LionDropDownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    offset = androidx.compose.ui.unit.DpOffset(x = 0.dp, y = 0.dp)
                            ) {
                                LionDropdownMenuItem(
                                        text = stringResource(R.string.common_edit),
                                        icon = SamsungIcons.EditOutline,
                                        onClick = {
                                            showMenu = false
                                            onEditClick()
                                        }
                                )
                                    LionDropdownMenuItem(
                                            text = if (routine.isFavorite) "Eliminar de favoritos" else "Agregar a favoritos",
                                            icon = if (routine.isFavorite) SamsungIcons.Star else SamsungIcons.StarOutline,
                                            onClick = {
                                                showMenu = false
                                                onToggleFavorite()
                                            }
                                    )
                                    LionDropdownMenuItem(
                                            text = stringResource(R.string.common_delete),
                                            icon = SamsungIcons.DeleteOutline,
                                            textColor = LionTheme.colors.AccentRed,
                                            iconColor = LionTheme.colors.AccentRed,
                                            onClick = {
                                                showMenu = false
                                                onDeleteClick()
                                            }
                                    )
                                }
                        }
                    }
                }
            } else {
                // =================================================================
                // COLLAPSED STATE (Original Row Layout)
                // =================================================================
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Icon
                    val iconResId2 = routine.iconKey?.let { LionIcons.getDrawableResId(it) }
                    if (iconResId2 != null) {
                        Icon(
                                painter = painterResource(id = iconResId2),
                                contentDescription = null,
                                tint = LionTheme.colors.AccentUser,
                                modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Icon(
                                imageVector = SamsungIcons.Workout,
                                contentDescription = null,
                                tint = LionTheme.colors.AccentUser,
                                modifier = Modifier.size(32.dp)
                        )
                    }

                    // 2. Info
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = routine.name,
                            style = LionTypography.titleMedium.copy(fontSize = 16.sp),
                            color = LionTheme.colors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(LionTheme.colors.Surface) // Light gray
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Small difficulty pill
                                    Icon(
                                        imageVector = SamsungIcons.Graph,
                                        contentDescription = null,
                                        tint = LionTheme.colors.TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = routine.difficulty,
                                        style = LionTypography.bodySmall,
                                        color = LionTheme.colors.TextSecondary
                                    )

                                }
                            }
                        }
                    }

                    // 3. Stats Block (Compact Column)
                    Box(
                        modifier =
                                Modifier.clip(RoundedCornerShape(20.dp))
                                        .background(LionTheme.colors.Surface)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(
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
                                        text = "${routine.estimatedMinutes} min",
                                        style = LionTypography.labelMedium.copy(fontSize = 12.sp),
                                        color = LionTheme.colors.TextSecondary
                                )
                            }
                            Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                        imageVector = SamsungIcons.Workout,
                                        contentDescription = null,
                                        tint = LionTheme.colors.TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                )
                                Text(
                                        text = "${routine.exercisesCount} Ejer...",
                                        style = LionTypography.labelMedium.copy(fontSize = 12.sp),
                                        color = LionTheme.colors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // 4. Actions
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                         // Quick Start Button
                        Box(
                            modifier =
                            Modifier.size(47.dp) // Same size as More button
                                .clip(CircleShape)
                                .background(LionTheme.colors.Surface)
                                .clickable { onStartRoutineClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = SamsungIcons.CopyAndPlayRoutine,
                                contentDescription = "Start Routine",
                                tint = LionTheme.colors.TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // More Options Button
                        Box(
                            modifier =
                                    Modifier.size(47.dp)
                                            .clip(CircleShape)
                                            .background(LionTheme.colors.Surface)
                                            .clickable { showMenu = true },
                            contentAlignment = Alignment.Center
                        ) {
                        Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = null,
                                tint = LionTheme.colors.TextPrimary,
                        )
                            LionDropDownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    offset = androidx.compose.ui.unit.DpOffset(x = 0.dp, y = 0.dp)
                            ) {
                                LionDropdownMenuItem(
                                        text = stringResource(R.string.common_edit),
                                        icon = SamsungIcons.EditOutline,
                                        onClick = {
                                            showMenu = false
                                            onEditClick()
                                        }
                                )
                                    LionDropdownMenuItem(
                                            text = if (routine.isFavorite) "Eliminar de favoritos" else "Agregar a favoritos",
                                            icon = if (routine.isFavorite) SamsungIcons.Star else SamsungIcons.StarOutline,
                                            onClick = {
                                                showMenu = false
                                                onToggleFavorite()
                                            }
                                    )
                                    LionDropdownMenuItem(
                                            text = stringResource(R.string.common_delete),
                                            icon = SamsungIcons.DeleteOutline,
                                            textColor = LionTheme.colors.AccentRed,
                                            iconColor = LionTheme.colors.AccentRed,
                                            onClick = {
                                                showMenu = false
                                                onDeleteClick()
                                            }
                                    )
                                }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineExerciseRowItem(exercise: RoutineExerciseSummary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(LionTheme.colors.Surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Colored Indicator (Always Gray for Routine Template)
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFFE0E0E0)) // Light Gray
        )

        // Name
        Text(
            text = exercise.name,
            style = LionTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = LionTheme.colors.TextPrimary.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        // Stats
        Text(
            text = "${exercise.sets} Series • ${exercise.reps} Reps",
            style = LionTypography.bodyMedium,
            color = LionTheme.colors.TextSecondary
        )
    }
}


private val SamsungIcons.Graph: androidx.compose.ui.graphics.vector.ImageVector
    get() = SamsungIcons.Cellular // Using Cellular as Graph equivalent

@Preview
@Composable
private fun PreviewRoutineCardCollapsed() {
    LionFitnessTheme {
        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF2F2F2)).padding(16.dp)) {
            RoutineCard(
                    routine =
                            Routine(
                                    id = "1",
                                    name = "Empuje Pesado",
                                    description = "Músculos\nDificultad",
                                    imageUrl = "",
                                    exercisesCount = 6,
                                    estimatedMinutes = 30,
                                    accentColor = Color.Blue,
                                    difficulty = "Intermedio",
                                    exercises = listOf(
                                        RoutineExerciseSummary("1", "Press Banca", 3, "12"),
                                        RoutineExerciseSummary("2", "Press Militar", 3, "12"),
                                        RoutineExerciseSummary("3", "Fondos", 3, "12")
                                    ),
                                    muscleFocus = mapOf("Pectoral" to 1.0f, "Hombro" to 0.8f, "Tríceps" to 0.6f)
                            ),
                    isExpandedDefault = false
            )
        }
    }
}

@Preview
@Composable
private fun PreviewRoutineCard() {
    LionFitnessTheme {
        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF2F2F2)).padding(16.dp)) {
            RoutineCard(
                routine =
                    Routine(
                        id = "1",
                        name = "Empuje Pesado",
                        description = "Músculos\nDificultad",
                        imageUrl = "",
                        exercisesCount = 6,
                        estimatedMinutes = 30,
                        accentColor = Color.Blue,
                        difficulty = "Intermedio",
                        exercises = listOf(
                            RoutineExerciseSummary("1", "Press Banca", 3, "12"),
                            RoutineExerciseSummary("2", "Press Militar", 3, "12"),
                            RoutineExerciseSummary("3", "Fondos", 3, "12")
                        ),
                        muscleFocus = mapOf("Pectoral" to 1.0f, "Hombro" to 0.8f, "Tríceps" to 0.6f)
                    ),
                isExpandedDefault = true
            )
        }
    }
}