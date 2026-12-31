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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.estimatedOneRepMax
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText

/** Lo mejor que se ha hecho de un ejercicio, en lo que se mida, y cuántas veces. */
@Composable
fun ExerciseHistoryStats(sessions: List<ExerciseSession>, measure: Measure, color: Color = LionTheme.colors.Cell) {
    val marks = sessions.flatMap { it.marks }
    val locale = appLocale
    val stats: List<Triple<Int, String, String?>> = when (measure) {
        Measure.WEIGHT -> listOf(
            Triple(R.string.history_best, (marks.maxOfOrNull { it.weight } ?: 0.0).localWeight(), Units.weight),
            Triple(R.string.history_one_rm, (sessions.maxOfOrNull { it.oneRepMax } ?: 0.0).localWeight(0), Units.weight)
        )
        Measure.BODYWEIGHT -> listOf(
            Triple(R.string.history_most_reps, (marks.maxOfOrNull { it.reps } ?: 0).toString(), null),
            marks.maxOf { it.weight }.let { extra ->
                if (extra > 0) Triple(R.string.history_most_extra, extra.localWeight(), Units.weight)
                else Triple(R.string.history_total_reps, marks.sumOf { it.reps }.toDouble().localText(0), null)
            }
        )
        Measure.TIME -> listOf(
            Triple(R.string.history_longest, clockText((marks.maxOfOrNull { it.seconds ?: 0 } ?: 0).toLong()), null),
            Triple(R.string.history_total_time, (marks.sumOf { it.seconds ?: 0 } / 60.0).localText(0), "min")
        )
        Measure.DISTANCE -> listOfNotNull(
            Triple(R.string.history_farthest, ((marks.maxOfOrNull { it.meters ?: 0.0 } ?: 0.0) / 1000).toLocalText(locale), "km"),
            // Un ritmo solo dice algo a partir de cierta distancia
            marks.filter { (it.meters ?: 0.0) >= 400 && (it.seconds ?: 0) > 0 }.minOfOrNull { it.seconds!! / (it.meters!! / 1000) }
                ?.let { Triple(R.string.history_best_pace, clockText(it.toLong()), "/km") }
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        stats.forEach { (label, value, unit) -> StatCell(stringResource(label), value, Modifier.weight(1f), unit, color = color) }
        StatCell(stringResource(R.string.history_sessions), sessions.size.toString(), Modifier.weight(1f), color = color)
    }
}

/** Las series que cuentan de ese día. */
val ExerciseSession.marks: List<Mark> get() = sets.filter { it.type != SetType.WARMUP }.map { it.mark }

/** La mejor estimación de una repetición máxima de ese día. */
val ExerciseSession.oneRepMax: Double get() = marks.maxOfOrNull { estimatedOneRepMax(it.weight, it.reps) } ?: 0.0

/** La cifra de ese día que se dibuja en la gráfica del ejercicio. */
fun ExerciseSession.figure(measure: Measure): Double = when (measure) {
    Measure.WEIGHT -> oneRepMax
    Measure.BODYWEIGHT -> marks.maxOfOrNull { it.reps }?.toDouble()
    Measure.TIME -> marks.maxOfOrNull { it.seconds ?: 0 }?.toDouble()
    Measure.DISTANCE -> marks.sumOf { it.meters ?: 0.0 } / 1000
} ?: 0.0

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
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = LionSpace.x8)
            )
        }
        Spacer(Modifier.height(LionSpace.x8))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            session.sets.forEach { set ->
                val counted = stringResource(R.string.set_counted_by_watch)
                val mark = set.mark.text()
                LionTag(
                    text = mark, modifier = if (set.countedByWatch) Modifier.semantics(mergeDescendants = true) { contentDescription = "$mark. $counted" } else Modifier,
                    color = if (set.isPersonalRecord) LionTheme.colors.GoldText else LionTheme.colors.TextPrimary,
                    icon = if (set.isPersonalRecord) UiIcons.Trophy else if (set.countedByWatch) UiIcons.Watch else null,
                    background = if (set.isPersonalRecord) LionTheme.colors.Gold.copy(alpha = LionVeil.Light) else LionTheme.colors.Cell
                )
            }
        }
    }
}
