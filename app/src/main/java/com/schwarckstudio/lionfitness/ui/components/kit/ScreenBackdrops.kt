package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin

/** Lo que puede tapar, como mucho, un fondo de pantalla completa: encima se lee en toda la pantalla, no solo arriba. */
internal fun screenBackdropPeak(dark: Boolean): Float = if (dark) 0.30f else 0.20f

/** Los fondos de pantalla completa donde no hay AGSL (antes de Android 13): tres manchas que se mueven despacio. */
internal fun DrawScope.drawPools(accent: Color, companion: Color, highlight: Color, dark: Boolean, gain: Float, phase: Float) {
    if (size.width <= 0f) return
    val alpha = (screenBackdropPeak(dark) * gain).coerceIn(0f, 1f)
    listOf(
        Triple(accent, Offset(0.2f + 0.10f * sin(phase * 0.31f), 0.08f + 0.04f * cos(phase * 0.23f)), 0.95f),
        Triple(companion, Offset(0.95f - 0.12f * sin(phase * 0.27f), 0.46f + 0.06f * sin(phase * 0.21f)), 0.85f),
        Triple(highlight, Offset(0.15f + 0.12f * cos(phase * 0.19f), 0.9f + 0.05f * sin(phase * 0.29f)), 0.9f)
    ).forEach { (color, at, reach) ->
        drawRect(
            Brush.radialGradient(
                0f to color.copy(alpha = alpha), 0.5f to color.copy(alpha = alpha * 0.4f), 1f to color.copy(alpha = 0f),
                center = Offset(size.width * at.x, size.height * at.y), radius = size.width * reach
            )
        )
    }
}

/**
 * Los cinco fondos que ocupan la pantalla entera. uStyle es el lugar en [com.schwarckstudio.lionfitness.ui.theme.Backdrop]:
 * 5 Aurora, cortinas que cuelgan; 6 Nebulosa, nubes que se pliegan; 7 Malla, manchas que se funden; 8 Relieve, curvas de
 * nivel que se levantan bajo el dedo; 9 Ondas, anillos que salen de donde se toca. Todos se hacen con el acento y dos tonos
 * vecinos, y se corren un poco al desplazar. Todo son senos, sin ruido por píxel, para que cueste poco.
 *
 * Lo que multiplica a uPhase lleva dos decimales como mucho: así, al dar la vuelta el reloj, no se nota.
 */
internal val ScreenBackdropAgsl = """
    uniform float2 uSize;
    uniform float3 uBg;
    uniform float3 uAccent;
    uniform float3 uComp;
    uniform float3 uHigh;
    uniform float uStyle;
    uniform float uPeak;
    uniform float uPhase;
    uniform float uScroll;
    uniform float uDp;
    uniform float3 uTouch;
    uniform float3 uRipples[4];

    float sq(float x) { return x * x; }

    float dither(float2 p) {
        float n = fract(sin(dot(p, float2(12.9898, 78.233))) * 43758.5453);
        return (n - 0.5) / 255.0;
    }

    float nearTouch(float2 p, float reach) {
        float2 d = p - uTouch.xy;
        return exp(-dot(d, d) / (reach * reach)) * uTouch.z;
    }

    float curtain(float2 p, float order, float freq, float hem) {
        float x = p.x + 0.13 * sin(p.y * 2.1 + uPhase * 0.31 + order * 2.1) + 0.05 * sin(p.y * 4.7 - uPhase * 0.43 + order);
        x += 0.10 * nearTouch(p, 0.34);
        float folds = 0.5 + 0.5 * sin(x * freq + uPhase * 0.22 + order * 1.7);
        float rays = 0.86 + 0.14 * sin(x * freq * 9.0 + order * 3.0 - uPhase * 0.37);
        float edge = hem + 0.16 * sin(x * 3.4 + order * 2.6 + uPhase * 0.27);
        float drop = smoothstep(edge - 1.05, edge - 0.08, p.y) * (1.0 - smoothstep(edge - 0.08, edge + 0.16, p.y));
        return folds * folds * rays * drop;
    }

    float height(float2 p) {
        float2 q = p + 0.16 * sin(p.yx * 2.6 + float2(uPhase * 0.17, -uPhase * 0.13));
        float h = 0.50 * sin(q.x * 3.1 + uPhase * 0.11) * cos(q.y * 2.3 - uPhase * 0.09);
        h += 0.28 * sin(q.x * 5.3 - q.y * 3.7 + uPhase * 0.15);
        h += 0.14 * cos(q.y * 7.9 + q.x * 2.1 - uPhase * 0.19);
        return h + 0.42 * nearTouch(p, 0.30);
    }

    half4 main(float2 fragCoord) {
        float2 size = max(uSize, float2(1.0));
        // En anchos de pantalla. Una muestra pequeña enseña la pantalla entera, encogida
        float tall = max(size.y / size.x, 1.9);
        float2 toP = float2(1.0 / size.x, tall / size.y);
        float2 p = fragCoord * toP;
        float2 moved = p + float2(0.0, uScroll);
        float down = p.y / tall;
        float3 tint = uAccent;
        float a = 0.0;

        if (uStyle < 5.5) {
            float c1 = curtain(moved, 0.0, 4.1, 0.82);
            float c2 = curtain(moved, 1.0, 3.3, 1.42);
            float c3 = curtain(moved, 2.0, 5.2, 2.05) * 0.8;
            float glow = 0.42 * exp(-sq(p.y / 0.55));
            float sum = max(c1 + c2 + c3 + glow, 0.0001);
            tint = (uAccent * (c1 + glow) + uComp * c2 + uHigh * c3) / sum;
            a = clamp(sum * 1.05, 0.0, 1.0);
        } else if (uStyle < 6.5) {
            float2 q = moved * 1.05 + 0.22 * (p - uTouch.xy) * nearTouch(p, 0.42);
            q += 0.52 * sin(q.yx * 1.7 + float2(uPhase * 0.19, uPhase * 0.23) + 1.3);
            q += 0.21 * sin(q.yx * 3.1 + float2(-uPhase * 0.29, uPhase * 0.17) + 2.6);
            q += 0.08 * sin(q.yx * 5.3 + float2(uPhase * 0.37, -uPhase * 0.31) + 4.1);
            float n1 = 0.5 + 0.5 * sin(q.x * 2.1 + q.y * 1.2);
            float n2 = 0.5 + 0.5 * cos(q.y * 1.9 - q.x * 0.8 + 1.1);
            tint = mix(mix(uAccent, uComp, smoothstep(0.2, 0.9, n2)), uHigh, sq(n1) * 0.55);
            a = smoothstep(0.02, 1.0, n1) * (0.62 + 0.38 * n2) + 0.30 * nearTouch(p, 0.36);
        } else if (uStyle < 7.5) {
            float2 c1 = float2(0.16 + 0.18 * sin(uPhase * 0.23), 0.20 + 0.14 * cos(uPhase * 0.19));
            float2 c2 = float2(0.92 - 0.20 * sin(uPhase * 0.17), 0.62 + 0.18 * sin(uPhase * 0.21));
            float2 c3 = float2(0.18 + 0.22 * cos(uPhase * 0.15), 1.16 + 0.16 * sin(uPhase * 0.25));
            float2 c4 = float2(0.86 + 0.16 * cos(uPhase * 0.27), 1.72 + 0.14 * cos(uPhase * 0.13));
            c1 = mix(c1, uTouch.xy, uTouch.z * 0.55);
            c4 = mix(c4, uTouch.xy, uTouch.z * 0.25);
            float2 q = moved + 0.05 * sin(moved.yx * 5.0 + uPhase * 0.33);
            float w1 = exp(-dot(q - c1, q - c1) / 0.20);
            float w2 = exp(-dot(q - c2, q - c2) / 0.17);
            float w3 = exp(-dot(q - c3, q - c3) / 0.19);
            float w4 = exp(-dot(q - c4, q - c4) / 0.16);
            float sum = max(w1 + w2 + w3 + w4, 0.0001);
            tint = (uAccent * (w1 + w4 * 0.5) + uComp * w2 + uHigh * w3 + uComp * w4 * 0.5) / sum;
            a = 1.0 - exp(-sum * 1.5);
        } else if (uStyle < 8.5) {
            const float Lines = 5.5;
            float h = height(moved);
            float hx = height(moved + float2(toP.x, 0.0));
            float hy = height(moved + float2(0.0, toP.y));
            // Cuánto falta, en píxeles, para la curva más cercana: así todas salen igual de finas
            float slope = max(length(float2(hx - h, hy - h)) * Lines, 0.0006);
            float off = abs(fract(h * Lines) - 0.5);
            float gap = (0.5 - off) / slope;
            float line = 1.0 - smoothstep(0.35 * uDp, 1.15 * uDp, gap);
            float lift = smoothstep(-0.7, 0.9, h);
            tint = mix(uComp, mix(uAccent, uHigh, lift * 0.5), smoothstep(-0.45, 0.35, h));
            a = 0.10 + 0.32 * lift * lift + line * (0.70 + 0.30 * lift) + 0.25 * nearTouch(p, 0.3);
        } else {
            float2 c = float2(0.5 + 0.10 * sin(uPhase * 0.13), 0.30 + 0.05 * cos(uPhase * 0.17));
            float r = length(moved - c);
            float wave = 0.5 + 0.5 * sin(r * 13.0 - uPhase * 0.90);
            float rings = sq(sq(wave)) * exp(-r * 0.95);
            float glow = exp(-sq(r / 0.62)) * 0.55 + 0.16 * smoothstep(0.7, 1.0, down);
            float splash = 0.0;
            for (int i = 0; i < 4; i++) {
                float age = uRipples[i].z;
                if (age >= 0.0) {
                    float reach = length(p - uRipples[i].xy);
                    float front = age * 0.72;
                    float width = 0.028 + 0.045 * age;
                    float fade = sq(1.0 - clamp(age / 2.0, 0.0, 1.0));
                    splash += (exp(-sq((reach - front) / width)) + 0.45 * exp(-sq((reach - front * 0.62) / width))) * fade;
                }
            }
            float sum = max(rings + glow + splash, 0.0001);
            tint = (uAccent * glow + mix(uAccent, uComp, smoothstep(0.1, 1.1, r)) * rings + uHigh * splash) / sum;
            a = clamp(rings * 0.72 + glow + splash * 0.9, 0.0, 1.0);
        }

        // Arriba manda y hacia el medio, donde se lee, baja un poco
        float calm = 1.0 - 0.32 * smoothstep(0.12, 0.42, down) + 0.10 * smoothstep(0.75, 1.0, down);
        float3 outCol = mix(uBg, tint, clamp(a, 0.0, 1.0) * calm * uPeak) + dither(fragCoord);
        return half4(clamp(outCol, 0.0, 1.0), 1.0);
    }
""".trimIndent()
