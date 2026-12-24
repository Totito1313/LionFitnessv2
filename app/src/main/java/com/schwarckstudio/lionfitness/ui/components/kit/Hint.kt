package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Los globos de «esto es nuevo» que ya se han visto; null mientras no se sabe. */
@Stable
class Hints(val seen: Set<String>?, val onSeen: (key: String) -> Unit)

val LocalHints = staticCompositionLocalOf { Hints(emptySet()) {} }

/**
 * Enseña algo nuevo una sola vez, en un globo junto a lo que explica: al tocarlo se va y no vuelve. El pico queda a [tail] de su
 * ancho, arriba o, con [below] a false, abajo. [key] lo recuerda: no se cambia.
 *
 * Crece hacia abajo desde donde se pone o, con [rises], hacia arriba. Con [leavesSeen] basta con que haya salido: donde se abre y se cierra sin
 * tocarlo, volvería cada vez.
 *
 * Flota: no ocupa sitio ni empuja a nadie, se pone por encima de lo que haya debajo (o encima) de donde se coloca. En una fila de una
 * lista tiene que ir dentro de lo que señala, no en una fila suya.
 */
@Composable
fun LionHint(key: String, title: String, text: String, modifier: Modifier = Modifier, tail: Float = 0.3f, below: Boolean = true, rises: Boolean = !below, leavesSeen: Boolean = false) {
    val hints = LocalHints.current
    val motion = LionTheme.tokens.motion
    var isGone by remember(key) { mutableStateOf(false) }
    val latest by rememberUpdatedState(hints)
    if (leavesSeen) DisposableEffect(key) { onDispose { if (latest.seen != null && key !in latest.seen.orEmpty()) latest.onSeen(key) } }
    val origin = TransformOrigin(tail, if (below) 0f else 1f)
    AnimatedVisibility(
        hints.seen != null && key !in hints.seen && !isGone, modifier.floating(!rises),
        enter = scaleIn(spring(motion.popDamping, motion.popStiffness), 0.8f, origin) + fadeIn(tween(motion.short)), exit = scaleOut(tween(motion.short), 0.9f, origin) + fadeOut(tween(motion.quick))
    ) {
        val shape = BubbleShape(tail, below)
        Column(
            Modifier.fillMaxWidth().pressable({ isGone = true; hints.onSeen(key) }, scaleDown = motion.pressWide, onClickLabel = stringResource(R.string.kit_hint_seen)).background(LionTheme.colors.Cta, shape)
                .padding(top = if (below) TailHeight else 0.dp, bottom = if (below) 0.dp else TailHeight).padding(horizontal = LionSpace.x16, vertical = LionSpace.x12).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(LionSpace.x2)
        ) {
            Text(title, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.OnCta)
            Text(text, style = LionType.secondary, color = LionTheme.colors.OnCta.copy(alpha = 0.78f))
        }
    }
}

private val TailHeight = 9.dp

/** Se dibuja entero, pero mide cero de alto: lo que viene detrás no se mueve. [down]: desde aquí hacia abajo; si no, hacia arriba. */
private fun Modifier.floating(down: Boolean): Modifier = zIndex(1f).layout { measurable, constraints ->
    val bubble = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    layout(bubble.width, 0) { bubble.place(0, if (down) 0 else -bubble.height, zIndex = 1f) }
}

/** Un rectángulo redondo con un pico. */
private class BubbleShape(private val tail: Float, private val up: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val high = TailHeight.toPx()
        val round = 20.dp.toPx()
        val at = (size.width * tail).coerceIn(round + high, size.width - round - high)
        val body = Path().apply { addRoundRect(RoundRect(Rect(0f, if (up) high else 0f, size.width, if (up) size.height else size.height - high), androidx.compose.ui.geometry.CornerRadius(round))) }
        val point = Path().apply {
            val base = if (up) high + 1f else size.height - high - 1f
            moveTo(at - high, base)
            lineTo(at - high * 0.22f, if (up) high * 0.2f else size.height - high * 0.2f)
            quadraticTo(at, if (up) 0f else size.height, at + high * 0.22f, if (up) high * 0.2f else size.height - high * 0.2f)
            lineTo(at + high, base)
            close()
        }
        Outline.Generic(Path().apply { op(body, point, PathOperation.Union) })
    }
}
