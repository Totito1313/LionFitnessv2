package com.schwarckstudio.lionfitness.ui.screens.training.summary

import com.schwarckstudio.lionfitness.ui.components.exercises.routineColor
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.badgesFrom
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.strongest
import com.schwarckstudio.lionfitness.domain.model.Records
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.usecase.previousOf
import com.schwarckstudio.lionfitness.ui.components.challenges.NewBadgeCard
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.journal.WorkoutFeeling
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfetti
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionPageDots
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.RollingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.navigation.LightStatusIcons
import com.schwarckstudio.lionfitness.ui.components.workouts.VehicleDrawing
import com.schwarckstudio.lionfitness.ui.components.workouts.countText
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.components.workouts.drawingRatio
import com.schwarckstudio.lionfitness.ui.components.workouts.icon
import com.schwarckstudio.lionfitness.ui.components.workouts.isDrawn
import com.schwarckstudio.lionfitness.ui.components.workouts.vehicleColorsOn
import com.schwarckstudio.lionfitness.ui.components.workouts.weightText
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.training.components.PosterButton
import com.schwarckstudio.lionfitness.ui.screens.training.components.TrainingPanel
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutsViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.text

/** Con más, dejan de contarse de un vistazo: se dice cuántas son y ya está. */
private const val MOST_THINGS = 10

/** Un dibujo ocupa más que un ícono: con más de estos, uno solo y en grande. */
private const val MOST_VEHICLES = 6

/** Lo que cuenta cada página del cartel. */
private enum class SummaryPage { Total, Records, Muscles, Badges }

/** Lo que se acaba de lograr, justo al terminar: primero la cifra y, deslizando, los récords, los músculos y las insignias. */
@Composable
fun WorkoutSummaryScreen(workoutId: String, onNavigateHome: () -> Unit, viewModel: WorkoutsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val report = state.reports.find { it.id == workoutId }
    val previous = remember(state.reports, workoutId) { report?.let(state.reports::previousOf) }
    val badges = remember(state.reports, workoutId) { badgesFrom(state.reports, workoutId) }
    val haptics = rememberLionHaptics()
    var celebrated by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = onNavigateHome)
    LaunchedEffect(report != null) {
        if (report != null && !celebrated) {
            haptics.confirm()
            celebrated = true
        }
    }
    if (report != null) SummaryPoster(report, previous, badges, onNavigateHome)
}

@Composable
private fun SummaryPoster(report: WorkoutReport, previous: WorkoutReport?, badges: List<Badge>, onDone: () -> Unit) {
    val navigator = LocalNavigator.current
    val kind = remember(report) { kindOf(report.exercises.map { it.work to it.workingSets.size }) }
    val shape = remember(report) { report.exercises.map { it.work }.strongest() }
    val color = routineColor(report.ownColor, kind)
    val pages = SummaryPage.entries.filter { page ->
        when (page) {
            SummaryPage.Total -> true
            SummaryPage.Records -> report.records.isNotEmpty()
            SummaryPage.Muscles -> report.muscleWork.muscles.isNotEmpty()
            SummaryPage.Badges -> badges.isNotEmpty()
        }
    }
    val pager = rememberPagerState { pages.size }
    LightStatusIcons(true)
    Box(Modifier.fillMaxSize().background(color)) {
        if (!shape.isEmpty) BodyPoster(shape, LionTheme.tokens.poster.trainingBody.dp * 0.78f, kind = kind, centerX = 0.94f, focusY = 0.42f, headroom = LionSpace.x40 * 3)
        // La cifra llega hasta el cuerpo: que el blanco de un músculo no se coma el último número
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to color, 0.5f to color.copy(alpha = 0.7f), 0.8f to color.copy(alpha = 0f))))
        // Desde la segunda página hay más que leer: el cuerpo se queda en el fondo
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, 1f) * 0.72f }.background(color))
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(bottom = LionSpace.x10)) {
            PosterButton(UiIcons.Close, stringResource(R.string.content_desc_close), onDone, Modifier.padding(horizontal = LionSpace.x14, vertical = LionSpace.x4))
            HorizontalPager(pager, Modifier.weight(1f), verticalAlignment = Alignment.Top) { index ->
                Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(horizontal = LionSpace.x20, vertical = LionSpace.x10)) {
                    when (pages[index]) {
                        SummaryPage.Total -> TotalPage(report, previous)
                        SummaryPage.Records -> RecordsPage(report)
                        SummaryPage.Muscles -> MusclesPage(report)
                        SummaryPage.Badges -> BadgesPage(badges) { navigator.navigate(Screen.Challenges) }
                    }
                }
            }
            if (pages.size > 1) LionPageDots(
                pages.size, pager.currentPage, Modifier.padding(horizontal = LionSpace.x20, vertical = LionSpace.x14), LionTheme.colors.OnDark, LionTheme.colors.OnDark.copy(alpha = 0.45f)
            )
            TrainingPanel(Modifier.padding(horizontal = LionSpace.x10)) {
                WorkoutFeeling(report.id, contentPadding = PaddingValues(horizontal = LionSpace.x4))
                Row(Modifier.padding(top = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
                    LionSplitButton(
                        stringResource(R.string.common_share), { navigator.navigate(Screen.Share(ShareTopic.Workout, report.id)) }, stringResource(R.string.content_desc_more), Modifier.weight(1f), UiIcons.Share, fill = true
                    ) { close -> LionDropdownMenuItem(stringResource(R.string.summary_detail), { close(); navigator.navigate(Screen.WorkoutDetail(report.id)) }, icon = UiIcons.History) }
                    LionButton(stringResource(R.string.summary_done), onDone, style = LionButtonStyle.Secondary)
                }
            }
        }
        LionConfetti(Modifier.fillMaxSize())
    }
}

@Composable
private fun PageTitle(text: String) = Text(text, Modifier.semantics { heading() }.padding(bottom = LionSpace.x14), LionTheme.colors.OnDark, style = LionType.hero)

private val strong: TextStyle
    @Composable get() = LionType.title.copy(fontWeight = FontWeight.Bold)

/** Los kilos, cuánto más que la otra vez y como cuántas cosas pesan. */
@Composable
private fun TotalPage(report: WorkoutReport, previous: WorkoutReport?) {
    val ink = LionTheme.colors.OnDark
    // Un entreno con el peso del cuerpo no mueve kilos: ahí cuentan las series
    val lifted = report.volumeKg > 0
    val total = (if (lifted) report.volumeKg else report.workingSets.toDouble()).localText(0)
    Text(report.name, style = strong, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    RollingFigure(total, if (total.length > 5 || LocalDensity.current.fontScale > 1.15f) LionType.celebration else LionType.clock, color = ink, enterKey = report.id)
    Text(stringResource(if (lifted) R.string.summary_kilos_in else R.string.summary_sets_in, durationText(report.seconds)), style = strong, color = ink)
    val change = previous?.takeIf { lifted && it.volumeKg > 0 }?.let { report.volumeKg - it.volumeKg }
    if (change != null && Math.abs(change) >= 1) LionTag(
        stringResource(R.string.summary_change, change.signedText(0)), Modifier.padding(top = LionSpace.x12), color = LionTheme.colors.Ink, background = ink
    )
    val (thing, count) = HeavyThing.of(report.volumeKg).takeIf { lifted } ?: return
    Column(Modifier.fillMaxWidth(0.66f).padding(top = LionSpace.x32), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        if (thing.isDrawn) Vehicles(thing, count)
        else if (count <= MOST_THINGS) FlowRow(Modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            repeat(count) { Icon(thing.icon, null, tint = ink, modifier = Modifier.size(LionSize.Large)) }
        } else Icon(thing.icon, null, tint = ink, modifier = Modifier.size(LionSize.Row))
        Text(thing.countText(count), style = strong, color = ink)
        Text(thing.weightText(), style = LionType.secondary, color = ink.copy(alpha = 0.9f))
    }
}

/** Una fila sobre el cartel, con su velo para que el texto se lea pase lo que pase detrás. */
@Composable
private fun PosterRow(leading: @Composable () -> Unit, title: String, note: String?, value: String) {
    val ink = LionTheme.colors.OnDark
    Row(
        Modifier.fillMaxWidth().padding(bottom = LionSpace.x8).clip(LionShapes.RowPill).background(LionTheme.colors.Ink.copy(alpha = 0.24f)).padding(LionSpace.x10).semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
            Text(title, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (note != null) Text(note, style = LionType.secondary, color = ink.copy(alpha = 0.9f))
        }
        Text(value, Modifier.padding(end = LionSpace.x8), ink, style = LionType.number.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun RecordsPage(report: WorkoutReport) {
    PageTitle(pluralStringResource(R.plurals.summary_new_records, report.records.size, report.records.size))
    report.records.forEach { exercise ->
        val record = exercise.record ?: return@forEach
        PosterRow({ ExerciseMark(exercise.displayName(), exercise.work, LionTheme.colors.Ink.copy(alpha = 0.5f)) }, exercise.displayName(), null, record.mark.text())
    }
}

/** Las series de cada músculo, de más a menos. Lo que solo acompaña cuenta media. */
@Composable
private fun MusclesPage(report: WorkoutReport) {
    PageTitle(stringResource(R.string.summary_muscles))
    val muscles = report.muscleWork.muscles.toList()
    val most = muscles.maxOf { it.second }
    val ink = LionTheme.colors.OnDark
    muscles.forEach { (muscle, sets) ->
        Column(Modifier.fillMaxWidth().padding(bottom = LionSpace.x12).semantics(mergeDescendants = true) { }) {
            Row(Modifier.padding(bottom = LionSpace.x4)) {
                Text(muscle.label, Modifier.weight(1f), ink, style = LionType.body.copy(fontWeight = FontWeight.Bold))
                Text(stringResource(R.string.summary_sets_of, sets.toDouble().localText(1)), style = LionType.number, color = ink)
            }
            LionProgressBar(sets / most, Modifier.fillMaxWidth(), ink, LionTheme.colors.Ink.copy(alpha = 0.24f), height = LionSpace.x10)
        }
    }
}

@Composable
private fun BadgesPage(badges: List<Badge>, onOpen: () -> Unit) {
    PageTitle(pluralStringResource(R.plurals.summary_badges, badges.size, badges.size))
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) { badges.forEach { NewBadgeCard(it, onClick = onOpen) } }
}

/** Lo levantado en vehículos, de dos en dos. Un cohete, que es alto, va de pie. */
@Composable
private fun Vehicles(thing: HeavyThing, count: Int) {
    val colors = vehicleColorsOn(LionTheme.colors.OnDark, LionTheme.colors.Ink)
    val shown = if (count <= MOST_VEHICLES) count else 1
    if (thing.drawingRatio < 1f) Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) { repeat(shown) { VehicleDrawing(thing, colors, Modifier.height(120.dp)) } }
    else (0 until shown).chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12), verticalAlignment = Alignment.Bottom) {
            row.forEach { _ -> VehicleDrawing(thing, colors, Modifier.weight(1f)) }
            if (row.size == 1 && shown > 1) Spacer(Modifier.weight(1f))
        }
    }
}
