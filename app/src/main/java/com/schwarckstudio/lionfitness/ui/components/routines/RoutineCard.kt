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
        val iconKey: String? = null // Custom icon key for routine
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoutineCard(
        routine: Routine,
        onClick: () -> Unit = {},
        onCopyClick: () -> Unit = {},
        onEditClick: () -> Unit = {},
        onDeleteClick: () -> Unit = {},
        modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val cornerRadius by
            animateDpAsState(targetValue = if (expanded) 24.dp else 50.dp, label = "cornerRadius")

    Column(
            modifier =
                    modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(cornerRadius))
                            .background(LionTheme.colors.CardBackground)
                            .combinedClickable(
                                    onClick = onClick,
                                    onLongClick = { expanded = !expanded }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (expanded) {
            // =================================================================
            // EXPANDED STATE
            // =================================================================
            Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
            ) {
                // Icon
                val iconResId1 = routine.iconKey?.let { LionIcons.getDrawableResId(it) }
                if (iconResId1 != null) {
                    Icon(
                            painter = androidx.compose.ui.res.painterResource(id = iconResId1),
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

                // Info
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                            text = routine.name,
                            style =
                                    LionTypography.titleMedium.copy(
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                    ),
                            color = LionTheme.colors.TextPrimary
                    )
                    Text(
                            text = routine.description, // Muscles
                            style = LionTypography.bodyMedium,
                            color = LionTheme.colors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                    )
                    Text(
                            text = routine.difficulty,
                            style = LionTypography.bodyMedium,
                            color = LionTheme.colors.TextSecondary
                    )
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
                        modifier =
                                Modifier.clip(RoundedCornerShape(50.dp))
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
                                text = "${routine.estimatedMinutes} min",
                                style = LionTypography.labelMedium,
                                color = LionTheme.colors.TextSecondary
                        )
                    }

                    // Exercises
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                                imageVector = SamsungIcons.EnergyScore,
                                contentDescription = null,
                                tint = LionTheme.colors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                        )
                        Text(
                                text =
                                        "${routine.exercisesCount} ${stringResource(R.string.nav_exercises)}",
                                style = LionTypography.labelMedium,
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
                                                    RoundedCornerShape(24.dp)
                                            ) // Similar to image square-ish
                                            .background(LionTheme.colors.Background)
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
                                            .background(LionTheme.colors.Background)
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Icon
                val iconResId2 = routine.iconKey?.let { LionIcons.getDrawableResId(it) }
                if (iconResId2 != null) {
                    Icon(
                            painter = androidx.compose.ui.res.painterResource(id = iconResId2),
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text(
                            text = routine.name,
                            style = LionTypography.titleMedium.copy(fontSize = 16.sp),
                            color = LionTheme.colors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                    Text(
                            text = routine.description,
                            style = LionTypography.bodyMedium.copy(fontSize = 14.sp),
                            color = LionTheme.colors.TextSecondary,
                            maxLines = 1, // Reduced lines for compact
                            overflow = TextOverflow.Ellipsis
                    )
                }

                // 3. Stats Block (Compact Column)
                Column(
                        modifier =
                                Modifier.clip(RoundedCornerShape(20.dp))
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
                                imageVector = SamsungIcons.EnergyScore,
                                contentDescription = null,
                                tint = LionTheme.colors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                        )
                        Text(
                                text =
                                        "${routine.exercisesCount} ${stringResource(R.string.nav_exercises_short)}...",
                                style = LionTypography.labelMedium.copy(fontSize = 12.sp),
                                color = LionTheme.colors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 4. Actions (Only More button in collapsed? Or both? Original had both. I'll keep
                // both for consistency)
                Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    // For compactness, maybe hide copy? No, keep functionality.
                    Box(
                            modifier =
                                    Modifier.size(40.dp)
                                            .clip(CircleShape)
                                            .background(LionTheme.colors.Background)
                                            .clickable { onCopyClick() },
                            contentAlignment = Alignment.Center
                    ) {
                        Icon(
                                imageVector = SamsungIcons.Copy,
                                contentDescription = "Copiar",
                                tint = LionTheme.colors.TextPrimary,
                                modifier = Modifier.size(20.dp)
                        )
                    }
                    Box(
                            modifier =
                                    Modifier.size(40.dp)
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
                        // Dropdown needs to be here as well for this state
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

@Preview
@Composable
private fun PreviewRoutineCard() {
    LionFitnessTheme {
        Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
            RoutineCard(
                    routine =
                            Routine(
                                    id = "1",
                                    name = "Nombre de Rutina",
                                    description = "Músculos\nDificultad",
                                    imageUrl = "",
                                    exercisesCount = 6,
                                    estimatedMinutes = 30,
                                    accentColor = Color.Blue,
                                    difficulty = "Principiante"
                            )
            )
        }
    }
}
