package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing

data class WeeklyRoutineData(
        val id: String,
        val title: String,
        val tag: String, // "EN USO", "Hace 3 meses"
        val isActive: Boolean,
        val workouts: List<WeeklyRoutineWorkout>,
        val daysPerWeek: Int,
        val totalWorkouts: Int,
        val difficulty: Float, // New field for difficulty star/score
        val quality: Float, // New field for composition quality
        val isImported: Boolean = false,
        val iconKey: String? = null // Custom icon for weekly routine
)

data class WeeklyRoutineWorkout(
        val id: String,
        val letter: String, // "L", "M", "X"
        val title: String, // "Pecho y Bíceps"
        val subtitle: String // "Press Banca • Curl Barra..."
)

@Composable
fun WeeklyRutineCard(
        data: WeeklyRoutineData,
        onDetailsClick: () -> Unit,
        onActionClick: () -> Unit, // Start or Stop
        onEditClick: (String) -> Unit = {},
        onCopyClick: (String) -> Unit = {},
        onDeleteClick: (String) -> Unit = {},
        modifier: Modifier = Modifier
) {
    val backgroundColor =
            if (data.isActive) LionTheme.colors.Primary else LionTheme.colors.CardBackground
    val contentColor =
            if (data.isActive) LionTheme.colors.OnPrimary else LionTheme.colors.TextPrimary
    val subTextColor =
            if (data.isActive) LionTheme.colors.OnPrimary.copy(alpha = 0.7f)
            else LionTheme.colors.TextSecondary

    var isExpanded by remember { mutableStateOf(false) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    Box(
            modifier =
                    modifier.fillMaxWidth()
                            .shadow(
                                    elevation = if (data.isActive) 8.dp else 2.dp,
                                    shape = RoundedCornerShape(28.dp),
                                    spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.15f)
                            )
                            .clip(RoundedCornerShape(28.dp))
                            .background(backgroundColor)
                            .clickable { onDetailsClick() }
                            .padding(Spacing.lg)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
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
                                tint =
                                        if (data.isActive) LionTheme.colors.OnPrimary
                                        else LionTheme.colors.AccentUser,
                                modifier = Modifier.size(36.dp)
                        )
                    } else {
                        Icon(
                                imageVector = SamsungIcons.Workout,
                                contentDescription = null,
                                tint =
                                        if (data.isActive) LionTheme.colors.OnPrimary
                                        else LionTheme.colors.AccentUser,
                                modifier = Modifier.size(36.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        if (data.isActive) {
                            Surface(
                                    color = LionTheme.colors.OnPrimary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                        text = data.tag.uppercase(),
                                        style = LionTypography.labelSmall,
                                        color = LionTheme.colors.OnPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier =
                                                Modifier.padding(
                                                        horizontal = Spacing.md,
                                                        vertical = 6.dp
                                                )
                                )
                            }
                        } else {
                            Text(
                                    text = data.tag,
                                    style = LionTypography.labelSmall,
                                    color = subTextColor
                            )
                        }

                        Text(
                                text = data.title,
                                style =
                                        LionTypography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold
                                        ),
                                color = contentColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box {
                    IconButton(
                            onClick = { isMenuExpanded = true },
                            modifier = Modifier.size(24.dp).offset(x = 0.dp, y = (-4).dp)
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

            // --- BODY (Workouts List) ---
            Column(
                    modifier =
                            Modifier.fillMaxWidth()
                                    .background(
                                            color =
                                                    if (data.isActive)
                                                            LionTheme.colors.OnPrimary.copy(
                                                                    alpha = 0.1f
                                                            )
                                                    else LionTheme.colors.Background,
                                            shape = RoundedCornerShape(24.dp)
                                    )
                                    .padding(Spacing.md)
                                    .animateContentSize(
                                            animationSpec =
                                                    spring(
                                                            dampingRatio =
                                                                    Spring.DampingRatioNoBouncy,
                                                            stiffness = Spring.StiffnessLow
                                                    )
                                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                val workoutsToShow = if (isExpanded) data.workouts else data.workouts.take(3)

                workoutsToShow.forEach { workout ->
                    WeeklyRoutineWorkoutItem(workout = workout, isActiveCard = data.isActive)
                }

                if (data.workouts.size > 3) {
                    val remaining = data.workouts.size - 3
                    Box(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .clickable { isExpanded = !isExpanded }
                                            .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                    ) {
                        Text(
                                text = if (isExpanded) "Ver menos" else "+ $remaining días más",
                                style =
                                        LionTypography.labelSmall.copy(
                                                fontWeight = FontWeight.Medium
                                        ),
                                color = subTextColor
                        )
                    }
                }
            }

            // --- FOOTER ---
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
            ) {
                // Days per week & Stats
                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    // Weekly Frequency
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
                                text = "${data.daysPerWeek}/7 días",
                                style = LionTypography.bodyMedium,
                                color = subTextColor
                        )
                    }

                    // Difficulty Star (Visual Aid)
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Icon(
                                imageVector = SamsungIcons.AI, // Use AI icon as requested
                                contentDescription = null,
                                tint = LionTheme.colors.AccentOrange,
                                modifier = Modifier.size(16.dp)
                        )
                        Text(
                                text = String.format("%.1f", data.difficulty),
                                style = LionTypography.bodyMedium,
                                color = subTextColor
                        )
                    }
                }

                // Actions
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    if (data.isActive) {
                        // DETENER Button
                        Button(
                                onClick = onActionClick,
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor =
                                                        LionTheme.colors.AccentRed.copy(
                                                                alpha = 0.15f
                                                        ),
                                                contentColor = LionTheme.colors.AccentRed
                                        ),
                                contentPadding =
                                        PaddingValues(horizontal = Spacing.md, vertical = 0.dp),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                    imageVector = SamsungIcons.Stop,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(Spacing.xs))
                            Text(text = "Detener", style = LionTypography.labelMedium)
                        }
                    } else {
                        // INICIAR Button
                        Button(
                                onClick = onActionClick,
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = LionTheme.colors.Primary,
                                                contentColor = LionTheme.colors.OnPrimary
                                        ),
                                contentPadding =
                                        PaddingValues(horizontal = Spacing.lg, vertical = 0.dp),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                    imageVector = SamsungIcons.Play,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(Spacing.xs))
                            Text(text = "Iniciar", style = LionTypography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyRoutineWorkoutItem(workout: WeeklyRoutineWorkout, isActiveCard: Boolean) {
    val circleColor = if (isActiveCard) LionTheme.colors.OnPrimary else LionTheme.colors.Primary
    val letterColor = if (isActiveCard) LionTheme.colors.Primary else LionTheme.colors.OnPrimary
    val titleColor =
            if (isActiveCard) LionTheme.colors.OnPrimary.copy(alpha = 0.9f)
            else LionTheme.colors.TextPrimary
    val subtitleColor =
            if (isActiveCard) LionTheme.colors.OnPrimary.copy(alpha = 0.6f)
            else LionTheme.colors.TextSecondary

    Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        // Circle Letter
        Box(
                modifier = Modifier.size(28.dp).background(circleColor, CircleShape),
                contentAlignment = Alignment.Center
        ) {
            Text(
                    text = workout.letter,
                    style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = letterColor
            )
        }

        // Text Info
        Column {
            Text(
                    text = workout.title,
                    style = LionTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = titleColor
            )
            Text(
                    text = workout.subtitle,
                    style = LionTypography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
private fun PreviewWeeklyRoutineCardActive() {
    LionTheme.colors.run {
        val data =
                WeeklyRoutineData(
                        id = "1",
                        title = "Mi Rutina de Volumen",
                        tag = "EN USO",
                        isActive = true,
                        daysPerWeek = 5,
                        totalWorkouts = 5,
                        difficulty = 3.5f,
                        quality = 95f,
                        workouts =
                                listOf(
                                        WeeklyRoutineWorkout(
                                                "1",
                                                "L",
                                                "Pecho y Bíceps",
                                                "Press Banca • Curl Barra • Aperturas"
                                        ),
                                        WeeklyRoutineWorkout(
                                                "2",
                                                "M",
                                                "Espalda y Tríceps",
                                                "Dominadas • Fondos • Remo con Barra"
                                        ),
                                        WeeklyRoutineWorkout(
                                                "3",
                                                "X",
                                                "Pierna Completa",
                                                "Sentadilla Libre • Peso Muerto Rumano • Prensa"
                                        )
                                )
                )
        Box(modifier = Modifier.padding(16.dp)) {
            WeeklyRutineCard(data = data, onDetailsClick = {}, onActionClick = {})
        }
    }
}

@Preview
@Composable
private fun PreviewWeeklyRoutineCardInactive() {
    LionTheme.colors.run {
        val data =
                WeeklyRoutineData(
                        id = "2",
                        title = "Definición Verano",
                        tag = "Hace 3 meses",
                        isActive = false,
                        daysPerWeek = 6,
                        totalWorkouts = 6,
                        difficulty = 4.2f,
                        quality = 92f,
                        workouts =
                                listOf(
                                        WeeklyRoutineWorkout(
                                                "1",
                                                "L",
                                                "Full Body A",
                                                "Sentadilla • Press Banca • Remo Pendlay"
                                        ),
                                        WeeklyRoutineWorkout(
                                                "2",
                                                "M",
                                                "HIIT & Core",
                                                "Sprints • Burpees • Plancha Abdominal"
                                        ),
                                        WeeklyRoutineWorkout(
                                                "3",
                                                "X",
                                                "Full Body B",
                                                "Peso Muerto • Press Militar • Dominadas"
                                        )
                                )
                )
        Box(modifier = Modifier.padding(16.dp)) {
            WeeklyRutineCard(data = data, onDetailsClick = {}, onActionClick = {})
        }
    }
}
