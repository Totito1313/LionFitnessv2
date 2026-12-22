package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.FirstStep
import com.schwarckstudio.lionfitness.domain.logic.FirstSteps
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

private class StepLook(val icon: ImageVector, @param:StringRes val title: Int, @param:StringRes val note: Int)

private val FirstStep.look: StepLook
    get() = when (this) {
        FirstStep.Routine -> StepLook(UiIcons.Layers, R.string.home_step_routine, R.string.home_step_routine_note)
        FirstStep.Workout -> StepLook(UiIcons.Barbell, R.string.home_step_workout, R.string.home_step_workout_note)
        FirstStep.Week -> StepLook(UiIcons.Calendar, R.string.home_step_week, R.string.home_step_week_note)
        FirstStep.Weight -> StepLook(UiIcons.Scale, R.string.home_step_weight, R.string.home_step_weight_note)
    }

/** La lista de quien empieza: qué falta para que la app le sirva a diario. El siguiente paso va con el color de la app. */
@Composable
internal fun FirstStepsCard(steps: FirstSteps, onStep: (FirstStep) -> Unit, onHide: () -> Unit) {
    val total = FirstStep.entries.size
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(start = LionSpace.x16, end = LionSpace.x16, top = LionSpace.x16, bottom = LionSpace.x8)) {
        Row(Modifier.padding(bottom = LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            LionRing(steps.done.size / total.toFloat(), color = LionTheme.colors.Primary) {
                Icon(Block.HomeStart.icon, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Row))
            }
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x14)) {
                Text(
                    stringResource(Block.HomeStart.title), Modifier.semantics { heading() }, style = LionType.section, color = LionTheme.colors.TextPrimary
                )
                Text(
                    stringResource(R.string.home_steps_done, steps.done.size, total), style = LionType.secondary, color = LionTheme.colors.TextSecondary
                )
            }
            LionIconButton(UiIcons.Close, stringResource(R.string.home_steps_hide), onHide, tint = LionTheme.colors.TextTertiary)
        }
        FirstStep.entries.forEach { step ->
            val look = step.look
            val isDone = step in steps.done
            LionRow(
                stringResource(look.title), subtitle = stringResource(if (isDone) R.string.home_step_done else look.note),
                color = if (isDone) LionTheme.colors.TextSecondary else LionTheme.colors.TextPrimary,
                onClick = if (isDone) null else ({ onStep(step) }),
                leading = {
                    when {
                        isDone -> IconCircle(UiIcons.Check, color = LionTheme.colors.PositiveText)
                        step == steps.next -> IconCircle(look.icon, color = LionTheme.colors.OnPrimary, background = LionTheme.colors.Primary)
                        else -> IconCircle(look.icon)
                    }
                }
            )
        }
        if (FirstStep.Workout !in steps.done) {
            Hairline(Modifier.padding(top = LionSpace.x6))
            Text(
                stringResource(R.string.home_steps_promise), Modifier.padding(vertical = LionSpace.x12), style = LionType.secondary,
                color = LionTheme.colors.TextSecondary
            )
        }
    }
}
