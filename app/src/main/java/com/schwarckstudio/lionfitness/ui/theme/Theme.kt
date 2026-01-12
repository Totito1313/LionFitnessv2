package com.schwarckstudio.lionfitness.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat

/**
 * LionFitness Design System - Theme
 * Light theme only (matching Figma design)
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
val LocalTitleFontFamily = staticCompositionLocalOf { AntonFontFamily }
val LocalBodyFontFamily = staticCompositionLocalOf { OneUiSansFontFamily }
val LocalBlurEnabled = staticCompositionLocalOf { false }


@Composable
fun LionFitnessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disabled for consistent brand colors
    titleFontFamily: FontFamily = AntonFontFamily, // Default to Anton
    bodyFontFamily: FontFamily = OneUiSansFontFamily, // Default to One UI Sans
    content: @Composable () -> Unit
) {
    val lionColors = if (darkTheme) DarkLionColors else LightLionColors
    val lionEffects = if (darkTheme) DarkLionEffects else LightLionEffects
    
    // Disable blur on older devices for performance/compatibility
    val isBlurEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    
    val typography = getLionTypography(titleFontFamily, bodyFontFamily)

    // Update Material 3 generic scheme to match our custom tokens roughly
    // This ensures standard components (like Switch, Checkbox) pick up reasonable defaults
    val materialColorScheme = if (darkTheme) {
        darkColorScheme(
            primary = lionColors.Primary,
            onPrimary = lionColors.OnPrimary,
            background = lionColors.Background,
            onBackground = lionColors.TextPrimary,
            surface = lionColors.Surface,
            onSurface = lionColors.TextPrimary,
            error = lionColors.AccentRed
        )
    } else {
        lightColorScheme(
            primary = lionColors.Primary,
            onPrimary = lionColors.OnPrimary,
            background = lionColors.Background,
            onBackground = lionColors.TextPrimary,
            surface = lionColors.Surface,
            onSurface = lionColors.TextPrimary,
            error = lionColors.AccentRed
        )
    }
    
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
        LocalTitleFontFamily provides titleFontFamily,
        LocalBodyFontFamily provides bodyFontFamily,
        LocalBlurEnabled provides isBlurEnabled
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = typography,
            content = content
        )
    }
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
}
