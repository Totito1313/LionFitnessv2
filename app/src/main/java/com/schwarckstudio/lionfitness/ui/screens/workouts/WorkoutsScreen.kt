package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderExtra
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.components.workouts.mainMuscles
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekDayLetter

/** Lo entrenado hasta hoy: la semana en curso y el historial. */
@Composable
fun WorkoutsScreen(viewModel: WorkoutsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val week = state.week
    if (state.isLoading || week == null || state.reports.isEmpty()) {
        ConfigureTopBar(stringResource(R.string.nav_workouts_short))
        if (state.isLoading) return
        Box(Modifier.fillMaxSize().padding(barsPadding(BottomBar.IslandAndRow)), contentAlignment = Alignment.Center) {
            LionEmpty(UiIcons.Barbell, stringResource(R.string.workouts_empty_title), stringResource(R.string.workouts_empty_desc), hero = true)
        }
        return
    }
    val header = rememberFigureHeaderState(extraHeight = WeekStripHeight)
    ConfigureTopBar(stringResource(R.string.nav_workouts_short), header = TopBarHeader(header, weekFigure(week)))
    val cascade = rememberStagger()
    LazyColumn(
        Modifier.fillMaxSize().morphingContent(header),
        contentPadding = barsPadding(BottomBar.IslandAndRow),
        verticalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        state.history.forEach { (period, workouts) ->
            item(key = period.toString()) { SectionTitle(period.title(), Modifier.staggerIn(cascade).padding(top = LionSpace.x8)) }
            items(workouts, key = { it.id }) { workout ->
                WorkoutRow(
                    workout,
                    onClick = { navigator.navigate(Screen.WorkoutDetail(workout.id)) },
                    onRepeat = { navigator.navigate(Screen.RepeatWorkout(workout.id)) },
                    modifier = Modifier.staggerIn(cascade)
                )
            }
        }
    }
}

/** Lo que ocupan los siete días en el encabezado. */
val WeekStripHeight = 60.dp

/** Los entrenos de la semana, y sus siete días, que al encogerse el encabezado quedan en siete puntos. [planned]: los que el plan reserva. */
@Composable
fun weekFigure(
    week: WeekSummary,
    key: String = "week",
    unit: String = pluralStringResource(R.plurals.workouts_unit, week.workouts),
    detail: String? = "${week.volumeKg.localText(0)} kg  ·  ${durationText(week.seconds)}".takeIf { week.workouts > 0 },
    detailColor: Color = Color.Unspecified,
    planned: List<Boolean>? = null
) = HeaderFigure(
    key, stringResource(R.string.workouts_this_week), week.workouts.toString(), unit, detail, detailColor,
    HeaderExtra(WeekStripHeight, collapsedWidth = 168.dp, scales = true) { collapsed ->
        WeekStrip(week.days, week.today, planned = planned, lettersAlpha = { 1f - collapsed() * 2 })
    }
)

@Composable
private fun HistoryPeriod.title(): String = when (this) {
    HistoryPeriod.ThisWeek -> stringResource(R.string.workouts_this_week)
    HistoryPeriod.LastWeek -> stringResource(R.string.workouts_last_week)
    is HistoryPeriod.Month -> month.atDay(1).text("MMMMy", appLocale).replaceFirstChar { it.uppercase() }
}

/** Los siete días con los que ya se entrenó marcados, y lo que suman. */
@Composable
fun WeekCard(week: WeekSummary, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, planned: List<Boolean>? = null) {
    LionCard(modifier.fillMaxWidth(), onClick = onClick) {
        WeekStrip(week.days, week.today, planned = planned)
        Spacer(Modifier.height(LionSpace.x14))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            StatCell(stringResource(R.string.nav_workouts_short), week.workouts.toString(), Modifier.weight(1f))
            StatCell(stringResource(R.string.report_volume), week.volumeKg.localText(0), Modifier.weight(1.3f), "kg")
            StatCell(stringResource(R.string.report_time), (week.seconds / 60).toString(), Modifier.weight(1f), "min")
        }
    }
}

/** [planned] rodea los días que el plan reserva para entrenar. */
@Composable
fun WeekStrip(days: List<Boolean>, today: Int, modifier: Modifier = Modifier, planned: List<Boolean>? = null, lettersAlpha: () -> Float = { 1f }) {
    val summary = pluralStringResource(R.plurals.workouts_days_trained, days.count { it }, days.count { it })
    Row(modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = summary }, horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEachIndexed { index, trained ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Text(
                    weekDayLetter(index), Modifier.graphicsLayer { alpha = lettersAlpha().coerceIn(0f, 1f) }, style = LionType.label,
                    color = if (index == today) LionTheme.colors.TextPrimary else LionTheme.colors.TextTertiary
                )
                Box(
                    Modifier.size(LionSize.Small).clip(CircleShape).background(
                        when {
                            trained -> LionTheme.colors.Primary
                            index == today -> LionTheme.colors.Neutral
                            else -> LionTheme.colors.Cell
                        }
                    ).then(
                        if (!trained && index >= today && planned?.get(index) == true) Modifier.border(1.5.dp, LionTheme.colors.TextTertiary, CircleShape)
                        else Modifier
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    if (trained) Icon(UiIcons.Check, null, tint = LionTheme.colors.OnPrimary, modifier = Modifier.size(LionIcon.Medium))
                    else if (index == today) Box(Modifier.size(6.dp).clip(CircleShape).background(LionTheme.colors.TextPrimary))
                }
            }
        }
    }
}

/** Una línea del historial: qué día, qué se hizo y cuánto. */
@Composable
fun WorkoutRow(workout: WorkoutReport, onClick: () -> Unit, onRepeat: (() -> Unit)?, modifier: Modifier = Modifier) {
    val date = workout.startTime.toLocalDate()
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.size(width = 52.dp, height = 56.dp).clip(LionShapes.Tile).background(LionTheme.colors.Cell),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(date.text("EEE", appLocale).trimEnd('.'), style = LionType.caption, color = LionTheme.colors.TextSecondary)
                Text(date.dayOfMonth.toString(), style = LionType.stat, color = LionTheme.colors.TextPrimary)
            }
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    Text(
                        workout.name, style = LionType.title, color = LionTheme.colors.TextPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
                    )
                    if (workout.records.isNotEmpty()) {
                        LionTag(
                            workout.records.size.toString(), color = LionTheme.colors.GoldText, icon = UiIcons.Trophy,
                            background = LionTheme.colors.Gold.copy(alpha = 0.18f)
                        )
                    }
                }
                Text(
                    "${durationText(workout.seconds)}  ·  ${workout.volumeKg.localText(0)} kg",
                    style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1
                )
                val muscles = workout.mainMuscles()
                if (muscles.isNotEmpty()) {
                    Text(
                        muscles, style = LionType.secondary.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextTertiary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onRepeat != null) LionIconButton(UiIcons.Repeat, stringResource(R.string.workouts_repeat), onRepeat, size = LionSize.Medium)
        }
    }
}
