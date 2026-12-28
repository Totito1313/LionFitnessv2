package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramGrid
import com.schwarckstudio.lionfitness.ui.components.routines.detail.ChangeWeekSheet
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailActions
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailPoster
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.detail.IconRow
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PhaseCard
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRun
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRuns
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterLine
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterTags
import com.schwarckstudio.lionfitness.ui.components.routines.detail.ProgramKilos
import com.schwarckstudio.lionfitness.ui.components.routines.detail.StartProgramSheet
import com.schwarckstudio.lionfitness.ui.components.routines.stateText
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.ProgramAsk
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Un programa: el cartel enseña todas sus semanas, con lo hecho y lo que falta, y el panel, sus fases con cada semana, los kilos y qué se puede hacer con él. */
@Composable
fun ProgramDetailScreen(programId: String, ask: ProgramAsk? = null, viewModel: ProgramDetailViewModel = hiltViewModel()) {
    val navigator = LocalNavigator.current
    val state by remember(programId) { viewModel.stateOf(programId) }.collectAsStateWithLifecycle()
    val shareState by viewModel.shareState.collectAsStateWithLifecycle()
    var starting by rememberSaveable { mutableStateOf(false) }
    // La semana abierta; hasta que se toca una, la de ahora. Cero, ninguna
    var chosen by rememberSaveable { mutableStateOf<Int?>(null) }
    var asked by rememberSaveable { mutableStateOf(ask) }
    val toasts = LocalToasts.current

    val program = state.program
    val item = state.item
    val inUse = item?.isActive == true
    val pausedWeek = item?.pausedWeek
    val now = pausedWeek ?: item?.currentWeek ?: 0
    val open = chosen ?: now.takeIf { it > 0 }
    val toggle = { week: Int -> chosen = if (week == open) 0 else week }
    val color = (item?.kind ?: RoutineKind.Other).color

    if (starting) StartProgramSheet(
        weeks = item?.weeks?.size ?: 0, inUse = if (inUse) InUse() else state.inUse,
        onStart = { starting = false; viewModel.start(programId, it) }, onDismiss = { starting = false }
    )

    DetailScaffold(
        title = program?.name ?: stringResource(R.string.detail_program),
        isLoading = state.isLoading,
        error = state.error,
        isFavorite = program?.isFavorite == true,
        actions = DetailActions(
            onEdit = { navigator.navigate(Screen.CreateProgram(programId, isEditMode = true)) },
            onDuplicate = { navigator.navigate(Screen.CreateProgram(programId, isEditMode = false)) },
            onShare = { viewModel.shareProgram(programId) },
            onToggleFavorite = { viewModel.toggleFavorite(programId) },
            onDelete = { viewModel.softDeleteProgram(programId) { navigator.back() } },
            onStop = if (inUse || pausedWeek != null) { reason -> viewModel.stop(programId, reason) } else null,
            onPause = if (inUse) { { viewModel.pause(programId) } } else null
        ),
        usedIn = emptyList(),
        shareState = shareState,
        onShareDismiss = viewModel::clearShareState,
        onBack = { navigator.back() },
        bottomButton = {
            val next = item?.next
            when {
                pausedWeek != null -> LionSplitButton(
                    stringResource(R.string.program_resume, pausedWeek), { viewModel.resume(programId) }, stringResource(R.string.program_more), Modifier.fillMaxWidth(), UiIcons.Play, fill = true, tone = color
                ) { close -> LionDropdownMenuItem(stringResource(R.string.program_again), { close(); starting = true }, icon = UiIcons.Repeat) }
                next != null -> StartNext(next, item.weeks[item.currentWeek - 1].week) { navigator.navigate(Screen.ActiveWorkout(it)) }
                !inUse -> LionButton(
                    stringResource(R.string.program_start_button), { starting = true }, Modifier.fillMaxWidth(), icon = UiIcons.Play, enabled = item?.weeks?.any { it.planId != null } == true, tone = color
                )
            }
        },
        poster = DetailPoster(color, imageUrl = program?.imageUrl) { if (program != null && item != null) ProgramPoster(program, item, now, open?.takeIf { it > 0 }) { chosen = it } }
    ) {
        if (program == null || item == null) return@DetailScaffold
        if (item.weeks.isEmpty()) {
            Text(stringResource(R.string.program_no_phases), style = LionType.body, color = LionTheme.colors.TextSecondary)
        } else {
            state.phases.forEach { phase ->
                PhaseCard(phase, item, state.kilos, open, toggle, { navigator.navigate(Screen.WeeklyRoutineDetail(it)) }, { navigator.navigate(Screen.RoutineDetail(it)) })
            }
            if (inUse) ChangeNote(item, item.currentWeek)
            ProgramKilos(state.kilos, now, color)
            Controls(state, item, onPause = { viewModel.pause(programId) }.takeIf { inUse }, onAsk = { asked = it })
        }
        if (!program.description.isNullOrBlank()) {
            SectionTitle(stringResource(R.string.program_about), Modifier.padding(top = LionSpace.x10))
            ExpandableText(program.description)
        }
    }

    if (item != null) when (asked) {
        ProgramAsk.ChangeWeek -> {
            val changed = stringResource(R.string.program_changed)
            ChangeWeekSheet(item, state.weekly, onChange = { week, planId ->
                asked = null
                viewModel.changeWeek(programId, week, planId)
                toasts.show(changed.format(week, state.weekly.find { it.id == planId }?.name.orEmpty()), LionTone.Success)
            }, onDismiss = { asked = null })
        }
        ProgramAsk.Times -> LionSheet({ asked = null }, title = stringResource(R.string.program_times)) {
            PlanRuns(state.runs.map { run ->
                PlanRun(run.executionId, run.status, run.startDate, run.endDate, run.cancellationReason, run.endWeek?.let { stringResource(R.string.detail_week_of, it, item.weeks.size) })
            })
        }
        null -> Unit
    }
}

/** Lo que se puede hacer con el programa, a la vista y no dentro de un menú. */
@Composable
private fun Controls(state: ProgramDetailUiState, item: ProgramItem, onPause: (() -> Unit)?, onAsk: (ProgramAsk) -> Unit) {
    LionCell(Modifier.fillMaxWidth(), shape = LionShapes.Card, contentPadding = PaddingValues(horizontal = LionSpace.x14, vertical = LionSpace.x6)) {
        if (onPause != null) IconRow(UiIcons.Pause, stringResource(R.string.program_pause), stringResource(R.string.program_pause_note), onClick = onPause)
        if (item.weeks.isNotEmpty() && state.weekly.size > 1) IconRow(UiIcons.Turn, stringResource(R.string.program_change), stringResource(R.string.program_change_note)) { onAsk(ProgramAsk.ChangeWeek) }
        val before = state.runs.count { it.status != ExecutionStatus.ACTIVE }
        IconRow(
            UiIcons.History, stringResource(R.string.program_times), if (before == 0) stringResource(R.string.program_times_none) else pluralStringResource(R.plurals.detail_times, before, before),
            onClick = { onAsk(ProgramAsk.Times) }.takeIf { state.runs.isNotEmpty() }
        )
    }
}

@Composable
private fun ProgramPoster(program: ProgramEntity, item: ProgramItem, now: Int, shown: Int?, onWeek: (Int) -> Unit) {
    Text(program.name, Modifier.fillMaxWidth().semantics { heading() }, LionTheme.colors.OnDark, style = LionType.hero, maxLines = 3, overflow = TextOverflow.Ellipsis)
    PosterLine(
        listOfNotNull(stringResource(R.string.detail_week_of, now, item.weeks.size).takeIf { now > 0 } ?: pluralStringResource(R.plurals.detail_weeks, item.weeks.size, item.weeks.size), item.stateText()).joinToString(". ")
    )
    val tags = listOfNotNull(
        (R.string.detail_run_paused to UiIcons.Pause).takeIf { item.pausedWeek != null }, (R.string.plans_favorite to UiIcons.HeartFilled).takeIf { program.isFavorite },
        (R.string.detail_imported to UiIcons.Share).takeIf { program.isImported }, (R.string.detail_ai_made to UiIcons.Sparkle).takeIf { program.isAiCreated }
    )
    if (tags.isNotEmpty()) PosterTags(tags.map { (text, icon) -> stringResource(text) to icon })
    ProgramGrid(item.weeks, now, Modifier.padding(top = LionSpace.x14), onPoster = true, selected = shown, onWeek = onWeek)
}

/** Qué pasa el lunes que viene: el programa cambia de semana solo, y si cambia de plan también se dice. */
@Composable
private fun ChangeNote(item: ProgramItem, shown: Int) {
    if (item.currentWeek == 0 || shown != item.currentWeek) return
    val next = item.weeks.getOrNull(shown)
    val text = when {
        next == null -> stringResource(R.string.program_last_week)
        next.planId == item.weeks[shown - 1].planId || next.planName == null -> stringResource(R.string.program_next_same, next.number)
        else -> stringResource(R.string.program_next_changes, next.number, next.planName)
    }
    LionCell(Modifier.fillMaxWidth(), shape = LionShapes.RowPill) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Icon(UiIcons.Info, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Row))
            Text(text, style = LionType.secondary, color = LionTheme.colors.TextPrimary)
        }
    }
}
