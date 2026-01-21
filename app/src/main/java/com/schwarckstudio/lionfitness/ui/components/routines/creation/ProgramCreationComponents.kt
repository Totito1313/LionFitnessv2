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
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R

// Data classes for UI state
data class WeeklyRoutineUi(
    val id: String,
    val listId: String = java.util.UUID.randomUUID().toString(), // Unique ID for UI list rendering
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
    
    // Details Data
    description: String,
    calories: Int?,
    dietType: String?,
    supplements: List<com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement>,
    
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
    
    // Details Callbacks
    onDescriptionChange: (String) -> Unit,
    onCaloriesChange: (Int) -> Unit,
    onDietTypeChange: (String) -> Unit,
    onAddSupplement: () -> Unit,
    onUpdateSupplement: (Int, com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement) -> Unit,
    onRemoveSupplement: (Int) -> Unit,
    
    modifier: Modifier = Modifier
) {
    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f, 
        label = "arrowRotation"
    )
    
    var showMoreMenu by remember { mutableStateOf(false) }
    var showFocusMenu by remember { mutableStateOf(false) }
    
    // Routine count label (e.g., "3 Semanas" based on assigned routines)
    // Duration label from props (synced with list size in VM)
    val weekLabel = if (durationWeeks == 1) "$durationWeeks Semana" else "$durationWeeks Semanas"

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
                    // Segmented Control (Entrenamiento / Detalles)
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
                            PhaseTab.DETAILS -> {
                                DetailsTabContent(
                                    description = description,
                                    calories = calories,
                                    dietType = dietType,
                                    supplements = supplements,
                                    onDescriptionChange = onDescriptionChange,
                                    onCaloriesChange = onCaloriesChange,
                                    onDietTypeChange = onDietTypeChange,
                                    onAddSupplement = onAddSupplement,
                                    onUpdateSupplement = onUpdateSupplement,
                                    onRemoveSupplement = onRemoveSupplement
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
            
            // Detalles Tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(tabShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple()
                    ) { onTabChange(PhaseTab.DETAILS) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Detalles", // Hardcoded per user request/design
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selectedTab == PhaseTab.DETAILS) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (selectedTab == PhaseTab.DETAILS) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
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
            style = MaterialTheme.typography.labelSmall,
            color = LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        routines.forEachIndexed { index, routine ->
            key(routine.listId) { // Use strictly listId to support duplicates
                WeeklyRoutineItem(
                    routine = routine,
                    onRemove = { onRemoveRoutine(index) }
                )
            }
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
private fun DetailsTabContent(
    description: String,
    calories: Int?,
    dietType: String?,
    supplements: List<com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement>,
    onDescriptionChange: (String) -> Unit,
    onCaloriesChange: (Int) -> Unit,
    onDietTypeChange: (String) -> Unit,
    onAddSupplement: () -> Unit,
    onUpdateSupplement: (Int, com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement) -> Unit,
    onRemoveSupplement: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        
        // 1. Phase Notes
        Column {
            LabelText(
                icon = SamsungIcons.EditOutline, // TODO: Replace with specific icon if needed
                text = "NOTAS DE LA FASE"
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                placeholder = { 
                    Text("Escribe aquí las notas importantes (ej: enfocar en técnica, tempo lento...)", 
                        style = MaterialTheme.typography.bodySmall,
                        color = LionTheme.colors.TextSecondary.copy(alpha = 0.5f))
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LionTheme.colors.Primary,
                    unfocusedBorderColor = LionTheme.colors.CardBorder,
                    focusedContainerColor = LionTheme.colors.Surface,
                    unfocusedContainerColor = LionTheme.colors.Surface
                ),
                textStyle = MaterialTheme.typography.bodyMedium
            )
        }

        // 2. Nutrition
        Column {
            LabelText(
                icon = SamsungIcons.Fire, // TODO: Replace with specific icon if needed
                text = "INDICACIONES NUTRICIONALES"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Calories Card
                var showCalorieDialog by remember { mutableStateOf(false) }
                
                DetailValueCard(
                    modifier = Modifier.weight(1f).clickable { showCalorieDialog = true },
                    iconVector = SamsungIcons.Fire, // TODO: Replace with specific icon if needed
                    iconTint = Color(0xFFFF9800), // Orange
                    mainValue = calories?.toString() ?: "—",
                    subLabel = "KCAL DIARIAS",
                    showEdit = true
                )
                
                if (showCalorieDialog) {
                    SingleInputDialog(
                        title = "Calorías Diarias",
                        initialValue = calories?.toString() ?: "",
                        inputType = androidx.compose.ui.text.input.KeyboardType.Number,
                        onDismiss = { showCalorieDialog = false },
                        onConfirm = { inputValue -> 
                             val num = inputValue.toIntOrNull()
                             if (num != null) onCaloriesChange(num)
                             showCalorieDialog = false
                        }
                    )
                }

                // Diet Type Card
                var showDietDialog by remember { mutableStateOf(false) }

                DetailValueCard(
                    modifier = Modifier.weight(1f).clickable { showDietDialog = true },
                    iconVector = SamsungIcons.InfoOutline, // TODO: Replace with specific icon if needed
                    iconTint = Color(0xFF4CAF50), // Green
                    mainValue = dietType?.takeIf { it.isNotBlank() } ?: "—",
                    subLabel = "TIPO DE DIETA",
                    showEdit = true
                )
                
                 if (showDietDialog) {
                    SingleInputDialog(
                        title = "Tipo de Dieta",
                        initialValue = dietType ?: "",
                        inputType = androidx.compose.ui.text.input.KeyboardType.Text,
                        onDismiss = { showDietDialog = false },
                        onConfirm = { inputValue -> 
                             onDietTypeChange(inputValue)
                             showDietDialog = false
                        }
                    )
                }
            }
        }

        // 3. Supplementation
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                LabelText(
                    icon = SamsungIcons.Bolt, // TODO: Replace with specific icon if needed
                    text = "SUPLEMENTACIÓN"
                )
                
                Button(
                    onClick = onAddSupplement,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LionTheme.colors.Surface,
                        contentColor = LionTheme.colors.TextSecondary
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("+ AÑADIR", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            
            if (supplements.isEmpty()) {
                Text(
                    "No hay suplementos añadidos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LionTheme.colors.TextSecondary,
                    modifier = Modifier.padding(start = 4.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    supplements.forEachIndexed { index, supp ->
                        var showSuppDialog by remember { mutableStateOf(false) }
                        
                        SupplementItem(
                            supplement = supp,
                            onClick = { showSuppDialog = true }
                        )
                        
                        if (showSuppDialog) {
                             // TODO: Allow user to select icon for supplement in this dialog
                             SupplementDialog(
                                 initialSupplement = supp,
                                 onDismiss = { showSuppDialog = false },
                                 onConfirm = { updatedSupp ->
                                     onUpdateSupplement(index, updatedSupp)
                                     showSuppDialog = false
                                 },
                                 onDelete = {
                                     onRemoveSupplement(index)
                                     showSuppDialog = false
                                 }
                             )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupplementItem(
    supplement: com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(LionTheme.colors.Surface, RoundedCornerShape(12.dp))
            .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon Circle
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(LionTheme.colors.Primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
             Icon(
                imageVector = SamsungIcons.Bolt, // TODO: Replace with selected icon
                contentDescription = null,
                tint = LionTheme.colors.Primary,
                modifier = Modifier.size(16.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = supplement.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = supplement.timing,
                style = MaterialTheme.typography.labelSmall,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        Surface(
             color = LionTheme.colors.Background,
             shape = RoundedCornerShape(6.dp),
             border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder)
        ) {
            Text(
                text = supplement.dose,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.TextPrimary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun DetailValueCard(
    modifier: Modifier = Modifier,
    iconVector: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    mainValue: String,
    subLabel: String,
    showEdit: Boolean = false
) {
    Box(
        modifier = modifier
            .background(LionTheme.colors.Surface, RoundedCornerShape(12.dp))
            .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
            .height(80.dp) // Fixed height for alignment
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            
            Column {
                 Text(
                    text = mainValue,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Default, // Should use Oswald if available
                        fontWeight = FontWeight.Bold
                    ), // Big number
                    color = LionTheme.colors.TextPrimary,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = LionTheme.colors.TextSecondary
                )
            }
        }
        
        if (showEdit) {
            Icon(
                imageVector = SamsungIcons.EditOutline,
                contentDescription = "Edit",
                tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(12.dp)
            )
        }
    }
}

@Composable
fun LabelText(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = LionTheme.colors.TextSecondary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
            color = LionTheme.colors.TextSecondary
        )
    }
}

@Composable
fun SingleInputDialog(
    title: String,
    initialValue: String,
    inputType: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var value by remember { mutableStateOf(initialValue) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = inputType),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(value) }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = LionTheme.colors.CardBackground,
        titleContentColor = LionTheme.colors.TextPrimary,
        textContentColor = LionTheme.colors.TextPrimary
    )
}

@Composable
fun SupplementDialog(
    initialSupplement: com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement,
    onConfirm: (com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialSupplement.name) }
    var dose by remember { mutableStateOf(initialSupplement.dose) }
    var timing by remember { mutableStateOf(initialSupplement.timing) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (onDelete != null) "Editar Suplemento" else "Añadir Suplemento", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre (ej: Creatina)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dose,
                    onValueChange = { dose = it },
                    label = { Text("Dosis (ej: 5g)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timing,
                    onValueChange = { timing = it },
                    label = { Text("Momento (ej: Pre-entreno)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // TODO: Add Icon Selection UI here (allow user to pick from a list of icons)
            }
        },
        confirmButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = LionTheme.colors.Error)) {
                        Text("Eliminar")
                    }
                }
                TextButton(
                    onClick = { onConfirm(initialSupplement.copy(name = name, dose = dose, timing = timing)) }
                ) {
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = LionTheme.colors.CardBackground,
        titleContentColor = LionTheme.colors.TextPrimary,
        textContentColor = LionTheme.colors.TextPrimary
    )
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
