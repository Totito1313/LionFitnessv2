package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.BodySide
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.WAIST_LIMIT
import com.schwarckstudio.lionfitness.domain.logic.reference
import com.schwarckstudio.lionfitness.ui.components.blocks.BlockGrid
import com.schwarckstudio.lionfitness.ui.components.blocks.FigureTile
import com.schwarckstudio.lionfitness.ui.components.blocks.Titled
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCards
import com.schwarckstudio.lionfitness.ui.components.coach.CoachViewModel
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.kit.EmptyPoster
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionArea
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.muscles.MuscleSheet
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.components.photos.PhotosCard
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.SettingsSection
import com.schwarckstudio.lionfitness.ui.screens.settings.BodyFromWatch
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalHasWatch
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.shown
import com.schwarckstudio.lionfitness.util.shownUnit
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs

/** De qué está hecho el peso y hacia dónde va: la meta, la grasa y las medidas del cuerpo, con su historia. */
@Composable
fun BodyMeasurementsScreen(isMeasuring: Boolean, onMeasuringChange: (Boolean) -> Unit, viewModel: BodyMeasurementsViewModel = hiltViewModel(), coach: CoachViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var opened by rememberSaveable { mutableStateOf<BodyMetric?>(null) }
    var muscle by rememberSaveable { mutableStateOf<Muscle?>(null) }
    var hasGoalSheet by rememberSaveable { mutableStateOf(false) }
    var hasPartsSheet by rememberSaveable { mutableStateOf(false) }
    var withTape by rememberSaveable { mutableStateOf(false) }
    val weights = state.series[BodyMetric.WEIGHT].orEmpty()
    // Con un solo peso no hay historia que contar: va en una tarjeta, como los demás
    val hasHistory = weights.size > 1
    var selected by remember(weights) { mutableStateOf<Int?>(null) }
    val header = rememberFigureHeaderState()
    ConfigureTopBar(
        stringResource(R.string.nav_body_composition),
        header = if (hasHistory) TopBarHeader(header, metricFigure(BodyMetric.WEIGHT, weights, selected)) else null
    )
    if (state.isLoading) return

    fun closeMeasuring() {
        withTape = false
        onMeasuringChange(false)
    }
    if (isMeasuring) MeasureSheet(state, ::closeMeasuring, { viewModel.save(it); closeMeasuring() }, withTape)
    opened?.let { metric ->
        MetricSheet(
            metric, state.series[metric].orEmpty(), { opened = null }, viewModel::save, viewModel::delete, onMuscle = { opened = null; muscle = it }, series = state.series
        )
    }
    muscle?.let { one -> MuscleSheet(one, { muscle = null }, { muscle = null; navigator.navigate(Screen.ExerciseDetail(it)) }, { muscle = null; navigator.navigate(Screen.Photos(one)) }) }
    if (hasGoalSheet) WeightGoalSheet(state.goal, weights.lastOrNull()?.value, state.height, { viewModel.setGoal(it); hasGoalSheet = false }) { hasGoalSheet = false }
    var hasRestSheet by rememberSaveable { mutableStateOf(false) }
    if (hasRestSheet) RestSheet(state.vitals) { hasRestSheet = false }
    if (hasPartsSheet) CompositionSheet(state.points, { hasPartsSheet = false; opened = BodyMetric.FAT }) { hasPartsSheet = false }

    // Con reloj y sin que haya llegado nada de fuera todavía: que se sepa que se puede
    val offersWatch = LocalHasWatch.current && state.series.values.none { series -> series.any { it.source != null } }
    var fromWatch by rememberSaveable { mutableStateOf(false) }
    if (fromWatch) BodyFromWatch({ fromWatch = false }) { fromWatch = false; navigator.navigate(Screen.SettingsPage(SettingsSection.Data)) }

    val coached by coach.uiState.collectAsStateWithLifecycle()
    BlockGrid(
        BlockPage.Body, barsPadding(BottomBar.IslandAndRow), if (hasHistory) Modifier.morphingContent(header) else Modifier,
        hasContent = {
            when (it) {
                Block.BodyCoach -> coached.hasSomethingFor(BlockPage.Body)
                Block.BodyGoal -> weights.isNotEmpty()
                Block.BodyChange -> state.points.isNotEmpty()
                Block.BodySides -> state.sides.isNotEmpty()
                Block.BodyRatios -> state.ratios.isNotEmpty()
                Block.BodyRest -> state.vitals.isNotEmpty()
                else -> true
            }
        },
        after = {
            if (offersWatch) item(key = "watch", span = { GridItemSpan(2) }) {
                LionPill(onClick = { fromWatch = true }) {
                    PillHeader(stringResource(R.string.watch_body), stringResource(R.string.watch_body_note), trailing = { Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Small), LionTheme.colors.TextTertiary) }) { IconCircle(UiIcons.Watch) }
                }
            }
        }
    ) { block, size, _ ->
        when (block) {
            Block.BodyWeight -> if (weights.isEmpty()) {
                EmptyPoster(
                    stringResource(R.string.body_empty_title), stringResource(R.string.body_empty_message), LionTheme.colors.RoutineCore,
                    button = { LionButton(stringResource(R.string.body_log), { onMeasuringChange(true) }, Modifier.fillMaxWidth(0.72f), icon = UiIcons.Plus, tone = LionTheme.colors.OnDark) }
                ) { BodyPoster(BodyWork(), LionTheme.tokens.poster.body.dp, centerX = 0.84f, focusY = 0.5f, tone = LionTheme.colors.RoutineCore) }
            } else LionCard(Modifier.fillMaxWidth(), onClick = { opened = BodyMetric.WEIGHT }) {
                if (hasHistory) MetricChart(BodyMetric.WEIGHT, weights, selected, state.goal) { selected = it } else MetricHistory(BodyMetric.WEIGHT, weights)
            }
            Block.BodyGoal -> Titled(block) { WeightGoalCard(state.plan) { hasGoalSheet = true } }
            Block.BodyChange -> Titled(block) { ChangeCard(state.points) { hasPartsSheet = true } }
            Block.BodyCoach -> Titled(block, { LionButton(stringResource(R.string.home_see_all), { navigator.navigate(Screen.Coach) }, style = LionButtonStyle.Link, size = LionButtonSize.Small) }) { CoachCards(BlockPage.Body, coached, coach::painIsGone) }
            Block.BodyWaist -> WaistTile(size, state) { if (state.height == null) navigator.navigate(Screen.Profile) else opened = BodyMetric.WAIST }
            Block.BodyTape -> Titled(block) {
                TapeCard(state, { withTape = true; onMeasuringChange(true) }, { navigator.navigate(Screen.Profile) }) { viewModel.save(mapOf(BodyMetric.FAT to it)) }
            }
            Block.BodyFat -> MetricTile(size, BodyMetric.FAT, state) { opened = it }
            Block.BodyMuscle -> MetricTile(size, BodyMetric.MUSCLE, state) { opened = it }
            Block.BodyWater -> MetricTile(size, BodyMetric.WATER, state) { opened = it }
            Block.BodyBmi -> FigureTile(
                stringResource(R.string.body_bmi_label), block.icon, state.bmi?.localText(1), null,
                stringResource(if (state.height == null) R.string.body_bmi_needs_height else if (state.bmi == null) R.string.body_bmi_needs_weight else R.string.body_bmi_note),
                // Lo que falta se pone tocándolo; con la cifra puesta no hay nada que abrir
                onClick = if (state.height == null) ({ navigator.navigate(Screen.Profile) }) else if (state.bmi == null) ({ onMeasuringChange(true) }) else null,
                size = size, visual = state.height?.let { height -> trail(size, stringResource(R.string.body_bmi_label), weights.map { it.day to it.value / (height / 100.0).let { meters -> meters * meters } }) }
            )
            Block.BodyPerimeters -> Titled(block) {
                PerimetersCard(state.series) { opened = it }
            }
            Block.BodySides -> Titled(block) { SidesCard(state.sides) { opened = it } }
            Block.BodyRatios -> Titled(block) { RatiosCard(state.ratios) }
            Block.BodyRest -> Titled(block) { RestCard(state.vitals) { hasRestSheet = true } }
            Block.BodyPhotos -> Titled(block) { PhotosCard({ navigator.navigate(Screen.Photos()) }) }
            else -> Unit
        }
    }
}

/** La última cifra (o la que se señale en la gráfica) y cuánto cambió. */
@Composable
private fun metricFigure(metric: BodyMetric, entries: List<BodyMeasurementEntity>, selected: Int?): HeaderFigure {
    val shown = entries[selected?.coerceAtMost(entries.lastIndex) ?: entries.lastIndex]
    val date = shown.date.text("dMMMMy", appLocale)
    return HeaderFigure(
        key = "body",
        label = if (selected == null) metric.label() else date,
        value = metric.shown(shown.value).localText(1),
        unit = metric.shownUnit,
        detail = if (selected == null) entries.changeText(metric, appLocale) ?: date else metric.label()
    )
}

/** Lo mismo que [metricFigure], en una tarjeta o una hoja, con su línea en el tiempo. */
@Composable
internal fun MetricHistory(metric: BodyMetric, entries: List<BodyMeasurementEntity>) {
    var selected by remember(entries) { mutableStateOf<Int?>(null) }
    val figure = metricFigure(metric, entries, selected)
    Text(figure.label, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    Text(figureWithUnit(figure.value, figure.unit), style = LionType.display, color = LionTheme.colors.TextPrimary)
    Text(figure.detail.orEmpty(), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextSecondary)
    if (entries.size > 1) {
        Spacer(Modifier.height(LionSpace.x12))
        MetricChart(metric, entries, selected) { selected = it }
    }
}

@Composable
private fun MetricChart(metric: BodyMetric, entries: List<BodyMeasurementEntity>, selected: Int?, goal: Double? = null, onSelect: (Int?) -> Unit) {
    val locale = appLocale
    LionLineChart(
        values = entries.map { it.value },
        days = entries.map { it.day },
        startLabel = entries.first().date.text("dMMM", locale),
        endLabel = entries.last().date.text("dMMM", locale),
        selected = selected,
        onSelect = onSelect,
        description = "${metric.label()}. ${entries.changeText(metric, locale).orEmpty()}",
        format = { metric.shown(it).toLocalText(locale, 1) },
        goal = goal,
        goalLabel = goal?.let { stringResource(R.string.goal_line, it.weighed(1)) }.orEmpty()
    )
}

/** La cintura frente a la altura. Se dice qué se recomienda, no si está bien o mal. */
@Composable
private fun WaistTile(size: BlockSize, state: BodyUiState, onOpen: () -> Unit) {
    val ratio = state.waistToHeight
    val isBelow = ratio != null && ratio < WAIST_LIMIT
    FigureTile(
        stringResource(Block.BodyWaist.title), Block.BodyWaist.icon, ratio?.localText(2), null,
        when {
            state.height == null -> stringResource(R.string.body_bmi_needs_height)
            ratio == null -> stringResource(R.string.waist_missing)
            isBelow -> stringResource(R.string.waist_below, WAIST_LIMIT.localText(1))
            else -> stringResource(R.string.waist_above, WAIST_LIMIT.localText(1))
        },
        noteColor = if (isBelow) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary, size = size, onClick = onOpen,
        visual = trail(size, stringResource(Block.BodyWaist.title), state.series[BodyMetric.WAIST].orEmpty().map { it.day to it.value })
    )
}

@Composable
private fun MetricTile(size: BlockSize, metric: BodyMetric, state: BodyUiState, onOpen: (BodyMetric) -> Unit) {
    val entries = state.series[metric].orEmpty()
    val locale = appLocale
    FigureTile(
        metric.label(), if (metric == BodyMetric.WATER) UiIcons.Drop else if (metric == BodyMetric.FAT) UiIcons.Flame else UiIcons.Barbell,
        entries.lastOrNull()?.value?.let { metric.shown(it).localText(1) }, metric.shownUnit,
        entries.changeText(metric, locale) ?: entries.lastOrNull()?.date?.text("dMMM", locale) ?: stringResource(R.string.body_add), size = size,
        onClick = { onOpen(metric) }, visual = trail(size, metric.label(), entries.map { it.day to it.value })
    )
}

/** En grande, la cifra lleva debajo cómo ha ido; con una sola medida todavía no hay nada que dibujar. */
private fun trail(size: BlockSize, name: String, points: List<Pair<Long, Double>>): (@Composable () -> Unit)? =
    if (size != BlockSize.Large || points.size < 2) null else ({ LionArea(points.map { it.second }, name, Modifier.fillMaxWidth().height(TrailHeight), days = points.map { it.first }) })

private val TrailHeight = 120.dp

/** "−1,2 kg desde el 3 nov": sin color, porque subir o bajar es bueno o malo según lo que busque cada persona. */
@Composable
private fun List<BodyMeasurementEntity>.changeText(metric: BodyMetric, locale: Locale): String? {
    val before = reference() ?: return null
    val delta = last().value - before.value
    val since = before.date.text("dMMM", locale)
    if (abs(delta) < 0.05) return stringResource(R.string.body_no_change, since)
    return stringResource(R.string.body_change, (if (delta > 0) "+" else "−") + metric.shown(abs(delta)).localText(1), metric.shownUnit, since)
}

internal val BodyMeasurementEntity.date: LocalDate get() = LocalDate.ofEpochDay(day)

@Composable
internal fun BodyMetric.label(): String = whole?.let { "${it.label()} · ${side?.label()?.lowercase()}" } ?: stringResource(
    when (this) {
        BodyMetric.WEIGHT -> R.string.body_weight
        BodyMetric.FAT -> R.string.body_metric_fat
        BodyMetric.MUSCLE -> R.string.body_metric_muscle
        BodyMetric.WATER -> R.string.body_metric_water
        BodyMetric.NECK -> R.string.body_metric_neck
        BodyMetric.SHOULDERS -> R.string.body_metric_shoulders
        BodyMetric.CHEST -> R.string.body_metric_chest
        BodyMetric.ARM -> R.string.body_metric_arm
        BodyMetric.WAIST -> R.string.body_metric_waist
        BodyMetric.HIPS -> R.string.body_metric_hips
        BodyMetric.THIGH -> R.string.body_metric_thigh
        else -> R.string.body_metric_calf
    }
)

@Composable
internal fun BodySide.label(): String = stringResource(if (this == BodySide.Left) R.string.side_left else R.string.side_right)
