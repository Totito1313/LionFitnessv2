package com.schwarckstudio.lionfitness.ui.screens.training

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem

@Composable
fun ActiveTrainingScreen(
    routineId: String? = null,
    onNavigateBack: () -> Unit,
    onNavigateToSummary: (String) -> Unit = {},
    viewModel: ActiveTrainingViewModel = hiltViewModel()
) {
    LaunchedEffect(routineId) {
        if (routineId != null) {
            viewModel.startRoutine(routineId)
        }
    }

    val state by viewModel.state.collectAsState()

    // Handle finish navigation
    LaunchedEffect(state.isFinished) {
        if (state.isFinished) {
             state.sessionId?.let { onNavigateToSummary(it) } ?: onNavigateBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                ActiveWorkoutTopBar(
                    routineName = state.routineName,
                    durationSeconds = state.durationSeconds,
                    onFinish = { viewModel.onEvent(ActiveTrainingEvent.FinishWorkout) },
                    onNavigateBack = onNavigateBack
                )
            }
        ) { paddingValues ->
            if (state.exercises.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Text("Cargando entrenamiento...", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(paddingValues).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.exercises) { exercise ->
                        ActiveExerciseCard(
                            exercise = exercise,
                            onAddSet = { viewModel.onEvent(ActiveTrainingEvent.AddSet(exercise.exerciseId)) },
                            onRemoveSet = { index -> viewModel.onEvent(ActiveTrainingEvent.RemoveSet(exercise.exerciseId, index)) },
                            onCompleteSet = { index, weight, reps, rpe ->
                                viewModel.onEvent(ActiveTrainingEvent.CompleteSet(exercise.exerciseId, index, weight, reps, rpe))
                            },
                            onSetTypeChange = { index, type ->
                                viewModel.onEvent(ActiveTrainingEvent.UpdateSetType(exercise.exerciseId, index, type))
                            }
                        )
                    }
                    // Add Exercise Button (Global)
                    item {
                         OutlinedButton(
                            onClick = { /* TODO: Open add exercise sheet */ },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, com.schwarckstudio.lionfitness.ui.theme.LionTheme.colors.CardBorder)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Añadir Ejercicio",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Add bottom spacing for FAB or timer overlay
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
        
        // Rest Timer Overlay
        AnimatedVisibility(
            visible = state.isRestTimerRunning,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            RestTimerOverlay(
                secondsRemaining = state.restTimeRemaining,
                onAddSeconds = { viewModel.onEvent(ActiveTrainingEvent.AddRestTime(it)) },
                onSkip = { viewModel.onEvent(ActiveTrainingEvent.CancelRestTimer) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutTopBar(
    routineName: String?,
    durationSeconds: Long,
    onFinish: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Row 1: Header (Back, Title, Terminate)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.align(Alignment.CenterStart).size(24.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Atrás",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "ENTRENAMIENTO", // Or routineName?.uppercase() ?: "ENTRENAMIENTO"
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.align(Alignment.Center)
            )

            Text(
                text = "TERMINAR",
                style = MaterialTheme.typography.labelLarge,
                color = com.schwarckstudio.lionfitness.ui.theme.LionTheme.colors.AccentRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable(onClick = onFinish)
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Row 2: Timer
        Text(
            text = "TIEMPO TRANSCURRIDO",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = formatTime(durationSeconds),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Row 3: Biometrics (Placeholder)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = com.schwarckstudio.lionfitness.ui.theme.SamsungIcons.Bolt, // Using Bolt as Energy/Kcal
                contentDescription = null,
                tint = com.schwarckstudio.lionfitness.ui.theme.LionTheme.colors.AccentBlue,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "320", // Placeholder
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = " KCAL",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(16.dp))
            Divider(
                modifier = Modifier.height(16.dp).width(1.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.width(16.dp))

            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Favorite, // Heart
                contentDescription = null,
                tint = com.schwarckstudio.lionfitness.ui.theme.LionTheme.colors.AccentRed,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "128", // Placeholder
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = " BPM",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ActiveExerciseCard(
    exercise: ActiveWorkoutExercise,
    onAddSet: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onCompleteSet: (Int, Double, Int, Float?) -> Unit,
    onSetTypeChange: (Int, SetType) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                 // No image in new design, just text
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.exerciseName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                         color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ver historial",
                        style = MaterialTheme.typography.labelMedium,
                        color = com.schwarckstudio.lionfitness.ui.theme.LionTheme.colors.AccentBlue,
                        modifier = Modifier.clickable { /* Show history */ }
                    )
                }
                
                IconButton(onClick = { /* Exercise Menu */ }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            // Sets Header Table
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SERIE", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("PREVIO", modifier = Modifier.weight(2f), textAlign = TextAlign.Center, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("KG", modifier = Modifier.weight(1.5f), textAlign = TextAlign.Center, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("REPS", modifier = Modifier.weight(1.5f), textAlign = TextAlign.Center, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("RPE", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("OK", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            // Sets List
            exercise.sets.forEachIndexed { index, set ->
                ActiveSetRow(
                    index = index,
                    set = set,
                    onUpdate = { w, r, rpe -> },
                    onComplete = { w, r -> onCompleteSet(index, w, r, null) },
                    onRemove = { onRemoveSet(index) },
                    onChangeType = { newType -> onSetTypeChange(index, newType) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            // Add Set Button
            Button(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant, // Light gray
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("AGREGAR SERIE", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ActiveSetRow(
    index: Int,
    set: ActiveWorkoutSet,
    onUpdate: (Double, Int, Float?) -> Unit,
    onComplete: (Double, Int) -> Unit,
    onRemove: () -> Unit,
    onChangeType: (SetType) -> Unit
) {
    var weightText by remember(set.weight) { mutableStateOf(set.weight?.toString() ?: "") }
    var repsText by remember(set.reps) { mutableStateOf(set.reps?.toString() ?: "") }
    var rpeText by remember(set.rpe) { mutableStateOf(set.rpe?.toString() ?: "") }
    var showTypeSelector by remember { mutableStateOf(false) }
    
    // Auto-fill defaults
    LaunchedEffect(Unit) {
        if (weightText.isEmpty() && set.targetWeight != null) weightText = set.targetWeight.toString()
        if (repsText.isEmpty() && set.targetReps != null) repsText = set.targetReps.toString()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. SET INDICATOR (Circle)
        Box(
            modifier = Modifier.weight(1f).wrapContentWidth(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            val typeColor = when(set.type) {
                SetType.WARMUP -> Color(0xFFFFCC80) // Light Orange
                SetType.DROP_SET -> Color(0xFFCE93D8) // Light Purple
                SetType.FAILURE -> Color(0xFFEF9A9A) // Light Red
                SetType.NORMAL -> if (set.isCompleted) Color(0xFFA5D6A7) else Color(0xFFE8F5E9) // Green tint
                else -> Color.Gray
            }
             val textColor = when(set.type) {
                SetType.WARMUP -> Color(0xFFE65100) 
                SetType.DROP_SET -> Color(0xFF4A148C) 
                SetType.FAILURE -> Color(0xFFB71C1C) 
                SetType.NORMAL -> if (set.isCompleted) Color(0xFF2E7D32) else Color(0xFF1B5E20)
                else -> Color.Black
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(typeColor)
                    .clickable { showTypeSelector = true },
                contentAlignment = Alignment.Center
            ) {
                 val label = when(set.type) {
                    SetType.WARMUP -> "W"
                    SetType.DROP_SET -> "D"
                    SetType.FAILURE -> "F"
                    else -> "${set.setNumber}"
                }
                Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = textColor)
            }
            
            LionDropDownMenu(
                expanded = showTypeSelector,
                onDismissRequest = { showTypeSelector = false }
            ) {
                SetType.entries.forEach { type ->
                    LionDropdownMenuItem(
                        text = type.toDisplayName(),
                        onClick = { onChangeType(type); showTypeSelector = false }
                    )
                }
                
                LionDropdownMenuItem(
                    text = "Eliminar Serie",
                    textColor = Color.Red,
                    onClick = { onRemove(); showTypeSelector = false }
                )
            }
        }

        // 2. PREVIOUS (History)
        Column(
            modifier = Modifier.weight(2f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val prevText = if (set.previousWeight != null && set.previousReps != null) {
                "${set.previousWeight}kg x${set.previousReps}"
            } else {
                "-"
            }
            Text(prevText, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
        }

        // 3. KG INPUT (Pill)
        Box(modifier = Modifier.weight(1.5f).padding(horizontal = 4.dp)) {
            PillInput(
                value = weightText,
                onValueChange = { weightText = it },
                placeholder = set.targetWeight?.toString() ?: "-"
            )
        }

        // 4. REPS INPUT (Pill)
        Box(modifier = Modifier.weight(1.5f).padding(horizontal = 4.dp)) {
            PillInput(
                value = repsText,
                onValueChange = { repsText = it },
                placeholder = set.targetReps?.toString() ?: "-"
            )
        }

        // 5. RPE INPUT (Small Pill/Text)
        Box(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
            PillInput(
                value = rpeText,
                onValueChange = { rpeText = it },
                placeholder = "-" // "RPE"
            )
        }

        // 6. CHECK BUTTON
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val isChecked = set.isCompleted
            val checkColor = if (isChecked) Color(0xFF00C853) else Color(0xFFE0E0E0) // Green vs Gray
            
            IconButton(
                onClick = {
                    val w = weightText.toDoubleOrNull() ?: 0.0
                    val r = repsText.toIntOrNull() ?: 0
                    val rpeVal = rpeText.toFloatOrNull()
                    if (w > 0 && r > 0) {
                        onComplete(w, r)
                        val updatedW = weightText.toDoubleOrNull() ?: set.weight ?: 0.0
                        val updatedR = repsText.toIntOrNull() ?: set.reps ?: 0
                        onUpdate(updatedW, updatedR, rpeVal)
                    }
                },
                modifier = Modifier
                    .size(24.dp) // Reduced from 32dp
                    .clip(CircleShape)
                    .background(checkColor)
            ) {
                 if (isChecked) {
                     Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp)) // Reduced icon
                 } else {
                     Icon(Icons.Default.Check, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                 }
            }
        }
    }
}

@Composable
fun PillInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = LocalTextStyle.current.copy(
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        ),
        singleLine = true,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.5f)), // Light gray pill
                contentAlignment = Alignment.Center
            ) {
                if (value.isEmpty()) {
                    Text(placeholder, color = Color.Gray, fontSize = 14.sp)
                }
                innerTextField()
            }
        }
    )
}

fun SetType.toDisplayName(): String {
    return when(this) {
        SetType.NORMAL -> "Normal"
        SetType.WARMUP -> "Calentamiento"
        SetType.DROP_SET -> "Drop Set"
        SetType.FAILURE -> "Fallo"
        SetType.TABATA -> "Tabata"
    }
}

private fun formatTime(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}

// Extension for fractional width
fun Modifier.weight(weight: Float, fill: Boolean = true): Modifier = this.then(Modifier.weight(weight, fill))

@Composable
fun CellText(text: String, width: Float, textAlign: TextAlign, fontSize: androidx.compose.ui.unit.TextUnit) {
   androidx.compose.material3.Text(
       text = text, 
       modifier = Modifier.fillMaxWidth(width),
       textAlign = textAlign,
       fontSize = fontSize,
       color = Color.Gray
   )
}

@Composable
fun RestTimerOverlay(
    secondsRemaining: Int,
    onAddSeconds: (Int) -> Unit,
    onSkip: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                androidx.compose.material3.Text(
                    text = "DESCANSO",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
                androidx.compose.material3.Text(
                    text = formatTime(secondsRemaining.toLong()),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onAddSeconds(30) }) {
                    androidx.compose.material3.Text("+30s")
                }
                
                Button(onClick = onSkip) {
                    androidx.compose.material3.Text("Omitir")
                }
            }
        }
    }
}
