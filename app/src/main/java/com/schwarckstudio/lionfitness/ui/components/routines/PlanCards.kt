package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIcon
import com.schwarckstudio.lionfitness.ui.screens.routines.PlanItem
import com.schwarckstudio.lionfitness.ui.screens.routines.ProgramItem
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineItem
import com.schwarckstudio.lionfitness.ui.screens.routines.WeeklyItem
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.weekDayLetter

/** Una rutina en la lista: tocarla la abre, el botón la empieza. */
@Composable
fun RoutineCard(routine: RoutineItem, onClick: () -> Unit, onStart: () -> Unit, modifier: Modifier = Modifier) {
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16), onClick = onClick) {
        PlanHeader(
            item = routine,
            fallbackIcon = UiIcons.Barbell,
            subtitle = listOfNotNull(
                pluralStringResource(R.plurals.detail_exercises, routine.exercises, routine.exercises),
                routine.minutes.takeIf { it > 0 }?.let { "$it min" }
            ).joinToString("  ·  "),
            detail = listOfNotNull(
                stringResource(if (routine.isToday) R.string.home_today else R.string.plans_in_use).takeIf { routine.isActive },
                routine.muscles.take(3).joinToString(", ").ifBlank { null }
            ).joinToString("  ·  ")
        ) {
            if (routine.exercises > 0) {
                LionIconButton(
                    UiIcons.Play, stringResource(R.string.detail_start_today, routine.name), onStart,
                    background = LionTheme.colors.Primary, tint = LionTheme.colors.OnPrimary
                )
            }
        }
    }
}

/** Un plan semanal: qué días se entrena. Si está en uso, además, qué toca hoy. */
@Composable
fun WeeklyCard(weekly: WeeklyItem, today: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val days = weekly.days.count { it != null }
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16), onClick = onClick) {
        PlanHeader(
            item = weekly,
            fallbackIcon = UiIcons.Calendar,
            subtitle = "${pluralStringResource(R.plurals.plans_days, days, days)}  ·  ${weekly.difficulty.label}",
            detail = if (weekly.isActive) listOfNotNull(
                weekly.days[today]?.let { stringResource(R.string.plans_today, it) } ?: stringResource(R.string.detail_rest_today), weekly.program
            ).joinToString("  ·  ") else ""
        ) { if (weekly.isActive) InUseTag() }
        Spacer(Modifier.height(LionSpace.x12))
        PlanDays(weekly.days, if (weekly.isActive) today else -1)
    }
}

/** Los siete días del plan; llenos los de entrenamiento. El subtítulo ya dice cuántos son. */
@Composable
fun PlanDays(days: List<String?>, today: Int, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        days.forEachIndexed { index, routine ->
            val isToday = index == today
            Box(
                Modifier.weight(1f).height(34.dp).clip(LionShapes.Field).background(
                    when {
                        isToday && routine != null -> LionTheme.colors.Primary
                        routine != null -> LionTheme.colors.Neutral
                        else -> LionTheme.colors.Cell.copy(alpha = 0.03f)
                    }
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    weekDayLetter(index),
                    style = LionType.label.copy(fontWeight = if (routine != null) FontWeight.Bold else FontWeight.Medium),
                    color = when {
                        isToday && routine != null -> LionTheme.colors.OnPrimary
                        routine != null -> LionTheme.colors.TextPrimary
                        else -> LionTheme.colors.TextTertiary
                    }
                )
            }
        }
    }
}

/** Un programa: cuánto dura, en qué semana va y cómo se reparten sus fases. */
@Composable
fun ProgramCard(program: ProgramItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16), onClick = onClick) {
        PlanHeader(
            item = program,
            fallbackIcon = UiIcons.Layers,
            subtitle = "${pluralStringResource(R.plurals.detail_weeks, program.weeks, program.weeks)}  ·  ${program.difficulty.label}",
            detail = (program.pausedWeek ?: program.currentWeek.takeIf { it > 0 })?.let { stringResource(R.string.detail_week_of, it, program.weeks) }
                ?: program.phases.joinToString(" → ") { it.first }
        ) {
            if (program.isActive) InUseTag()
            else if (program.pausedWeek != null) LionTag(stringResource(R.string.detail_run_paused), color = LionTheme.colors.WarningText)
        }
        if (program.phases.isNotEmpty()) {
            Spacer(Modifier.height(LionSpace.x14))
            // Cada fase ocupa lo que dura; se llena según las semanas ya hechas
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                var before = 0
                program.phases.forEach { (_, weeks) ->
                    LionProgressBar(
                        progress = (((program.pausedWeek ?: program.currentWeek) - before) / weeks.toFloat()).coerceIn(0f, 1f),
                        modifier = Modifier.weight(weeks.toFloat()),
                        color = LionTheme.colors.AccentPurple,
                        height = 7.dp
                    )
                    before += weeks
                }
            }
            Spacer(Modifier.height(LionSpace.x4))
        }
    }
}

@Composable
private fun InUseTag() = LionTag(stringResource(R.string.plans_in_use), color = LionTheme.colors.PositiveText)

@Composable
private fun PlanHeader(
    item: PlanItem,
    fallbackIcon: ImageVector,
    subtitle: String,
    detail: String,
    trailing: @Composable RowScope.() -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(LionSize.Tile).clip(LionShapes.Tile).background(LionTheme.colors.Cell), contentAlignment = Alignment.Center) {
            PlanIcon(item.iconKey, fallbackIcon)
        }
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Text(
                    item.name, style = LionType.title, color = LionTheme.colors.TextPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
                )
                if (item.isFavorite) {
                    Icon(UiIcons.HeartFilled, stringResource(R.string.plans_favorite), tint = LionTheme.colors.AccentRed, modifier = Modifier.size(LionIcon.Tiny))
                }
            }
            Text(subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (detail.isNotBlank()) {
                Text(
                    detail, style = LionType.secondary.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextTertiary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing()
    }
}
