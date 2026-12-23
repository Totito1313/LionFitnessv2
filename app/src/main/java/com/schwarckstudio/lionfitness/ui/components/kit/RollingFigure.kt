package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** Al entrar, el dígito de la izquierda se detiene primero. */
private const val EnterStagger = 70

/** Desde qué parte de su alto empieza a apagarse un dígito que se va, y dónde ya no se ve. */
private const val FadesFrom = 0.12f
private const val GoneAt = 0.72f

/** Al cambiar se detienen todos a la vez: sin esta espera, sus vibraciones serían una sola. */
private const val TickStagger = 35L

/**
 * Una cifra cuyos dígitos giran como un rodillo. Con [enterKey] dan una vuelta entera la primera vez que se ve con la
 * app abierta; después solo se mueve el que cambia, por donde quede más cerca. Los lugares se cuentan desde la derecha:
 * de 980 a 1.020 aparece el 1 y los demás conservan el suyo.
 */
@Composable
fun RollingFigure(
    value: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.TextPrimary,
    unit: String? = null,
    unitSize: TextUnit = LionType.secondary.fontSize,
    enterKey: String? = null
) {
    // Una palabra no gira, y letra a letra se le abrirían los huecos
    if (!LocalMotionEnabled.current || value.none { it.isDigit() }) {
        Text(figureWithUnit(value, unit, unitSize = unitSize), modifier, color, maxLines = 1, softWrap = false, style = style)
        return
    }
    val measurer = rememberTextMeasurer(cacheSize = 10)
    val glyphs = remember(measurer, style) { List(10) { measurer.measure(it.toString(), style, maxLines = 1) } }
    val rollMillis = LionTheme.tokens.motion.roll
    var entering by remember { mutableStateOf(enterKey != null && MotionSession.firstTime(enterKey)) }
    if (entering) LaunchedEffect(Unit) {
        delay(rollMillis + EnterStagger * 12L)
        entering = false
    }
    val shown = remember { booleanArrayOf(false) }
    SideEffect { shown[0] = true }

    val digits = value.count { it.isDigit() }
    Row(modifier.clearAndSetSemantics { text = AnnotatedString(listOfNotNull(value, unit).joinToString(" ")) }) {
        var index = 0
        value.forEach { char ->
            val order = index
            val place = digits - index
            if (char.isDigit()) index++
            key(if (char.isDigit()) "$place" else "$place$char") {
                if (char.isDigit()) {
                    RollingDigit(
                        digit = char.digitToInt(), glyphs = glyphs, color = color, order = order, entering = entering,
                        // Uno que aparece con la cifra ya en pantalla entra desde tres más abajo
                        spin = if (entering) 10 else if (shown[0]) 3 else 0,
                        modifier = Modifier.alignBy(FirstBaseline)
                    )
                } else Text(char.toString(), Modifier.alignBy(FirstBaseline), color, maxLines = 1, style = style)
            }
        }
        if (!unit.isNullOrBlank()) {
            Text(figureWithUnit("", unit, unitSize = unitSize), Modifier.alignBy(FirstBaseline), maxLines = 1, softWrap = false, style = style)
        }
    }
}

/** Hasta dónde gira un rodillo que va por [from] para quedar en [digit]. [forward]: sin desandar, aunque dé más vuelta. */
internal fun rollTarget(from: Float, digit: Int, forward: Boolean): Float {
    val turns = (from - digit) / 10f
    return digit + 10f * if (forward) ceil(turns) else turns.roundToInt().toFloat()
}

@Composable
private fun RollingDigit(
    digit: Int, glyphs: List<TextLayoutResult>, color: Color, order: Int, entering: Boolean, spin: Int, modifier: Modifier
) {
    val haptics = rememberLionHaptics()
    val millis = LionTheme.tokens.motion.roll
    val position = remember { Animatable((digit - spin).toFloat()) }
    val first = remember { booleanArrayOf(true) }
    LaunchedEffect(digit) {
        val target = if (first[0]) digit.toFloat() else rollTarget(position.value, digit, forward = entering)
        val wait = if (first[0] && entering) order * EnterStagger else 0
        first[0] = false
        if (target == position.value) return@LaunchedEffect
        position.animateTo(target, tween(if (entering) millis else millis / 2, wait, FastOutSlowInEasing))
        if (!entering) delay(order * TickStagger)
        haptics.roll()
    }
    Layout(
        modifier
            .clipToBounds()
            .drawBehind {
                val low = floor(position.value)
                val passed = position.value - low
                for (step in 0..1) {
                    val glyph = glyphs[(low.toInt() + step).mod(10)]
                    val y = (passed - step) * size.height
                    // Se apaga al alejarse de su sitio: el rótulo de encima y el detalle de debajo están pegados a la cifra
                    val seen = ((GoneAt - abs(passed - step)) / (GoneAt - FadesFrom)).coerceIn(0f, 1f)
                    if (seen > 0f) drawText(glyph, color, Offset((size.width - glyph.size.width) / 2, y), alpha = seen)
                }
            }
    ) { _, _ ->
        val glyph = glyphs[digit]
        layout(glyph.size.width, glyph.size.height, mapOf(FirstBaseline to glyph.firstBaseline.roundToInt())) {}
    }
}
