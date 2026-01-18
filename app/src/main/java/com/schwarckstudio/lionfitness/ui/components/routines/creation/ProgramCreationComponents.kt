package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseFocus
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseTab

import androidx.compose.material.icons.outlined.LibraryBooks
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

// Data classes for UI state
data class WeeklyRoutineUi(
    val id: String,
    val name: String,
    val daysCount: Int,
    val focus: String
)

@Composable
fun PhaseItem(
    phaseNumber: Int,
    phaseName: String,
    phaseFocus: PhaseFocus,
    startWeek: Int,
    durationWeeks: Int,
    selectedTab: PhaseTab,
    routines: List<WeeklyRoutineUi>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onImportClick: () -> Unit,
    onBuildClick: () -> Unit,
    onFocusChange: (PhaseFocus) -> Unit,
    onTabChange: (PhaseTab) -> Unit,
    onNameChange: (String) -> Unit,
    onRemoveRoutine: (Int) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f, 
        label = "arrowRotation"
    )
    
    var showMoreMenu by remember { mutableStateOf(false) }
    var showFocusMenu by remember { mutableStateOf(false) }
    
    // Routine count label (e.g., "3 Semanas" based on assigned routines)
    val routineCount = routines.size
    val weekLabel = if (routineCount == 1) "$routineCount Semana" else "$routineCount Semanas"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = LionTheme.colors.CardBackground
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left side content
                Column(modifier = Modifier.weight(1f)) {
                    // Week Count Tag
                    Surface(
                        color = LionTheme.colors.Surface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = weekLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = LionTheme.colors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Editable Phase Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "${stringResource(R.string.program_phases_label)} $phaseNumber: ",
                            style = MaterialTheme.typography.titleMedium,
                            color = LionTheme.colors.TextPrimary
                        )
                        BasicTextField(
                            value = phaseName,
                            onValueChange = onNameChange,
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                color = LionTheme.colors.TextPrimary
                            ),
                            cursorBrush = SolidColor(LionTheme.colors.Primary),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Focus Row with Dropdown
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { showFocusMenu = true }
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = LionTheme.colors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${stringResource(R.string.create_program_phase_focus)}: ${phaseFocus.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = LionTheme.colors.TextSecondary
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = LionTheme.colors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        
                        // Focus Dropdown Menu
                        LionDropDownMenu(
                            expanded = showFocusMenu,
                            onDismissRequest = { showFocusMenu = false },
                            offset = DpOffset(0.dp, 4.dp)
                        ) {
                            PhaseFocus.entries.forEach { focus ->
                                LionDropdownMenuItem(
                                    text = focus.label,
                                    onClick = {
                                        onFocusChange(focus)
                                        showFocusMenu = false
                                    },
                                    icon = if (focus == phaseFocus) Icons.Outlined.Check else null,
                                    iconColor = LionTheme.colors.Primary
                                )
                            }
                        }
                    }
                }

                // Right side actions
                Row {
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = LionTheme.colors.TextSecondary
                            )
                        }
                        
                        // More Options Dropdown
                        LionDropDownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            offset = DpOffset(0.dp, 0.dp)
                        ) {
                            LionDropdownMenuItem(
                                text = "Duplicar Fase",
                                onClick = {
                                    onDuplicate()
                                    showMoreMenu = false
                                },
                                icon = SamsungIcons.Copy
                            )
                            LionDropdownMenuItem(
                                text = "Eliminar Fase",
                                onClick = {
                                    onDelete()
                                    showMoreMenu = false
                                },
                                icon = SamsungIcons.Delete,
                                textColor = LionTheme.colors.Error,
                                iconColor = LionTheme.colors.Error
                            )
                        }
                    }
                    
                    IconButton(onClick = onToggleExpand) {
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Expand",
                            tint = LionTheme.colors.TextSecondary,
                            modifier = Modifier.rotate(rotationState)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 24.dp)) {
                    // Segmented Control (Entrenamiento / Descarga)
                    PhaseTabSelector(
                        selectedTab = selectedTab,
                        onTabChange = onTabChange
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Content based on selected tab
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            (fadeIn() + slideInVertically { it / 4 }) togetherWith 
                            (fadeOut() + slideOutVertically { -it / 4 })
                        },
                        label = "tabContent"
                    ) { tab ->
                        when (tab) {
                            PhaseTab.TRAINING -> {
                                TrainingTabContent(
                                    routines = routines,
                                    onImportClick = onImportClick,
                                    onBuildClick = onBuildClick,
                                    onRemoveRoutine = onRemoveRoutine
                                )
                            }
                            PhaseTab.DELOAD -> {
                                DeloadTabContent()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhaseTabSelector(
    selectedTab: PhaseTab,
    onTabChange: (PhaseTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabShape = RoundedCornerShape(24.dp)
    
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(LionTheme.colors.Surface, RoundedCornerShape(24.dp))
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / 2
        
        // Animated pill background
        val targetOffset by animateDpAsState(
            targetValue = if (selectedTab == PhaseTab.TRAINING) 0.dp else tabWidth,
            animationSpec = tween(durationMillis = 250),
            label = "tabOffset"
        )
        
        // Sliding pill indicator
        Box(
            modifier = Modifier
                .offset(x = targetOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .background(LionTheme.colors.CardBackground, tabShape)
                .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.5f), tabShape)
        )
        
        // Tab buttons
        Row(modifier = Modifier.fillMaxSize()) {
            // Entrenamiento Tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(tabShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple()
                    ) { onTabChange(PhaseTab.TRAINING) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.create_program_training_tab),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selectedTab == PhaseTab.TRAINING) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (selectedTab == PhaseTab.TRAINING) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
                )
            }
            
            // Descarga Tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(tabShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple()
                    ) { onTabChange(PhaseTab.DELOAD) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.create_program_deload_tab),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selectedTab == PhaseTab.DELOAD) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (selectedTab == PhaseTab.DELOAD) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun TrainingTabContent(
    routines: List<WeeklyRoutineUi>,
    onImportClick: () -> Unit,
    onBuildClick: () -> Unit,
    onRemoveRoutine: (Int) -> Unit
) {
    Column {
        Text(
            text = "RUTINAS SEMANALES ASIGNADAS",
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        routines.forEachIndexed { index, routine ->
            WeeklyRoutineItem(
                routine = routine,
                onRemove = { onRemoveRoutine(index) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Button Row: Importar + Armar (Same style as WeeklyPlanItem)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Import Button (Gray)
            Button(
                onClick = onImportClick,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LionTheme.colors.Background,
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
                Text(text = "Importar")
            }

            // Build Button (Black)
            Button(
                onClick = onBuildClick,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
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
                Text(text = "Armar")
            }
        }
    }
}

@Composable
private fun DeloadTabContent() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = LionTheme.colors.Primary.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bolt Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(LionTheme.colors.Primary.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SamsungIcons.Bolt,
                    contentDescription = null,
                    tint = LionTheme.colors.Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Semana de Descarga Activa",
                style = MaterialTheme.typography.titleMedium,
                color = LionTheme.colors.Primary,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Se reducirá el volumen e intensidad en un 50% automáticamente para favorecer la recuperación del sistema nervioso central.",
                style = MaterialTheme.typography.bodySmall,
                color = LionTheme.colors.TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun WeeklyRoutineItem(
    routine: WeeklyRoutineUi,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = routine.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = "${routine.daysCount} Días • ${routine.focus}",
                style = MaterialTheme.typography.bodySmall,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        // Delete button
        Surface(
            onClick = onRemove,
            shape = CircleShape,
            color = LionTheme.colors.Error.copy(alpha = 0.1f),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = SamsungIcons.DeleteOutline,
                    contentDescription = "Eliminar rutina",
                    tint = LionTheme.colors.Error,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun AddPhaseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.textButtonColors(
            contentColor = LionTheme.colors.Primary
        )
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.create_program_add_phase), style = MaterialTheme.typography.labelLarge)
    }
}
