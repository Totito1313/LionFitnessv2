package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val RailHeight = 57.4.dp
private val ThumbInset = 5.dp
private val ThumbSide = RailHeight - ThumbInset * 2

/** Desde aquí, soltar confirma. */
internal const val ConfirmThreshold = 0.85f

/** Lanzado con esta fuerza (px/s), basta con haber pasado la mitad. */
private const val FlingVelocity = 2200f

internal fun slideConfirms(progress: Float, velocity: Float): Boolean =
    progress >= ConfirmThreshold || (velocity > FlingVelocity && progress > 0.5f)

/**
 * Deslizar para confirmar, para lo que no debe pasar por un toque sin querer. Se suelta antes de tiempo y
 * vuelve con un resorte; un toque solo empuja el pulgar, para enseñar el gesto. Para el lector de pantalla es
 * un botón normal.
 */
@Composable
fun LionSlideToConfirm(
    text: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.Primary,
    onColor: Color = contentColorOn(color),
    icon: ImageVector = UiIcons.ChevronRight
) {
    val haptics = rememberLionHaptics()
    val scope = rememberCoroutineScope()
    val confirm by rememberUpdatedState(onConfirm)
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier.fillMaxWidth().height(RailHeight).frostControl(LionShapes.Pill, base = LionTheme.colors.Menu).clearAndSetSemantics {
            role = Role.Button
            contentDescription = text
            onClick(label = text) {
                confirm()
                true
            }
        }
    ) {
        val end = with(density) { (maxWidth - ThumbSide - ThumbInset * 2).toPx() }.coerceAtLeast(1f)
        val rest = remember { Animatable(0f) }
        var dragging by remember { mutableStateOf(false) }
        var dragX by remember { mutableFloatStateOf(0f) }
        var armed by remember { mutableStateOf(false) }
        val x = if (dragging) dragX else rest.value
        val progress = (x / end).coerceIn(0f, 1f)
        val thumbScale by animateFloatAsState(if (dragging) 1.06f else 1f, spring(0.5f, 500f), label = "slideThumb")

        Box(
            Modifier.fillMaxSize()
                .pointerInput(end) {
                    detectTapGestures {
                        haptics.step()
                        scope.launch {
                            rest.animateTo(end * 0.2f, tween(170))
                            rest.animateTo(0f, spring(0.35f, 420f))
                        }
                    }
                }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        dragX = (dragX + delta).coerceIn(0f, end)
                        val now = dragX >= end * ConfirmThreshold
                        if (now != armed) {
                            armed = now
                            if (now) haptics.threshold() else haptics.step()
                        }
                    },
                    onDragStarted = {
                        rest.stop()
                        dragX = rest.value
                        dragging = true
                    },
                    onDragStopped = { velocity ->
                        val done = slideConfirms(dragX / end, velocity)
                        rest.snapTo(dragX)
                        dragging = false
                        armed = false
                        if (done) {
                            haptics.confirm()
                            confirm()
                            rest.animateTo(end, tween(120))
                            // Si no se cerró nada (faltaba un dato), vuelve solo
                            delay(1_400)
                            rest.animateTo(0f, spring(0.6f, 300f))
                        } else rest.animateTo(0f, spring(0.55f, 380f), initialVelocity = velocity)
                    }
                )
        ) {
            Box(
                Modifier.fillMaxHeight().width(ThumbSide + ThumbInset * 2 + with(density) { x.toDp() })
                    .background(color.copy(alpha = 0.12f + 0.22f * progress), LionShapes.Pill)
            )
            Box(Modifier.fillMaxSize().padding(start = ThumbSide + ThumbInset, end = 12.dp), contentAlignment = Alignment.Center) {
                Shimmer(text, Modifier.graphicsLayer { alpha = (1f - progress * 1.5f).coerceIn(0f, 1f) })
            }
            Box(
                Modifier.offset { IntOffset((ThumbInset.toPx() + x).roundToInt(), ThumbInset.roundToPx()) }.size(ThumbSide).scale(thumbScale)
                    .shadow(6.dp, LionShapes.Pill).background(color, LionShapes.Pill),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = onColor, modifier = Modifier.size(24.dp))
            }
        }
    }
}

/** Un brillo pasa por el rótulo de izquierda a derecha: por ahí va el gesto. */
@Composable
private fun Shimmer(text: String, modifier: Modifier) {
    val glint = LionTheme.colors.Background
    val label = @Composable { m: Modifier ->
        Text(
            text, m, color = LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Medium),
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
    if (!LocalMotionEnabled.current) return label(modifier)
    val sweep by rememberInfiniteTransition(label = "shimmer").animateFloat(
        -0.4f, 1.4f, infiniteRepeatable(tween(1_800, delayMillis = 400, easing = LinearEasing), RepeatMode.Restart), label = "shimmerSweep"
    )
    label(
        modifier.graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
            drawContent()
            val center = size.width * sweep
            val band = size.width * 0.35f
            drawRect(
                Brush.linearGradient(
                    listOf(Color.Transparent, glint.copy(alpha = 0.75f), Color.Transparent), Offset(center - band, 0f), Offset(center + band, 0f)
                ),
                blendMode = BlendMode.SrcAtop
            )
        }
    )
}
