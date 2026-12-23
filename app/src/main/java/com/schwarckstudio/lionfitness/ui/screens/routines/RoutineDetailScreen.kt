package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailActions
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailHeroSection
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailSpacing
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStat
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStats
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailTag
import com.schwarckstudio.lionfitness.ui.components.routines.detail.HeroKind
import com.schwarckstudio.lionfitness.ui.components.routines.detail.IconRow
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.routines.detail.QuietMessage
import com.schwarckstudio.lionfitness.ui.components.routines.detail.RoutineDetailExerciseCard
import com.schwarckstudio.lionfitness.ui.components.routines.supersetItem
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText

@Composable
fun RoutineDetailScreen(
    routineId: String,
    viewModel: RoutineDetailViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val state by viewModel.uiState.collectAsState()
    val shareState by viewModel.shareState.collectAsState()
    val history by viewModel.history.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(routineId) { viewModel.loadRoutine(routineId) }

    val routine = state.routine
    DetailScaffold(
        kindName = stringResource(R.string.detail_routine),
        isLoading = state.isLoading || routine == null,
        error = state.error,
        isFavorite = routine?.isFavorite == true,
        actions = DetailActions(
            onEdit = { navigator.navigate(Screen.CreateRoutine(routineId, isEditMode = true)) },
            onDuplicate = { navigator.navigate(Screen.CreateRoutine(routineId, isEditMode = false)) },
            onShare = { viewModel.shareRoutine(routineId) },
            onToggleFavorite = { viewModel.toggleFavorite(routineId) },
            onDelete = { viewModel.softDeleteRoutine(routineId) { navigator.back() } }
        ),
        usedIn = state.usedIn.map { it.name },
        shareState = shareState,
        onShareDismiss = viewModel::clearShareState,
        onBack = { navigator.back() },
        bottomButton = {
            LionButton(
                text = stringResource(R.string.detail_start_workout),
                onClick = { navigator.navigate(Screen.ActiveWorkout(routineId)) },
                icon = UiIcons.Play,
                enabled = state.exercises.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        if (routine == null) return@DetailScaffold
        DetailHeroSection(
            title = routine.name,
            subtitle = pluralStringResource(R.plurals.detail_exercises, state.exercises.size, state.exercises.size),
            difficulty = routine.difficulty,
            kind = HeroKind.Routine,
            tags = buildList {
                if (state.usedIn.any { it.isActive }) add(DetailTag.IN_USE)
                if (routine.isFavorite) add(DetailTag.FAVORITE)
                if (routine.isAiCreated) add(DetailTag.AI_CREATED)
                if (routine.isImported) add(DetailTag.IMPORTED)
            },
            imageUrl = routine.imageUrl
        )
        DetailStats(
            DetailStat(stringResource(R.string.routine_duration_label), "${routine.suggestedDuration / 60000}", "min", UiIcons.Clock),
            DetailStat(stringResource(R.string.detail_sets), "${state.totalSets}", icon = UiIcons.Layers),
            DetailStat(stringResource(R.string.detail_calories), "~${state.estimatedCalories}", icon = UiIcons.Flame)
        )
        // La descripción automática solo repite los nombres de los ejercicios, que ya están abajo
        if (!routine.description.isNullOrBlank() && state.exercises.none { routine.description.startsWith(it.exercise.name) }) {
            ExpandableText(routine.description, Modifier.padding(horizontal = LionSpace.x4))
        }
        LionTabs(
            options = listOf(stringResource(R.string.routine_exercises_tab), stringResource(R.string.routine_history_tab)),
            selectedIndex = tab,
            onSelect = { tab = it }
        )
        if (tab == 0) {
            val supersets = state.exercises.map { it.supersetId }
            state.exercises.forEachIndexed { index, item ->
                RoutineDetailExerciseCard(
                    item,
                    onClick = { navigator.navigate(Screen.ExerciseDetail(item.exercise.id)) },
                    modifier = Modifier.supersetItem(supersets, index, spacing = DetailSpacing)
                )
            }
            if (state.exercises.isEmpty()) QuietMessage(stringResource(R.string.routine_no_exercises))
            MuscleFocusCard(state.muscleFocus, work = state.muscleWork)
            if (state.usedIn.isNotEmpty()) {
                SectionTitle(stringResource(R.string.detail_used_in), Modifier.padding(top = LionSpace.x8))
                LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
                    state.usedIn.forEach { weekly ->
                        IconRow(
                            UiIcons.Calendar, weekly.name, stringResource(if (weekly.isActive) R.string.plans_in_use else R.string.detail_weekly),
                            if (weekly.isActive) LionTheme.colors.PositiveText else LionTheme.colors.TextPrimary
                        ) {
                            navigator.navigate(Screen.WeeklyRoutineDetail(weekly.id))
                        }
                    }
                }
            }
        } else {
            SessionHistory(history) { navigator.navigate(Screen.WorkoutDetail(it)) }
        }
    }
}

@Composable
private fun SessionHistory(sessions: List<WorkoutSessionEntity>, onOpen: (id: String) -> Unit) {
    if (sessions.isEmpty()) {
        QuietMessage(stringResource(R.string.detail_no_sessions))
        return
    }
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
        Column(verticalArrangement = Arrangement.Top) {
            sessions.forEach { session ->
                IconRow(
                    icon = UiIcons.Check,
                    title = dayText(session.startTime, appLocale),
                    subtitle = listOfNotNull(
                        durationText(session.durationSeconds),
                        session.totalVolumeKg.takeIf { it > 0 }?.let { "${it.localText(0)} kg" }
                    ).joinToString("  ·  ")
                ) { onOpen(session.id) }
            }
        }
    }
}
