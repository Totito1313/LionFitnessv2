package com.schwarckstudio.lionfitness.ui.screens.training.summary

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.usecase.previousOf
import com.schwarckstudio.lionfitness.ui.components.ConfettiEffect
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportComparison
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportExerciseCard
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportRecords
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportStats
import com.schwarckstudio.lionfitness.ui.components.workouts.shareWorkout
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutsViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText

/** Lo que se acaba de lograr, justo al terminar: primero la cifra, después los récords y el detalle. */
@Composable
fun WorkoutSummaryScreen(workoutId: String, onNavigateHome: () -> Unit, viewModel: WorkoutsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val report = state.reports.find { it.id == workoutId }
    val previous = remember(state.reports, workoutId) { report?.let(state.reports::previousOf) }
    val context = LocalContext.current
    val locale = appLocale
    val haptics = rememberLionHaptics()
    var celebrated by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = onNavigateHome)
    LaunchedEffect(report != null) {
        if (report != null && !celebrated) {
            haptics.confirm()
            celebrated = true
        }
    }

    Box(Modifier.fillMaxSize().background(LionTheme.colors.Background)) {
        if (report == null) return@Box
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 108.dp
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottom), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { SummaryHero(report) }
            item { ReportStats(report, Modifier.padding(horizontal = 16.dp)) }
            if (previous != null && previous.volumeKg + report.volumeKg > 0) item { ReportComparison(report, previous, Modifier.padding(horizontal = 16.dp)) }
            if (report.records.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.report_records), Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)) }
                item { ReportRecords(report.records, Modifier.padding(horizontal = 16.dp)) }
            }
            item { SectionTitle(stringResource(R.string.nav_exercises), Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)) }
            items(report.exercises, key = { it.exerciseId }) { ReportExerciseCard(it, Modifier.padding(horizontal = 16.dp)) }
            item { MuscleFocusCard(report.muscles.entries.associate { it.key.label to it.value.toFloat() }, Modifier.padding(horizontal = 16.dp), work = report.muscleWork) }
        }
        ConfettiEffect(Modifier.fillMaxSize())
        BottomAction(Modifier.align(Alignment.BottomCenter)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LionIconButton(
                    UiIcons.Share, stringResource(R.string.common_share), { context.shareWorkout(report, locale) },
                    size = 54.dp, background = LionTheme.colors.Neutral
                )
                LionButton(stringResource(R.string.summary_done), onNavigateHome, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryHero(report: WorkoutReport) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val shape = RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp)
    Box(
        Modifier.fillMaxWidth().clip(shape).background(Brush.linearGradient(listOf(LionTheme.colors.HeroStart, LionTheme.colors.HeroEnd)))
    ) {
        Icon(
            UiIcons.Barbell, null, tint = Color.White.copy(alpha = 0.12f),
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 46.dp, y = 28.dp).size(230.dp).rotate(-18f)
        )
        Column(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 26.dp)) {
            Text(
                stringResource(R.string.summary_title), style = LionType.display(40.sp, 46.sp), color = Color.White,
                modifier = Modifier.semantics { heading() }
            )
            Text(report.name, style = LionType.title, color = Color.White.copy(alpha = 0.86f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            // Un entreno con el peso del cuerpo no mueve kilos: ahí cuentan las series
            val lifted = report.volumeKg > 0
            val total = if (lifted) report.volumeKg else report.workingSets.toDouble()
            Row(Modifier.padding(top = 26.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text((total * progress.value).localText(0), style = LionType.display(72.sp, 78.sp), color = Color.White)
                Text(
                    if (lifted) stringResource(R.string.summary_lifted) else stringResource(R.string.summary_sets_done),
                    style = LionType.title, color = Color.White.copy(alpha = 0.86f), modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            if (report.records.isNotEmpty()) {
                val count = report.records.size
                LionTag(
                    pluralStringResource(R.plurals.summary_new_records, count, count), Modifier.padding(top = 10.dp),
                    color = Color.White, icon = UiIcons.Trophy, background = Color.White.copy(alpha = 0.2f)
                )
            }
        }
    }
}
