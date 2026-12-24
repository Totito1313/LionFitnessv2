package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.Upcoming
import com.schwarckstudio.lionfitness.domain.model.PhaseSpan
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.domain.model.ProgramWeek
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMiniBody
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutinePosterBody
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.figure
import com.schwarckstudio.lionfitness.ui.components.kit.GroupPiece
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.colors
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.routines.phaseFocusText
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekDayName
import java.time.LocalDate

class ProgramActions(
    val onOpen: () -> Unit, val onEdit: () -> Unit, val onOpenRoutine: (id: String) -> Unit, val onPause: () -> Unit, val onResume: () -> Unit,
    val onChangeWeek: () -> Unit, val onTimes: () -> Unit
)

/** Un programa en su lista: plegado caben muchos; abierto, sus fases y la rejilla de semanas con lo hecho y lo que falta. */
@Composable
fun ProgramCard(program: ProgramItem, open: Boolean, onToggle: () -> Unit, actions: ProgramActions, modifier: Modifier = Modifier) {
    LionPill(open, onToggle, modifier, header = {
        if (open) Column(Modifier.weight(1f).padding(start = LionSpace.x8)) { PlanTitleRow(program.name, program.stateText(), open = true, program.isFavorite) { ProgramTag(program) } }
        else {
            WeeksCircle(program)
            Column(Modifier.weight(1f).padding(start = LionSpace.x12, end = LionSpace.x4)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    PillTitle(program.name, Modifier.weight(1f))
                    ProgramTag(program)
                }
                WeeksBar(program, Modifier.padding(top = LionSpace.x6, bottom = LionSpace.x4))
                Text(program.stateText(), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }) {
        val now = program.pausedWeek ?: program.currentWeek
        PhaseSpans(program.phases, now, program.pausedWeek != null)
        Spacer(Modifier.height(LionSpace.x8))
        ProgramGrid(program.weeks, now)
        if (program.next != null) NextRow(program.next, program.weeks.getOrNull(program.currentWeek - 1)?.planName, Modifier.padding(top = LionSpace.x12)) { actions.onOpenRoutine(program.next.what.id) }
        Spacer(Modifier.height(LionSpace.x10))
        ProgramControls(program, actions)
        Spacer(Modifier.height(LionSpace.x10))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            val pausedWeek = program.pausedWeek
            if (pausedWeek != null) LionSplitButton(
                stringResource(R.string.program_resume, pausedWeek), actions.onResume, stringResource(R.string.program_more), Modifier.weight(1f), UiIcons.Play, fill = true
            ) { close ->
                LionDropdownMenuItem(stringResource(R.string.program_again), { close(); actions.onOpen() }, icon = UiIcons.Repeat)
                LionDropdownMenuItem(stringResource(R.string.common_edit), { close(); actions.onEdit() }, icon = UiIcons.Edit)
            }
            else LionButton(stringResource(R.string.plans_see_program), actions.onOpen, Modifier.weight(1f))
            if (pausedWeek != null) LionIconButton(UiIcons.ChevronRight, stringResource(R.string.plans_see_program), actions.onOpen)
        }
    }
}

/** Lo que se puede hacer sin entrar. Con la letra grande no caben las tres en fila: quedan los íconos. */
@Composable
private fun ProgramControls(program: ProgramItem, actions: ProgramActions) = BoxWithConstraints {
    val roomy = maxWidth > RoomForControls * LocalDensity.current.fontScale
    val pieces = listOfNotNull(
        GroupPiece(actions.onPause, stringResource(R.string.program_pause_short).takeIf { roomy }, UiIcons.Pause, description = stringResource(R.string.program_pause)).takeIf { program.isActive },
        GroupPiece(actions.onChangeWeek, stringResource(R.string.program_change_short).takeIf { roomy }, UiIcons.Turn, description = stringResource(R.string.program_change)).takeIf { program.weeks.isNotEmpty() },
        GroupPiece(actions.onTimes, stringResource(R.string.program_times_short).takeIf { roomy }, UiIcons.History, description = stringResource(R.string.program_times))
    )
    LionButtonGroup(pieces, fill = true)
}

private val RoomForControls = 300.dp

@Composable
private fun ProgramTag(program: ProgramItem) {
    if (program.isActive && program.currentWeek > 0) InUseTag(stringResource(R.string.detail_week_of, program.currentWeek, program.weeks.size))
    else if (program.isActive) InUseTag()
    else if (program.pausedWeek != null) PausedTag()
}

/** En qué está: «Quedan 10 entrenos, hasta el 10 de enero», «Paraste en la semana 3», «Sin empezar». */
@Composable
fun ProgramItem.stateText(): String {
    val locale = appLocale
    val day = { date: LocalDate -> date.text("dMMMM", locale) }
    return when {
        startsOn != null -> stringResource(R.string.program_waiting, startsOn.text("EEEEdMMMM", locale))
        isActive -> pluralStringResource(R.plurals.program_left, left, left).let { text -> endsOn?.let { stringResource(R.string.program_left_until, text, day(it)) } ?: text }
        pausedWeek != null -> stringResource(R.string.program_paused_at, pausedWeek)
        finishedOn != null -> stringResource(R.string.program_finished_on, day(finishedOn))
        else -> stringResource(R.string.program_not_started)
    }
}

@Composable
private fun WeeksCircle(program: ProgramItem) {
    val color = program.kind.color
    Column(
        Modifier.size(LionSize.Thumb).clip(CircleShape).background(color), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(program.weeks.size.toString(), style = LionType.stat.let { it.copy(lineHeight = it.fontSize) }, color = LionTheme.colors.OnDark)
        Text(stringResource(R.string.program_weeks_short), style = LionType.caption.let { it.copy(fontWeight = FontWeight.Bold, lineHeight = it.fontSize) }, color = LionTheme.colors.OnDark)
    }
}

/** Una marca por semana, juntas por fases: hechas, la de ahora y las que faltan. */
@Composable
private fun WeeksBar(program: ProgramItem, modifier: Modifier = Modifier) {
    val now = program.pausedWeek ?: program.currentWeek
    val finished = !program.isActive && program.pausedWeek == null && program.finishedOn != null
    Row(modifier.fillMaxWidth().clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        var number = 0
        program.phases.forEach { phase ->
            Row(Modifier.weight(phase.weeks.toFloat()), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                repeat(phase.weeks) {
                    number++
                    val color = when {
                        finished || number <= program.passedWeeks -> LionTheme.colors.PositiveText
                        number == now -> if (program.pausedWeek != null) LionTheme.colors.WarningText else LionTheme.colors.TextPrimary
                        else -> LionTheme.colors.Track
                    }
                    Box(Modifier.weight(1f).height(6.dp).clip(LionShapes.Pill).background(color))
                }
            }
        }
    }
}

/** Las fases, cada una con el ancho de lo que dura. La de ahora, entera; las demás, apagadas. */
@Composable
private fun PhaseSpans(phases: List<PhaseSpan>, now: Int, isPaused: Boolean) {
    Row(Modifier.fillMaxWidth().padding(start = LetterWidth), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        var before = 0
        phases.forEach { phase ->
            val isNow = now in before + 1..before + phase.weeks
            Column(Modifier.weight(phase.weeks.toFloat())) {
                Box(
                    Modifier.fillMaxWidth().height(4.dp).clip(LionShapes.Pill)
                        .background(if (isNow && isPaused) LionTheme.colors.WarningText else if (isNow || now == 0) LionTheme.colors.TextPrimary else LionTheme.colors.Track)
                )
                val focus = phaseFocusText(phase.focus)
                Text(phase.name.ifBlank { focus.orEmpty() }, Modifier.padding(top = LionSpace.x6), LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                focus?.takeIf { phase.name.isNotBlank() }?.let { Text(it, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
            before += phase.weeks
        }
    }
}

private val LetterWidth = 22.dp
private val NarrowestWeek = 52.dp

/**
 * Las semanas en columnas y los días que se entrena en filas, con el cuerpo de cada entreno. Lo hecho va en su color y lo que falta,
 * apagado; si [now] es 0, nada ha empezado y se ve todo en color. Con [onPoster] va en blanco, sobre un color vivo.
 */
@Composable
fun ProgramGrid(weeks: List<ProgramWeek>, now: Int, modifier: Modifier = Modifier, height: Dp = 64.dp, onPoster: Boolean = false, selected: Int? = null, onWeek: ((Int) -> Unit)? = null) {
    val days = (0..6).filter { day -> weeks.any { it.week.days[day] != null } }
    if (days.isEmpty()) return
    val ink = if (onPoster) LionTheme.colors.OnDark else LionTheme.colors.TextPrimary
    val head = LionSize.Medium
    Row(modifier.fillMaxWidth()) {
        Column(Modifier.width(LetterWidth)) {
            Spacer(Modifier.height(head))
            days.forEach { day ->
                val name = weekDayName(day)
                Box(Modifier.height(height + LionSpace.x4), contentAlignment = Alignment.CenterStart) {
                    Text(weekDayLetter(day), Modifier.semantics { contentDescription = name }, if (onPoster) ink else LionTheme.colors.TextSecondary, style = LionType.control.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
        BoxWithConstraints(Modifier.weight(1f)) {
            val column = maxOf(NarrowestWeek, maxWidth / weeks.size)
            val scroll = rememberScrollState()
            val step = with(LocalDensity.current) { column.toPx() }
            // Con muchas semanas no caben todas: se abre por la de ahora, con la anterior a la vista
            LaunchedEffect(now) { scroll.scrollTo(((now - 2).coerceAtLeast(0) * step).toInt()) }
            Row(Modifier.fadingHorizontalScroll(scroll)) {
                weeks.forEach { week -> WeekColumn(week, now, days, Modifier.width(column), head, height, ink, onPoster, week.number == (selected ?: now), onWeek) }
            }
        }
    }
}

@Composable
private fun WeekColumn(
    week: ProgramWeek, now: Int, days: List<Int>, modifier: Modifier, head: Dp, height: Dp, ink: Color, onPoster: Boolean, isMarked: Boolean, onWeek: ((Int) -> Unit)?
) {
    val done = week.week.done.count { it }
    val label = stringResource(R.string.program_week_done, week.number, done, week.week.trainingDays)
    Column(
        modifier.then(if (onWeek != null) Modifier.pressable({ onWeek(week.number) }) else Modifier).clearAndSetSemantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.height(head).width(LionSize.Large).padding(bottom = LionSpace.x2).clip(RoundedCornerShape(LionSpace.x14)).background(if (isMarked) ink else Color.Transparent), contentAlignment = Alignment.Center) {
            Text(
                week.number.toString(), style = LionType.figure.let { it.copy(lineHeight = it.fontSize) }, textAlign = TextAlign.Center,
                color = if (isMarked) (if (onPoster) LionTheme.colors.Ink else LionTheme.colors.Background) else if (onPoster || week.number <= now || now == 0) ink else LionTheme.colors.TextTertiary
            )
        }
        days.forEach { day ->
            val routine = week.week.days[day]
            val rest = now > 0 && !week.week.done[day]
            Box(Modifier.height(height + LionSpace.x4), contentAlignment = Alignment.Center) {
                when {
                    routine == null -> Box(Modifier.size(12.dp, 3.dp).clip(LionShapes.Pill).background(ink.copy(alpha = LionVeil.Light)))
                    onPoster -> RoutinePosterBody(routine, Modifier.height(height).alpha(if (rest) 0.45f else 1f))
                    routine.kind == RoutineKind.Other -> RoutineMedal(routine, size = LionSize.Small, resting = rest)
                    else -> RoutineMiniBody(routine, Modifier.height(height), resting = rest)
                }
            }
        }
    }
}

@Composable
private fun NextRow(next: Upcoming<RoutineLook>, planName: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    LionCell(modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x8), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoutineMedal(next.what, size = LionSize.Medium)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x10)) {
                Text("${daysAheadText(next.daysAhead)}, ${next.what.name}", style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (planName != null) Text(planName, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.padding(end = LionSpace.x6).size(LionIcon.Small))
        }
    }
}
