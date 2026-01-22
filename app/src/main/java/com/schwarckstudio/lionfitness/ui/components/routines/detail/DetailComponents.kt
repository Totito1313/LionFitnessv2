package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement
import com.schwarckstudio.lionfitness.ui.components.routines.creation.DetailValueCard
import com.schwarckstudio.lionfitness.ui.components.routines.creation.SupplementItem
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.ui.draw.rotate

/**
 * Stat card for detail screens (Premium look)
 */
@Composable
fun DetailStatCard(
    label: String,
    value: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp), // Fixed height for consistency
        shape = RoundedCornerShape(20.dp),
        color = LionTheme.colors.CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.5f))
        // shadowElevation = 2.dp // Omitted as LionTheme seems flat/border based
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = LionTheme.colors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    style = LionTypography.labelMedium,
                    color = LionTheme.colors.TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = LionTypography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                color = LionTheme.colors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Tab selector for detail screens (Pill style)
 */
@Composable
fun DetailTabs(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(100.dp))
            .background(LionTheme.colors.SurfaceVariant, RoundedCornerShape(100.dp))
            .padding(4.dp)
            .height(IntrinsicSize.Min)
    ) {
        val tabCount = tabs.size
        
        // Calculate bias based on selected index
        val biasStep = if (tabCount > 1) 2f / (tabCount - 1) else 0f
        val targetBias = -1f + (selectedTabIndex * biasStep)

        // Sliding Indicator using Bias
        val indicatorBias by animateFloatAsState(
            targetValue = targetBias,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "indicatorBias"
        )

        // Indicator Box
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(1f / tabCount)
                .align(BiasAlignment(indicatorBias, 0f))
                .shadow(elevation = 2.dp, shape = RoundedCornerShape(100.dp))
                .background(LionTheme.colors.Primary, RoundedCornerShape(100.dp))
        )

        // Tab Content
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, title ->
                DetailTabItem(
                    text = title,
                    isSelected = selectedTabIndex == index,
                    onClick = { onTabSelected(index) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DetailTabItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor by animateColorAsState(
        targetValue = if (isSelected) LionTheme.colors.OnPrimary else LionTheme.colors.TextSecondary,
        label = "tabText"
    )
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = LionTypography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = textColor,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Section header for detail screens
 */
@Composable
fun DetailSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = LionTypography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
            color = LionTheme.colors.TextPrimary
        )
        action?.invoke()
    }
}

/**
 * Exercise item for routine detail (Premium List Item)
 */
@Composable
fun ExercisePreviewItem(
    name: String,
    sets: Int,
    reps: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = LionTheme.colors.CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Number badge or icon could go here
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(LionTheme.colors.Background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = SamsungIcons.Workout,
                        contentDescription = null,
                        tint = LionTheme.colors.AccentBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = name,
                        style = LionTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = LionTheme.colors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = LionTheme.colors.Background,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "$sets ${stringResource(R.string.common_sets)}",
                                style = LionTypography.labelSmall,
                                color = LionTheme.colors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$reps ${stringResource(R.string.common_reps)}",
                            style = LionTypography.labelSmall,
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                }
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f)
            )
        }
    }
}

/**
 * Routine list item for weekly/program detail
 */
@Composable
fun RoutineListItem(
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = LionTheme.colors.CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(LionTheme.colors.Background, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SamsungIcons.Workout,
                    contentDescription = null,
                    tint = LionTheme.colors.AccentUser,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = LionTypography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
                    color = LionTheme.colors.TextPrimary,
                     maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = LionTypography.bodySmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f)
            )
        }
    }
}

/**
 * Day schedule item for weekly routine detail
 */
@Composable
fun DayScheduleItem(
    dayName: String,
    routineName: String?,
    isToday: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val borderColor = if (isToday) LionTheme.colors.Primary else LionTheme.colors.CardBorder.copy(alpha = 0.5f)
    val backgroundColor = if (isToday) LionTheme.colors.Primary.copy(alpha = 0.05f) else LionTheme.colors.CardBackground
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Day indicator
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isToday) LionTheme.colors.Primary else LionTheme.colors.Background,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = dayName.take(3).uppercase(),
                        style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isToday) Color.White else LionTheme.colors.TextSecondary
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dayName,
                    style = LionTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = LionTheme.colors.TextPrimary
                )
                if (routineName != null) {
                    Text(
                        text = routineName,
                        style = LionTypography.bodyMedium,
                        color = LionTheme.colors.Primary
                    )
                } else {
                    Text(
                        text = stringResource(R.string.weekly_routine_rest_day),
                        style = LionTypography.bodyMedium,
                        color = LionTheme.colors.TextSecondary.copy(alpha = 0.7f)
                    )
                }
            }
            
            if (routineName != null) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f)
                )
            }
        }
    }
}

/**
 * Phase card for program detail
 */
@Composable
fun PhaseDetailCard(
    phaseNumber: Int,
    phaseName: String,
    weekRange: String,
    focus: String,
    weeklyRoutinesCount: Int,
    description: String = "",
    calories: Int? = null,
    dietType: String? = null,
    supplements: List<PhaseSupplement> = emptyList(),
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f, 
        label = "arrowRotation"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick, // Only external click handler, remove expansion toggle from here
        shape = RoundedCornerShape(24.dp),
        color = LionTheme.colors.CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(LionTheme.colors.Primary.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = phaseNumber.toString(),
                            style = LionTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = LionTheme.colors.Primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = phaseName,
                        style = LionTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                }
                
                Surface(
                    color = LionTheme.colors.Background,
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder)
                ) {
                    Text(
                        text = weekRange,
                        style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = LionTheme.colors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Divider(color = LionTheme.colors.CardBorder.copy(alpha = 0.3f), thickness = 1.dp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Info row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.create_program_phase_focus).uppercase(),
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = focus,
                        style = LionTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = LionTheme.colors.TextPrimary
                    )
                }
                
                // Show expand icon instead of routines count if detailed info exists, or next to it
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.nav_routines).uppercase(),
                            style = LionTypography.labelSmall,
                            color = LionTheme.colors.TextSecondary.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$weeklyRoutinesCount",
                            style = LionTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = LionTheme.colors.TextPrimary
                        )
                    }
                    
                    if (description.isNotBlank() || calories != null || dietType != null || supplements.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(16.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        // Wrap icon in a Box with localized click (or IconButton)
                        Box(
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = false, radius = 24.dp), // Initial bounded ripple
                                    onClick = { isExpanded = !isExpanded }
                                )
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = "Expand",
                                tint = LionTheme.colors.TextSecondary,
                                modifier = Modifier.rotate(rotationState)
                            )
                        }
                    }
                }
            }
            
            // Expanded Details
            AnimatedVisibility(
                visible = isExpanded && (description.isNotBlank() || calories != null || dietType != null || supplements.isNotEmpty()),
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Divider(color = LionTheme.colors.CardBorder.copy(alpha = 0.3f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Description
                    if (description.isNotBlank()) {
                        Text(
                            text = "NOTAS DE LA FASE",
                            style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LionTheme.colors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = description,
                            style = LionTypography.bodyMedium,
                            color = LionTheme.colors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    
                    // Nutrition
                    if (calories != null || dietType != null) {
                        Text(
                            text = "NUTRICIÓN",
                            style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LionTheme.colors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                             // Calories
                            DetailValueCard(
                                modifier = Modifier.weight(1f),
                                iconVector = SamsungIcons.Fire,
                                iconTint = Color(0xFFFF9800),
                                mainValue = calories?.toString() ?: "—",
                                subLabel = "KCAL DIARIAS",
                                showEdit = false
                            )
                            // Diet Type
                            DetailValueCard(
                                modifier = Modifier.weight(1f),
                                iconVector = SamsungIcons.InfoOutline,
                                iconTint = Color(0xFF4CAF50),
                                mainValue = dietType?.takeIf { it.isNotBlank() } ?: "—",
                                subLabel = "TIPO DE DIETA",
                                showEdit = false
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    
                    // Supplements
                    if (supplements.isNotEmpty()) {
                        Text(
                            text = "SUPLEMENTACIÓN",
                            style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LionTheme.colors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            supplements.forEach { supp ->
                                SupplementItem(
                                    supplement = supp,
                                    onClick = {} 
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Start workout FAB for detail screens
 */
@Composable
fun StartWorkoutButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    enabled: Boolean = true
) {
    val buttonText = text ?: stringResource(R.string.active_workout_start_button)
    
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = LionTheme.colors.Primary,
            contentColor = LionTheme.colors.OnPrimary,
            disabledContainerColor = LionTheme.colors.CardBorder,
            disabledContentColor = LionTheme.colors.TextSecondary
        ),
        shape = RoundedCornerShape(28.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
    ) {
        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = buttonText,
            style = LionTypography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp)
        )
    }
}
