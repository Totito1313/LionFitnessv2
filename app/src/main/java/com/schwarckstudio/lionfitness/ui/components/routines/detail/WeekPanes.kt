package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.PlanWeek
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.DoneBadge
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.KeepPoster
import com.schwarckstudio.lionfitness.ui.components.routines.daysAheadText
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekDayName
import java.time.LocalDate

private const val RestWidth = 0.6f

/** La semana como un vitral: cada día de entrenar es un panel del color de su rutina con lo que trabaja, y los libres, una rendija. */
@Composable
fun WeekPanes(week: PlanWeek, isActive: Boolean, onOpen: (routineId: String) -> Unit, modifier: Modifier = Modifier, height: Dp = 232.dp) {
    val today = LocalDate.now().dayOfWeek.value - 1
    Row(modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        week.days.forEachIndexed { day, routine ->
            val isNow = isActive && day == today
            routine?.let { KeepPoster(it) }
            val label = listOfNotNull(weekDayName(day), routine?.name ?: stringResource(R.string.plans_free_day), stringResource(R.string.plans_done).takeIf { week.done[day] }).joinToString(", ")
            Box(
                Modifier.weight(if (routine != null) 1f else RestWidth).fillMaxHeight()
                    .then(if (routine != null) Modifier.pressable({ onOpen(routine.id) }) else Modifier)
                    .then(if (routine != null) Modifier.poster(routine.color, LionShapes.Card) else Modifier.clip(LionShapes.Card).background(LionTheme.colors.Cell)).semantics(mergeDescendants = true) { contentDescription = label }
            ) {
                if (routine != null && routine.kind != RoutineKind.Other) BodyPoster(routine.shape, height * 1.02f, kind = routine.kind, focusY = 1f, headroom = LionSpace.x28, tone = routine.color)
                else if (routine != null) Icon(UiIcons.Heart, null, tint = LionTheme.colors.OnDark, modifier = Modifier.align(Alignment.Center).size(LionIcon.Large))
                val ink = if (routine != null) LionTheme.colors.OnDark else LionTheme.colors.TextSecondary
                Box(
                    Modifier.align(Alignment.TopCenter).padding(top = LionSpace.x6).size(22.dp).clip(CircleShape).background(if (isNow) (if (routine != null) LionTheme.colors.OnDark else LionTheme.colors.TextPrimary) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        weekDayLetter(day), style = LionType.control.copy(fontWeight = FontWeight.Bold),
                        color = if (!isNow) ink else if (routine != null) LionTheme.colors.Ink else LionTheme.colors.Background
                    )
                }
                if (week.done[day]) DoneBadge(Modifier.align(Alignment.BottomCenter).padding(bottom = LionSpace.x8), size = 22.dp, ring = Color.Transparent)
            }
        }
    }
}


/** Los días de una semana en filas: qué toca, con qué ejercicios y si ya está hecho. */
@Composable
fun WeekRows(week: PlanWeek, isNow: Boolean, onOpen: (routineId: String) -> Unit, modifier: Modifier = Modifier, showRest: Boolean = true) {
    val today = LocalDate.now().dayOfWeek.value - 1
    Column(modifier) {
        week.days.forEachIndexed { day, routine ->
            if (routine == null && !showRest) return@forEachIndexed
            routine?.let { KeepPoster(it) }
            val isToday = isNow && day == today
            Row(
                Modifier.fillMaxWidth().then(if (routine != null) Modifier.pressable({ onOpen(routine.id) }, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier)
                    .heightIn(min = if (routine != null) LionSize.Row else LionSize.Small).padding(vertical = LionSpace.x4),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val name = weekDayName(day)
                Text(
                    weekDayLetter(day), Modifier.width(LionSpace.x24).semantics { contentDescription = name }, if (isToday) LionTheme.colors.AccentText else LionTheme.colors.TextSecondary,
                    style = LionType.control.copy(fontWeight = FontWeight.Bold)
                )
                if (routine == null) {
                    Text(
                        stringResource(if (isToday) R.string.home_rest_title else R.string.weekly_routine_rest_day), style = LionType.body,
                        color = if (isToday) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
                    )
                    return@Row
                }
                RoutineMedal(routine, size = LionSize.Thumb, resting = isNow && !week.done[day], isDone = week.done[day])
                Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                    Text(routine.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(routine.exercises.joinToString(", ") { it.name }, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                val done = week.done[day]
                Text(
                    when {
                        done -> stringResource(R.string.plans_done)
                        isNow && day >= today -> daysAheadText(day - today)
                        isNow -> stringResource(R.string.plans_pending)
                        else -> routine.minutes.takeIf { it > 0 }?.let { "$it min" }.orEmpty()
                    },
                    style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = if (done) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary
                )
            }
        }
    }
}
