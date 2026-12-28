package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPose
import com.schwarckstudio.lionfitness.ui.components.exercises.lerp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled

/** Lo que recuerdan entre sí las pantallas: las rutinas que se han enseñado, cómo están puestos los carteles que hay ahora mismo delante y qué más viaja. */
@Stable
class PosterMemory {
    internal val looks = mutableMapOf<String, RoutineLook>()
    internal val posters = mutableStateListOf<Posted>()
    internal val parts = mutableStateListOf<Part>()

    /** Las que se abrieron desde su tarjeta: al volver hacen el camino de vuelta. */
    private val opened = mutableSetOf<String>()

    /** Si al pasar de una pantalla a otra viaja el cartel de esa rutina. Entonces nada más se desliza de lado: el cartel ya cuenta de dónde se viene. */
    internal fun carries(opening: String?, leaving: String?): Boolean {
        if (opening != null) return posters.any { it.routineId == opening }.also { if (it) opened += opening else opened -= opening }
        return leaving != null && leaving in opened
    }

    /** Una pieza que está en una pantalla y puede estar también en la otra. */
    internal class Part(val key: String, val owner: PosterTravel)

    internal class Posted(val routineId: String, val owner: Any, pose: BodyPose) {
        var pose by mutableStateOf(pose)
    }
}

/**
 * Lleva el cartel de una rutina de una pantalla a otra. Recuerda las que se han enseñado: el detalle tarda un momento en leer lo suyo y
 * sin eso la tarjeta no tendría en qué convertirse. [depth] es cuántas pantallas tiene debajo: la de más adentro va por encima.
 *
 * Todo lo que se mueve o se apaga sale de [away], uno solo por pantalla: cero es estar en su sitio y uno, haberse ido. Así, al entrar y salir
 * deprisa todo da la vuelta a la vez desde donde esté, y nada se queda a medias.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Stable
class PosterTravel internal constructor(
    internal val shared: SharedTransitionScope, internal val visibility: AnimatedVisibilityScope, internal val memory: PosterMemory, internal val depth: Int, private val gone: State<Float>
) {
    internal val away: Float get() = gone.value

    fun lookOf(routineId: String): RoutineLook? = memory.looks[routineId]

    /** Cómo está puesto el cartel de esa rutina en la otra pantalla, la que se va o la que llega. */
    internal fun across(routineId: String): BodyPose? = memory.posters.firstOrNull { it.routineId == routineId && it.owner !== this }?.pose

    /** Si esa pieza está también en otra pantalla, y si esa está más adentro. */
    internal fun isAcross(key: String): Boolean = memory.parts.any { it.key == key && it.owner !== this }
    internal fun isCovered(key: String): Boolean = memory.parts.any { it.key == key && it.owner.depth > depth }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun rememberPosterTravel(shared: SharedTransitionScope, visibility: AnimatedVisibilityScope, memory: PosterMemory, depth: Int): PosterTravel {
    val motion = LionTheme.tokens.motion
    val gone = visibility.transition.animateFloat({ spring(Settles, motion.slideStiffness, AlmostThere) }, "away") { if (it == EnterExitState.Visible) 0f else 1f }
    return remember(shared, visibility, memory) { PosterTravel(shared, visibility, memory, depth, gone) }
}

/** Null donde no hay pantallas que cambiar, como en una prueba. */
val LocalPosterTravel = staticCompositionLocalOf<PosterTravel?> { null }

/** Cómo se pone un cartel mientras viaja: [pose] va de la del otro lado a la suya, [hasOther] dice si ya hay otro puesto y [words] apaga lo escrito que no viaja. */
@Stable
class PosterMove(val pose: () -> BodyPose, val isMoving: () -> Boolean, internal val hasOther: () -> Boolean, internal val words: () -> Float)

/**
 * La pose de un cartel, que al cambiar de pantalla sale de la que tenía en la otra: la tarjeta y el detalle dibujan el mismo cuerpo en el mismo
 * sitio y con la misma esquina todo el camino. [own] es la suya cuando está quieto.
 */
@Composable
fun rememberPosterMove(look: RoutineLook?, own: BodyPose): PosterMove {
    val travel = LocalPosterTravel.current
    val current by rememberUpdatedState(own)
    if (travel == null || look == null || !LocalMotionEnabled.current) return remember { PosterMove({ current }, { false }, { false }, { 1f }) }
    val posted = remember(travel, look.id) { PosterMemory.Posted(look.id, travel, own) }
    SideEffect { posted.pose = own }
    DisposableEffect(posted) {
        travel.memory.posters += posted
        onDispose { travel.memory.posters -= posted }
    }
    return remember(travel, look.id) {
        PosterMove(
            pose = { travel.across(look.id)?.takeIf { travel.away != 0f }?.let { lerp(current, it, travel.away) } ?: current },
            isMoving = { travel.away != 0f && travel.across(look.id) != null },
            hasOther = { travel.across(look.id) != null },
            words = { if (travel.across(look.id) == null) 1f else travel.words }
        )
    }
}

/**
 * El color y el cuerpo de una rutina, en la tarjeta y en su detalle: al pasar de una a otra no se apaga uno y se enciende el otro, crece o se
 * encoge hasta su sitio. En una misma pantalla solo puede llevarlo uno por rutina.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travels(look: RoutineLook?, move: PosterMove): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (look == null) return this
    SideEffect { travel.memory.looks[look.id] = look }
    if (!LocalMotionEnabled.current) return this
    val motion = LionTheme.tokens.motion
    return with(travel.shared) {
        sharedBounds(
            // Sin fundirse: los dos dibujan lo mismo en el mismo sitio, así que el que llega tapa al que se va y no se nota. Fundir algo que cambia de tamaño
            // obligaba al teléfono a pedir memoria de vídeo en cada fotograma
            rememberSharedContentState("poster-${look.id}"), travel.visibility, enter = EnterTransition.None, exit = ExitTransition.None,
            boundsTransform = { _, _ -> spring(Settles, motion.slideStiffness, Rect.VisibilityThreshold) }, resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            clipInOverlayDuringTransition = remember(move) { CornerClip { move.pose().corner } }
        )
    }
}

/** El recorte de lo que viaja, con la esquina que toque en cada momento. */
@OptIn(ExperimentalSharedTransitionApi::class)
private class CornerClip(private val corner: () -> Dp) : SharedTransitionScope.OverlayClip {
    private val path = Path()

    override fun getClipPath(sharedContentState: SharedTransitionScope.SharedContentState, bounds: Rect, layoutDirection: LayoutDirection, density: Density): Path {
        val radius = with(density) { corner().toPx() }.coerceAtLeast(0f)
        path.rewind()
        if (radius < 0.5f) path.addRect(bounds) else path.addRoundRect(RoundRect(bounds, CornerRadius(radius)))
        return path
    }
}

/** Lo escrito en una tarjeta que no tiene sitio en el detalle: se apaga nada más salir, sin moverse, y vuelve cuando la tarjeta ya está en el suyo. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.staysWith(move: PosterMove): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (!LocalMotionEnabled.current) return this
    // Por encima de los carteles desde que el del otro lado está puesto, aunque aún no se mueva nada: si no, lo tapaba y volvía a salir al arrancar
    return with(travel.shared) { renderInSharedTransitionScopeOverlay(zIndexInOverlay = OverPosters, renderInOverlay = { move.hasOther() }).skipToLookaheadSize() }.graphicsLayer { alpha = move.words() }
}

/** Una rutina que se puede abrir desde aquí sin que su tarjeta viaje: su cartel sale entero al momento, sin pasar por la carga. */
@Composable
fun KeepPoster(look: RoutineLook) {
    val travel = LocalPosterTravel.current ?: return
    SideEffect { travel.memory.looks[look.id] = look }
}

/** El nombre de esa rutina, que hace el mismo viaje que su cartel: crece hasta su sitio en vez de apagarse en uno y encenderse en otro. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travelsName(routineId: String?): Modifier = goes(routineId?.let { "name-$it" }, SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillHeight, Alignment.CenterStart), OverPanel)

/** Una pieza que está en las dos pantallas con otro tamaño: la figura de un ejercicio, su nombre. [key] es la misma en las dos, y en cada una solo la lleva una. Con [turns], en la otra lleva otra letra. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travelsPart(key: String?, turns: Boolean = false): Modifier {
    val isMark = key?.startsWith(TravelKey.MARK) == true
    return goes(key, SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit, Alignment.CenterStart), if (isMark) OnPanel else OnPanel + 0.1f, if (isMark) Meeting.Covers else if (turns) Meeting.Turns else Meeting.Same)
}

/** Un botón que hace lo mismo en las dos pantallas y casi con el mismo ancho: va de un sitio a otro. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travelsButton(key: String?): Modifier = goes(key, SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillBounds, Alignment.Center), OverAll, Meeting.Covers)

/** Las claves de lo que viaja. Dentro de una rutina llevan la rutina: dos abiertas a la vez pueden tener el mismo ejercicio. */
object TravelKey {
    /** Las figuras pasan por debajo de los nombres: al cruzarse, se sigue leyendo. */
    internal const val MARK = "mark-"
    fun mark(exerciseId: String, routineId: String? = null) = "$MARK${routineId.orEmpty()}-$exerciseId"
    fun exercise(exerciseId: String, routineId: String? = null) = "exercise-${routineId.orEmpty()}-$exerciseId"
    fun start(routineId: String) = "start-$routineId"
}

/**
 * Qué hacen al juntarse las dos mitades de lo que viaja. Apagar una mientras se enciende la otra dejaba ver el fondo por las dos a mitad de camino, así que
 * solo se hace, y deprisa, cuando no son iguales.
 */
private enum class Meeting {
    /** Son iguales: solo se dibuja la de la pantalla de más adentro, a la ida y a la vuelta. */
    Same,

    /** Tapan lo que tienen debajo: la de más adentro se enciende encima de la otra, que sigue entera. Así «Empezar» pasa a «Entrenar» sin clarearse. */
    Covers,

    /** El mismo texto con otra letra: cambian la una por la otra a mitad del camino. Si no, el cambio se veía de golpe al llegar. */
    Turns
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun Modifier.goes(key: String?, resize: SharedTransitionScope.ResizeMode, zIndex: Float, meeting: Meeting = Meeting.Same): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (key == null || !LocalMotionEnabled.current) return this
    val motion = LionTheme.tokens.motion
    val part = remember(travel, key) { PosterMemory.Part(key, travel) }
    DisposableEffect(part) {
        travel.memory.parts += part
        onDispose { travel.memory.parts -= part }
    }
    return with(travel.shared) {
        sharedBounds(
            rememberSharedContentState(key), travel.visibility, enter = EnterTransition.None, exit = ExitTransition.None,
            boundsTransform = { _, _ -> spring(Settles, motion.slideStiffness, Rect.VisibilityThreshold) }, resizeMode = resize, zIndexInOverlay = zIndex + travel.depth * DepthStep
        )
    }.graphicsLayer {
        val isCovered = travel.isCovered(key)
        alpha = when {
            isCovered && meeting == Meeting.Same -> 0f
            isCovered && meeting == Meeting.Covers -> 1f
            meeting != Meeting.Same && travel.away != 0f && travel.isAcross(key) -> ((TurnsAt - travel.away) / TurnsIn + 0.5f).coerceIn(0f, 1f)
            else -> 1f
        }
    }
}

/** Lo que va escrito en el cartel del detalle: sale cuando el cartel ya casi está en su sitio, y al volver se apaga lo primero. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.overTravel(move: PosterMove): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (!LocalMotionEnabled.current) return this
    return with(travel.shared) { renderInSharedTransitionScopeOverlay(zIndexInOverlay = UnderPanel, renderInOverlay = { move.hasOther() }) }.graphicsLayer { alpha = move.words() }
}

/**
 * El panel del detalle: sube desde abajo a la vez que crece el cartel y lo tapa, siempre entero. Medio transparente se veía por debajo el corte del cartel.
 * [distance] es lo que recorre. [above] lo pone también por encima de lo escrito. Si el cartel no viaja, porque se viene de otro sitio, no se mueve.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.risesOver(move: PosterMove, above: Boolean = false, distance: GraphicsLayerScope.() -> Float): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (!LocalMotionEnabled.current) return this
    return with(travel.shared) { renderInSharedTransitionScopeOverlay(zIndexInOverlay = if (above) OverPanel else UnderPanel, renderInOverlay = { move.hasOther() }) }
        .graphicsLayer { translationY = if (move.isMoving()) travel.away.coerceAtLeast(0f) * distance() else 0f }
}

/**
 * Lo que lleva dentro un panel con [risesOver]: no sube con él, espera en su sitio y se enciende cuando lo que viaja ya está llegando. Subiendo, sus textos se
 * cruzaban con los nombres. Pide el mismo [distance].
 */
@Composable
fun Modifier.waitsInside(move: PosterMove, distance: GraphicsLayerScope.() -> Float): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (!LocalMotionEnabled.current) return this
    return graphicsLayer {
        translationY = if (move.isMoving()) -travel.away.coerceAtLeast(0f) * distance() else 0f
        alpha = move.words()
        // Puede medir varias pantallas de alto: fundirlo como una sola imagen pedía decenas de megas
        compositingStrategy = CompositingStrategy.ModulateAlpha
    }
}

/** Lo escrito que no viaja, según lo que falte: se apaga nada más salir y vuelve cuando lo que viaja ya está llegando. */
private val PosterTravel.words: Float get() = (1f - away * WordsLeave).coerceIn(0f, 1f)

// Quién va por encima de quién mientras viajan: el cartel, el panel del detalle, sus filas, lo fijo de abajo y el nombre, y el botón
private const val OverPosters = 0.5f
private const val UnderPanel = 1f
private const val OnPanel = 1.5f
private const val OverPanel = 2f
private const val OverAll = 3f

/** Entre dos piezas iguales, encima la de la pantalla de más adentro. */
private const val DepthStep = 0.01f

/** Llega sin pasarse: un cartel entero rebotando marea. */
private const val Settles = 0.9f

/** Con esto por recorrer ya no se nota. */
private const val AlmostThere = 0.001f

/** Lo deprisa que se apaga lo escrito: en el primer quinto del camino. */
private const val WordsLeave = 5f

/** A qué altura del camino cambia lo escrito en un botón, y en cuánto trecho: los dos textos a la vez no se leen. */
private const val TurnsAt = 0.5f
private const val TurnsIn = 0.24f
