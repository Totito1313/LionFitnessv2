package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineItem
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import java.time.DayOfWeek
import java.time.format.TextStyle

/** La tarjeta principal de Inicio: siempre dice qué hacer ahora, haya plan o no. */
@Composable
fun TodayCard(
    plan: TodayPlan?,
    hasRoutines: Boolean,
    onStart: (routineId: String) -> Unit,
    onFreeWorkout: () -> Unit,
    onOpenRoutines: () -> Unit,
    onCreateRoutine: () -> Unit,
    modifier: Modifier = Modifier
) {
    val routine = plan?.routine
    when {
        plan == null && hasRoutines -> HeroCard(
            eyebrow = stringResource(R.string.home_today), title = stringResource(R.string.home_free_title),
            text = stringResource(R.string.home_free_message), icon = UiIcons.Barbell, modifier = modifier
        ) {
            HeroButton(stringResource(R.string.home_choose_routine), UiIcons.Play, onOpenRoutines)
            HeroLink(stringResource(R.string.home_free_workout), onFreeWorkout)
        }
        plan == null -> HeroCard(
            eyebrow = stringResource(R.string.home_start), title = stringResource(R.string.home_first_title),
            text = stringResource(R.string.home_first_message), icon = UiIcons.Barbell, modifier = modifier
        ) {
            HeroButton(stringResource(R.string.plans_empty_routines_title), UiIcons.Plus, onCreateRoutine)
            HeroLink(stringResource(R.string.home_free_workout), onFreeWorkout)
        }
        routine != null && !plan.isDone -> HeroCard(
            eyebrow = "${stringResource(R.string.home_today)}  ·  ${plan.planName}", title = routine.name,
            text = routine.summary(), icon = UiIcons.Barbell, modifier = modifier
        ) {
            HeroButton(stringResource(R.string.detail_start_workout), UiIcons.Play) { onStart(routine.id) }
            plan.MissedLink(onStart)
        }
        else -> HeroCard(
            eyebrow = "${stringResource(R.string.home_today)}  ·  ${plan.planName}",
            title = stringResource(if (routine != null) R.string.home_done_title else R.string.home_rest_title),
            text = plan.nextWorkout() ?: stringResource(R.string.home_week_done),
            icon = if (routine != null) UiIcons.Check else UiIcons.Heart, modifier = modifier
        ) {
            val missed = plan.missed
            if (missed != null) plan.MissedLink(onStart, main = true)
            else HeroButton(stringResource(R.string.home_free_workout), UiIcons.Play, onFreeWorkout)
        }
    }
}

@Composable
private fun RoutineItem.summary(): String = listOfNotNull(
    pluralStringResource(R.plurals.detail_exercises, exercises, exercises),
    minutes.takeIf { it > 0 }?.let { "$it min" },
    muscles.take(2).joinToString(", ").ifBlank { null }
).joinToString("  ·  ")

/** "Mañana: Pierna A", "El jueves: Pierna A". */
@Composable
private fun TodayPlan.nextWorkout(): String? {
    val ahead = daysToNext ?: return null
    val name = routineIn(ahead)?.name ?: return null
    return if (ahead == 1) stringResource(R.string.home_next_tomorrow, name) else stringResource(R.string.home_next_day, dayName((today + ahead) % 7), name)
}

@Composable
private fun dayName(index: Int): String = DayOfWeek.of(index + 1).getDisplayName(TextStyle.FULL, appLocale)

/** Lo que quedó sin hacer esta semana se puede recuperar hoy. */
@Composable
private fun TodayPlan.MissedLink(onStart: (String) -> Unit, main: Boolean = false) {
    val day = missed ?: return
    val routine = days[day] ?: return
    if (main) HeroButton(stringResource(R.string.home_missed, dayName(day)), UiIcons.Undo) { onStart(routine.id) }
    else HeroLink(stringResource(R.string.home_missed_named, dayName(day), routine.name)) { onStart(routine.id) }
}

@Composable
private fun HeroCard(
    eyebrow: String,
    title: String,
    text: String,
    icon: ImageVector,
    modifier: Modifier,
    actions: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier.fillMaxWidth().clip(LionShapes.Card)
            .background(Brush.linearGradient(listOf(LionTheme.colors.HeroStart, LionTheme.colors.HeroEnd)))
    ) {
        Icon(
            icon, null, tint = Color.White.copy(alpha = 0.10f),
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 38.dp, y = (-22).dp).size(190.dp).rotate(-18f)
        )
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                eyebrow, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = Color.White.copy(alpha = 0.88f),
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = 60.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(title, style = LionType.display(34.sp, 40.sp), color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text(text, style = LionType.body, color = Color.White.copy(alpha = 0.92f))
            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), content = actions)
        }
    }
}

@Composable
private fun HeroButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(52.dp).pressable(onClick).clip(LionShapes.Pill).background(Color.White),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color.Black, modifier = Modifier.size(17.dp))
        Text(text, Modifier.padding(start = 8.dp), style = LionType.title, color = Color.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HeroLink(text: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 44.dp).pressable(onClick), contentAlignment = Alignment.Center) {
        Text(
            text, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}
