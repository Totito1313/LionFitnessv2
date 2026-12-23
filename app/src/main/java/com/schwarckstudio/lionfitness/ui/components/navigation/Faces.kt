package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/** Una de las dos caras de una sección: su pantalla, su nombre y su dibujo. [hasTabs], si dentro tiene pestañas que también se deslizan. */
class Face(val screen: Screen, @param:StringRes val label: Int, val hasTabs: Boolean = false, val icon: @Composable (Color) -> Unit)

/** Las dos caras de una sección (Entrenos y Rutinas, Músculos y Composición); vacía si solo tiene una. La primera lleva el dibujo de la sección. */
val Destination.faces: List<Face>
    get() = when (this) {
        Destination.Training -> TrainingFaces
        Destination.Body -> BodyFaces
        else -> emptyList()
    }

private val TrainingFaces = listOf(
    Face(Screen.Workouts, R.string.nav_workouts_short) { DestinationIcon(Destination.Training, it) },
    Face(Screen.Routines, R.string.nav_routines, hasTabs = true) { DrawSvgPath(SvgPaths.ROUTINE_LIST, it, viewportWidth = 24f, viewportHeight = 24f) }
)
private val BodyFaces = listOf(
    Face(Screen.Muscles, R.string.muscles_title) { DestinationIcon(Destination.Body, it) },
    Face(Screen.BodyMeasurements, R.string.nav_body_composition) {
        DrawSvgPath(SvgPaths.MEASURE_FILL, it, style = "fill_even_odd")
        DrawSvgPath(SvgPaths.MEASURE_STROKE, it, style = "stroke")
    }
)

/** Lo que mide el par de caras, en píxeles: [base] con los íconos solos; con los nombres, lo que pida el de la elegida. */
internal class FaceSizes(val cell: Float, private val base: Float, private val named: List<Float>) {
    /** El ancho de cada cara cuando es la elegida. */
    fun chosen(face: Int, names: Float): Float = lerp(cell, named[face], names)
    fun chosen(position: Float, names: Float): Float = lerp(chosen(0, names), chosen(1, names), position)
    fun width(position: Float, names: Float): Float = base + chosen(position, names) - cell
}

/** [cell] es el ancho de la marca de la elegida y [width] el del par entero. */
@Composable
internal fun rememberFaceSizes(faces: List<Face>, cell: Dp, width: Dp): FaceSizes {
    val measurer = rememberTextMeasurer()
    val style = LionType.nav
    val names = faces.map { stringResource(it.label) }
    val density = LocalDensity.current
    return remember(names, cell, width, style, density) {
        with(density) {
            FaceSizes(cell.toPx(), width.toPx(), names.map { max(cell.toPx(), measurer.measure(it, style, maxLines = 1).size.width + NameSide.toPx() * 2) })
        }
    }
}

private val NameSide = 10.dp

/** El aire entre un ícono de la isla y su nombre. */
internal val NameGap = 3.dp

/**
 * Las dos caras de una sección, con la elegida marcada. [position] va de 0 a 1 y puede seguir al dedo. Con [open] en 0 solo
 * se ve la primera, centrada y con el nombre de la sección ([closedName]): al abrirse, la segunda nace de ella.
 * Con [names] la elegida lleva su nombre debajo.
 */
@Composable
internal fun FacePair(
    faces: List<Face>,
    selected: Int,
    position: () -> Float,
    onSelect: (Int) -> Unit,
    sizes: FaceSizes,
    modifier: Modifier = Modifier,
    active: Boolean = true,
    open: () -> Float = { 1f },
    names: () -> Float = { 0f },
    closedName: String? = null,
    closedNames: () -> Float = { 0f },
    onOpen: () -> Unit = {}
) {
    val island = LionTheme.tokens.island
    val colors = LionTheme.colors
    val haptics = rememberLionHaptics()
    Layout(
        modifier = modifier.selectableGroup(),
        contents = listOf(
            { Box(Modifier.graphicsLayer { alpha = open().coerceIn(0f, 1f) }.background(colors.TextPrimary.copy(alpha = island.indicator), CircleShape)) },
            {
                if (active) faces.forEachIndexed { index, face ->
                    Target(stringResource(face.label), index == selected) {
                        haptics.tick()
                        onSelect(index)
                    }
                } else if (closedName != null) Target(closedName, false) {
                    haptics.tick()
                    onOpen()
                }
            },
            { faces.forEachIndexed { index, face -> FaceIcon(active && index == selected, face.icon) } },
            {
                faces.forEachIndexed { index, face -> FaceName(stringResource(face.label), active && index == selected) }
                if (closedName != null) FaceName(closedName, active)
            }
        )
    ) { (mark, targets, icons, texts), constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val pad = island.padding.dp.toPx()
        val at = position().coerceIn(0f, 1f)
        val opened = open()
        val named = names()
        val markWidth = sizes.chosen(at, named)
        val markLeft = lerp(width / 2f - markWidth / 2f, lerp(pad, width - pad - markWidth, at), opened)
        val marked = mark.first().measure(Constraints.fixed(markWidth.roundToInt().coerceAtLeast(0), (height - pad * 2).roundToInt().coerceAtLeast(0)))
        val drawn = icons.map { it.measure(Constraints()) }
        val written = texts.map { it.measure(Constraints()) }
        // Dónde va el centro de cada ícono, y cuánto de su nombre se ve
        val first = pad + lerp(sizes.chosen(0, named), sizes.cell, at) / 2f
        val second = width - pad - lerp(sizes.cell, sizes.chosen(1, named), at) / 2f
        val centers = listOf(lerp(width / 2f, first, opened), lerp(width / 2f, second, opened))
        val middle = if (targets.size == 2) ((first + second) / 2f).roundToInt() else width
        val touch = targets.mapIndexed { index, it -> it.measure(Constraints.fixed((if (index == 0) middle else width - middle).coerceAtLeast(0), height)) }
        val shown = List(2) { (1f - abs(at - it) * 1.6f).coerceIn(0f, 1f) * named * opened.coerceIn(0f, 1f) }
        val closed = if (closedName == null) 0f else closedNames() * (1f - opened).coerceIn(0f, 1f)
        layout(width, height) {
            marked.place(markLeft.roundToInt(), pad.roundToInt())
            touch.forEachIndexed { index, it -> it.place(if (index == 0) 0 else middle, 0) }
            fun line(index: Int, icon: Int, amount: Float) {
                val text = written[index]
                val drop = (drawn[icon].height + NameGap.toPx()) / 2f
                text.placeWithLayer(
                    (centers[icon] - text.width / 2f).roundToInt(), (height / 2f - text.height / 2f + drop).roundToInt()
                ) { alpha = amount }
            }
            drawn.forEachIndexed { index, icon ->
                val rise = (written[index].height + NameGap.toPx()) / 2f * (shown[index] + if (index == 0) closed else 0f).coerceAtMost(1f)
                val born = if (index == 0) 1f else opened.coerceIn(0f, 1.2f)
                icon.placeWithLayer((centers[index] - icon.width / 2f).roundToInt(), (height / 2f - icon.height / 2f - rise).roundToInt()) {
                    alpha = born.coerceAtMost(1f)
                    scaleX = born
                    scaleY = born
                }
                line(index, index, shown[index])
            }
            if (closedName != null) line(2, 0, closed)
        }
    }
}

@Composable
private fun Target(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .selectable(selected, remember { MutableInteractionSource() }, indication = null, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = label }
    )
}

@Composable
private fun FaceIcon(selected: Boolean, icon: @Composable (Color) -> Unit) {
    Box(Modifier.size(LionTheme.tokens.island.icon.dp).popWhen(selected)) { icon(navColor(selected)) }
}

@Composable
private fun FaceName(text: String, selected: Boolean) {
    Text(text, Modifier.clearAndSetSemantics {}, style = LionType.nav, color = navColor(selected), maxLines = 1, softWrap = false)
}

/** El color de lo que se elige en la isla. */
@Composable
internal fun navColor(selected: Boolean): Color {
    val color by animateColorAsState(
        if (selected) LionTheme.colors.TextPrimary else LionTheme.colors.InactiveColor, tween(LionTheme.tokens.motion.short), label = "navColor"
    )
    return color
}

/** El ícono da un salto al elegirse. */
@Composable
internal fun Modifier.popWhen(selected: Boolean): Modifier {
    val pop = remember { Animatable(1f) }
    val motion = LionTheme.tokens.motion
    LaunchedEffect(selected) {
        if (selected) {
            pop.snapTo(0.72f)
            pop.animateTo(1f, spring(motion.popDamping, motion.popStiffness))
        }
    }
    return graphicsLayer {
        scaleX = pop.value
        scaleY = pop.value
    }
}

/** La píldora suelta que alterna entre las dos caras de una sección, encima de la isla. */
@Composable
fun FacePill(faces: List<Face>, selected: Int, position: () -> Float, onSelect: (Int) -> Unit, hazeState: HazeState?, modifier: Modifier = Modifier) {
    val island = LionTheme.tokens.island
    FacePair(
        faces, selected, position, onSelect, rememberFaceSizes(faces, island.pillItem.dp, island.pillWidth.dp),
        modifier.width(island.pillWidth.dp).height(island.rowHeight.dp).glass(hazeState)
    )
}
