package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.zIndex
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.SetLook
import com.schwarckstudio.lionfitness.watch.ShelfLook
import com.schwarckstudio.lionfitness.watch.WatchLooks
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchApp
import com.schwarckstudio.lionfitness.wear.WatchUiState
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.delay

// Las otras dos maneras de elegir rutina, además de la lista: el carrusel, como el de los ejercicios de Samsung, y una por pantalla.

/** «Hace 4 días, 6 240 kg» */
@Composable
internal fun WatchRoutine.lastSaid(isToday: Boolean): String? {
    val said = if (isToday) stringResource(R.string.today_one) else if (isReady || isFree) null else ago(lastDay)
    return listOfNotNull(said, if (lastKilos > 0) "${grouped(lastKilos)} ${stringResource(Weigh.unit)}" else null).takeIf { it.isNotEmpty() }?.joinToString(", ")
}

/** «5 ejercicios, 55 min» */
@Composable
internal fun WatchRoutine.sizeSaid(): String = if (isFree) stringResource(R.string.free_detail) else pluralStringResource(R.plurals.exercises, exercises.size, exercises.size).let { if (minutes > 0) "$it, ${stringResource(R.string.minutes, minutes)}" else it }

/**
 * Lo que hay para elegir y los ajustes, arriba del todo. Es la misma barra, en el mismo sitio y con el mismo tamaño, en las tres maneras de ver las rutinas y en la semana: se pasa de una cosa
 * a otra sin buscar. Cada botón responde también un poco por encima y por debajo, que el dedo tapa mucho en una esfera.
 */
@Composable
internal fun ShelfBar(shelf: Shelf, onShelf: (Shelf) -> Unit, onTune: () -> Unit, modifier: Modifier = Modifier, veil: Color = StrongVeil) = Row(modifier, Arrangement.spacedBy(px(4))) {
    Shelf.entries.forEach { one -> Spot(stringResource(one.label), one.icon, one == shelf, veil) { onShelf(one) } }
    Spot(stringResource(R.string.settings), UiIcons.Settings, false, veil, onTune)
}

@Composable
private fun Spot(label: String, icon: ImageVector, isHere: Boolean, veil: Color, onClick: () -> Unit) {
    val feel = LocalFeel.current
    val lit by animateColorAsState(if (isHere) Color.White else veil, label = "lit")
    val grown by animateFloatAsState(if (isHere) 1f else 0.9f, spring(0.6f, Spring.StiffnessMedium), label = "grown")
    Box(Modifier.width(px(60)).height(px(76)).clickable(remember { MutableInteractionSource() }, null, role = Role.Button) { feel?.tap(); onClick() }.semantics { contentDescription = label; selected = isHere }, Alignment.Center) {
        Box(Modifier.size(px(58)).graphicsLayer { scaleX = grown; scaleY = grown }.background(lit, CircleShape), Alignment.Center) { Glyph(icon, 30, if (isHere) Coal else Color.White) }
    }
}

/** A qué altura va la barra. */
internal const val BarTop = 44

/** El nombre del estante, un momento al cambiar de uno a otro: arriba, donde va la hora. */
@Composable
internal fun rememberShelfSaid(shelf: Shelf): String? {
    var says by remember { mutableStateOf<Shelf?>(null) }
    var before by remember { mutableStateOf(shelf) }
    LaunchedEffect(shelf) {
        if (before != shelf) { says = shelf; before = shelf }
        delay(1_800)
        says = null
    }
    return says?.let { stringResource(it.label) }
}

/** Pasa de una a otra con el bisel o con el dedo; devuelve por cuál se va y la rueda, que lleva los decimales. */
@Composable
private fun Turner(count: Int, start: Int, key: Any?, stiffness: Float = Spring.StiffnessMedium, content: @Composable BoxScope.(Int, WheelState) -> Unit) {
    var index by remember(key) { mutableIntStateOf(start.coerceIn(0, (count - 1).coerceAtLeast(0))) }
    val wheel = rememberWheel(key, stiffness = stiffness)
    val turning = rememberTurning()
    val focus = remember { FocusRequester() }
    TakesBezel(focus)
    wheel.onTurn = { index = (index + it).coerceIn(0, count - 1) }
    LaunchedEffect(wheel, index, count) { wheel.place(index, 0, count - 1) }
    Box(
        Modifier.fillMaxSize().onRotaryScrollEvent { event ->
            turning.steps(event.verticalScrollPixels).let { if (it != 0) wheel.turn(it) }
            true
        }.focusRequester(focus).focusable(), content = { content(index, wheel) }
    )
}

/** Dónde va cada medalla del carrusel según lo lejos que está del centro: cuánto se aparta y cuánto sube, en puntos del diseño; cuánto mide, cuánto se oscurece y si ya se ve. */
internal class Seat(val aside: Float, val lift: Float, val size: Float, val shade: Float, val shown: Float)

/**
 * El carrusel de ejercicios de Samsung, medido fotograma a fotograma en un Galaxy Watch9: van por un arco que acompaña al bisel, la del centro es una quinta parte mayor y las de los lados
 * quedan detrás, cada vez más oscuras y sin transparentarse.
 */
internal fun seatAt(away: Float): Seat {
    val far = abs(away)
    val turn = away * ArcStep
    return Seat(
        ArcReach * sin(turn), ArcReach * (1f - cos(turn)), 1f - 0.172f * min(far, 1f), 0.28f * min(far, 1f) + 0.36f * (far - 1f).coerceIn(0f, 1f), (3f - far).coerceIn(0f, 1f)
    )
}

private const val ArcReach = 520f
private const val ArcStep = 0.2023f

@Composable
fun CarouselScreen(shown: List<WatchRoutine>, todayId: String?, shelf: Shelf, onOpen: (WatchRoutine) -> Unit, onShelf: (Shelf) -> Unit, onTune: () -> Unit, said: String?) = Dial(LocalLook.current, Color.Black) {
    Turner(shown.size, shown.indexOfFirst { it.id == todayId }, shelf, Spring.StiffnessMediumLow) { index, wheel ->
        val feel = LocalFeel.current
        val unit = with(LocalDensity.current) { px(1).toPx() }
        val step = 104 * unit
        val here = shown[index.coerceIn(shown.indices)]
        // El fondo se tiñe con la rutina del centro, muy poco: se nota el cambio sin quitarle sitio a la medalla
        val tone by animateColorAsState(Color(here.color), tween(260), label = "tone")
        Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) { drawCircle(Brush.radialGradient(0f to tone.copy(alpha = 0.42f), 1f to Color.Transparent, center = Offset(center.x, size.height * 0.64f), radius = size.width * 0.5f), size.width * 0.5f, Offset(center.x, size.height * 0.64f)) }
        Box(
            Modifier.fillMaxSize().draggable(rememberDraggableState { wheel.drag(-it / step) }, Orientation.Horizontal, startDragImmediately = wheel.isMoving, onDragStarted = { wheel.hold() }, onDragStopped = { wheel.release(-it / step) })
        ) {
            for (away in -3..3) {
                val routine = shown.getOrNull(index + away) ?: continue
                Box(
                    Modifier.align(Alignment.TopCenter).padding(top = px(199)).zIndex(4f - abs(away)).graphicsLayer {
                        val seat = seatAt(away + wheel.slip(index))
                        translationX = seat.aside * unit
                        translationY = -seat.lift * unit
                        scaleX = seat.size
                        scaleY = seat.size
                        alpha = seat.shown
                    }.drawWithContent {
                        drawContent()
                        // Las de los lados se oscurecen en vez de transparentarse: si no, se verían unas a través de otras
                        drawCircle(Color.Black.copy(alpha = seatAt(away + wheel.slip(index)).shade))
                    }.size(px(203)).clip(CircleShape).clickable(role = Role.Button) { if (away == 0) { feel?.tap(); onOpen(routine) } else wheel.turn(away) }
                        .semantics { contentDescription = routine.name },
                    Alignment.Center
                ) { Medal(routine.parts, routine.isWoman, routine.isBack, Color(routine.color), 203) }
            }
            // El nombre cambia a mitad de camino, como allí: uno se va y el otro ya está
            for (away in -1..1) {
                val routine = shown.getOrNull(index + away) ?: continue
                Column(Modifier.fillMaxWidth().graphicsLayer {
                    val at = away + wheel.slip(index)
                    translationX = at * size.width * 0.1f
                    alpha = (1f - abs(at) * 2.1f).coerceIn(0f, 1f)
                }.then(if (away == 0) Modifier else Modifier.clearAndSetSemantics { }), horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(Modifier.height(px(196)).padding(top = px(116)), Arrangement.Center, Alignment.CenterHorizontally) {
                        Name(routine.name, 36, 15, Modifier.width(px(370)), TextAlign.Center)
                        Say(routine.lastSaid(routine.id == todayId) ?: routine.sizeSaid(), 23, color = Color(0xFFC4C5CC))
                    }
                    Say(routine.sizeSaid(), 23, Modifier.padding(top = px(216)))
                }
            }
        }
    }
    ShelfBar(shelf, onShelf, onTune, Modifier.align(Alignment.TopCenter).padding(top = px(BarTop)))
    Clock(said, top = 16)
}

@Composable
fun PagesScreen(shown: List<WatchRoutine>, todayId: String?, shelf: Shelf, onStart: (WatchRoutine) -> Unit, onOpen: (WatchRoutine) -> Unit, onShelf: (Shelf) -> Unit, onTune: () -> Unit, said: String?) = Dial(LocalLook.current, Color.Black) {
    Turner(shown.size, shown.indexOfFirst { it.id == todayId }, shelf) { index, wheel ->
        val page = with(LocalDensity.current) { px(480).toPx() }
        Box(
            Modifier.fillMaxSize().draggable(rememberDraggableState { wheel.drag(-it / page * 1.5f) }, Orientation.Vertical, startDragImmediately = wheel.isMoving, onDragStarted = { wheel.hold() }, onDragStopped = { wheel.release(-it / page * 1.5f) })
        ) {
            for (away in -1..1) {
                val routine = shown.getOrNull(index + away) ?: continue
                Box(Modifier.fillMaxSize().graphicsLayer { translationY = (away + wheel.slip(index)) * page }) { Page(routine, routine.id == todayId, onStart, onOpen) }
            }
            Column(Modifier.align(Alignment.CenterEnd).padding(end = px(14)).clearAndSetSemantics { }, Arrangement.spacedBy(px(8)), Alignment.CenterHorizontally) {
                val from = (index - 2).coerceIn(0, (shown.size - 5).coerceAtLeast(0))
                for (dot in from until minOf(from + 5, shown.size)) Box(Modifier.width(px(9)).height(px(if (dot == index) 30 else 9)).background(Color.White.copy(alpha = if (dot == index) 1f else 0.42f), CircleShape))
            }
        }
    }
    ShelfBar(shelf, onShelf, onTune, Modifier.align(Alignment.TopCenter).padding(top = px(BarTop)), Color.Black.copy(alpha = 0.34f))
    Clock(said, top = 16)
}

@Composable
private fun Page(routine: WatchRoutine, isToday: Boolean, onStart: (WatchRoutine) -> Unit, onOpen: (WatchRoutine) -> Unit) {
    val look = remember(routine.color) { Look(Color(routine.color)) }
    CompositionLocalProvider(LocalLook provides look) {
        Box(Modifier.fillMaxSize().background(look.accent.asGround())) {
            RoutineBody(routine, look, left = 206, wide = 400)
            Column(Modifier.padding(start = px(54), top = px(128))) {
                if (!routine.isFree) Say(if (isToday) stringResource(R.string.today_is) else if (routine.isReady) stringResource(R.string.shelf_ready) else ago(routine.lastDay), 25, align = TextAlign.Start)
                RoutineName(routine.name)
                Say(if (routine.minutes > 0) stringResource(R.string.minutes, routine.minutes) else routine.sizeSaid(), 25, align = TextAlign.Start)
                if (routine.lastKilos > 0) Say("${grouped(routine.lastKilos)} ${stringResource(Weigh.unit)}", 25, align = TextAlign.Start)
            }
            Row(Modifier.align(Alignment.TopCenter).padding(top = px(352)), Arrangement.spacedBy(px(14)), Alignment.CenterVertically) {
                val feel = LocalFeel.current
                Round(84, look.deep, stringResource(R.string.what_it_has), UiIcons.Menu, 38, { onOpen(routine) })
                val said = stringResource(R.string.start_named, routine.name)
                Row(
                    Modifier.width(px(196)).height(px(84)).clip(CircleShape).background(Color.White).clickable(role = Role.Button) { feel?.done(); onStart(routine) }.semantics { contentDescription = said },
                    Arrangement.spacedBy(px(10), Alignment.CenterHorizontally), Alignment.CenterVertically
                ) {
                    Glyph(UiIcons.Play, 32, look.accent)
                    Say(stringResource(R.string.start_word), 29, Modifier.clearAndSetSemantics { }, look.accent)
                }
            }
        }
    }
}

/** Una rutina antes de empezarla: qué es, un botón grande y, bajando, todo lo que lleva. */
@Composable
fun AboutScreen(routine: WatchRoutine, isToday: Boolean, onStart: (WatchRoutine) -> Unit) {
    val look = remember(routine.color) { Look(Color(routine.color)) }
    val last = routine.lastSaid(isToday)
    Dial(look, Color.Black) {
        val list = rememberLazyListState()
        Rolling(list, top = 62) {
            item { Medal(routine.parts, routine.isWoman, routine.isBack, look.accent, 108, Modifier.rolls()) }
            item {
                Column(Modifier.rolls().offset(y = -px(6)), horizontalAlignment = Alignment.CenterHorizontally) {
                    Name(routine.name, 38, 14, Modifier.width(px(360)), TextAlign.Center)
                    Say(routine.sizeSaid(), 25, color = Color(0xFFB4B4BC))
                }
            }
            item {
                val feel = LocalFeel.current
                Row(
                    Modifier.rolls().offset(y = -px(6)).width(px(256)).height(px(90)).clip(CircleShape).background(look.accent).clickable(role = Role.Button) { feel?.done(); onStart(routine) },
                    Arrangement.spacedBy(px(10), Alignment.CenterHorizontally), Alignment.CenterVertically
                ) {
                    Glyph(UiIcons.Play, 34)
                    Say(stringResource(R.string.start_word), 31)
                }
            }
            if (last != null) item { Say(last, 23, Modifier.rolls(), look.pale) }
            item { Card { routine.exercises.forEach { CardLine(it.figure, it.name, it.summary()) } } }
        }
        Clock(top = 20, with = list)
    }
}

/** Lo que se puede cambiar en el reloj. Lo mismo está en los ajustes del teléfono: se cambie donde se cambie, vale en los dos. */
@Composable
fun TuningScreen(state: WatchUiState, onUse: (WatchLooks) -> Unit, onFaces: () -> Unit, onTour: () -> Unit) = Dial(LocalLook.current, Color.Black) {
    val look = LocalLook.current
    val list = rememberLazyListState()
    val now = state.looks
    val context = LocalContext.current
    val hasFaces = remember { (context.applicationContext as WatchApp).faces.isPossible }
    Rolling(list, top = 70) {
        item { Say(stringResource(R.string.settings), 30, Modifier.rolls()) }
        item { Switch(stringResource(R.string.saver), stringResource(R.string.saver_detail), UiIcons.Battery, now.saver, look) { onUse(now.copy(saver = !now.saver)) } }
        item { Section(R.string.set_looks) }
        item { Choice(stringResource(R.string.set_by_body), stringResource(R.string.set_by_body_detail), UiIcons.BodyShown, now.set == SetLook.Body, look) { onUse(now.copy(set = SetLook.Body)) } }
        item { Choice(stringResource(R.string.set_by_number), stringResource(R.string.set_by_number_detail), UiIcons.BigNumber, now.set == SetLook.Number, look) { onUse(now.copy(set = SetLook.Number)) } }
        item { Section(R.string.shelf_looks) }
        item { Choice(stringResource(R.string.shelf_cards), stringResource(R.string.shelf_cards_detail), UiIcons.Cards, now.shelf == ShelfLook.Cards, look) { onUse(now.copy(shelf = ShelfLook.Cards)) } }
        item { Choice(stringResource(R.string.shelf_carousel), stringResource(R.string.shelf_carousel_detail), UiIcons.Carousel, now.shelf == ShelfLook.Carousel, look) { onUse(now.copy(shelf = ShelfLook.Carousel)) } }
        item { Choice(stringResource(R.string.shelf_pages), stringResource(R.string.shelf_pages_detail), UiIcons.OnePage, now.shelf == ShelfLook.Pages, look) { onUse(now.copy(shelf = ShelfLook.Pages)) } }
        item { Section(R.string.while_training) }
        if (state.canCount) item { Switch(stringResource(R.string.count_reps), stringResource(R.string.count_reps_detail), UiIcons.CountReps, now.countsReps, look) { onUse(now.copy(countsReps = !now.countsReps)) } }
        item { Switch(stringResource(R.string.advance), stringResource(R.string.advance_detail), UiIcons.Goal, now.advances, look) { onUse(now.copy(advances = !now.advances)) } }
        item { Switch(stringResource(R.string.pulse), stringResource(R.string.pulse_detail), UiIcons.HeartFilled, now.pulse, look) { onUse(now.copy(pulse = !now.pulse)) } }
        item { Switch(stringResource(R.string.stays_on), stringResource(R.string.stays_on_detail), UiIcons.Eye, now.staysOn, look) { onUse(now.copy(staysOn = !now.staysOn)) } }
        item { Section(R.string.how_it_feels) }
        item { Switch(stringResource(R.string.touch), stringResource(R.string.touch_detail), UiIcons.Watch, now.touch, look) { onUse(now.copy(touch = !now.touch)) } }
        item { Switch(stringResource(R.string.sounds), stringResource(R.string.sounds_detail), UiIcons.Bell, now.sounds, look) { onUse(now.copy(sounds = !now.sounds)) } }
        if (hasFaces) item { RollingPill(stringResource(R.string.faces), stringResource(R.string.faces_detail), Veil, null, onFaces, plate = StrongVeil, lead = { Glyph(UiIcons.Watch, 38) }) }
        item { RollingPill(stringResource(R.string.tour_again), stringResource(R.string.tour_again_detail), Veil, null, onTour, plate = StrongVeil, lead = { Glyph(UiIcons.Tip, 38) }) }
    }
    Clock(with = list)
}

@Composable
private fun Section(name: Int) = Say(stringResource(name), 24, Modifier.rolls().width(px(380)), Color(0xFFB4B4BC), align = TextAlign.Start)

@Composable
private fun Choice(title: String, detail: String, icon: ImageVector, isOn: Boolean, look: Look, onClick: () -> Unit) =
    RollingPill(title, detail, if (isOn) look.accent else Slate, null, onClick, plate = StrongVeil, lead = { Glyph(icon, 36) }, trail = if (isOn) ({ Glyph(UiIcons.Check, 34) }) else null)

/** Un interruptor como los de Samsung: la bolita dice cómo está. */
@Composable
private fun Switch(title: String, detail: String, icon: ImageVector, isOn: Boolean, look: Look, onClick: () -> Unit) = RollingPill(title, detail, Slate, null, onClick, plate = StrongVeil, lead = { Glyph(icon, 36) }, trail = {
    val said = stringResource(if (isOn) R.string.on else R.string.off)
    Box(Modifier.width(px(70)).height(px(40)).background(if (isOn) look.accent else StrongVeil, CircleShape).semantics { contentDescription = said }.padding(px(4)), if (isOn) Alignment.CenterEnd else Alignment.CenterStart) { Box(Modifier.size(px(32)).background(Color.White, CircleShape)) }
})
