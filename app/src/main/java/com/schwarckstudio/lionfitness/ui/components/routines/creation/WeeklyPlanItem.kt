package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.routines.Routine
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun WeeklyPlanItem(
    dayName: String,
    assignedRoutines: List<Routine>, // Changed to List
    isRestDay: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleRest: (Boolean) -> Unit, // true = Rest, false = Train
    onImportClick: () -> Unit,
    onBuildClick: () -> Unit,
    onRemoveClick: (Int) -> Unit // Now takes index
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(LionTheme.colors.CardBackground)
            .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(24.dp))
            .clickable { onToggleExpand() }
            .padding(16.dp)
    ) {
        // Header Row
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Day Circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black), // Figma shows black
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dayName.first().toString(),
                    color = Color.White,
                    style = LionTypography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Day Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = dayName,
                    style = LionTypography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = LionTheme.colors.TextPrimary
                )
                Text(
                    text = if (isRestDay) stringResource(R.string.weekly_routine_rest_day) else "${assignedRoutines.size} ${stringResource(R.string.weekly_plan_blocks_suffix)}",
                    style = LionTypography.labelMedium,
                    color = if (isRestDay) LionTheme.colors.TextSecondary else LionTheme.colors.AccentBlue
                )
            }

            // Arrow Icon
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        // Expanded Content
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier.padding(top = 16.dp)
            ) {
                // Toggle Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(LionTheme.colors.Background), 
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Training Option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (!isRestDay) LionTheme.colors.CardBackground else Color.Transparent)
                            .clickable { onToggleRest(false) } // Set to Train
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                             Icon(
                                imageVector = SamsungIcons.Bolt,
                                contentDescription = null,
                                tint = if (!isRestDay) LionTheme.colors.AccentBlue else LionTheme.colors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.create_program_training_tab),
                                style = LionTypography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = if (!isRestDay) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
                            )
                        }
                    }

                    // Rest Option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isRestDay) LionTheme.colors.CardBackground else Color.Transparent)
                            .clickable { onToggleRest(true) } // Set to Rest
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                         Row(verticalAlignment = Alignment.CenterVertically) {
                             Icon(
                                imageVector = SamsungIcons.Time, // Using Time as placeholder for rest/sleep
                                contentDescription = null,
                                tint = if (isRestDay) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.weekly_routine_rest_day),
                                style = LionTypography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = if (isRestDay) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Content based on selection
                if (!isRestDay) {
                    // List of Assigned Routines (Blocks)
                    if (assignedRoutines.isNotEmpty()) {
                        assignedRoutines.forEachIndexed { index, routine ->
                            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                                Text(
                                    text = String.format(stringResource(R.string.weekly_plan_block_n), index + 1),
                                    style = LionTypography.labelSmall,
                                    color = LionTheme.colors.TextSecondary,
                                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(LionTheme.colors.Surface)
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = routine.name,
                                            style = LionTypography.titleSmall,
                                            color = LionTheme.colors.TextPrimary
                                        )
                                        Text(
                                            text = "${routine.exercisesCount} Ejercicios • ${routine.estimatedMinutes} min",
                                            style = LionTypography.bodySmall,
                                            color = LionTheme.colors.TextSecondary
                                        )
                                    }
                                    // Remove Icon
                                    Icon(
                                        imageVector = Icons.Default.Close, 
                                        contentDescription = stringResource(R.string.common_remove),
                                        tint = LionTheme.colors.AccentRed,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable { onRemoveClick(index) }
                                    )
                                }
                            }
                        }
                        
                        Text(
                            text = stringResource(R.string.weekly_plan_add_block),
                            style = LionTypography.labelSmall,
                            color = LionTheme.colors.TextSecondary,
                            modifier = Modifier.padding(bottom = 8.dp, top = 4.dp, start = 4.dp)
                        )
                    } else {
                        // Empty State Visual
                         Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp) // Smaller empty state if creating blocks
                                .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(16.dp)) 
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.weekly_plan_no_blocks),
                                style = LionTypography.bodyMedium,
                                color = LionTheme.colors.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Action Buttons (Always visible to add blocks)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Import Button
                        Button(
                            onClick = onImportClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LionTheme.colors.Background, // Light gray
                                contentColor = LionTheme.colors.TextPrimary
                            ),
                            shape = RoundedCornerShape(24.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LibraryBooks, 
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.common_import))
                        }

                        // Build Button
                        Button(
                            onClick = onBuildClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black, // Black pill
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.common_build))
                        }
                    }
                } else {
                    // Rest State
                    Text(
                        text = stringResource(R.string.weekly_plan_rest_assigned),
                        style = LionTypography.bodyMedium,
                        color = LionTheme.colors.TextSecondary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}
