package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.schwarckstudio.lionfitness.domain.logic.placeMenu
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled

/** Por dónde va un menú al abrirse y al cerrarse. Se lee al dibujar. */
@Stable
class MenuMotion internal constructor(open: Boolean) {
    internal val progress = Animatable(if (open) 1f else 0f)
    internal var open by mutableStateOf(open)

    /** Sigue en pantalla: abierto o todavía cerrándose. */
    val isPresent by derivedStateOf { this.open || progress.value > 0f }
}

/** La animación de todos los menús de la app: se abre con un resorte y se cierra en menos tiempo. */
@Composable
fun rememberMenuMotion(open: Boolean): MenuMotion {
    val motion = remember { MenuMotion(false) }
    motion.open = open
    val tokens = LionTheme.tokens.menu
    val moves = LocalMotionEnabled.current
    LaunchedEffect(open, moves) {
        when {
            !moves -> motion.progress.snapTo(if (open) 1f else 0f)
            open -> motion.progress.animateTo(1f, spring(tokens.damping, tokens.stiffness))
            else -> motion.progress.animateTo(0f, tween(tokens.exit, easing = LionEasing))
        }
    }
    return motion
}

/**
 * El menú se despliega desde [origin], el punto que toca su botón: empieza pequeño y recortado y se abre hasta su tamaño, sin
 * estirar las letras. [elevation] es su sombra, que sigue al recorte; sin ella, el recorte deja sitio a la que traiga el menú.
 */
@Composable
fun Modifier.menuReveal(motion: MenuMotion, radius: Dp, elevation: Dp = 0.dp, origin: () -> TransformOrigin): Modifier {
    val tokens = LionTheme.tokens.menu
    val shadowRoom = if (elevation > 0.dp) 0.dp else LionSpace.x28
    return graphicsLayer {
        val at = motion.progress.value
        val from = origin()
        transformOrigin = from
        scaleX = lerp(tokens.scale, 1f, at)
        scaleY = scaleX
        alpha = (at / VisibleAt).coerceIn(0f, 1f)
        shadowElevation = elevation.toPx()
        val opened = at.coerceIn(0f, 1f)
        shape = RevealShape(lerp(tokens.reveal, 1f, opened), from, radius, shadowRoom * opened)
        clip = at < 1f
    }
}

/** En qué parte del recorrido el menú ya se ve del todo. */
private const val VisibleAt = 0.45f

/** La silueta del menú con [open] de su alto y casi todo su ancho, pegada a [origin] y agrandada [room] por cada lado. */
private class RevealShape(private val open: Float, private val origin: TransformOrigin, private val radius: Dp, private val room: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val width = size.width * lerp(open, 1f, 0.5f)
        val height = size.height * open
        val corner = with(density) { radius.toPx() }.coerceAtMost(minOf(width, height) / 2)
        val at = Offset((size.width - width) * origin.pivotFractionX, (size.height - height) * origin.pivotFractionY)
        return Outline.Rounded(RoundRect(Rect(at, Size(width, height)).inflate(with(density) { room.toPx() }), CornerRadius(corner)))
    }

    override fun equals(other: Any?) = other is RevealShape && other.open == open && other.origin == origin && other.radius == radius && other.room == room
    override fun hashCode() = listOf(open, origin, radius, room).hashCode()
}

/**
 * Un menú suelto junto al botón que lo contiene. Con [covering] nace de la esquina del botón y lo tapa. [content] trae su propio
 * fondo; la sombra la pone esto.
 */
@Composable
fun MenuPopup(open: Boolean, onDismiss: () -> Unit, covering: Boolean = false, content: @Composable () -> Unit) {
    val motion = rememberMenuMotion(open)
    if (!motion.isPresent) return
    val tokens = LionTheme.tokens.menu
    val density = LocalDensity.current
    val gap = LionSpace.x6
    val margin = LionSpace.x8
    val provider = remember(density, covering, gap, margin) { MenuPosition(density, gap, margin, covering) }
    Popup(provider, { if (open) onDismiss() }, PopupProperties(focusable = true)) {
        Box(Modifier.deaf(!open).menuReveal(motion, tokens.radius.dp, tokens.shadow.dp) { provider.origin }) { content() }
    }
}

private class MenuPosition(private val density: Density, private val gap: Dp, private val margin: Dp, private val covering: Boolean) : PopupPositionProvider {
    var origin by mutableStateOf(TransformOrigin(0.5f, 0f))
        private set

    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset = with(density) {
        val at = placeMenu(
            anchorBounds.left, anchorBounds.top, anchorBounds.right, anchorBounds.bottom, popupContentSize.width, popupContentSize.height,
            windowSize.width, windowSize.height, gap.roundToPx(), margin.roundToPx(), covering
        )
        origin = TransformOrigin(at.originX, at.originY)
        IntOffset(at.x, at.y)
    }
}
