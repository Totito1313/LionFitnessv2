package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.ui.components.exercises.BothSides
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.tint
import com.schwarckstudio.lionfitness.ui.components.kit.LionBadge
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.training.components.color
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.setText
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weightText
import com.schwarckstudio.lionfitness.util.weightWord
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs

/** De un vistazo: los kilos en grande, cuánto más que la vez anterior y lo que se trabajó. Sin kilos, cuentan las series. */
@Composable
fun ReportHero(report: WorkoutReport, previous: WorkoutReport?, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    val look = remember(report) { report.toLook() }
    val hasKilos = report.volumeKg > 0
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(start = LionSpace.x20, end = LionSpace.x14, top = LionSpace.x16, bottom = LionSpace.x16)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(report.startTime.toLocalDate().text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() }, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = colors.TextSecondary)
                Text(if (hasKilos) report.volumeKg.localWeight(0) else report.workingSets.toString(), style = LionType.hero, color = colors.TextPrimary, maxLines = 1)
                Text(
                    if (hasKilos) stringResource(R.string.log_kilos_in, durationText(report.seconds), weightWord()) else pluralStringResource(R.plurals.log_sets_in, report.workingSets, durationText(report.seconds)), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary
                )
                val change = previous?.takeIf { hasKilos && it.volumeKg > 0 }?.let { report.volumeKg - it.volumeKg }
                if (change != null) LionTag(
                    if (abs(change) < 1) stringResource(R.string.report_same_volume) else stringResource(R.string.log_than_last, change.signedWeight(0)), Modifier.padding(top = LionSpace.x10), if (change >= 1) colors.PositiveText else if (change <= -1) colors.WarningText else colors.InfoText
                )
            }
            BothSides(look.shape, look.tint, Modifier.height(HeroBodies))
        }
    }
}

private val HeroBodies = 164.dp

/** Un ejercicio del entreno: sus kilos y cuánto cambió y, abierto, cada serie junto a la de la vez anterior. */
@Composable
fun ReportExercisePill(exercise: ExerciseReport, before: ExerciseReport?, beforeDay: LocalDate?, color: Color, opensFirst: Boolean, modifier: Modifier = Modifier, onOpen: () -> Unit) {
    var open by rememberSaveable(exercise.exerciseId) { mutableStateOf(opensFirst) }
    val colors = LionTheme.colors
    val change = before?.takeIf { it.volumeKg > 0 && exercise.volumeKg > 0 }?.let { exercise.volumeKg - it.volumeKg }?.takeIf { abs(it) >= 1 }
    LionPill(
        open, { open = !open }, modifier,
        header = {
            PillHeader(
                exercise.displayName(), pluralStringResource(R.plurals.train_sets_count, exercise.sets.size, exercise.sets.size), exercise.totalText(appLocale), change?.signedWeight(0), if ((change ?: 0.0) > 0) colors.PositiveText else colors.TextSecondary,
                leading = { LionBadge(if (exercise.record != null) "1" else null, color = colors.Gold) { ExerciseMark(exercise.displayName(), exercise.work, color, size = LionSize.Thumb) } }
            )
        }
    ) {
        Column(Modifier.fillMaxWidth().clip(LionShapes.Cell).background(colors.Cell).pressable(onOpen, scaleDown = LionTheme.tokens.motion.pressWide, onClickLabel = stringResource(R.string.log_open_exercise)).padding(horizontal = LionSpace.x14, vertical = LionSpace.x10)) {
            val locale = appLocale
            val hasEffort = exercise.sets.any { it.rpe != null }
            SetLine("", stringResource(R.string.log_today), beforeDay?.text("EEEd", locale)?.replace(".", "")?.replaceFirstChar { it.uppercase() }.orEmpty(), if (!hasEffort) "" else if (LocalEffortAsRir.current) "RIR" else "RPE", isHead = true)
            exercise.sets.forEachIndexed { index, set ->
                val type = set.type.takeIf { it != SetType.NORMAL }
                SetLine(
                    (index + 1).toString(), set.mark.text(locale), before?.sets?.getOrNull(index)?.mark?.text(locale).orEmpty(), set.rpe?.let { (if (LocalEffortAsRir.current) 10 - it else it).toDouble().localText(1) }.orEmpty(),
                    note = if (set.isPersonalRecord) stringResource(R.string.report_record).lowercase(locale) else if (type == SetType.WARMUP) stringResource(R.string.report_warmup) else type?.toDisplayName()?.lowercase(locale), color = if (set.isPersonalRecord) colors.GoldText else type?.color() ?: colors.TextPrimary,
                    isCounted = set.countedByWatch
                )
            }
        }
    }
}

@Composable
private fun SetLine(number: String, now: String, before: String, effort: String, isHead: Boolean = false, note: String? = null, color: Color = LionTheme.colors.TextPrimary, isCounted: Boolean = false) {
    val quiet = LionTheme.colors.TextSecondary
    val head = LionType.control.copy(fontWeight = FontWeight.Bold)
    Row(Modifier.fillMaxWidth().heightIn(min = if (isHead) LionSize.Dot else SetHeight).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Text(number, Modifier.width(LionSize.Small), quiet, style = head)
        Row(Modifier.weight(1.3f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Text(now, style = if (isHead) head else LionType.number.copy(fontWeight = FontWeight.Bold), color = if (isHead) quiet else color, maxLines = 1)
            if (isCounted) Icon(UiIcons.Watch, stringResource(R.string.set_counted_by_watch), Modifier.size(LionIcon.Small), LionTheme.colors.AccentText)
            if (note != null) Text(note, style = head, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(before, Modifier.weight(1f), quiet, style = if (isHead) head else LionType.secondary, maxLines = 1)
        Text(effort, Modifier.width(LionSize.Medium), if (isHead) quiet else LionTheme.colors.TextPrimary, style = if (isHead) head else LionType.number, textAlign = TextAlign.End, maxLines = 1)
    }
}

private val SetHeight = 36.dp

@Composable
fun ExerciseReport.displayName(): String = name ?: stringResource(R.string.report_unknown_exercise)

/** Todo lo hecho en un ejercicio: kilos movidos o, si no se mide en kilos, la distancia, el tiempo o las repeticiones. */
private fun ExerciseReport.totalText(locale: Locale): String {
    val marks = workingSets.map { it.mark }
    val seconds = marks.sumOf { it.seconds ?: 0 }
    return when {
        volumeKg > 0 -> volumeKg.weightText(locale, 0, grouping = true)
        seconds > 0 || marks.any { (it.meters ?: 0.0) > 0 } -> setText(locale, null, null, seconds, marks.sumOf { it.meters ?: 0.0 })
        marks.isNotEmpty() -> "${marks.sumOf { it.reps }} reps"
        else -> ""
    }
}
