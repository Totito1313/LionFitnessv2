package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseHistoryStats
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseSessionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Un día en que se hizo el ejercicio. */
data class ExerciseSession(val id: String, val name: String, val date: Long, val sets: List<WorkoutSetEntity>)

/** Repetición máxima estimada (Epley). Con una sola repetición es el propio peso. */
fun estimatedOneRepMax(weight: Double, reps: Int): Double = if (reps <= 1) weight else weight * (1 + reps / 30.0)

/** Las series de cada día de un ejercicio, para decidir el peso de hoy. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
    exerciseId: String,
    exerciseName: String,
    measure: Measure,
    onDismiss: () -> Unit,
    viewModel: ExerciseHistoryViewModel = hiltViewModel<ExerciseHistoryViewModel, ExerciseHistoryViewModel.Factory>(
        key = "history_$exerciseId"
    ) { it.create(exerciseId) }
) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    LionSheet(onDismissRequest = onDismiss, title = stringResource(R.string.history_title), subtitle = exerciseName) {
        sessions?.let { HistoryContent(it, measure) } ?: Spacer(Modifier.fillMaxWidth().height(220.dp))
    }
}

@Composable
private fun HistoryContent(sessions: List<ExerciseSession>, measure: Measure) {
    if (sessions.isEmpty()) {
        LionEmpty(
            icon = UiIcons.History,
            title = stringResource(R.string.history_empty_title),
            message = stringResource(R.string.history_empty_message)
        )
        return
    }
    ExerciseHistoryStats(sessions, measure)
    Spacer(Modifier.height(LionSpace.x12))
    val list = rememberLazyListState()
    LazyColumn(Modifier.fadingEdges(list), list, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        items(sessions, key = { it.id }) { ExerciseSessionCard(it) }
    }
}
