package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailActions
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailHeroSection
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStat
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStats
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailTag
import com.schwarckstudio.lionfitness.ui.components.routines.detail.HeroKind
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PhaseCard
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRun
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRuns
import com.schwarckstudio.lionfitness.ui.components.routines.detail.QuietMessage
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons


@Composable
fun ProgramDetailScreen(
    programId: String,
    viewModel: ProgramDetailViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val state by viewModel.uiState.collectAsState()
    val shareState by viewModel.shareState.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var confirmStart by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(programId) { viewModel.loadProgram(programId) }

    val program = state.program
    val inUse = program?.isActive == true
    // La primera semana es la 1, no la 0
    val week = if (program != null && inUse && program.startDate > 0) {
        ((System.currentTimeMillis() - program.startDate) / WEEK_MILLIS + 1).toInt().coerceIn(1, state.totalWeeks.coerceAtLeast(1))
    } else 0
    val currentPhase = if (week > 0) state.phases.find { week in it.weeks } else null

    if (confirmStart) {
        LionConfirmSheet(
            title = stringResource(R.string.program_activate_title),
            message = stringResource(R.string.program_activate_message),
            confirmText = stringResource(R.string.program_start_button),
            onConfirm = { confirmStart = false; viewModel.activateProgram(programId) },
            onDismissRequest = { confirmStart = false },
            icon = UiIcons.Play
        )
    }

    DetailScaffold(
        kindName = stringResource(R.string.detail_program),
        isLoading = state.isLoading || program == null,
        error = state.error,
        isFavorite = program?.isFavorite == true,
        actions = DetailActions(
            onEdit = { navigator.navigate(Screen.CreateProgram(programId, isEditMode = true)) },
            onDuplicate = { navigator.navigate(Screen.CreateProgram(programId, isEditMode = false)) },
            onShare = { viewModel.shareProgram(programId) },
            onToggleFavorite = { viewModel.toggleFavorite(programId) },
            onDelete = { viewModel.softDeleteProgram(programId) { navigator.back() } },
            onStop = if (inUse) { reason -> viewModel.stopProgram(programId, reason, week) } else null
        ),
        usedIn = emptyList(),
        shareState = shareState,
        onShareDismiss = viewModel::clearShareState,
        onBack = { navigator.back() },
        bottomButton = {
            val thisWeek = (currentPhase ?: state.phases.firstOrNull())?.weeklyRoutines?.firstOrNull()
            LionButton(
                text = stringResource(if (inUse) R.string.detail_open_week else R.string.program_start_button),
                onClick = { if (inUse) thisWeek?.let { navigator.navigate(Screen.WeeklyRoutineDetail(it.id)) } else confirmStart = true },
                icon = if (inUse) UiIcons.Calendar else UiIcons.Play,
                enabled = thisWeek != null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        if (program == null) return@DetailScaffold
        DetailHeroSection(
            title = program.name,
            subtitle = pluralStringResource(R.plurals.detail_weeks, state.totalWeeks, state.totalWeeks),
            difficulty = program.difficulty,
            kind = HeroKind.Program,
            tags = buildList {
                if (inUse) add(DetailTag.IN_USE)
                if (program.isFavorite) add(DetailTag.FAVORITE)
                if (program.isAiCreated) add(DetailTag.AI_CREATED)
                if (program.isImported) add(DetailTag.IMPORTED)
            },
            imageUrl = program.imageUrl
        )
        if (inUse) {
            LionCard(Modifier.fillMaxWidth()) {
                Row {
                    Text(
                        stringResource(R.string.detail_week_of, week, state.totalWeeks),
                        style = LionType.title, color = LionTheme.colors.TextPrimary, modifier = Modifier.weight(1f)
                    )
                    currentPhase?.let { Text(it.name, style = LionType.secondary, color = LionTheme.colors.TextSecondary) }
                }
                Spacer(Modifier.height(LionSpace.x12))
                LionProgressBar(week / state.totalWeeks.coerceAtLeast(1).toFloat(), Modifier.fillMaxWidth(), LionTheme.colors.AccentPurple, height = 8.dp)
            }
        }
        DetailStats(
            DetailStat(stringResource(R.string.program_duration_label), "${state.totalWeeks}", stringResource(R.string.profile_streak_unit), UiIcons.Clock),
            DetailStat(stringResource(R.string.program_phases_label), "${state.phases.size}", icon = UiIcons.Layers),
            DetailStat(stringResource(R.string.detail_times_done), "${state.executions.count { it.status == ExecutionStatus.COMPLETED }}", icon = UiIcons.Check)
        )
        if (!program.description.isNullOrBlank()) ExpandableText(program.description, Modifier.padding(horizontal = LionSpace.x4))
        LionTabs(
            options = listOf(stringResource(R.string.program_phases_tab), stringResource(R.string.routine_history_tab)),
            selectedIndex = tab,
            onSelect = { tab = it }
        )
        if (tab == 0) {
            if (state.phases.isEmpty()) QuietMessage(stringResource(R.string.program_no_phases))
            state.phases.forEach { phase ->
                PhaseCard(phase, isCurrent = phase == currentPhase, onOpenWeekly = { navigator.navigate(Screen.WeeklyRoutineDetail(it)) })
            }
        } else {
            PlanRuns(state.executions.map { run ->
                PlanRun(
                    id = run.executionId,
                    status = run.status,
                    startDate = run.startDate,
                    endDate = run.endDate,
                    reason = run.cancellationReason,
                    stoppedAt = run.endWeek?.let { stringResource(R.string.detail_week_of, it, state.totalWeeks) }
                )
            })
        }
    }
}
