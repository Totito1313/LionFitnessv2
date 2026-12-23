package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.logic.Balance
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.PlanFix
import com.schwarckstudio.lionfitness.domain.logic.PlanReview
import com.schwarckstudio.lionfitness.domain.logic.PlanWarning
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.Study
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.coach.TipCard
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.weekDayName

private const val COLUMNS = 4
private const val SHOWN = 8

/** Si una semana está bien compuesta para las metas de quien la hace, qué le falta y de qué cuidarse. [days] es la rutina de cada día. */
@Composable
fun PlanReviewCards(review: PlanReview, days: List<RoutineLook?>, onAdd: (PlanFix) -> Unit) {
    if (review.muscles.isEmpty()) {
        QuietMessage(stringResource(R.string.review_empty))
        return
    }
    val total = review.muscles.size
    ListLabel(stringResource(R.string.review_title), Modifier.padding(top = LionSpace.x4), stringResource(R.string.review_reach_of, total - review.short, total))
    ReviewMap(review, days)
    LionCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(bottom = LionSpace.x14), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.review_sets), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.title)
            Text(stringResource(R.string.review_sets_note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        var all by rememberSaveable { mutableStateOf(false) }
        // Primero los que más series piden, que son los que mandan en la semana
        val ordered = review.muscles.sortedWith(compareByDescending<GoalProgress> { it.goal.from }.thenBy { it.muscle.ordinal })
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            (if (all) ordered else ordered.take(SHOWN)).chunked(COLUMNS).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { GoalRing(it, Modifier.weight(1f)) }
                    repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        if (total > SHOWN) LionButton(
            if (all) stringResource(R.string.detail_show_less) else stringResource(R.string.review_all, total), { all = !all }, Modifier.fillMaxWidth().padding(top = LionSpace.x12), LionButtonStyle.Secondary, LionButtonSize.Medium
        )
    }
    if (review.balance.isKnown) BalanceCard(review.balance)
    val fixes = review.fixes.mapNotNull { fix -> days[fix.day]?.let { fix to it } }
    if (fixes.isNotEmpty()) {
        ListLabel(stringResource(R.string.review_fixes), Modifier.padding(top = LionSpace.x10), stringResource(R.string.review_you_decide))
        LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x14, vertical = LionSpace.x8)) { fixes.forEach { (fix, routine) -> FixRow(fix, routine) { onAdd(fix) } } }
    }
    val warnings = review.warnings.filter { it !is PlanWarning.Uneven }
    if (warnings.isNotEmpty()) ListLabel(stringResource(R.string.review_careful), Modifier.padding(top = LionSpace.x10), warnings.size.toString())
    warnings.forEach { WarningCard(it) }
    if (review.restsWell && days.count { it != null } > 1) TipCard(UiIcons.Check, LionTheme.colors.PositiveText, stringResource(R.string.review_rest_good), stringResource(R.string.review_rest_good_text), null)
}

@Composable
private fun GoalRing(progress: GoalProgress, modifier: Modifier) {
    val colors = LionTheme.colors
    val share = progress.sets / progress.goal.from.coerceAtLeast(1)
    val color = progress.color()
    Column(modifier.semantics(mergeDescendants = true) { }, horizontalAlignment = Alignment.CenterHorizontally) {
        LionRing(share, size = LionSize.Tile, color = color) { Text(progress.sets.toDouble().localText(1), style = LionType.number, color = colors.TextPrimary) }
        Text(progress.muscle.label, Modifier.padding(top = LionSpace.x6), colors.TextPrimary, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(stringResource(R.string.review_of, progress.goal.from), style = LionType.caption, color = colors.TextSecondary)
    }
}

/** Lo que se empuja y lo que se tira, con el color de cada rutina. */
@Composable
private fun BalanceCard(balance: Balance) {
    LionCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            val bold = LionType.control.copy(fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.balance_push), style = bold, color = LionTheme.colors.TextPrimary)
            Row(Modifier.weight(1f).height(LionSpace.x14), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                listOf(balance.share to RoutineKind.Push, 1f - balance.share to RoutineKind.Pull).forEach { (share, kind) ->
                    if (share > 0f) Box(Modifier.weight(share).fillMaxHeight().clip(LionShapes.Pill).background(kind.color))
                }
            }
            Text(stringResource(R.string.balance_pull), style = bold, color = LionTheme.colors.TextPrimary)
        }
        val sets = stringResource(R.string.review_balance, balance.first.toDouble().localText(1), balance.second.toDouble().localText(1))
        val short = stringResource(if (balance.isFirstShort) R.string.balance_push else R.string.balance_pull).lowercase()
        Text(
            "$sets. " + if (balance.isEven) stringResource(R.string.balance_even) else pluralStringResource(R.plurals.balance_short, balance.missing, balance.missing, short),
            Modifier.fillMaxWidth().padding(top = LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.secondary, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FixRow(fix: PlanFix, routine: RoutineLook, onAdd: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Row).padding(vertical = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
        ExerciseMark(fix.exercise.name, fix.exercise.work, routine.color)
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
            Text(stringResource(R.string.review_fix, fix.exercise.name, routine.name), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            Text(
                stringResource(R.string.review_fix_gain, fix.progress.muscle.label, fix.progress.sets.toDouble().localText(1), fix.after.toDouble().localText(1)),
                style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
        }
        LionButton(stringResource(R.string.review_add), onAdd, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium)
    }
}

@Composable
private fun WarningCard(warning: PlanWarning) {
    when (warning) {
        is PlanWarning.OneDay -> TipCard(
            UiIcons.Warning, LionTheme.colors.WarningText, stringResource(R.string.review_one_day, warning.zone.label),
            stringResource(R.string.review_one_day_text, warning.sets, weekDayName(warning.day).lowercase()), Study.Frequency
        )
        is PlanWarning.NoRest -> TipCard(
            UiIcons.Warning, LionTheme.colors.WarningText, stringResource(R.string.review_no_rest, warning.muscle.label),
            stringResource(R.string.review_no_rest_text, weekDayName(warning.day).lowercase(), weekDayName((warning.day + 1) % 7).lowercase()), null
        )
        is PlanWarning.TooMuch -> TipCard(
            UiIcons.Info, LionTheme.colors.InfoText, stringResource(R.string.review_too_much, warning.progress.muscle.label),
            stringResource(R.string.review_too_much_text, warning.progress.sets.toDouble().localText(1), warning.progress.goal.to), Study.Diminishing
        )
        // Ya lo cuenta la tarjeta del equilibrio
        is PlanWarning.Uneven -> Unit
    }
}
