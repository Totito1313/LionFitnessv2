package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * Workout History Card Component
 * Redesigned to visually match the expanded card design from Figma.
 */

enum class ExerciseStatus {
    COMPLETED, // Cyan
    INCOMPLETE, // Gray
    NOT_PERFORMED // Red
}

data class WorkoutExerciseSummary(
    val id: String,
    val name: String,
    val setsCompleted: Int,
    val totalReps: Int,
    val maxWeight: Double?,
    val status: ExerciseStatus = ExerciseStatus.COMPLETED
)

data class WorkoutHistoryData(
    val id: String,
    val routineName: String,
    val date: String,
    val durationMinutes: Int, // Total duration (e.g. 75 min from image top)
    val activeMinutes: Int,   // Active duration (e.g. 30 min from image footer)
    val exerciseCount: Int,
    val volumeKg: String,       // Formatted string e.g. "12.5k"
    val caloriesBurned: Int,
    val accentColor: Color,
    val iconKey: String? = null,
    val muscleGroups: List<String> = emptyList(), // e.g. ["Pectoral", "Hombro", "Tríceps"]
    val isPr: Boolean = false,
    val prCount: Int = 0,
    val exercises: List<WorkoutExerciseSummary> = emptyList(),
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
    modifier: Modifier = Modifier,
    isExpandedDefault: Boolean = false
) {

    var expanded by remember { mutableStateOf(isExpandedDefault) }
    var showMenu by remember { mutableStateOf(false) }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    // Animation for corner radius
    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) 32.dp else 50.dp,
        label = "cornerRadius"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = LionTheme.colors.CardBackground,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        expanded = !expanded
                    }
                )
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (expanded) {
                // =================================================================
                // EXPANDED STATE (Visual Match to Figma)
                // =================================================================

                // 1. Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon
                    WorkoutIcon(
                        iconKey = workout.iconKey,
                        accentColor = workout.accentColor,
                        iconSize = 48
                    )

                    // Info
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = workout.routineName,
                            style = LionTypography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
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
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = SamsungIcons.Calendar,
                                        contentDescription = null,
                                        tint = LionTheme.colors.TextSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = workout.date,
                                        style = LionTypography.bodySmall,
                                        color = LionTheme.colors.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // PR Badge
                    if (workout.isPr || workout.prCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFFFF7D0)) // Light Yellow
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = SamsungIcons.Trophy,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706), // Dark Orange/Gold
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "+${workout.prCount} PR",
                                    style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFD97706)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Stats Row (Bubbles)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // TIEMPO
                    StatsBubble(
                        label = "TIEMPO",
                        value = "${workout.durationMinutes} min",
                        modifier = Modifier.weight(1f)
                    )
                    // VOLUMEN
                    StatsBubble(
                        label = "VOLUMEN",
                        value = workout.volumeKg,
                        modifier = Modifier.weight(1f)
                    )
                    // KCAL
                    StatsBubble(
                        label = "KCAL",
                        value = "${workout.caloriesBurned}",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 3. Exercises List
                if (workout.exercises.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        workout.exercises.take(3).forEach { exercise ->
                            ExerciseRowItem(exercise = exercise)
                        }
                        if (workout.exercises.size > 3) {
                            Text(
                                text = "+${workout.exercises.size - 3} ejercicios más...",
                                style = LionTypography.bodySmall,
                                color = LionTheme.colors.TextSecondary,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // 4. Muscle Tags
                if (workout.muscleGroups.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        workout.muscleGroups.take(3).forEach { muscle ->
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

                // 5. Footer (Stats breakdown & Actions)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Pill (Detailed Stats)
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
                                text = "${workout.activeMinutes} min",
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
                                imageVector = SamsungIcons.Workout,
                                contentDescription = null,
                                tint = LionTheme.colors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${workout.exerciseCount} Ejercicios",
                                style = LionTypography.bodyMedium,
                                color = LionTheme.colors.TextSecondary
                            )
                        }
                    }

                    // Right Actions
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Copy/Repeat Button
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(LionTheme.colors.Surface)
                                .clickable { onRepeatClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = SamsungIcons.ReplayWorkout,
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
                                .background(LionTheme.colors.Surface)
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
                // COLLAPSED STATE (Compact Row - Kept for flexibility)
                // =================================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WorkoutIcon(
                        iconKey = workout.iconKey,
                        accentColor = workout.accentColor,
                        iconSize = 32
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = workout.routineName,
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
                                    Icon(
                                        imageVector = SamsungIcons.Calendar,
                                        contentDescription = null,
                                        tint = LionTheme.colors.TextSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = workout.date,
                                        style = LionTypography.bodySmall,
                                        color = LionTheme.colors.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Compact Stats
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(LionTheme.colors.Surface)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = SamsungIcons.Workout, // Using person/workout icon
                                    contentDescription = null,
                                    tint = LionTheme.colors.TextSecondary,
                                    modifier = Modifier.size(14.dp) // Slightly larger than prev
                                )
                                Text(
                                    text = "${workout.exerciseCount} Ejer...",
                                    style = LionTypography.labelMedium.copy(fontSize = 12.sp),
                                    color = LionTheme.colors.TextSecondary
                                )
                            }
                        }
                    }

                    // Simple More Icon for collapsed
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(LionTheme.colors.Surface)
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

// =================================================================
// HELPERS
// =================================================================

@Composable
private fun ExerciseRowItem(exercise: WorkoutExerciseSummary) {
    val statusColor = when (exercise.status) {
        ExerciseStatus.COMPLETED -> Color(0xFF00E5FF) // Cyan
        ExerciseStatus.INCOMPLETE -> Color(0xFFE0E0E0) // Gray
        ExerciseStatus.NOT_PERFORMED -> Color(0xFFFF5252) // Red
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(LionTheme.colors.Surface.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Colored Indicator
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(18.dp) // Adjusted height
                .clip(RoundedCornerShape(2.dp))
                .background(statusColor)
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
        
        // Trophy Icon if applicable (Completed?)
        if (exercise.status == ExerciseStatus.COMPLETED && exercise.setsCompleted > 0) {
             Icon(
                 imageVector = SamsungIcons.Trophy,
                 contentDescription = null,
                 tint = Color(0xFFD97706),
                 modifier = Modifier.size(14.dp)
             )
        }

        // Stats
        Text(
            text = "${exercise.setsCompleted} Series • ${exercise.totalReps} Reps", // Simplification
            style = LionTypography.bodyMedium,
            color = LionTheme.colors.TextSecondary
        )
    }
}

@Composable
private fun StatsBubble(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(LionTheme.colors.Surface)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = LionTypography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            ),
            color = LionTheme.colors.TextSecondary.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = LionTypography.headlineSmall.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = LionTheme.colors.TextPrimary
        )
    }
}

@Composable
private fun WorkoutIcon(
    iconKey: String?,
    accentColor: Color,
    iconSize: Int,
    svgPath: String? = null // Add support for SVG Path
) {
    // Priority: 1. SVG Path, 2. Drawable Resource (via key), 3. Fallback

    if (svgPath != null) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(iconSize.dp)) {
            val canvasWidth = this.size.width
            val canvasHeight = this.size.height
            
            // Standard viewport is 24x24 for these paths usually? Or maybe we should just scale to fit.
            // Assuming 24x24 viewbox.
            val scaleX = canvasWidth / 24f
            val scaleY = canvasHeight / 24f
            
            withTransform({
                scale(scaleX, scaleY, pivot = androidx.compose.ui.geometry.Offset.Zero)
            }) {
                val path = androidx.compose.ui.graphics.vector.PathParser().parsePathString(svgPath).toPath()
                drawPath(path = path, color = accentColor)
            }
        }
        return
    }

    val iconResId = iconKey?.let { LionIcons.getDrawableResId(it) }

    if (iconResId != null) {
        Image(
            painter = painterResource(id = iconResId),
            contentDescription = null,
            colorFilter = ColorFilter.tint(LionTheme.colors.AccentUser),
            modifier = Modifier.size(iconSize.dp)
        )
    } else {
        // Fallback or if key is actually an SVG path (legacy/mistake handling)
        if (iconKey != null && iconKey.startsWith("M")) {
             androidx.compose.foundation.Canvas(modifier = Modifier.size(iconSize.dp)) {
                 val canvasWidth = this.size.width
                 val canvasHeight = this.size.height
                 
                 val scaleX = canvasWidth / 24f
                 val scaleY = canvasHeight / 24f

                 withTransform({
                     scale(scaleX, scaleY, pivot = androidx.compose.ui.geometry.Offset.Zero)
                 }) {
                     val path = androidx.compose.ui.graphics.vector.PathParser().parsePathString(iconKey).toPath()
                     drawPath(path = path, color = accentColor)
                 }
             }
        } else {
             // Gray fallback circle
             Box(
                 modifier = Modifier
                     .size(iconSize.dp)
                     .background(LionTheme.colors.TextSecondary.copy(alpha = 0.2f), androidx.compose.foundation.shape.CircleShape)
             )
        }
    }
}


private val SamsungIcons.Trophy: androidx.compose.ui.graphics.vector.ImageVector
    get() = SamsungIcons.Star // Fallback if Trophy not available, but should be added to icons if needed.
    
@Preview
@Composable
private fun PreviewWorkoutHistoryCardCollapsed() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF2F2F2))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            WorkoutHistoryCard(
                workout = WorkoutHistoryData(
                    id = "1",
                    routineName = "Empuje Pesado",
                    date = "2 de febrero, 2026",
                    durationMinutes = 75,
                    activeMinutes = 30,
                    exerciseCount = 6,
                    volumeKg = "12.5k",
                    caloriesBurned = 380,
                    accentColor = Color(0xFF00B0FF),
                    isPr = true,
                    prCount = 3,
                    muscleGroups = listOf("Pectoral", "Hombro", "Tríceps"),
                    exercises = listOf(
                        WorkoutExerciseSummary("1", "Press Banca", 3, 12, 100.0, ExerciseStatus.COMPLETED),
                        WorkoutExerciseSummary("2", "Press Militar", 3, 12, 60.0, ExerciseStatus.INCOMPLETE),
                        WorkoutExerciseSummary("3", "Fondos", 0, 0, 0.0, ExerciseStatus.NOT_PERFORMED)
                    )
                ),
                isExpandedDefault = false
            )
        }
    }
}

@Preview
@Composable
private fun PreviewWorkoutHistoryCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF2F2F2))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            WorkoutHistoryCard(
                workout = WorkoutHistoryData(
                    id = "1",
                    routineName = "Empuje Pesado",
                    date = "2 de febrero, 2026",
                    durationMinutes = 75,
                    activeMinutes = 30,
                    exerciseCount = 6,
                    volumeKg = "12.5k",
                    caloriesBurned = 380,
                    accentColor = Color(0xFF00B0FF),
                    isPr = true,
                    prCount = 3,
                    muscleGroups = listOf("Pectoral", "Hombro", "Tríceps"),
                    exercises = listOf(
                        WorkoutExerciseSummary("1", "Press Banca", 3, 12, 100.0, ExerciseStatus.COMPLETED),
                        WorkoutExerciseSummary("2", "Press Militar", 3, 12, 60.0, ExerciseStatus.INCOMPLETE),
                        WorkoutExerciseSummary("3", "Fondos", 0, 0, 0.0, ExerciseStatus.NOT_PERFORMED)
                    )
                ),
                isExpandedDefault = true
            )
        }
    }
}