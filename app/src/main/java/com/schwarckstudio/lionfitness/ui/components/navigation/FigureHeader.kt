package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.ui.components.kit.FallingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.airy
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import kotlin.math.roundToInt

/**
 * Lo que acompaña a la cifra: abierto ocupa todo el ancho, encogido se queda a la derecha con
 * [collapsedWidth]. Con [scales] se achica entero, como un dibujo; sin él se estrecha y su letra no cambia.
 */
class HeaderExtra(
    val height: Dp,
    val collapsedWidth: Dp,
    val scales: Boolean = false,
    val content: @Composable (collapsed: () -> Float) -> Unit
)

/** El dato que resume la pantalla. Con [key] se recuerda que la cifra ya entró girando con la app abierta. */
class HeaderFigure(
    val key: String,
    val label: String,
    val value: String,
    val unit: String? = null,
    val detail: String? = null,
    val detailColor: Color = Color.Unspecified,
    val extra: HeaderExtra? = null,
    /** Un dibujo delante de la cifra, tan alto como ella: se achica con ella. */
    val badge: (@Composable () -> Unit)? = null
)

private val ExtraGap = 14.dp
private val BottomGap = 8.dp
private val BadgeGap = 12.dp

/** Anton trae mucho aire arriba y abajo: la cifra ocupa esto de su tamaño, no lo que dice su letra. */
private const val FigureLine = 1.107f

/** Desde dónde caen, frente a su tamaño. */
private const val DropRoom = 1.2f

/** Una pantalla con encabezado. El alto se calcula con la letra: si la persona la agranda, crece. */
@Composable
fun rememberFigureHeaderState(extraHeight: Dp? = null): MorphingHeaderState {
    val figure = (LionTheme.tokens.header.figure * FigureLine).sp
    val text = with(LocalDensity.current) { LionType.body.lineHeight.toDp() * 2 + figure.toDp() }
    return rememberMorphingHeaderState(text + BottomGap + (extraHeight?.let { it + ExtraGap } ?: 0.dp))
}

/**
 * La cifra grande de una pantalla. Al desplazar el contenido se achica hasta caber en la barra superior,
 * con su nombre encima y lo que la acompaña a la derecha. [piece] viste cada parte, en orden, para que entren una tras otra.
 */
@Composable
fun FigureHeader(state: MorphingHeaderState, header: HeaderFigure, modifier: Modifier = Modifier, piece: @Composable (order: Int) -> Modifier = { Modifier }) {
    val drag = rememberDraggableState { delta -> state.moveBy(-delta) }
    val colors = LionTheme.colors
    val tokens = LionTheme.tokens.header
    val sideMargin = LionTheme.tokens.topBar.side.dp
    val figureLine = (tokens.figure * FigureLine).sp
    val room = with(LocalDensity.current) { (tokens.figure * DropRoom).sp.toDp() }
    Layout(
        modifier = modifier.fillMaxWidth().draggable(
            drag, Orientation.Vertical, enabled = true,
            onDragStarted = { state.grab() }, onDragStopped = { state.settle() }
        ),
        content = {
            Text(
                header.label, Modifier.layoutId("label").then(piece(0)), style = LionType.body, color = colors.TextSecondary,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            FallingFigure(
                // Las cifras caen desde más arriba de su hueco: sin aire, al aparecer salían cortadas
                header.value, LionType.display(tokens.figure.sp, figureLine), Modifier.layoutId("figure").airy(room).then(piece(1)).padding(room),
                unit = header.unit, unitSize = tokens.figure.sp * 0.43f, enterKey = header.key
            )
            Text(
                header.detail.orEmpty(), Modifier.layoutId("detail").then(piece(2)), style = LionType.body,
                color = if (header.detailColor == Color.Unspecified) colors.TextSecondary else header.detailColor,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            header.badge?.let { badge -> Box(Modifier.layoutId("badge").then(piece(1))) { badge() } }
            header.extra?.let { extra -> Box(Modifier.layoutId("extra").then(piece(3))) { extra.content { state.collapsed } } }
        }
    ) { measurables, constraints ->
        val p = state.collapsed
        val side = sideMargin.roundToPx()
        val width = constraints.maxWidth - side * 2
        val height = state.heightPx.roundToInt()
        val bar = state.barPx
        fun child(id: String) = measurables.firstOrNull { it.layoutId == id }
        val line = Constraints(maxWidth = width)
        val extra = header.extra
        val narrow = (extra?.collapsedWidth ?: 0.dp).roundToPx()
        // Encogido, el nombre se queda con lo que deje lo de su derecha
        val beside = if (extra != null) ((width - narrow - ExtraGap.toPx()) / tokens.labelScale).coerceIn(0f, width.toFloat()) else width.toFloat()
        val label = child("label")!!.measure(Constraints(maxWidth = lerp(width.toFloat(), beside, p).roundToInt()))
        // Con una cifra muy larga y la letra grande, antes se achica que se corta
        val figure = child("figure")!!.measure(Constraints())
        val figureHeight = figureLine.toPx()
        val badge = child("badge")?.measure(Constraints.fixed(figureHeight.roundToInt(), figureHeight.roundToInt()))
        val badgeRoom = if (badge != null) badge.width + BadgeGap.toPx() else 0f
        val fit = (width / (figure.width + badgeRoom).coerceAtLeast(1f)).coerceAtMost(1f)
        val detail = child("detail")!!.measure(line)
        val figureAir = (figure.height - figureHeight) / 2f

        val extraWidth = if (extra == null || extra.scales) width else lerp(width.toFloat(), narrow.toFloat(), p).roundToInt()
        val extraHeight = extra?.height?.roundToPx() ?: 0
        val extraPlaceable = child("extra")?.measure(Constraints.fixed(extraWidth, extraHeight))

        // Encogido: el nombre y la cifra, centrados en el alto de la barra. Con la letra grande, se achican más para caber
        val squeeze = ((bar - 4.dp.toPx()) / (label.height * tokens.labelScale + figureHeight * tokens.figureScale)).coerceAtMost(1f)
        val smallFigure = tokens.figureScale * squeeze
        val smallLabel = tokens.labelScale * squeeze
        val stack = label.height * smallLabel + figureHeight * smallFigure
        val figureScale = lerp(fit, smallFigure, p)
        val labelScale = lerp(1f, smallLabel, p)
        val labelY = lerp(0f, (bar - stack) / 2f, p)
        val figureY = lerp(label.height + figureHeight * (1 - fit) / 2f, (bar - stack) / 2f + label.height * smallLabel, p)

        layout(constraints.maxWidth, height) {
            val corner = TransformOrigin(0f, 0f)
            label.placeWithLayer(side, labelY.roundToInt()) {
                scaleX = labelScale; scaleY = labelScale; transformOrigin = corner
            }
            badge?.placeWithLayer(side, figureY.roundToInt()) {
                scaleX = figureScale; scaleY = figureScale; transformOrigin = corner
            }
            figure.placeWithLayer(side + (badgeRoom * figureScale).roundToInt(), (figureY - figureAir * figureScale).roundToInt()) {
                scaleX = figureScale; scaleY = figureScale; transformOrigin = corner
            }
            // Sin nada a la derecha, el detalle se queda con ese sitio; si no cabe, se apaga
            val free = width - maxOf((figure.width + badgeRoom) * smallFigure, label.width * smallLabel) - 16.dp.toPx()
            val stays = extraPlaceable == null && detail.width <= free
            val detailY = figureY + figureHeight * figureScale
            detail.placeWithLayer(
                x = side + if (stays) ((width - detail.width) * p).roundToInt() else 0,
                y = (if (stays) lerp(detailY, (bar - detail.height) / 2f, p) else detailY).roundToInt()
            ) { alpha = if (stays) 1f else (1f - p * 2.5f).coerceIn(0f, 1f) }
            if (extraPlaceable != null) {
                val scale = if (extra!!.scales) lerp(1f, narrow / width.toFloat(), p) else 1f
                val x = side + (width - extraWidth * scale)
                val openY = state.expandedPx - BottomGap.toPx() - extraHeight
                val y = lerp(openY, (bar - extraHeight * scale) / 2f, p)
                extraPlaceable.placeWithLayer(x.roundToInt(), y.roundToInt()) {
                    scaleX = scale; scaleY = scale; transformOrigin = corner
                }
            }
        }
    }
}
