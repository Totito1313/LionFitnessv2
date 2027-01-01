package com.schwarckstudio.lionfitness.ui.screens.training.summary

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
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
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.MuscleWeek
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.badgesFrom
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.strongest
import com.schwarckstudio.lionfitness.domain.logic.weekAfter
import com.schwarckstudio.lionfitness.domain.model.Records
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.usecase.previousOf
import com.schwarckstudio.lionfitness.ui.components.challenges.NewBadgeCard
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.PosterBodies
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.routineColor
import com.schwarckstudio.lionfitness.ui.components.journal.WorkoutFeeling
import com.schwarckstudio.lionfitness.ui.components.kit.FallingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfetti
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionPageDots
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.LocalFrostSource
import com.schwarckstudio.lionfitness.ui.components.kit.LocalPosterSource
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.frostControl
import com.schwarckstudio.lionfitness.ui.components.kit.frostSource
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.navigation.LightStatusIcons
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterButton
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
import com.schwarckstudio.lionfitness.ui.screens.community.TellSheet
import com.schwarckstudio.lionfitness.ui.screens.pack.PackStrip
import com.schwarckstudio.lionfitness.ui.screens.photos.AddPhotoSheet
import com.schwarckstudio.lionfitness.ui.screens.training.components.PosterCard
import com.schwarckstudio.lionfitness.ui.screens.training.components.TrainingPanel
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutsViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weightText
import com.schwarckstudio.lionfitness.util.weightWord
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

/** Con más, dejan de contarse de un vistazo: se dice cuántas son y ya está. */
private const val MOST_THINGS = 10

/** Un dibujo ocupa más que un ícono: con más de estos, uno solo y en grande. */
private const val MOST_VEHICLES = 6

/** Lo que cuenta cada página del cartel. */
private enum class SummaryPage { Total, Records, Week, Badges }

/** Lo que se acaba de lograr, justo al terminar: primero la cifra y, deslizando, los récords, cómo queda la semana y las insignias. */
@Composable
fun WorkoutSummaryScreen(workoutId: String, onNavigateHome: () -> Unit, viewModel: WorkoutsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val report = state.reports.find { it.id == workoutId }
    val previous = remember(state.reports, workoutId) { report?.let(state.reports::previousOf) }
    val badges = remember(state.reports, workoutId) { badgesFrom(state.reports, workoutId) }
    val week = remember(state.reports, state.goals, workoutId) { report?.let { weekAfter(it, state.reports, state.goals) }.orEmpty() }
    val haptics = rememberLionHaptics()
    var celebrated by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = onNavigateHome)
    LaunchedEffect(report != null) {
        if (report != null && !celebrated) {
            haptics.confirm()
            celebrated = true
        }
    }
    if (report != null) SummaryPoster(report, previous, badges, week, onNavigateHome)
}

@Composable
private fun SummaryPoster(report: WorkoutReport, previous: WorkoutReport?, badges: List<Badge>, week: List<MuscleWeek>, onDone: () -> Unit) {
    val navigator = LocalNavigator.current
    val kind = remember(report) { kindOf(report.exercises.map { it.work to it.workingSets.size }) }
    val shape = remember(report) { report.exercises.map { it.work }.strongest() }
    val tone = routineColor(report.ownColor, kind)
    val color = tone.asGround()
    val pages = SummaryPage.entries.filter { page ->
        when (page) {
            SummaryPage.Total -> true
            SummaryPage.Records -> report.records.isNotEmpty()
            SummaryPage.Week -> week.isNotEmpty()
            SummaryPage.Badges -> badges.isNotEmpty()
        }
    }
    val pager = rememberPagerState { pages.size }
    LightStatusIcons(true)
    // Como al entrenar: lo que flota y las hojas desenfocan el cartel, y todo es del mismo tono
    val poster = remember { HazeState() }
    val sheets = remember { HazeState() }
    CompositionLocalProvider(LocalPosterSource provides poster, LocalFrostSource provides sheets) { Box(Modifier.fillMaxSize().background(color)) {
        Box(Modifier.fillMaxSize().hazeSource(poster).frostSource(sheets).background(color)) {
        if (!shape.isEmpty) BodyPoster(shape, LionTheme.tokens.poster.trainingBody.dp * 0.78f, kind = kind, centerX = 0.94f, focusY = 0.42f, headroom = LionSpace.x40 * 3, tone = tone)
        // La cifra llega hasta el cuerpo: que el blanco de un músculo no se coma el último número
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to color, 0.5f to color.copy(alpha = 0.7f), 0.8f to color.copy(alpha = 0f))))
        // Desde la segunda página hay más que leer: el cuerpo se queda en el fondo
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, 1f) * 0.72f }.background(color))
        }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(bottom = LionSpace.x10)) {
            var addingPhoto by rememberSaveable { mutableStateOf(false) }
            var telling by rememberSaveable { mutableStateOf(false) }
            if (telling) TellSheet(workoutId = report.id) { telling = false }
            if (addingPhoto) AddPhotoSheet(null, null, hiltViewModel(), onDay = report.startTime.toLocalDate()) { addingPhoto = false }
            Row(Modifier.fillMaxWidth().padding(horizontal = LionSpace.x14, vertical = LionSpace.x4), horizontalArrangement = Arrangement.SpaceBetween) {
                PosterButton(UiIcons.Close, stringResource(R.string.content_desc_close), onDone)
                PosterButton(UiIcons.Camera, stringResource(R.string.log_photo), { addingPhoto = true })
            }
            HorizontalPager(pager, Modifier.weight(1f), verticalAlignment = Alignment.Top, flingBehavior = lionPagerFling(pager)) { index ->
                // La primera cabe entera: los dibujos se quedan con el alto que dejen las cifras
                if (pages[index] == SummaryPage.Total) BoxWithConstraints(Modifier.fillMaxSize()) {
                    val tall = maxOf(maxHeight, LeastTotal * LocalDensity.current.fontScale)
                    Column(Modifier.fillMaxWidth().fadingVerticalScroll()) {
                        Column(Modifier.heightIn(max = tall).padding(horizontal = LionSpace.x20, vertical = LionSpace.x10)) { TotalPage(report, previous) }
                    }
                } else Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(horizontal = LionSpace.x20, vertical = LionSpace.x10)) {
                    when (pages[index]) {
                        SummaryPage.Total -> Unit
                        SummaryPage.Records -> RecordsPage(report)
                        SummaryPage.Week -> WeekPage(week)
                        SummaryPage.Badges -> BadgesPage(badges) { navigator.navigate(Screen.Challenges) }
                    }
                }
            }
            if (pages.size > 1) LionPageDots(
                pages.size, pager.currentPage, Modifier.padding(horizontal = LionSpace.x20, vertical = LionSpace.x14), LionTheme.colors.OnDark, LionTheme.colors.OnDark.copy(alpha = 0.45f)
            )
            // Con poco alto no caben las dos tarjetas: la de la semana tiene su página
            val scope = rememberCoroutineScope()
            val isRoomy = LocalConfiguration.current.screenHeightDp > RoomForWeek * LocalDensity.current.fontScale
            AnimatedVisibility(isRoomy && week.isNotEmpty() && pages[pager.currentPage] == SummaryPage.Total) {
                WeekCard(week, tone, Modifier.padding(start = LionSpace.x10, end = LionSpace.x10, bottom = LionSpace.x8)) { scope.launch { pager.animateScrollToPage(pages.indexOf(SummaryPage.Week)) } }
            }
            // Los que entrenan contigo, por dónde van
            PackStrip(Modifier.padding(bottom = LionSpace.x4))
            TrainingPanel(Modifier.padding(horizontal = LionSpace.x10)) {
                WorkoutFeeling(report.id, inPanel = true)
                Row(Modifier.padding(top = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
                    LionSplitButton(
                        stringResource(R.string.common_share), { navigator.navigate(Screen.Share(ShareTopic.Workout, report.id)) }, stringResource(R.string.content_desc_more), Modifier.weight(1f), UiIcons.Share, fill = true
                    ) { close ->
                        LionDropdownMenuItem(stringResource(R.string.feed_tell), { close(); telling = true }, icon = UiIcons.Community)
                        LionDropdownMenuItem(stringResource(R.string.summary_detail), { close(); navigator.navigate(Screen.WorkoutDetail(report.id)) }, icon = UiIcons.History)
                    }
                    LionButton(stringResource(R.string.summary_done), onDone, style = LionButtonStyle.Secondary)
                }
            }
        }
        LionConfetti(Modifier.fillMaxSize())
    } }
}

@Composable
private fun PageTitle(text: String) = Text(text, Modifier.semantics { heading() }.padding(bottom = LionSpace.x14), LionTheme.colors.OnDark, style = LionType.hero)

private val strong: TextStyle
    @Composable get() = LionType.title.copy(fontWeight = FontWeight.Bold)

/** Los kilos, cuánto más que la otra vez y como cuántas cosas pesan. */
@Composable
private fun ColumnScope.TotalPage(report: WorkoutReport, previous: WorkoutReport?) {
    val ink = LionTheme.colors.OnDark
    // Un entreno con el peso del cuerpo no mueve kilos: ahí cuentan las series
    val lifted = report.volumeKg > 0
    val total = if (lifted) report.volumeKg.localWeight(0) else report.workingSets.toDouble().localText(0)
    Text(report.name, style = strong, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    FallingFigure(total, if (total.length > 5 || LocalDensity.current.fontScale > 1.15f) LionType.celebration else LionType.clock, color = ink, enterKey = report.id)
    Text(if (lifted) stringResource(R.string.summary_kilos_in, durationText(report.seconds), weightWord()) else pluralStringResource(R.plurals.summary_sets_in, report.workingSets, durationText(report.seconds)), style = strong, color = ink)
    val change = previous?.takeIf { lifted && it.volumeKg > 0 }?.let { report.volumeKg - it.volumeKg }
    if (change != null && Math.abs(change) >= 1) LionTag(
        stringResource(R.string.summary_change, change.signedWeight(0)), Modifier.padding(top = LionSpace.x12), color = LionTheme.colors.Ink, background = ink
    )
    val (thing, count) = HeavyThing.of(report.volumeKg).takeIf { lifted } ?: return
    Column(Modifier.weight(1f, fill = false).fillMaxWidth(0.6f).padding(top = LionSpace.x14), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        if (thing.isDrawn) Vehicles(thing, count, Modifier.weight(1f, fill = false))
        else if (count <= MOST_THINGS) FlowRow(Modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            repeat(count) { Icon(thing.icon, null, tint = ink, modifier = Modifier.size(LionSize.Large)) }
        } else Icon(thing.icon, null, tint = ink, modifier = Modifier.size(LionSize.Row))
        Text(thing.countText(count), style = strong, color = ink)
        Text(thing.weightText(), style = LionType.secondary, color = ink.copy(alpha = 0.9f))
    }
}

/** Una fila sobre el cartel, del material de las tarjetas. */
@Composable
private fun PosterRow(leading: @Composable () -> Unit, title: String, note: String?, value: String) {
    val ink = LionTheme.colors.TextPrimary
    Row(
        Modifier.fillMaxWidth().padding(bottom = LionSpace.x8).frostControl(LionShapes.RowPill, LionTheme.colors.CardBackground).padding(LionSpace.x10).semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
            Text(title, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (note != null) Text(note, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        Text(value, Modifier.padding(end = LionSpace.x8), ink, style = LionType.number.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun RecordsPage(report: WorkoutReport) {
    PageTitle(pluralStringResource(R.plurals.summary_new_records, report.records.size, report.records.size))
    report.records.forEach { exercise ->
        val record = exercise.record ?: return@forEach
        PosterRow({ ExerciseMark(exercise.displayName(), exercise.work, LionTheme.colors.Cell) }, exercise.displayName(), null, record.mark.text())
    }
}

private const val RoomForWeek = 780f

/** Con menos alto que este, la primera página se desplaza en vez de encoger más los dibujos. */
private val LeastTotal = 380.dp
private const val ShownInCard = 3

/** «Meta cumplida» o «6 de 10». */
@Composable
private fun MuscleWeek.text(): String = if (isMet) stringResource(R.string.summary_goal_met) else stringResource(R.string.summary_of_goal, total.toDouble().localText(1), goal)

/** Cómo queda la semana de lo que se acaba de trabajar, junto a la cifra. Tocarla lleva a todos los músculos. */
@Composable
private fun WeekCard(week: List<MuscleWeek>, color: Color, modifier: Modifier, onClick: () -> Unit) {
    val colors = LionTheme.colors
    PosterCard(modifier, PaddingValues(LionSpace.x14), onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            BodyMap(BodyWork.ofMuscles(week.associate { it.muscle to it.total }), Modifier.height(LionSize.Tile * 2.1f))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Text(stringResource(R.string.summary_week), Modifier.semantics { heading() }, colors.TextPrimary, style = LionType.title)
                week.take(ShownInCard).forEach { muscle ->
                    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Row {
                            Text(muscle.muscle.label, Modifier.weight(1f), colors.TextPrimary, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), maxLines = 1)
                            Text(muscle.text(), style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = if (muscle.isMet) colors.PositiveText else colors.TextPrimary, maxLines = 1)
                        }
                        LionProgressBar(muscle.share, Modifier.fillMaxWidth(), if (muscle.isMet) colors.PositiveText else color.readableOn(colors.CardBackground, 3f), height = LionSpace.x6)
                    }
                }
            }
        }
    }
}

/** La semana entera sobre el cartel: lo de hoy, en blanco, encima de lo que ya se llevaba. */
@Composable
private fun WeekPage(week: List<MuscleWeek>) {
    val ink = LionTheme.colors.OnDark
    PageTitle(stringResource(R.string.summary_week))
    Row(Modifier.fillMaxWidth().padding(bottom = LionSpace.x18), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            listOf(R.string.summary_today to 1f, R.string.summary_before to BeforeAlpha).forEach { (name, alpha) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    Box(Modifier.size(LionSpace.x12).clip(LionShapes.Pill).background(ink.copy(alpha = alpha)))
                    Text(stringResource(name), style = strong, color = ink)
                }
            }
        }
        PosterBodies(BodyWork.ofMuscles(week.filter { it.added > 0 }.associate { it.muscle to it.added }), Modifier.height(LionSize.Tile * 3.4f), BodyWork.ofMuscles(week.associate { it.muscle to it.total }))
    }
    week.forEach { muscle ->
        Column(Modifier.fillMaxWidth().padding(bottom = LionSpace.x12).semantics(mergeDescendants = true) { }) {
            Row(Modifier.padding(bottom = LionSpace.x4)) {
                Text(muscle.muscle.label, Modifier.weight(1f), ink, style = LionType.body.copy(fontWeight = FontWeight.Bold))
                Text(muscle.text(), style = LionType.number, color = ink)
            }
            // Al pasarse de la meta, la barra entera es lo hecho
            val whole = maxOf(muscle.total, muscle.goal.toFloat())
            Row(Modifier.fillMaxWidth().height(LionSpace.x10).clip(LionShapes.Pill).background(LionTheme.colors.Ink.copy(alpha = 0.24f))) {
                if (muscle.before > 0f) Box(Modifier.fillMaxHeight().weight(muscle.before / whole).background(ink.copy(alpha = BeforeAlpha)))
                if (muscle.added > 0f) Box(Modifier.fillMaxHeight().weight(muscle.added / whole).background(ink))
                if (muscle.total < whole) Spacer(Modifier.weight(1f - muscle.total / whole))
            }
        }
    }
}

private const val BeforeAlpha = 0.55f

@Composable
private fun BadgesPage(badges: List<Badge>, onOpen: () -> Unit) {
    PageTitle(pluralStringResource(R.plurals.summary_badges, badges.size, badges.size))
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) { badges.forEach { NewBadgeCard(it, onClick = onOpen) } }
}

/** Lo levantado en vehículos. Un cohete, que es alto, va de pie. */
@Composable
private fun Vehicles(thing: HeavyThing, count: Int, modifier: Modifier) = BoxWithConstraints(modifier) {
    val colors = vehicleColorsOn(LionTheme.colors.OnDark, LionTheme.colors.Ink)
    val shown = if (count <= MOST_VEHICLES) count else 1
    val standing = minOf(120.dp, maxHeight)
    if (thing.drawingRatio < 1f) Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) { repeat(shown) { VehicleDrawing(thing, colors, Modifier.height(standing)) } }
    else {
        val gap = LionSpace.x12
        // Tantos por fila como los dejen más grandes, sin pasarse del alto que hay
        val (across, wide) = (1..shown).map { across ->
            val down = (shown + across - 1) / across
            across to minOf((maxWidth - gap * (across - 1)) / across, (maxHeight - gap * (down - 1)) / down * thing.drawingRatio)
        }.maxBy { it.second }
        val rows = (0 until shown).chunked(across)
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            rows.forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(gap)) { row.forEach { _ -> VehicleDrawing(thing, colors, Modifier.width(wide.coerceAtLeast(0.dp))) } } }
        }
    }
}
