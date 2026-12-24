package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp as mixColors
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

/** Lo que separa los dos cuerpos. */
private const val BetweenBodies = 10f

/** Los dos cuerpos en un mismo lienzo, [whole], y dónde empieza cada uno en él. */
private class BothBodies(front: BodyShapes, back: BodyShapes) {
    val sides: List<Pair<Float, BodyShapes>> = listOf(-front.whole.left to front, front.whole.width + BetweenBodies - back.whole.left to back)
    val whole = Rect(0f, 0f, front.whole.width + BetweenBodies + back.whole.width, BodyShapes.HEIGHT)

    /** El lado en el que más se ven esas partes, de cerca y sin salirse del lienzo. */
    fun windowOn(parts: Set<MusclePart>): Rect {
        val (at, side) = sides.maxBy { it.second.shownOf(parts) }
        val box = side.boundsOf(parts)?.translate(at, 0f) ?: return whole
        val zoom = minOf(whole.width / (box.width * ZoomRoom), whole.height / (box.height * ZoomRoom), ClosestZoom).coerceAtLeast(1f)
        val shown = Size(whole.width / zoom, whole.height / zoom)
        return Rect(
            Offset((box.center.x - shown.width / 2).coerceIn(0f, whole.width - shown.width), (box.center.y - shown.height / 2).coerceIn(0f, whole.height - shown.height)), shown
        )
    }
}

/** Cuánto se acerca como mucho, y el aire que deja alrededor de lo que se mira. */
private const val ClosestZoom = 2.3f
private const val ZoomRoom = 1.3f

/** Lo que se ve de lo que no se está mirando. */
private const val Dimmed = 0.42f

/**
 * El cuerpo de frente y de espaldas, con las fibras de cada músculo y teñido con [heat], de 0 a 1. Se acerca a lo que haya en
 * [focus] y apaga lo demás. [onTap] dice qué parte se tocó, o null si se tocó fuera. Con [tint] cada parte lleva su propio color.
 */
@Composable
fun BodyAtlas(
    heat: Map<MusclePart, Float>, focus: Set<MusclePart>, onTap: (MusclePart?) -> Unit, description: String, modifier: Modifier = Modifier,
    tint: Map<MusclePart, Color> = emptyMap()
) {
    val form = LocalBodyForm.current
    val bodies = remember(form) { BothBodies(BodyShapes.front(form), BodyShapes.back(form)) }
    val colors = bodyColors()
    val outline = LionTheme.colors.TextPrimary
    val motion = LionTheme.tokens.motion
    val window by animateRectAsState(remember(bodies, focus) { bodies.windowOn(focus) }, tween(motion.long, easing = LionEasing), label = "atlas")
    val warmth = rememberBlend(MusclePart.entries.map { heat[it] ?: 0f }, tween(motion.medium)) { from, to, at -> lerp(from, to, at) }
    val tone = rememberBlend(MusclePart.entries.map { tint[it] ?: colors.worked }, tween(motion.medium)) { from, to, at -> mixColors(from, to, at) }
    // La última posición es la de lo que solo se dibuja
    val light = rememberBlend((MusclePart.entries + null).map { if (focus.isEmpty() || it in focus) 1f else Dimmed }, tween(motion.medium)) { from, to, at -> lerp(from, to, at) }
    val tap by rememberUpdatedState(onTap)
    Canvas(
        modifier.heightIn(max = LionTheme.tokens.blocks.atlas.dp).aspectRatio(bodies.whole.width / bodies.whole.height).drawnOnce().clip(LionShapes.Cell)
            .semantics { contentDescription = description }
            .pointerInput(bodies) {
                detectTapGestures { finger ->
                    val point = window.topLeft + finger * (window.width / size.width)
                    tap(bodies.sides.firstNotNullOfOrNull { (at, side) -> side.partAt(point - Offset(at, 0f)) })
                }
            }
    ) {
        bodies.sides.forEach { (at, side) ->
            drawBody(
                side, window.translate(-at, 0f), colors, fibers = true, outlined = focus, outline = outline,
                alpha = { light.at(it?.ordinal ?: MusclePart.entries.size) }, tint = { tone.at(it.ordinal) }
            ) { warmth.at(it.ordinal) }
        }
    }
}

/** Muchos valores que cambian a la vez, con una sola animación. */
private class Blend<T>(start: List<T>, private val mix: (from: T, to: T, at: Float) -> T) {
    private var from by mutableStateOf(start)
    private var to by mutableStateOf(start)
    private val progress = Animatable(1f)

    fun at(index: Int): T = mix(from[index], to[index], progress.value)

    suspend fun go(target: List<T>, spec: AnimationSpec<Float>) {
        if (target == to) return
        from = to.indices.map(::at)
        to = target
        progress.snapTo(0f)
        progress.animateTo(1f, spec)
    }
}

@Composable
private fun <T> rememberBlend(target: List<T>, spec: AnimationSpec<Float>, mix: (from: T, to: T, at: Float) -> T): Blend<T> {
    val blend = remember { Blend(target, mix) }
    LaunchedEffect(target) { blend.go(target, spec) }
    return blend
}
