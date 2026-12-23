package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.changePercent
import com.schwarckstudio.lionfitness.domain.logic.reference
import com.schwarckstudio.lionfitness.ui.components.blocks.FigureTile
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.challenges.countText
import com.schwarckstudio.lionfitness.ui.components.challenges.label
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionMiniBars
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionSegments
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.glow
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.screens.statistics.LiftRecord
import com.schwarckstudio.lionfitness.ui.screens.statistics.MAIN_MUSCLES
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate
import kotlin.math.abs

/** Lo que se hace a diario, a un toque desde Inicio. */
@Composable
internal fun QuickActionsCard(onTrain: () -> Unit, onRoutine: () -> Unit, onWeight: () -> Unit, onExercises: () -> Unit) {
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x8, vertical = LionSpace.x16)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Action(UiIcons.Play, R.string.home_action_train, onTrain, Modifier.weight(1f))
            Action(UiIcons.Layers, R.string.home_action_routine, onRoutine, Modifier.weight(1f))
            Action(UiIcons.Scale, R.string.home_action_weight, onWeight, Modifier.weight(1f))
            Action(UiIcons.Search, R.string.home_action_exercises, onExercises, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Action(icon: ImageVector, @StringRes label: Int, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier.pressable(onClick).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        IconCircle(icon, color = LionTheme.colors.OnPrimary, size = LionTheme.tokens.blocks.action.dp, background = LionTheme.colors.Primary)
        Text(
            stringResource(label), style = LionType.secondary, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center, maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Los kilos de la semana, contra las anteriores. */
@Composable
internal fun VolumeTile(volume: List<Double>, before: Double, onClick: () -> Unit) {
    val now = volume.last()
    val change = changePercent(now, before)
    FigureTile(
        stringResource(Block.HomeVolume.title), Block.HomeVolume.icon, now.localText(0), "kg",
        note = when {
            change == null -> stringResource(R.string.workouts_this_week)
            change == 0 -> stringResource(R.string.home_volume_same)
            else -> stringResource(R.string.home_volume_change, signed(change.toDouble(), abs(change).toString()))
        },
        // Menos va neutro: una semana más floja no es un error
        noteColor = if (change != null && change > 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary,
        noteLines = 1, onClick = onClick
    ) {
        LionMiniBars(
            volume, stringResource(R.string.home_volume_chart, volume.size, now.localText(0)),
            Modifier.fillMaxWidth().height(LionTheme.tokens.blocks.chart.dp)
        )
    }
}

private const val WEIGHTS_SHOWN = 12

/** El último peso y hacia dónde va. Sin ninguno, la forma de anotar el primero. */
@Composable
internal fun WeightTile(weights: List<BodyMeasurementEntity>, half: Boolean, onClick: () -> Unit) {
    val last = weights.lastOrNull()
    val shown = weights.takeLast(WEIGHTS_SHOWN)
    val before = weights.reference()
    val label = stringResource(Block.HomeWeight.title)
    FigureTile(
        label, Block.HomeWeight.icon, last?.value?.localText(1), last?.metric?.unit,
        note = when {
            last == null -> stringResource(R.string.home_weight_none)
            before == null -> LocalDate.ofEpochDay(last.day).text("dMMM", appLocale)
            abs(last.value - before.value) < 0.05 -> stringResource(R.string.home_weight_same)
            else -> {
                val delta = last.value - before.value
                val days = (last.day - before.day).toInt()
                pluralStringResource(R.plurals.home_weight_change, days, signed(delta, abs(delta).localText(1)), days)
            }
        },
        noteLines = 1, onClick = onClick,
        // Con un solo peso no hay línea que trazar; al lado de otro guarda el sitio para medir lo mismo
        visual = if (last != null && shown.size == 1 && !half) null else ({
            if (last == null) LionButton(
                stringResource(R.string.body_log), onClick, style = LionButtonStyle.Secondary, size = LionButtonSize.Small, icon = UiIcons.Plus
            )
            else if (shown.size > 1) LionSparkline(
                shown.map { it.value }, label, Modifier.fillMaxWidth().height(LionTheme.tokens.blocks.chart.dp), days = shown.map { it.day }
            )
        })
    )
}

/** Las semanas seguidas con algún entreno, y las últimas una a una. */
@Composable
internal fun StreakTile(streak: Int, trained: List<Boolean>, onClick: () -> Unit) {
    FigureTile(
        stringResource(Block.HomeStreak.title), Block.HomeStreak.icon, streak.toString(), pluralStringResource(R.plurals.home_streak_unit, streak),
        stringResource(if (trained.last()) R.string.home_streak_kept else R.string.home_streak_pending),
        iconColor = if (streak > 0) LionTheme.colors.ChartSecond else LionTheme.colors.TextSecondary, noteLines = 1, onClick = onClick
    ) {
        val description = stringResource(R.string.home_streak_chart, trained.count { it }, trained.size)
        LionSegments(
            trained.map { if (it) 1f else 0f }, Modifier.semantics { contentDescription = description }, color = LionTheme.colors.ChartSecond, height = 10.dp
        )
    }
}

/** Cuántos récords van en el último mes, y el último. */
@Composable
internal fun RecordsTile(records: List<LiftRecord>, onClick: () -> Unit) {
    val last = records.firstOrNull()
    FigureTile(
        stringResource(Block.HomeRecords.title), Block.HomeRecords.icon, records.size.toString(), stringResource(R.string.home_records_unit),
        last?.exercise?.displayName() ?: stringResource(R.string.home_records_none),
        iconColor = if (last != null) LionTheme.colors.GoldText else LionTheme.colors.TextSecondary, noteLines = 1, onClick = onClick
    ) {
        if (last != null) Text(last.mark.text(), style = LionType.stat, color = LionTheme.colors.GoldText, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Cuántos retos del mes van, y el que está más cerca. */
@Composable
internal fun ChallengesTile(challenges: List<Challenge>, onClick: () -> Unit) {
    val nearest = challenges.filterNot { it.isDone }.maxByOrNull { it.progress }
    FigureTile(
        stringResource(Block.HomeChallenges.title), Block.HomeChallenges.icon, challenges.count { it.isDone }.toString(), stringResource(R.string.home_challenges_unit, challenges.size),
        nearest?.kind?.label ?: stringResource(R.string.home_challenges_all),
        iconColor = LionTheme.colors.GoldText, noteLines = 1, onClick = onClick
    ) {
        if (nearest != null) Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Text(nearest.countText(), style = LionType.secondary, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            LionProgressBar(nearest.progress, color = LionTheme.colors.Chart)
        }
    }
}

/** Qué se trabajó en los últimos siete días y qué falta. */
@Composable
internal fun MusclesCard(week: MuscleWeek, onClick: () -> Unit) {
    val top = week.groups.first().second.toFloat()
    LionCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
            BodyMap(week.work, Modifier.height(LionTheme.tokens.blocks.bodyMap.dp).glow(LionTheme.colors.Chart))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                week.groups.take(4).forEach { (muscle, sets) ->
                    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                muscle.label, Modifier.weight(1f), style = LionType.secondary, color = LionTheme.colors.TextPrimary, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(sets.toString(), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                        }
                        LionProgressBar(sets / top, color = LionTheme.colors.Chart)
                    }
                }
            }
        }
        val missing = MAIN_MUSCLES - week.groups.map { it.first }.toSet()
        if (missing.isNotEmpty()) Text(
            stringResource(R.string.stats_missing_muscles, missing.joinToString(", ") { it.label }), Modifier.padding(top = LionSpace.x14),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary
        )
    }
}

private fun signed(value: Double, text: String) = (if (value > 0) "+" else "−") + text
