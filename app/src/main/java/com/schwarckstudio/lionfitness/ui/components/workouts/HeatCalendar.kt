package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.HEAT_LEVELS
import com.schwarckstudio.lionfitness.domain.logic.HeatBy
import com.schwarckstudio.lionfitness.domain.logic.dayHeat
import com.schwarckstudio.lionfitness.domain.logic.repsLeft
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMiniBody
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.routines.creation.dayLetter
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.launch

/**
 * El mes, con cada día teñido por lo que pesó: por kilos o por esfuerzo. Se pasa de mes deslizando. Abierto, [open], cada día enseña
 * además los músculos que se trabajaron. [planned]: los que el plan reserva y aún no han llegado. Sin esfuerzo apuntado, solo por kilos.
 */
@Composable
fun HeatCalendar(
    days: Map<LocalDate, List<WorkoutReport>>, today: LocalDate, planned: Map<LocalDate, RoutineLook>, by: HeatBy, onBy: (HeatBy) -> Unit, open: Boolean, onOpen: (Boolean) -> Unit, onDay: (LocalDate) -> Unit, modifier: Modifier = Modifier
) {
    val colors = LionTheme.colors
    val scope = rememberCoroutineScope()
    val first = remember(days.keys) { YearMonth.from(days.keys.minOrNull() ?: today) }
    val now = YearMonth.from(today)
    val count = ChronoUnit.MONTHS.between(first, now).toInt() + 1
    val pager = rememberPagerState(count - 1) { count }
    val month = first.plusMonths(pager.currentPage.toLong())
    val hasEffort = remember(days) { days.values.any { reports -> reports.any { it.repsLeft != null } } }
    val shown = if (hasEffort) by else HeatBy.Volume
    val kilos = days.filterKeys { YearMonth.from(it) == month }.values.sumOf { reports -> reports.sumOf { it.volumeKg } }
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x14)) {
        Row(Modifier.padding(start = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(month.atDay(1).text(if (month.year == today.year) "LLLL" else "LLLLy", appLocale).replaceFirstChar { it.uppercase() }, style = LionType.title, color = colors.TextPrimary)
                Text(stringResource(R.string.log_kilos, kilos.localText(0)), style = LionType.secondary, color = colors.TextSecondary)
            }
            if (hasEffort) LionTabs(listOf(stringResource(R.string.log_volume), if (LocalEffortAsRir.current) "RIR" else "RPE"), shown.ordinal, { onBy(HeatBy.entries[it]) }, Modifier.width(TabsWidth))
        }
        Row(Modifier.padding(top = LionSpace.x10, bottom = LionSpace.x6)) {
            repeat(7) { Text(dayLetter(it), Modifier.weight(1f), colors.TextSecondary, style = LionType.control, textAlign = TextAlign.Center) }
        }
        HorizontalPager(pager, Modifier.fillMaxWidth().animateContentSize(), verticalAlignment = Alignment.Top, pageSpacing = LionSpace.x14, flingBehavior = lionPagerFling(pager)) { page -> Month(first.plusMonths(page.toLong()), days, today, planned, shown, open, onDay) }
        Row(Modifier.padding(top = LionSpace.x10, start = LionSpace.x4), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Text(stringResource(if (shown == HeatBy.Volume) R.string.log_less else R.string.log_easy), style = LionType.control, color = colors.TextSecondary)
            (1..HEAT_LEVELS).forEach { Box(Modifier.size(LionSpace.x12).clip(CircleShape).background(heatColor(it))) }
            Text(stringResource(if (shown == HeatBy.Volume) R.string.log_more else R.string.log_hard), style = LionType.control, color = colors.TextSecondary)
            Spacer(Modifier.weight(1f))
            if (pager.currentPage < count - 1) LionButton(stringResource(R.string.home_today), { scope.launch { pager.animateScrollToPage(count - 1) } }, style = LionButtonStyle.Ghost, size = LionButtonSize.Small)
            LionButton(stringResource(if (open) R.string.log_see_less else R.string.log_see_muscles), { onOpen(!open) }, style = LionButtonStyle.Secondary, size = LionButtonSize.Small, icon = if (open) UiIcons.ArrowUp else UiIcons.ArrowDown)
        }
    }
}

private val TabsWidth = 150.dp
private val DayHeight = 28.dp
private val OpenDayHeight = 22.dp
private val BodyHeight = 58.dp

@Composable
@ReadOnlyComposable
private fun heatColor(level: Int): Color = with(LionTheme.colors) { listOf(HeatLevel1, HeatLevel2, HeatLevel3, HeatLevel4)[(level - 1).coerceIn(0, 3)] }

@Composable
private fun Month(month: YearMonth, days: Map<LocalDate, List<WorkoutReport>>, today: LocalDate, planned: Map<LocalDate, RoutineLook>, by: HeatBy, open: Boolean, onDay: (LocalDate) -> Unit) {
    val mine = remember(days, month) { days.filterKeys { YearMonth.from(it) == month } }
    val heat = remember(mine, by) { dayHeat(mine, by) }
    val start = month.atDay(1).weekStart()
    val weeks = (ChronoUnit.DAYS.between(start, month.atEndOfMonth()).toInt() / 7) + 1
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        repeat(weeks) { week ->
            // Una semana sin nada que enseñar no guarda sitio para los cuerpos
            val hasBodies = open && (0L..6L).any { start.plusDays(week * 7L + it).let { day -> day in mine || (day in planned && YearMonth.from(day) == month) } }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                repeat(7) { column ->
                    val day = start.plusDays(week * 7L + column)
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (YearMonth.from(day) == month) Day(day, mine[day], heat[day], planned[day], today, open, hasBodies, onDay) else Spacer(Modifier.height(DayHeight))
                    }
                }
            }
        }
    }
}

@Composable
private fun Day(day: LocalDate, reports: List<WorkoutReport>?, level: Int?, plan: RoutineLook?, today: LocalDate, open: Boolean, hasBodies: Boolean, onDay: (LocalDate) -> Unit) {
    val colors = LionTheme.colors
    val back = if (level != null) heatColor(level) else if (open) colors.Cell.copy(alpha = 0f) else colors.Cell
    val isToday = day == today
    val said = listOfNotNull(day.text("EEEEdMMMM", appLocale), reports?.joinToString(", ") { it.name } ?: plan?.name).joinToString(", ")
    Box(
        (if (reports != null) Modifier.pressable({ onDay(day) }) else Modifier).fillMaxWidth().height(if (open) OpenDayHeight else DayHeight).clip(LionShapes.Pill).background(if (isToday && open) colors.TextPrimary else back)
            .then(if (isToday) Modifier.border(2.dp, colors.TextPrimary, LionShapes.Pill) else if (plan != null) Modifier.border(1.5.dp, colors.TextTertiary, LionShapes.Pill) else Modifier).semantics { contentDescription = said },
        contentAlignment = Alignment.Center
    ) {
        Text(
            day.dayOfMonth.toString(), Modifier.clearAndSetSemantics {}, style = LionType.control.copy(fontWeight = if (level != null || isToday) FontWeight.Bold else FontWeight.Medium),
            color = if (isToday && open) colors.Background else if (level != null) contentColorOn(heatColor(level)) else colors.TextSecondary
        )
    }
    if (hasBodies) Box(Modifier.height(BodyHeight), contentAlignment = Alignment.Center) {
        val look = remember(reports) { reports?.maxByOrNull { it.workingSets }?.toLook() } ?: plan
        if (look != null) RoutineMiniBody(look, Modifier.height(BodyHeight - LionSpace.x4), resting = reports == null)
    }
}
