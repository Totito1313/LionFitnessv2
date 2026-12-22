package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.schwarckstudio.lionfitness.ui.theme.FrostTokens
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.contrastRatio
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/**
 * Las superficies que dejan ver lo que tapan: un color liso con transparencia, sin adornos de cristal. Solo las hojas
 * y los menús desenfocan ([LocalFrostSource]), porque pasan por encima de textos; un control tiene detrás el fondo.
 */
enum class FrostLevel {
    /** Una hoja o el panel de un menú, sobre el contenido. */
    Surface,

    /** Lo que va sobre otra superficie: celdas, filas, controles dentro de una tarjeta. */
    Item,

    /** Un control suelto sobre la pantalla: pestañas, chips, botones neutros. */
    Control
}

/** Sin desenfoque posible (Android 11) una hoja o un menú van casi opacos, para que se lean. */
internal const val NoBlurAlpha = 0.94f

/**
 * Opacidad del relleno de [level]. [tint] va de 0, lo más transparente, a 1, liso.
 * Un control tapa más que una hoja: detrás no lleva desenfoque y con menos no se distinguiría del fondo.
 */
internal fun frostAlpha(level: FrostLevel, tint: Float = FrostTokens().tint): Float {
    val t = tint.coerceIn(0f, 1f)
    return when (level) {
        FrostLevel.Surface -> 0.12f + t * 0.88f
        FrostLevel.Control -> 0.45f + t * 0.55f
        FrostLevel.Item -> 0.03f + t * 0.15f
    }
}

/** En una tarjeta, que es de su mismo color, un control se perdería; por eso allí usa el nivel de las celdas. */
internal fun frostLevelAt(level: FrostLevel, cardDepth: Int): FrostLevel =
    if (level == FrostLevel.Control && cardDepth > 0) FrostLevel.Item else level

/**
 * Los colores dentro de una hoja con Frost: las celdas son un velo más denso que en una tarjeta, y los textos se
 * ajustan lo justo para leerse encima. Los grises, además, aguantan que detrás quede un botón negro o blanco.
 */
internal fun LionColors.onFrostSheet(tint: Float = FrostTokens().tint): LionColors {
    val cell = TextPrimary.copy(alpha = frostAlpha(FrostLevel.Item, tint))
    val behind = cell.compositeOver(Sheet)
    val worst = cell.compositeOver(Sheet.copy(alpha = frostAlpha(FrostLevel.Surface, tint)).compositeOver(TextPrimary))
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

/** El lugar de esta hoja en la pila: así no se desenfoca a sí misma ni a las que tiene encima. */
internal val LocalFrostDepth = staticCompositionLocalOf { 0 }

/** Cuántas tarjetas u hojas envuelven a esta pieza. */
internal val LocalCardDepth = staticCompositionLocalOf { 0 }

/** Marca lo que verán borroso las hojas y los menús. Las barras tienen su propia fuente, con índice 0, dentro de esta. */
fun Modifier.frostSource(state: HazeState): Modifier = hazeSource(state, zIndex = 1f)

/** El panel de una hoja o de un menú, con su sombra. [solid] es su color, liso si el Frost está apagado. */
@Composable
fun Modifier.frostPanel(
    shape: Shape, solid: Color = LionTheme.colors.Sheet, elevation: Dp = LionTheme.tokens.sheet.shadow.dp
): Modifier {
    val base = shadow(elevation, shape, clip = false).clip(shape)
    val source = LocalFrostSource.current
    val fill = frostPanelColor(solid)
    if (!LocalAppearance.current.frost || source == null || !LionTheme.blurEnabled) return base.background(fill)
    val tokens = LionTheme.tokens.frost
    return base.blurBehind(source, LionTheme.colors.Background, tokens.blur.dp, tint = fill, grain = tokens.grain).frostBorder(shape)
}

/** El relleno de una hoja o de un menú, con la transparencia que le toca: es también el color de sus bordes al desplazar. */
@Composable
internal fun frostPanelColor(solid: Color): Color = when {
    !LocalAppearance.current.frost -> solid
    LocalFrostSource.current == null || !LionTheme.blurEnabled -> solid.copy(alpha = NoBlurAlpha)
    else -> solid.copy(alpha = frostAlpha(FrostLevel.Surface, LionTheme.tokens.frost.tint))
}

@Composable
private fun Modifier.frostBorder(shape: Shape): Modifier {
    val opacity = LionTheme.tokens.frost.border
    return if (opacity <= 0f) this else border(1.dp, LionTheme.colors.TextPrimary.copy(alpha = opacity), shape)
}

/**
 * Un control suelto, del mismo tono en toda la pantalla. Apagado el Frost, [solid]. Con [base], ese color siempre,
 * también dentro de una tarjeta o de una hoja.
 */
@Composable
fun Modifier.frostControl(shape: Shape, solid: Color = LionTheme.colors.Neutral, base: Color? = null): Modifier {
    if (!LocalAppearance.current.frost) return clip(shape).background(base ?: solid)
    val tint = LionTheme.tokens.frost.tint
    if (base != null) return clip(shape).background(base.copy(alpha = frostAlpha(FrostLevel.Control, tint))).frostBorder(shape)
    val level = frostLevelAt(FrostLevel.Control, LocalCardDepth.current)
    val color = if (level == FrostLevel.Item) LionTheme.colors.TextPrimary else LionTheme.colors.CardBackground
    return clip(shape).background(color.copy(alpha = frostAlpha(level, tint))).frostBorder(shape)
}
