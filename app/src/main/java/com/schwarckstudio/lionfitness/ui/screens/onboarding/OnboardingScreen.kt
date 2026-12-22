package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionSegments
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.screens.profile.ProfileFields
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

private const val STEPS = 2

/** Dos preguntas cortas la primera vez. Todo se puede dejar para después. */
@Composable
fun OnboardingScreen(onFinished: () -> Unit, viewModel: OnboardingViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var step by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(step > 0) { step-- }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(horizontal = LionSpace.x20, vertical = LionSpace.x12)) {
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            if (step > 0) LionIconButton(UiIcons.Back, stringResource(R.string.common_back), { step-- })
            LionSegments(List(STEPS) { if (it <= step) 1f else 0f }, Modifier.weight(1f), color = LionTheme.colors.TextPrimary)
            LionButton(stringResource(R.string.onboarding_skip), { viewModel.edit { OnboardingUiState() }; viewModel.save(onFinished) }, style = LionButtonStyle.Ghost, size = LionButtonSize.Small)
        }
        AnimatedContent(
            step, Modifier.weight(1f),
            transitionSpec = {
                val side = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it / 4 * side } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 * side } + fadeOut())
            },
            label = "step"
        ) { shown ->
            Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(vertical = LionSpace.x24)) {
                Text(
                    stringResource(if (shown == 0) R.string.onboarding_goal_title else R.string.onboarding_about_title),
                    style = LionType.headline, color = LionTheme.colors.TextPrimary
                )
                Spacer(Modifier.height(LionSpace.x6))
                Text(
                    stringResource(if (shown == 0) R.string.onboarding_goal_subtitle else R.string.onboarding_about_subtitle),
                    style = LionType.body, color = LionTheme.colors.TextSecondary
                )
                Spacer(Modifier.height(LionSpace.x24))
                if (shown == 0) Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    Goal.entries.forEach { GoalCard(it, it == state.goal) { viewModel.edit { copy(goal = it) } } }
                } else ProfileFields(state, viewModel::edit)
            }
        }
        LionButton(
            stringResource(if (step == STEPS - 1) R.string.common_finish else R.string.common_continue),
            { if (step < STEPS - 1) step++ else viewModel.save(onFinished) },
            Modifier.fillMaxWidth(), enabled = if (step == 0) state.goal != null else state.isValid, loading = state.isSaving
        )
    }
}

@Composable
private fun GoalCard(goal: Goal, isSelected: Boolean, onClick: () -> Unit) {
    val content = if (isSelected) LionTheme.colors.OnPrimary else LionTheme.colors.TextPrimary
    LionCard(
        Modifier.fillMaxWidth().semantics { selected = isSelected; role = Role.RadioButton },
        color = if (isSelected) LionTheme.colors.Primary else LionTheme.colors.CardBackground, onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            IconCircle(
                when (goal) { Goal.GAIN_MUSCLE -> UiIcons.Barbell; Goal.LOSE_WEIGHT -> UiIcons.Flame; Goal.KEEP_FIT -> UiIcons.Heart },
                color = content, size = LionSize.Thumb
            )
            Column(Modifier.weight(1f)) {
                Text(stringResource(goal.label), style = LionType.section, color = content)
                Text(stringResource(goal.description), style = LionType.secondary, color = if (isSelected) content.copy(alpha = 0.72f) else LionTheme.colors.TextSecondary)
            }
        }
    }
}
