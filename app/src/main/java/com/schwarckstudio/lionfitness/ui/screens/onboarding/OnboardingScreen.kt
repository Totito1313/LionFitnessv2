package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.blocks.LoadingBarbell
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Los discos de cada lado: uno por pregunta, del más pesado al más ligero. */
internal val StartPlates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

/** A dónde se va al acabar. [onLeave], si se llegó desde la app y se puede volver sin contestar. */
class OnboardingExits(val onLeave: (() -> Unit)?, val onHome: () -> Unit, val onTrain: (routineId: String) -> Unit, val onEditWeek: (weekId: String) -> Unit, val onCreate: () -> Unit)

/**
 * La primera vez: unas preguntas y el plan que sale de ellas. Cada una pone un par de discos en la barra, y al acabar está cargada. Todas se pueden
 * saltar y todas cambian algo.
 */
@Composable
fun OnboardingScreen(exits: OnboardingExits, viewModel: OnboardingViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var step by rememberSaveable { mutableStateOf(StartStep.Goal) }
    val haptics = rememberLionHaptics()
    fun go(to: StartStep) {
        if (to > step && to <= StartStep.Plan) haptics.confirm()
        step = to
    }
    fun next() = go(StartStep.entries[step.ordinal + 1])
    // Con el plan ya guardado no se vuelve atrás: se guardaría dos veces
    BackHandler(step > StartStep.Goal && step <= StartStep.Plan) { go(StartStep.entries[step.ordinal - 1]) }
    LaunchedEffect(step) { if (step == StartStep.Plan) viewModel.makePlan() }

    if (step == StartStep.Ready) return ReadyStep(state, exits)
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        if (step <= StartStep.Plan) StartHeader(
            step.ordinal, onBack = if (step == StartStep.Goal) exits.onLeave else { { go(StartStep.entries[step.ordinal - 1]) } },
            onSkip = if (step >= StartStep.Care) null else { { viewModel.edit { skipped(step) }; next() } }
        )
        AnimatedContent(
            step, Modifier.weight(1f),
            transitionSpec = {
                val side = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it / 4 * side } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 * side } + fadeOut())
            },
            label = "step"
        ) { shown ->
            Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(horizontal = LionSpace.x16).padding(top = LionSpace.x8, bottom = LionSpace.x16)) {
                when (shown) {
                    StartStep.Goal -> GoalStep(state.answers.goal) { viewModel.answer { copy(goal = it) } }
                    StartStep.You -> YouStep(state, viewModel::setUnits, viewModel::edit)
                    StartStep.Level -> LevelStep(state.answers.experience) { viewModel.answer { copy(experience = it) } }
                    StartStep.Gear -> GearStep(state, viewModel::train) { viewModel.answer { copy(gear = if (it in gear) gear - it else gear + it) } }
                    StartStep.Days -> DaysStep(state.answers, { viewModel.answer { copy(days = if (it in days) days - it else days + it) } }) { viewModel.answer { copy(minutes = it) } }
                    StartStep.Care -> CareStep(state, viewModel::touch) { care, level -> viewModel.answer { copy(care = this.care.map { if (it == care) it.copy(level = level) else it }) } }
                    StartStep.Plan -> PlanStep(state.plan)
                    StartStep.Notices -> NoticesStep(state.plan)
                    StartStep.Watch -> WatchStep()
                    StartStep.Ready -> Unit
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = LionSpace.x16).padding(bottom = LionSpace.x12), horizontalAlignment = Alignment.CenterHorizontally) {
            when (step) {
                StartStep.Plan -> PlanButtons(
                    state, onUse = { viewModel.save(withPlan = true) { next() } }, onEdit = { viewModel.save(withPlan = true) { it?.let { saved -> exits.onEditWeek(saved.weekId) } } }, onAlone = { viewModel.save(withPlan = false) { next() } }
                )
                StartStep.Notices -> NoticesButtons(hasPlan = state.saved != null, viewModel::setReminder, ::next)
                StartStep.Watch -> WatchButtons(::next)
                else -> {
                    val ready = when (step) {
                        StartStep.Goal -> state.answers.goal != null
                        StartStep.Level -> state.answers.experience != null
                        StartStep.Gear -> state.answers.gear.isNotEmpty()
                        StartStep.Days -> state.answers.days.isNotEmpty()
                        else -> true
                    }
                    LionButton(stringResource(R.string.start_next), ::next, Modifier.fillMaxWidth(), enabled = ready, haptic = null)
                }
            }
        }
    }
}

/** Lo que se salta se queda sin contestar. */
private fun OnboardingUiState.skipped(step: StartStep): OnboardingUiState = when (step) {
    StartStep.Goal -> copy(answers = answers.copy(goal = null))
    StartStep.You -> copy(gender = null, height = null, weight = null, age = null)
    StartStep.Level -> copy(answers = answers.copy(experience = null))
    else -> OnboardingUiState().let { copy(place = it.place, answers = if (step == StartStep.Gear) answers.copy(gear = it.answers.gear) else answers.copy(days = it.answers.days, minutes = it.answers.minutes)) }
}

@Composable
private fun StartHeader(done: Int, onBack: (() -> Unit)?, onSkip: (() -> Unit)?) {
    val said = stringResource(R.string.start_progress, done + 1, StartPlates.size)
    Row(Modifier.fillMaxWidth().height(HeaderHeight).padding(horizontal = LionSpace.x12), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Box(Modifier.weight(0.24f)) { if (onBack != null) LionIconButton(UiIcons.Back, stringResource(R.string.common_back), onBack) }
        Box(Modifier.weight(0.52f).semantics { stateDescription = said }, contentAlignment = Alignment.Center) { LoadingBarbell(StartPlates, done, Modifier.fillMaxWidth().height(BarHeight)) }
        Box(Modifier.weight(0.24f), contentAlignment = Alignment.CenterEnd) {
            if (onSkip != null) LionButton(stringResource(R.string.onboarding_skip), onSkip, style = LionButtonStyle.Ghost, size = LionButtonSize.Small)
        }
    }
}

private val HeaderHeight = 60.dp
private val BarHeight = 44.dp

/** La pregunta y, debajo, lo que haga falta aclarar. */
@Composable
internal fun ColumnScope.StartTitle(title: String, note: String? = null, centered: Boolean = false) {
    val align = if (centered) TextAlign.Center else TextAlign.Start
    Text(title, Modifier.fillMaxWidth().padding(horizontal = LionSpace.x8).semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.headline, textAlign = align)
    if (note != null) Text(note, Modifier.fillMaxWidth().padding(horizontal = LionSpace.x8).padding(top = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.body, textAlign = align)
    Spacer(Modifier.height(LionSpace.x18))
}
