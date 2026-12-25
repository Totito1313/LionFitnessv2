package com.schwarckstudio.lionfitness.ui.components.muscles

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.MOST_REPS
import com.schwarckstudio.lionfitness.domain.logic.Rank
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.Ranks
import com.schwarckstudio.lionfitness.ui.components.exercises.LocalBodyForm
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.weighed

/** Los días de un mes, para decir cuántos se miran. */
private const val MonthDays = 30

/**
 * De dónde sale un rango: la escala entera de cada músculo, en veces el propio peso y en kilos para lo que pesa la persona.
 * [nameOf] da el nombre de un ejercicio por su id. Sin [board] no se sabe el peso y no se escriben kilos.
 */
@Composable
fun RankScaleSheet(board: RankBoard?, nameOf: (String) -> String?, onDismiss: () -> Unit, start: Muscle? = null) {
    val form = board?.form ?: LocalBodyForm.current
    var muscle by rememberSaveable {
        mutableStateOf(start?.takeIf { it in Ranks.muscles } ?: board?.muscles?.firstOrNull()?.muscle ?: Ranks.muscles.first())
    }
    val ranked = board?.get(muscle)
    val exercises = Ranks.exercisesFor(muscle)
    val exercise = ranked?.lift?.exercise?.exerciseId ?: exercises.first()
    val standard = Ranks.standards.getValue(exercise)
    LionSheet(onDismiss, title = stringResource(R.string.scale_title), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Text(stringResource(R.string.scale_message), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            Row(Modifier.fillMaxWidth().fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Ranks.muscles.forEach { one -> LionChip(one.label, one == muscle, { muscle = one }) }
            }
            val measured = nameOf(exercise)?.let { name -> if (board != null) stringResource(R.string.scale_with, name, board.weight.weighed(1)) else "$name." }
            val body = if (standard.addsBody) stringResource(R.string.scale_body) else null
            Text(listOfNotNull(measured, body).joinToString(" "), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
                Rank.entries.reversed().forEach { rank ->
                    ScaleRow(rank, standard.steps(form).getOrNull(rank.ordinal - 1), board?.weight, isHere = ranked?.score?.rank == rank)
                }
            }
            val others = (exercises - exercise).mapNotNull(nameOf)
            if (others.isNotEmpty()) Text(
                stringResource(R.string.scale_others, others.joinToString(", ")), style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
            Text(
                stringResource(R.string.scale_note, (Ranks.WINDOW_DAYS / MonthDays).toInt(), MOST_REPS), style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
        }
    }
}

/** Desde dónde empieza un rango; el primero, sin [times], desde la primera serie. */
@Composable
private fun ScaleRow(rank: Rank, times: Double?, weight: Double?, isHere: Boolean) {
    val here = if (isHere) Modifier.background(LionTheme.colors.Cell, LionShapes.Cell).border(2.dp, rank.color, LionShapes.Cell) else Modifier
    Row(
        Modifier.fillMaxWidth().then(here).heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x12, vertical = LionSpace.x6)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        RankMedal(rank, description = null)
        Column(Modifier.weight(1f)) {
            Text(rank.label, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary)
            Text(
                if (times == null) stringResource(R.string.scale_first) else stringResource(R.string.scale_times, times.localText(2)), style = LionType.secondary,
                color = LionTheme.colors.TextSecondary
            )
        }
        if (isHere) Text(stringResource(R.string.scale_here), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary)
        if (weight != null && times != null) Text(
            figureWithUnit((weight * times).localWeight(0), Units.weight), style = LionType.stat, color = LionTheme.colors.TextPrimary, maxLines = 1
        )
    }
}
