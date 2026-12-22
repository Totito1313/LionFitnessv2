package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.IslandStyle
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs
import kotlin.math.roundToInt

/** Un hueco de la isla: cuánto está abierto, lo que mide abierto y lo que lleva. */
private class Slot(val open: () -> Float, val opened: () -> Float, val content: @Composable () -> Unit)

/**
 * La isla de navegación. El indicador se desliza de una opción a otra y se estira un poco en el
 * camino. Lleva [items] y, al final, el menú. Con [compact] (al bajar por una lista) se encoge para dejar ver el contenido.
 *
 * Una sección de dos caras se abre según [IslandStyle]: dentro de la isla el indicador crece hasta ser una píldora y la
 * segunda cara nace de la primera; con mitosis, la píldora se separa de la isla por la derecha. [face] es la cara que se
 * ve y [facePosition], si algo la mueve poco a poco, por dónde va de una a otra.
 */
@Composable
fun FloatingNavBar(
    items: List<Destination>,
    current: Destination?,
    isMenuOpen: Boolean,
    onNavigate: (Destination) -> Unit,
    onMenuClick: () -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    face: Int = 0,
    onFace: (Int) -> Unit = {},
    facePosition: (() -> Float)? = null
) {
    val island = LionTheme.tokens.island
    val motion = LionTheme.tokens.motion
    val morph = spring<Float>(island.morphDamping, island.morphStiffness)
    // Lo que no está en la isla se abre desde el menú: ahí se marca
    val target = if (current == null && !isMenuOpen) -1 else items.indexOf(current).takeIf { it >= 0 && !isMenuOpen } ?: items.size
    val chosen = items.getOrNull(target)
    val position by animateFloatAsState(target.coerceAtLeast(0).toFloat(), spring(island.damping, island.stiffness), label = "indicator")
    val indicatorAlpha by animateFloatAsState(if (target < 0) 0f else 1f, tween(motion.short), label = "indicatorAlpha")
    val shrink by animateFloatAsState(if (compact && island.shrinks && !isMenuOpen) 1f else 0f, spring(dampingRatio = 0.9f, stiffness = 380f), label = "compact")
    val names by animateFloatAsState(if (island.labels) 1f else 0f, tween(motion.medium), label = "names")
    val divided = island.style == IslandStyle.Mitosis && chosen?.faces?.isNotEmpty() == true
    val split by animateFloatAsState(if (divided) 1f else 0f, morph, label = "split")
    val capsule = RoundedCornerShape((island.roundness * 50).roundToInt())

    BoxWithConstraints(
        modifier
            .graphicsLayer {
                translationX = island.offsetX.dp.toPx()
                scaleX = 1f - island.shrink * shrink
                scaleY = 1f - island.shrink * shrink
                translationY = 5.dp.toPx() * shrink
            }
            .widthIn(max = island.maxWidth.dp)
            .fillMaxWidth()
            .height(island.height.dp)
    ) {
        val inside = maxWidth.value - island.padding * 2
        // La marca de dentro es un círculo, concéntrico con la píldora y con la isla
        val nested = rememberNestedSizes(items)
        val tight = rememberIsTight(items, inside, nested)

        Surface(hazeState, capsule) { if (island.style == IslandStyle.Mitosis) split else 0f }

        val slots = mutableListOf<Slot>()
        fun openness() = slots.maxOfOrNull { it.open() } ?: 0f
        // Con todo abierto los nombres pueden no caber: se van mientras dura
        val closedNames = { names * if (tight) (1f - maxOf(openness(), Split(split, island.splitHold).pinch)).coerceIn(0f, 1f) else 1f }
        items.forEachIndexed { index, item ->
            key(item) {
                val sizes = nested[item]
                val selected = target == index
                if (sizes == null || island.style != IslandStyle.Nested) {
                    slots += Slot({ 0f }, { 0f }) { NavItem(item.label(), selected, { onNavigate(item) }, closedNames) { DestinationIcon(item, it) } }
                } else {
                    val open = animateFloatAsState(if (selected) 1f else 0f, morph, label = "open")
                    val own = rememberFacePosition(selected, face)
                    val at = if (selected && facePosition != null) facePosition else own
                    slots += Slot({ open.value }, { sizes.width(at().coerceIn(0f, 1f), names) }) {
                        FacePair(
                            item.faces, face, at, onFace, sizes, active = selected, open = { open.value }, names = { names },
                            closedName = item.label(), closedNames = closedNames, onOpen = { onNavigate(item) }
                        )
                    }
                }
            }
        }
        slots += Slot({ 0f }, { 0f }) { NavItem(stringResource(R.string.nav_menu_short), target == items.size, onMenuClick, closedNames, Role.Button) { MenuIcon(it) } }

        val last = remember { arrayOfNulls<Destination>(1) }
        if (divided) last[0] = chosen
        Layout(
            modifier = Modifier.fillMaxSize().selectableGroup(),
            contents = listOf(
                {
                    val openAt = { slots.map { it.open().coerceIn(0f, 1f) }.at(position) }
                    Indicator(capsule, { indicatorAlpha }, { 1f + island.stretch * abs(target - position).coerceAtMost(1f) * (1f - openAt()) }, openAt)
                },
                { slots.forEach { slot -> Box(propagateMinConstraints = true) { slot.content() } } },
                {
                    val section = last[0]
                    if (island.style == IslandStyle.Mitosis && section != null && split > 0f) key(section) {
                        DividedPill(section, divided, face, facePosition, onFace) { Split(split, island.splitHold).pinch }
                    }
                }
            )
        ) { (indicator, options, pill), constraints ->
            val pad = island.padding.dp.toPx()
            val height = constraints.maxHeight
            val pillWidth = island.pillWidth.dp.toPx()
            val taken = Split(split, island.splitHold).pinch * (pillWidth + island.splitGap.dp.toPx())
            val widths = slotWidths(constraints.maxWidth - taken - pad * 2, slots.map { it.open() }, slots.map { it.opened() })
            val edges = widths.runningFold(pad) { start, width -> start + width }
            val row = (height - pad * 2).roundToInt().coerceAtLeast(0)
            val placed = options.mapIndexed { index, it ->
                it.measure(Constraints.fixed((edges[index + 1].roundToInt() - edges[index].roundToInt()).coerceAtLeast(0), row))
            }
            val mark = indicator.first().measure(Constraints.fixed(widths.at(position).roundToInt().coerceAtLeast(0), row))
            val side = pill.firstOrNull()?.measure(Constraints.fixed(pillWidth.roundToInt(), height))
            layout(constraints.maxWidth, height) {
                mark.place(edges.at(position).roundToInt(), pad.roundToInt())
                placed.forEachIndexed { index, it -> it.place(edges[index].roundToInt(), pad.roundToInt()) }
                side?.place(constraints.maxWidth - side.width, 0)
            }
        }
    }
}

/** El vidrio de la isla. Con [split] por encima de 0, el de una isla que se está dividiendo o ya está dividida. */
@Composable
private fun BoxScope.Surface(hazeState: HazeState?, capsule: RoundedCornerShape, split: () -> Float) {
    val island = LionTheme.tokens.island
    val progress = split()
    val shape = if (progress <= 0f) capsule else SplitShape(progress, island.pillWidth.dp, island.splitGap.dp, island.splitHold, island.roundness)
    Box(Modifier.matchParentSize().glass(hazeState, shape))
}

/** Lo que marca dónde se está: una sombra gris que, con [open], pasa a ser la píldora de las dos caras. */
@Composable
private fun Indicator(shape: RoundedCornerShape, visible: () -> Float, stretch: () -> Float, open: () -> Float) {
    val colors = LionTheme.colors
    val island = LionTheme.tokens.island
    Box(Modifier.graphicsLayer { scaleX = stretch() }) {
        Box(
            Modifier.matchParentSize().graphicsLayer { alpha = visible() * (1f - open()) }
                .background(colors.TextPrimary.copy(alpha = island.indicator), shape)
        )
        // Solo la alfa de lo que dibuja: con una capa aparte la sombra se cortaría en el borde
        Box(
            Modifier.matchParentSize().graphicsLayer {
                compositingStrategy = CompositingStrategy.ModulateAlpha
                alpha = visible() * open()
            }.islandShadow(shape).background(colors.Segment, shape).border(island.border.dp, colors.Hairline, shape)
        )
    }
}

/** La píldora que se separa de la isla, con las dos caras de [section]. Aparece según se corta. */
@Composable
private fun DividedPill(section: Destination, active: Boolean, face: Int, facePosition: (() -> Float)?, onFace: (Int) -> Unit, pinch: () -> Float) {
    val island = LionTheme.tokens.island
    val own = rememberFacePosition(active, face)
    FacePair(
        section.faces, face, if (active && facePosition != null) facePosition else own, onFace,
        rememberFaceSizes(section.faces, island.pillItem.dp, island.pillWidth.dp),
        Modifier.graphicsLayer { alpha = ((pinch() - 0.35f) / 0.5f).coerceIn(0f, 1f) },
        active = active, open = pinch
    )
}

/** Por dónde va el paso de una cara a la otra. Al entrar en la sección ya está en la que se abre. */
@Composable
internal fun rememberFacePosition(active: Boolean, face: Int): () -> Float {
    val island = LionTheme.tokens.island
    val position = remember { Animatable(face.toFloat()) }
    val entered = remember { booleanArrayOf(active) }
    LaunchedEffect(active, face) {
        if (active && entered[0]) position.animateTo(face.toFloat(), spring(island.damping, island.stiffness))
        else if (active) position.snapTo(face.toFloat())
        entered[0] = active
    }
    return { position.value }
}

/** Lo que mide la píldora de cada sección de dos caras cuando se abre dentro de la isla. */
@Composable
private fun rememberNestedSizes(items: List<Destination>): Map<Destination, FaceSizes> {
    val island = LionTheme.tokens.island
    val cell = (island.height - island.padding * 4).dp
    val width = (if (island.nestedWide) island.nestedWidth else island.nestedSlimWidth).dp
    return items.filter { it.faces.isNotEmpty() }.associateWith { key(it) { rememberFaceSizes(it.faces, cell, width) } }
}

/** Si, con una sección abierta, a las demás opciones no les queda sitio para su nombre. */
@Composable
private fun rememberIsTight(items: List<Destination>, inside: Float, nested: Map<Destination, FaceSizes>): Boolean {
    val island = LionTheme.tokens.island
    val names = items.map { it.label() } + stringResource(R.string.nav_menu_short)
    val measurer = rememberTextMeasurer()
    val style = LionType.nav
    val density = LocalDensity.current
    return remember(names, inside, nested, island, style, density) {
        val longest = with(density) { names.maxOf { measurer.measure(it, style, maxLines = 1).size.width }.toDp().value }
        val room = when (island.style) {
            IslandStyle.Above -> return@remember false
            IslandStyle.Mitosis -> (inside - island.pillWidth - island.splitGap) / names.size
            IslandStyle.Nested -> with(density) { (inside - (nested.values.maxOfOrNull { maxOf(it.width(0f, 1f), it.width(1f, 1f)) } ?: 0f).toDp().value) / (names.size - 1) }
        }
        longest + 2f > room
    }
}

/** Una opción de la isla: el ícono y, según [names], su nombre debajo. */
@Composable
private fun NavItem(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    names: () -> Float,
    role: Role = Role.Tab,
    icon: @Composable (Color) -> Unit
) {
    val haptics = rememberLionHaptics()
    val color = navColor(isActive)
    Layout(
        modifier = Modifier
            .selectable(
                selected = isActive,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = role,
                onClick = {
                    haptics.tick()
                    onClick()
                }
            )
            .semantics { contentDescription = label },
        content = {
            Box(Modifier.size(LionTheme.tokens.island.icon.dp).popWhen(isActive)) { icon(color) }
            Text(label, Modifier.clearAndSetSemantics {}, style = LionType.nav, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    ) { (drawing, name), constraints ->
        val drawn = drawing.measure(Constraints())
        val text = name.measure(Constraints(maxWidth = constraints.maxWidth))
        val shown = names().coerceIn(0f, 1f)
        val gap = NameGap.toPx()
        layout(constraints.maxWidth, constraints.maxHeight) {
            val middle = constraints.maxHeight / 2f
            drawn.place((constraints.maxWidth - drawn.width) / 2, (middle - drawn.height / 2f - (text.height + gap) / 2f * shown).roundToInt())
            text.placeWithLayer((constraints.maxWidth - text.width) / 2, (middle - text.height / 2f + (drawn.height + gap) / 2f).roundToInt()) { alpha = shown }
        }
    }
}

/** Un ícono dibujado desde su trazo SVG, centrado y sin deformarse. */
@Composable
fun DrawSvgPath(
    pathData: String,
    color: Color,
    modifier: Modifier = Modifier.fillMaxSize(),
    style: String = "fill",
    strokeWidth: Float = 1.5f,
    viewportWidth: Float = 20f,
    viewportHeight: Float = 20f
) {
    val path = remember(pathData) {
        SvgPaths.parse(pathData).apply { if (style == "fill_even_odd") fillType = PathFillType.EvenOdd }
    }
    Canvas(modifier) {
        val factor = minOf(size.width / viewportWidth, size.height / viewportHeight)
        val left = (size.width - viewportWidth * factor) / 2f
        val top = (size.height - viewportHeight * factor) / 2f
        translate(left, top) {
            scale(factor, pivot = Offset.Zero) {
                if (style != "stroke") drawPath(path, color)
                if (style == "stroke" || style == "fill_stroke") {
                    drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}
