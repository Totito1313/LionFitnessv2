package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Upcoming
import com.schwarckstudio.lionfitness.domain.logic.WeekDone
import com.schwarckstudio.lionfitness.domain.model.PlanWeek
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WeeklyItem
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionToast
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.routines.InUseTag
import com.schwarckstudio.lionfitness.ui.components.routines.LeadRow
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailActions
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanReviewCards
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRun
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PlanRuns
import com.schwarckstudio.lionfitness.ui.components.routines.detail.WeekPanes
import com.schwarckstudio.lionfitness.ui.components.routines.detail.WeekRows
import com.schwarckstudio.lionfitness.ui.components.routines.detail.leftBehind
import com.schwarckstudio.lionfitness.ui.components.routines.planSubtitle
import com.schwarckstudio.lionfitness.ui.components.routines.startText
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekStart
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightWord
import java.time.LocalDate

private const val FITS_IN_BAR = 14

/** Un plan semanal: la semana de un vistazo, si está bien compuesta y cuántas veces se ha hecho. */
@Composable
fun WeeklyRoutineDetailScreen(weeklyRoutineId: String, viewModel: WeeklyRoutineDetailViewModel = hiltViewModel()) {
    val navigator = LocalNavigator.current
    val state by remember(weeklyRoutineId) { viewModel.stateOf(weeklyRoutineId) }.collectAsStateWithLifecycle()
    val shareState by viewModel.shareState.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var confirmStart by rememberSaveable { mutableStateOf(false) }

    val plan = state.plan
    val item = state.item
    // Un programa que aún no ha empezado no se ve afectado
    val left = state.inUse.let { if (it.week == 0) it.copy(programName = null) else it }.leftBehind()
    if (confirmStart) LionConfirmSheet(
        title = stringResource(R.string.detail_use_weekly_title),
        message = listOfNotNull(stringResource(R.string.detail_use_weekly_message), left).joinToString(" "),
        confirmText = stringResource(R.string.detail_use_weekly),
        onConfirm = { confirmStart = false; viewModel.start(weeklyRoutineId) },
        onDismissRequest = { confirmStart = false },
        icon = UiIcons.Calendar
    )

    val openRoutine = { id: String -> navigator.navigate(Screen.RoutineDetail(id)) }
    DetailScaffold(
        title = plan?.name ?: stringResource(R.string.detail_weekly),
        isLoading = state.isLoading,
        error = state.error,
        isFavorite = plan?.isFavorite == true,
        actions = DetailActions(
            onEdit = { navigator.navigate(Screen.CreateWeeklyRoutine(weeklyRoutineId, isEditMode = true)) },
            onDuplicate = { navigator.navigate(Screen.CreateWeeklyRoutine(weeklyRoutineId, isEditMode = false)) },
            onShare = { viewModel.shareWeeklyRoutine(weeklyRoutineId) },
            onToggleFavorite = { viewModel.toggleFavorite(weeklyRoutineId) },
            onDelete = { viewModel.softDeleteWeeklyRoutine(weeklyRoutineId) { navigator.back() } },
            onStop = if (item?.isActive == true) { reason -> viewModel.stop(weeklyRoutineId, reason) } else null,
            stopNote = left.takeIf { item?.lead != null }
        ),
        usedIn = state.usedIn,
        shareState = shareState,
        onShareDismiss = viewModel::clearShareState,
        onBack = { navigator.back() },
        bottomButton = {
            val next = item?.next
            if (item?.isActive != true) LionButton(stringResource(R.string.detail_use_weekly), { confirmStart = true }, Modifier.fillMaxWidth(), enabled = (item?.week?.trainingDays ?: 0) > 0)
            else if (next != null) StartNext(next, item.week) { navigator.navigate(Screen.ActiveWorkout(it)) }
        }
    ) {
        if (plan == null || item == null) return@DetailScaffold
        LionCard(Modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x10)) {
            WeekPanes(item.week, item.isActive, openRoutine)
            // En la barra, entre los botones, un nombre largo se corta: aquí va entero
            if (plan.name.length > FITS_IN_BAR) Text(plan.name, Modifier.padding(start = LionSpace.x8, end = LionSpace.x8, top = LionSpace.x12), LionTheme.colors.TextPrimary, style = LionType.section)
            Row(Modifier.fillMaxWidth().padding(start = LionSpace.x8, end = LionSpace.x8, top = LionSpace.x12, bottom = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
                Text("${planSubtitle(item.week)} · ${plan.difficulty.label}", Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.SemiBold))
                if (item.isActive) InUseTag()
            }
            if (!plan.description.isNullOrBlank()) ExpandableText(plan.description, Modifier.padding(horizontal = LionSpace.x8, vertical = LionSpace.x4), style = LionType.secondary)
            item.lead?.let { lead -> LeadRow(lead, Modifier.padding(top = LionSpace.x8)) { navigator.navigate(Screen.ProgramDetail(lead.id)) } }
        }
        LionTabs(listOf(stringResource(R.string.week_tab_days), stringResource(R.string.week_tab_balance), stringResource(R.string.week_tab_times)), tab, { tab = it })
        when (tab) {
            0 -> LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x14, vertical = LionSpace.x8)) { WeekRows(item.week, item.isActive, openRoutine) }
            1 -> {
                val toasts = LocalToasts.current
                val undo = stringResource(R.string.review_undo)
                val added = stringResource(R.string.review_added)
                PlanReviewCards(state.review, item.week.days) { fix ->
                    val text = added.format(fix.exercise.name, item.week.days[fix.day]?.name.orEmpty())
                    viewModel.add(weeklyRoutineId, fix) { onUndo -> toasts.show(LionToast(text, LionTone.Success, action = undo, onAction = onUndo)) }
                }
            }
            else -> Times(state, item)
        }
    }
}

/** Empezar lo que toca, con su color; en el menú, cualquier otra de la semana: el plan sugiere, no obliga. */
@Composable
fun StartNext(next: Upcoming<RoutineLook>, week: PlanWeek, onStart: (routineId: String) -> Unit) {
    val others = week.days.filterNotNull().distinctBy { it.id }.filter { it.id != next.what.id }
    val text = startText(next.what.id, stringResource(if (next.daysAhead > 0) R.string.week_start_early else R.string.detail_start_today, next.what.name))
    val tone = next.what.color
    if (others.isEmpty()) LionButton(text, { onStart(next.what.id) }, Modifier.fillMaxWidth(), icon = UiIcons.Play, tone = tone)
    else LionSplitButton(text, { onStart(next.what.id) }, stringResource(R.string.program_more), Modifier.fillMaxWidth(), UiIcons.Play, fill = true, tone = tone) { close ->
        others.forEach { other -> LionDropdownMenuItem(stringResource(R.string.detail_start_today, other.name), { close(); onStart(other.id) }, icon = UiIcons.Play) }
    }
}

/** Las semanas en las que se siguió: cuántas se completaron, qué se hizo en cada una con sus kilos, y las veces que se puso en uso. */
@Composable
private fun Times(state: WeeklyDetailUiState, item: WeeklyItem) {
    val colors = LionTheme.colors
    val planned = item.week.trainingDays
    val monday = LocalDate.now().weekStart()
    if (state.weeks.isNotEmpty() && planned > 0) {
        ListLabel(
            pluralStringResource(R.plurals.week_followed, state.weeks.size, state.weeks.size), Modifier.padding(top = LionSpace.x4), stringResource(R.string.week_best, state.weeks.maxOf { it.done }, planned)
        )
        LionCard(Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                state.weeks.forEach { week ->
                    val isNow = item.isActive && week.monday == monday
                    val day = if (isNow) stringResource(R.string.week_this) else week.monday.text("dMMM", appLocale)
                    val label = stringResource(R.string.week_done_of, day, week.done, planned)
                    Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = label }, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        for (mark in planned downTo 1) Box(
                            Modifier.fillMaxWidth().height(LionSpace.x12).clip(LionShapes.Pill).background(if (mark > week.done) colors.Track else if (isNow) colors.TextPrimary else colors.PositiveText)
                        )
                        Text(
                            day, Modifier.fillMaxWidth(), if (isNow) colors.TextPrimary else colors.TextSecondary, style = LionType.caption.copy(fontWeight = if (isNow) FontWeight.Bold else FontWeight.Normal),
                            textAlign = TextAlign.Center, maxLines = 1
                        )
                    }
                }
            }
            val full = state.weeks.count { it.done >= planned }
            Text(pluralStringResource(R.plurals.week_full, full, full), Modifier.padding(top = LionSpace.x12), colors.TextSecondary, style = LionType.secondary)
        }
        ListLabel(stringResource(R.string.week_by_week), Modifier.padding(top = LionSpace.x10), weightWord())
        LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x14, vertical = LionSpace.x6)) {
            state.weeks.indices.reversed().forEach { index -> WeekRow(state.weeks[index], state.weeks.getOrNull(index - 1), item, isNow = item.isActive && state.weeks[index].monday == monday) }
        }
    }
    if (state.runs.isNotEmpty()) SectionTitle(stringResource(R.string.routine_history_tab), Modifier.padding(top = LionSpace.x10))
    PlanRuns(state.runs.map { PlanRun(it.executionId, it.status, it.startDate, it.endDate, it.cancellationReason) })
}

/** «14 dic», lo que se hizo ese lunes y los que siguen, y los kilos frente a la semana anterior. */
@Composable
private fun WeekRow(week: WeekDone, before: WeekDone?, item: WeeklyItem, isNow: Boolean) {
    val colors = LionTheme.colors
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.heightIn(min = LionSize.Tile), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.widthIn(min = LionSize.Small), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(week.monday.text("d", appLocale), style = LionType.number.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary)
            Text(week.monday.text("MMM", appLocale), style = LionType.caption, color = colors.TextSecondary)
        }
        Row(Modifier.weight(1f).padding(horizontal = LionSpace.x10), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            item.week.days.forEachIndexed { day, routine -> if (routine != null) RoutineMedal(routine, size = LionSize.Small, resting = !week.days[day], isDone = week.days[day]) }
        }
        Column(horizontalAlignment = Alignment.End) {
            val change = before?.takeIf { it.kilos > 0 && week.kilos > 0 && !isNow }?.let { week.kilos - it.kilos }
            if (week.kilos > 0) Text(week.kilos.weighed(0), style = LionType.number, color = colors.TextPrimary, maxLines = 1)
            val planned = item.week.trainingDays
            Text(
                if (isNow) stringResource(R.string.week_going, week.done, planned) else change?.signedWeight(0) ?: stringResource(R.string.week_going, week.done, planned),
                style = LionType.secondary, color = if (change != null && change > 0) colors.PositiveText else colors.TextSecondary, maxLines = 1
            )
        }
    }
}
