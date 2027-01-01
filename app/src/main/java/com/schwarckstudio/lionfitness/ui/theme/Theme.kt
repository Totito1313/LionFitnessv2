package com.schwarckstudio.lionfitness.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.schwarckstudio.lionfitness.domain.logic.Module

val LocalLionColors = staticCompositionLocalOf { LightLionColors }
val LocalHapticFeedbackEnabled = staticCompositionLocalOf { true }

/** El esfuerzo se lee en repeticiones en reserva (RIR) y no en RPE. Guardado va siempre en RPE. */
val LocalEffortAsRir = staticCompositionLocalOf { false }

/** Si la persona tiene un reloj con la app: solo entonces se enseña qué ejercicios sabe contar. */
val LocalHasWatch = staticCompositionLocalOf { false }

/** Lo que la persona apagó en Ajustes, en Funciones. */
val LocalModulesOff = staticCompositionLocalOf { emptySet<Module>() }

val Module.isOn: Boolean @Composable @ReadOnlyComposable get() = this !in LocalModulesOff.current
val LocalBlurEnabled = staticCompositionLocalOf { false }

/** El tema de la app: los colores según el modo y el acento, la letra elegida y las medidas de cada pieza ([tokens]). */
@Composable
fun LionFitnessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appearance: Appearance = Appearance(),
    tokens: DesignTokens = DesignTokens(),
    content: @Composable () -> Unit
) = Painted(darkTheme || appearance.saver, remember(appearance) { appearance.inEffect }, remember(tokens, appearance.saver) { if (appearance.saver) tokens.onBlack() else tokens }, content)

@Composable
private fun Painted(darkTheme: Boolean, appearance: Appearance, tokens: DesignTokens, content: @Composable () -> Unit) {
    val colors = remember(darkTheme, appearance.accent, appearance.ownAccent, appearance.accentReach, appearance.saver, tokens.colors) {
        lionColors(darkTheme, appearance, tokens.colors).let { if (appearance.saver) it.onBlack() else it }
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            SystemBars.dark = darkTheme
            SystemBars.paint(view.context as Activity)
        }
    }
    CompositionLocalProvider(
        LocalLionColors provides colors,
        LocalDesignTokens provides remember(tokens, appearance.lessMotion) { if (appearance.lessMotion) tokens.copy(motion = tokens.motion.calm()) else tokens },
        LocalAppearance provides appearance,
        LocalEdgeColor provides Color.Unspecified,
        // Antes de Android 12 el teléfono no sabe desenfocar
        LocalBlurEnabled provides (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !appearance.saver),
        LocalMotionEnabled provides (systemAllowsMotion() && !appearance.lessMotion)
    ) {
        MaterialTheme(remember(colors, darkTheme) { colors.toMaterialScheme(darkTheme) }, typography = materialTypography(), content = content)
    }
}

/** Las barras del sistema son transparentes: solo cambia el color de sus íconos. Se toca siempre desde el hilo de la interfaz. */
internal object SystemBars {
    var dark = false

    /** Cuántos piden los de arriba en blanco, por tener detrás un color vivo. Al pasar de uno a otro están los dos un momento: el que se va no puede apagar lo que pidió el que llega. */
    var overColor = 0

    fun paint(activity: Activity) = WindowCompat.getInsetsController(activity.window, activity.window.decorView).run {
        isAppearanceLightStatusBars = !dark && overColor == 0
        isAppearanceLightNavigationBars = !dark
    }
}

/** El mismo tema con otra forma de moverse las piezas de Material: así sus hojas suben y bajan con los tokens de la app. */
@Composable
fun LionMotionScheme(scheme: MotionScheme, content: @Composable () -> Unit) =
    MaterialTheme(MaterialTheme.colorScheme, scheme, MaterialTheme.shapes, materialTypography(), content)

/** La paleta del modo, con el acento de [look] hasta donde llegue y, encima, lo cambiado a mano. */
fun lionColors(dark: Boolean, look: Appearance, overrides: ColorOverrides = ColorOverrides()): LionColors {
    val own = overrides.of(dark)
    val accent = own[ColorToken.Primary.name]?.let(::parseHexColor) ?: look.accentColor(dark)
    val palette = (if (dark) DarkLionColors else LightLionColors).withAccent(accent)
    return (if (look.accentReach == AccentReach.Everywhere) palette.withAccentEverywhere() else palette).withOverrides(own)
}

/** Todas las superficies en negro: en una pantalla OLED, apagadas. Los controles y las celdas conservan su gris, que es lo que dice qué se toca. */
fun LionColors.onBlack(): LionColors = Color.Black.let { copy(Background = it, CardBackground = it, Sheet = it, Menu = it, Island = it, Dock = it) }

/**
 * Todos los roles de Material salen de los tokens. Los que se dejaban sin definir tomaban el
 * lila de fábrica de Material 3 (miniaturas, botones tonales, diálogos, selectores).
 */
private fun LionColors.toMaterialScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = Primary,
        onPrimary = OnPrimary,
        primaryContainer = Neutral,
        onPrimaryContainer = TextPrimary,
        inversePrimary = OnPrimary,
        secondary = TextSecondary,
        onSecondary = OnCta,
        secondaryContainer = Neutral,
        onSecondaryContainer = TextPrimary,
        tertiary = Primary,
        onTertiary = OnPrimary,
        tertiaryContainer = Neutral,
        onTertiaryContainer = TextPrimary,
        background = Background,
        onBackground = TextPrimary,
        surface = Background,
        onSurface = TextPrimary,
        surfaceVariant = Neutral,
        onSurfaceVariant = TextSecondary,
        surfaceTint = Color.Transparent,
        inverseSurface = TextPrimary,
        inverseOnSurface = Background,
        error = Error,
        onError = OnDark,
        errorContainer = Error.copy(alpha = 0.14f),
        onErrorContainer = NegativeText,
        outline = TextTertiary,
        outlineVariant = Hairline,
        scrim = Scrim,
        surfaceBright = CardBackground,
        surfaceDim = Background,
        surfaceContainer = Sheet,
        surfaceContainerHigh = Sheet,
        surfaceContainerHighest = Neutral,
        surfaceContainerLow = CardBackground,
        surfaceContainerLowest = CardBackground,
    )
}

/** Por aquí se piden los colores y las medidas. */
object LionTheme {
    val colors: LionColors
        @Composable @ReadOnlyComposable get() = LocalLionColors.current

    val tokens: DesignTokens
        @Composable @ReadOnlyComposable get() = LocalDesignTokens.current

    val blurEnabled: Boolean
        @Composable @ReadOnlyComposable get() = LocalBlurEnabled.current

    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = colors.Background.luminance() < 0.5f
}
