package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R

/**
 * LionFitness Design System - Typography
 * Based on One UI Sans APP VF with Roboto fallback
 */

// Primary font family - using system sans-serif as fallback
// In production, add One UI Sans font files to res/font/
val OneUiSansFontFamily = FontFamily(
    Font(R.font.variable_one_ui_sans, FontWeight.Normal),
    Font(R.font.variable_one_ui_sans, FontWeight.Medium),
    Font(R.font.variable_one_ui_sans, FontWeight.Bold)
)

// Primary font family - using system sans-serif as fallback
// In production, add One UI Sans font files to res/font/
val LionFontFamily = OneUiSansFontFamily

val AntonFontFamily = FontFamily(
    Font(R.font.anton_regular, FontWeight.Normal)
)

val BebasNeueFontFamily = FontFamily(
    Font(R.font.bebas_neue_regular, FontWeight.Normal)
)

val BarlowFontFamily = FontFamily(
    Font(R.font.barlow_bold, FontWeight.Bold)
)

// Alternative: Custom font family (when fonts are available)
// val LionFontFamily = FontFamily(
//     Font(R.font.oneui_sans_regular, FontWeight.Normal),
//     Font(R.font.oneui_sans_medium, FontWeight.Medium),
//     Font(R.font.oneui_sans_bold, FontWeight.Bold)
// )

fun getLionTypography(titleFontFamily: FontFamily = AntonFontFamily): Typography {
    return Typography(
        // Display styles - Large titles and headers
        displayLarge = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 34.sp,
            lineHeight = 40.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        displayMedium = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        displaySmall = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        
        // Headline styles - Section headers
        headlineLarge = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 0.5.sp else 0.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 20.sp, // Matches Figma Subtitle
            lineHeight = 24.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 0.5.sp else 0.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            lineHeight = 22.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 0.5.sp else 0.sp
        ),
        
        // Title styles - Component titles
        // NOTE: Titles use One UI Sans regardless of the "Title Font" setting (per user request)
        titleLarge = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp
        ),
        titleSmall = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp
        ),
        
        // Body styles - Main content
        bodyLarge = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp
        ),
        bodySmall = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp
        ),
        
        // Label styles - Navigation, chips, buttons
        labelLarge = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp
        ),
        labelMedium = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp
        ),
        labelSmall = TextStyle(
            fontFamily = LionFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp, // Navbar labels
            lineHeight = 14.sp,
            letterSpacing = 0.sp
        )
    )
}

// Ensure legacy access still works for static previews/defaults
val LionTypography = getLionTypography(AntonFontFamily)

// Custom text styles for specific use cases
object LionTextStyles {
    val NavLabel = TextStyle(
        fontFamily = LionFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp
    )
    
    // Updated to reference Typography instead of hardcoded family if possible, or we make this a function too.
    // Ideally we shouldn't have static styles dependent on dynamic fonts. 
    // For now we will replicate the logic but we need access to the current font.
    // Best practice: Use MaterialTheme.typography.headlineMedium instead of accessing this directly.
    val TopBarTitle = TextStyle(
        fontFamily = AntonFontFamily, // Default fallback
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    
    val CardTitle = TextStyle(
        fontFamily = LionFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    )
    
    val ChipText = TextStyle(
        fontFamily = LionFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp
    )
    
    val StatValue = TextStyle(
        fontFamily = AntonFontFamily, // Default fallback
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = 1.sp
    )
    
    // Helper to get dynamic styles
    fun getTopBarTitle(fontFamily: FontFamily) = TopBarTitle.copy(
        fontFamily = fontFamily,
        letterSpacing = if (fontFamily == AntonFontFamily) 0.5.sp else 0.sp
    )
    
    fun getStatValue(fontFamily: FontFamily) = StatValue.copy(
        fontFamily = fontFamily,
        letterSpacing = if (fontFamily == AntonFontFamily) 1.sp else 0.sp
    )
}
