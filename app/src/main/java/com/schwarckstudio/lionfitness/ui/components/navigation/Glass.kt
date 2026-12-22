package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.BlurFade
import com.schwarckstudio.lionfitness.ui.components.kit.blurBehind
import com.schwarckstudio.lionfitness.ui.theme.BarMaterial
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import dev.chrisbanes.haze.HazeState

/**
 * El vidrio de la isla y de lo que flota con ella: desenfoca lo que pasa por debajo, con un borde fino y una sombra
 * suave alrededor. Sin desenfoque (Android viejo) queda opaco.
 */
@Composable
fun Modifier.glass(hazeState: HazeState?, shape: Shape = CircleShape): Modifier {
    val fill = LionTheme.colors.Island
    val tokens = LionTheme.tokens.island
    val blurred = hazeState != null && LionTheme.blurEnabled
    return this
        .islandShadow(shape)
        .clip(shape)
        .then(if (blurred) Modifier.blurBehind(hazeState, fill, tokens.blur.dp) else Modifier)
        .background(fill.copy(alpha = if (blurred) tokens.tint else 1f))
        .then(if (tokens.border > 0f) Modifier.outlined(tokens.border.dp, LionTheme.colors.Hairline, shape) else Modifier)
}

/** El borde por dentro. Una silueta que cambia a cada momento se traza directamente: [border] la dibujaría aparte cada vez. */
private fun Modifier.outlined(width: Dp, color: Color, shape: Shape): Modifier =
    if (shape !is SplitShape) border(width, color, shape) else drawWithCache {
        val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
        onDrawWithContent {
            drawContent()
            drawPath(path, color, style = Stroke(width.toPx() * 2))
        }
    }

/** La sombra de todo lo que flota sobre el contenido con la isla. */
@Composable
fun Modifier.islandShadow(shape: Shape = CircleShape): Modifier {
    val tokens = LionTheme.tokens.island
    return softShadow(shape, tokens.shadowBlur.dp, tokens.shadowY.dp, if (LionTheme.isDark) tokens.shadowDark else tokens.shadowLight)
}

/** Sombra difusa solo por fuera de la forma: por dentro ensuciaría el vidrio. */
@Composable
fun Modifier.softShadow(shape: Shape, blur: Dp, offsetY: Dp, alpha: Float): Modifier {
    if (alpha <= 0f) return this
    val color = LionTheme.colors.ShadowColor.copy(alpha = alpha)
    return drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = Path().apply { addOutline(outline) }
        val paint = Paint().apply {
            nativePaint.apply {
                this.color = Color.Transparent.toArgb()
                setShadowLayer(blur.toPx(), 0f, offsetY.toPx(), color.toArgb())
            }
        }
        clipPath(path, ClipOp.Difference) {
            drawIntoCanvas { canvas ->
                if (outline is Outline.Rounded) with(outline.roundRect) {
                    canvas.drawRoundRect(left, top, right, bottom, topLeftCornerRadius.x, topLeftCornerRadius.y, paint)
                } else canvas.drawPath(path, paint)
            }
        }
    }
}

/**
 * El fondo de una barra: lo que pasa por debajo se desenfoca del todo en el borde de la pantalla y cada vez menos hacia
 * el contenido, sin una línea que diga dónde empieza. El degradado ocupa los últimos [BarMaterial.fade] de su alto; si
 * no llega a tanto, entero. El resplandor es de la pantalla y se ve a través. [atBottom] es el espejo, detrás de la isla.
 */
@Composable
fun BarBackdrop(hazeState: HazeState?, height: Dp, material: BarMaterial, modifier: Modifier = Modifier, atBottom: Boolean = false) {
    val background = LionTheme.colors.Background
    val density = LocalDensity.current
    val fade = with(density) {
        val length = material.fade.dp.coerceAtMost(height).toPx()
        if (atBottom) BlurFade(0f, length, toTop = true) else BlurFade(height.toPx() - length, height.toPx())
    }
    val glass = hazeState != null && LionTheme.blurEnabled && material.glass
    val progressive = glass && material.progressive
    val masked = Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        if (fade.end > fade.start) drawRect(fade.mask(), blendMode = BlendMode.DstIn)
    }
    Box(
        modifier.fillMaxWidth().height(height)
            .then(if (progressive) Modifier else masked)
            .then(
                if (glass) Modifier.blurBehind(
                    hazeState!!, background, material.blur.dp, background.copy(alpha = material.tint), material.grain, fade.takeIf { progressive && it.end > it.start }
                ) else Modifier.background(background)
            )
    )
}
