package com.schwarckstudio.lionfitness.ui.screens.muscles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.Balance
import com.schwarckstudio.lionfitness.domain.logic.BalancePair
import com.schwarckstudio.lionfitness.domain.logic.MuscleRank
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.goalShare
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitBar
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.muscles.RankMedal
import com.schwarckstudio.lionfitness.ui.components.muscles.color
import com.schwarckstudio.lionfitness.ui.components.muscles.nextRankText
import com.schwarckstudio.lionfitness.ui.components.muscles.setsText
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.percent

/** Los músculos por su rango, de más a menos, y los que aún no tienen. Sin [board] falta saber cuánto se pesa. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RankingCard(board: RankBoard?, onMuscle: (Muscle) -> Unit, onLogWeight: () -> Unit) {
    LionCard(Modifier.fillMaxWidth()) {
        if (board == null) {
            LionEmpty(UiIcons.Trophy, stringResource(R.string.rank_waiting), stringResource(R.string.rank_empty_weight)) {
                LionButton(stringResource(R.string.rank_log_weight), onLogWeight, icon = UiIcons.Scale)
            }
            return@LionCard
        }
        if (board.muscles.isEmpty()) LionEmpty(UiIcons.Trophy, stringResource(R.string.rank_waiting), stringResource(R.string.rank_empty))
        board.muscles.forEachIndexed { index, rank ->
            if (index > 0) Hairline()
            RankRow(index + 1, rank) { onMuscle(rank.muscle) }
        }
        if (board.waiting.isNotEmpty()) {
            Hairline()
            Column(Modifier.padding(top = LionSpace.x14), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                if (board.muscles.isNotEmpty()) Eyebrow(stringResource(R.string.rank_waiting))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    board.waiting.forEach { muscle -> LionChip(muscle.label, selected = false, onClick = { onMuscle(muscle) }) }
                }
                Text(stringResource(R.string.rank_waiting_note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
        }
    }
}

/** El puesto, la medalla y cuánto falta para la siguiente. La flecha dice que este mes subió. */
@Composable
private fun RankRow(place: Int, rank: MuscleRank, onClick: () -> Unit) {
    val colors = LionTheme.colors
    Row(
        Modifier.fillMaxWidth().pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).padding(vertical = LionSpace.x12).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)
    ) {
        Text(place.toString(), Modifier.widthIn(min = LionIcon.Medium), style = LionType.number, color = colors.TextTertiary)
        RankMedal(rank.score.rank, description = null)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(rank.muscle.label, Modifier.weight(1f), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = colors.TextPrimary)
                if (rank.hasRisen) Icon(UiIcons.ArrowUp, stringResource(R.string.rank_risen), Modifier.size(LionIcon.Tiny), tint = colors.PositiveText)
                Text(rank.score.rank.label, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = if (rank.hasRisen) colors.PositiveText else colors.TextPrimary)
            }
            LionProgressBar(rank.score.progress, color = rank.score.rank.color)
            Text(nextRankText(rank.lift), style = LionType.caption, color = colors.TextSecondary)
        }
    }
}

/** Dos lados que conviene entrenar parecido, frente a frente. */
@Composable
internal fun BalanceCard(balances: List<Balance>) {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        balances.forEachIndexed { index, balance ->
            if (index > 0) Hairline()
            BalanceRow(balance)
        }
        Text(stringResource(R.string.balance_note, Balance.WEEKS.toInt()), style = LionType.caption, color = LionTheme.colors.TextSecondary)
    }
}

@Composable
private fun BalanceRow(balance: Balance) {
    val colors = LionTheme.colors
    val (first, second) = when (balance.pair) {
        BalancePair.PushPull -> stringResource(R.string.balance_push) to stringResource(R.string.balance_pull)
        BalancePair.QuadsHamstrings -> Muscle.QUADS.label to Muscle.HAMSTRINGS.label
    }
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Side(first, balance.first, Modifier.weight(1f), Alignment.Start)
            Side(second, balance.second, Modifier.weight(1f), Alignment.End)
        }
        // Con cuatro series no hay reparto que enseñar
        if (balance.isKnown) LionSplitBar(balance.share, middle = true)
        Text(
            when {
                !balance.isKnown -> stringResource(R.string.balance_unknown)
                balance.isEven -> stringResource(R.string.balance_even)
                else -> pluralStringResource(R.plurals.balance_short, balance.missing, balance.missing, (if (balance.isFirstShort) first else second).lowercase())
            },
            style = LionType.secondary, color = if (balance.isKnown && balance.isEven) colors.PositiveText else colors.TextSecondary
        )
    }
}

@Composable
private fun Side(name: String, sets: Float, modifier: Modifier, alignment: Alignment.Horizontal) {
    Column(modifier, horizontalAlignment = alignment) {
        Text(name, style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
        Text(setsText(sets), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}

/** Cuánto de su meta lleva cada zona: el borde es haberla cumplido. */
@Composable
internal fun ShareCard(state: MusclesUiState) {
    val share = remember(state.sets, state.goals) { state.sets.goalShare(state.goals) }
    val before = remember(state.setsBefore, state.goals) { state.setsBefore.goalShare(state.goals) }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        LionRadar(
            share.keys.map { it.label }, share.values.toList(), stringResource(R.string.share_zones_description, share.entries.joinToString(", ") { "${it.key.label} ${Math.round(it.value * 100)}".percent() }),
            before = before.values.toList().takeIf { state.setsBefore.isNotEmpty() }
        )
        Text(
            stringResource(if (state.setsBefore.isNotEmpty()) R.string.share_zones_note else R.string.share_zones_first), style = LionType.caption, color = LionTheme.colors.TextSecondary
        )
    }
}
