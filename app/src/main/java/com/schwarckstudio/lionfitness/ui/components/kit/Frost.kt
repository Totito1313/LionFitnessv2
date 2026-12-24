package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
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
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor
import com.schwarckstudio.lionfitness.ui.theme.LocalLionColors
import com.schwarckstudio.lionfitness.ui.theme.contrastRatio
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/**
 * Las superficies que dejan ver lo que tapan: un color liso con transparencia, sin adornos de cristal. Desenfoca lo que pasa por
 * encima de textos (hojas, menús, botones de la barra); una tarjeta o un control suelto tienen detrás el fondo, que ya es difuso.
 */
enum class FrostLevel {
    /** Lo que va sobre otra superficie: celdas, filas, controles dentro de una tarjeta. */
    Item,

    /** La tarjeta y todo lo que va suelto como ella: hojas, controles, menús, avisos y botones de la barra. */
    Control
}

/** Sin desenfoque posible (Android 11) una hoja o un menú van casi opacos, para que se lean. */
internal const val NoBlurAlpha = 0.94f

/**
 * Opacidad del relleno de [level]. [tint] va de 0, lo más transparente, a 1, liso.
 */
internal fun frostAlpha(level: FrostLevel, tint: Float = FrostTokens().tint): Float {
    val t = tint.coerceIn(0f, 1f)
    return when (level) {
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
    val behind = cell.compositeOver(CardBackground)
    val worst = cell.compositeOver(CardBackground.copy(alpha = frostAlpha(FrostLevel.Control, tint)).compositeOver(TextPrimary))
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

/**
 * El cartel de un entreno en curso. Donde lo hay, todo lo que flota encima lleva el material de las tarjetas y lo desenfoca: botones, píldoras
 * y paneles. En los demás carteles un botón es un velo blanco.
 */
val LocalPosterSource = staticCompositionLocalOf<HazeState?> { null }

/** El lugar de esta hoja en la pila: así no se desenfoca a sí misma ni a las que tiene encima. */
internal val LocalFrostDepth = staticCompositionLocalOf { 0 }

/** Cuántas tarjetas u hojas envuelven a esta pieza. */
internal val LocalCardDepth = staticCompositionLocalOf { 0 }

/** Marca lo que verán borroso las hojas y los menús. Las barras tienen su propia fuente, con índice 0, dentro de esta. */
fun Modifier.frostSource(state: HazeState): Modifier = hazeSource(state, zIndex = 1f)

/** El material de las tarjetas, y el de todo lo que va suelto en la pantalla. Se gradúa con un solo mando, el tinte del Frost. */
@Composable
internal fun frostFill(): Color = LionTheme.colors.CardBackground.copy(alpha = frostAlpha(FrostLevel.Control, LionTheme.tokens.frost.tint))

/**
 * Lo que flota sobre el contenido con el material de una tarjeta: además de dejar ver lo que hay detrás, en [source], lo desenfoca.
 * Apagado el Frost, [solid].
 */
@Composable
fun Modifier.frostFloating(shape: Shape, source: HazeState? = LocalFrostSource.current, solid: Color = LionTheme.colors.Menu): Modifier {
    val fill = frostFloatingColor(source, solid)
    if (!LocalAppearance.current.frost || source == null || !LionTheme.blurEnabled) return clip(shape).background(fill)
    val tokens = LionTheme.tokens.frost
    return clip(shape).blurBehind(source, LionTheme.colors.Background, tokens.blur.dp, tint = fill, grain = tokens.grain).frostBorder(shape)
}

@Composable
private fun frostFloatingColor(source: HazeState?, solid: Color): Color = when {
    !LocalAppearance.current.frost -> solid
    source == null || !LionTheme.blurEnabled -> LionTheme.colors.CardBackground.copy(alpha = NoBlurAlpha)
    else -> frostFill()
}

/** Lo que hay detrás de los textos de un menú que cae sobre un degradado, que es lo más duro que suele tapar. */
internal fun LionColors.menuOnGradient(tint: Float = FrostTokens().tint): Color =
    CardBackground.copy(alpha = frostAlpha(FrostLevel.Control, tint)).compositeOver(lerp(Background, TextPrimary, 0.55f))

/** Este color, ajustado lo justo para leerse en un [FrostMenu]. */
@Composable
internal fun Color.onMenu(): Color {
    val colors = LionTheme.colors
    val tint = LionTheme.tokens.frost.tint
    if (!LocalAppearance.current.frost) return this
    return remember(this, colors, tint) { readableOn(colors.menuOnGradient(tint)) }
}

/**
 * El panel de todos los menús: el material de una tarjeta y un filo, que lo separa cuando cae sobre otra. La sombra la pone quien
 * lo abre. [scrolls] le pone tope de alto y apaga las opciones hacia los bordes.
 */
@Composable
fun FrostMenu(
    modifier: Modifier = Modifier, padding: PaddingValues = PaddingValues(LionSpace.x8), source: HazeState? = LocalFrostSource.current,
    scrolls: Boolean = true, spacing: Dp = 0.dp, maxHeight: Dp = LionTheme.tokens.menu.maxHeight.dp, content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LionTheme.tokens.menu
    CompositionLocalProvider(LocalCardDepth provides LocalCardDepth.current + 1, LocalEdgeColor provides frostFloatingColor(source, LionTheme.colors.Menu)) {
        Column(
            Modifier.frostFloating(LionShapes.Menu, source)
                .then(if (tokens.border > 0f) Modifier.border(tokens.border.dp, LionTheme.colors.Hairline, LionShapes.Menu) else Modifier)
                .then(modifier)
                .then(if (scrolls) Modifier.heightIn(max = maxHeight).fadingVerticalScroll() else Modifier)
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(spacing), content = content
        )
    }
}

/**
 * Lo que va dentro de una tarjeta que deja ver algo que no es el fondo: una hoja, o una sobre el color de una rutina. Las tintas se ajustan
 * lo justo para leerse encima.
 */
@Composable
fun FrostInside(content: @Composable () -> Unit) {
    val colors = LionTheme.colors
    val frost = LocalAppearance.current.frost
    val tint = LionTheme.tokens.frost.tint
    val inside = remember(colors, frost, tint) { if (frost) colors.onFrostSheet(tint) else colors }
    CompositionLocalProvider(LocalCardDepth provides LocalCardDepth.current + 1, LocalLionColors provides inside, LocalEdgeColor provides frostPanelColor(colors.CardBackground), content = content)
}

/** El panel de una hoja, con su sombra: una tarjeta que flota, del mismo material que las demás y con lo que tapa desenfocado. Apagado el Frost, [solid]. */
@Composable
fun Modifier.frostPanel(
    shape: Shape, solid: Color = LionTheme.colors.Sheet, elevation: Dp = LionTheme.tokens.sheet.shadow.dp, source: HazeState? = LocalFrostSource.current
): Modifier {
    val base = shadow(elevation, shape, clip = false).clip(shape)
    if (!LocalAppearance.current.frost) return base.background(solid)
    // Sin nada que desenfocar detrás, casi opaca: con el relleno de una tarjeta se leería lo de debajo como a través de un cristal
    if (source == null || !LionTheme.blurEnabled) return base.background(LionTheme.colors.CardBackground.copy(alpha = NoBlurAlpha))
    val fill = frostPanelColor(solid)
    val tokens = LionTheme.tokens.frost
    return base.blurBehind(source, LionTheme.colors.Background, tokens.blur.dp, tint = fill, grain = tokens.grain).frostBorder(shape)
}

/** El relleno de una hoja, que es el de una tarjeta: es también el color de sus bordes al desplazar. */
@Composable
internal fun frostPanelColor(solid: Color): Color = when {
    !LocalAppearance.current.frost -> solid
    LocalFrostSource.current == null || !LionTheme.blurEnabled -> LionTheme.colors.CardBackground.copy(alpha = NoBlurAlpha)
    else -> frostFill()
}

@Composable
private fun Modifier.frostBorder(shape: Shape): Modifier {
    val opacity = LionTheme.tokens.frost.border
    return if (opacity <= 0f) this else border(1.dp, LionTheme.colors.TextPrimary.copy(alpha = opacity), shape)
}

/**
 * Un control suelto, del mismo tono en toda la pantalla. Apagado el Frost, [solid]. Con [base], ese color siempre,
 * también dentro de una tarjeta o de una hoja. Sobre el cartel de un entreno, además lo desenfoca.
 */
@Composable
fun Modifier.frostControl(shape: Shape, solid: Color = LionTheme.colors.Neutral, base: Color? = null): Modifier {
    if (!LocalAppearance.current.frost) return clip(shape).background(base ?: solid)
    val tint = LionTheme.tokens.frost.tint
    if (base != null) return clip(shape).background(base.copy(alpha = frostAlpha(FrostLevel.Control, tint))).frostBorder(shape)
    val level = frostLevelAt(FrostLevel.Control, LocalCardDepth.current)
    val poster = LocalPosterSource.current
    if (poster != null && level == FrostLevel.Control && LionTheme.blurEnabled) {
        val tokens = LionTheme.tokens.frost
        return clip(shape).blurBehind(poster, LionTheme.colors.Background, tokens.blur.dp, tint = frostFill(), grain = tokens.grain).frostBorder(shape)
    }
    val color = if (level == FrostLevel.Item) LionTheme.colors.TextPrimary else LionTheme.colors.CardBackground
    return clip(shape).background(color.copy(alpha = frostAlpha(level, tint))).frostBorder(shape)
}
