package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Gap
import com.schwarckstudio.lionfitness.domain.model.Suggestion
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText

class SuggestionActions(val onStart: () -> Unit, val onSave: () -> Unit, val onAnother: () -> Unit, val onOpen: () -> Unit)

private const val MostGaps = 3

/** «Te conviene»: qué falta, con qué se llena y empezarla. El aro la separa de las que la persona armó. */
@Composable
fun SuggestionCard(suggestion: Suggestion, open: Boolean, onToggle: () -> Unit, actions: SuggestionActions, modifier: Modifier = Modifier) {
    val routine = suggestion.look
    val first = suggestion.gaps.firstOrNull()
    val missing = first?.let { stringResource(R.string.suggest_missing, it.need.muscle.label, it.need.done.toDouble().localText(1), it.need.goal.from) }
    val minutes = "${routine.minutes} min"
    LionPill(
        open, onToggle, modifier.border(2.dp, LionTheme.colors.Primary, LionShapes.RowPill),
        cover = { RoutineStrip(routine, missing, tag = "$minutes, ${stringResource(R.string.suggest_for_you)}") },
        header = { PillHeader(routine.name, missing, minutes, stringResource(R.string.suggest_for_you), LionTheme.colors.AccentText) { RoutineMedal(routine) } }
    ) {
        Column(Modifier.padding(horizontal = LionSpace.x10, vertical = LionSpace.x4)) { suggestion.gaps.take(MostGaps).forEach { GapLine(it) } }
        ExerciseLines(routine)
        Spacer(Modifier.height(LionSpace.x12))
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(LionSpace.x8), Alignment.CenterVertically) {
            LionSplitButton(stringResource(R.string.plans_start), actions.onStart, stringResource(R.string.program_more), Modifier.weight(1f), UiIcons.Play, fill = true, tone = routine.color) { close ->
                LionDropdownMenuItem(stringResource(R.string.ready_save), { close(); actions.onSave() }, icon = UiIcons.Plus)
            }
            LionIconButton(UiIcons.Repeat, stringResource(R.string.recommend_another), actions.onAnother)
            LionIconButton(UiIcons.ChevronRight, stringResource(R.string.suggest_see), actions.onOpen)
        }
    }
}

/** «Abdomen: de 3 a 6 series», y si con eso se llega a la meta. */
@Composable
private fun GapLine(gap: Gap) {
    val colors = LionTheme.colors
    Row(Modifier.heightIn(min = LionSpace.x28), Arrangement.spacedBy(LionSpace.x8), Alignment.CenterVertically) {
        Icon(if (gap.reachesGoal) UiIcons.Check else UiIcons.Trend, null, tint = if (gap.reachesGoal) colors.PositiveText else colors.AccentText, modifier = Modifier.size(LionIcon.Medium))
        Text(
            stringResource(R.string.suggest_gap, gap.need.muscle.label, gap.need.done.toDouble().localText(1), gap.after.toDouble().localText(1)), Modifier.weight(1f), colors.TextPrimary,
            style = LionType.control.copy(fontWeight = FontWeight.SemiBold)
        )
        Text(stringResource(R.string.suggest_goal, gap.need.goal.from), style = LionType.secondary, color = colors.TextSecondary)
    }
}
