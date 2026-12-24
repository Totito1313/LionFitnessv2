package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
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

/** Lo que va escrito en el cartel o lo tapa: mientras viaja queda por encima de él, y aparece cuando ya casi ha llegado. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.overTravel(): Modifier {
    val travel = LocalPosterTravel.current ?: return this
    if (!LocalMotionEnabled.current) return this
    val motion = LionTheme.tokens.motion
    return with(travel.shared) {
        with(travel.visibility) { renderInSharedTransitionScopeOverlay(zIndexInOverlay = 1f).animateEnterExit(fadeIn(tween(motion.medium, motion.quick)), fadeOut(tween(motion.quick))) }
    }
}

/** Llega sin pasarse: un cartel entero rebotando marea. */
private const val Settles = 0.9f
