package com.schwarckstudio.lionfitness.ui.components.kit

import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.Modifier
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoment
import com.schwarckstudio.lionfitness.domain.logic.WorkoutPulse
import kotlin.math.abs
import kotlin.math.exp

/** Una ola que cruza la pantalla: cuántos segundos dura, con qué fuerza y cuánto resplandor deja. */
private class Wave(val seconds: Float, val strength: Float, val glow: Float)

private val WorkoutMoment.wave: Wave
    get() = when (this) {
        WorkoutMoment.RestOver -> Wave(1.6f, 0.75f, 0f)
        WorkoutMoment.SetDone -> Wave(1.6f, 0.85f, 0f)
        WorkoutMoment.AllDone -> Wave(2.6f, 1f, 0.7f)
        WorkoutMoment.Record -> Wave(2.6f, 1f, 1f)
    }

/** Al empezar, el fondo está más bajo que de costumbre, y con todas las series hechas, más alto. */
private const val EffortFrom = -0.18f
private const val EffortReach = 0.55f

/** Su color empieza apagado y acaba como siempre, nunca más fuerte: encima van las cifras de la cabecera. */
private const val PaleFrom = -0.32f
private const val PaleReach = 0.32f

/** Lo que un valor puede distar de donde va sin que se note que sigue en camino. */
private const val Settled = 0.012f

/**
 * El entrenamiento según lo va mostrando el fondo. Nada salta: el esfuerzo y el nivel del descanso se persiguen, y la ola de lo que
 * acaba de pasar lleva su edad.
 */
internal class TrainingMotion {
    private var pulse = WorkoutPulse()

    /** Si hay entrenamiento, de 0 a 1. */
    private var presence = 0f
    private var effort = 0f

    /** Por dónde va el descanso, de 1 a 0, y cuánto se ve. */
    var level = 0f
        private set
    var water = 0f
        private set

    /** El reloj del agua: solo corre cuando hay fotogramas. */
    var swell = 0f
        private set

    var moment: WorkoutMoment? = null
        private set
    private var age = 0f
    /** De dónde sale la ola; null, de abajo. */
    var from: Offset? = null
        private set

    /** Aún va de camino a algo: hacen falta todos los fotogramas. */
    var isMoving = false
        private set
    val isResting: Boolean get() = pulse.isResting

    /** Cuánto cambia el fondo de siempre: su altura y la fuerza de su color. */
    val lift: Float get() = presence * (EffortFrom + EffortReach * effort)
    val vigor: Float get() = presence * (PaleFrom + PaleReach * effort)

    /** Por dónde va la ola, de 0 a 1. */
    val waveAt: Float get() = moment?.let { age / it.wave.seconds } ?: 1f
    val strength: Float get() = moment?.wave?.strength ?: 0f
    val glow: Float get() = moment?.wave?.let { it.glow * (1f - waveAt) * minOf(1f, waveAt * 8f) } ?: 0f
    val isVisible: Boolean get() = water > 0.004f || moment != null

    fun follow(pulse: WorkoutPulse, moment: WorkoutMoment?, from: Offset?) {
        this.pulse = pulse
        if (moment == null) return
        this.moment = moment
        this.from = from
        age = 0f
    }

    /** Un paso del reloj. Con [shown] falso todo vuelve a su sitio, como si no se entrenara. */
    fun advance(seconds: Float, now: Long, shown: Boolean) {
        val active = shown && pulse.isActive
        val resting = active && pulse.isResting
        val rest = if (resting) pulse.restLeft(now) else 0f
        // Al empezar a descansar el agua ya está arriba: se enciende, no sube
        if (resting && water < Settled) level = rest
        presence = chase(presence, if (active) 1f else 0f, seconds, 2.5f)
        effort = chase(effort, if (active) pulse.effort else 0f, seconds, 2.2f)
        level = chase(level, rest, seconds, 4f)
        water = chase(water, if (resting) 1f else 0f, seconds, 3f)
        swell = (swell + seconds) % 628.3185f
        age += seconds
        if (!active || waveAt >= 1f) moment = null
        isMoving = moment != null || abs((if (active) 1f else 0f) - presence) > Settled || (active && abs(pulse.effort - effort) > Settled) ||
            abs((if (resting) 1f else 0f) - water) > Settled || (resting && abs(rest - level) > Settled)
    }

    /** Sin animaciones en el teléfono, el fondo es el de siempre. */
    fun clear() {
        presence = 0f
        water = 0f
        moment = null
        isMoving = false
    }

    private fun chase(value: Float, target: Float, seconds: Float, rate: Float) = value + (target - value) * (1f - exp(-seconds * rate))
}

/** Los colores de lo que pasa: el agua del descanso, las olas y el récord. */
internal class TrainingTones(val rest: Color, val wave: Color, val end: Color, val record: Color) {
    fun of(moment: WorkoutMoment?): Color = when (moment) {
        WorkoutMoment.Record -> record
        WorkoutMoment.RestOver -> end
        else -> wave
    }
}

/** Lo máximo que tapa lo que dura poco: puede ser más vivo que el fondo, porque enseguida se va. */
private fun wavePeak(dark: Boolean) = if (dark) 0.5f else 0.36f

/** El estado del fondo de la app, para quien tapa el fondo con el suyo y quiere que lo que pasa se siga viendo. */
val LocalBackdrop = staticCompositionLocalOf<BackdropState?> { null }

/** Las olas de lo que acaba de pasar (una serie, un récord), en [color], sobre una pantalla con su propio fondo. */
@Composable
fun Modifier.trainingWaves(color: Color): Modifier {
    val state = LocalBackdrop.current ?: return this
    val gold = LionTheme.colors.Gold
    val gain = LionTheme.tokens.backdrop.training
    val tones = remember(color, gold) { TrainingTones(color.copy(alpha = 0f), color, color, gold) }
    return drawBehind {
        state.frame.intValue
        if (state.training.moment != null) drawTraining(state.training, tones, dark = false, gain, hasWater = false)
    }
}

/** Encima del fondo, sea cual sea: el nivel del descanso, la ola y el resplandor. [gain] es cuánto se nota, según los tokens. */
internal fun DrawScope.drawTraining(training: TrainingMotion, tones: TrainingTones, dark: Boolean, gain: Float, hasWater: Boolean = true) {
    if (!training.isVisible || gain <= 0f || size.width <= 1f) return
    val shader = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) BackdropShaders.training else null
    val water = if (hasWater) training.water else 0f
    if (shader != null) drawTrainingShader(shader, training, tones, dark, gain, water) else drawTrainingFlat(training, tones, dark, gain, water)
}

private fun DrawScope.waveCenter(training: TrainingMotion) = training.from ?: Offset(size.width / 2, size.height)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun DrawScope.drawTrainingShader(shader: RuntimeShader, training: TrainingMotion, tones: TrainingTones, dark: Boolean, gain: Float, water: Float) {
    val tone = tones.of(training.moment)
    val center = waveCenter(training) / size.width
    shader.setFloatUniform("uSize", size.width, size.height)
    shader.setFloatUniform("uDp", density)
    shader.setFloatUniform("uRest", tones.rest.red, tones.rest.green, tones.rest.blue)
    shader.setFloatUniform("uTone", tone.red, tone.green, tone.blue)
    shader.setFloatUniform("uPeak", (screenBackdropPeak(dark) * gain).coerceAtMost(0.6f), (wavePeak(dark) * gain).coerceAtMost(0.8f))
    shader.setFloatUniform("uSwell", training.swell)
    shader.setFloatUniform("uLevel", training.level, water)
    shader.setFloatUniform("uFront", center.x, center.y, training.waveAt, training.strength)
    shader.setFloatUniform("uGlow", training.glow)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
    drawIntoCanvas { it.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint) }
}

/** Lo mismo sin AGSL (antes de Android 13): el agua sin oleaje y la ola con un degradado. */
private fun DrawScope.drawTrainingFlat(training: TrainingMotion, tones: TrainingTones, dark: Boolean, gain: Float, water: Float) {
    val peak = (screenBackdropPeak(dark) * gain).coerceAtMost(0.6f)
    if (water > 0f) {
        val top = size.height * (1f - training.level)
        drawRect(
            Brush.verticalGradient(listOf(tones.rest.copy(alpha = peak * water * 0.7f), tones.rest.copy(alpha = peak * water * 0.35f)), top, top + size.width * 0.8f),
            Offset(0f, top), Size(size.width, size.height - top)
        )
    }
    if (training.moment == null) return
    val tone = tones.of(training.moment)
    val at = training.waveAt
    val strong = wavePeak(dark) * gain * training.strength * (1f - at)
    val front = (size.height + size.width * 0.4f) * waveReach(at)
    val radius = front + size.width * 0.2f
    if (front > 0f) drawRect(
        Brush.radialGradient(
            0f to tone.copy(alpha = 0f), (front / radius * 0.72f) to tone.copy(alpha = 0f), (front / radius) to tone.copy(alpha = strong.coerceIn(0f, 0.8f)), 1f to tone.copy(alpha = 0f),
            center = waveCenter(training), radius = radius
        )
    )
    if (training.glow > 0f) drawRect(
        Brush.verticalGradient(listOf(tone.copy(alpha = (wavePeak(dark) * gain * training.glow).coerceIn(0f, 0.8f)), tone.copy(alpha = 0f)), 0f, size.width)
    )
}

/** La ola sale con fuerza y se va frenando. */
private fun waveReach(at: Float) = 1f - (1f - at) * (1f - at)

/**
 * Lo que el entrenamiento pone encima del fondo, en anchos de pantalla. El agua ocupa lo que queda de descanso y su superficie es una
 * línea que baja; la ola sale de donde se tocó y se ensancha al alejarse; el resplandor baja del borde de arriba.
 */
internal val TrainingAgsl = """
    uniform float2 uSize;
    uniform float uDp;
    uniform float3 uRest;
    uniform float3 uTone;
    uniform float2 uPeak;
    uniform float uSwell;
    uniform float2 uLevel;
    uniform float4 uFront;
    uniform float uGlow;

    float sq(float x) { return x * x; }

    half4 main(float2 at) {
        float2 p = at / uSize.x;
        float tall = uSize.y / uSize.x;

        float surface = tall * (1.0 - uLevel.x) + 0.013 * sin(p.x * 6.3 + uSwell * 1.1) + 0.007 * sin(p.x * 13.0 - uSwell * 0.8);
        float depth = p.y - surface;
        float dp = uDp / uSize.x;
        float body = smoothstep(0.0, 2.0 * dp, depth) * (0.34 + 0.22 * exp(-max(depth, 0.0) * 2.2));
        float line = exp(-sq(depth / (1.3 * dp))) * 0.9;
        float water = clamp(body + line, 0.0, 1.0) * uLevel.y * uPeak.x;

        float left = 1.0 - clamp(uFront.z, 0.0, 1.0);
        float front = (tall + 0.4) * (1.0 - left * left);
        float away = length(p - uFront.xy);
        float width = 0.05 + 0.16 * uFront.z;
        float ring = exp(-sq((away - front) / width));
        float wake = away < front ? 0.34 * exp(-(front - away) * 2.4) : 0.0;
        float wave = max(ring, wake) * left * uFront.w * uPeak.y;
        float glow = (exp(-sq(p.y / 0.85)) + 0.4 * exp(-sq((tall - p.y) / 0.6))) * uGlow * uPeak.y;

        float bright = wave + glow;
        float a = clamp(water + bright, 0.0, 0.85);
        if (a < 0.0005) { return half4(0.0); }
        float n = fract(sin(dot(at, float2(12.9898, 78.233))) * 43758.5453);
        float3 col = (uRest * water + uTone * bright) / max(water + bright, 0.0001);
        float3 lit = clamp(col * a + (n - 0.5) / 255.0, 0.0, a);
        return half4(lit, a);
    }
""".trimIndent()
