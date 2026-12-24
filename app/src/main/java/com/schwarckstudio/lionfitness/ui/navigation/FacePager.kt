package com.schwarckstudio.lionfitness.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.SwipeTwice
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.navigation.Face
import com.schwarckstudio.lionfitness.ui.components.navigation.islandShadow
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import kotlinx.coroutines.delay

/** Por dónde va el paso de una cara a la otra: 0, la primera; 1, la segunda. */
internal val PagerState.facePosition: Float get() = currentPage + currentPageOffsetFraction

/**
 * Las dos caras de una sección, una al lado de la otra: se pasa deslizando, y la píldora sigue al dedo. La que tiene sus
 * propias pestañas ([Face.hasTabs]) no se deja sin querer: para salir de ella hay que deslizar dos veces.
 */
@Composable
internal fun FacePager(pager: PagerState, faces: List<Face>, screen: Screen, onFace: (Screen) -> Unit, page: @Composable (Screen) -> Unit) {
    val index = faces.indexOfFirst { it.screen == screen }.coerceAtLeast(0)
    val motion = LionTheme.tokens.motion
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    val change by rememberUpdatedState(onFace)
    val target by rememberUpdatedState(index)
    LaunchedEffect(index) {
        if (!dragged && pager.targetPage != index) pager.animateScrollToPage(index, animationSpec = spring(motion.slideDamping.coerceAtLeast(NoBounce), motion.slideStiffness))
    }
    // La que ocupa más pantalla es la actual, también mientras se arrastra; en un paso ya pedido no se cuenta el camino
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage.takeIf { dragged || !pager.isScrollInProgress || pager.targetPage == it } }.collect {
            if (it != null && it != target) change(faces[it].screen)
        }
    }
    HorizontalPager(pager, Modifier.fillMaxSize(), key = { faces[it].screen.toString() }, flingBehavior = lionPagerFling(pager)) {
        val face = faces[it]
        if (face.hasTabs && it > 0) LeavingTwice(faces[it - 1]) { page(face.screen) } else page(face.screen)
    }
}

/** Una página se asienta sin pasarse: del otro lado no hay nada que enseñar. */
private const val NoBounce = 1f

/** [content] frena el primer deslizamiento hacia [previous], que asoma por la izquierda para decir que hace falta otro. */
@Composable
private fun LeavingTwice(previous: Face, content: @Composable () -> Unit) {
    val motion = LionTheme.tokens.motion
    val haptics = rememberLionHaptics()
    val enough = with(LocalDensity.current) { LionTheme.tokens.motion.leavePull.dp.toPx() }
    val guard = remember(enough) { LeaveGuard(SwipeTwice(enough), enough) { haptics.threshold() } }
    LaunchedEffect(guard.warnings) {
        if (!guard.warned) return@LaunchedEffect
        delay(motion.leaveWait.toLong())
        guard.forget()
    }
    val shown by animateFloatAsState(
        if (guard.warned) 1f else guard.pull, spring(motion.slideDamping, motion.slideStiffness), label = "leave"
    )
    Box(Modifier.fillMaxSize().nestedScroll(guard)) {
        val shift = LionTheme.tokens.motion.leaveShift.dp
        Box(Modifier.fillMaxSize().graphicsLayer { translationX = guard.pull * shift.toPx() }) { content() }
        if (shown > 0.01f) LeaveHint(previous, guard.warned, Modifier.align(Alignment.CenterStart).graphicsLayer {
            translationX = (shown - 1f) * size.width
            alpha = (shown * 2f).coerceIn(0f, 1f)
        })
    }
}

/** Lo que asoma: el dibujo de la cara a la que se va y, ya avisado, qué hay que hacer. */
@Composable
private fun LeaveHint(previous: Face, warned: Boolean, modifier: Modifier) {
    val name = stringResource(previous.label)
    val text = stringResource(R.string.swipe_again, name)
    Row(
        modifier.padding(start = LionSpace.x12).islandShadow().clip(CircleShape).background(LionTheme.colors.Cta)
            .semantics { liveRegion = LiveRegionMode.Polite; if (warned) contentDescription = text }
            .padding(horizontal = LionSpace.x16, vertical = LionSpace.x12),
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x10), verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(20.dp)) { previous.icon(LionTheme.colors.OnCta) }
        Text(text, Modifier.clearAndSetSemantics {}, style = LionType.body, color = LionTheme.colors.OnCta, maxLines = 1)
    }
}


/** Lleva los deslizamientos que sobran de las pestañas a [rule], y a la pantalla lo que hay que enseñar. */
@Stable
private class LeaveGuard(private val rule: SwipeTwice, private val enough: Float, private val onWarn: () -> Unit) : NestedScrollConnection {
    /** De 0 a 1, cuánto falta para que el tirón cuente. */
    var pull by mutableFloatStateOf(0f)
        private set
    var warned by mutableStateOf(false)
        private set
    /** Cuántas veces se ha avisado: cada una vuelve a contar el tiempo. */
    var warnings by mutableIntStateOf(0)
        private set

    fun forget() {
        rule.forget()
        warned = false
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput) return Offset.Zero
        val held = rule.drag(consumed.x, available.x)
        // Ya sale: el aviso sobra
        if (available.x > 0f && held == 0f) warned = false
        pull = (rule.pull / enough).coerceIn(0f, 1f)
        return Offset(held, 0f)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        val held = rule.pull > 0f
        if (rule.release()) {
            warnings++
            onWarn()
        }
        warned = rule.isArmed
        pull = 0f
        // Un tirón que se queda no puede salir luego con el impulso
        return if (held) Velocity(available.x, 0f) else Velocity.Zero
    }
}
