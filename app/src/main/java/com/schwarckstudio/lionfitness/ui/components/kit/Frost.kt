package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.contrastRatio
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

/**
 * El Frost de las hojas, los menús, los controles y lo que va dentro.
 *
 * Es plano, como una tarjeta translúcida: un solo tono que deja pasar lo de atrás. Sin brillo, sin degradado y
 * sin filo claro: eso lo haría parecer cristal. Las hojas y los menús desenfocan lo que tienen detrás
 * ([LocalFrostSource]); detrás de un control solo está el fondo, que ya es difuso, y basta la transparencia.
 */
enum class FrostLevel {
    /** Una hoja o el panel de un menú, sobre el contenido. */
    Surface,

    /** Lo que va sobre otra superficie: celdas, filas, controles dentro de una tarjeta. */
    Item,

    /** Un control suelto sobre la pantalla: pestañas, chips, botones neutros. */
    Control
}

/** Cuánto tapa el tinte (0 a 1) y cuánto se desenfoca. Los mismos para toda la app. */
private const val Tint = 0.6f
private val Blur = 20.dp

/** Sin desenfoque posible (Android 11) una hoja o un menú van casi opacos, para que se lean. */
internal const val NoBlurAlpha = 0.94f

/**
 * Opacidad del relleno de [level]. Con [tint] en 1 no se ve nada detrás; hacia 0, casi solo el desenfoque.
 * Un control tapa más que una hoja: detrás no lleva desenfoque y con menos no se distinguiría del fondo.
 */
internal fun frostAlpha(level: FrostLevel, tint: Float = Tint): Float {
    val t = tint.coerceIn(0f, 1f)
    return when (level) {
        FrostLevel.Surface -> 0.12f + t * 0.88f
        FrostLevel.Control -> 0.45f + t * 0.55f
        FrostLevel.Item -> 0.03f + t * 0.15f
    }
}

/** Un control dentro de una tarjeta de su mismo color no se vería: ahí es un velo, como las celdas. */
internal fun frostLevelAt(level: FrostLevel, cardDepth: Int): FrostLevel =
    if (level == FrostLevel.Control && cardDepth > 0) FrostLevel.Item else level

/**
 * Los colores dentro de una hoja con Frost: las celdas son un velo más denso que en una tarjeta, y los textos se
 * ajustan lo justo para leerse encima. Los grises, además, aguantan que detrás quede un botón negro o blanco.
 */
internal fun LionColors.onFrostSheet(): LionColors {
    val cell = TextPrimary.copy(alpha = frostAlpha(FrostLevel.Item))
    val behind = cell.compositeOver(Sheet)
    val worst = cell.compositeOver(Sheet.copy(alpha = frostAlpha(FrostLevel.Surface)).compositeOver(TextPrimary))
    fun Color.grey() = (0..19).map { lerp(this, TextPrimary, it * 0.05f) }
        .firstOrNull { contrastRatio(it, behind) >= 4.5f && contrastRatio(it, worst) >= 2.5f } ?: TextPrimary
    return copy(
        Cell = cell,
        TextSecondary = TextSecondary.grey(),
        TextTertiary = TextTertiary.grey(),
        PositiveText = PositiveText.readableOn(behind),
        NegativeText = NegativeText.readableOn(behind),
        WarningText = WarningText.readableOn(behind),
        InfoText = InfoText.readableOn(behind),
        AccentText = AccentText.readableOn(behind),
        TealText = TealText.readableOn(behind),
        PurpleText = PurpleText.readableOn(behind),
        GoldText = GoldText.readableOn(behind)
    )
}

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
    if (source == null || !LionTheme.blurEnabled) return base.background(solid.copy(alpha = NoBlurAlpha))
    return base.hazeEffect(source, HazeStyle(LionTheme.colors.Background, HazeTint(fill), Blur, noiseFactor = 0f))
}

/**
 * Un control suelto, del mismo tono en toda la pantalla. Apagado el Frost, [solid]. Con [base], ese color siempre,
 * también dentro de una tarjeta o de una hoja.
 */
@Composable
fun Modifier.frostControl(shape: Shape, solid: Color = LionTheme.colors.Neutral, base: Color? = null): Modifier {
    if (!LocalAppearance.current.frost) return clip(shape).background(base ?: solid)
    if (base != null) return clip(shape).background(base.copy(alpha = frostAlpha(FrostLevel.Control)))
    val level = frostLevelAt(FrostLevel.Control, LocalCardDepth.current)
    val color = if (level == FrostLevel.Item) LionTheme.colors.TextPrimary else LionTheme.colors.CardBackground
    return clip(shape).background(color.copy(alpha = frostAlpha(level)))
}
