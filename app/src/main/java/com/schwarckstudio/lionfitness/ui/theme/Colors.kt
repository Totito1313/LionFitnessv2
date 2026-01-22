package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * LionFitness Design System - Colors
 * Refactored for Light/Dark mode support
 */
data class LionColors(
    // Primary Colors
    val Primary: Color,
    val OnPrimary: Color,
    
    // Background Colors
    val Background: Color,
    val Surface: Color,
    val SurfaceVariant: Color,
    
    // Navigation Colors
    val NavBackground: Color,
    val NavBackgroundTransparent: Color,
    val ActiveItemBackground: Color,
    val InactiveColor: Color,
    
    // Text Colors
    val TextPrimary: Color,
    val TextSecondary: Color,
    val TextOnDark: Color,
    
    // Accent Colors
    val AccentGreen: Color,
    val AccentBlue: Color,
    val AccentOrange: Color,
    val AccentRed: Color,
    val AccentPurple: Color,
    val AccentUser: Color,
    
    // Heat Map Colors
    val HeatLevel0: Color,
    val HeatLevel1: Color,
    val HeatLevel2: Color,
    val HeatLevel3: Color,
    val HeatLevel4: Color,
    
    // Card Colors
    val CardBackground: Color,
    val CardBorder: Color,
    
    // Error Color
    val Error: Color,
    
    // Shadow Colors
    val ShadowColor: Color,
    val ShadowColorLight: Color,
    
    // Glassmorphism
    val GlassBackground: Color,
    val GlassBackgroundDark: Color,
    
    // Unified Menu Background
    val fondoMenus: Color,
    
    // Routine Floating Toolbar
    val RoutineToolbarGradientStart: Color,
    val RoutineToolbarGradientEnd: Color,
    val RoutineToolbarItemBackground: Color,
    val RoutineToolbarHazeBackground: Color
)

val LightLionColors = LionColors(
    Primary = Color(0xFF000000),
    OnPrimary = Color(0xFFFFFFFF),
    
    Background = Color(0xFFF1F1F3),
    Surface = Color(0xFFF1F1F3),
    SurfaceVariant = Color(0xFFFCFCFF),
    
    NavBackground = Color(0xFFFFFFFF),
    NavBackgroundTransparent = Color(0x99FFFFFF),
    ActiveItemBackground = Color(0x33000000),
    InactiveColor = Color(0xFF676767),
    
    TextPrimary = Color(0xFF000000),
    TextSecondary = Color(0xFF676767),
    TextOnDark = Color(0xFFFFFFFF),
    
    AccentGreen = Color(0xFF4CAF50),
    AccentBlue = Color(0xFF2196F3),
    AccentOrange = Color(0xFFFF9800),
    AccentRed = Color(0xFFF44336),
    AccentPurple = Color(0xFF9C27B0),
    AccentUser = Color(0xFF00BCD4),
    
    HeatLevel0 = Color(0xFFEBEDF0),
    HeatLevel1 = Color(0xFF9BE9A8),
    HeatLevel2 = Color(0xFF40C463),
    HeatLevel3 = Color(0xFF30A14E),
    HeatLevel4 = Color(0xFF216E39),
    
    CardBackground = Color(0xFFFFFFFF),
    CardBorder = Color(0xFFE0E0E0),
    
    Error = Color(0xFFE53935),
    
    ShadowColor = Color(0x40000000),
    ShadowColorLight = Color(0x1A000000),
    
    GlassBackground = Color(0x99E3E3E5),
    GlassBackgroundDark = Color(0x80FFFFFF),
    
    fondoMenus = Color(0x99FFFFFF), // Same as GlassBackground for now
    
    // Routine Toolbar (Light)
    RoutineToolbarGradientStart = Color(102, 161, 243, 204),
    RoutineToolbarGradientEnd = Color(34, 201, 166, 204),
    RoutineToolbarItemBackground = Color(234, 234, 234, 204),
    RoutineToolbarHazeBackground = Color(0xFFFCFCFF)
)

val DarkLionColors = LionColors(
    Primary = Color(0xFFFFFFFF),
    OnPrimary = Color(0xFF000000),
    
    Background = Color(0xFF000000),
    Surface = Color(0xFF000000),
    SurfaceVariant = Color(0xFF282828), // Slightly lighter surface
    
    NavBackground = Color(0xFF1E1E1E),
    NavBackgroundTransparent = Color(0x991E1E1E),
    ActiveItemBackground = Color(0x33FFFFFF),
    InactiveColor = Color(0xFFA0A0A0),
    
    TextPrimary = Color(0xFFFFFFFF),
    TextSecondary = Color(0xFFB0B0B0),
    TextOnDark = Color(0xFF000000), // Inverted logic, but maybe keeps White if used on dark backgrounds? Let's check usage. 
                                    // Usually TextOnDark implies it's on a dark background. In Dark Mode, most backgrounds are dark. 
                                    // So TextPrimary is White. TextOnDark might be used for specific contrast components. 
                                    // Sticking to White for TextOnDark for now as it describes the color, not the background.
    
    AccentGreen = Color(0xFF66BB6A), // Lighter for dark mode
    AccentBlue = Color(0xFF42A5F5),
    AccentOrange = Color(0xFFFFCA28),
    AccentRed = Color(0xFFEF5350),
    AccentPurple = Color(0xFFBA68C8),
    AccentUser = Color(0xFF00BCD4),
    
    HeatLevel0 = Color(0xFF2D2D2D), // Dark empty cell
    HeatLevel1 = Color(0xFF0E4429), // Dark green shades
    HeatLevel2 = Color(0xFF006D32),
    HeatLevel3 = Color(0xFF26A641),
    HeatLevel4 = Color(0xFF39D353),
    
    CardBackground = Color(0xFF0C0C0C),
    CardBorder = Color(0x00000000),
    
    Error = Color(0xFFEF5350),
    
    ShadowColor = Color(0x80BEBEBE), // Darker shadow for dark mode visibility
    ShadowColorLight = Color(0x40000000),
    
    GlassBackground = Color(0x9E121212),
    GlassBackgroundDark = Color(0x80000000),
    
    fondoMenus = Color(0xFA181818),
    
    // Routine Toolbar (Dark) - Adapted
    RoutineToolbarGradientStart = Color(102, 161, 243, 80), // Lower alpha for dark mode to be less intense?
    RoutineToolbarGradientEnd = Color(34, 201, 166, 80),
    RoutineToolbarItemBackground = Color(60, 60, 60, 204), // Darker item background
    RoutineToolbarHazeBackground = Color(0xFF1E1E1E) // Dark haze background
)

// Extension for alpha modification
fun Color.withAlpha(alpha: Float): Color = this.copy(alpha = alpha)

/**
 * LionFitness Design System - Effects (Blur & Alpha)
 * Centralized control for glassmorphism and transparency
 */
data class LionEffects(
    val blurNone: Dp,
    val blurLow: Dp,
    val blurMedium: Dp,
    val blurHigh: Dp,
    
    val alphaLow: Float,
    val alphaMedium: Float,
    val alphaHigh: Float
)

val LightLionEffects = LionEffects(
    blurNone = 0.dp,
    blurLow = 14.dp,
    blurMedium = 30.dp,
    blurHigh = 50.dp,
    
    alphaLow = 0.15f,
    alphaMedium = 0.60f,
    alphaHigh = 0.85f
)

// In case we want different effects for Dark mode (usually physical effects are constant, but good for future proofing)
val DarkLionEffects = LightLionEffects

