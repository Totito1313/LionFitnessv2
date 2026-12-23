package com.schwarckstudio.lionfitness.ui.screens.muscles

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.GoalState
import com.schwarckstudio.lionfitness.domain.logic.SetGoal
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.adviceFor
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionGoalBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRangeSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.muscles.goalText
import com.schwarckstudio.lionfitness.ui.components.muscles.setsText
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText

/** Las series de la semana frente a la meta de cada músculo. Al abrir uno, con qué ejercicios llegar. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GoalsCard(state: MusclesUiState, onGoal: (Muscle, SetGoal?) -> Unit, onOpenExercise: (String) -> Unit, onRoutine: ((Muscle) -> Unit)?) {
    val groups = GoalState.entries.map { goal -> state.progress.filter { it.state == goal } }
    // Sin tocar nada, lo primero que tenga algo: lo que falta
    var picked by rememberSaveable { mutableStateOf<Int?>(null) }
    val tab = picked ?: groups.indexOfFirst { it.isNotEmpty() }.coerceAtLeast(0)
    // Y abierto lo que va más atrás, para que se vea con qué llegar
    var opened by rememberSaveable { mutableStateOf<Muscle?>(null) }
    var touched by rememberSaveable { mutableStateOf(false) }
    val open = if (touched) opened else groups[GoalState.Short.ordinal].firstOrNull()?.muscle.takeIf { state.today != null }
    var editing by rememberSaveable { mutableStateOf<Muscle?>(null) }
    editing?.let { muscle -> GoalSheet(muscle, state.goals.getValue(muscle), { onGoal(muscle, it); editing = null }) { editing = null } }

    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Text(stringResource(R.string.muscles_goals_note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        LionTabs(
            listOf(R.string.muscles_tab_short, R.string.muscles_tab_within, R.string.muscles_tab_over).mapIndexed { index, text -> stringResource(text, groups[index].size) },
            tab, { picked = it }
        )
        Column {
            if (groups[tab].isEmpty()) Text(
                stringResource(listOf(R.string.muscles_none_short, R.string.muscles_none_within, R.string.muscles_none_over)[tab]), Modifier.padding(vertical = LionSpace.x12),
                style = LionType.body, color = LionTheme.colors.TextSecondary
            )
            groups[tab].forEachIndexed { index, progress ->
                if (index > 0) Hairline()
                val isOpen = open == progress.muscle
                GoalRow(progress, isOpen) {
                    touched = true
                    opened = progress.muscle.takeIf { !isOpen }
                }
                val motion = LionTheme.tokens.motion
                AnimatedVisibility(
                    isOpen, enter = expandVertically(spring(motion.slideDamping, motion.slideStiffness)) + fadeIn(),
                    exit = shrinkVertically(spring(motion.slideDamping, motion.slideStiffness)) + fadeOut()
                ) { Advice(progress, state, { editing = progress.muscle }, onOpenExercise, onRoutine?.let { make -> { make(progress.muscle) } }) }
            }
        }
        val without = state.goals.filterValues { !it.isFollowed }.keys
        if (without.isNotEmpty()) {
            Hairline()
            Eyebrow(stringResource(R.string.muscles_without_goal))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                without.forEach { muscle -> LionChip(muscle.label, selected = false, onClick = { editing = muscle }, icon = UiIcons.Plus) }
            }
        }
    }
}

@Composable
private fun GoalRow(progress: GoalProgress, isOpen: Boolean, onClick: () -> Unit) {
    val motion = LionTheme.tokens.motion
    val turn by animateFloatAsState(if (isOpen) 180f else 0f, spring(motion.slideDamping, motion.slideStiffness), label = "goalRow")
    val opened = stringResource(if (isOpen) R.string.kit_open else R.string.kit_closed)
    Column(
        Modifier.fillMaxWidth().pressable(onClick, scaleDown = motion.pressWide).padding(vertical = LionSpace.x10).semantics(mergeDescendants = true) { stateDescription = opened },
        verticalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(progress.muscle.label, Modifier.weight(1f), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
            Text(
                progress.sets.toDouble().localText(1), style = LionType.number,
                color = if (progress.state == GoalState.Over) LionTheme.colors.WarningText else LionTheme.colors.TextPrimary
            )
            Text(goalText(progress.goal), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            Icon(UiIcons.ChevronDown, null, Modifier.size(LionIcon.Small).graphicsLayer { rotationZ = turn }, tint = LionTheme.colors.TextTertiary)
        }
        LionGoalBar(progress.sets, progress.goal.from.toFloat(), progress.goal.to.toFloat())
    }
}

/** Cuánto falta y con qué llegar. De una semana que ya pasó no se propone nada: ya no se puede cambiar. */
@Composable
private fun Advice(progress: GoalProgress, state: MusclesUiState, onEdit: () -> Unit, onOpenExercise: (String) -> Unit, onRoutine: (() -> Unit)?) {
    val isNow = state.today != null
    val advice = remember(progress, state.sets, state.options) { adviceFor(progress.muscle, state.sets, state.options) }
    LionCell(Modifier.fillMaxWidth().padding(bottom = LionSpace.x12)) {
        Text(
            when (progress.state) {
                GoalState.Short -> stringResource(if (isNow) R.string.muscles_away_short else R.string.muscles_away_short_past, setsText(progress.away), progress.goal.from)
                GoalState.Within -> stringResource(if (isNow) R.string.muscles_away_within else R.string.muscles_away_within_past)
                GoalState.Over -> stringResource(if (isNow) R.string.muscles_away_over else R.string.muscles_away_over_past, setsText(progress.away), progress.goal.to)
            }, style = LionType.body, color = LionTheme.colors.TextPrimary
        )
        if (isNow && progress.state == GoalState.Short) {
            advice.forgotten?.let {
                Text(stringResource(R.string.muscles_forgotten, it.label), Modifier.padding(top = LionSpace.x4), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
            if (advice.exercises.isNotEmpty()) Eyebrow(stringResource(R.string.muscles_try), Modifier.padding(top = LionSpace.x14, bottom = LionSpace.x2))
            advice.exercises.forEach { option ->
                LionRow(
                    option.name.replaceFirstChar { it.uppercase() },
                    subtitle = if (option.timesDone > 0) pluralStringResource(R.plurals.muscles_times_done, option.timesDone, option.timesDone) else stringResource(R.string.muscles_never_done),
                    onClick = { onOpenExercise(option.id) }
                )
            }
        }
        if (isNow && progress.state == GoalState.Short && onRoutine != null) LionButton(
            stringResource(R.string.tip_make_routine), onRoutine, Modifier.padding(top = LionSpace.x10), size = LionButtonSize.Small, icon = UiIcons.Sparkle
        )
        LionButton(
            stringResource(R.string.muscles_change_goal), onEdit, Modifier.padding(top = LionSpace.x10), style = LionButtonStyle.Secondary, size = LionButtonSize.Small, icon = UiIcons.Target
        )
    }
}

@Composable
private fun GoalSheet(muscle: Muscle, goal: SetGoal, onGoal: (SetGoal?) -> Unit, onDismiss: () -> Unit) {
    val suggested = SetGoals.suggested(muscle)
    var range by remember(muscle) { mutableStateOf((goal.takeIf { it.isFollowed } ?: suggested).let { it.from..it.to }) }
    val chosen = SetGoal(range.first, range.last)
    LionSheet(onDismiss, title = stringResource(R.string.muscles_goal_of, muscle.label), subtitle = stringResource(R.string.muscles_goal_note)) {
        Text(
            stringResource(R.string.muscles_goal_weekly, goalText(chosen)), Modifier.padding(top = LionSpace.x8), style = LionType.section, color = LionTheme.colors.TextPrimary
        )
        LionRangeSlider(
            range, { range = it }, 0..SetGoals.MOST, stringResource(R.string.muscles_goals_title), Modifier.padding(vertical = LionSpace.x12), valueText = { setsText(it.toFloat()) }
        )
        LionButton(stringResource(R.string.common_save), { onGoal(chosen) }, Modifier.fillMaxWidth(), enabled = chosen.isFollowed)
        if (goal != suggested) LionButton(
            stringResource(R.string.muscles_goal_suggested, goalText(suggested)), { onGoal(null) }, Modifier.fillMaxWidth().padding(top = LionSpace.x8), style = LionButtonStyle.Secondary
        )
        if (goal.isFollowed) LionButton(
            stringResource(R.string.muscles_goal_none), { onGoal(SetGoal(0, 0)) }, Modifier.fillMaxWidth().padding(top = LionSpace.x8), style = LionButtonStyle.Danger
        )
    }
}
