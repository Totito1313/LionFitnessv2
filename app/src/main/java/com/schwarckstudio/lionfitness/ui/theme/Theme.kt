package com.schwarckstudio.lionfitness.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat

/**
 * LionFitness Design System - Theme
 */

// Custom composition locals for design tokens
val LocalLionColors = staticCompositionLocalOf { LightLionColors }
val LocalLionEffects = staticCompositionLocalOf { LightLionEffects }
val LocalSpacing = staticCompositionLocalOf { Spacing }
val LocalRadius = staticCompositionLocalOf { Radius }
val LocalElevation = staticCompositionLocalOf { Elevation }
val LocalIconSize = staticCompositionLocalOf { IconSize }
val LocalComponentSize = staticCompositionLocalOf { ComponentSize }
val LocalHapticFeedbackEnabled = staticCompositionLocalOf { true }

/** El esfuerzo se lee en repeticiones en reserva (RIR) y no en RPE. Guardado va siempre en RPE. */
val LocalEffortAsRir = staticCompositionLocalOf { false }
val LocalTitleFontFamily = staticCompositionLocalOf { AntonFontFamily }
val LocalBodyFontFamily = staticCompositionLocalOf { OneUiSansFontFamily }
val LocalBlurEnabled = staticCompositionLocalOf { false }


@Composable
fun LionFitnessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disabled for consistent brand colors
    titleFontFamily: FontFamily = AntonFontFamily, // Default to Anton
    bodyFontFamily: FontFamily = OneUiSansFontFamily, // Default to One UI Sans
    appearance: Appearance = Appearance(),
    content: @Composable () -> Unit
) {
    val lionColors = remember(darkTheme, appearance.accent) {
        (if (darkTheme) DarkLionColors else LightLionColors).withAccent(appearance.accent.color(darkTheme))
    }
    val lionEffects = if (darkTheme) DarkLionEffects else LightLionEffects
    
    // Disable blur on older devices for performance/compatibility
    val isBlurEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    
    val typography = getLionTypography(titleFontFamily, bodyFontFamily)

    val materialColorScheme = lionColors.toMaterialScheme(darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Set status bar color
            window.statusBarColor = lionColors.Background.toArgb()
            // Set navigation bar color
            window.navigationBarColor = lionColors.NavBackground.toArgb()
            // Configure light/dark icons
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    
    CompositionLocalProvider(
        LocalLionColors provides lionColors,
        LocalLionEffects provides lionEffects,
        LocalSpacing provides Spacing,
        LocalRadius provides Radius,
        LocalElevation provides Elevation,
        LocalIconSize provides IconSize,
        LocalComponentSize provides ComponentSize,
        LocalTitleFontFamily provides titleFontFamily,
        LocalBodyFontFamily provides bodyFontFamily,
        LocalBlurEnabled provides isBlurEnabled,
        LocalAppearance provides appearance,
        LocalMotionEnabled provides systemAllowsMotion()
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = typography,
            content = content
        )
    }
}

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
        surface = Surface,
        onSurface = TextPrimary,
        surfaceVariant = Neutral,
        onSurfaceVariant = TextSecondary,
        surfaceTint = Color.Transparent,
        inverseSurface = TextPrimary,
        inverseOnSurface = Background,
        error = Error,
        onError = Color.White,
        errorContainer = Error.copy(alpha = 0.14f),
        onErrorContainer = NegativeText,
        outline = TextTertiary,
        outlineVariant = Hairline,
        scrim = Color.Black,
        surfaceBright = CardBackground,
        surfaceDim = Background,
        surfaceContainer = Sheet,
        surfaceContainerHigh = Sheet,
        surfaceContainerHighest = Neutral,
        surfaceContainerLow = CardBackground,
        surfaceContainerLowest = CardBackground,
    )
}

// Extension properties for easy access to custom tokens
object LionTheme {
    val colors: LionColors
        @Composable
        get() = LocalLionColors.current

    val effects: LionEffects
        @Composable
        get() = LocalLionEffects.current

    val spacing: Spacing
        @Composable
        get() = LocalSpacing.current
    
    val radius: Radius
        @Composable
        get() = LocalRadius.current
    
    val elevation: Elevation
        @Composable
        get() = LocalElevation.current
    
    val iconSize: IconSize
        @Composable
        get() = LocalIconSize.current
    
    val componentSize: ComponentSize
        @Composable
        get() = LocalComponentSize.current

    val blurEnabled: Boolean
        @Composable
        get() = LocalBlurEnabled.current

    val isDark: Boolean
        @Composable
        get() = colors.Background.luminance() < 0.5f
}
