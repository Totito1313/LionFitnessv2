package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.Upcoming
import com.schwarckstudio.lionfitness.domain.model.PlanLead
import com.schwarckstudio.lionfitness.domain.model.PlanWeek
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WeeklyItem
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMiniBody
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.OpenArrow
import com.schwarckstudio.lionfitness.ui.components.kit.colors
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekDayName
import java.time.LocalDate
import kotlinx.coroutines.flow.filterNotNull

class WeeklyActions(val onOpen: () -> Unit, val onStart: (routineId: String) -> Unit, val onEdit: () -> Unit, val onOpenProgram: (id: String) -> Unit)

/** Un plan semanal en su lista: plegado, qué toca cada día y si llega a las metas; abierto, los cuerpos de la semana y lo siguiente que toca. [short] son los músculos que deja por debajo; null si aún no se sabe. */
@Composable
fun WeeklyCard(weekly: WeeklyItem, open: Boolean, onToggle: () -> Unit, actions: WeeklyActions, modifier: Modifier = Modifier, short: List<Muscle>? = null) {
    Column(modifier) {
        LionPill(open, onToggle, header = {
            Column(Modifier.weight(1f).padding(start = LionSpace.x8)) {
                PlanTitleRow(weekly.name, planSubtitle(weekly.week), open, weekly.isFavorite) { if (weekly.isActive) InUseTag() }
                if (!open) {
                    WeekMatrix(weekly.week, weekly.isActive, Modifier.padding(top = LionSpace.x10))
                    if (short != null && weekly.week.trainingDays > 0) VerdictLine(short, Modifier.padding(top = LionSpace.x10, bottom = LionSpace.x2))
                }
            }
        }) {
            WeekBodies(weekly.week, today = weekly.isActive)
            if (weekly.lead != null) LeadRow(weekly.lead, Modifier.padding(top = LionSpace.x12)) { actions.onOpenProgram(weekly.lead.id) }
            if (weekly.next != null) NextUp(weekly.next, Modifier.padding(top = LionSpace.x10))
            Spacer(Modifier.height(LionSpace.x12))
            PlanButtons(
                main = { size ->
                    if (weekly.next == null) LionButton(stringResource(R.string.plans_see_week), actions.onOpen, size)
                    else LionSplitButton(
                        startText(weekly.next.what.id, stringResource(if (weekly.next.daysAhead > 0) R.string.plans_start_early else R.string.plans_start)), { actions.onStart(weekly.next.what.id) },
                        stringResource(R.string.program_more), size, UiIcons.Play, fill = true
                    ) { close ->
                        // Cualquier otra de la semana: el plan sugiere, no obliga
                        weekly.week.days.filterNotNull().distinctBy { it.id }.filter { it.id != weekly.next.what.id }.forEach { other ->
                            LionDropdownMenuItem(stringResource(R.string.detail_start_today, other.name), { close(); actions.onStart(other.id) }, icon = UiIcons.Play)
                        }
                        LionDropdownMenuItem(stringResource(R.string.common_edit), { close(); actions.onEdit() }, icon = UiIcons.Edit)
                    }
                },
                openLabel = stringResource(R.string.plans_see_week), onOpen = actions.onOpen
            )
        }
    }
}

@Composable
fun planSubtitle(week: PlanWeek): String = listOfNotNull(
    pluralStringResource(R.plurals.plans_days, week.trainingDays, week.trainingDays), week.minutes.takeIf { it > 0 }?.let { durationText(it * 60L) }
).joinToString(" · ")

/** El nombre de un plan o de un programa, en grande, con su estado y la flecha. */
@Composable
fun PlanTitleRow(name: String, subtitle: String, open: Boolean, isFavorite: Boolean, tag: @Composable () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(name, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.section, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (isFavorite) Icon(UiIcons.HeartFilled, stringResource(R.string.plans_favorite), tint = LionTheme.colors.AccentRed, modifier = Modifier.size(LionIcon.Small))
            OpenArrow(open)
        }
        Row(Modifier.padding(top = LionSpace.x2), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(subtitle, Modifier.weight(1f), LionTheme.colors.TextSecondary, style = LionType.secondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            tag()
        }
    }
}

@Composable
fun InUseTag(text: String = stringResource(R.string.plans_in_use)) = LionTag(text, color = LionTheme.colors.PositiveText)

@Composable
fun PausedTag() = LionTag(stringResource(R.string.detail_run_paused), color = LionTheme.colors.WarningText)

/** La semana en una fila: cada día, el círculo de su rutina, con el color que tiene en toda la app, o un punto si es libre. */
@Composable
private fun WeekMatrix(week: PlanWeek, isActive: Boolean, modifier: Modifier = Modifier) {
    val now = LocalDate.now().dayOfWeek.value - 1
    Row(modifier.fillMaxWidth()) {
        week.days.forEachIndexed { day, routine ->
            val label = listOfNotNull(weekDayName(day), routine?.name ?: stringResource(R.string.plans_free_day), stringResource(R.string.plans_done).takeIf { week.done[day] }).joinToString(", ")
            Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = label }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                DayLetter(day, isActive && day == now, routine != null)
                Box(Modifier.size(LionSize.Small), contentAlignment = Alignment.Center) {
                    if (routine != null) RoutineMedal(routine, size = LionSize.Small, isDone = isActive && week.done[day])
                    else Box(Modifier.size(LionSpace.x6).clip(CircleShape).background(LionTheme.colors.Hairline))
                }
            }
        }
    }
}

@Composable
private fun DayLetter(day: Int, isNow: Boolean, isTraining: Boolean = true) {
    val colors = LionTheme.colors
    Box(Modifier.size(24.dp).clip(CircleShape).background(if (isNow) colors.TextPrimary else colors.TextPrimary.copy(alpha = 0f)), contentAlignment = Alignment.Center) {
        Text(weekDayLetter(day), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (isNow) colors.Background else if (isTraining) colors.TextPrimary else colors.TextSecondary)
    }
}

/** «Llega a todas tus metas» o qué le falta, sin abrirlo. */
@Composable
private fun VerdictLine(short: List<Muscle>, modifier: Modifier = Modifier) {
    val names = short.map { it.label.lowercase() }
    val text = when (names.size) {
        0 -> stringResource(R.string.plan_reaches_all)
        1 -> stringResource(R.string.plan_lacks_one, names[0])
        2 -> stringResource(R.string.plan_lacks_two, names[0], names[1])
        else -> pluralStringResource(R.plurals.plan_lacks_more, names.size - 1, names[0], names.size - 1)
    }
    Text(text, modifier, if (short.isEmpty()) LionTheme.colors.PositiveText else LionTheme.colors.WarningText, style = LionType.control.copy(fontWeight = FontWeight.SemiBold))
}

/** Los siete días con el cuerpo de cada uno. Con [today], lo que falta va sin color y el día de hoy, marcado. */
@Composable
fun WeekBodies(week: PlanWeek, today: Boolean, modifier: Modifier = Modifier, height: Dp = 96.dp) {
    val now = LocalDate.now().dayOfWeek.value - 1
    Row(modifier.fillMaxWidth()) {
        week.days.forEachIndexed { day, routine ->
            val isNow = today && day == now
            val label = listOfNotNull(weekDayName(day), routine?.name ?: stringResource(R.string.plans_free_day), stringResource(R.string.plans_done).takeIf { week.done[day] }).joinToString(", ")
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = label }, horizontalAlignment = Alignment.CenterHorizontally) {
                DayLetter(day, isNow)
                Box(Modifier.padding(vertical = LionSpace.x6).height(height), contentAlignment = Alignment.Center) {
                    when {
                        routine == null -> Box(Modifier.size(14.dp, 3.dp).clip(LionShapes.Pill).background(LionTheme.colors.Hairline))
                        routine.kind == RoutineKind.Other -> RoutineMedal(routine, size = LionSize.Small, resting = today && !week.done[day])
                        else -> RoutineMiniBody(routine, Modifier.height(height), resting = today && !week.done[day])
                    }
                }
                Text(
                    routine?.name?.shortName() ?: stringResource(R.string.plans_free_day), Modifier.padding(horizontal = 1.dp), if (routine != null) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary,
                    style = LionType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** «Empuje A» no cabe bajo un cuerpo: «Empuje» sí, y el día ya dice cuál es. */
private fun String.shortName(): String = if (length > 7) substringBefore(' ') else this

/** El programa que lleva este plan, y por qué semana va. */
@Composable
fun LeadRow(lead: PlanLead, modifier: Modifier = Modifier, onClick: () -> Unit) {
    LionCell(modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x10), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircle(UiIcons.Layers, color = LionTheme.colors.PositiveText, size = LionSize.Small)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x10)) {
                Text(lead.name, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(stringResource(R.string.plans_led_by, lead.week, lead.weeks), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
            Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.padding(end = LionSpace.x4).size(LionIcon.Small))
        }
    }
}

/** Lo siguiente que toca, con sus ejercicios. */
@Composable
private fun NextUp(next: Upcoming<RoutineLook>, modifier: Modifier = Modifier) {
    LionCell(modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x14, vertical = LionSpace.x12)) {
        Row(Modifier.padding(bottom = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
            Text("${daysAheadText(next.daysAhead)}, ${next.what.name}", Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (next.what.minutes > 0) Text("${next.what.minutes} min", style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        ExerciseLines(next.what)
    }
}
