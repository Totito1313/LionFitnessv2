package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.inBoth
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMiniBody
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.journal.MoodFace
import com.schwarckstudio.lionfitness.ui.components.journal.moodName
import com.schwarckstudio.lionfitness.ui.components.kit.GroupPiece
import com.schwarckstudio.lionfitness.ui.components.kit.LionBadge
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.distanceText
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weighed
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** Lo que se puede hacer con un entreno guardado. */
class LogActions(val onOpen: () -> Unit, val onRepeat: () -> Unit, val onEdit: () -> Unit, val onPhoto: () -> Unit, val onCopy: () -> Unit, val onShare: () -> Unit, val onDelete: () -> Unit)

/** Un entreno en una línea: qué se trabajó, cuándo y cuánto. Al tocarlo se abre y, si se mantiene pulsado, [onHold] recibe dónde está. [change], los kilos de más que la vez anterior. */
@Composable
fun WorkoutPill(report: WorkoutReport, change: Double?, mood: JournalEntryEntity?, open: Boolean, onToggle: () -> Unit, actions: LogActions, modifier: Modifier = Modifier, onHold: ((Rect) -> Unit)? = null) {
    var here by remember { mutableStateOf(Rect.Zero) }
    LionPill(
        open, onToggle, modifier.onGloballyPositioned { here = it.boundsInWindow() }, onHold = onHold?.let { hold -> { hold(here) } }, holdLabel = stringResource(R.string.content_desc_more),
        header = { WorkoutLine(report, change) }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            val look = remember(report) { report.toLook() }
            RoutineMiniBody(look, Modifier.height(BodyHeight))
            Column(Modifier.weight(1f)) {
                report.exercises.take(MostLines).forEach { ExerciseLine(it, look.color) }
                val left = report.exercises.size - MostLines
                if (left > 0) Text(pluralStringResource(R.plurals.log_more_exercises, left, left), Modifier.padding(vertical = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary)
                mood?.feeling?.let { feeling ->
                    Row(Modifier.heightIn(min = LineHeight), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                        MoodFace(feeling, size = LionSize.Small)
                        val pain = mood.pain?.let { stringResource(if (it == 0) R.string.log_no_pain else R.string.log_with_pain) }
                        Text(listOfNotNull(stringResource(moodName(feeling)), pain).joinToString(", "), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                    }
                }
            }
        }
        Row(Modifier.padding(top = LionSpace.x12), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            LionSplitButton(stringResource(R.string.log_repeat), actions.onRepeat, stringResource(R.string.content_desc_more), Modifier.weight(1f), UiIcons.Repeat, size = LionButtonSize.Medium, fill = true) { close ->
                LionDropdownMenuItem(stringResource(R.string.log_open), { close(); actions.onOpen() }, icon = UiIcons.ChevronRight)
                LionDropdownMenuItem(stringResource(R.string.log_edit), { close(); actions.onEdit() }, icon = UiIcons.Edit)
                LionDropdownMenuItem(stringResource(R.string.log_copy), { close(); actions.onCopy() }, icon = UiIcons.Copy)
            }
            LionButtonGroup(
                listOf(GroupPiece(actions.onPhoto, icon = UiIcons.Camera, description = stringResource(R.string.log_photo)), GroupPiece(actions.onShare, icon = UiIcons.Share, description = stringResource(R.string.common_share)), GroupPiece(actions.onOpen, icon = UiIcons.ChevronRight, description = stringResource(R.string.log_open)))
            )
        }
    }
}

private const val MostLines = 4
private val BodyHeight = 176.dp
private val LineHeight = 42.dp

/** El encabezado de un entreno: su dibujo con los récords que tuvo, cuándo fue y los kilos. */
@Composable
fun RowScope.WorkoutLine(report: WorkoutReport, change: Double?, leading: (@Composable () -> Unit)? = null) {
    val locale = appLocale
    val start = Instant.ofEpochMilli(report.startTime).atZone(ZoneId.systemDefault())
    val whenText = "${dayText(start.toLocalDate())}, ${start.toLocalTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))} · ${durationText(report.seconds)}"
    val meters = report.exercises.sumOf { one -> one.workingSets.sumOf { it.distance ?: 0.0 } }
    // En un día de correr, la carrera dice más que los kilos del calentamiento
    val value = if (meters > 0 && report.volumeKg < SomeKilos) distanceText(meters, locale) else if (report.volumeKg > 0) report.volumeKg.weighed(0) else pluralStringResource(R.plurals.train_sets_count, report.workingSets, report.workingSets)
    PillHeader(
        report.name, whenText, value, change?.takeIf { abs(it) >= 1 && report.volumeKg > 0 }?.signedWeight(0), if ((change ?: 0.0) > 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary,
        leading = leading ?: { LionBadge(report.records.size.takeIf { it > 0 }?.toString(), color = LionTheme.colors.Gold) { RoutineMedal(remember(report) { report.toLook() }) } }
    )
}

private const val SomeKilos = 500

@Composable
private fun ExerciseLine(exercise: ExerciseReport, color: Color) {
    Row(Modifier.fillMaxWidth().heightIn(min = LineHeight), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        ExerciseMark(exercise.displayName(), exercise.work, color, size = LionSize.Small)
        Text(exercise.displayName(), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        exercise.best?.let { Text(it.mark.text(), style = LionType.number, color = if (exercise.record != null) LionTheme.colors.GoldText else LionTheme.colors.TextPrimary, maxLines = 1) }
    }
}

/** «Hoy», «Ayer», «Lunes» en la última semana y «Vie 18» antes. */
@Composable
private fun dayText(day: LocalDate): String {
    val today = LocalDate.now()
    return when (ChronoUnit.DAYS.between(day, today)) {
        0L -> stringResource(R.string.home_today)
        1L -> stringResource(R.string.plans_yesterday)
        in 2L..6L -> day.dayOfWeek.getDisplayName(TextStyle.FULL, appLocale).replaceFirstChar { it.uppercase() }
        else -> day.text(if (day.year == today.year) "EEEd" else "dMMMy", appLocale).replace(".", "").replaceFirstChar { it.uppercase() }
    }
}

/** Dos entrenos uno junto a otro: los kilos, lo mejor de cada ejercicio que comparten y el tiempo. [now] es el más reciente. */
@Composable
fun WorkoutsTable(now: WorkoutReport, before: WorkoutReport, modifier: Modifier = Modifier) {
    val locale = appLocale
    val colors = LionTheme.colors
    LionCard(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(NameShare), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                if (now.name == before.name) RoutineMedal(remember(now) { now.toLook() }, size = LionSize.Small)
                Text(if (now.name == before.name) now.name else stringResource(R.string.log_compared), style = LionType.title, color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Head(before.startTime.toLocalDate().text("dMMM", locale).replace(".", ""), colors.TextSecondary)
            Head(now.startTime.toLocalDate().text("dMMM", locale).replace(".", ""), colors.TextPrimary)
            Spacer(Modifier.weight(ChangeShare))
        }
        if (now.volumeKg + before.volumeKg > 0) Line(
            stringResource(R.string.log_kilos_row), before.volumeKg.weighed(0), now.volumeKg.weighed(0), if (before.volumeKg > 0) (now.volumeKg - before.volumeKg) / before.volumeKg * 100 else null, "%"
        )
        inBoth(now, before).forEach { (one, other) ->
            Line(one.displayName(), other.best?.mark?.text(locale).orEmpty(), one.best?.mark?.text(locale).orEmpty(), one.best?.weight?.minus(other.best?.weight ?: 0.0)?.takeIf { one.measure == Measure.WEIGHT }, "")
        }
        Line(stringResource(R.string.log_sets_row), before.workingSets.toString(), now.workingSets.toString(), (now.workingSets - before.workingSets).toDouble(), "")
        Line(stringResource(R.string.log_time_row), durationText(before.seconds), durationText(now.seconds), null, "")
    }
}

private const val NameShare = 1.5f
private const val ChangeShare = 0.7f

@Composable
private fun RowScope.Head(text: String, color: Color) = Text(text, Modifier.weight(1f), color, style = LionType.control.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.End, maxLines = 1)

@Composable
private fun Line(name: String, before: String, now: String, change: Double?, unit: String) {
    val colors = LionTheme.colors
    Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Small).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(NameShare), colors.TextSecondary, style = LionType.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(before, Modifier.weight(1f), colors.TextSecondary, style = LionType.secondary, textAlign = TextAlign.End, maxLines = 1)
        Text(now, Modifier.weight(1f), colors.TextPrimary, style = LionType.secondary.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.End, maxLines = 1)
        Text(
            change?.takeIf { abs(it) >= 0.05 }?.let { it.signedText(if (unit == "%") 0 else 1) + if (unit.isEmpty()) "" else " $unit" }.orEmpty(), Modifier.weight(ChangeShare), if ((change ?: 0.0) >= 0) colors.PositiveText else colors.TextSecondary,
            style = LionType.control.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.End, maxLines = 1
        )
    }
}
