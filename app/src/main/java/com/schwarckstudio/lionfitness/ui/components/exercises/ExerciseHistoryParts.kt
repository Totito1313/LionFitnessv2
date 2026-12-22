package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.screens.training.components.estimatedOneRepMax
import com.schwarckstudio.lionfitness.ui.screens.training.components.liftText
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.localText

/** La mejor marca, lo que se podría levantar una vez y cuántas veces se hizo. */
@Composable
fun ExerciseHistoryStats(sessions: List<ExerciseSession>, color: Color = LionTheme.colors.Cell) {
    val working = sessions.flatMap { it.sets }.filter { it.type != SetType.WARMUP }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatCell(stringResource(R.string.history_best), (working.maxOfOrNull { it.weight } ?: 0.0).localText(), Modifier.weight(1f), "kg", color = color)
        StatCell(stringResource(R.string.history_one_rm), (sessions.maxOfOrNull { it.oneRepMax } ?: 0.0).localText(0), Modifier.weight(1f), "kg", color = color)
        StatCell(stringResource(R.string.history_sessions), sessions.size.toString(), Modifier.weight(1f), color = color)
    }
}

/** La mejor estimación de una repetición máxima de ese día. */
val ExerciseSession.oneRepMax: Double
    get() = sets.filter { it.type != SetType.WARMUP }.maxOfOrNull { estimatedOneRepMax(it.weight, it.reps) } ?: 0.0

/** Un día que se hizo el ejercicio, con todas sus series. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseSessionCard(session: ExerciseSession, modifier: Modifier = Modifier, color: Color = LionTheme.colors.Cell, onClick: (() -> Unit)? = null) {
    LionCell(modifier.fillMaxWidth(), color = color, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                dayText(session.date, appLocale), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary
            )
            Text(
                session.name, style = LionType.secondary, color = LionTheme.colors.TextSecondary,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 8.dp)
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
