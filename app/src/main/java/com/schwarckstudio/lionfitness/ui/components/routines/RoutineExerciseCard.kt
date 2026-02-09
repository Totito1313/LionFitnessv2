package com.schwarckstudio.lionfitness.ui.components.routines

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseImage
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.DragHandle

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
 * 
 * Supports multiple modes:
 * - CREATION: Editable sets with delete buttons
 * - ACTIVE: Workout mode with previous values and checkboxes  
 * - DETAILS: Read-only summary view
 * - EDIT: Like creation but for editing existing routines
 * 
 * Features:
 * - Expandable/collapsible content
 * - SetBadge with type coloring
 * - Notes area
 * - Add Set button (Creation/Edit modes)
 * - Superset indicator
 */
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
    val isEditable = mode == ExerciseCardMode.CREATION || mode == ExerciseCardMode.EDIT || mode == ExerciseCardMode.ACTIVE
    
    // Superset indicator
    val hasSuperSet = data.supersetGroupId != null
    val supersetColor = if (hasSuperSet) LionTheme.colors.AccentPurple else Color.Transparent

    Card(
        shape = RoundedCornerShape(LionTheme.radius.xl),
        colors = CardDefaults.cardColors(containerColor = LionTheme.colors.CardBackground),
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onCardClick != null) Modifier.clickable { onCardClick() } else Modifier
            )
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Superset indicator bar
            if (hasSuperSet) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(if (isExpanded) 200.dp else 80.dp)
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
                    onExpandToggle = { 
                        isExpanded = !isExpanded
                        onExpandedChange?.invoke(isExpanded)
                    },
                    onMenuClicked = onMenuClicked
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
                        // Notes (if present or in edit mode)
                        if (data.notes.isNotEmpty() || mode == ExerciseCardMode.CREATION || mode == ExerciseCardMode.EDIT) {
                            NotesSection(
                                notes = data.notes,
                                isEditable = mode == ExerciseCardMode.CREATION || mode == ExerciseCardMode.EDIT,
                                onNotesChanged = onNotesChanged
                            )
                            Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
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
                                onCompletedChange = { completed -> onSetCompleted?.invoke(index, completed) },
                                onSetTypeClick = { onSetTypeChanged?.invoke(index, setData.setType) },
                                onRpeClick = { onRpeClicked?.invoke(index) }
                            )
                            if (index < data.sets.lastIndex) {
                                Spacer(modifier = Modifier.height(LionTheme.spacing.xs))
                            }
                        }
                        
                        // Add Set Button (Creation/Edit modes)
                        if (mode == ExerciseCardMode.CREATION || mode == ExerciseCardMode.EDIT) {
                            Spacer(modifier = Modifier.height(LionTheme.spacing.sm))
                            AddSetButton(onClick = { onAddSet?.invoke() })
                        }
                    }
                }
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
    onExpandToggle: () -> Unit,
    onMenuClicked: (() -> Unit)?
) {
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
            if (data.muscleGroup.isNotEmpty()) {
                Text(
                    text = data.muscleGroup,
                    style = LionTypography.labelSmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
        }
        
        // Menu Button
        if (onMenuClicked != null) {
            IconButton(
                onClick = onMenuClicked,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                imageVector = SamsungIcons.More,
                contentDescription = "Menú",
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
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
        
        // RPE column (for ACTIVE mode)
        if (mode == ExerciseCardMode.ACTIVE) {
            Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
            Text(
                text = "RPE",
                modifier = Modifier.width(40.dp),
                style = LionTypography.labelSmall,
                color = LionTheme.colors.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
        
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
    onSetTypeClick: () -> Unit,
    onRpeClick: () -> Unit
) {
    val isEditable = mode == ExerciseCardMode.CREATION || mode == ExerciseCardMode.EDIT || mode == ExerciseCardMode.ACTIVE
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Set Badge
        Box(
            modifier = Modifier.width(40.dp),
            contentAlignment = Alignment.Center
        ) {
            SetBadge(
                setNumber = setData.setNumber,
                setType = setData.setType,
                size = 28.dp,
                isClickable = isEditable,
                onClick = if (isEditable) onSetTypeClick else null
            )
        }
        
        // Previous value (ACTIVE mode)
        if (mode == ExerciseCardMode.ACTIVE) {
            val prevText = if (setData.previousWeight != null && setData.previousReps != null) {
                "${setData.previousWeight.toInt()} x ${setData.previousReps}"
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
            value = weightValue?.toString() ?: "",
            isEditable = isEditable,
            width = 60.dp,
            onValueChange = { newValue ->
                val weight = newValue.toDoubleOrNull()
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
        
        // Reps Input
        val repsValue = when (mode) {
            ExerciseCardMode.ACTIVE -> setData.performedReps ?: setData.targetReps
            else -> setData.targetReps
        }
        SetValueInput(
            value = repsValue?.toString() ?: "",
            isEditable = isEditable,
            width = 60.dp,
            onValueChange = { newValue ->
                val reps = newValue.toIntOrNull()
                onSetChanged(
                    if (mode == ExerciseCardMode.ACTIVE) {
                        setData.copy(performedReps = reps)
                    } else {
                        setData.copy(targetReps = reps)
                    }
                )
            }
        )
        
        // RPE Button (ACTIVE mode)
        if (mode == ExerciseCardMode.ACTIVE) {
            Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(LionTheme.radius.sm))
                    .background(
                        if (setData.rpe != null) 
                            getRpeColor(setData.rpe.toInt()).copy(alpha = 0.2f) 
                        else 
                            LionTheme.colors.SurfaceVariant
                    )
                    .clickable { onRpeClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = setData.rpe?.toInt()?.toString() ?: "—",
                    style = LionTypography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (setData.rpe != null) getRpeColor(setData.rpe.toInt()) else LionTheme.colors.TextSecondary
                )
            }
        }
        
        Spacer(modifier = Modifier.width(LionTheme.spacing.xs))
        
        // Action: Checkbox (ACTIVE) or Delete (CREATION/EDIT) or nothing (DETAILS)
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
@Composable
private fun SetValueInput(
    value: String,
    isEditable: Boolean,
    width: Dp,
    onValueChange: (String) -> Unit
) {
    var textValue by remember(value) { mutableStateOf(value) }
    
    Box(
        modifier = Modifier
            .width(width)
            .height(32.dp)
            .clip(RoundedCornerShape(LionTheme.radius.sm))
            .background(LionTheme.colors.SurfaceVariant)
            .padding(horizontal = LionTheme.spacing.xs),
        contentAlignment = Alignment.Center
    ) {
        if (isEditable) {
            BasicTextField(
                value = textValue,
                onValueChange = { 
                    textValue = it
                    onValueChange(it)
                },
                textStyle = LionTypography.bodyMedium.copy(
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                modifier = Modifier.fillMaxWidth()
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

// TODO: Implement superset linking UI
// TODO: Add timer/stopwatch variant support
// TODO: Add drag-and-drop reordering integration
