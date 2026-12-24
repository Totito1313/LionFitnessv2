package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled

/**
 * Lleva el cartel de una rutina de una pantalla a otra. Recuerda las que se han enseñado: el detalle tarda un momento en leer lo suyo y
 * sin eso la tarjeta no tendría en qué convertirse.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Stable
class PosterTravel(internal val shared: SharedTransitionScope, internal val visibility: AnimatedVisibilityScope, private val seen: MutableMap<String, RoutineLook>) {
    fun lookOf(routineId: String): RoutineLook? = seen[routineId]

    internal fun remember(look: RoutineLook) {
        seen[look.id] = look
    }
}

/** Null donde no hay pantallas que cambiar, como en una prueba. */
val LocalPosterTravel = staticCompositionLocalOf<PosterTravel?> { null }

/**
 * El color y el cuerpo de una rutina, en la tarjeta y en su detalle: al pasar de una a otra no se apaga uno y se enciende el otro, crece o se
 * encoge hasta su sitio. En una misma pantalla solo puede llevarlo uno por rutina.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travels(look: RoutineLook?, shape: Shape): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (look == null) return this
    SideEffect { travel.remember(look) }
    if (!LocalMotionEnabled.current) return this
    val motion = LionTheme.tokens.motion
    return with(travel.shared) {
        sharedBounds(
            rememberSharedContentState("poster-${look.id}"), travel.visibility, enter = fadeIn(tween(motion.short)), exit = fadeOut(tween(motion.medium)),
            boundsTransform = { _, _ -> spring(Settles, motion.slideStiffness) }, clipInOverlayDuringTransition = OverlayClip(shape)
        )
    }
}

/** Una rutina que se puede abrir desde aquí sin que su tarjeta viaje: su cartel sale entero al momento, sin pasar por la carga. */
@Composable
fun KeepPoster(look: RoutineLook) {
    val travel = LocalPosterTravel.current ?: return
    SideEffect { travel.remember(look) }
}

/** El nombre de esa rutina, que hace el mismo viaje que su cartel: crece hasta su sitio en vez de apagarse en uno y encenderse en otro. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travelsName(routineId: String?): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (routineId == null || !LocalMotionEnabled.current) return this
    val motion = LionTheme.tokens.motion
    return with(travel.shared) {
        sharedBounds(
            rememberSharedContentState("name-$routineId"), travel.visibility, enter = fadeIn(tween(motion.short)), exit = fadeOut(tween(motion.short)), boundsTransform = { _, _ -> spring(Settles, motion.slideStiffness) },
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillHeight, Alignment.CenterStart), zIndexInOverlay = OverPanel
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
    val far = with(LocalDensity.current) { LionSpace.action.roundToPx() }
    val enter = fadeIn(tween(motion.medium, wait)).let { if (rises) it + slideInVertically(tween(motion.medium, wait, LionEasing)) { far } else it }
    return with(travel.shared) {
        with(travel.visibility) { renderInSharedTransitionScopeOverlay(zIndexInOverlay = if (above) OverPanel else 1f).animateEnterExit(enter, fadeOut(tween(motion.quick))) }
    }
}

/** Por encima del panel del detalle, que ya va por encima del cartel. */
private const val OverPanel = 2f

/** Llega sin pasarse: un cartel entero rebotando marea. */
private const val Settles = 0.9f
