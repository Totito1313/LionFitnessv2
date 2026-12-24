package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.FirstStep
import com.schwarckstudio.lionfitness.domain.logic.FirstSteps
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.OpenArrow
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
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

/** De qué color va cada paso: los mismos de las rutinas, para que se distingan de un vistazo. */
private val FirstStep.color: Color
    @Composable get() = when (this) {
        FirstStep.Routine -> RoutineKind.Push.color
        FirstStep.Workout -> RoutineKind.Legs.color
        FirstStep.Week -> RoutineKind.Pull.color
        FirstStep.Weight -> RoutineKind.Core.color
    }

/**
 * Lo que falta para que la app sirva a diario, en una píldora: cerrada dice cuántos van y cuál sigue; abierta, los cuatro. Quien no ha
 * hecho ninguno la encuentra abierta.
 */
@Composable
internal fun FirstStepsCard(steps: FirstSteps, onStep: (FirstStep) -> Unit, onHide: () -> Unit) {
    val total = FirstStep.entries.size
    val done = steps.done.size
    var open by rememberSaveable { mutableStateOf(done == 0) }
    LionPill(
        open, { open = !open },
        header = {
            LionRing(done / total.toFloat(), color = LionTheme.colors.Primary) { Text("$done/$total", style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary) }
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                PillTitle(stringResource(Block.HomeStart.title), Modifier.semantics { heading() })
                steps.next?.let { Text(stringResource(R.string.home_steps_next, stringResource(it.look.title).replaceFirstChar { letter -> letter.lowercase() }), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
            OpenArrow(open)
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            FirstStep.entries.forEach { step ->
                val look = step.look
                val isDone = step in steps.done
                Row(
                    Modifier.fillMaxWidth().then(if (isDone) Modifier else Modifier.pressable({ onStep(step) }, scaleDown = LionTheme.tokens.motion.pressWide)).clip(LionShapes.RowPill).background(LionTheme.colors.Cell).padding(LionSpace.x8)
                        .semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically
                ) {
                    IconCircle(if (isDone) UiIcons.Check else look.icon, color = LionTheme.colors.OnDark, size = LionSize.Large, background = if (isDone) LionTheme.colors.SuccessFill else step.color)
                    Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                        Text(stringResource(look.title), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = if (isDone) LionTheme.colors.TextSecondary else LionTheme.colors.TextPrimary)
                        Text(stringResource(if (isDone) R.string.home_step_done else look.note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                    }
                    if (!isDone) Icon(UiIcons.ChevronRight, null, Modifier.padding(end = LionSpace.x6).size(LionIcon.Small), LionTheme.colors.TextTertiary)
                }
            }
            LionButton(stringResource(R.string.home_steps_hide), onHide, Modifier.align(Alignment.CenterHorizontally), LionButtonStyle.Ghost, LionButtonSize.Small)
        }
    }
}
