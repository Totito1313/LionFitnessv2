package com.schwarckstudio.lionfitness.ui.screens.coach

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.TipPeriod
import com.schwarckstudio.lionfitness.ui.components.coach.AdviceCard
import com.schwarckstudio.lionfitness.ui.components.coach.CoachViewModel
import com.schwarckstudio.lionfitness.ui.components.coach.RecommendRow
import com.schwarckstudio.lionfitness.ui.components.coach.RestGuideSheet
import com.schwarckstudio.lionfitness.ui.components.coach.TipOf
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Todo lo que la app aconseja ahora: lo de descansar, lo de esta semana y lo de este mes. */
@Composable
fun CoachScreen(viewModel: CoachViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var hasGuide by rememberSaveable { mutableStateOf(false) }
    if (hasGuide) RestGuideSheet { hasGuide = false }
    ConfigureTopBar(stringResource(R.string.coach_title), onBackClick = { navigator.back() })
    if (state.isLoading) return
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        if (state.makesRoutines) RecommendRow { navigator.navigate(Screen.Recommend()) }
        state.rests.forEach { AdviceCard(it, onPainGone = viewModel::painIsGone) }
        TipPeriod.entries.forEach { period ->
            val tips = state.tips.filter { it.kind.period == period }
            if (tips.isNotEmpty()) SectionTitle(stringResource(if (period == TipPeriod.Week) R.string.coach_week else R.string.coach_month), Modifier.padding(top = LionSpace.x8))
            tips.forEach { TipOf(it, state.makesRoutines) }
        }
        if (state.rests.isEmpty() && state.tips.isEmpty()) Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = LionSpace.x28)) {
            LionEmpty(UiIcons.Sparkle, stringResource(R.string.coach_empty_title), stringResource(R.string.coach_empty_message))
        }
        LionRowGroup(null) {
            if (BuildConfig.AI_TRAINER) {
                LionRow(stringResource(R.string.trainer_title), icon = UiIcons.Sparkle, subtitle = stringResource(R.string.trainer_note), onClick = { navigator.navigate(Screen.Trainer) })
                RowDivider()
            }
            LionRow(stringResource(R.string.guide_title), icon = UiIcons.Heart, subtitle = stringResource(R.string.guide_row_note), onClick = { hasGuide = true })
        }
    }
}
