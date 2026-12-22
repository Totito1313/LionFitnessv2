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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect

/**
 * El vidrio de las barras: desenfoca lo que pasa por debajo, con un borde fino y una sombra suave
 * alrededor. Sin desenfoque (Ajustes o Android viejo) queda opaco.
 */
@Composable
fun Modifier.glass(hazeState: HazeState?, shape: Shape = CircleShape): Modifier {
    val fill = LionTheme.colors.Island
    val blurred = hazeState != null && LionTheme.blurEnabled
    return this
        .softShadow(shape)
        .clip(shape)
        .then(
            if (blurred) Modifier.hazeEffect(hazeState!!, HazeStyle(backgroundColor = fill, blurRadius = 28.dp, tint = null))
            else Modifier
        )
        .background(fill.copy(alpha = if (blurred) 0.68f else 1f))
        .border(1.dp, LionTheme.colors.Hairline, shape)
}

/** Sombra difusa solo por fuera de la forma: por dentro ensuciaría el vidrio. */
@Composable
fun Modifier.softShadow(shape: Shape, blur: Dp = 22.dp, offsetY: Dp = 6.dp, alpha: Float = if (LionTheme.isDark) 0.45f else 0.13f): Modifier {
    val color = LionTheme.colors.ShadowColor.copy(alpha = alpha)
    return drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = Path().apply { addOutline(outline) }
        val paint = Paint().apply {
            asFrameworkPaint().apply {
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

/** El contenido se desenfoca y se apaga hacia el borde de abajo, detrás de la isla, sin una línea que diga dónde empieza. */
@Composable
fun BottomFade(hazeState: HazeState?, height: Dp, modifier: Modifier = Modifier) {
    val color = LionTheme.colors.Background
    val blurred = hazeState != null && LionTheme.blurEnabled
    // Se apaga en los primeros 26 dp, sea cual sea el alto: lo que hay sobre la isla se lee siempre
    val stops = listOf(0f to 0f, 0.15f to 0.08f, 0.35f to 0.3f, 0.65f to 0.72f, 1f to 0.94f)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val length = (26.dp.toPx() / size.height).coerceAtMost(1f)
                val mask = stops.map { (at, alpha) -> at * length to Color.Black.copy(alpha = alpha) } + (1f to Color.Black)
                drawRect(Brush.verticalGradient(*mask.toTypedArray()), blendMode = BlendMode.DstIn)
            }
            .then(if (blurred) Modifier.hazeEffect(hazeState!!, HazeStyle(backgroundColor = color, blurRadius = 16.dp, tint = null)) else Modifier)
            .background(color.copy(alpha = if (blurred) 0.84f else 1f))
    )
}
