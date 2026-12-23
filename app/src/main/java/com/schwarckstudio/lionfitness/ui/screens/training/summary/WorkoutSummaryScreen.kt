package com.schwarckstudio.lionfitness.ui.screens.training.summary

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.badgesFrom
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.usecase.previousOf
import com.schwarckstudio.lionfitness.ui.components.challenges.NewBadgeCard
import com.schwarckstudio.lionfitness.ui.components.journal.WorkoutFeeling
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfetti
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.RollingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.workouts.HeavyCard
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportComparison
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportExerciseCard
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportRecords
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportStats
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutsViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionGradients
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText

/** Lo que se acaba de lograr, justo al terminar: primero la cifra, después los récords y el detalle. */
@Composable
fun WorkoutSummaryScreen(workoutId: String, onNavigateHome: () -> Unit, viewModel: WorkoutsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val report = state.reports.find { it.id == workoutId }
    val previous = remember(state.reports, workoutId) { report?.let(state.reports::previousOf) }
    val badges = remember(state.reports, workoutId) { badgesFrom(state.reports, workoutId) }
    val navigator = LocalNavigator.current
    val haptics = rememberLionHaptics()
    var celebrated by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = onNavigateHome)
    LaunchedEffect(report != null) {
        if (report != null && !celebrated) {
            haptics.confirm()
            celebrated = true
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (report == null) return@Box
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 108.dp
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottom), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            item { SummaryHero(report) }
            item { ReportStats(report, Modifier.padding(horizontal = LionSpace.x16)) }
            item { WorkoutFeeling(report.id, Modifier.padding(horizontal = LionSpace.x16)) }
            items(badges, key = { it.kind }) { NewBadgeCard(it, Modifier.padding(horizontal = LionSpace.x16)) { navigator.navigate(Screen.Challenges) } }
            if (report.volumeKg > 0) item { HeavyCard(report.volumeKg, Modifier.padding(horizontal = LionSpace.x16)) }
            if (previous != null && previous.volumeKg + report.volumeKg > 0) item { ReportComparison(report, previous, Modifier.padding(horizontal = LionSpace.x16)) }
            if (report.records.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.report_records), Modifier.padding(start = LionSpace.x16, end = LionSpace.x16, top = LionSpace.x8)) }
                item { ReportRecords(report.records, Modifier.padding(horizontal = LionSpace.x16)) }
            }
            item { SectionTitle(stringResource(R.string.nav_exercises), Modifier.padding(start = LionSpace.x16, end = LionSpace.x16, top = LionSpace.x8)) }
            items(report.exercises, key = { it.exerciseId }) { ReportExerciseCard(it, Modifier.padding(horizontal = LionSpace.x16)) }
            item { MuscleFocusCard(report.muscles.entries.associate { it.key.label to it.value.toFloat() }, Modifier.padding(horizontal = LionSpace.x16), work = report.muscleWork) }
        }
        LionConfetti(Modifier.fillMaxSize())
        BottomAction(Modifier.align(Alignment.BottomCenter)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                LionIconButton(
                    UiIcons.Share, stringResource(R.string.common_share), { navigator.navigate(Screen.Share(ShareTopic.Workout, workoutId)) }
                )
                LionButton(stringResource(R.string.summary_done), onNavigateHome, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryHero(report: WorkoutReport) {
    val shape = LionTheme.tokens.sheet.radius.dp.let { RoundedCornerShape(bottomStart = it, bottomEnd = it) }
    Box(
        Modifier.fillMaxWidth().clip(shape).background(LionGradients.Ember.diagonal)
    ) {
        Icon(
            UiIcons.Barbell, null, tint = LionTheme.colors.OnDark.copy(alpha = 0.12f),
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 46.dp, y = 28.dp).size(230.dp).rotate(-18f)
        )
        Column(Modifier.fillMaxWidth().statusBarsPadding().padding(start = LionSpace.x20, end = LionSpace.x20, top = LionSpace.x40, bottom = LionSpace.x28)) {
            Text(
                stringResource(R.string.summary_title), style = LionType.display, color = LionTheme.colors.OnDark,
                modifier = Modifier.semantics { heading() }
            )
            Text(report.name, style = LionType.title, color = LionTheme.colors.OnDark.copy(alpha = 0.86f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            // Un entreno con el peso del cuerpo no mueve kilos: ahí cuentan las series
            val lifted = report.volumeKg > 0
            val total = if (lifted) report.volumeKg else report.workingSets.toDouble()
            Row(Modifier.padding(top = LionSpace.x28), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                RollingFigure(total.localText(0), LionType.celebration, color = LionTheme.colors.OnDark, enterKey = report.id)
                Text(
                    if (lifted) stringResource(R.string.summary_lifted) else stringResource(R.string.summary_sets_done),
                    style = LionType.title, color = LionTheme.colors.OnDark.copy(alpha = 0.86f), modifier = Modifier.padding(bottom = LionSpace.x12)
                )
            }
            if (report.records.isNotEmpty()) {
                val count = report.records.size
                LionTag(
                    pluralStringResource(R.plurals.summary_new_records, count, count), Modifier.padding(top = LionSpace.x10),
                    color = LionTheme.colors.OnDark, icon = UiIcons.Trophy, background = LionTheme.colors.OnDark.copy(alpha = 0.2f)
                )
            }
        }
    }
}
