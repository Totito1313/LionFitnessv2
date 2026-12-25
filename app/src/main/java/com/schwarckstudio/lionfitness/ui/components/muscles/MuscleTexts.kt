package com.schwarckstudio.lionfitness.ui.components.muscles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.RankedLift
import com.schwarckstudio.lionfitness.domain.logic.SetGoal
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.localText
import kotlin.math.ceil

/** «1 serie», «6,5 series». */
@Composable
fun setsText(sets: Float): String = pluralStringResource(R.plurals.muscles_sets, if (sets == 1f) 1 else 2, sets.toDouble().localText(1))

/** «de 10 a 20». */
@Composable
fun goalText(goal: SetGoal): String = when (goal.from) {
    goal.to -> goal.to.toString()
    0 -> stringResource(R.string.muscles_goal_up_to, goal.to)
    else -> stringResource(R.string.muscles_goal_range, goal.from, goal.to)
}

/** «8 kg para Diamante». Se redondea hacia arriba: con eso se llega seguro. */
@Composable
fun nextRankText(lift: RankedLift): String {
    val next = lift.score.rank.next
    val left = lift.toNext
    return if (next == null || left == null) stringResource(R.string.rank_top) else stringResource(R.string.rank_to_next, "${ceil(left.inShownWeight()).localText(0)} ${Units.weight}", next.label)
}

/** Un trozo del cuerpo y sus series, comparadas con las del que más. */
@Composable
fun ShareRow(name: String, sets: Float, most: Float, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier)
            .heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x4).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Text(name, style = LionType.body, color = if (sets > 0f) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary)
            LionProgressBar(if (most > 0f) sets / most else 0f, color = LionTheme.colors.Chart)
        }
        // El ancho no depende de la cifra: si no, cada barra tendría su propia escala
        Text(
            setsText(sets), Modifier.widthIn(min = LionSize.Tile), style = LionType.secondary, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.End
        )
    }
}
