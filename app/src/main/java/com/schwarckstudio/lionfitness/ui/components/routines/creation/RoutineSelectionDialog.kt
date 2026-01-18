package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.schwarckstudio.lionfitness.ui.components.routines.Routine
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun RoutineSelectionDialog(
    routines: List<Routine>,
    onDismissRequest: () -> Unit,
    onRoutineSelected: (Routine) -> Unit,
    onCreateNewRoutineClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
                .clip(RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(
                containerColor = LionTheme.colors.Background
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // 1. Header with Close Button
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.create_weekly_routine_select_routine),
                        style = LionTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                    
                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.common_close),
                            tint = LionTheme.colors.TextPrimary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))

                // 2. Segmented Control / Tabs
                var selectedTab by remember { mutableStateOf(0) } // 0 = Rutinas, 1 = Ejercicios
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(LionTheme.colors.SurfaceVariant.copy(alpha = 0.5f)) // Light gray background
                        .padding(4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Tab 1: Rutinas
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(if(selectedTab == 0) LionTheme.colors.Background else Color.Transparent)
                                .clickable { selectedTab = 0 },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.nav_routines),
                                style = LionTypography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = if(selectedTab == 0) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
                            )
                        }
                        
                        // Tab 2: Ejercicios
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(if(selectedTab == 1) LionTheme.colors.Background else Color.Transparent)
                                .clickable { selectedTab = 1 }, // Or disabled if requested
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.nav_exercises),
                                style = LionTypography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = if(selectedTab == 1) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Section Title
                Text(
                    text = stringResource(R.string.dialog_select_routine_individual),
                    style = LionTypography.labelSmall,
                    color = LionTheme.colors.TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // 4. List Content
                Box(modifier = Modifier.weight(1f)) {
                    if (routines.isEmpty()) {
                         Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.dialog_no_routines),
                                style = LionTypography.bodyMedium,
                                color = LionTheme.colors.TextSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            items(routines) { routine ->
                                CompactRoutineSelectionItem(
                                    routine = routine,
                                    onClick = { onRoutineSelected(routine) }
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // 5. Footer: Create New Button
                Surface(
                    onClick = onCreateNewRoutineClick,
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = LionTheme.colors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.create_weekly_routine_create_new),
                                style = LionTypography.labelMedium,
                                color = LionTheme.colors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompactRoutineSelectionItem(
    routine: Routine,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = LionTheme.colors.Background, // Or CardBackground
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = routine.name,
                    style = LionTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = LionTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Subtitle: "5 Ejercicios • Principiante"
                Text(
                    text = "${routine.exercisesCount} Ejercicios • ${routine.difficulty}",
                    style = LionTypography.bodySmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            // Plus Button Circle
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.dp, LionTheme.colors.CardBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                 Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Seleccionar",
                    tint = LionTheme.colors.TextSecondary, // Or Accent if preferred
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
