package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.draw.scale
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.decode.ImageDecoderDecoder
import coil.decode.GifDecoder
import sh.calvin.reorderable.ReorderableItem
import androidx.compose.foundation.lazy.grid.items
import sh.calvin.reorderable.ReorderableLazyGridState
import com.schwarckstudio.lionfitness.ui.components.routines.ExerciseCardData
import com.schwarckstudio.lionfitness.ui.components.routines.ExerciseCardMode
import com.schwarckstudio.lionfitness.ui.components.routines.SetRowData
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineExerciseCard as GlobalRoutineExerciseCard

// Placeholder data classes
data class RoutineExercise(
    val id: String, // Unique Instance ID for the list
    val exerciseId: String, // Original Exercise ID for DB reference
    val name: String,
    val difficulty: String, // Calculated from source Exercise
    val muscleGroup: String, // Use for icon logic
    val sets: List<ExerciseSet> = listOf(ExerciseSet(1)),
    val gifUrl: String? = null,
    val localMediaPath: String? = null
)

data class ExerciseSet(
    val id: Int,
    val weight: String = "",
    val reps: String = "", // Legacy or single value
    val rpe: String = "",
    val type: com.schwarckstudio.lionfitness.data.local.model.SetType = com.schwarckstudio.lionfitness.data.local.model.SetType.NORMAL,
    
    // Detailed Reps Logic
    val repsType: com.schwarckstudio.lionfitness.data.local.model.RepsTargetType = com.schwarckstudio.lionfitness.data.local.model.RepsTargetType.FIXED,
    val repsMin: String = "",
    val repsMax: String = ""
) {
    val isWarmup: Boolean get() = type == com.schwarckstudio.lionfitness.data.local.model.SetType.WARMUP
    val isDropSet: Boolean get() = type == com.schwarckstudio.lionfitness.data.local.model.SetType.DROP_SET
}

/**
 * Extension to convert local ExerciseSet to global SetRowData.
 */
fun ExerciseSet.toSetRowData(index: Int): SetRowData = SetRowData(
    id = this.id.toLong(),
    setNumber = index + 1,
    setType = this.type,
    targetWeight = this.weight.toDoubleOrNull(),
    targetReps = this.repsMin.toIntOrNull() ?: this.reps.toIntOrNull(),
    rpe = this.rpe.toFloatOrNull()
)

/**
 * Extension to convert local RoutineExercise to global ExerciseCardData.
 */
fun RoutineExercise.toExerciseCardData(): ExerciseCardData = ExerciseCardData(
    exerciseId = this.exerciseId.toLongOrNull() ?: 0L,
    exerciseName = this.name,
    muscleGroup = this.muscleGroup,
    gifUrl = this.gifUrl,
    localMediaPath = this.localMediaPath,
    sets = this.sets.mapIndexed { index, set -> set.toSetRowData(index) }
)

/**
 * Extension to convert global SetRowData back to local ExerciseSet.
 */
fun SetRowData.toExerciseSet(): ExerciseSet = ExerciseSet(
    id = this.setNumber,
    weight = this.targetWeight?.toString() ?: "",
    reps = this.targetReps?.toString() ?: "",
    type = this.setType,
    repsMin = this.targetReps?.toString() ?: "",
    rpe = this.rpe?.toString() ?: ""
)

// Extension for LazyGridScope to support Reordering
fun androidx.compose.foundation.lazy.grid.LazyGridScope.routineExerciseListItems(
    exercises: List<RoutineExercise>,
    reorderableState: sh.calvin.reorderable.ReorderableLazyGridState,
    onAddExercise: () -> Unit,
    onRemoveExercise: (String) -> Unit,
    onUpdateSet: (String, Int, ExerciseSet) -> Unit,
    onAddSet: (String) -> Unit,
    onRemoveSet: (String, Int) -> Unit
) {
        if (exercises.isEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                EmptyExerciseListPlaceholder(onAddExercise)
            }
        } else {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.nav_exercises)} (${exercises.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    
                    Button(
                        onClick = onAddExercise,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LionTheme.colors.Primary.copy(alpha = 0.1f),
                            contentColor = LionTheme.colors.Primary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.common_add), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            
            items(exercises, key = { it.id }) { exercise ->
                ReorderableItem(reorderableState, key = exercise.id) { isDragging ->
                    val elevation = androidx.compose.animation.core.animateDpAsState(if (isDragging) 8.dp else 0.dp)
                    
                    Box(
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .shadow(elevation.value)
                            .longPressDraggableHandle()
                            .animateItem()
                    ) {
                        GlobalRoutineExerciseCard(
                            data = exercise.toExerciseCardData(),
                            mode = ExerciseCardMode.CREATION,
                            showDragHandle = false,
                            onSetChanged = { idx, setRowData ->
                                onUpdateSet(exercise.id, idx, setRowData.toExerciseSet())
                            },
                            onAddSet = { onAddSet(exercise.id) },
                            onSetDeleted = { idx -> onRemoveSet(exercise.id, idx) },
                            onMenuClicked = { onRemoveExercise(exercise.id) }
                        )
                    }
                }
            }
            
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                // Add Exercise Button (Large)
                OutlinedButton(
                    onClick = onAddExercise,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = LionTheme.colors.TextSecondary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.create_routine_add_exercise))
                }
            }
        }
}

@Composable
fun EmptyExerciseListPlaceholder(onAdd: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.empty_no_exercises), color = LionTheme.colors.TextSecondary)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAdd) {
                Text(stringResource(R.string.create_routine_add_exercise))
            }
        }
    }
}

@Composable
fun RoutineExerciseCard(
    exercise: RoutineExercise,
    onUpdateSet: (Int, ExerciseSet) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onRemoveExercise: () -> Unit,
    dragModifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(true) }
    
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LionTheme.colors.CardBackground),
        border = androidx.compose.foundation.BorderStroke(1.dp, LionTheme.colors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Drag Handle removed per user request
                // Dragging is handled by longPressDraggableHandle on the container

                // Image / Icon
                Box(
                    modifier = Modifier
                        .size(50.dp) // Slightly larger for better visibility
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LionTheme.colors.SurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    
                    com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseImage(
                        gifUrl = exercise.gifUrl,
                        localMediaPath = exercise.localMediaPath,
                        contentDescription = exercise.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.exercise_history_link),
                        style = MaterialTheme.typography.labelMedium,
                        color = LionTheme.colors.AccentBlue,
                        modifier = Modifier.clickable { /* Show History */ }
                    )
                }
                
                IconButton(onClick = onRemoveExercise) {
                     Icon(
                         imageVector = Icons.Default.Delete, 
                         contentDescription = stringResource(R.string.common_delete), 
                         tint = LionTheme.colors.AccentRed
                     )
                }
                
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = LionTheme.colors.TextSecondary
                    )
                }
            }
            
            // Header Toggle Row Removed

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    // Headers
                    val firstSet = exercise.sets.firstOrNull()
                    val isRangeMode = firstSet?.repsType == com.schwarckstudio.lionfitness.data.local.model.RepsTargetType.RANGE
                    
                    var showRepsTypeMenu by remember { mutableStateOf(false) }
                    val repsColumnWidth by androidx.compose.animation.core.animateDpAsState(
                        targetValue = if (isRangeMode) 130.dp else 60.dp,
                        label = "repsWidth"
                    )
                    val arrowRotation by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (showRepsTypeMenu) 180f else 0f,
                        label = "arrowRotation"
                    )

                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Text(stringResource(R.string.exercise_set_label), modifier = Modifier.width(50.dp), style = MaterialTheme.typography.labelSmall, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center)
                        Spacer(Modifier.weight(1f))
                        Text(stringResource(R.string.exercise_kg_label), modifier = Modifier.width(70.dp), style = MaterialTheme.typography.labelSmall, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center)
                        Spacer(Modifier.width(8.dp))
                        
                        // Interactive Reps Header
                        Box(
                             modifier = Modifier
                                 .width(repsColumnWidth)
                                 .clickable { showRepsTypeMenu = true },
                             contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Text(
                                    stringResource(R.string.exercise_reps_label), 
                                    style = MaterialTheme.typography.labelSmall, 
                                    color = LionTheme.colors.Primary
                                )
                                Icon(
                                    Icons.Default.ExpandMore, 
                                    contentDescription = null, 
                                    tint = LionTheme.colors.Primary, 
                                    modifier = Modifier
                                        .size(12.dp)
                                        .rotate(arrowRotation)
                                )
                            }
                            
                            com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu(
                                 expanded = showRepsTypeMenu,
                                 onDismissRequest = { showRepsTypeMenu = false }
                            ) {
                                com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem(
                                    text = "Reps Fijas",
                                    onClick = {
                                        val newType = com.schwarckstudio.lionfitness.data.local.model.RepsTargetType.FIXED
                                        exercise.sets.forEachIndexed { index, s ->
                                            onUpdateSet(index, s.copy(repsType = newType))
                                        }
                                        showRepsTypeMenu = false
                                    }
                                )
                                com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem(
                                    text = "Rango de Reps",
                                    onClick = {
                                         val newType = com.schwarckstudio.lionfitness.data.local.model.RepsTargetType.RANGE
                                         exercise.sets.forEachIndexed { index, s ->
                                             onUpdateSet(index, s.copy(repsType = newType))
                                         }
                                         showRepsTypeMenu = false
                                    }
                                )
                            }
                        }
                        
                        Spacer(Modifier.width(48.dp)) // Delete placeholder space
                    }
                    
                    exercise.sets.forEachIndexed { index, set ->
                        SetRow(
                            index = index + 1,
                            set = set,
                            onUpdate = { updatedSet -> onUpdateSet(index, updatedSet) },
                            onDelete = { onRemoveSet(index) }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    
                    // Add Set Button
                    Button(
                        onClick = onAddSet,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LionTheme.colors.SurfaceVariant,
                            contentColor = LionTheme.colors.TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.exercise_add_set), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}


@Composable
fun SetRow(
    index: Int,
    set: ExerciseSet,
    onUpdate: (ExerciseSet) -> Unit,
    onDelete: () -> Unit
) {
    var showTypeMenu by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Set Badge (Centered in 50dp like header)
        Box(
            modifier = Modifier.width(50.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = when (set.type) {
                            com.schwarckstudio.lionfitness.data.local.model.SetType.WARMUP -> LionTheme.colors.AccentOrange.copy(alpha = 0.2f)
                            com.schwarckstudio.lionfitness.data.local.model.SetType.DROP_SET -> LionTheme.colors.AccentPurple.copy(alpha = 0.2f)
                            com.schwarckstudio.lionfitness.data.local.model.SetType.FAILURE -> LionTheme.colors.AccentRed.copy(alpha = 0.2f)
                            else -> LionTheme.colors.AccentGreen.copy(alpha = 0.2f)
                        },
                        shape = CircleShape
                    )
                    .clickable { showTypeMenu = true },
                contentAlignment = Alignment.Center
            ) {
                val label = when (set.type) {
                    com.schwarckstudio.lionfitness.data.local.model.SetType.WARMUP -> "W"
                    com.schwarckstudio.lionfitness.data.local.model.SetType.DROP_SET -> "D"
                    com.schwarckstudio.lionfitness.data.local.model.SetType.FAILURE -> "F"
                    else -> "$index"
                }
                val textColor = when (set.type) {
                    com.schwarckstudio.lionfitness.data.local.model.SetType.WARMUP -> LionTheme.colors.AccentOrange
                    com.schwarckstudio.lionfitness.data.local.model.SetType.DROP_SET -> LionTheme.colors.AccentPurple
                    com.schwarckstudio.lionfitness.data.local.model.SetType.FAILURE -> LionTheme.colors.AccentRed
                    else -> LionTheme.colors.AccentGreen
                }
                Text(
                    text = label,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )

                com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu(
                    expanded = showTypeMenu,
                    onDismissRequest = { showTypeMenu = false }
                ) {
                    com.schwarckstudio.lionfitness.data.local.model.SetType.entries.forEach { type ->
                        com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem(
                            text = type.toDisplayName(),
                            onClick = {
                                onUpdate(set.copy(type = type))
                                showTypeMenu = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Weight Input (Re-added)
        CompactNumericInput(
            value = set.weight,
            onValueChange = { onUpdate(set.copy(weight = it)) },
            placeholder = "—", // Dash or 0
            modifier = Modifier.width(70.dp)
        )

        Spacer(Modifier.width(8.dp))

        // Reps Logic with Animation
        androidx.compose.animation.AnimatedContent(
            targetState = set.repsType == com.schwarckstudio.lionfitness.data.local.model.RepsTargetType.RANGE,
            label = "repsInputAnim"
        ) { isRange ->
            if (isRange) {
                // Range Inputs - Displaces layout naturally
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CompactNumericInput(
                        value = set.repsMin,
                        onValueChange = { onUpdate(set.copy(repsMin = it)) },
                        placeholder = "Min",
                        modifier = Modifier.width(55.dp)
                    )
                    Text(
                        " - ",
                        color = LionTheme.colors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    CompactNumericInput(
                        value = set.repsMax,
                        onValueChange = { onUpdate(set.copy(repsMax = it)) },
                        placeholder = "Max",
                        modifier = Modifier.width(55.dp)
                    )
                }
            } else {
                // Fixed Input
                CompactNumericInput(
                    value = set.repsMin.ifEmpty { set.reps },
                    onValueChange = { onUpdate(set.copy(reps = it, repsMin = it)) },
                    placeholder = "8",
                    modifier = Modifier.width(60.dp)
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // Delete Button
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .size(40.dp)
                .background(LionTheme.colors.AccentRed.copy(alpha = 0.1f), CircleShape)
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = stringResource(R.string.common_delete),
                tint = LionTheme.colors.AccentRed,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun CompactNumericInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { 
            Text(
                placeholder, 
                color = LionTheme.colors.TextSecondary.copy(alpha=0.4f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            ) 
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, color = LionTheme.colors.TextPrimary),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = LionTheme.colors.SurfaceVariant,
            unfocusedContainerColor = LionTheme.colors.SurfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = CircleShape,
        modifier = modifier.height(50.dp) // Height matches design
    )
}
