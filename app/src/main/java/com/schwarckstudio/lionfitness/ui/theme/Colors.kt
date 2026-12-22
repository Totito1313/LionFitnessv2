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
    val RoutineToolbarHazeBackground: Color,

    // Superficies: la tarjeta es CardBackground; lo que va dentro de ella es una Cell.
    /** Velo del color del texto para una cifra, una fila o un campo dentro de una tarjeta. */
    val Cell: Color,
    /** Relleno neutro y opaco: pista de pestañas, botones secundarios, casillas. */
    val Neutral: Color,
    /** La opción elegida sobre una pista [Neutral]. */
    val Segment: Color,
    /** Fondo de hojas inferiores y diálogos. */
    val Sheet: Color,
    val Scrim: Color,
    val Hairline: Color,
    /** Tramo apagado de barras y anillos. */
    val Track: Color,

    // Texto con contraste AA sobre CardBackground (los Accent* son para rellenos e íconos)
    val TextTertiary: Color,
    val PositiveText: Color,
    val NegativeText: Color,
    val WarningText: Color,
    val InfoText: Color,
    val AccentText: Color,
    val PurpleText: Color,

    /** Dorado de los récords personales. */
    val Gold: Color,
    val GoldText: Color,

    // El color de los datos en las gráficas, y el segundo cuando se comparan dos partes
    val Chart: Color,
    val ChartSecond: Color,

    // Degradado de los héroes, uno por tipo de plan; el texto encima va en blanco
    val HeroStart: Color,
    val HeroEnd: Color,
    val WeeklyStart: Color,
    val WeeklyEnd: Color,
    val ProgramStart: Color,
    val ProgramEnd: Color,

    /** Verde de "hecho", con contraste para texto blanco encima (4,6:1). */
    val SuccessFill: Color,
    /** El descanso flota sobre todo lo demás: oscuro también en claro. */
    val Dock: Color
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
    RoutineToolbarHazeBackground = Color(0xFFFCFCFF),

    Cell = Color(0x0E000000),
    Neutral = Color(0xFFE6E6E9),
    Segment = Color(0xFFFFFFFF),
    Sheet = Color(0xFFFFFFFF),
    Scrim = Color(0x66000000),
    Hairline = Color(0x14000000),
    Track = Color(0xFFE4E4E7),

    TextTertiary = Color(0xFF71717A),
    PositiveText = Color(0xFF1E7F3C),
    NegativeText = Color(0xFFD70015),
    WarningText = Color(0xFF9A5B00),
    InfoText = Color(0xFF0B62C4),
    AccentText = Color(0xFF007687),
    PurpleText = Color(0xFF8A22A0),

    Gold = Color(0xFFF5B301),
    GoldText = Color(0xFF8A6100),
    Chart = Color(0xFF0B7FE0),
    ChartSecond = Color(0xFFE06A00),

    HeroStart = Color(0xFF0B7FE0),
    HeroEnd = Color(0xFF0A4BD6),
    WeeklyStart = Color(0xFF00808F),
    WeeklyEnd = Color(0xFF00505E),
    ProgramStart = Color(0xFF7A3FD0),
    ProgramEnd = Color(0xFF46209A),

    SuccessFill = Color(0xFF24833F),
    Dock = Color(0xFF0B0B0C)
)

val DarkLionColors = LionColors(
    Primary = Color(0xFFFFFFFF),
    OnPrimary = Color(0xFF000000),
    
    Background = Color(0xFF000000),
    Surface = Color(0xFF000000),
    SurfaceVariant = Color(0xFF1F1F22),
    
    NavBackground = Color(0xFF1E1E1E),
    NavBackgroundTransparent = Color(0x991E1E1E),
    ActiveItemBackground = Color(0x33FFFFFF),
    InactiveColor = Color(0xFFA0A0A0),
    
    TextPrimary = Color(0xFFFFFFFF),
    TextSecondary = Color(0xFFB0B0B0),
    TextOnDark = Color(0xFFFFFFFF),
    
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
    
    CardBackground = Color(0xFF141416),
    CardBorder = Color(0x00000000),
    
    Error = Color(0xFFEF5350),
    
    ShadowColor = Color(0x80000000),
    ShadowColorLight = Color(0x40000000),
    
    GlassBackground = Color(0x9E121212),
    GlassBackgroundDark = Color(0x80000000),
    
    fondoMenus = Color(0xFA181818),
    
    // Routine Toolbar (Dark) - Adapted
    RoutineToolbarGradientStart = Color(102, 161, 243, 80), // Lower alpha for dark mode to be less intense?
    RoutineToolbarGradientEnd = Color(34, 201, 166, 80),
    RoutineToolbarItemBackground = Color(60, 60, 60, 204), // Darker item background
    RoutineToolbarHazeBackground = Color(0xFF1E1E1E), // Dark haze background

    Cell = Color(0x12FFFFFF),
    Neutral = Color(0xFF26262A),
    Segment = Color(0xFF46464C),
    Sheet = Color(0xFF1C1C1E),
    Scrim = Color(0x99000000),
    Hairline = Color(0x14FFFFFF),
    Track = Color(0xFF2A2A2E),

    TextTertiary = Color(0xFF8E8E93),
    PositiveText = Color(0xFF4CD964),
    NegativeText = Color(0xFFFF6961),
    WarningText = Color(0xFFFFB340),
    InfoText = Color(0xFF64B5FF),
    AccentText = Color(0xFF4DD0E1),
    PurpleText = Color(0xFFD08BE0),

    Gold = Color(0xFFFFC83D),
    GoldText = Color(0xFFFFD36B),
    Chart = Color(0xFF3987E5),
    ChartSecond = Color(0xFFD97A1A),

    HeroStart = Color(0xFF0A6CC2),
    HeroEnd = Color(0xFF0A3CAF),
    WeeklyStart = Color(0xFF00808F),
    WeeklyEnd = Color(0xFF00505E),
    ProgramStart = Color(0xFF7A3FD0),
    ProgramEnd = Color(0xFF46209A),

    SuccessFill = Color(0xFF24833F),
    Dock = Color(0xFF242428)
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

