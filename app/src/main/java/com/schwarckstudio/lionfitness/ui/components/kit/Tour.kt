package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import kotlinx.coroutines.delay

/** Algo que se señala en una guía. El nombre lo pone quien lo dibuja, con [tourSpot]. */
enum class TourSpot { Today, Poster, Bar, Customize, Wheels, Done, Sets, Clock, Order, Watch, Range, Widget, WorkoutRow, Week }

/** Un paso: qué se deja a la vista y qué se cuenta de ello. */
class TourStep(val spot: TourSpot, @StringRes val title: Int, @StringRes val text: Int)

/** Las guías de la app. Cada una sale sola la primera vez que se llega a su pantalla, y se puede volver a ver desde Ajustes. [key] la recuerda: no se cambia. */
enum class Tour(val key: String, @StringRes val title: Int, val steps: List<TourStep>) {
    Home(
        "tour_home", R.string.nav_home, listOf(
            TourStep(TourSpot.Today, R.string.tour_today, R.string.tour_today_text),
            TourStep(TourSpot.Widget, R.string.tour_widget, R.string.tour_widget_text),
            TourStep(TourSpot.Bar, R.string.tour_bar, R.string.tour_bar_text),
            TourStep(TourSpot.Customize, R.string.tour_customize, R.string.tour_customize_text)
        )
    ),
    Train(
        "tour_train", R.string.settings_when_training, listOf(
            TourStep(TourSpot.Wheels, R.string.tour_wheels, R.string.tour_wheels_text),
            TourStep(TourSpot.Done, R.string.tour_done, R.string.tour_done_text),
            TourStep(TourSpot.Sets, R.string.tour_sets, R.string.tour_sets_text),
            TourStep(TourSpot.Order, R.string.tour_order, R.string.tour_order_text),
            TourStep(TourSpot.Clock, R.string.tour_clock, R.string.tour_clock_text),
            TourStep(TourSpot.Watch, R.string.tour_watch, R.string.tour_watch_text)
        )
    ),
    Progress(
        "tour_progress", R.string.nav_statistics_short, listOf(
            TourStep(TourSpot.Range, R.string.tour_range, R.string.tour_range_text),
            TourStep(TourSpot.Widget, R.string.tour_widget, R.string.tour_widget_text)
        )
    ),
    Workouts("tour_workouts", R.string.nav_workouts_short, listOf(TourStep(TourSpot.Week, R.string.tour_week, R.string.tour_week_text), TourStep(TourSpot.WorkoutRow, R.string.tour_workout, R.string.tour_workout_text)))
}

/** Dónde está cada cosa señalable y qué guía se está viendo. Vive en la raíz, para quedar por encima de las barras. */
@Stable
class TourGuide {
    internal val places = mutableStateMapOf<TourSpot, Rect>()
    internal var running by mutableStateOf<Tour?>(null)
    internal var steps by mutableStateOf(emptyList<TourStep>())
    internal var at by mutableIntStateOf(0)

    val isRunning: Boolean get() = running != null

    /** El cartel entero de Inicio se mete por debajo de la hoja: de él se rodea solo lo que se ve. */
    internal fun placeOf(spot: TourSpot): Rect? = if (spot == TourSpot.Today) places[TourSpot.Poster] ?: places[spot] else places[spot]

    internal fun start(tour: Tour, window: Rect) {
        // Lo que no está en esta pantalla, o queda fuera de ella, no se cuenta
        steps = tour.steps.filter { step -> placeOf(step.spot)?.let { it.width > 0 && it.height > 0 && window.overlaps(it) && it.center.y in window.top..window.bottom } == true }
        at = 0
        running = tour.takeIf { steps.isNotEmpty() }
    }

    internal fun stop() {
        running = null
    }
}

val LocalTourGuide = staticCompositionLocalOf<TourGuide?> { null }

/** Se puede señalar en una guía. No cambia nada de cómo se ve. */
fun Modifier.tourSpot(spot: TourSpot): Modifier = composed {
    val guide = LocalTourGuide.current ?: return@composed Modifier
    DisposableEffect(guide, spot) { onDispose { guide.places.remove(spot) } }
    Modifier.onGloballyPositioned { guide.places[spot] = it.boundsInWindow() }
}

/** Pone en marcha la guía de esta pantalla la primera vez, cuando ya está quieta. [isReady]: ya hay algo que señalar. */
@Composable
fun LionTour(tour: Tour, isReady: Boolean = true) {
    val guide = LocalTourGuide.current ?: return
    val hints = LocalHints.current
    val seen = hints.seen ?: return
    val isSheetUp = isSheetOpen()
    val window = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.let { Rect(0f, 0f, it.width.toFloat(), it.height.toFloat()) } }
    // Con un permiso de Android delante, la app no tiene la atención
    val isInFront = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(tour, isReady, tour.key in seen, isSheetUp, isInFront) {
        if (!isReady || isSheetUp || !isInFront || tour.key in seen || guide.isRunning) return@LaunchedEffect
        delay(SettlesIn)
        guide.start(tour, window)
    }
    DisposableEffect(tour) { onDispose { if (guide.running == tour) guide.stop() } }
}

/** Lo que tarda una pantalla en colocarse: señalar algo que aún se mueve sería señalar mal. */
private const val SettlesIn = 1_100L

/** Pone la guía por encima de [content]. Va una vez, en la raíz. */
@Composable
fun TourHost(content: @Composable () -> Unit) {
    val guide = remember { TourGuide() }
    val hints = LocalHints.current
    CompositionLocalProvider(LocalTourGuide provides guide) {
        Box(Modifier.fillMaxSize()) {
            content()
            val motion = LionTheme.tokens.motion
            AnimatedVisibility(guide.isRunning, enter = fadeIn(tween(motion.medium)), exit = fadeOut(tween(motion.short))) {
                // Se sigue dibujando el último paso mientras se va
                val steps = remember { guide.steps }
                val tour = remember { guide.running }
                val finish = { tour?.let { hints.onSeen(it.key) }; guide.stop() }
                Spotlight(guide, steps, onNext = { if (guide.at < steps.lastIndex) guide.at++ else finish() }, onSkip = finish)
            }
        }
    }
}

@Composable
private fun Spotlight(guide: TourGuide, steps: List<TourStep>, onNext: () -> Unit, onSkip: () -> Unit) {
    val step = steps.getOrNull(guide.at) ?: return
    val moves = LocalMotionEnabled.current
    val motion = LionTheme.tokens.motion
    val around = with(LocalDensity.current) { LionSpace.x8.toPx() }
    // Lo que llega a los bordes se queda dentro: un aro cortado por la pantalla no rodea nada
    val screen = LocalWindowInfo.current.containerSize
    val inside = with(LocalDensity.current) { LionSpace.x10.toPx() }
    val target = guide.placeOf(step.spot)?.inflate(around)?.let { Rect(maxOf(it.left, inside), maxOf(it.top, inside), minOf(it.right, screen.width - inside), minOf(it.bottom, screen.height - inside)) }
    val last = remember { arrayOf(target ?: Rect.Zero) }
    if (target != null) last[0] = target
    val hole by animateRectAsState(last[0], if (moves) spring(motion.popDamping, motion.popStiffness) else snap(), label = "hole")
    val beat = if (moves) rememberInfiniteTransition(label = "ring").animateFloat(0f, 1f, infiniteRepeatable(tween(RingMillis, easing = LinearEasing)), label = "ringAt") else null
    val veil = LionTheme.colors.Ink.copy(alpha = LionTheme.tokens.veil.dense)
    val ring = LionTheme.colors.OnDark
    val haptics = rememberLionHaptics()
    val next = { haptics.tick(); onNext() }
    BackHandler { onSkip() }
    BoxWithConstraints(
        Modifier.fillMaxSize().pointerInput(steps) { detectTapGestures { next() } }.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithCache {
            val line = LionLine.toPx()
            val reach = RingReach.toPx()
            onDrawBehind {
                val round = CornerRadius(minOf(hole.height / 2, MostRound.toPx()))
                drawRect(veil)
                drawRoundRect(ring, hole.topLeft, hole.size, round, blendMode = BlendMode.Clear)
                val gone = beat?.value ?: 0f
                val out = hole.inflate(gone * reach)
                drawRoundRect(ring, out.topLeft, Size(out.width, out.height), CornerRadius(round.x + gone * reach), Stroke(line), 1f - gone)
            }
        }
    ) {
        val density = LocalDensity.current
        var tall by remember { mutableIntStateOf(0) }
        val height = constraints.maxHeight
        // Debajo de lo que se señala si cabe; si no, encima
        val gap = with(density) { LionSpace.x16.toPx() }
        val margin = with(density) { (LionSpace.x40 + LionSpace.x10).toPx() }
        val top = when {
            last[0].bottom + gap + tall + margin < height -> last[0].bottom + gap
            last[0].top - gap - tall > margin -> last[0].top - gap - tall
            else -> (height - tall) / 2f
        }
        LionCard(
            Modifier.align(Alignment.TopCenter).offset { IntOffset(0, top.toInt()) }.padding(horizontal = LionSpace.x20).widthIn(max = CardWidth).fillMaxWidth().onSizeChanged { tall = it.height }
                .graphicsLayer { alpha = if (tall == 0) 0f else 1f }.pointerInput(steps) { detectTapGestures { next() } },
            color = LionTheme.colors.Sheet, contentPadding = PaddingValues(LionSpace.x18)
        ) {
            AnimatedContent(step, transitionSpec = { fadeIn(tween(motion.short)) togetherWith fadeOut(tween(motion.quick)) }, label = "step") { shown ->
                Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                    Text(stringResource(shown.title), Modifier.semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.question)
                    Text(stringResource(shown.text), style = LionType.body, color = LionTheme.colors.TextSecondary)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = LionSpace.x14), verticalAlignment = Alignment.CenterVertically) {
                if (steps.size > 1) LionPageDots(steps.size, guide.at, Modifier.weight(1f).clearAndSetSemantics { }) else Box(Modifier.weight(1f))
                val isLast = guide.at == steps.lastIndex
                if (!isLast) LionButton(stringResource(R.string.tour_skip), onSkip, style = LionButtonStyle.Ghost, size = LionButtonSize.Small)
                LionButton(stringResource(if (isLast) R.string.tour_end else R.string.tour_next), next, size = LionButtonSize.Small, haptic = null)
            }
        }
    }
}

private const val RingMillis = 1_600
private val LionLine = 2.dp
private val RingReach = 12.dp
private val MostRound = 30.dp
private val CardWidth = 420.dp
