package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * El aire entre las cosas y dentro de ellas. El número de cada paso es lo que mide con la densidad de fábrica;
 * Administración › Espacio y tamaños lo aprieta o lo suelta en toda la app a la vez.
 */
object LionSpace {
    val x2: Dp @Composable @ReadOnlyComposable get() = step(2)
    val x4: Dp @Composable @ReadOnlyComposable get() = step(4)
    val x6: Dp @Composable @ReadOnlyComposable get() = step(6)
    val x8: Dp @Composable @ReadOnlyComposable get() = step(8)
    val x10: Dp @Composable @ReadOnlyComposable get() = step(10)
    val x12: Dp @Composable @ReadOnlyComposable get() = step(12)
    val x14: Dp @Composable @ReadOnlyComposable get() = step(14)
    val x16: Dp @Composable @ReadOnlyComposable get() = step(16)
    val x18: Dp @Composable @ReadOnlyComposable get() = step(18)
    val x20: Dp @Composable @ReadOnlyComposable get() = step(20)
    val x22: Dp @Composable @ReadOnlyComposable get() = step(22)
    val x24: Dp @Composable @ReadOnlyComposable get() = step(24)
    val x28: Dp @Composable @ReadOnlyComposable get() = step(28)
    val x32: Dp @Composable @ReadOnlyComposable get() = step(32)
    val x40: Dp @Composable @ReadOnlyComposable get() = step(40)

    /** Lo mínimo que mide de alto lo que se toca. */
    val touch: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.space.touch.dp

    /** El sitio que deja al final una pantalla para su botón fijo de abajo. */
    val action: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.space.action.dp

    @Composable
    @ReadOnlyComposable
    private fun step(size: Int): Dp = (size * LionTheme.tokens.space.density).dp
}

/** Lo que mide lo que no es texto ni aire: círculos con ícono, miniaturas, botones redondos y filas. */
object LionSize {
    val Dot: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.size.dot.dp
    val Small: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.size.small.dp
    val Medium: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.size.medium.dp
    val Large: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.size.large.dp
    val Thumb: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.size.thumb.dp
    val Tile: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.size.tile.dp

    /** Lo mínimo que mide de alto una fila de lista. */
    val Row: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.size.row.dp
    val Loader: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.size.loader.dp
}

/** Las opacidades de lo que se pone encima: una rayita, el fondo de una etiqueta, una sombra. */
object LionVeil {
    val Faint: Float @Composable @ReadOnlyComposable get() = LionTheme.tokens.veil.faint
    val Soft: Float @Composable @ReadOnlyComposable get() = LionTheme.tokens.veil.soft
    val Light: Float @Composable @ReadOnlyComposable get() = LionTheme.tokens.veil.light
    val Medium: Float @Composable @ReadOnlyComposable get() = LionTheme.tokens.veil.medium
    val Half: Float @Composable @ReadOnlyComposable get() = LionTheme.tokens.veil.half
    val Strong: Float @Composable @ReadOnlyComposable get() = LionTheme.tokens.veil.strong
    val Dense: Float @Composable @ReadOnlyComposable get() = LionTheme.tokens.veil.dense
}

/** El tamaño de los íconos, según con qué van. */
object LionIcon {
    /** Junto a un texto pequeño. */
    val Tiny: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.icon.tiny.dp
    val Small: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.icon.small.dp
    val Medium: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.icon.medium.dp
    /** El de una fila o un campo. */
    val Row: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.icon.row.dp
    val Large: Dp @Composable @ReadOnlyComposable get() = LionTheme.tokens.icon.large.dp
}
