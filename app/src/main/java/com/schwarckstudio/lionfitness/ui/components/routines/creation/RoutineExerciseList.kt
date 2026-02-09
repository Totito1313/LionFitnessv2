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
    repsMin = this.repsMin.toIntOrNull(),
    repsMax = this.repsMax.toIntOrNull(),
    repsType = this.repsType,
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
    repsType = this.repsType,
    repsMin = this.repsMin?.toString() ?: "",
    repsMax = this.repsMax?.toString() ?: "",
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
                            showDragHandle = true,
                            onSetChanged = { idx, setRowData ->
                                onUpdateSet(exercise.id, idx, setRowData.toExerciseSet())
                            },
                            onSetTypeChanged = { idx, newType ->
                                val currentSet = exercise.sets[idx]
                                onUpdateSet(exercise.id, idx, currentSet.copy(type = newType))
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

