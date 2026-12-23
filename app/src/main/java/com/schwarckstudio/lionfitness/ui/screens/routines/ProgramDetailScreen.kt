package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.domain.model.ProgramWeek
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramGrid
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailActions
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailPoster
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PhaseExtras
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRun
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRuns
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterLine
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterTags
import com.schwarckstudio.lionfitness.ui.components.routines.detail.StartProgramSheet
import com.schwarckstudio.lionfitness.ui.components.routines.detail.WeekRows
import com.schwarckstudio.lionfitness.ui.components.routines.stateText
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Un programa: el cartel enseña todas sus semanas, con lo hecho y lo que falta, y el panel, la que se elija. */
@Composable
fun ProgramDetailScreen(programId: String, viewModel: ProgramDetailViewModel = hiltViewModel()) {
    val navigator = LocalNavigator.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val shareState by viewModel.shareState.collectAsStateWithLifecycle()
    var starting by rememberSaveable { mutableStateOf(false) }
    var chosen by rememberSaveable { mutableStateOf<Int?>(null) }
    LaunchedEffect(programId) { viewModel.loadProgram(programId) }

    val program = state.program
    val item = state.item
    val inUse = item?.isActive == true
    val pausedWeek = item?.pausedWeek
    val now = pausedWeek ?: item?.currentWeek ?: 0
    val shown = (chosen ?: now).coerceIn(1, (item?.weeks?.size ?: 0).coerceAtLeast(1))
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
        poster = DetailPoster(color, imageUrl = program?.imageUrl) { if (program != null && item != null) ProgramPoster(program, item, now, shown) { chosen = it } }
    ) {
        if (program == null || item == null) return@DetailScaffold
        if (item.weeks.isEmpty()) {
            Text(stringResource(R.string.program_no_phases), style = LionType.body, color = LionTheme.colors.TextSecondary)
        } else {
            WeekPicker(item.weeks.size, shown, now) { chosen = it }
            val week = item.weeks[shown - 1]
            val phase = state.phases.find { shown in it.weeks }
            PhaseHeader(phase, week) { navigator.navigate(Screen.WeeklyRoutineDetail(it)) }
            if (week.planId == null) Text(stringResource(R.string.program_week_free), style = LionType.body, color = LionTheme.colors.TextSecondary)
            else WeekRows(week.week, isNow = inUse && shown == item.currentWeek, onOpen = { navigator.navigate(Screen.RoutineDetail(it)) }, showRest = false)
            if (inUse) ChangeNote(item, shown)
            if (phase?.hasMore == true) PhaseExtras(phase, Modifier.padding(top = LionSpace.x8))
        }
        if (!program.description.isNullOrBlank()) {
            SectionTitle(stringResource(R.string.program_about), Modifier.padding(top = LionSpace.x10))
            ExpandableText(program.description)
        }
        if (state.runs.isNotEmpty()) {
            SectionTitle(stringResource(R.string.routine_history_tab), Modifier.padding(top = LionSpace.x10))
            PlanRuns(state.runs.map { run ->
                PlanRun(run.executionId, run.status, run.startDate, run.endDate, run.cancellationReason, run.endWeek?.let { stringResource(R.string.detail_week_of, it, item.weeks.size) })
            })
        }
    }
}

@Composable
private fun ProgramPoster(program: ProgramEntity, item: ProgramItem, now: Int, shown: Int, onWeek: (Int) -> Unit) {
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

/** Las semanas, para mirar una. La de ahora lleva un punto aunque se esté mirando otra. */
@Composable
private fun WeekPicker(weeks: Int, shown: Int, now: Int, onChoose: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        (1..weeks).forEach { number ->
            val isChosen = number == shown
            val label = stringResource(R.string.program_week_single, number)
            Column(
                // Hasta cuatro se reparten el ancho; con más, se desplazan
                Modifier.widthIn(min = LionSize.Loader * 2).pressable({ onChoose(number) }, role = Role.Tab).height(LionSize.Tile).clip(LionShapes.Pill)
                    .background(if (isChosen) LionTheme.colors.TextPrimary else LionTheme.colors.Cell).semantics(mergeDescendants = true) { contentDescription = label; selected = isChosen },
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val ink = if (isChosen) LionTheme.colors.CardBackground else LionTheme.colors.TextPrimary
                Text(number.toString(), Modifier.padding(horizontal = LionSpace.x18), ink, style = LionType.section)
                if (number == now) Box(Modifier.size(LionSpace.x6).clip(CircleShape).background(ink))
            }
        }
    }
}

@Composable
private fun PhaseHeader(phase: ProgramPhaseUi?, week: ProgramWeek, onOpenPlan: (id: String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().then(if (week.planId != null) Modifier.pressable({ onOpenPlan(week.planId) }, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier).padding(top = LionSpace.x6),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(phase?.name.orEmpty(), style = LionType.section, color = LionTheme.colors.TextPrimary)
            Text(
                listOfNotNull(phase?.focus?.ifBlank { null }, week.planName?.let { stringResource(R.string.program_week_plan, it) }).joinToString(". "),
                style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
        }
        if (week.planId != null) Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
    }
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
    LionCell(Modifier.fillMaxWidth().padding(top = LionSpace.x4)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Icon(UiIcons.Info, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Row))
            Text(text, style = LionType.secondary, color = LionTheme.colors.TextPrimary)
        }
    }
}
