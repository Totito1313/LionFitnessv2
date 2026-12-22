package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.ui.focus.onFocusChanged
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toInputText
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseImage
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material.icons.filled.History
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import kotlinx.coroutines.launch

/**
 * Mode for the RoutineExerciseCard, defining behavior and appearance.
 */
enum class ExerciseCardMode {
    /** Creating a new routine - editable sets with delete buttons, drag handle */
    CREATION,
    /** Active workout - editable inputs, previous values shown, checkboxes */
    ACTIVE,
    /** Read-only routine details - summary view */
    DETAILS,
    /** Editing an existing routine - like CREATION but with existing data */
    EDIT
}

/**
 * Data model for a set row in the exercise card.
 */
data class SetRowData(
    val id: Long = 0,
    val setNumber: Int,
    val setType: SetType = SetType.NORMAL,
    val targetWeight: Double? = null,
    val performedWeight: Double? = null,
    val targetReps: Int? = null,
    val performedReps: Int? = null,
    val repsMin: Int? = null,
    val repsMax: Int? = null,
    val repsType: RepsTargetType = RepsTargetType.FIXED,
    val rpe: Float? = null,
    val previousWeight: Double? = null,
    val previousReps: Int? = null,
    val isCompleted: Boolean = false,
    val timeDuration: Int? = null,
    val distance: Double? = null
)

/**
 * Data model for the entire exercise card.
 */
data class ExerciseCardData(
    val exerciseId: Long,
    val exerciseName: String,
    val muscleGroup: String = "",
    val gifUrl: String? = null,
    val localMediaPath: String? = null,
    val sets: List<SetRowData> = emptyList(),
    val notes: String = "",
    val restTimerSeconds: Int = 90,
    val supersetGroupId: String? = null,
    val order: Int = 0
)

/**
 * RoutineExerciseCard - Global component for displaying exercises in routines and workouts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineExerciseCard(
    data: ExerciseCardData,
    mode: ExerciseCardMode,
    modifier: Modifier = Modifier,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSetChanged: ((Int, SetRowData) -> Unit)? = null,
    onSetCompleted: ((Int, Boolean) -> Unit)? = null,
    onSetDeleted: ((Int) -> Unit)? = null,
    onAddSet: (() -> Unit)? = null,
    onNotesChanged: ((String) -> Unit)? = null,
    onSetTypeChanged: ((Int, SetType) -> Unit)? = null,
    onRpeClicked: ((Int) -> Unit)? = null,
    onMenuClicked: (() -> Unit)? = null,
    onCardClick: (() -> Unit)? = null,
    showDragHandle: Boolean = false,
    initialExpanded: Boolean = true
) {
    var isExpanded by remember { mutableStateOf(initialExpanded) }
    var showNotes by remember { mutableStateOf(data.notes.isNotEmpty()) }
    val isEditable = mode == ExerciseCardMode.CREATION || mode == ExerciseCardMode.EDIT || mode == ExerciseCardMode.ACTIVE
    
    // State for Sheets/Dialogs
    var showHistory by remember { mutableStateOf(false) }
    var showRestTimer by remember { mutableStateOf(false) }
    var rpeSelectionIndex by remember { mutableStateOf<Int?>(null) }
    
    // Derived state for progress
    val totalSets = data.sets.size
    val completedSets = data.sets.count { it.isCompleted }
    val progress = if (totalSets > 0) completedSets.toFloat() / totalSets else 0f
    val allCompleted = totalSets > 0 && completedSets == totalSets

    // Superset indicator
    val hasSuperSet = data.supersetGroupId != null
    val supersetColor = if (hasSuperSet) LionTheme.colors.AccentPurple else Color.Transparent

    Card(
        shape = RoundedCornerShape(LionTheme.radius.xl),
        colors = CardDefaults.cardColors(containerColor = LionTheme.colors.CardBackground),
        border = androidx.compose.foundation.BorderStroke(
            width = if (allCompleted && mode == ExerciseCardMode.ACTIVE) 2.dp else 1.dp,
            color = if (allCompleted && mode == ExerciseCardMode.ACTIVE) 
                LionTheme.colors.AccentGreen.copy(alpha = 0.3f) 
            else 
                LionTheme.colors.CardBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onCardClick != null) Modifier.clickable { onCardClick() } else Modifier
            )
    ) {
        Column {
             // Active Progress Bar
            if (mode == ExerciseCardMode.ACTIVE && totalSets > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(LionTheme.colors.SurfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxSize()
                            .background(
                                if (allCompleted) LionTheme.colors.AccentGreen else LionTheme.colors.AccentBlue
                            )
                    )
                }
            }
            
            Row(modifier = Modifier.fillMaxWidth()) {
                // Superset indicator bar - Rounded R full
                if (hasSuperSet) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .width(4.dp)
                            .height(if (isExpanded) 200.dp else 60.dp) // Dynamic height based on expansion?
                            // Actually React uses absolute positioning top-3 bottom-3. 
                            // Here we are in a Row, so we can just let it fill height of the row logic or stick to current.
                            // To match 'rounded-r-full', we add clipping.
                            .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                            .background(supersetColor)
                    )
                }
            
                Column(
                    modifier = Modifier
                        .weight(1f)
                    .padding(LionTheme.spacing.md)
            ) {
                // Header Row
                ExerciseCardHeader(
                    data = data,
                    mode = mode,
                    isExpanded = isExpanded,
                    showDragHandle = showDragHandle,
                    showNotes = showNotes,
                    onExpandToggle = { 
                        isExpanded = !isExpanded
                        onExpandedChange?.invoke(isExpanded)
                    },
                    onMenuClicked = onMenuClicked,
                    onToggleNotes = { showNotes = !showNotes },
                    onShowHistory = { showHistory = true }
                )
                
                // Collapsible Content
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = LionTheme.spacing.md)
                    ) {
                        // Notes (Animated Visibility)
                        AnimatedVisibility(
                            visible = showNotes || (isEditable && data.notes.isNotEmpty()),
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column {
                                NotesSection(
                                    notes = data.notes,
                                    isEditable = isEditable,
                                    onNotesChanged = onNotesChanged
                                )
                                Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
                            }
                        }
                        
                        // Column Headers
                        SetRowHeaders(mode = mode)
                        
                        Spacer(modifier = Modifier.height(LionTheme.spacing.xs))
                        
                        // Set Rows
                        data.sets.forEachIndexed { index, setData ->
                            SetInputRow(
                                setData = setData,
                                mode = mode,
                                onSetChanged = { newData -> onSetChanged?.invoke(index, newData) },
                                onDeleteClick = { onSetDeleted?.invoke(index) },
                                onCompletedChange = { completed -> 
                                    onSetCompleted?.invoke(index, completed)
                                    // Trigger Rest Timer if completing a set in Active mode
                                    if (completed && mode == ExerciseCardMode.ACTIVE) {
                                        showRestTimer = true
                                    }
                                },
                                onSetTypeClick = { type -> onSetTypeChanged?.invoke(index, type) },
                                onRpeClick = { rpeSelectionIndex = index }
                            )
                            if (index < data.sets.lastIndex) {
                                Spacer(modifier = Modifier.height(LionTheme.spacing.xs))
                            }
                        }
                        
                        // Add Set Button (Creation/Edit modes or Active if needed)
                        if (mode == ExerciseCardMode.CREATION || mode == ExerciseCardMode.EDIT || mode == ExerciseCardMode.ACTIVE) {
                            Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
                            AddSetButton(onClick = { onAddSet?.invoke() })
                        }
                    }
                }
            }
        }
    }
        // Sheets and Dialogs
        if (showHistory) {
            ExerciseHistorySheet(
                exerciseId = data.exerciseId,
                exerciseName = data.exerciseName,
                onClose = { showHistory = false }
            )
        }
        
        if (rpeSelectionIndex != null) {
            val setIndex = rpeSelectionIndex!!
            val currentRpe = data.sets.getOrNull(setIndex)?.rpe
            
            RpeSelector(
                currentRpe = currentRpe,
                onRpeSelected = { newRpe ->
                    if (newRpe != null) {
                        val currentSet = data.sets.getOrNull(setIndex)
                        if (currentSet != null) {
                            onSetChanged?.invoke(setIndex, currentSet.copy(rpe = newRpe))
                        }
                    }
                    rpeSelectionIndex = null
                },
                onDismiss = { rpeSelectionIndex = null }
            )
        }
        
        if (showRestTimer && mode == ExerciseCardMode.ACTIVE) {
            @OptIn(ExperimentalMaterial3Api::class)
            ModalBottomSheet(
                onDismissRequest = { showRestTimer = false },
                containerColor = Color.Transparent,
                dragHandle = null
            ) {
                RestTimer(
                    initialSeconds = data.restTimerSeconds,
                    onClose = { showRestTimer = false },
                    onFinish = { showRestTimer = false }
                )
            }
        }
    }
}

/**
 * Header section with image, title, and controls.
 */
@Composable
private fun ExerciseCardHeader(
    data: ExerciseCardData,
    mode: ExerciseCardMode,
    isExpanded: Boolean,
    showDragHandle: Boolean,
    showNotes: Boolean,
    onExpandToggle: () -> Unit,
    onMenuClicked: (() -> Unit)?,
    onToggleNotes: () -> Unit,
    onShowHistory: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Drag Handle (Creation/Edit)
        if (showDragHandle) {
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Reordenar",
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = LionTheme.spacing.xs)
            )
        }
        
        // Exercise Image
        Box(
            modifier = Modifier
                .size(50.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(LionTheme.radius.md))
                .background(LionTheme.colors.SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            ExerciseImage(
                gifUrl = data.gifUrl,
                localMediaPath = data.localMediaPath,
                contentDescription = data.exerciseName,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
        }
        
        Spacer(modifier = Modifier.width(LionTheme.spacing.sm))
        
        // Title & Muscle Group
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = data.exerciseName,
                style = LionTypography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = LionTheme.colors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (data.muscleGroup.isNotEmpty()) {
                    Text(
                        text = data.muscleGroup,
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
                
                if (data.restTimerSeconds > 0) {
                    if (data.muscleGroup.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.size(3.dp).background(LionTheme.colors.TextSecondary, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = LionTheme.colors.TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${data.restTimerSeconds}s",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
            }
        }
        
        // Menu Button
        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = SamsungIcons.More, // Using Samsung "More" icon
                    contentDescription = "Menú",
                    tint = LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text(if (showNotes) "Ocultar Notas" else "Añadir Notas") },
                    onClick = { 
                        onToggleNotes()
                        menuExpanded = false
                    }
                )
                
                DropdownMenuItem(
                    text = { 
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(androidx.compose.material.icons.Icons.Filled.History, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ver Historial")
                        } 
                    },
                    onClick = {
                        onShowHistory()
                        menuExpanded = false
                    }
                )

                HorizontalDivider()
                
                // Add external menu actions here if needed
                if (onMenuClicked != null) {
                    DropdownMenuItem(
                        text = { Text("Más opciones...") },
                        onClick = {
                            menuExpanded = false
                            onMenuClicked()
                        }
                    )
                }
            }
        }
        
        // Expand/Collapse Button
        IconButton(
            onClick = onExpandToggle,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Contraer" else "Expandir",
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Notes section with optional editing.
 */
@Composable
private fun NotesSection(
    notes: String,
    isEditable: Boolean,
    onNotesChanged: ((String) -> Unit)?
) {
    var editedNotes by remember(notes) { mutableStateOf(notes) }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LionTheme.radius.sm))
            .background(LionTheme.colors.SurfaceVariant.copy(alpha = 0.5f))
            .padding(LionTheme.spacing.sm)
    ) {
        if (isEditable) {
            BasicTextField(
                value = editedNotes,
                onValueChange = { 
                    editedNotes = it
                    onNotesChanged?.invoke(it)
                },
                textStyle = LionTypography.bodySmall.copy(color = LionTheme.colors.TextSecondary),
                cursorBrush = SolidColor(LionTheme.colors.Primary),
                decorationBox = { innerTextField ->
                    if (editedNotes.isEmpty()) {
                        Text(
                            text = "Añadir notas...",
                            style = LionTypography.bodySmall,
                            color = LionTheme.colors.TextSecondary.copy(alpha = 0.5f)
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = notes,
                style = LionTypography.bodySmall,
                color = LionTheme.colors.TextSecondary
            )
        }
    }
}

/**
 * Column headers for the set rows.
 */
@Composable
private fun SetRowHeaders(mode: ExerciseCardMode) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Set badge header
        Text(
            text = "Set",
            modifier = Modifier.width(40.dp),
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary,
            textAlign = TextAlign.Center
        )
        
        // Previous (only in ACTIVE mode)
        if (mode == ExerciseCardMode.ACTIVE) {
            Text(
                text = "Prev",
                modifier = Modifier.width(60.dp),
                style = LionTypography.labelSmall,
                color = LionTheme.colors.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Weight column
        Text(
            text = "Kg",
            modifier = Modifier.width(60.dp),
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
        
        // Reps column
        Text(
            text = "Reps",
            modifier = Modifier.width(60.dp),
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary,
            textAlign = TextAlign.Center
        )
        
        // RPE column (Visible in all modes)
        Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
        Text(
            text = "RPE",
            modifier = Modifier.width(40.dp),
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary,
            textAlign = TextAlign.Center
        )
        
        // Action column (checkbox or delete)
        Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
        Box(modifier = Modifier.width(32.dp))
    }
}

/**
 * Individual set row with inputs.
 */
@Composable
private fun SetInputRow(
    setData: SetRowData,
    mode: ExerciseCardMode,
    onSetChanged: (SetRowData) -> Unit,
    onDeleteClick: () -> Unit,
    onCompletedChange: (Boolean) -> Unit,
    onSetTypeClick: (SetType) -> Unit,
    onRpeClick: () -> Unit
) {
    val isEditable = mode == ExerciseCardMode.CREATION || mode == ExerciseCardMode.EDIT || mode == ExerciseCardMode.ACTIVE
    var showSetTypeMenu by remember { mutableStateOf(false) }
    
    // Flash Animation
    // Flash Animation
    val isCompleted = setData.isCompleted
    var triggerFlash by remember { mutableStateOf(false) }
    
    LaunchedEffect(isCompleted) {
        if (isCompleted && mode == ExerciseCardMode.ACTIVE) {
            triggerFlash = true
            kotlinx.coroutines.delay(100)
            triggerFlash = false
        }
    }
    
    val flashColor by animateColorAsState(
        targetValue = if (triggerFlash) LionTheme.colors.AccentGreen.copy(alpha = 0.3f) else Color.Transparent,
        animationSpec = tween(durationMillis = if (triggerFlash) 100 else 500),
        label = "flash"
    )
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(flashColor, RoundedCornerShape(LionTheme.radius.md)), // Apply flash background
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Set Badge (with Dropdown for Type Selection)
        Box(
            modifier = Modifier.width(40.dp),
            contentAlignment = Alignment.Center
        ) {
            SetBadge(
                setNumber = setData.setNumber,
                setType = setData.setType,
                size = 28.dp,
                isClickable = isEditable,
                onClick = { if (isEditable) showSetTypeMenu = true }
            )
            
            DropdownMenu(
                expanded = showSetTypeMenu,
                onDismissRequest = { showSetTypeMenu = false }
            ) {
                SetType.values().forEach { type ->
                    DropdownMenuItem(
                        text = { 
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SetBadge(setNumber = 0, setType = type, size = 20.dp, isClickable = false)
                                Spacer(Modifier.width(8.dp))
                                Text(type.name.replace("_", " ").toLowerCase().capitalize())
                            }
                        },
                        onClick = {
                            onSetTypeClick(type)
                            showSetTypeMenu = false
                        }
                    )
                }
            }
        }
        
        // Previous value (ACTIVE mode)
        if (mode == ExerciseCardMode.ACTIVE) {
            val prevText = if (setData.previousWeight != null && setData.previousReps != null) {
                "${setData.previousWeight.toInputText()} x ${setData.previousReps}"
            } else {
                "—"
            }
            Text(
                text = prevText,
                modifier = Modifier.width(60.dp),
                style = LionTypography.labelSmall,
                color = LionTheme.colors.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Weight Input
        val weightValue = when (mode) {
            ExerciseCardMode.ACTIVE -> setData.performedWeight ?: setData.targetWeight
            else -> setData.targetWeight
        }
        SetValueInput(
            value = weightValue?.toInputText() ?: "",
            isEditable = isEditable,
            width = 60.dp,
            keyboardType = KeyboardType.Decimal,
            onValueChange = { newValue ->
                val weight = newValue.toDecimalOrNull()
                onSetChanged(
                    if (mode == ExerciseCardMode.ACTIVE) {
                        setData.copy(performedWeight = weight)
                    } else {
                        setData.copy(targetWeight = weight)
                    }
                )
            }
        )
        
        Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
        
        // Reps Input (Supports Range Toggle in Creation/Edit)
        val repsValue = when (mode) {
            ExerciseCardMode.ACTIVE -> setData.performedReps ?: setData.targetReps
            else -> if (setData.repsType == RepsTargetType.RANGE) {
                 "${setData.repsMin ?: 0}-${setData.repsMax ?: 0}"
            } else {
                 setData.repsMin ?: setData.targetReps 
            }
        }
        
        // Logic for Reps Input handling Range vs Normal
        // For simplicity reusing SetValueInput but ideally needs specific handling for Range (Min-Max)
        // Implementing simple toggle on long-click could be tricky with BasicTextField.
        // Let's use a specialized input or context menu on the input itself.
        
        Box {
             var showRepsMenu by remember { mutableStateOf(false) }
             
             SetValueInput(
                value = if (setData.repsType == RepsTargetType.RANGE && mode != ExerciseCardMode.ACTIVE) 
                        "${setData.repsMin ?: ""}-${setData.repsMax ?: ""}" 
                        else (setData.repsMin ?: setData.targetReps)?.toString() ?: "",
                isEditable = isEditable,
                width = 60.dp,
                onValueChange = { newValue ->
                    // Parse logic for range vs normal
                    if (setData.repsType == RepsTargetType.RANGE && newValue.contains("-")) {
                        val parts = newValue.split("-")
                        val min = parts.getOrNull(0)?.toIntOrNull()
                        val max = parts.getOrNull(1)?.toIntOrNull()
                        onSetChanged(setData.copy(repsMin = min, repsMax = max))
                    } else {
                        val reps = newValue.toIntOrNull()
                        onSetChanged(
                            if (mode == ExerciseCardMode.ACTIVE) {
                                setData.copy(performedReps = reps, repsMin = reps) // Sync types
                            } else {
                                setData.copy(targetReps = reps, repsMin = reps)
                            }
                        )
                    }
                },
                onLongClick = { if (isEditable && mode != ExerciseCardMode.ACTIVE) showRepsMenu = true }
            )
            
            if (mode != ExerciseCardMode.ACTIVE) {
                DropdownMenu(
                    expanded = showRepsMenu,
                    onDismissRequest = { showRepsMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (setData.repsType == RepsTargetType.RANGE) "Cambiar a Reps Fijas" else "Cambiar a Rango") },
                        onClick = {
                            val newType = if (setData.repsType == RepsTargetType.RANGE) RepsTargetType.FIXED else RepsTargetType.RANGE
                            onSetChanged(setData.copy(repsType = newType))
                            showRepsMenu = false
                        }
                    )
                }
            }
        }
        
        // RPE Button (Visible in all modes)
        Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(LionTheme.radius.sm))
                .background(
                    if (setData.rpe != null) 
                        getSetTypeColor(SetType.NORMAL).copy(alpha = 0.2f) 
                    else 
                        LionTheme.colors.SurfaceVariant
                )
                .clickable(enabled = isEditable) { onRpeClick() }, // Only clickable if editable
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = setData.rpe?.toInt()?.toString() ?: "—",
                style = LionTypography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (setData.rpe != null) LionTheme.colors.AccentBlue else LionTheme.colors.TextSecondary
                )
            }
        
        Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
        
        // Action: Checkbox (ACTIVE) or Delete (CREATION/EDIT)
        Box(
            modifier = Modifier.width(32.dp),
            contentAlignment = Alignment.Center
        ) {
            when (mode) {
                ExerciseCardMode.ACTIVE -> {
                    Checkbox(
                        checked = setData.isCompleted,
                        onCheckedChange = onCompletedChange,
                        colors = CheckboxDefaults.colors(
                            checkedColor = LionTheme.colors.AccentGreen,
                            uncheckedColor = LionTheme.colors.TextSecondary
                        ),
                        modifier = Modifier.size(24.dp)
                    )
                }
                ExerciseCardMode.CREATION, ExerciseCardMode.EDIT -> {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = SamsungIcons.Delete,
                            contentDescription = "Eliminar serie",
                            tint = LionTheme.colors.AccentRed.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                else -> { /* No action for DETAILS */ }
            }
        }
    }
}



/**
 * Input field for weight/reps values.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SetValueInput(
    value: String,
    isEditable: Boolean,
    width: Dp,
    onValueChange: (String) -> Unit,
    onLongClick: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Number
) {
    // While focused, the field shows exactly what the user types. Syncing it with [value] on every
    // keystroke would rewrite "72," as "72" and make decimals impossible to type.
    var isFocused by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(value) }
    val textValue = if (isFocused) draft else value
    
    // Custom interaction source for handling long click if needed
    Box(
        modifier = Modifier
            .width(width)
            .height(32.dp)
            .clip(RoundedCornerShape(LionTheme.radius.sm))
            .background(LionTheme.colors.SurfaceVariant)
            .padding(horizontal = LionTheme.spacing.xs)
            .combinedClickable(
                onClick = {}, // Focus is handled by BasicTextField, this is for surrounding area or if useful
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isEditable) {
            BasicTextField(
                value = textValue,
                onValueChange = { 
                    draft = it
                    onValueChange(it)
                },
                textStyle = LionTypography.bodyMedium.copy(
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType), // Range might need Text/Symbols? No, 8-12 uses '-'
                singleLine = true,
                cursorBrush = SolidColor(LionTheme.colors.Primary),
                decorationBox = { innerTextField ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (textValue.isEmpty()) {
                            Text(
                                text = "—",
                                style = LionTypography.bodyMedium,
                                color = LionTheme.colors.TextSecondary.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged {
                        if (it.isFocused && !isFocused) draft = value
                        isFocused = it.isFocused
                    }
            )
        } else {
            Text(
                text = value.ifEmpty { "—" },
                style = LionTypography.bodyMedium,
                color = LionTheme.colors.TextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Add Set button for Creation/Edit modes.
 */
@Composable
private fun AddSetButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        label = "addSetScale"
    )
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(LionTheme.radius.md))
            .border(
                width = 1.dp,
                color = LionTheme.colors.AccentBlue.copy(alpha = 0.3f),
                shape = RoundedCornerShape(LionTheme.radius.md)
            )
            .background(LionTheme.colors.AccentBlue.copy(alpha = 0.1f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = SamsungIcons.Add,
                contentDescription = null,
                tint = LionTheme.colors.AccentBlue,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
            Text(
                text = "Añadir Serie",
                style = LionTypography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = LionTheme.colors.AccentBlue
            )
        }
    }
}
