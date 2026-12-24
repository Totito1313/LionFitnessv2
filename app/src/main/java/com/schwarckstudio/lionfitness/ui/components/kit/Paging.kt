package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlinx.coroutines.flow.drop

/**
 * Cómo se pasa de página con el dedo en toda la app: con correrla un poco basta, y un gesto fuerte pasa hasta [most]. De fábrica hay que
 * llegar a la mitad, y un deslizamiento corto se siente como si no se hubiera leído.
 */
@Composable
fun lionPagerFling(pager: PagerState, most: Int = 1): TargetedFlingBehavior {
    val tokens = LionTheme.tokens.motion
    return PagerDefaults.flingBehavior(
        pager, PagerSnapDistance.atMost(most), snapAnimationSpec = spring(Spring.DampingRatioNoBouncy, tokens.pageStiffness), snapPositionalThreshold = tokens.pagePull
    )
}

/**
 * Une un deslizador con lo elegido fuera de él, [page]. Se avisa de a dónde va y no de dónde se posó: esperar a que pare haría que, al
 * pasar deprisa, lo elegido llegara tarde. Solo se mueve si el cambio viene de fuera: un gesto fuerte pasa por varias páginas, y si hiciera
 * caso a su propio aviso de la primera, daría la vuelta a mitad de camino.
 */
@Composable
fun PagerSync(pager: PagerState, page: Int, onPage: (Int) -> Unit) {
    val told by rememberUpdatedState(onPage)
    val known = remember(pager) { intArrayOf(pager.currentPage) }
    LaunchedEffect(pager, page) {
        if (page == known[0]) return@LaunchedEffect
        known[0] = page
        pager.animateScrollToPage(page)
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.targetPage }.drop(1).collect {
            if (it == known[0]) return@collect
            known[0] = it
            told(it)
        }
    }
}

/** Por dónde va el deslizador, con decimales: 1,5 es a medio camino entre la segunda y la tercera. Se lee al dibujar. */
internal val PagerState.position: Float get() = currentPage + currentPageOffsetFraction
