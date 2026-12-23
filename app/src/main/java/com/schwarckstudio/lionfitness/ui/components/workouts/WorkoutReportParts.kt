package com.schwarckstudio.lionfitness.ui.components.workouts

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.training.components.color
import com.schwarckstudio.lionfitness.ui.screens.training.components.effortText
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.setText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText
import java.util.Locale
import kotlin.math.abs

/** Tiempo, volumen y series: lo que resume cualquier entrenamiento. */
@Composable
fun ReportStats(report: WorkoutReport, modifier: Modifier = Modifier) {
    val color = LionTheme.colors.CardBackground
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        StatCell(stringResource(R.string.report_time), (report.seconds / 60).toString(), Modifier.weight(1f), "min", UiIcons.Clock, color = color)
        StatCell(stringResource(R.string.report_volume), report.volumeKg.localText(0), Modifier.weight(1.25f), "kg", UiIcons.Weight, color = color)
        StatCell(stringResource(R.string.report_sets), report.workingSets.toString(), Modifier.weight(1f), icon = UiIcons.Layers, color = color)
    }
}

/** Cómo salió frente a la última vez que se hizo la misma rutina. */
@Composable
fun ReportComparison(report: WorkoutReport, previous: WorkoutReport, modifier: Modifier = Modifier) {
    val delta = report.volumeKg - previous.volumeKg
    val color = when {
        delta > 0.5 -> LionTheme.colors.PositiveText
        delta < -0.5 -> LionTheme.colors.WarningText
        else -> LionTheme.colors.InfoText
    }
    LionCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircle(UiIcons.Trend, color = color, size = LionSize.Large)
            Column(Modifier.weight(1f).padding(start = LionSpace.x12)) {
                Text(
                    text = when {
                        delta > 0.5 -> stringResource(R.string.report_more_volume, abs(delta).localText(0))
                        delta < -0.5 -> stringResource(R.string.report_less_volume, abs(delta).localText(0))
                        else -> stringResource(R.string.report_same_volume)
                    },
                    style = LionType.title,
                    color = LionTheme.colors.TextPrimary
                )
                Text(
                    stringResource(R.string.report_previous, previous.volumeKg.localText(0), previous.workingSets),
                    style = LionType.secondary, color = LionTheme.colors.TextSecondary
                )
            }
        }
    }
}

/** Los récords del día, uno por ejercicio. */
@Composable
fun ReportRecords(records: List<ExerciseReport>, modifier: Modifier = Modifier) {
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x8)) {
        records.forEachIndexed { index, exercise ->
            if (index > 0) Hairline()
            Row(
                Modifier.fillMaxWidth().heightIn(min = LionSize.Row).semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconCircle(UiIcons.Trophy, color = LionTheme.colors.GoldText, size = LionSize.Medium, background = LionTheme.colors.Gold.copy(alpha = 0.18f))
                Text(
                    exercise.displayName(), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(horizontal = LionSpace.x12)
                )
                exercise.record?.let {
                    Text(it.mark.text(), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.GoldText)
                }
            }
        }
    }
}

/** Un ejercicio del entrenamiento con todas sus series. */
@Composable
fun ReportExerciseCard(exercise: ExerciseReport, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(start = LionSpace.x16, end = LionSpace.x16, top = LionSpace.x12, bottom = LionSpace.x8)) {
        Row(
            Modifier.fillMaxWidth().then(if (onClick != null) Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseThumb(exercise.gifUrl, exercise.localMediaPath, exercise.target, size = LionSize.Thumb, work = exercise.work)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(
                    exercise.displayName(), style = LionType.title, color = LionTheme.colors.TextPrimary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    listOf(exercise.muscle.label, exercise.totalText(appLocale)).filter { it.isNotEmpty() }.joinToString("  ·  "),
                    style = LionType.secondary, color = LionTheme.colors.TextSecondary
                )
            }
            if (onClick != null) Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Medium))
        }
        Spacer(Modifier.height(LionSpace.x8))
        exercise.sets.forEachIndexed { index, set ->
            Hairline()
            SetRow(index + 1, set)
        }
    }
}

@Composable
private fun SetRow(number: Int, set: WorkoutSetEntity) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = LionSpace.touch).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        Text(
            number.toString(), style = LionType.number, color = LionTheme.colors.TextTertiary,
            textAlign = TextAlign.Center, modifier = Modifier.width(24.dp)
        )
        Text(
            set.mark.text(),
            style = LionType.body.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
            color = LionTheme.colors.TextPrimary,
            modifier = Modifier.weight(1f).padding(start = LionSpace.x6)
        )
        if (set.isPersonalRecord) {
            LionTag(stringResource(R.string.report_record), color = LionTheme.colors.GoldText, icon = UiIcons.Trophy, background = LionTheme.colors.Gold.copy(alpha = 0.18f))
        } else if (set.type != SetType.NORMAL) LionTag(set.type.toDisplayName(), color = set.type.color())
        set.rpe?.let { LionTag(effortText(it)) }
    }
}

@Composable
fun ExerciseReport.displayName(): String = name ?: stringResource(R.string.report_unknown_exercise)

/** Todo lo hecho en un ejercicio: kilos movidos o, si no se mide en kilos, la distancia, el tiempo o las repeticiones. */
private fun ExerciseReport.totalText(locale: Locale): String {
    val marks = workingSets.map { it.mark }
    val seconds = marks.sumOf { it.seconds ?: 0 }
    return when {
        volumeKg > 0 -> "${volumeKg.toLocalText(locale, 0, grouping = true)} kg"
        seconds > 0 || marks.any { (it.meters ?: 0.0) > 0 } -> setText(locale, null, null, seconds, marks.sumOf { it.meters ?: 0.0 })
        marks.isNotEmpty() -> "${marks.sumOf { it.reps }} reps"
        else -> ""
    }
}

/** "Pecho, Hombros y 1 más" no cabe en una fila: con los dos principales basta. */
fun WorkoutReport.mainMuscles(): String = muscles.keys.take(2).joinToString(", ") { it.label }

/** Abre el menú de compartir del teléfono con el entrenamiento en texto. */
fun Context.shareWorkout(report: WorkoutReport, locale: Locale) {
    val lines = buildList {
        add("${report.name} · LionFitness")
        add(
            listOf(
                durationText(report.seconds),
                "${report.volumeKg.toLocalText(locale, 0, grouping = true)} kg",
                resources.getQuantityString(R.plurals.train_sets_count, report.workingSets, report.workingSets)
            ).joinToString(" · ")
        )
        report.exercises.forEach { exercise ->
            val best = exercise.best ?: return@forEach
            val name = exercise.name ?: getString(R.string.report_unknown_exercise)
            val lift = best.mark.text(locale)
            add("• $name: $lift" + if (exercise.record != null) " (${getString(R.string.report_record)})" else "")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, lines.joinToString("\n"))
    startActivity(Intent.createChooser(intent, null))
}
