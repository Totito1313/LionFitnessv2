package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.domain.model.ProgramWeek
import com.schwarckstudio.lionfitness.domain.model.WeeklyItem
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadioRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.OpenArrow
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.solid
import com.schwarckstudio.lionfitness.ui.components.routines.planSubtitle
import com.schwarckstudio.lionfitness.ui.screens.routines.ProgramPhaseUi
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightWords
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Los kilos de una semana de un programa: los que pide y los que se movieron. */
data class WeekKilos(val week: Int, val done: Double, val planned: Double)

/**
 * Una fase: de qué va, qué plan se sigue y sus semanas, cada una con lo hecho. La que esté [open] enseña sus días. [onToggle] la abre
 * o la cierra.
 */
@Composable
fun PhaseCard(
    phase: ProgramPhaseUi, item: ProgramItem, kilos: List<WeekKilos>, open: Int?, onToggle: (week: Int) -> Unit, onOpenPlan: (id: String) -> Unit, onOpenRoutine: (id: String) -> Unit, modifier: Modifier = Modifier
) {
    val colors = LionTheme.colors
    val weeks = item.weeks.filter { it.number in phase.weeks }
    LionCell(modifier.fillMaxWidth(), shape = LionShapes.Card, contentPadding = PaddingValues(LionSpace.x14)) {
        Row(Modifier.padding(horizontal = LionSpace.x4), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(phase.name, Modifier.weight(1f).semantics { heading() }, colors.TextPrimary, style = LionType.headline)
            Text(
                if (phase.weeks.first == phase.weeks.last) stringResource(R.string.program_week_single, phase.weeks.first) else stringResource(R.string.program_weeks_range, phase.weeks.first, phase.weeks.last),
                style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = colors.TextSecondary
            )
        }
        if (phase.focus.isNotBlank()) Text(phase.focus, Modifier.padding(horizontal = LionSpace.x4), colors.TextSecondary, style = LionType.secondary)
        if (phase.hasMore) PhaseExtras(phase, Modifier.padding(horizontal = LionSpace.x4, vertical = LionSpace.x6))
        weeks.forEachIndexed { index, week ->
            // El plan se nombra una vez, y otra solo si cambia de una semana a la siguiente
            if (index == 0 || weeks[index - 1].planId != week.planId) PlanPill(week, Modifier.padding(top = LionSpace.x10, bottom = LionSpace.x2), onOpenPlan)
            WeekLine(week, item, kilos.find { it.week == week.number }, open == week.number, { onToggle(week.number) }, onOpenRoutine)
        }
    }
}

@Composable
private fun PlanPill(week: ProgramWeek, modifier: Modifier, onOpen: (id: String) -> Unit) {
    val colors = LionTheme.colors
    if (week.planId == null) return Text(stringResource(R.string.program_week_free), modifier.padding(horizontal = LionSpace.x4), colors.TextSecondary, style = LionType.secondary)
    Row(
        modifier.fillMaxWidth().pressable({ onOpen(week.planId) }, scaleDown = LionTheme.tokens.motion.pressWide).solid(colors.CardBackground, LionShapes.Pill).heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x14),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)
    ) {
        Icon(UiIcons.Calendar, null, tint = colors.TextPrimary, modifier = Modifier.size(LionIcon.Row))
        Text(week.planName.orEmpty(), Modifier.weight(1f), colors.TextPrimary, style = LionType.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(UiIcons.ChevronRight, null, tint = colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
    }
}

@Composable
private fun WeekLine(week: ProgramWeek, item: ProgramItem, kilos: WeekKilos?, open: Boolean, onToggle: () -> Unit, onOpenRoutine: (id: String) -> Unit) {
    val colors = LionTheme.colors
    val now = item.pausedWeek ?: item.currentWeek
    val isNow = now > 0 && week.number == now
    val isRunning = item.isActive && isNow
    val view = remember { BringIntoViewRequester() }
    var wasOpen by remember { mutableStateOf(open) }
    // Al elegirla en el cartel puede quedar fuera de la pantalla
    LaunchedEffect(open) { if (open && !wasOpen) view.bringIntoView(); wasOpen = open }
    val state = stringResource(if (open) R.string.kit_open else R.string.kit_closed)
    Column(Modifier.fillMaxWidth().bringIntoViewRequester(view).then(if (open) Modifier.solid(colors.CardBackground, LionShapes.RowPill) else Modifier)) {
        Row(
            Modifier.fillMaxWidth().pressable(onToggle, scaleDown = LionTheme.tokens.motion.pressWide).semantics(mergeDescendants = true) { stateDescription = state }.heightIn(min = LionSize.Row).padding(LionSpace.x8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(LionSize.Medium).solid(if (isNow) colors.TextPrimary else if (open) colors.Cell else colors.CardBackground, CircleShape), contentAlignment = Alignment.Center) {
                Text(week.number.toString(), style = LionType.stat, color = if (isNow) colors.CardBackground else colors.TextPrimary)
            }
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x10)) {
                Text(item.datesOf(week.number)?.text() ?: stringResource(R.string.program_week_single, week.number), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary, maxLines = 1)
                val (text, color) = week.stateText(item, now, kilos)
                Text(text, style = LionType.secondary, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (open) OpenArrow(true, Modifier.padding(end = LionSpace.x4))
            else Row(horizontalArrangement = Arrangement.spacedBy(-LionSpace.x4)) {
                week.week.days.forEachIndexed { day, routine -> if (routine != null) RoutineMedal(routine, size = MedalSize, resting = now > 0 && !week.week.done[day], isDone = week.week.done[day]) }
            }
        }
        AnimatedVisibility(open) {
            if (week.planId != null) WeekRows(week.week, isNow = isRunning, onOpen = onOpenRoutine, Modifier.padding(start = LionSpace.x14, end = LionSpace.x14, bottom = LionSpace.x8), showRest = false)
        }
    }
}

private val MedalSize = 32.dp

/** «14 a 20 dic», o con los dos meses si cambia. En inglés el mes va delante: «Dec 14 to 20». */
@Composable
internal fun ClosedRange<LocalDate>.text(): String {
    val locale = appLocale
    val isSame = start.month == endInclusive.month
    val monthFirst = locale.language == "en"
    return stringResource(R.string.program_dates, start.text(if (isSame && !monthFirst) "d" else "dMMM", locale), endInclusive.text(if (isSame && monthFirst) "d" else "dMMM", locale))
}

/** Cómo va o cómo fue: «3 de 4, 8.295 kg», «Vas 2 de 4», «Empieza el lunes», «La última». */
@Composable
private fun ProgramWeek.stateText(item: ProgramItem, now: Int, kilos: WeekKilos?): Pair<String, Color> {
    val colors = LionTheme.colors
    val done = week.done.count { it }
    val planned = week.trainingDays
    val isLast = number == item.weeks.size
    return when {
        planned == 0 -> stringResource(R.string.program_week_rest) to colors.TextSecondary
        now == 0 || (number > now && !isLast && !(item.isActive && number == now + 1)) -> pluralStringResource(R.plurals.plans_days, planned, planned) to colors.TextSecondary
        number < now -> listOfNotNull(stringResource(R.string.week_going, done, planned), kilos?.done?.takeIf { it > 0 }?.let { it.weighed(0) }).joinToString(", ") to if (done >= planned) colors.PositiveText else colors.TextSecondary
        number == now -> stringResource(R.string.program_week_going, done, planned) to colors.TextSecondary
        item.isActive && number == now + 1 -> item.datesOf(number)?.let { ChronoUnit.DAYS.between(LocalDate.now(), it.start).toInt() }?.let { pluralStringResource(R.plurals.program_week_starts, it, it) }.orEmpty() to colors.TextSecondary
        else -> stringResource(R.string.program_week_last) to colors.TextSecondary
    }
}

private val KilosRoom = 84.dp
private val NarrowestWeek = 54.dp

/** Los kilos de cada semana, con una raya en los que pide el plan. Las que no han llegado van vacías. */
@Composable
fun ProgramKilos(weeks: List<WeekKilos>, now: Int, color: Color, modifier: Modifier = Modifier) {
    val most = weeks.maxOfOrNull { maxOf(it.done, it.planned) }?.takeIf { it > 0 } ?: return
    val colors = LionTheme.colors
    LionCell(modifier.fillMaxWidth(), shape = LionShapes.Card, contentPadding = PaddingValues(LionSpace.x16)) {
        Row(Modifier.padding(bottom = LionSpace.x10), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.program_kilos), Modifier.weight(1f).semantics { heading() }, colors.TextPrimary, style = LionType.title)
            if (weeks.any { it.planned > 0 }) Text(stringResource(R.string.program_kilos_note), style = LionType.secondary, color = colors.TextSecondary)
        }
        val wide = weeks.size > 5
        Row(Modifier.fillMaxWidth().then(if (wide) Modifier.fadingHorizontalScroll() else Modifier), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            weeks.forEach { week ->
                val label = stringResource(R.string.program_kilos_week, week.week, week.done.weightWords(), week.planned.localWeight(0))
                val dash = colors.TextPrimary.copy(alpha = LionVeil.Strong)
                Column(
                    (if (wide) Modifier.width(NarrowestWeek) else Modifier.weight(1f)).clearAndSetSemantics { contentDescription = label }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)
                ) {
                    Text(if (week.done > 0) week.done.localWeight(0) else "–", style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary, maxLines = 1, softWrap = false)
                    Box(
                        Modifier.fillMaxWidth().height(KilosRoom).clip(LionShapes.Tile).background(colors.TextPrimary.copy(alpha = LionVeil.Faint)).drawBehind {
                            val filled = size.height * (week.done / most).toFloat()
                            drawRect(color, Offset(0f, size.height - filled), size.copy(height = filled))
                            if (week.planned > 0) {
                                val y = (size.height * (1 - week.planned / most).toFloat()).coerceAtLeast(2.dp.toPx())
                                drawLine(dash, Offset(0f, y), Offset(size.width, y), 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
                            }
                        }
                    )
                    Text(week.week.toString(), style = LionType.control.copy(fontWeight = if (week.week == now) FontWeight.Bold else FontWeight.Medium), color = if (week.week == now) colors.TextPrimary else colors.TextSecondary)
                }
            }
        }
    }
}

/** Poner otro plan en una sola semana, de las que aún no han pasado. El resto del programa queda igual. */
@Composable
fun ChangeWeekSheet(item: ProgramItem, plans: List<WeeklyItem>, onChange: (week: Int, planId: String) -> Unit, onDismiss: () -> Unit) {
    val now = item.pausedWeek ?: item.currentWeek
    val open = item.weeks.map { it.number }.filter { it >= now }
    var week by rememberSaveable { mutableIntStateOf(open.firstOrNull { it > now } ?: open.lastOrNull() ?: 1) }
    val current = item.weeks.getOrNull(week - 1)?.planId
    var chosen by rememberSaveable(week) { mutableStateOf(current) }
    LionSheet(onDismiss, title = stringResource(R.string.program_change), subtitle = stringResource(R.string.program_change_note), scrolls = false) {
        Row(Modifier.fillMaxWidth().fadingHorizontalScroll().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            open.forEach { number -> LionChip(stringResource(R.string.program_week_single, number), number == week, { week = number }) }
        }
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll().padding(vertical = LionSpace.x10).selectableGroup()) {
            plans.forEach { plan -> LionRadioRow(plan.name, plan.id == chosen, { chosen = plan.id }, subtitle = planSubtitle(plan.week)) }
        }
        LionButton(stringResource(R.string.program_change_do, week), { chosen?.let { onChange(week, it) } }, Modifier.fillMaxWidth(), enabled = chosen != null && chosen != current)
    }
}
