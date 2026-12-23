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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionGradients
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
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
    /** Null si la app no hace rutinas: se apaga en Administración. */
    onRecommend: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val routine = plan?.routine
    when {
        plan == null && hasRoutines -> HeroCard(
            eyebrow = stringResource(R.string.home_today), title = stringResource(R.string.home_free_title),
            text = stringResource(R.string.home_free_message), icon = UiIcons.Barbell, modifier = modifier
        ) {
            HeroButton(stringResource(R.string.home_choose_routine), UiIcons.Play, onOpenRoutines)
            if (onRecommend != null) HeroLink(stringResource(R.string.recommend_make), onRecommend)
            HeroLink(stringResource(R.string.home_free_workout), onFreeWorkout)
        }
        plan == null -> HeroCard(
            eyebrow = stringResource(R.string.home_start), title = stringResource(R.string.home_first_title),
            text = stringResource(R.string.home_first_message), icon = UiIcons.Barbell, modifier = modifier
        ) {
            HeroButton(stringResource(R.string.plans_empty_routines_title), UiIcons.Plus, onCreateRoutine)
            if (onRecommend != null) HeroLink(stringResource(R.string.recommend_make), onRecommend)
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
private fun RoutineLook.summary(): String = listOfNotNull(
    pluralStringResource(R.plurals.detail_exercises, exercises.size, exercises.size),
    minutes.takeIf { it > 0 }?.let { "$it min" },
    mainMuscles.take(2).joinToString(", ") { (muscle) -> muscle.label }.ifBlank { null }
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
            .background(LionGradients.Aqua.diagonal)
    ) {
        Icon(
            icon, null, tint = LionTheme.colors.OnDark.copy(alpha = 0.10f),
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 38.dp, y = (-22).dp).size(190.dp).rotate(-18f)
        )
        Column(Modifier.fillMaxWidth().padding(LionSpace.x20)) {
            Text(
                eyebrow, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.OnDark.copy(alpha = 0.88f),
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = LionSpace.x40 + LionSpace.x20)
            )
            Spacer(Modifier.height(LionSpace.x6))
            Text(title, style = LionType.headline, color = LionTheme.colors.OnDark, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(LionSpace.x6))
            Text(text, style = LionType.body, color = LionTheme.colors.OnDark.copy(alpha = 0.92f))
            Spacer(Modifier.height(LionSpace.x20))
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4), content = actions)
        }
    }
}

@Composable
private fun HeroButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(52.dp).pressable(onClick).clip(LionShapes.Pill).background(LionTheme.colors.OnDark),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = LionTheme.colors.Ink, modifier = Modifier.size(LionIcon.Small))
        Text(text, Modifier.padding(start = LionSpace.x8), style = LionType.title, color = LionTheme.colors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HeroLink(text: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = LionSpace.touch).pressable(onClick), contentAlignment = Alignment.Center) {
        Text(
            text, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.OnDark, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}
