package com.schwarckstudio.lionfitness.ui.components.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.schwarckstudio.lionfitness.domain.logic.ShareBack
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.ui.theme.AccentReach
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.contrastRatio
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import com.schwarckstudio.lionfitness.ui.theme.rotateHue
import kotlin.math.roundToInt

/** Los colores del lienzo. No dependen del tema de la app: lo mismo sale igual de día y de noche. */
@Immutable
internal class ShareInk(val colors: LionColors, val accent: Color, val panel: Color)

@Composable
internal fun rememberShareInk(look: ShareLook, own: Color): ShareInk {
    val appearance = LocalAppearance.current
    val changed = LionTheme.tokens.colors
    return remember(look.back, look.accent, look.darkInk, own, appearance, changed) {
        val dark = when (look.back) {
            ShareBack.Paper -> false
            ShareBack.Clear, ShareBack.Photo -> !look.darkInk
            else -> true
        }
        val chosen = look.accent?.let(::parseHexColor) ?: own
        val palette = lionColors(dark, appearance.copy(ownAccent = chosen, accentReach = AccentReach.Everywhere), changed)
        // El que se eligió, tal cual: la app aclararía u oscurecería su acento según el tema
        val accent = chosen
        when (look.back) {
            ShareBack.Night, ShareBack.Paper -> ShareInk(palette, accent, if (dark) palette.TextPrimary.copy(alpha = 0.07f) else palette.CardBackground.copy(alpha = 0.86f))
            ShareBack.Photo, ShareBack.Clear -> ShareInk(palette, accent, palette.Background.copy(alpha = 0.66f))
            // Encima del propio acento, todo va en el color que mejor se lee sobre él
            ShareBack.Accent -> {
                // Blanco mientras se lea: es lo que mejor queda sobre un color vivo
                val isDeep = contrastRatio(palette.OnDark, accent) >= AccentContrast
                ShareInk(palette.over(accent, if (isDeep) palette.OnDark else palette.Ink), accent, palette.Ink.copy(alpha = if (isDeep) 0.24f else 0.1f))
            }
            ShareBack.Gradient -> accent.readableOn(palette.OnDark, GradientContrast).let { ShareInk(palette.over(it, palette.OnDark), it, palette.OnDark.copy(alpha = 0.13f)) }
        }
    }
}

private const val GradientContrast = 3.6f
private const val AccentContrast = 3f

/** Una paleta de un solo color, para escribir sobre [background]. */
private fun LionColors.over(background: Color, ink: Color): LionColors = copy(
    Background = background, CardBackground = background, Primary = ink, OnPrimary = background, AccentText = ink, Chart = ink,
    TextPrimary = ink, TextSecondary = ink.copy(alpha = 0.8f), TextTertiary = ink.copy(alpha = 0.68f),
    Track = ink.copy(alpha = 0.16f), Hairline = ink.copy(alpha = 0.18f),
    HeatLevel1 = ink.copy(alpha = 0.34f), HeatLevel2 = ink.copy(alpha = 0.54f), HeatLevel3 = ink.copy(alpha = 0.76f), HeatLevel4 = ink,
    PositiveText = ink, NegativeText = ink, WarningText = ink, Gold = ink, GoldText = ink
)

/** Lo que va detrás de todo. Sin fondo no dibuja nada: la imagen queda transparente. */
internal fun Modifier.shareBack(back: ShareBack, ink: ShareInk, photo: ImageBitmap?): Modifier = drawBehind {
    when (back) {
        ShareBack.Clear -> Unit
        ShareBack.Accent -> drawRect(ink.accent)
        ShareBack.Gradient -> drawRect(Brush.linearGradient(listOf(ink.accent, ink.accent.rotateHue(GradientTurn).readableOn(ink.colors.OnDark, GradientDepth))))
        ShareBack.Photo -> if (photo == null) glow(ink) else photo(photo, ink.colors.Background)
        ShareBack.Night, ShareBack.Paper -> glow(ink)
    }
}

private const val GradientTurn = 52f
private const val GradientDepth = 9f

private fun DrawScope.glow(ink: ShareInk) {
    drawRect(ink.colors.Background)
    val reach = size.maxDimension
    drawRect(Brush.radialGradient(listOf(ink.accent.copy(alpha = 0.34f), Color.Transparent), Offset(size.width, 0f), reach * 0.62f))
    drawRect(Brush.radialGradient(listOf(ink.accent.rotateHue(-GradientTurn).copy(alpha = 0.2f), Color.Transparent), Offset(0f, size.height), reach * 0.55f))
}

/** La foto llena el lienzo sin deformarse, con un velo que deja leer encima. */
private fun DrawScope.photo(photo: ImageBitmap, veil: Color) {
    val scale = maxOf(size.width / photo.width, size.height / photo.height)
    val source = IntSize((size.width / scale).roundToInt().coerceAtMost(photo.width), (size.height / scale).roundToInt().coerceAtMost(photo.height))
    drawImage(
        photo, IntOffset((photo.width - source.width) / 2, (photo.height - source.height) / 2), source,
        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()), filterQuality = FilterQuality.High
    )
    drawRect(Brush.verticalGradient(0f to veil.copy(alpha = 0.55f), 0.35f to veil.copy(alpha = 0.22f), 1f to veil.copy(alpha = 0.78f)))
}
