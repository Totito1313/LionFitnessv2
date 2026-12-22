package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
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
fun Modifier.softShadow(shape: Shape, blur: Dp = 22.dp, offsetY: Dp = 6.dp): Modifier {
    val color = LionTheme.colors.ShadowColor.copy(alpha = if (LionTheme.isDark) 0.45f else 0.13f)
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

/** Los botones de la barra superior, juntos en una sola pieza de vidrio. */
@Composable
fun GlassButtons(hazeState: HazeState?, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(modifier.height(BarButtonSize).glass(hazeState), verticalAlignment = Alignment.CenterVertically, content = content)
}

/** Un ícono dentro de una pieza de vidrio. */
@Composable
fun GlassIcon(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = LionTheme.colors.TextPrimary) {
    Box(
        modifier = modifier
            .pressable(onClick, scaleDown = 0.86f, haptic = { tap() })
            .size(BarButtonSize)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp)) }
}

val BarButtonSize = 46.dp
