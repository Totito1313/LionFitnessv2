package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPose
import com.schwarckstudio.lionfitness.ui.components.exercises.lerp
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled

/** Lo que recuerdan entre sí las pantallas: las rutinas que se han enseñado y cómo están puestos los carteles que hay ahora mismo delante. */
@Stable
class PosterMemory {
    internal val looks = mutableMapOf<String, RoutineLook>()
    internal val posters = mutableStateListOf<Posted>()

    internal class Posted(val routineId: String, val owner: Any, pose: BodyPose) {
        var pose by mutableStateOf(pose)
    }
}

/**
 * Lleva el cartel de una rutina de una pantalla a otra. Recuerda las que se han enseñado: el detalle tarda un momento en leer lo suyo y
 * sin eso la tarjeta no tendría en qué convertirse.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Stable
class PosterTravel(internal val shared: SharedTransitionScope, internal val visibility: AnimatedVisibilityScope, internal val memory: PosterMemory) {
    fun lookOf(routineId: String): RoutineLook? = memory.looks[routineId]

    /** Cómo está puesto el cartel de esa rutina en la otra pantalla, la que se va o la que llega. */
    internal fun across(routineId: String): BodyPose? = memory.posters.firstOrNull { it.routineId == routineId && it.owner !== this }?.pose
}

/** Null donde no hay pantallas que cambiar, como en una prueba. */
val LocalPosterTravel = staticCompositionLocalOf<PosterTravel?> { null }

/** Cómo se pone un cartel mientras viaja: [pose] va de la del otro lado a la suya, y [words] apaga lo escrito que no viaja. */
@Stable
class PosterMove(val pose: () -> BodyPose, val isMoving: () -> Boolean, internal val words: () -> Float)

/**
 * La pose de un cartel, que al cambiar de pantalla sale de la que tenía en la otra: la tarjeta y el detalle dibujan el mismo cuerpo en el mismo
 * sitio y con la misma esquina todo el camino. [own] es la suya cuando está quieto.
 */
@Composable
fun rememberPosterMove(look: RoutineLook?, own: BodyPose): PosterMove {
    val travel = LocalPosterTravel.current
    val current by rememberUpdatedState(own)
    if (travel == null || look == null || !LocalMotionEnabled.current) return remember { PosterMove({ current }, { false }, { 1f }) }
    val motion = LionTheme.tokens.motion
    val away = travel.visibility.transition.animateFloat({ spring(Settles, motion.slideStiffness, AlmostThere) }, "poster") { if (it == EnterExitState.Visible) 0f else 1f }
    val posted = remember(travel, look.id) { PosterMemory.Posted(look.id, travel, own) }
    SideEffect { posted.pose = own }
    DisposableEffect(posted) {
        travel.memory.posters += posted
        onDispose { travel.memory.posters -= posted }
    }
    return remember(travel, look.id) {
        PosterMove(
            pose = { travel.across(look.id)?.takeIf { away.value != 0f }?.let { lerp(current, it, away.value) } ?: current },
            isMoving = { away.value != 0f && travel.across(look.id) != null },
            words = { if (travel.across(look.id) == null) 1f else (1f - away.value * WordsLeave).coerceIn(0f, 1f) }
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
    // Por encima de los carteles, que el del otro lado ya está puesto
    return with(travel.shared) { renderInSharedTransitionScopeOverlay(zIndexInOverlay = OverPosters, renderInOverlay = { move.isMoving() }).skipToLookaheadSize() }.graphicsLayer { alpha = move.words() }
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

/** Una pieza que está en las dos pantallas con otro tamaño: la figura de un ejercicio, su nombre. [key] es la misma en las dos, y en cada una solo la lleva una. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travelsPart(key: String?): Modifier =
    goes(key, SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit, Alignment.CenterStart), if (key?.startsWith(TravelKey.MARK) == true) OnPanel else OnPanel + 0.1f)

/** Un botón que hace lo mismo en las dos pantallas y casi con el mismo ancho: va de un sitio a otro. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travelsButton(key: String?): Modifier = goes(key, SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillBounds, Alignment.Center), OverAll)

/** Las claves de lo que viaja. Dentro de una rutina llevan la rutina: dos abiertas a la vez pueden tener el mismo ejercicio. */
object TravelKey {
    /** Las figuras pasan por debajo de los nombres: al cruzarse, se sigue leyendo. */
    internal const val MARK = "mark-"
    fun mark(exerciseId: String, routineId: String? = null) = "$MARK${routineId.orEmpty()}-$exerciseId"
    fun exercise(exerciseId: String, routineId: String? = null) = "exercise-${routineId.orEmpty()}-$exerciseId"
    fun start(routineId: String) = "start-$routineId"
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun Modifier.goes(key: String?, resize: SharedTransitionScope.ResizeMode, zIndex: Float): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (key == null || !LocalMotionEnabled.current) return this
    val motion = LionTheme.tokens.motion
    return with(travel.shared) {
        sharedBounds(
            rememberSharedContentState(key), travel.visibility, enter = fadeIn(tween(motion.short)), exit = fadeOut(tween(motion.short)),
            boundsTransform = { _, _ -> spring(Settles, motion.slideStiffness, Rect.VisibilityThreshold) }, resizeMode = resize, zIndexInOverlay = zIndex
        )
    }
}

/**
 * Lo que va escrito en el cartel o lo tapa: mientras viaja queda por encima de él. Con [rises], sube desde abajo a la vez que aparece, para que
 * no quede un hueco entre lo que se va y lo que llega. [above] lo pone también por encima de los demás que lo usan.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.overTravel(rises: Boolean = false, above: Boolean = false): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (!LocalMotionEnabled.current) return this
    val motion = LionTheme.tokens.motion
    val wait = if (rises) LionTheme.tokens.swap.wait else motion.quick
    val far = LionSpace.action
    val transition = travel.visibility.transition
    val seen = transition.animateFloat({ if (targetState == EnterExitState.Visible) tween(motion.medium, wait, LinearEasing) else tween(motion.quick) }, "over") { if (it == EnterExitState.Visible) 1f else 0f }
    return with(travel.shared) { renderInSharedTransitionScopeOverlay(zIndexInOverlay = if (above) OverPanel else UnderPanel) }.graphicsLayer {
        alpha = seen.value
        // El panel puede medir varias pantallas de alto: fundirlo como una sola imagen pedía decenas de megas
        compositingStrategy = CompositingStrategy.ModulateAlpha
        if (rises && transition.targetState == EnterExitState.Visible) translationY = (1f - LionEasing.transform(seen.value)) * far.toPx()
    }
}

// Quién va por encima de quién mientras viajan: el cartel, el panel del detalle, sus filas, lo fijo de abajo y el nombre, y el botón
private const val OverPosters = 0.5f
private const val UnderPanel = 1f
private const val OnPanel = 1.5f
private const val OverPanel = 2f
private const val OverAll = 3f

/** Llega sin pasarse: un cartel entero rebotando marea. */
private const val Settles = 0.9f

/** Con esto por recorrer ya no se nota. */
private const val AlmostThere = 0.001f

/** Lo deprisa que se apaga lo escrito: en el primer tercio del camino. */
private const val WordsLeave = 3f
