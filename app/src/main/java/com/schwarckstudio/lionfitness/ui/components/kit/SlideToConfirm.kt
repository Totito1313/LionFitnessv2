package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.SlideTokens
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lanzado con esta fuerza (px/s), basta con haber pasado la mitad. */
private const val FlingVelocity = 2200f

/** En qué va lo confirmado. Mientras no está en [Idle], el pulgar espera al final y no se puede arrastrar. */
enum class SlideState { Idle, Working, Done }

internal fun slideConfirms(progress: Float, velocity: Float, threshold: Float = SlideTokens().threshold): Boolean =
    progress >= threshold || (velocity > FlingVelocity && progress > 0.5f)

/**
 * Deslizar para confirmar, para lo que no debe pasar por un toque sin querer. Se suelta antes de tiempo y
 * vuelve con un resorte; un toque solo empuja el pulgar, para enseñar el gesto. Para el lector de pantalla es
 * un botón normal.
 *
 * Con [state] cuenta lo que pasa después: una ruedita mientras se hace y un visto sobre verde al terminar.
 */
@Composable
fun LionSlideToConfirm(
    text: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.Primary,
    onColor: Color = contentColorOn(color),
    icon: ImageVector = UiIcons.ChevronRight,
    state: SlideState = SlideState.Idle,
    enabled: Boolean = true,
    workingText: String = stringResource(R.string.kit_saving),
    doneText: String = stringResource(R.string.kit_done)
) {
    val haptics = rememberLionHaptics()
    val scope = rememberCoroutineScope()
    val tokens = LionTheme.tokens.slide
    val motion = LionTheme.tokens.motion
    val back = spring<Float>(motion.slideDamping, motion.slideStiffness)
    val railHeight = tokens.height.dp
    val inset = tokens.inset.dp
    val thumbSide = railHeight - inset * 2
    val confirm by rememberUpdatedState(onConfirm)
    val density = LocalDensity.current
    val now by rememberUpdatedState(state)
    val active = enabled && state == SlideState.Idle
    val done = state == SlideState.Done
    val green = LionTheme.colors.SuccessFill
    val thumb by animateColorAsState(
        when {
            done -> green
            !enabled && state == SlideState.Idle -> LionTheme.colors.Separator
            else -> color
        },
        label = "slideColor"
    )
    val onThumb by animateColorAsState(if (done) LionTheme.colors.OnDark else if (enabled) onColor else LionTheme.colors.TextSecondary, label = "slideIcon")

    BoxWithConstraints(
        modifier.fillMaxWidth().height(railHeight).frostControl(LionShapes.Pill).clearAndSetSemantics {
            role = Role.Button
            contentDescription = text
            if (state != SlideState.Idle) stateDescription = if (done) doneText else workingText
            if (active) onClick(label = text) {
                confirm()
                true
            } else disabled()
        }
    ) {
        val end = with(density) { (maxWidth - thumbSide - inset * 2).toPx() }.coerceAtLeast(1f)
        val rest = remember { Animatable(0f) }
        var dragging by remember { mutableStateOf(false) }
        var dragX by remember { mutableFloatStateOf(0f) }
        var armed by remember { mutableStateOf(false) }
        val x = if (dragging) dragX else rest.value
        val progress = (x / end).coerceIn(0f, 1f)
        val thumbScale by animateFloatAsState(if (dragging) 1.06f else 1f, spring(motion.popDamping, motion.popStiffness), label = "slideThumb")
        val fill by animateFloatAsState(if (done) 1f else 0.12f + 0.22f * progress, label = "slideFill")

        LaunchedEffect(state, end) {
            if (state != SlideState.Idle) rest.animateTo(end, tween(motion.short))
            else if (!dragging && rest.value > 0f) rest.animateTo(0f, back)
        }

        Box(
            Modifier.fillMaxSize()
                .pointerInput(end, active) {
                    if (active) detectTapGestures {
                        haptics.step()
                        scope.launch {
                            rest.animateTo(end * NudgeShare, tween(motion.short))
                            rest.animateTo(0f, spring(motion.popDamping, motion.popStiffness))
                        }
                    }
                }
                .draggable(
                    enabled = active,
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        dragX = (dragX + delta).coerceIn(0f, end)
                        val past = dragX >= end * tokens.threshold
                        if (past != armed) {
                            armed = past
                            if (past) haptics.threshold() else haptics.step()
                        }
                    },
                    onDragStarted = {
                        rest.stop()
                        dragX = rest.value
                        dragging = true
                    },
                    onDragStopped = { velocity ->
                        val confirmed = slideConfirms(dragX / end, velocity, tokens.threshold)
                        rest.snapTo(dragX)
                        dragging = false
                        armed = false
                        if (confirmed) {
                            haptics.confirm()
                            confirm()
                            scope.launch {
                                rest.animateTo(end, tween(motion.quick))
                                // Si nada cambió (faltaba un dato), vuelve solo
                                delay(GivesUpAfter)
                                if (now == SlideState.Idle) rest.animateTo(0f, back)
                            }
                        } else rest.animateTo(0f, back, initialVelocity = velocity)
                    }
                )
        ) {
            Box(
                Modifier.fillMaxHeight().width(thumbSide + inset * 2 + with(density) { x.toDp() })
                    .background(thumb.copy(alpha = fill), LionShapes.Pill)
            )
            AnimatedContent(state, Modifier.fillMaxSize(), { fadeIn(tween(motion.short)) togetherWith fadeOut(tween(motion.quick)) }, label = "slideText") { shown ->
                // El hueco libre está al lado contrario del pulgar
                val clear = thumbSide + inset
                val padding = if (shown == SlideState.Idle) PaddingValues(start = clear, end = LionSpace.x12) else PaddingValues(start = LionSpace.x12, end = clear)
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    when (shown) {
                        SlideState.Idle -> Shimmer(text, enabled, Modifier.graphicsLayer { alpha = (1f - progress * 1.5f).coerceIn(0f, 1f) })
                        SlideState.Working -> Label(workingText, LionTheme.colors.TextSecondary)
                        SlideState.Done -> Label(doneText, LionTheme.colors.OnDark)
                    }
                }
            }
            Box(
                Modifier.offset { IntOffset((inset.toPx() + x).roundToInt(), inset.roundToPx()) }.size(thumbSide).scale(thumbScale)
                    .shadow(if (active) 6.dp else 0.dp, LionShapes.Pill).background(thumb, LionShapes.Pill),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    state, transitionSpec = { (fadeIn(tween(motion.short)) + scaleIn(initialScale = 0.6f)) togetherWith fadeOut(tween(motion.quick)) }, label = "slideThumbIcon"
                ) { shown ->
                    when (shown) {
                        SlideState.Idle -> Icon(icon, null, tint = onThumb, modifier = Modifier.size(LionIcon.Large))
                        SlideState.Working -> LionSpinner(color = onThumb, size = 20.dp)
                        SlideState.Done -> Icon(UiIcons.Check, null, tint = onThumb, modifier = Modifier.size(LionIcon.Large))
                    }
                }
            }
        }
    }
}

@Composable
private fun Label(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(text, modifier, color, style = LionType.body.copy(fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Lo que se empuja el pulgar al tocarlo, para enseñar el gesto, y lo que se espera a que pase algo antes de volver. */
private const val NudgeShare = 0.2f
private const val GivesUpAfter = 1_400L

/** Un brillo pasa por el rótulo de izquierda a derecha: por ahí va el gesto. */
@Composable
private fun Shimmer(text: String, enabled: Boolean, modifier: Modifier) {
    if (!enabled) return Label(text, LionTheme.colors.TextSecondary, modifier)
    if (!LocalMotionEnabled.current || !LionTheme.tokens.slide.shimmer) return Label(text, LionTheme.colors.TextPrimary, modifier)
    val glint = LionTheme.colors.Background
    val sweep by rememberInfiniteTransition(label = "shimmer").animateFloat(
        -0.4f, 1.4f, infiniteRepeatable(tween(LionTheme.tokens.motion.shimmer, delayMillis = LionTheme.tokens.motion.shimmerRest, easing = LinearEasing), RepeatMode.Restart), label = "shimmerSweep"
    )
    Label(
        text, LionTheme.colors.TextPrimary,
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
