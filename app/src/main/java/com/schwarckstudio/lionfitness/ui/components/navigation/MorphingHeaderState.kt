package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.Spring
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
import kotlin.math.roundToInt

/** Las cuentas de un encabezado que primero se encoge ([collapse]) y luego sube al sitio de la barra ([rise]). En píxeles. */
data class HeaderTravel(val collapse: Float, val rise: Float) {
    val total: Float get() = collapse + rise

    /** 0 abierto, 1 encogido. */
    fun collapsed(offset: Float): Float = if (collapse <= 0f) (if (offset > 0f) 1f else 0f) else (offset / collapse).coerceIn(0f, 1f)

    /** 0 bajo la barra, 1 en su sitio. */
    fun risen(offset: Float): Float = if (rise <= 0f) 0f else ((offset - collapse) / rise).coerceIn(0f, 1f)

    /** Hasta dónde se asienta al soltar el dedo, o null si ya está en un extremo. */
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
    val barPx: Float
) {
    private val travel = HeaderTravel(collapse = (expandedPx - barPx).coerceAtLeast(0f), rise = barPx)

    // Cambia con cada gesto: si el encabezado se estaba asentando solo, manda el dedo
    private var gesture = 0

    val offset: Float get() = fraction.floatValue * travel.total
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

    /** Al soltar a medio camino, se asienta en el extremo más cercano. */
    suspend fun settle() {
        val target = travel.snap(offset) ?: return
        val mine = ++gesture
        AnimationState(offset).animateTo(target, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) {
            if (gesture != mine) cancelAnimation() else moveBy(value - offset)
        }
    }

    val connection = object : NestedScrollConnection {
        // Al subir el contenido, primero se encoge el encabezado
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source == NestedScrollSource.UserInput) grab()
            return if (available.y >= 0f) Offset.Zero else Offset(0f, -moveBy(-available.y))
        }

        // Al bajar, la lista llega arriba y lo que sobra lo abre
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
    return remember(fraction, density, expandedHeight) {
        with(density) { MorphingHeaderState(fraction, expandedHeight.coerceAtLeast(BarHeight).toPx(), BarHeight.toPx()) }
    }
}

/** El contenido de una pantalla con encabezado: va justo debajo de él, y al desplazarlo primero lo encoge. */
fun Modifier.morphingContent(header: MorphingHeaderState): Modifier = nestedScroll(header.connection).layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, placeable.height) { placeable.place(0, header.extraPx.roundToInt()) }
}
