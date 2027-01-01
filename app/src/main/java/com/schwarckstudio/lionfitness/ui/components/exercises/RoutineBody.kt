package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.face
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.PosterTokens
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.markOf
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import kotlin.math.ceil

/** El color de una rutina, para rellenos con [LionColors.OnDark] encima. */
val RoutineKind.color: Color
    @Composable @ReadOnlyComposable get() = colorIn(LionTheme.colors)

/** El mismo, de una paleta: fuera de Compose no hay tema al que preguntar. */
internal fun RoutineKind.colorIn(colors: LionColors): Color = when (this) {
    RoutineKind.Push -> colors.RoutinePush
    RoutineKind.Pull -> colors.RoutinePull
    RoutineKind.Legs -> colors.RoutineLegs
    RoutineKind.Core -> colors.RoutineCore
    RoutineKind.Full -> colors.RoutineFull
    RoutineKind.Other -> colors.RoutineOther
}

/** El de una rutina como se guarda: el que se le puso, en hexadecimal, o el nombre de lo que más trabaja. */
internal fun toneIn(colors: LionColors, own: String?): Color? = own?.let { said -> RoutineKind.entries.find { it.name == said }?.colorIn(colors) ?: parseHexColor(said)?.let { colors.tones?.of(it) ?: it } }

internal fun RoutineLook.colorIn(colors: LionColors): Color = toneIn(colors, ownColor) ?: kind.colorIn(colors)

/** El que le puso la persona a una rutina, [own], o el de lo que más trabaja. */
@Composable
@ReadOnlyComposable
fun routineColor(own: String?, kind: RoutineKind): Color = toneIn(LionTheme.colors, own) ?: kind.color

/** El color de una rutina, el mismo en toda la app. */
val RoutineLook.color: Color @Composable @ReadOnlyComposable get() = routineColor(ownColor, kind)

/** El mismo, aclarado lo justo para teñir un músculo sobre una tarjeta. */
val RoutineLook.tint: Color @Composable @ReadOnlyComposable get() = LionTheme.colors.markOf(color, 3.4f)

/**
 * Los colores del cuerpo sobre un cartel de color [tone]: la silueta lo oscurece y lo que se trabaja va en blanco. Ahorrando batería el cartel es
 * negro, y el cuerpo se queda con el mismo color que se le veía: ya no lo pone lo de detrás.
 */
@Composable
@ReadOnlyComposable
internal fun posterColors(tone: Color): BodyColors = posterColorsIn(LionTheme.colors, LionTheme.tokens.poster).let { if (LocalAppearance.current.saver) it.over(tone) else it }

/** Los mismos, ya mezclados con el color del cartel: para dibujarlo sin él detrás. */
internal fun BodyColors.over(tone: Color): BodyColors = skin.compositeOver(tone).let { BodyColors(it, muscle.compositeOver(it), worked, fiber) }

internal fun posterColorsIn(colors: LionColors, poster: PosterTokens) = BodyColors(colors.Ink.copy(alpha = poster.silhouette), colors.Ink.copy(alpha = poster.muscle), colors.OnDark, Color.Transparent)

/** Las del cartel, sobre una tarjeta: del color de su letra. */
@Composable
@ReadOnlyComposable
private fun cardColors(): BodyColors = LionTheme.colors.TextPrimary.let { BodyColors(it.copy(alpha = LionVeil.Light), it.copy(alpha = LionVeil.Faint), it, Color.Transparent) }

/** Lo que falta por hacer: el mismo dibujo, sin color. */
@Composable
@ReadOnlyComposable
private fun restingColors(): BodyColors = restingColorsIn(LionTheme.colors)

internal fun restingColorsIn(colors: LionColors) = colors.TextPrimary.let { BodyColors(it.copy(alpha = 0.1f), it.copy(alpha = 0.06f), it.copy(alpha = 0.5f), Color.Transparent) }

internal fun BodyWork.main(): Set<MusclePart> = MusclePart.entries.filter { shade(it) >= 1f }.toSet()

/** A fondo, entero; lo que acompaña, a medias. */
internal fun BodyWork.strength(part: MusclePart, helper: Float): Float = shade(part).let { if (it >= 1f) 1f else if (it > 0f) helper else 0f }

/** Lo que se mira: lo que le da nombre a la rutina. En una de abdomen con dominadas, el abdomen. */
@Composable
private fun rememberFocus(work: BodyWork, kind: RoutineKind): Set<MusclePart> =
    remember(work, kind) { work.focusFor(kind) }

internal fun BodyWork.focusFor(kind: RoutineKind): Set<MusclePart> = main().let { main -> main.filter { it.muscle in kind.face }.toSet().ifEmpty { main } }

/** El lado por el que mejor se ven esas partes. */
internal fun bestSide(form: BodyForm, parts: Set<MusclePart>): BodyShapes = listOf(BodyShapes.front(form), BodyShapes.back(form)).maxBy { it.shownOf(parts) }

@Composable
private fun rememberSide(work: BodyWork, focus: Set<MusclePart>): BodyShapes {
    val form = LocalBodyForm.current
    return remember(work, form, focus) { bestSide(form, focus) }
}

/**
 * Lo que trabaja una rutina o un ejercicio, de cerca y en un círculo de su [color]. Con [resting], aún no se ha hecho: va sin color.
 * Lo que dice lo cuenta el texto que lleva al lado.
 */
@Composable
fun BodyMedal(work: BodyWork, color: Color, modifier: Modifier = Modifier, size: Dp = LionSize.Thumb, resting: Boolean = false, kind: RoutineKind = RoutineKind.Full, shape: Shape = CircleShape) {
    val focus = rememberFocus(work, kind)
    val side = rememberSide(work, focus)
    val window = remember(side, focus) { side.windowOn(focus) }
    val ink = if (resting) restingColors() else posterColors(color)
    val helper = LionTheme.tokens.poster.helper
    // Con capa propia no se vuelven a trazar los músculos al desplazar una lista
    Canvas(modifier.size(size).drawnOnce().filled(color, shape, resting)) {
        drawBody(side, window, ink, fibers = false) { work.strength(it, helper) }
    }
}

/** Lo mismo en una píldora de pie: el músculo en el centro y, por arriba y por abajo, el resto del cuerpo. Dale ancho y alto en [modifier]. */
@Composable
fun BodyPill(work: BodyWork, color: Color, modifier: Modifier, resting: Boolean = false, kind: RoutineKind = RoutineKind.Full) {
    val focus = rememberFocus(work, kind)
    val side = rememberSide(work, focus)
    val window = remember(side, focus) { side.windowOn(focus) }
    val ink = if (resting) restingColors() else posterColors(color)
    val helper = LionTheme.tokens.poster.helper
    Canvas(modifier.drawnOnce().filled(color, LionShapes.Pill, resting)) {
        drawBody(side, window, ink, fibers = false) { work.strength(it, helper) }
    }
}

/** El relleno de un círculo o una píldora: su color o, sin hacer, el de una celda. */
@Composable
private fun Modifier.filled(color: Color, shape: Shape, resting: Boolean): Modifier = if (resting) clip(shape).background(LionTheme.colors.Cell) else poster(color, shape)

/** El círculo de una rutina: la figura que eligió la persona o, si no eligió, lo que trabaja. [isDone] le pone la marca de hecha. */
@Composable
fun RoutineMedal(routine: RoutineLook, modifier: Modifier = Modifier, size: Dp = LionSize.Thumb, resting: Boolean = false, isDone: Boolean = false, ring: Color = LionTheme.colors.CardBackground) {
    val figure = routine.iconKey?.let(LionIcons::getDrawableResId)
    Box(modifier) {
        when {
            figure != null -> FigureCircle(figure, routine.color, size, resting)
            routine.kind == RoutineKind.Other -> Box(Modifier.size(size).filled(routine.color, CircleShape, resting), Alignment.Center) {
                Icon(if (routine.exercises.isEmpty()) UiIcons.Barbell else UiIcons.Heart, null, tint = if (resting) LionTheme.colors.TextSecondary else LionTheme.colors.OnDark, modifier = Modifier.size(size * 0.5f))
            }
            else -> BodyMedal(routine.shape, routine.color, size = size, resting = resting, kind = routine.kind)
        }
        if (isDone) DoneBadge(Modifier.align(Alignment.BottomEnd).offset(3.dp, 3.dp), ring = ring)
    }
}

/** La marca verde de lo que ya se hizo, en la esquina de un círculo. */
@Composable
fun DoneBadge(modifier: Modifier = Modifier, size: Dp = 18.dp, ring: Color = LionTheme.colors.CardBackground) {
    Box(modifier.size(size).clip(CircleShape).background(ring), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size - 4.dp).clip(CircleShape).background(LionTheme.colors.SuccessFill), contentAlignment = Alignment.Center) {
            Icon(UiIcons.Check, stringResource(R.string.plans_done), tint = LionTheme.colors.OnDark, modifier = Modifier.size(size * 0.55f))
        }
    }
}

/** El círculo de un ejercicio: alguien haciéndolo o, si ninguna figura lo enseña bien, el músculo que trabaja. */
@Composable
fun ExerciseMark(name: String, work: BodyWork, color: Color, modifier: Modifier = Modifier, size: Dp = LionSize.Large, resting: Boolean = false) {
    val figure = remember(name) { exerciseFigure(name) }
    Box(modifier) {
        when {
            figure != null -> FigureCircle(figure.drawable, color, size, resting)
            work.isEmpty -> Box(Modifier.size(size).filled(color, CircleShape, resting), Alignment.Center) {
                Icon(UiIcons.Heart, null, tint = if (resting) LionTheme.colors.TextPrimary else LionTheme.colors.OnDark, modifier = Modifier.size(size * 0.5f))
            }
            else -> BodyMedal(work, color, size = size, resting = resting)
        }
    }
}

@Composable
private fun FigureCircle(drawable: Int, color: Color, size: Dp, resting: Boolean) {
    Box(Modifier.size(size).filled(color, CircleShape, resting), contentAlignment = Alignment.Center) {
        Icon(painterResource(drawable), null, tint = if (resting) LionTheme.colors.TextPrimary else LionTheme.colors.OnDark, modifier = Modifier.size(size * 0.64f))
    }
}

/** La figura suelta, sin círculo. No ocupa nada si el nombre no dice qué es. */
@Composable
fun ExerciseFigureIcon(name: String, modifier: Modifier = Modifier, tint: Color = LionTheme.colors.TextPrimary) {
    remember(name) { exerciseFigure(name) }?.let { Icon(painterResource(it.drawable), null, modifier, tint) }
}

/** El cuerpo en muy pequeño con lo de una rutina teñido de su color. Dale altura en [modifier]. */
@Composable
fun RoutineMiniBody(routine: RoutineLook, modifier: Modifier = Modifier, resting: Boolean = false) {
    val shape = routine.shape
    val helper = LionTheme.tokens.poster.helper
    MiniBody({ shape.strength(it, helper) }, modifier.drawnOnce(), if (resting) LionTheme.colors.TextPrimary.copy(alpha = LionVeil.Medium) else routine.tint)
}

/**
 * El cuerpo a tamaño de cartel sobre un color vivo, por el lado que mejor enseña [work]. Mide [height] de la cabeza a los pies: lo que
 * no quepa queda fuera. Lo que se trabaja cae a [focusY] de la altura de la pieza sin que la cabeza baje de [headroom], y el eje del
 * cuerpo a [centerX] de su ancho. Con [filled] se llena de blanco desde los pies, de 0 a 1. [isKept] apagado, quien lo usa ya lo guarda dibujado.
 * [tone] es el color del cartel: si no es el de su [kind], hay que decirlo.
 */
@Composable
fun BodyPoster(
    work: BodyWork, height: Dp, modifier: Modifier = Modifier, kind: RoutineKind = RoutineKind.Full, centerX: Float = 0.5f, focusY: Float = 0.4f, headroom: Dp = 0.dp, filled: (() -> Float)? = null, isKept: Boolean = filled == null,
    tone: Color = kind.color
) = BodyPoster(work, { BodyPose(height, centerX, focusY, headroom) }, modifier, kind, filled, isKept, tone = tone)

/** Dónde va el cuerpo en un cartel, como lo cuenta [BodyPoster], y cuánto se redondea su esquina. */
@Immutable
data class BodyPose(val height: Dp, val centerX: Float = 0.5f, val focusY: Float = 0.4f, val headroom: Dp = 0.dp, val corner: Dp = 0.dp)

fun lerp(from: BodyPose, to: BodyPose, share: Float) = BodyPose(
    lerp(from.height, to.height, share), lerp(from.centerX, to.centerX, share), lerp(from.focusY, to.focusY, share), lerp(from.headroom, to.headroom, share), lerp(from.corner, to.corner, share)
)

/** El mismo, con una [pose] que puede ir cambiando: se lee al dibujar. Mientras [isMoving], el cuerpo ya va dibujado y solo se mueve. */
@Composable
fun BodyPoster(
    work: BodyWork, pose: () -> BodyPose, modifier: Modifier = Modifier, kind: RoutineKind = RoutineKind.Full, filled: (() -> Float)? = null, isKept: Boolean = filled == null, isMoving: () -> Boolean = { false },
    tone: Color = kind.color
) {
    val main = rememberFocus(work, kind)
    val side = rememberSide(work, main)
    val ink = posterColors(tone)
    val helper = LionTheme.tokens.poster.helper
    val white = LionTheme.colors.OnDark
    val print = rememberBodyPrint(side, ink, work)
    Canvas(modifier.fillMaxSize().then(if (isKept) Modifier.drawnOnceStill(isMoving) else Modifier)) {
        val now = pose()
        val scale = now.height.toPx() / BodyShapes.HEIGHT
        val at = side.placeIn(size, main, scale, now.centerX, now.focusY, now.headroom.toPx())
        val top = at.y
        clipRect {
            val level = filled?.invoke()?.coerceIn(0f, 1f)
            if (level == null) print.draw(this, isMoving(), at, scale) { pieces(side, ink) { part -> work.strength(part, helper) } }
            else onBody(at, scale) { pieces(side, ink) { 0f } }
            if (level != null && level > 0f) {
                val feet = top + BodyShapes.HEIGHT * scale
                // Se llena lo que se ve, no lo que queda bajo el panel
                val bottom = minOf(feet, size.height)
                clipRect(top = bottom - (bottom - top) * level) {
                    onBody(at, scale) { pieces(side, BodyColors(white.copy(alpha = 0.5f), white.copy(alpha = 0.75f), white, Color.Transparent)) { 1f } }
                }
            }
        }
    }
}

/** Lo mismo que [drawnOnce] mientras está quieto. Moviéndose cambia de tamaño en cada fotograma, y guardarlo dibujado sería empezar de nuevo cada vez. */
private fun Modifier.drawnOnceStill(isMoving: () -> Boolean): Modifier = graphicsLayer { compositingStrategy = if (isMoving()) CompositingStrategy.Auto else CompositingStrategy.Offscreen }

/** El cuerpo ya dibujado, para llevarlo de un sitio a otro: trazar cada músculo en cada fotograma costaba más que todo lo demás junto. */
private class BodyPrint(private val layer: GraphicsLayer) {
    private var printed = 0f

    fun draw(scope: DrawScope, isMoving: Boolean, at: Offset, scale: Float, body: DrawScope.() -> Unit) = with(scope) {
        if (!isMoving) {
            printed = 0f
            return@with onBody(at, scale, body)
        }
        if (printed == 0f) {
            printed = scale
            layer.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen
            layer.record(IntSize(ceil(BodyShapes.WIDTH * scale).toInt(), ceil(BodyShapes.HEIGHT * scale).toInt())) { onBody(Offset.Zero, scale, body) }
        }
        onBody(at, scale / printed) { drawLayer(layer) }
    }
}

@Composable
private fun rememberBodyPrint(vararg keys: Any?): BodyPrint {
    val layer = rememberGraphicsLayer()
    return remember(layer, *keys) { BodyPrint(layer) }
}

/** Dónde va el cuerpo de un [BodyPoster] para que [main] caiga a [focusY] de la altura sin que la cabeza baje de [headroom]. */
internal fun BodyShapes.placeIn(size: Size, main: Set<MusclePart>, scale: Float, centerX: Float, focusY: Float, headroom: Float = 0f): Offset {
    val focus = boundsOf(main)?.center?.y ?: (BodyShapes.HEIGHT * 0.3f)
    return Offset(size.width * centerX - BodyShapes.WIDTH / 2 * scale, (size.height * focusY - focus * scale).coerceAtMost(headroom))
}

internal fun DrawScope.onBody(at: Offset, scale: Float, draw: DrawScope.() -> Unit) = withTransform({
    translate(at.x, at.y)
    scale(scale, scale, pivot = Offset.Zero)
}) { draw() }

internal fun DrawScope.pieces(side: BodyShapes, colors: BodyColors, heat: (MusclePart) -> Float) {
    drawPath(side.silhouette, colors.skin)
    side.pieces.forEach { piece ->
        val level = piece.part?.let(heat) ?: 0f
        if (level > 0f) drawPath(piece.outline, colors.worked, alpha = level) else drawPath(piece.outline, colors.muscle)
    }
}

/** Lo que se toca de un [TouchPoster]: el músculo elegido, si se ve por detrás y qué hacer al tocar otro. Null es tocar fuera. */
class BodyTouch(val chosen: Muscle?, val turned: Boolean, val description: String, val onTap: (Muscle?) -> Unit)

/** Desde qué lado se ve mejor lo que trabaja: true si es por detrás. */
@Composable
fun rememberSeenFromBehind(work: BodyWork, kind: RoutineKind): Boolean = rememberSide(work, rememberFocus(work, kind)) === BodyShapes.back(LocalBodyForm.current)

/** Si ese músculo solo se ve por el otro lado, hay que darle la vuelta al cuerpo. */
@Composable
fun rememberSideOf(muscle: Muscle?, turned: Boolean): Boolean {
    val form = LocalBodyForm.current
    return remember(muscle, turned, form) {
        val parts = MusclePart.entries.filter { it.muscle == muscle }
        val now = if (turned) BodyShapes.back(form) else BodyShapes.front(form)
        val other = if (turned) BodyShapes.front(form) else BodyShapes.back(form)
        if (parts.isNotEmpty() && now.shownOf(parts) * SEEN_ENOUGH < other.shownOf(parts)) !turned else turned
    }
}

/** Por este lado se ve, pero por el otro se ve tantas veces más. */
private const val SEEN_ENOUGH = 0.34f

/** Lo que queda de lo que no se eligió, y lo que se enciende un músculo que esta rutina no trabaja. */
private const val NotChosen = 0.3f
private const val Untrained = 0.4f

/** Un [BodyPoster] que se toca: cada músculo responde, el elegido se queda encendido y el cuerpo se da la vuelta. */
@Composable
fun TouchPoster(work: BodyWork, pose: () -> BodyPose, touch: BodyTouch, modifier: Modifier = Modifier, kind: RoutineKind = RoutineKind.Full, tone: Color = kind.color, isMoving: () -> Boolean = { false }) {
    val form = LocalBodyForm.current
    val motion = LionTheme.tokens.motion
    val ink = posterColors(tone)
    val helper = LionTheme.tokens.poster.helper
    val best = rememberSide(work, rememberFocus(work, kind))
    val main = rememberFocus(work, kind)
    val turn by animateFloatAsState(if (touch.turned) 180f else 0f, tween(motion.long, easing = LionEasing), label = "bodyTurn")
    val levels = MusclePart.entries.map { part ->
        val own = work.strength(part, helper)
        animateFloatAsState(if (touch.chosen == null) own else if (part.muscle == touch.chosen) maxOf(own, Untrained) else own * NotChosen, tween(motion.medium), label = "muscle")
    }
    val tap by rememberUpdatedState(touch.onTap)
    val side = if (turn > 90f) BodyShapes.back(form) else BodyShapes.front(form)
    val seen by rememberUpdatedState(side)
    val print = rememberBodyPrint(side, ink, work, touch.chosen)
    // El sitio lo decide el lado bueno: al darle la vuelta, el cuerpo no salta
    fun Density.place(size: Size): Pair<Offset, Float> {
        val now = pose()
        val scale = now.height.toPx() / BodyShapes.HEIGHT
        return best.placeIn(size, main, scale, now.centerX, now.focusY, now.headroom.toPx()) to scale
    }
    Canvas(
        modifier.fillMaxSize().semantics { contentDescription = touch.description }
            .pointerInput(best, main, pose) {
                detectTapGestures { finger ->
                    val (at, scale) = place(Size(size.width.toFloat(), size.height.toFloat()))
                    tap(seen.partAt((finger - at) / scale)?.muscle)
                }
            }
            .graphicsLayer {
                // Media vuelta sobre su propio eje; a mitad de camino cambia de lado
                rotationY = if (turn > 90f) turn - 180f else turn
                cameraDistance = 16f * density
                transformOrigin = TransformOrigin(pose().centerX, 0.5f)
            }
    ) {
        val (at, scale) = place(size)
        clipRect { print.draw(this, isMoving(), at, scale) { pieces(side, ink) { part -> levels[part.ordinal].value } } }
    }
}

/** El cuerpo entero de una rutina en blanco, para una rejilla sobre un cartel. Dale altura en [modifier]. */
@Composable
fun RoutinePosterBody(routine: RoutineLook, modifier: Modifier = Modifier) = WorkedBody(routine.shape, posterColors(routine.color), modifier, routine.kind)

/** El cuerpo entero, por el lado que mejor enseña [work], con los colores que se le den. Dale altura en [modifier]. */
@Composable
internal fun WorkedBody(work: BodyWork, colors: BodyColors, modifier: Modifier = Modifier, kind: RoutineKind = RoutineKind.Full) {
    val side = rememberSide(work, rememberFocus(work, kind))
    val helper = LionTheme.tokens.poster.helper
    Canvas(modifier.aspectRatio(side.whole.width / side.whole.height).drawnOnce()) {
        drawBody(side, side.whole, colors, fibers = false) { work.strength(it, helper) }
    }
}

/** De frente y de espaldas sobre un color vivo, en pequeño: en blanco [work], y a medias lo de [also]. Dale altura en [modifier]. */
@Composable
fun PosterBodies(work: BodyWork, modifier: Modifier = Modifier, also: BodyWork? = null, onCard: Boolean = false, tone: Color = RoutineKind.Full.color) {
    val form = LocalBodyForm.current
    // En una tarjeta de color claro, el blanco del cartel no se vería
    val ink = if (onCard) cardColors() else posterColors(tone)
    val helper = LionTheme.tokens.poster.helper
    val most = MusclePart.entries.maxOf { work.shade(it) }.coerceAtLeast(1f)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        listOf(BodyShapes.front(form), BodyShapes.back(form)).forEach { side ->
            Canvas(Modifier.fillMaxHeight().aspectRatio(side.whole.width / side.whole.height).drawnOnce()) {
                drawBody(side, side.whole, ink, fibers = false) { part -> maxOf((work.shade(part) / most).let { if (it > 0f) helper + (1f - helper) * it else 0f }, if (also != null && also.shade(part) > 0f) helper * 0.7f else 0f) }
            }
        }
    }
}
