package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.usecase.previousOf
import com.schwarckstudio.lionfitness.ui.components.journal.WorkoutFeeling
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.workouts.HeavyCard
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportComparison
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportExerciseCard
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportStats
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate

/** Un entrenamiento del historial, serie por serie. */
@Composable
fun WorkoutDetailsScreen(workoutId: String, viewModel: WorkoutsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val locale = appLocale
    val report = state.reports.find { it.id == workoutId }
    val previous = remember(state.reports, workoutId) { report?.let(state.reports::previousOf) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    ConfigureTopBar(
        title = report?.name ?: stringResource(R.string.report_title),
        subtitle = report?.startTime?.toLocalDate()?.text("EEEEdMMMM", locale)?.replaceFirstChar { it.uppercase() },
        onBackClick = { navigator.back() },
        menuItems = if (report == null) emptyList() else listOf(
            TopBarMenuItem(
                stringResource(R.string.report_to_routine),
                { navigator.navigate(Screen.CreateRoutine(preloadedExerciseIds = report.exercises.map { it.exerciseId })) },
                UiIcons.Plus
            ),
            TopBarMenuItem(stringResource(R.string.common_share), { navigator.navigate(Screen.Share(ShareTopic.Workout, workoutId)) }, UiIcons.Share),
            TopBarMenuItem(stringResource(R.string.common_delete), { confirmDelete = true }, UiIcons.Trash, LionTheme.colors.NegativeText)
        )
    )
    if (confirmDelete) {
        LionConfirmSheet(
            title = stringResource(R.string.report_delete_title),
            message = stringResource(R.string.report_delete_message),
            confirmText = stringResource(R.string.common_delete),
            onConfirm = {
                confirmDelete = false
                viewModel.delete(workoutId)
                navigator.back()
            },
            onDismissRequest = { confirmDelete = false },
            icon = UiIcons.Trash,
            destructive = true
        )
    }

    Box(Modifier.fillMaxSize()) {
        if (report == null) {
            if (!state.isLoading) {
                LionEmpty(
                    UiIcons.Search, stringResource(R.string.detail_missing_title), stringResource(R.string.report_missing_message),
                    Modifier.align(Alignment.Center), hero = true
                )
            }
            return@Box
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = barsPadding(),
            verticalArrangement = Arrangement.spacedBy(LionSpace.x12)
        ) {
            item { ReportStats(report) }
            if (previous != null && previous.volumeKg + report.volumeKg > 0) item { ReportComparison(report, previous) }
            item { WorkoutFeeling(report.id) }
            if (report.volumeKg > 0) item { HeavyCard(report.volumeKg) }
            if (!report.session.note.isNullOrBlank()) item {
                LionCard(Modifier.fillMaxWidth()) { Text(report.session.note, style = LionType.body, color = LionTheme.colors.TextPrimary) }
            }
            item { SectionTitle(stringResource(R.string.nav_exercises), Modifier.padding(top = LionSpace.x8)) }
            items(report.exercises, key = { it.exerciseId }) { exercise ->
                ReportExerciseCard(exercise, onClick = { navigator.navigate(Screen.ExerciseDetail(exercise.exerciseId)) })
            }
            item { MuscleFocusCard(report.muscles.entries.associate { it.key.label to it.value.toFloat() }, work = report.muscleWork) }
            item { Box(Modifier.padding(bottom = LionSpace.action - LionSpace.x28)) }
        }
        BottomAction(Modifier.align(Alignment.BottomCenter)) {
            LionButton(stringResource(R.string.workouts_repeat), { navigator.navigate(Screen.RepeatWorkout(workoutId)) }, Modifier.fillMaxWidth(), icon = UiIcons.Repeat)
        }
    }
}
