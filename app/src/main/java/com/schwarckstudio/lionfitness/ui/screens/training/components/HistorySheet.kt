package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.localText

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
    onDismiss: () -> Unit,
    viewModel: ExerciseHistoryViewModel = hiltViewModel<ExerciseHistoryViewModel, ExerciseHistoryViewModel.Factory>(
        key = "history_$exerciseId"
    ) { it.create(exerciseId) }
) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    LionSheet(onDismissRequest = onDismiss, title = stringResource(R.string.history_title), subtitle = exerciseName) {
        sessions?.let { HistoryContent(it) } ?: Spacer(Modifier.fillMaxWidth().height(220.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryContent(sessions: List<ExerciseSession>) {
    if (sessions.isEmpty()) {
        LionEmpty(
            icon = UiIcons.History,
            title = stringResource(R.string.history_empty_title),
            message = stringResource(R.string.history_empty_message)
        )
        return
    }
    val working = sessions.flatMap { it.sets }.filter { it.type != SetType.WARMUP }
    val locale = appLocale
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatCell(stringResource(R.string.history_best), (working.maxOfOrNull { it.weight } ?: 0.0).localText(), Modifier.weight(1f), unit = "kg")
        StatCell(
            stringResource(R.string.history_one_rm),
            (working.maxOfOrNull { estimatedOneRepMax(it.weight, it.reps) } ?: 0.0).localText(0),
            Modifier.weight(1f),
            unit = "kg"
        )
        StatCell(stringResource(R.string.history_sessions), sessions.size.toString(), Modifier.weight(1f))
    }
    Spacer(Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 4.dp)) {
        items(sessions, key = { it.id }) { session ->
            LionCell(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dayText(session.date, locale),
                        style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = session.name,
                        style = LionType.secondary,
                        color = LionTheme.colors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(start = 8.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    session.sets.forEach { set ->
                        LionTag(
                            text = liftText(set.weight, set.reps.toString()),
                            color = if (set.isPersonalRecord) LionTheme.colors.GoldText else LionTheme.colors.TextPrimary,
                            icon = if (set.isPersonalRecord) UiIcons.Trophy else null,
                            background = if (set.isPersonalRecord) LionTheme.colors.Gold.copy(alpha = 0.18f) else LionTheme.colors.Cell
                        )
                    }
                }
            }
        }
    }
}
