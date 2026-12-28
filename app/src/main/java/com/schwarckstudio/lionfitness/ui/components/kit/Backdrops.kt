package com.schwarckstudio.lionfitness.ui.components.kit

import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoment
import com.schwarckstudio.lionfitness.domain.logic.WorkoutPulse
import com.schwarckstudio.lionfitness.ui.theme.AccentReach
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.BackdropTokens
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.hueDegrees
import com.schwarckstudio.lionfitness.ui.theme.rotateHue
import com.schwarckstudio.lionfitness.ui.theme.toHsv
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** Los grados que cada sección aparta su color del acento: se parecen entre sí sin repetirse. */
enum class Aura(private val hueShift: Float) {
    Home(0f), Statistics(20f), Workouts(-8f), Routines(-16f), Exercises(12f), Body(-20f), Settings(8f);

    fun color(accent: Color, reach: Float = 1f): Color = accent.rotateHue(hueShift * reach)
}

/** Con el acento en todo, el fondo es de su familia: los tonos que lo acompañan casi no se apartan de él. */
internal val Appearance.backdropReach: Float get() = if (accentReach == AccentReach.Everywhere) 0.24f else 1f

/** Sobre blanco, un resplandor igual de fuerte ensuciaría el fondo. */
internal fun auraAlpha(dark: Boolean): Float = if (dark) 0.42f else 0.16f

/** Entre fotogramas del fondo mientras responde a un dedo o a una serie: unos 60 por segundo, también en pantallas de 120 Hz. */
private const val FrameGapMillis = 10L

/** Y a solas: respira tan despacio que con unos 30 no se nota. Cada uno obliga a volver a desenfocar lo que hay detrás de las barras. */
private const val AloneGapMillis = 24L

/** El fondo es un degradado suave: se pinta así de pequeño y se amplía. Uno con líneas finas va a su tamaño. */
private const val Shrink = 3f
private val Backdrop.shrink: Float get() = if (this == Backdrop.Relief) 1f else Shrink

/** Descansando solo baja el nivel, muy despacio: con unos diez por segundo no se nota el paso y la batería lo agradece. */
private const val RestGapMillis = 90L

/** Lo más que avanza el reloj de una vez, en segundos: al volver a la app no da un salto. */
private const val LongestStep = 0.12f

/** Una serie se marca y al momento sale la ola: de ese toque es de donde sale. */
private const val TouchCountsMillis = 1200L

/** Cuántas ondas pueden correr a la vez, y cuántos segundos vive cada una. */
private const val RippleCount = 4
private const val RippleSeconds = 2f

/** Los anchos de pantalla que se cuentan de lo desplazado, y cuánto de eso se corre el fondo. */
private const val ScrollReach = 3f
private const val ScrollShare = 0.12f

private typealias BackdropPainter = DrawScope.() -> Unit

/**
 * Lo que mueve el fondo: su reloj, el dedo, lo desplazado y el entrenamiento. Hay uno para toda la app. Al dibujar solo se observa
 * [frame]; el resto cambia con él, así que mover el fondo no recompone nada.
 */
@Stable
class BackdropState {
    internal val frame = mutableIntStateOf(0)
    internal var phase = 0f
    internal val training = TrainingMotion()
    internal val wake = Channel<Unit>(Channel.CONFLATED)
    /** Quieto mientras cambia la pantalla: nadie lo mira, y moverlo a la vez hacía ir a tirones a lo que sí se mira. */
    var isHeld by mutableStateOf(false)
    private var follows = false
    private var lastTouch = Offset.Zero
    private var lastTouchAt = 0L
    internal var width = 0f
    internal var touch = Offset.Zero
    internal var press = 0f
    internal var scroll = 0f
    /** x, y y segundos de vida de cada onda; menos de 0, no hay. */
    internal val ripples = FloatArray(RippleCount * 3) { -1f }
    private var finger: Offset? = null
    private var nextRipple = 0

    /** Algo lo está moviendo ahora mismo: el dedo, una onda o el entrenamiento. */
    internal val isLively: Boolean get() = finger != null || press > 0.02f || training.isMoving || (2 until ripples.size step 3).any { ripples[it] >= 0f }

    /** Dónde está el dedo; null al levantarlo. */
    internal fun onFinger(at: Offset?, down: Boolean) {
        finger = at
        if (at == null || !down) return
        lastTouch = at
        lastTouchAt = SystemClock.uptimeMillis()
        if (!follows) return
        ripples[nextRipple * 3] = at.x
        ripples[nextRipple * 3 + 1] = at.y
        ripples[nextRipple * 3 + 2] = 0f
        nextRipple = (nextRipple + 1) % RippleCount
    }

    /** Cómo va el entrenamiento y, si acaba de pasar algo, qué. */
    fun follow(pulse: WorkoutPulse, moment: WorkoutMoment?) {
        training.follow(pulse, moment, lastTouch.takeIf { moment != WorkoutMoment.RestOver && SystemClock.uptimeMillis() - lastTouchAt < TouchCountsMillis })
        wake.trySend(Unit)
    }

    /**
     * Un paso del reloj. El dedo y el desplazamiento se persiguen, no se copian: nada da saltos al cambiar de pantalla. Sin [moves]
     * el fondo está quieto, salvo cuando una ola del entrenamiento lo empuja.
     */
    internal fun advance(seconds: Float, speed: Float, scrolled: Float, moves: Boolean, trains: Boolean) {
        follows = moves
        training.advance(seconds, System.currentTimeMillis(), trains)
        val push = if (training.moment == null) 0f else 2.4f * (1f - training.waveAt)
        val at = finger.takeIf { moves }
        if (at != null) touch = if (press < 0.03f) at else lerp(touch, at, chase(seconds, 9f))
        press += ((if (at == null) 0f else 1f) - press) * chase(seconds, if (at == null) 2.2f else 6f)
        val target = if (!moves) scroll else if (width > 0f) (scrolled / width).coerceAtMost(ScrollReach) else 0f
        scroll += (target - scroll) * chase(seconds, 5f)
        for (i in 2 until ripples.size step 3) if (ripples[i] >= 0f) ripples[i] = (ripples[i] + seconds).let { if (it > RippleSeconds) -1f else it }
        // Un múltiplo de 2π, para no perder precisión con la app abierta mucho rato
        phase = (phase + seconds * 0.85f * speed * ((if (moves) 1f else 0f) + push)) % 628.3185f
        frame.intValue++
    }

    internal fun still() {
        training.clear()
        frame.intValue++
    }

    private fun chase(seconds: Float, rate: Float) = 1f - exp(-seconds * rate)
}

/** El fondo de la pantalla en el color [aura], con el estilo elegido en Ajustes › Apariencia. [state] lo mueve. */
@Composable
fun Modifier.lionBackdrop(
    aura: Color,
    style: Backdrop = LocalAppearance.current.backdrop,
    state: BackdropState = rememberBackdropState(style = style)
): Modifier {
    val background = LionTheme.colors.Background
    val dark = LionTheme.isDark
    val reach = LocalAppearance.current.backdropReach
    val tokens = LionTheme.tokens.backdrop.let { if (reach == 1f) it else it.copy(tones = it.tones * reach) }
    // El color se lee al dibujar: cambiar de sección no vuelve a crear el pincel en cada fotograma
    val color by rememberUpdatedState(aura)
    val gold = LionTheme.colors.Gold
    val paint = remember(state, style, background, dark, tokens) { backdropPainter(style, { color }, background, dark, tokens, state) }
    if (style == Backdrop.Clean) return drawBehind(paint)
    val small = rememberGraphicsLayer()
    val training = remember(state, style, gold, dark, tokens) { trainingPainter(style, { color }, gold, dark, tokens, state) }
    return drawBehind {
        state.width = size.width
        val by = style.shrink
        if (by <= 1f || size.minDimension < by * 2) return@drawBehind paint()
        small.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen
        small.record(Density(density / by, fontScale), layoutDirection, IntSize(ceil(size.width / by).toInt(), ceil(size.height / by).toInt())) { paint() }
        small.pivotOffset = Offset.Zero
        small.scaleX = by
        small.scaleY = by
        drawLayer(small)
    }.drawBehind(training)
}

/** Lo que el entrenamiento pone encima del fondo. Sin entrenar no dibuja nada. */
private fun trainingPainter(style: Backdrop, accent: () -> Color, gold: Color, dark: Boolean, tokens: BackdropTokens, state: BackdropState): BackdropPainter {
    var tones: Pair<Color, TrainingTones>? = null
    return {
        state.frame.intValue
        val color = accent()
        val used = tones?.takeIf { it.first == color }
            ?: Pair(color, TrainingTones(highlightOf(color, style, tokens.tones), color, companionOf(color, style, tokens.tones), gold)).also { tones = it }
        drawTraining(state.training, used.second, dark, tokens.training)
    }
}

private fun backdropPainter(style: Backdrop, accent: () -> Color, background: Color, dark: Boolean, tokens: BackdropTokens, state: BackdropState): BackdropPainter {
    if (style == Backdrop.Clean) return { drawRect(background) }
    if (style != Backdrop.Aura && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = if (style.fullScreen) BackdropShaders.screen else BackdropShaders.band
        if (shader != null) return shaderPainter(shader, style, accent, background, dark, tokens, state)
    }
    return {
        drawRect(background)
        state.frame.intValue
        val color = accent()
        val gain = tokens.intensity * state.vigor(tokens)
        if (style.fullScreen) drawPools(color, companionOf(color, style, tokens.tones), highlightOf(color, style, tokens.tones), dark, gain, state.phase)
        else drawAura(color, dark, gain, state.phase)
    }
}

/** Por cuánto se multiplican la altura del fondo y la fuerza de su color con lo que va hecho del entrenamiento. */
private fun BackdropState.lift(tokens: BackdropTokens): Float = (1f + training.lift * tokens.training).coerceIn(0.4f, 1.8f)
private fun BackdropState.vigor(tokens: BackdropTokens): Float = (1f + training.vigor * tokens.training).coerceIn(0.3f, 1f)

/** El fondo sigue al dedo sin quitarle nada a lo que hay encima: mira el toque antes que nadie y no lo consume. */
fun Modifier.backdropTouch(state: BackdropState): Modifier = pointerInput(state) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            state.onFinger(event.changes.firstOrNull { it.pressed }?.position, down = event.type == PointerEventType.Press)
        }
    }
}

/** Un resplandor radial con el centro sobre el borde de arriba, que respira y se mece un poco con [phase]. */
private fun DrawScope.drawAura(color: Color, dark: Boolean, gain: Float, phase: Float) {
    if (size.width <= 0f) return
    val alpha = (auraAlpha(dark) * gain * (1f + 0.08f * sin(phase * 0.9f))).coerceIn(0f, 1f)
    drawRect(
        Brush.radialGradient(
            0f to color.copy(alpha = alpha),
            0.45f to color.copy(alpha = alpha * 0.45f),
            1f to color.copy(alpha = 0f),
            center = Offset(size.width * (0.5f + 0.08f * sin(phase * 0.55f)), -size.width * 0.18f),
            radius = size.width * 1.05f
        )
    )
}

/**
 * El resplandor de [color] detrás de lo que manda en una tarjeta. [x] e [y] dicen en qué punto y [reach] hasta dónde
 * llega, en veces el lado menor; la tarjeta recorta lo que sobra. Con el fondo Limpio no hay.
 */
@Composable
fun Modifier.glow(color: Color, x: Float = 0.5f, y: Float = 0.5f, reach: Float = 0.8f): Modifier {
    if (LocalAppearance.current.backdrop == Backdrop.Clean) return this
    val alpha = if (LionTheme.isDark) 0.30f else 0.20f
    return drawBehind {
        val radius = size.minDimension * reach
        if (radius <= 0f) return@drawBehind
        val center = Offset(size.width * x, size.height * y)
        drawCircle(Brush.radialGradient(listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)), center, radius), radius, center)
    }
}

/** Si algo tapa la app, como la apertura o una hoja. Se lee al vuelo: cambiarlo no recompone nada. */
val LocalBackdropCovered = staticCompositionLocalOf { { false } }

/**
 * El estado del fondo, en marcha si [allowed] y si así se eligió. [scrolled] es cuánto ha bajado la pantalla que se ve, en píxeles. Con
 * un entrenamiento abierto también lo mueve lo que pasa en él, pero solo entonces: el resto del tiempo no pide fotogramas.
 */
@Composable
fun rememberBackdropState(allowed: Boolean = true, style: Backdrop = LocalAppearance.current.backdrop, scrolled: () -> Float = { 0f }): BackdropState {
    val runs = style != Backdrop.Clean && LocalMotionEnabled.current
    val moves = runs && allowed && LocalAppearance.current.backdropMoves
    val trains = runs && LocalAppearance.current.backdropTrains
    val speed by rememberUpdatedState(LionTheme.tokens.backdrop.speed)
    val position by rememberUpdatedState(scrolled)
    val covered = LocalBackdropCovered.current
    val state = remember { BackdropState() }
    LaunchedEffect(runs, moves, trains) {
        if (!runs) return@LaunchedEffect state.still()
        var last = -1L
        while (true) {
            // Tapado no se ve, y cada paso suyo hace desenfocar de nuevo todo lo que tiene encima
            if (last >= 0 && (state.isHeld || covered())) {
                snapshotFlow { state.isHeld || covered() }.first { !it }
                last = -1L
            }
            withInfiniteAnimationFrameNanos { now ->
                state.advance(if (last < 0) 0f else ((now - last) / 1e9f).coerceIn(0f, LongestStep), speed, position(), moves, trains)
                last = now
            }
            when {
                moves || state.training.isMoving -> delay(if (state.isLively) FrameGapMillis else AloneGapMillis)
                trains && state.training.isResting -> withTimeoutOrNull(RestGapMillis) { state.wake.receive() }
                else -> {
                    state.wake.receive()
                    last = -1L
                }
            }
        }
    }
    return state
}

/** Compilarlos cuesta: hay uno de cada para toda la app, y quien dibuja le pasa antes todos sus valores. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object BackdropShaders {
    val band: RuntimeShader? by lazy { compile(BackdropAgsl) }
    val screen: RuntimeShader? by lazy { compile(ScreenBackdropAgsl) }
    val training: RuntimeShader? by lazy { compile(TrainingAgsl) }

    private fun compile(source: String) =
        runCatching { RuntimeShader(source) }.onFailure { Log.e("Backdrop", "No se pudo compilar el fondo", it) }.getOrNull()
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun shaderPainter(
    shader: RuntimeShader, style: Backdrop, accent: () -> Color, background: Color, dark: Boolean, tokens: BackdropTokens, state: BackdropState
): BackdropPainter {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    var tones: Triple<Color, Color, Color>? = null
    return painter@{
        drawRect(background)
        state.frame.intValue
        if (size.width <= 1f || size.height <= 1f) return@painter
        val lift = state.lift(tokens)
        val vigor = state.vigor(tokens)
        val color = accent()
        val (main, companion, highlight) = tones?.takeIf { it.first == color }
            ?: Triple(color, companionOf(color, style, tokens.tones), highlightOf(color, style, tokens.tones)).also { tones = it }
        shader.setFloatUniform("uSize", size.width, size.height)
        shader.setFloatUniform("uBg", background.red, background.green, background.blue)
        shader.setFloatUniform("uAccent", main.red, main.green, main.blue)
        shader.setFloatUniform("uComp", companion.red, companion.green, companion.blue)
        shader.setFloatUniform("uHigh", highlight.red, highlight.green, highlight.blue)
        shader.setFloatUniform("uStyle", style.ordinal.toFloat())
        shader.setFloatUniform("uPhase", state.phase)
        if (style.fullScreen) {
            // Lo tocado viene en píxeles de la pantalla, no de esta pintura en pequeño
            val wide = state.width.takeIf { it > 0f } ?: size.width
            shader.setFloatUniform("uPeak", (screenBackdropPeak(dark) * tokens.intensity * vigor).coerceIn(0f, 1f))
            shader.setFloatUniform("uDp", density)
            shader.setFloatUniform("uScroll", state.scroll * ScrollShare * tokens.reaction)
            shader.setFloatUniform("uTouch", state.touch.x / wide, state.touch.y / wide, state.press * tokens.reaction)
            shader.setFloatUniform("uRipples", FloatArray(state.ripples.size) { i -> if (i % 3 == 2 || tokens.reaction == 0f) state.ripples[i] else state.ripples[i] / wide })
        } else {
            shader.setFloatUniform("uIsDark", if (dark) 1f else 0f)
            shader.setFloatUniform("uGain", tokens.intensity * vigor)
            shader.setFloatUniform("uReach", lift)
        }
        paint.shader = shader
        val bottom = if (style.fullScreen) size.height else minOf(size.height, size.width * 1.18f * lift)
        drawIntoCanvas { it.nativeCanvas.drawRect(0f, 0f, size.width, bottom, paint) }
    }
}

/** Los dos tonos que acompañan al acento. [reach] los aparta más o menos de él. */
internal fun companionOf(accent: Color, style: Backdrop, reach: Float = 1f): Color = accent.shifted(
    reach * when (style) {
        Backdrop.Tide, Backdrop.Aurora -> -42f
        Backdrop.Brushstroke -> 46f
        Backdrop.Breeze -> 64f
        Backdrop.Relief -> -24f
        else -> 38f
    }, 0.06f, -0.05f
)

internal fun highlightOf(accent: Color, style: Backdrop, reach: Float = 1f): Color = accent.shifted(
    reach * when (style) {
        Backdrop.Tide, Backdrop.Relief -> 26f
        Backdrop.Brushstroke -> -34f
        Backdrop.Breeze -> -28f
        Backdrop.Aurora -> 48f
        else -> -32f
    }, -0.14f, 0.14f
)

/** Un gris se queda gris: sin tono propio, girarlo lo volvería rojo. */
private fun Color.shifted(hue: Float, saturation: Float, value: Float): Color {
    val hsv = toHsv()
    val vivid = if (hueDegrees == null) hsv.saturation else (hsv.saturation + saturation).coerceIn(0.28f, 0.96f)
    return Color.hsv((hsv.hue + hue).mod(360f), vivid, (hsv.value + value).coerceIn(0.62f, 1f))
}

/**
 * Los tres fondos que dibuja la GPU en la banda de arriba. uStyle es el lugar en [Backdrop]: 1 Marea, olas en capas que corren de
 * lado; 2 Pincelada, trazos oblicuos de acuarela; 3 Brisa, dos cintas que ondulan a contratiempo. La última
 * línea de cada color lleva un ruido mínimo para que el degradado no haga escalones en pantallas OLED.
 */
private val BackdropAgsl = """
    uniform float2 uSize;
    uniform float3 uBg;
    uniform float3 uAccent;
    uniform float3 uComp;
    uniform float3 uHigh;
    uniform float uStyle;
    uniform float uIsDark;
    uniform float uPhase;
    uniform float uGain;
    uniform float uReach;

    float sq(float x) { return x * x; }

    float dither(float2 p) {
        float n = fract(sin(dot(p, float2(12.9898, 78.233))) * 43758.5453);
        return (n - 0.5) / 255.0;
    }

    float brushstroke(float2 p, float2 origin, float angle, float lengthScale, float thickness, float warp, float blur) {
        float ca = cos(angle);
        float sa = sin(angle);
        float2 d = p - origin;
        float2 r = float2(d.x * ca - d.y * sa, d.x * sa + d.y * ca);

        float bend = warp * sin(r.x * 3.1 + 0.8 + uPhase * 0.55) + (warp * 0.45) * cos(r.x * 5.7 - uPhase * 0.35);
        float y = r.y - bend;

        float along = clamp(abs(r.x) / max(lengthScale, 0.05), 0.0, 1.4);
        float taper = 1.0 - smoothstep(0.15, 1.15, along);
        float localThick = max(thickness * (0.28 + 0.85 * taper), 0.02);

        float across = exp(-sq(y / (localThick * blur)));
        float lengthMask = 1.0 - smoothstep(0.55, 1.15, along);
        return across * lengthMask;
    }

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(uSize, float2(1.0));
        // En la pantalla ocupa una banda de arriba; en una muestra pequeña, todo el alto.
        float bandH = min(uSize.y, uSize.x * 1.18 * uReach);
        float by = fragCoord.y / max(bandH, 1.0);
        if (by >= 1.0) {
            return half4(clamp(uBg + dither(fragCoord), 0.0, 1.0), 1.0);
        }
        float aspect = uSize.x / max(bandH, 1.0);
        float2 p = float2((uv.x - 0.5) * aspect, by);

        float baseGain = (uIsDark > 0.5 ? 0.52 : 0.28) * uGain;
        float3 tint = uBg;
        float totalAlpha = 0.0;

        if (uStyle < 1.5) {
            float xFlow1 = uv.x * 5.2 - uPhase * 1.15;
            float xFlow2 = uv.x * 3.8 + uPhase * 0.82;
            float xFlow3 = uv.x * 7.4 - uPhase * 1.55;

            float swell1 = 0.20 + 0.085 * sin(xFlow1) + 0.032 * cos(xFlow1 * 1.85 + 0.7);
            float swell2 = 0.40 + 0.095 * cos(xFlow2 - 0.9) + 0.028 * sin(xFlow2 * 2.1);
            float swell3 = 0.13 + 0.045 * sin(xFlow3 + 1.4);

            float body1 = (1.0 - smoothstep(swell1 - 0.05, swell1 + 0.22, by)) * smoothstep(-0.1, swell1 + 0.06, by);
            float crest1 = exp(-sq((by - swell1) / 0.065));
            float wave2 = exp(-sq((by - swell2) / 0.16));
            float foam = exp(-sq((by - swell3) / 0.055)) * (0.45 + 0.55 * sin(xFlow3 * 0.5));

            float env = 1.0 - smoothstep(0.45, 0.96, by);
            float w1 = (body1 * 0.55 + crest1 * 0.78) * env;
            float w2 = wave2 * env * 0.78;
            float w3 = foam * env * 0.65;

            float wSum = max(w1 + w2 + w3, 0.0001);
            tint = (uAccent * w1 + uComp * w2 + uHigh * w3) / wSum;
            totalAlpha = clamp((w1 * 0.66 + w2 * 0.56 + w3 * 0.48) * baseGain, 0.0, 0.82);
        } else if (uStyle < 2.5) {
            float drift = 0.045 * sin(uPhase * 0.65);
            float drift2 = 0.040 * cos(uPhase * 0.52);

            float s1 = brushstroke(
                p,
                float2(-0.18 * aspect + drift, 0.22 + drift2 * 0.5),
                -0.52 + 0.06 * sin(uPhase * 0.4),
                0.78 * aspect,
                0.13,
                0.085,
                1.0
            );
            float s2 = brushstroke(
                p,
                float2(0.24 * aspect - drift2, 0.36 - drift * 0.5),
                0.44 - 0.05 * cos(uPhase * 0.38),
                0.72 * aspect,
                0.15,
                0.095,
                1.12
            );
            float s3 = brushstroke(
                p,
                float2(0.06 * aspect + drift2 * 0.7, 0.11 + drift * 0.4),
                -0.22 + 0.04 * sin(uPhase * 0.5),
                0.56 * aspect,
                0.085,
                0.06,
                0.88
            );

            float falloff = 1.0 - smoothstep(0.42, 0.94, by);
            float w1 = s1 * falloff;
            float w2 = s2 * falloff * 0.92;
            float w3 = s3 * falloff * 0.78;

            float wSum = max(w1 + w2 + w3, 0.0001);
            tint = (uAccent * w1 + uComp * w2 + uHigh * w3) / wSum;
            totalAlpha = clamp((w1 * 0.78 + w2 * 0.68 + w3 * 0.56) * baseGain, 0.0, 0.82);
        } else {
            float cA = 0.24 + 0.12 * sin(uv.x * 4.2 + uPhase * 0.95) + 0.03 * cos(uv.x * 7.0 - uPhase * 0.6);
            float cB = 0.34 + 0.11 * sin(uv.x * 3.5 - uPhase * 0.80 + 2.1);

            float dA = abs(by - cA);
            float dB = abs(by - cB);

            float spineA = exp(-sq(dA / 0.042));
            float veilA = exp(-sq(dA / 0.18));
            float spineB = exp(-sq(dB / 0.050));
            float veilB = exp(-sq(dB / 0.21));

            float env = 1.0 - smoothstep(0.50, 0.96, by);
            float wA = (spineA * 0.85 + veilA * 0.52) * env;
            float wB = (spineB * 0.72 + veilB * 0.48) * env;
            float crossGlow = spineA * spineB * 1.15 * env;

            float3 colA = mix(uAccent, uHigh, spineA * 0.55);
            float3 colB = mix(uComp, uAccent, smoothstep(0.1, 0.9, uv.x));
            float wSum = max(wA + wB + crossGlow, 0.0001);
            tint = (colA * wA + colB * wB + uHigh * crossGlow) / wSum;
            totalAlpha = clamp((wA * 0.62 + wB * 0.54 + crossGlow * 0.42) * baseGain, 0.0, 0.80);
        }

        float3 outCol = mix(uBg, tint, totalAlpha) + dither(fragCoord);
        return half4(clamp(outCol, 0.0, 1.0), 1.0);
    }
""".trimIndent()
