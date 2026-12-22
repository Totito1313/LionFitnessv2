package com.schwarckstudio.lionfitness.ui.components.kit

import kotlin.math.roundToInt
import androidx.compose.ui.geometry.Size
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.rotateHue
import kotlinx.coroutines.delay
import kotlin.math.sin

/** Cuánto gira el tono del acento en cada sección: todas son de la misma familia y ninguna es igual a otra. */
enum class Aura(private val hueShift: Float) {
    Home(0f), Statistics(20f), Workouts(-8f), Routines(-16f), Exercises(12f), Body(-20f), Settings(8f);

    fun color(accent: Color): Color = accent.rotateHue(hueShift)
}

/** En oscuro el resplandor pesa más; en claro es un tinte. */
internal fun auraAlpha(dark: Boolean): Float = if (dark) 0.42f else 0.16f

/** Entre fotogramas del fondo: se mueve lento y con unos 60 por segundo le basta, también en pantallas de 120 Hz. */
private const val FrameGapMillis = 10L

/** El dibujo del fondo en una zona de cierto tamaño. Con menos de 1 de opacidad es un velo del mismo color. */
typealias BackdropPainter = DrawScope.(area: Size, alpha: Float) -> Unit

/** El fondo de la pantalla en el color [aura], con el estilo elegido en Ajustes › Apariencia. [phase] lo mueve. */
@Composable
fun Modifier.lionBackdrop(
    aura: Color,
    style: Backdrop = LocalAppearance.current.backdrop,
    phase: State<Float> = rememberBackdropPhase(style = style)
): Modifier {
    val paint = rememberBackdrop(aura, phase, style)
    return drawBehind { paint(size, 1f) }
}

/** El mismo dibujo sirve a la pantalla y al velo de la barra de arriba, que así no se nota sobre el fondo. */
@Composable
fun rememberBackdrop(aura: Color, phase: State<Float>, style: Backdrop = LocalAppearance.current.backdrop): BackdropPainter {
    val background = LionTheme.colors.Background
    val dark = LionTheme.isDark
    return remember(aura, phase, style, background, dark) {
        val shaded = if (style != Backdrop.Aura && style != Backdrop.Clean && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            BackdropShader.shader?.let { shaderPainter(it, style, aura, background, dark, phase) }
        } else null
        shaded ?: { area, alpha ->
            drawRect(background, size = area, alpha = alpha)
            if (style != Backdrop.Clean) drawAura(aura, dark, phase.value, area, alpha)
        }
    }
}

/** Un resplandor radial con el centro sobre el borde de arriba, que respira y se mece un poco con [phase]. */
private fun DrawScope.drawAura(color: Color, dark: Boolean, phase: Float, area: Size, strength: Float) {
    if (area.width <= 0f) return
    val alpha = auraAlpha(dark) * strength * (1f + 0.08f * sin(phase * 0.9f))
    drawRect(
        Brush.radialGradient(
            0f to color.copy(alpha = alpha),
            0.45f to color.copy(alpha = alpha * 0.45f),
            1f to color.copy(alpha = 0f),
            center = Offset(area.width * (0.5f + 0.08f * sin(phase * 0.55f)), -area.width * 0.18f),
            radius = area.width * 1.05f
        ),
        size = area
    )
}

/** El resplandor de un color detrás de una cifra o de un ícono: un degradado radial, no un desenfoque. */
fun DrawScope.drawGlow(color: Color, center: Offset, radius: Float, alpha: Float) {
    if (radius <= 0f) return
    drawCircle(Brush.radialGradient(listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)), center, radius), radius, center)
}

/** El reloj del fondo, uno para toda la app. Se lee solo al dibujar: mover el fondo no recompone nada. */
@Composable
fun rememberBackdropPhase(allowed: Boolean = true, style: Backdrop = LocalAppearance.current.backdrop): State<Float> {
    val moves = allowed && style != Backdrop.Clean && LocalAppearance.current.backdropMoves && LocalMotionEnabled.current
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(moves) {
        if (!moves) return@LaunchedEffect
        var last = -1L
        while (true) {
            withInfiniteAnimationFrameNanos { now ->
                // Un múltiplo de 2π, para no perder precisión con la app abierta mucho rato
                if (last >= 0) phase.floatValue = (phase.floatValue + ((now - last) / 1e9f).coerceIn(0f, 0.08f) * 0.85f) % 628.3185f
                last = now
            }
            delay(FrameGapMillis)
        }
    }
    return phase
}

/** Se compila una vez y lo comparten todas las pantallas: cada dibujo pone sus valores justo antes de pintar. */
private object BackdropShader {
    @get:RequiresApi(Build.VERSION_CODES.TIRAMISU)
    val shader: RuntimeShader? by lazy {
        runCatching { RuntimeShader(BackdropAgsl) }.onFailure { Log.e("Backdrop", "No se pudo compilar el fondo", it) }.getOrNull()
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun shaderPainter(shader: RuntimeShader, style: Backdrop, accent: Color, background: Color, dark: Boolean, phase: State<Float>): BackdropPainter {
    val companion = companionOf(accent, style)
    val highlight = highlightOf(accent, style)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    return painter@{ area, alpha ->
        drawRect(background, size = area, alpha = alpha)
        if (area.width <= 1f || area.height <= 1f) return@painter
        shader.setFloatUniform("uSize", area.width, area.height)
        shader.setFloatUniform("uBg", background.red, background.green, background.blue)
        shader.setFloatUniform("uAccent", accent.red, accent.green, accent.blue)
        shader.setFloatUniform("uComp", companion.red, companion.green, companion.blue)
        shader.setFloatUniform("uHigh", highlight.red, highlight.green, highlight.blue)
        shader.setFloatUniform("uStyle", style.ordinal.toFloat())
        shader.setFloatUniform("uIsDark", if (dark) 1f else 0f)
        shader.setFloatUniform("uPhase", phase.value)
        paint.shader = shader
        paint.alpha = (alpha * 255).roundToInt()
        drawIntoCanvas { it.nativeCanvas.drawRect(0f, 0f, area.width, minOf(area.height, area.width * 1.18f), paint) }
    }
}

private fun companionOf(accent: Color, style: Backdrop): Color = when (style) {
    Backdrop.Tide -> accent.shifted(-42f, 0.06f, -0.05f)
    Backdrop.Brushstroke -> accent.shifted(46f, 0.06f, -0.05f)
    else -> accent.shifted(64f, 0.06f, -0.05f)
}

private fun highlightOf(accent: Color, style: Backdrop): Color = when (style) {
    Backdrop.Tide -> accent.shifted(26f, -0.14f, 0.14f)
    Backdrop.Brushstroke -> accent.shifted(-34f, -0.14f, 0.14f)
    else -> accent.shifted(-28f, -0.14f, 0.14f)
}

private fun Color.shifted(hue: Float, saturation: Float, value: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV((red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt(), hsv)
    return Color.hsv(((hsv[0] + hue) % 360f + 360f) % 360f, (hsv[1] + saturation).coerceIn(0.28f, 0.96f), (hsv[2] + value).coerceIn(0.62f, 1f))
}

/**
 * Los tres fondos que dibuja la GPU. uStyle es el lugar en [Backdrop]: 1 Marea, olas en capas que corren de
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
        float bandH = min(uSize.y, uSize.x * 1.18);
        float by = fragCoord.y / max(bandH, 1.0);
        if (by >= 1.0) {
            return half4(clamp(uBg + dither(fragCoord), 0.0, 1.0), 1.0);
        }
        float aspect = uSize.x / max(bandH, 1.0);
        float2 p = float2((uv.x - 0.5) * aspect, by);

        float baseGain = (uIsDark > 0.5 ? 0.52 : 0.28);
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
