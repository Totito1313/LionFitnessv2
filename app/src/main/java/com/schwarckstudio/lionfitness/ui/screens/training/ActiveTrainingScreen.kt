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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.training.components.PlateCalculatorDialog
import androidx.compose.material.icons.filled.Calculate
import com.schwarckstudio.lionfitness.ui.components.routines.ExerciseCardData
import com.schwarckstudio.lionfitness.ui.components.routines.ExerciseCardMode
import com.schwarckstudio.lionfitness.ui.components.routines.SetRowData
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineExerciseCard as GlobalRoutineExerciseCard
import com.schwarckstudio.lionfitness.ui.components.routines.WorkoutCompletionOverlay

/**
 * Mapper: ActiveWorkoutSet -> SetRowData
 */
fun ActiveWorkoutSet.toSetRowData(): SetRowData = SetRowData(
    id = this.id.hashCode().toLong(),
    setNumber = this.setNumber,
    setType = this.type,
    targetWeight = this.targetWeight,
    targetReps = this.targetReps?.toIntOrNull(),
    performedWeight = this.weight,
    performedReps = this.reps,
    repsMin = this.reps, // Active mode uses performed reps as min for display consistency
    repsMax = null,
    repsType = com.schwarckstudio.lionfitness.data.local.model.RepsTargetType.FIXED,
    rpe = this.rpe,
    isCompleted = this.isCompleted,
    previousWeight = this.previousWeight,
    previousReps = this.previousReps
)

/**
 * Mapper: ActiveWorkoutExercise -> ExerciseCardData
 */
fun ActiveWorkoutExercise.toExerciseCardData(): ExerciseCardData = ExerciseCardData(
    exerciseId = this.exerciseId.toLongOrNull() ?: 0L,
    exerciseName = this.exerciseName,
    gifUrl = this.exerciseImageUrl,
    localMediaPath = this.localMediaPath,
    sets = this.sets.map { it.toSetRowData() },
    notes = this.note.orEmpty()
)

@Composable
fun ActiveTrainingScreen(
    routineId: String? = null,
    repeatSessionId: String? = null,
    onNavigateBack: () -> Unit,
    onNavigateToSummary: (String) -> Unit = {},
    viewModel: ActiveTrainingViewModel = hiltViewModel()
) {
    LaunchedEffect(routineId, repeatSessionId) {
        when {
            routineId != null -> viewModel.startRoutine(routineId)
            repeatSessionId != null -> viewModel.startFromPreviousSession(repeatSessionId)
        }
    }
    
    val navigator = LocalNavigator.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    // Observer for Exercise Selection Result
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                 val result = NavigationResultManager.consumeResult()
                 if (!result.isNullOrEmpty()) {
                     result.forEach { exercise ->
                         viewModel.onEvent(ActiveTrainingEvent.AddNewExercise(exercise.id))
                     }
                 }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val state by viewModel.state.collectAsState()

    // Handle finish navigation
    var showCompletionOverlay by remember { mutableStateOf(false) }

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) {
             showCompletionOverlay = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                ActiveWorkoutTopBar(
                    routineName = state.routineName,
                    durationSeconds = state.liveStats.durationSeconds,
                    calories = state.liveStats.calories,
                    heartRate = state.liveStats.heartRate,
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
                        GlobalRoutineExerciseCard(
                            data = exercise.toExerciseCardData(),
                            mode = ExerciseCardMode.ACTIVE,
                            onAddSet = { viewModel.onEvent(ActiveTrainingEvent.AddSet(exercise.exerciseId)) },
                            onSetDeleted = { index -> viewModel.onEvent(ActiveTrainingEvent.RemoveSet(exercise.exerciseId, index)) },
                            onSetChanged = { index, row ->
                                viewModel.onEvent(
                                    ActiveTrainingEvent.UpdateSetValues(
                                        exercise.exerciseId, index, row.performedWeight, row.performedReps, row.rpe
                                    )
                                )
                            },
                            onSetCompleted = { index, _ ->
                                exercise.sets.getOrNull(index)?.let { set ->
                                    viewModel.onEvent(
                                        ActiveTrainingEvent.CompleteSet(
                                            exercise.exerciseId, index, set.weightToLog, set.repsToLog, set.rpe
                                        )
                                    )
                                }
                            },
                            onSetTypeChanged = { index, type ->
                                viewModel.onEvent(ActiveTrainingEvent.UpdateSetType(exercise.exerciseId, index, type))
                            },
                            onNotesChanged = { note ->
                                viewModel.onEvent(ActiveTrainingEvent.UpdateExerciseNote(exercise.exerciseId, note))
                            }
                        )
                    }
                    // Add Exercise Button (Global)
                    item {
                         OutlinedButton(
                            onClick = { navigator.navigate(Screen.ExerciseSelection) },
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
        
        // Completion Overlay
        if (showCompletionOverlay) {
            WorkoutCompletionOverlay(
                show = true,
                totalSets = state.exercises.sumOf { it.sets.count { set -> set.isCompleted } },
                totalVolume = state.liveStats.totalVolumeKg.toInt(), // Corrected field name
                elapsedTime = formatTime(state.liveStats.durationSeconds),
                onClose = {
                    showCompletionOverlay = false
                    state.sessionId?.let { onNavigateToSummary(it) } ?: onNavigateBack()
                }
            )
        }
    }
}

@Composable
fun ActiveWorkoutTopBar(
    routineName: String?,
    durationSeconds: Long,
    calories: Int,
    heartRate: Int,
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
        
        // Helper Tools Row
        Row(
           modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
           horizontalArrangement = Arrangement.End
        ) {
             var showCalculator by remember { mutableStateOf(false) }
             
             if (showCalculator) {
                 PlateCalculatorDialog(onDismiss = { showCalculator = false })
             }

             FilledTonalButton(
                 onClick = { showCalculator = true },
                 contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                 modifier = Modifier.height(32.dp)
             ) {
                 Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                 Spacer(modifier = Modifier.width(4.dp))
                 Text("Calculadora", fontSize = 12.sp)
             }
        }

        Spacer(modifier = Modifier.height(4.dp))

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

        // Row 3: Biometrics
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
                text = "$calories",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = " KCAL",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )

            if (heartRate > 0) {
                Spacer(modifier = Modifier.width(16.dp))
                HorizontalDivider(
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
                    text = "$heartRate",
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

private fun formatTime(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format("%02d:%02d", minutes, secs)
    }
}
