package com.schwarckstudio.lionfitness.ui.components.kit

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import com.schwarckstudio.lionfitness.domain.logic.DropMotion
import com.schwarckstudio.lionfitness.domain.logic.DropPose
import com.schwarckstudio.lionfitness.ui.theme.FigureDrop
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lo que mide de alto un dígito, frente al tamaño de su letra. */
private const val DigitHeight = 0.86f

/** Lo que se nota el difuminado: [DropPose.blur] mide cuánto se estira, y un desenfoque llega más o menos al doble de su radio. */
private const val BlurShare = 0.3f

/**
 * Una cifra cuyos dígitos caen como una pesa, según lo elegido en Aspecto ([FigureDrop]). Con [enterKey] caen todos, de izquierda a derecha, la primera
 * vez que se ve con la app abierta; después solo cae el que cambia. Los lugares se cuentan desde la derecha: de 980 a 1.020 aparece el 1 y los
 * demás conservan el suyo.
 */
@Composable
fun FallingFigure(
    value: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.TextPrimary,
    unit: String? = null,
    unitSize: TextUnit = LionType.secondary.fontSize,
    enterKey: String? = null,
    drop: FigureDrop = LocalAppearance.current.figures
) {
    val motion = drop.motion
    // Una palabra no cae, y letra a letra se le abrirían los huecos
    if (motion == null || !LocalMotionEnabled.current || value.none { it.isDigit() }) {
        Text(figureWithUnit(value, unit, unitSize = unitSize), modifier, color, maxLines = 1, softWrap = false, style = style)
        return
    }
    val pace = LionTheme.tokens.motion.dropPace.coerceAtLeast(0.1f)
    val haptics = rememberLionHaptics()
    val digits = value.count { it.isDigit() }
    var entering by remember { mutableStateOf(enterKey != null && MotionSession.firstTime(enterKey)) }
    val clock = remember { Animatable(0f) }
    if (entering) LaunchedEffect(Unit) {
        launch {
            repeat(digits) { order ->
                delay(((if (order == 0) motion.fall else motion.gapFor(digits)) * pace).toLong())
                haptics.lands(motion.weight)
            }
        }
        clock.animateTo(motion.lasts(digits), tween((motion.lasts(digits) * pace).toInt(), easing = LinearEasing))
        entering = false
    }
    // Qué ha cambiado desde la última vez, para que caiga de izquierda a derecha solo eso
    val last = remember { arrayOf(value) }
    val turns = remember(value) { DropMotion.turns(last[0], value) }
    SideEffect { last[0] = value }
    val shown = remember { booleanArrayOf(false) }
    SideEffect { shown[0] = true }
    // La línea de base, medida aparte: la de una pieza que se está moviendo se mide donde va, y las cifras acababan a distinta altura
    val measurer = rememberTextMeasurer(cacheSize = 1)
    val still = remember(measurer, style) { measurer.measure("0", style, maxLines = 1) }
    val ground = still.firstBaseline.roundToInt()
    val share = still.firstBaseline / still.size.height.coerceAtLeast(1)

    Row(modifier.clearAndSetSemantics { text = AnnotatedString(listOfNotNull(value, unit).joinToString(" ")) }) {
        var order = 0
        value.forEachIndexed { index, char ->
            val isDigit = char.isDigit()
            val place = digits - order
            key(if (isDigit) "$place" else "$place$char") {
                if (isDigit) {
                    val own = order
                    FallingDigit(
                        char, style, color, motion, pace, haptics, turn = turns[index] ?: 0, isNew = shown[0] && !entering, modifier = Modifier.alignBy { ground }, baseline = share,
                        entrance = if (entering) ({ motion.at(clock.value, own, digits).let { it.copy(y = it.y + motion.trembleAt(clock.value, digits)) } to clock.value - motion.landsAt(own, digits) }) else null
                    )
                } else {
                    // Una coma cae con el dígito de su izquierda
                    val own = (order - 1).coerceAtLeast(0)
                    val pose = if (entering) ({ motion.at(clock.value, own, digits) }) else null
                    Text(char.toString(), Modifier.alignBy { ground }.graphicsLayer { pose?.invoke()?.let { put(it, style, share) } }, color, maxLines = 1, style = style)
                }
            }
            if (isDigit) order++
        }
        if (!unit.isNullOrBlank()) Text(figureWithUnit("", unit, unitSize = unitSize), Modifier.alignBy(FirstBaseline), maxLines = 1, softWrap = false, style = style)
    }
}

/** [entrance] da la pose y lo que ha pasado desde que tocó el suelo, mientras cae la cifra entera. [turn], cuántos cambian antes que él. */
@Composable
private fun FallingDigit(
    char: Char, style: TextStyle, color: Color, motion: DropMotion, pace: Float, haptics: LionHaptics, turn: Int, isNew: Boolean, modifier: Modifier, baseline: Float,
    entrance: (() -> Pair<DropPose, Float>)?
) {
    val quick = remember(motion) { motion.quick }
    val settled = quick.lasts(1)
    var shown by remember { mutableStateOf(char) }
    var leaving by remember { mutableStateOf<Char?>(null) }
    var pending by remember { mutableStateOf(isNew) }
    val clock = remember { Animatable(if (isNew) -1f else settled) }
    LaunchedEffect(char) {
        if (char == shown && !pending) return@LaunchedEffect
        // Si cambia antes de que cayera el anterior, se pone y ya: arrastrando un deslizador no se llegaría a leer
        val isBusy = !pending && clock.value < quick.fall
        leaving = shown.takeIf { it != char && !isBusy }
        shown = char
        pending = false
        if (isBusy) {
            clock.snapTo(settled)
            return@LaunchedEffect
        }
        val wait = turn * quick.gap
        clock.snapTo(-wait)
        launch {
            delay(((wait + quick.fall) * pace).toLong())
            haptics.roll()
        }
        clock.animateTo(settled, tween(((settled + wait) * pace).toInt(), easing = LinearEasing))
        leaving = null
    }
    val specks = remember { Random(turn * 31 + char.code).let { random -> List(SPECKS) { random.nextFloat() to random.nextFloat() } } }
    Box(modifier.drawBehind { entrance?.invoke()?.let { (_, rest) -> dust(rest, motion.dust, specks, color, style, baseline) } }) {
        leaving?.takeIf { entrance == null }?.let { old ->
            // El que estaba cede el sitio antes de que llegue el nuevo
            Text(
                old.toString(), Modifier.matchParentSize().wrapContentSize(unbounded = true).graphicsLayer {
                    val gone = (clock.value / (quick.fall * 0.55f)).coerceIn(0f, 1f)
                    alpha = 1f - gone
                    translationY = gone * gone * style.fontSize.toPx() * DigitHeight * 0.45f
                }, color, maxLines = 1, softWrap = false, style = style
            )
        }
        Text(
            shown.toString(), Modifier.graphicsLayer { put(entrance?.invoke()?.first ?: quick.at(clock.value, 0, 1), style, baseline) }, color, maxLines = 1, style = style
        )
    }
}

/** Pone la capa como diga [pose]. El suelo es la línea de base: ahí se aplasta y sobre ahí se inclina, con la esquina de abajo sin hundirse. */
private fun GraphicsLayerScope.put(pose: DropPose, style: TextStyle, baseline: Float) {
    val tall = style.fontSize.toPx() * DigitHeight
    val lift = abs(sin(Math.toRadians(pose.tilt.toDouble()))).toFloat() * size.width / 2
    transformOrigin = TransformOrigin(0.5f, baseline)
    translationY = pose.y * tall - lift
    scaleX = pose.scaleX
    scaleY = pose.scaleY
    rotationZ = pose.tilt
    alpha = pose.alpha
    val radius = pose.blur * tall * BlurShare
    renderEffect = if (radius > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) BlurEffect(0f, radius, TileMode.Decal) else null
}

/** Lo que levanta del suelo una cifra al golpear. */
private fun DrawScope.dust(rest: Float, amount: Float, specks: List<Pair<Float, Float>>, color: Color, style: TextStyle, baseline: Float) {
    if (rest < 0f || rest > DUST_MILLIS || amount <= 0f) return
    val share = rest / DUST_MILLIS
    val tall = style.fontSize.toPx() * DigitHeight
    val ground = size.height * baseline
    specks.forEach { (side, size) ->
        val radius = tall * (0.012f + size * 0.014f)
        val x = this.size.width / 2 + (side * 2 - 1) * this.size.width * (0.35f + 0.75f * (1 - (1 - share).pow(3)))
        drawCircle(color, radius, Offset(x, ground - radius - tall * 0.88f * size * share * (1 - share)), amount * 0.75f * (1 - share).pow(1.5f))
    }
}

private const val SPECKS = 12
private const val DUST_MILLIS = 420f
