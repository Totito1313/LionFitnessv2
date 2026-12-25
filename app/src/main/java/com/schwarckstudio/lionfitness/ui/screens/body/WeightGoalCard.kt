package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.logic.PaceState
import com.schwarckstudio.lionfitness.domain.logic.WeightPlan
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionGoalBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalDate
import kotlin.math.abs

/** Menos que esto por semana es estar quieto. */
private const val StillPace = 0.05

/** Cuánto falta para el peso que se busca, a qué ritmo se va y cuándo se llegaría. Sin [plan], cómo ponerse una meta. */
@Composable
internal fun WeightGoalCard(plan: WeightPlan?, onEdit: () -> Unit) {
    val colors = LionTheme.colors
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                Text(if (plan == null) stringResource(R.string.goal_none_title) else plan.leftText(), style = LionType.title, color = colors.TextPrimary)
                val note = if (plan == null) stringResource(R.string.goal_none_message) else plan.arrivalText()
                if (note != null) Text(note, style = LionType.secondary, color = colors.TextSecondary)
            }
            if (plan != null) LionIconButton(UiIcons.Edit, stringResource(R.string.goal_change), onEdit, size = LionSize.Large, background = colors.Cell)
        }
        if (plan == null) {
            LionButton(stringResource(R.string.goal_set), onEdit, style = LionButtonStyle.Secondary, size = LionButtonSize.Small, icon = UiIcons.Target)
            return@LionCard
        }
        val speed = plan.speed
        if (speed != null && plan.state != PaceState.Reached) Pace(plan, speed)
    }
}

/** El ritmo frente al que se suele recomendar. */
@Composable
private fun Pace(plan: WeightPlan, speed: Double) {
    val colors = LionTheme.colors
    val from = plan.advised.start
    val to = plan.advised.endInclusive
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Text(plan.paceText(), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = plan.paceColor())
        LionGoalBar(speed.coerceAtLeast(0.0).toFloat(), from.toFloat(), to.toFloat())
        Row(Modifier.fillMaxWidth()) {
            Mark(stringResource(R.string.goal_slow), TextAlign.Start, Modifier.weight(1f))
            Mark(stringResource(R.string.goal_zone, from.localWeight(1), to.weighed(1)), TextAlign.Center, Modifier.weight(2f))
            Mark(stringResource(R.string.goal_fast), TextAlign.End, Modifier.weight(1f))
        }
        if (plan.state == PaceState.Fast) Text(
            stringResource(if (plan.left < 0) R.string.goal_fast_down else R.string.goal_fast_up), style = LionType.secondary, color = colors.TextSecondary
        )
    }
}

@Composable
private fun Mark(text: String, align: TextAlign, modifier: Modifier) =
    Text(text, modifier, style = LionType.caption, color = LionTheme.colors.TextSecondary, textAlign = align, maxLines = 1)

@Composable
private fun WeightPlan.leftText(): String =
    if (state == PaceState.Reached) stringResource(R.string.goal_reached, goal.weighed(1)) else stringResource(R.string.goal_left, abs(left).weighed(1), goal.localWeight(1))

/** Cuándo se llegaría siguiendo igual o qué falta para saberlo. */
@Composable
private fun WeightPlan.arrivalText(): String? = when {
    state == PaceState.Unknown -> stringResource(R.string.goal_unknown)
    arrival != null -> stringResource(R.string.goal_arrival, arrival.text(if (arrival.year == LocalDate.now().year) "dMMMM" else "dMMMMy", appLocale))
    else -> null
}

@Composable
private fun WeightPlan.paceText(): String {
    val pace = pace ?: 0.0
    if (abs(pace) < StillPace) return stringResource(R.string.goal_still)
    val verdict = stringResource(
        when (state) {
            PaceState.Good -> R.string.goal_verdict_good
            PaceState.Fast -> R.string.goal_verdict_fast
            PaceState.Away -> R.string.goal_verdict_away
            else -> R.string.goal_verdict_slow
        }
    )
    return stringResource(if (pace < 0) R.string.goal_pace_down else R.string.goal_pace_up, abs(pace).weighed(1), verdict)
}

@Composable
private fun WeightPlan.paceColor(): Color = when (state) {
    PaceState.Good -> LionTheme.colors.PositiveText
    PaceState.Fast, PaceState.Away -> LionTheme.colors.WarningText
    else -> LionTheme.colors.TextPrimary
}

/** El peso al que se quiere llegar. Null al guardar es quitar la meta. */
@Composable
internal fun WeightGoalSheet(goal: Double?, current: Double?, height: Double?, onSave: (Double?) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val value = BodyMetric.WEIGHT.parse(text)
    val isLow = bmi(value, height)?.let { it < LEAST_BMI } == true
    LionSheet(onDismiss, title = stringResource(R.string.block_weight_goal), subtitle = stringResource(R.string.goal_sheet_note)) {
        MetricField(BodyMetric.WEIGHT, text, { text = it }, goal ?: current, Modifier.fillMaxWidth())
        if (isLow) Text(
            stringResource(R.string.goal_too_low), Modifier.padding(top = LionSpace.x8), style = LionType.secondary, color = LionTheme.colors.WarningText
        )
        LionButton(stringResource(R.string.common_save), { onSave(value) }, Modifier.fillMaxWidth().padding(top = LionSpace.x16), enabled = value != null)
        if (goal != null) LionButton(
            stringResource(R.string.goal_remove), { onSave(null) }, Modifier.fillMaxWidth().padding(top = LionSpace.x8), style = LionButtonStyle.Danger
        )
    }
}
