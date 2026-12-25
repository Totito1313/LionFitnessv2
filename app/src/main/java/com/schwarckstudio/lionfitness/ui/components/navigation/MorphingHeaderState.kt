package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlin.math.roundToInt

/** Las cuentas de un encabezado que primero se encoge ([collapse]) y luego sube al sitio de la barra ([rise]). En píxeles. */
data class HeaderTravel(val collapse: Float, val rise: Float) {
    val total: Float get() = collapse + rise

    /** 0 abierto, 1 encogido. */
    fun collapsed(offset: Float): Float = if (collapse <= 0f) (if (offset > 0f) 1f else 0f) else (offset / collapse).coerceIn(0f, 1f)

    /** 0 bajo la barra, 1 en su sitio. */
    fun risen(offset: Float): Float = if (rise <= 0f) 0f else ((offset - collapse) / rise).coerceIn(0f, 1f)

    /** A qué extremo va al soltarlo; null si no hay nada que mover. */
    fun snap(offset: Float): Float? = when {
        offset <= 0.5f || offset >= total - 0.5f -> null
        offset < collapse / 2f -> 0f
        else -> total
    }
}

/**
 * Un encabezado que se encoge al subir el contenido y ocupa el sitio de la barra superior. La pantalla
 * mueve su contenido con [morphingContent] y la barra dibuja el encabezado.
 *
 * El recorrido se guarda como fracción y no en píxeles: así sigue siendo el mismo si cambia el tamaño.
 */
@Stable
class MorphingHeaderState internal constructor(
    private val fraction: MutableFloatState,
    val expandedPx: Float,
    val barPx: Float,
    private val settling: AnimationSpec<Float>
) {
    private val travel = HeaderTravel(collapse = (expandedPx - barPx).coerceAtLeast(0f), rise = barPx)

    // Cambia con cada gesto: si el encabezado se estaba asentando solo, manda el dedo
    private var gesture = 0

    /** Lo desplazado: de 0, abierto, a [totalPx], encogido y en el sitio de la barra. */
    val offset: Float get() = fraction.floatValue * travel.total
    val totalPx: Float get() = travel.total
    val collapsed: Float get() = travel.collapsed(offset)
    val risen: Float get() = travel.risen(offset)

    /** Alto del encabezado ahora mismo. */
    val heightPx: Float get() = expandedPx - travel.collapse * collapsed

    /** Cuánto ha subido sobre la barra. */
    val shiftPx: Float get() = barPx * risen

    /** Lo que el encabezado añade por debajo de la barra: es lo que baja el contenido. */
    val extraPx: Float get() = heightPx - shiftPx

    /** Mueve el recorrido [delta] píxeles y devuelve lo que de verdad se movió. */
    fun moveBy(delta: Float): Float {
        val before = offset
        val after = (before + delta).coerceIn(0f, travel.total)
        fraction.floatValue = if (travel.total <= 0f) 0f else after / travel.total
        return after - before
    }

    fun grab() {
        gesture++
    }

    /** Lo lleva hasta un extremo: a medias no se queda. [closing]: al de encogido, porque hace falta su sitio. */
    suspend fun settle(closing: Boolean = false) {
        val target = travel.snap(offset)?.let { if (closing) travel.total else it } ?: return
        val mine = ++gesture
        AnimationState(offset).animateTo(target, settling) {
            if (gesture != mine) cancelAnimation() else moveBy(value - offset)
        }
    }

    val connection = object : NestedScrollConnection {
        // Hacia arriba manda el encabezado y la lista espera
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source == NestedScrollSource.UserInput) grab()
            return if (available.y >= 0f) Offset.Zero else Offset(0f, -moveBy(-available.y))
        }

        // Hacia abajo manda la lista: el encabezado solo se abre con lo que ella no usa
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
            if (available.y <= 0f) Offset.Zero else Offset(0f, -moveBy(-available.y))

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            settle()
            return Velocity.Zero
        }
    }
}

/** [expandedHeight] es el alto abierto; encogido mide lo que la barra. */
@Composable
fun rememberMorphingHeaderState(expandedHeight: Dp): MorphingHeaderState {
    val density = LocalDensity.current
    val fraction = rememberSaveable { mutableFloatStateOf(0f) }
    val barHeight = LionTheme.tokens.topBar.height.dp
    val motion = LionTheme.tokens.header
    return remember(fraction, density, expandedHeight, barHeight, motion) {
        with(density) {
            MorphingHeaderState(fraction, expandedHeight.coerceAtLeast(barHeight).toPx(), barHeight.toPx(), spring(motion.damping, motion.stiffness))
        }
    }
}

/** El contenido de una pantalla con encabezado: va justo debajo de él, y al desplazarlo primero lo encoge. */
fun Modifier.morphingContent(header: MorphingHeaderState): Modifier = nestedScroll(header.connection).layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, placeable.height) { placeable.place(0, header.extraPx.roundToInt()) }
}
