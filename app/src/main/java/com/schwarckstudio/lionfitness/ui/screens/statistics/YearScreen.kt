package com.schwarckstudio.lionfitness.ui.screens.statistics

import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.HEAT_LEVELS
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.YearPage
import com.schwarckstudio.lionfitness.domain.logic.YearRecap
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionArea
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.kit.rememberReveal
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.LightStatusIcons
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.share.ShareCapture
import com.schwarckstudio.lionfitness.ui.components.share.capturedBy
import com.schwarckstudio.lionfitness.ui.components.share.shareImage
import com.schwarckstudio.lionfitness.ui.components.workouts.VehicleDrawing
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.components.workouts.drawingRatio
import com.schwarckstudio.lionfitness.ui.components.workouts.icon
import com.schwarckstudio.lionfitness.ui.components.workouts.isDrawn
import com.schwarckstudio.lionfitness.ui.components.workouts.moreThan
import com.schwarckstudio.lionfitness.ui.components.workouts.vehicleColorsOn
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.told
import com.schwarckstudio.lionfitness.util.weekStart
import com.schwarckstudio.lionfitness.util.weightWord
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch

/** Un año de entrenos, contado página a página. */
@Composable
fun YearScreen(year: Int) {
    val navigator = LocalNavigator.current
    val viewModel = hiltViewModel<YearViewModel, YearViewModel.Factory>(key = "year $year") { it.create(year) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val recap = state.recap
    if (recap != null) YearStory(recap) { navigator.back() }
    // Mientras se lee no lleva barra: se quedaría encima de las páginas
    else if (!state.isLoading) {
        ConfigureTopBar(stringResource(R.string.year_title, year), onBackClick = { navigator.back() })
        Box(Modifier.fillMaxSize().padding(barsPadding(BottomBar.None)), contentAlignment = Alignment.Center) {
            LionEmpty(UiIcons.Trophy, stringResource(R.string.year_few_title), stringResource(R.string.year_few_text, year))
        }
    }
}

/** El color de cada página. El del ejercicio es el suyo en toda la app. */
/** El color de una página, aunque se pinte en negro: el del cuerpo que lleva. */
@Composable
internal fun YearPage.tone(year: YearRecap): Color = when (this) {
    YearPage.Cover, YearPage.Days -> RoutineKind.Push.color
    YearPage.Workouts, YearPage.Streak -> RoutineKind.Legs.color
    YearPage.Kilos -> RoutineKind.Full.color
    YearPage.Exercise -> year.favourite?.let { (exercise) -> kindOf(listOf(exercise.work to 1)).color } ?: RoutineKind.Other.color
    YearPage.Lift -> RoutineKind.Pull.color
    YearPage.Muscles -> RoutineKind.Core.color
    YearPage.Records -> LionTheme.colors.RoutineOchre
    YearPage.End -> RoutineKind.Other.color
}

/** Lo que dura cada página si no se toca nada. */
private const val PageMillis = 7_000

/** Como una historia: pasa sola, un toque a un lado vuelve y al otro sigue, y mantener pulsado la para. */
@Composable
internal fun YearStory(year: YearRecap, onClose: () -> Unit) {
    LightStatusIcons(true)
    val pages = year.pages
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val haptics = rememberLionHaptics()
    val capture = remember { ShareCapture() }
    val toasts = LocalToasts.current
    val context = LocalContext.current
    var isHeld by remember { mutableStateOf(false) }
    var isSharing by remember { mutableStateOf(false) }
    val passed = remember { Animatable(0f) }
    // Lo que se comparte sale con sus colores aunque se esté ahorrando batería: se ponen mientras se saca la imagen
    val look = LocalAppearance.current.let { if (isSharing) it.copy(saver = false) else it }
    val tones = pages.map { it.tone(year) }
    val colors = if (look.saver) tones.map { it.asGround() } else tones
    // Con el lector de pantalla no pasa sola: no daría tiempo a oírla
    val isSpoken = remember { context.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled == true }
    val runs = LocalMotionEnabled.current && !isSpoken
    val page = pager.settledPage
    fun turn(by: Int) {
        // Lo llama un gesto que se queda con la primera composición: la página se pregunta al momento
        val next = pager.targetPage + by
        if (next in pages.indices) scope.launch { haptics.tick(); pager.animateScrollToPage(next) }
    }
    LaunchedEffect(page) { passed.snapTo(0f) }
    LaunchedEffect(page, isHeld, isSharing, pager.isScrollInProgress) {
        if (!runs || isHeld || isSharing || pager.isScrollInProgress || page == pages.lastIndex) return@LaunchedEffect
        passed.animateTo(1f, tween(((1f - passed.value) * PageMillis).toInt(), easing = LinearEasing))
        // Aparte: al empezar a moverse, este efecto se corta y se llevaría la animación con él
        scope.launch { pager.animateScrollToPage(page + 1) }
    }
    val failed = stringResource(R.string.share_failed)
    val name = "LionFitness ${year.year}"
    fun share() {
        if (isSharing) return
        isSharing = true
        scope.launch {
            try {
                withFrameNanos { }
                context.shareImage(capture.image(), name)
            } catch (stopped: CancellationException) {
                // Pedirla y que no llegue también se cancela así: solo se calla si la pantalla se fue
                if (stopped !is TimeoutCancellationException) throw stopped
                toasts.show(failed, LionTone.Danger)
            } catch (_: Exception) {
                toasts.show(failed, LionTone.Danger)
            } finally {
                isSharing = false
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalAppearance provides look) { HorizontalPager(
            pager,
            Modifier.fillMaxSize().capturedBy(capture).drawBehind {
                val at = pager.currentPage + pager.currentPageOffsetFraction
                val from = at.toInt().coerceIn(colors.indices)
                drawRect(lerp(colors[from], colors[(from + 1).coerceAtMost(colors.lastIndex)], (at - from).coerceIn(0f, 1f)))
            }.pointerInput(pages.size) {
                detectTapGestures(
                    onPress = { isHeld = true; tryAwaitRelease(); isHeld = false }, onLongPress = {},
                    onTap = { turn(if (it.x < size.width * BackSide) -1 else 1) }
                )
            }
        ) { index -> Page(pages[index], year) } }
        // Lo de encima no sale en la imagen
        val away by animateFloatAsState(if (isHeld) 0f else 1f, tween(LionTheme.tokens.motion.medium), label = "yearControls")
        val ink = LionTheme.colors.OnDark
        val veil = ink.copy(alpha = LionVeil.Light)
        Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = LionSpace.x16, vertical = LionSpace.x10).graphicsLayer { alpha = away }) {
            val said = stringResource(R.string.kit_page, page + 1, pages.size)
            Row(Modifier.fillMaxWidth().semantics { contentDescription = said }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                pages.indices.forEach { index ->
                    Box(Modifier.weight(1f).height(LionSpace.x4).clip(CircleShape).background(ink.copy(alpha = LionVeil.Medium)).drawBehind {
                        val full = if (index < page) 1f else if (index > page) 0f else if (runs && page < pages.lastIndex) passed.value else 1f
                        drawRect(ink, size = Size(size.width * full, size.height))
                    })
                }
            }
            LionIconButton(UiIcons.Close, stringResource(R.string.content_desc_close), onClose, Modifier.align(Alignment.End).padding(top = LionSpace.x10), background = veil, tint = ink)
        }
        LionIconButton(
            UiIcons.Share, stringResource(R.string.common_share), ::share, Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(LionSpace.x20).graphicsLayer { alpha = away }, size = LionSize.Thumb, background = ink, tint = LionTheme.colors.Ink
        )
    }
}

/** La parte de la izquierda que vuelve atrás. */
private const val BackSide = 0.3f

/** Deja libre lo de arriba para las barras y lo de abajo para la marca y el botón. */
@Composable
private fun Frame(title: String, line: String, figure: @Composable () -> Unit, art: @Composable BoxWithConstraintsScope.() -> Unit) {
    val ink = LionTheme.colors.OnDark
    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
        Column(Modifier.fillMaxSize().padding(start = LionSpace.x20, end = LionSpace.x20, top = TopRoom, bottom = BottomRoom).semantics(mergeDescendants = true) {}) {
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(bottom = LionSpace.x24), content = art)
            val steps = rememberStagger()
            Text(title, Modifier.staggerIn(steps, LionSpace.x20), ink, style = LionType.section)
            Box(Modifier.staggerIn(steps, LionSpace.x20)) { figure() }
            Text(line, Modifier.staggerIn(steps, LionSpace.x20), ink, style = LionType.question.copy(fontWeight = FontWeight.Bold))
        }
        Row(Modifier.align(Alignment.BottomStart).padding(horizontal = LionSpace.x20, vertical = LionSpace.x32), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Icon(painterResource(R.drawable.ic_launcher_logo), null, Modifier.size(LionIcon.Large), ink)
            Text(stringResource(R.string.app_name), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink)
        }
    }
}

private val TopRoom = 92.dp
private val BottomRoom = 104.dp

/** La cifra de la página, lo más grande que quepa. Con [count], sube desde cero hasta ella. */
@Composable
private fun Giant(text: String, most: Float = MostGrowth, count: (@Composable (Float) -> String)? = null) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val measurer = rememberTextMeasurer()
    val base = LionType.clock.copy(color = LionTheme.colors.OnDark, lineHeight = 1.06.em, lineHeightStyle = Snug)
    val growth = minOf(most, tallest(base) / base.fontSize.value)
    // El tamaño es el de la cifra final: mientras cuenta, no baila
    val style = remember(text, constraints.maxWidth, base, growth) {
        val wide = measurer.measure(text, base, softWrap = false, maxLines = 1).size.width.coerceAtLeast(1)
        base.copy(fontSize = base.fontSize * minOf(growth, constraints.maxWidth / wide.toFloat() * 0.98f))
    }
    val reveal by rememberReveal()
    BasicText(if (count == null || reveal >= 1f) text else count(reveal), Modifier.clearAndSetSemantics { contentDescription = text }, style, softWrap = false, maxLines = 1)
}

private const val MostGrowth = 1.7f

/** Lo más que puede medir una letra sin dejar sin sitio al dibujo, en sp: en un teléfono bajo, o con la letra grande, menos. */
@Composable
private fun tallest(base: ComposeTextStyle): Float = minOf(base.fontSize.value * MostGrowth, LocalConfiguration.current.screenHeightDp * FigureShare / LocalDensity.current.fontScale)

private const val FigureShare = 0.2f

/** La letra de títulos trae mucho aire arriba y abajo: a este tamaño separaría la cifra de lo que la explica. */
private val Snug = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

@Composable
private fun Number(value: Double) = Giant(value.localText(0)) { (value * it).localText(0) }

/** Un nombre: en dos líneas si hace falta, y tan grande como deje la palabra más larga, que no se parte. */
@Composable
private fun Named(text: String) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val measurer = rememberTextMeasurer()
    val base = LionType.clock.copy(color = LionTheme.colors.OnDark, lineHeight = 1.06.em, lineHeightStyle = Snug)
    val tallest = tallest(base) * NameShare
    val most = remember(text, constraints.maxWidth, base, tallest) {
        val widest = text.split(' ').maxOf { measurer.measure(it, base, softWrap = false, maxLines = 1).size.width }.coerceAtLeast(1)
        (base.fontSize * minOf(tallest / base.fontSize.value, constraints.maxWidth / widest.toFloat() * 0.98f))
    }
    val least = LionType.section.fontSize
    BasicText(text, style = base, maxLines = 2, overflow = TextOverflow.Ellipsis, autoSize = TextAutoSize.StepBased(least, if (most > least) most else least * 1.01f))
}

private const val NameShare = 0.72f

@Composable
private fun Page(page: YearPage, year: YearRecap) {
    val ink = LionTheme.colors.OnDark
    when (page) {
        YearPage.Cover -> Box(Modifier.fillMaxSize()) {
            BodyPoster(year.work, CoverBody, focusY = 0.56f, headroom = TopRoom, tone = page.tone(year))
            // El cuerpo llega hasta lo escrito: el color lo tapa poco a poco
            val isLow = LocalConfiguration.current.screenHeightDp < LowScreen
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient((if (isLow) 0.14f else 0.28f) to Color.Transparent, (if (isLow) 0.4f else 0.5f) to page.tone(year).asGround())))
            Frame(stringResource(R.string.year_cover), stringResource(R.string.year_cover_line), { Giant(year.year.toString()) }) {}
        }
        YearPage.Workouts -> Frame(
            stringResource(R.string.year_trained), stringResource(R.string.year_trained_line, durationText(year.seconds), year.bestMonth.first.getDisplayName(TextStyle.FULL_STANDALONE, appLocale), year.bestMonth.second), { Number(year.workouts.toDouble()) }
        ) { MonthBars(year, ink) }
        YearPage.Kilos -> {
            val heavy = moreThan(year.kilos)
            Frame(
                stringResource(R.string.year_kilos), heavy?.let { (_, more) -> "${weightWord()}, ${more.replaceFirstChar { it.lowercase() }}" } ?: weightWord(), { Number(year.kilos.inShownWeight()) }
            ) {
                val thing = heavy?.first ?: return@Frame
                // Un cohete manda por alto y un tren, por ancho
                val fit = if (thing.drawingRatio > 1.2f) Modifier.fillMaxWidth() else Modifier.fillMaxHeight(0.9f)
                if (thing.isDrawn) VehicleDrawing(thing, vehicleColorsOn(ink, LionTheme.colors.Ink), Modifier.align(Alignment.BottomCenter).then(fit))
                else Icon(thing.icon, null, Modifier.align(Alignment.Center).size(BigIcon), ink)
            }
        }
        YearPage.Days -> Frame(
            stringResource(R.string.year_day), stringResource(R.string.year_day_line, year.weekday.second, year.days.size),
            { Giant(year.weekday.first.getDisplayName(TextStyle.FULL_STANDALONE, appLocale).replaceFirstChar { it.uppercase() }) }
        ) { YearDots(year, ink) }
        YearPage.Exercise -> year.favourite?.let { (exercise, sets) ->
            Frame(stringResource(R.string.year_exercise), pluralStringResource(R.plurals.year_sets, sets, sets), { Named(exercise.displayName()) }) { BodyPoster(exercise.work, PageBody, focusY = 0.5f, tone = page.tone(year)) }
        }
        YearPage.Lift -> year.lift?.let { lift ->
            val change = lift.change ?: 0.0
            Frame(
                stringResource(R.string.year_lift), stringResource(R.string.year_lift_line, lift.exercise.displayName(), lift.points.first().told(appLocale), lift.told()),
                { Giant(change.signedText(0).percent()) { (change * it).signedText(0).percent() } }
            ) { LionArea(lift.points.map { it.max }, "", Modifier.fillMaxSize().clearAndSetSemantics {}, days = lift.points.map { it.day.toEpochDay() }, color = ink, stroke = LionSpace.x4) }
        }
        YearPage.Muscles -> {
            val names = year.muscles.map { it.first.label }
            val then = names.drop(1).map { it.lowercase() }
            Frame(
                stringResource(R.string.year_muscles), when (then.size) { 0 -> ""; 1 -> stringResource(R.string.year_then_one, then[0]); else -> stringResource(R.string.year_then_two, then[0], then[1]) }, { Named(names.first()) }
            ) {
                // En un año se trabaja todo: encendido entero no diría cuáles son los que más
                val most = remember(year) { year.muscles.associate { it.first to 1f }.let { BodyWork(it, loose = it) } }
                BodyPoster(most, PageBody, focusY = 0.5f, tone = page.tone(year))
            }
        }
        YearPage.Streak -> Frame(stringResource(R.string.year_streak), stringResource(R.string.year_streak_line), { Number(year.streak.toDouble()) }) { YearWeeks(year, ink) }
        YearPage.Records -> Frame(stringResource(R.string.year_records), pluralStringResource(R.plurals.year_times, year.records), { Number(year.records.toDouble()) }) {
            val pop by rememberReveal()
            Icon(UiIcons.Trophy, null, Modifier.align(Alignment.Center).size(BigIcon).graphicsLayer { scaleX = 0.8f + 0.2f * pop; scaleY = scaleX; rotationZ = (1f - pop) * -12f }, ink)
        }
        YearPage.End -> Frame(stringResource(R.string.year_end), stringResource(R.string.year_end_line, year.year + 1), { Giant(year.year.toString(), most = if (LocalConfiguration.current.screenHeightDp < LowScreen) 0.6f else 1f) }) {
            // En un teléfono bajo, más pequeñas: una cifra cortada no se lee
            val style = if (maxHeight > RoomForLines * LocalDensity.current.fontScale) LionType.hero else LionType.section
            Column(Modifier.align(Alignment.BottomStart), verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
                Line(style, year.workouts.toString(), pluralStringResource(R.plurals.workouts_unit, year.workouts))
                Line(style, year.kilos.localWeight(0), weightWord())
                if (year.records > 0) Line(style, year.records.toString(), pluralStringResource(R.plurals.year_records_unit, year.records))
                if (year.streak > 1) Line(style, year.streak.toString(), stringResource(R.string.year_streak_unit))
            }
        }
    }
}

private val CoverBody = 940.dp

/** Con menos alto que esto, lo escrito empieza más arriba. */
private const val LowScreen = 720
private val PageBody = 700.dp
private val BigIcon = 220.dp
private val RoomForLines = 236.dp

@Composable
private fun Line(style: ComposeTextStyle, value: String, unit: String) = Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    Text(value, Modifier.alignByBaseline(), LionTheme.colors.OnDark, style = style, maxLines = 1)
    Text(unit, Modifier.alignByBaseline(), LionTheme.colors.OnDark, style = LionType.question.copy(fontWeight = FontWeight.Bold), maxLines = 1)
}

/** Los días que se vino cada mes; el mejor, entero. */
@Composable
private fun MonthBars(year: YearRecap, ink: Color) {
    val months = remember(year) { (1..12).map { month -> year.days.keys.count { it.monthValue == month } } }
    val most = months.max().coerceAtLeast(1)
    val reveal by rememberReveal()
    Row(Modifier.fillMaxSize().clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalAlignment = Alignment.Bottom) {
        months.forEachIndexed { index, days ->
            val isBest = index + 1 == year.bestMonth.first.value
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight((days / most.toFloat() * reveal).coerceAtLeast(0.02f)).clip(LionShapes.Tile).background(ink.copy(alpha = if (isBest) 1f else 0.4f)))
                }
                Text(Month.of(index + 1).getDisplayName(TextStyle.NARROW, appLocale), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = ink)
            }
        }
    }
}

/** El año entero, un mes por fila y un punto por día: más vivo cuanto más se levantó. Se enciende de enero a diciembre. */
@Composable
private fun YearDots(year: YearRecap, ink: Color) {
    val reveal by rememberReveal()
    Canvas(Modifier.fillMaxSize()) {
        val step = minOf(size.width / DaysAcross, size.height / 12)
        val dot = step * 0.4f
        val left = (size.width - step * DaysAcross) / 2
        // Si sobra alto, las filas se separan: el año ocupa la página
        val row = minOf(size.height / 12, step * 2.4f)
        val top = size.height - row * 12
        for (month in 1..12) for (day in 1..YearMonth.of(year.year, month).lengthOfMonth()) {
            val date = LocalDate.of(year.year, month, day)
            val lit = year.days[date]?.takeIf { date.dayOfYear <= reveal * 366 }
            drawCircle(ink.copy(alpha = if (lit != null) 0.45f + 0.55f * lit / HEAT_LEVELS else 0.16f), if (lit != null) dot else dot * 0.55f, Offset(left + step * (day - 0.5f), top + row * (month - 0.5f)))
        }
    }
}

private const val DaysAcross = 31

/** Las semanas del año, trece por fila: encendidas las que se vino. */
@Composable
private fun YearWeeks(year: YearRecap, ink: Color) {
    val first = remember(year) { LocalDate.of(year.year, 1, 1).weekStart() }
    val trained = remember(year) { year.days.keys.map { ChronoUnit.WEEKS.between(first, it.weekStart()).toInt() }.toSet() }
    val reveal by rememberReveal()
    val between = LionSpace.x6
    Canvas(Modifier.fillMaxSize()) {
        val gap = between.toPx()
        val wide = (size.width - gap * (WeeksAcross - 1)) / WeeksAcross
        val rows = (WeeksInYear + WeeksAcross - 1) / WeeksAcross
        val tall = minOf((size.height - gap * (rows - 1)) / rows, wide * 2.6f)
        val top = size.height - tall * rows - gap * (rows - 1)
        repeat(WeeksInYear) { week ->
            val lit = week in trained && week <= reveal * WeeksInYear
            drawRoundRect(ink.copy(alpha = if (lit) 1f else 0.2f), Offset((wide + gap) * (week % WeeksAcross), top + (tall + gap) * (week / WeeksAcross)), Size(wide, tall), CornerRadius(wide / 3))
        }
    }
}

private const val WeeksAcross = 9
private const val WeeksInYear = 53
