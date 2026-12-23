package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DayRow
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailActions
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailHeroSection
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStat
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStats
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailTag
import com.schwarckstudio.lionfitness.ui.components.routines.detail.HeroKind
import com.schwarckstudio.lionfitness.ui.components.routines.detail.IconRow
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRun
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRuns
import com.schwarckstudio.lionfitness.ui.components.routines.detail.leftBehind
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.LocalDate

@Composable
fun WeeklyRoutineDetailScreen(
    weeklyRoutineId: String,
    viewModel: WeeklyRoutineDetailViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val state by viewModel.uiState.collectAsState()
    val shareState by viewModel.shareState.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var confirmStart by rememberSaveable { mutableStateOf(false) }
    val today = remember { LocalDate.now().dayOfWeek.value - 1 } // lunes = 0

    LaunchedEffect(weeklyRoutineId) { viewModel.loadWeeklyRoutine(weeklyRoutineId) }

    val weekly = state.weeklyRoutine
    val trainingDays = state.daysWithRoutines.count { it.routines.isNotEmpty() }
    val todaysRoutine = state.daysWithRoutines.find { it.dayIndex == today }?.routines?.firstOrNull()

    val following by viewModel.inUse.collectAsState()
    // El programa que ha puesto este plan esta semana, si es que lo hay
    val leader = following.takeIf { it.planId == weeklyRoutineId && it.week > 0 }
    // Un programa que aún no ha empezado no se ve afectado
    val left = following.let { if (it.week == 0) it.copy(programName = null) else it }.leftBehind()
    if (confirmStart) {
        LionConfirmSheet(
            title = stringResource(R.string.detail_use_weekly_title),
            message = listOfNotNull(stringResource(R.string.detail_use_weekly_message), left).joinToString(" "),
            confirmText = stringResource(R.string.detail_use_weekly),
            onConfirm = { confirmStart = false; viewModel.start(weeklyRoutineId) },
            onDismissRequest = { confirmStart = false },
            icon = UiIcons.Calendar
        )
    }

    DetailScaffold(
        kindName = stringResource(R.string.detail_weekly),
        isLoading = state.isLoading || weekly == null,
        error = state.error,
        isFavorite = weekly?.isFavorite == true,
        actions = DetailActions(
            onEdit = { navigator.navigate(Screen.CreateWeeklyRoutine(weeklyRoutineId, isEditMode = true)) },
            onDuplicate = { navigator.navigate(Screen.CreateWeeklyRoutine(weeklyRoutineId, isEditMode = false)) },
            onShare = { viewModel.shareWeeklyRoutine(weeklyRoutineId) },
            onToggleFavorite = { viewModel.toggleFavorite(weeklyRoutineId) },
            onDelete = { viewModel.softDeleteWeeklyRoutine(weeklyRoutineId) { navigator.back() } },
            onStop = if (weekly?.isActive == true) { reason -> viewModel.stop(weeklyRoutineId, reason) } else null,
            stopNote = left.takeIf { leader != null }
        ),
        usedIn = state.usedIn.map { it.name },
        shareState = shareState,
        onShareDismiss = viewModel::clearShareState,
        onBack = { navigator.back() },
        bottomButton = {
            if (weekly?.isActive != true) LionButton(
                text = stringResource(R.string.detail_use_weekly),
                onClick = { confirmStart = true },
                enabled = trainingDays > 0,
                modifier = Modifier.fillMaxWidth()
            ) else LionButton(
                text = if (todaysRoutine != null) stringResource(R.string.detail_start_today, todaysRoutine.name)
                else stringResource(R.string.detail_rest_today),
                onClick = { todaysRoutine?.let { navigator.navigate(Screen.ActiveWorkout(it.id)) } },
                icon = if (todaysRoutine != null) UiIcons.Play else null,
                enabled = todaysRoutine != null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        if (weekly == null) return@DetailScaffold
        DetailHeroSection(
            title = weekly.name,
            subtitle = pluralStringResource(R.plurals.detail_training_days, trainingDays, trainingDays),
            difficulty = weekly.difficulty,
            kind = HeroKind.Weekly,
            tags = buildList {
                if (weekly.isActive) add(DetailTag.IN_USE)
                if (weekly.isFavorite) add(DetailTag.FAVORITE)
                if (weekly.isAiCreated) add(DetailTag.AI_CREATED)
                if (weekly.isImported) add(DetailTag.IMPORTED)
            },
            imageUrl = weekly.imageUrl
        )
        if (leader != null) LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
            IconRow(UiIcons.Layers, leader.programName.orEmpty(), stringResource(R.string.plans_led_by, leader.week, leader.weeks), LionTheme.colors.PositiveText) {
                leader.programId?.let { navigator.navigate(Screen.ProgramDetail(it)) }
            }
        }
        DetailStats(
            DetailStat(stringResource(R.string.weekly_routine_days_label), "$trainingDays", "/ 7", UiIcons.Calendar),
            DetailStat(stringResource(R.string.detail_time_per_week), "${state.totalTime / 60000}", "min", UiIcons.Clock)
        )
        if (!weekly.description.isNullOrBlank()) ExpandableText(weekly.description, Modifier.padding(horizontal = LionSpace.x4))
        LionTabs(
            options = listOf(stringResource(R.string.weekly_routine_calendar_tab), stringResource(R.string.routine_history_tab)),
            selectedIndex = tab,
            onSelect = { tab = it }
        )
        if (tab == 0) {
            LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
                state.daysWithRoutines.forEach { day ->
                    DayRow(day.dayName, day.routines.map { it.name }, isToday = day.dayIndex == today, onClick = {
                        day.routines.firstOrNull()?.let { navigator.navigate(Screen.RoutineDetail(it.id)) }
                    })
                }
            }
            MuscleFocusCard(state.muscleFocus)
        } else {
            PlanRuns(state.executions.map { PlanRun(it.executionId, it.status, it.startDate, it.endDate, it.cancellationReason) })
        }
    }
}
