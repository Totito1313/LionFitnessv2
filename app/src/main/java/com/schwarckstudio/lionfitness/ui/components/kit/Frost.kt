package com.schwarckstudio.lionfitness.ui.components.kit

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlin.random.Random

/**
 * El Frost de las hojas, los menús, los controles y lo que va dentro.
 *
 * Es plano, como una tarjeta translúcida: un solo tono que deja pasar lo de atrás y un grano fino encima.
 * Sin brillo, sin degradado y sin filo claro: eso lo haría parecer cristal. Las hojas y los menús desenfocan
 * lo que tienen detrás ([LocalFrostSource]); detrás de un control solo está el fondo, que ya es difuso, y
 * basta la transparencia.
 */
enum class FrostLevel {
    /** Una hoja o el panel de un menú, sobre el contenido. */
    Surface,

    /** Lo que va sobre otra superficie: celdas, filas, controles dentro de una tarjeta. */
    Item,

    /** Un control suelto sobre la pantalla: pestañas, chips, botones neutros. */
    Control
}

/** Cuánto tapa el tinte (0 a 1), cuánto se desenfoca y cuánto grano lleva. Los mismos para toda la app. */
private const val Tint = 0.21f
private val Blur = 28.dp
private const val Grain = 0.05f

/** Sin desenfoque posible (Android 11) una hoja o un menú van casi opacos, para que se lean. */
internal const val NoBlurAlpha = 0.94f

/**
 * Opacidad del relleno de [level]. Con [tint] en 1 no se ve nada detrás; hacia 0, casi solo el desenfoque.
 * Una hoja tapa más que un control: detrás puede haber un degradado o una foto, y encima va texto.
 */
internal fun frostAlpha(level: FrostLevel, tint: Float = Tint): Float {
    val t = tint.coerceIn(0f, 1f)
    return when (level) {
        FrostLevel.Surface -> 0.74f + t * 0.26f
        FrostLevel.Control -> 0.45f + t * 0.55f
        FrostLevel.Item -> 0.03f + t * 0.15f
    }
}

/** Un control dentro de una tarjeta de su mismo color no se vería: ahí es un velo, como las celdas. */
internal fun frostLevelAt(level: FrostLevel, cardDepth: Int): FrostLevel =
    if (level == FrostLevel.Control && cardDepth > 0) FrostLevel.Item else level

/** Lo que hay detrás de una hoja o de un menú: la app entera y, dentro de una hoja, también esa hoja. */
val LocalFrostSource = staticCompositionLocalOf<HazeState?> { null }

/** Cuántas hojas hay abiertas por debajo: cada una desenfoca solo lo que está detrás de ella. */
internal val LocalFrostDepth = staticCompositionLocalOf { 0 }

/** Cuántas tarjetas u hojas envuelven a esta pieza. */
internal val LocalCardDepth = staticCompositionLocalOf { 0 }

/** Va en el contenedor más de afuera, por encima (1) de la fuente de las barras (0), que está dentro. */
fun Modifier.frostSource(state: HazeState): Modifier = hazeSource(state, zIndex = 1f)

/** El panel de una hoja o de un menú, con su sombra. [solid] es su color, liso si el Frost está apagado. */
@Composable
fun Modifier.frostPanel(shape: Shape, solid: Color = LionTheme.colors.Sheet, elevation: Dp = 16.dp): Modifier {
    val base = shadow(elevation, shape, clip = false).clip(shape)
    if (!LocalAppearance.current.frost) return base.background(solid)
    val source = LocalFrostSource.current
    val fill = solid.copy(alpha = frostAlpha(FrostLevel.Surface))
    if (source == null || !LionTheme.blurEnabled) return base.background(solid.copy(alpha = NoBlurAlpha)).frostGrain()
    return base.hazeEffect(source, HazeStyle(LionTheme.colors.Background, HazeTint(fill), Blur, Grain))
}

/** Un control suelto. Apagado el Frost, [solid]. El mismo tono para todos los de una pantalla. */
@Composable
fun Modifier.frostControl(shape: Shape, solid: Color = LionTheme.colors.Neutral): Modifier {
    if (!LocalAppearance.current.frost) return clip(shape).background(solid)
    val level = frostLevelAt(FrostLevel.Control, LocalCardDepth.current)
    val color = if (level == FrostLevel.Item) LionTheme.colors.TextPrimary else LionTheme.colors.CardBackground
    return clip(shape).background(color.copy(alpha = frostAlpha(level))).frostGrain()
}

private fun Modifier.frostGrain(): Modifier = drawBehind { drawRect(GrainBrush, alpha = Grain) }

/** Un mosaico fijo y pequeño, hecho una vez: repetirlo cuesta lo mismo que pintar un color. */
private val GrainBrush: ShaderBrush by lazy {
    val tile = Bitmap.createBitmap(grainPixels(), GrainSize, GrainSize, Bitmap.Config.ARGB_8888).asImageBitmap()
    ShaderBrush(ImageShader(tile, TileMode.Repeated, TileMode.Repeated))
}

internal const val GrainSize = 128

/** Motas claras y oscuras a partes iguales, para que no aclaren ni oscurezcan. Siempre las mismas. */
internal fun grainPixels(): IntArray {
    val random = Random(6088)
    return IntArray(GrainSize * GrainSize) {
        val alpha = random.nextInt(256)
        val tone = if (random.nextBoolean()) 0xFFFFFF else 0x000000
        (alpha shl 24) or tone
    }
}
