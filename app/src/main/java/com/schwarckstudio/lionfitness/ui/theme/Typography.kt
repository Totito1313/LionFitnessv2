package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.Font as GoogleFontImpl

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



val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val QuicksandFontFamily = FontFamily(
    Font(
        resId = R.font.quicksand_variable,
        weight = FontWeight.Normal,
    ),
    Font(
        resId = R.font.quicksand_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500)
        )
    ),
    Font(
        resId = R.font.quicksand_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700)
        )
    )
)

// Alias for title usage if we want consistent naming or specific title tweaks
val QuicksandTitleFontFamily = QuicksandFontFamily

// Main function to get Typography with dynamic fonts
fun getLionTypography(
    titleFontFamily: FontFamily,
    bodyFontFamily: FontFamily
): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 57.sp,
            lineHeight = 64.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        displayMedium = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 45.sp,
            lineHeight = 52.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        displaySmall = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal, // Aton is naturally bold
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = titleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFontFamily, // Use Body Font (One UI Sans / Google Sans)
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.15.sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.25.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp
        )
    )
}

// Ensure legacy access still works for static previews/defaults
val LionTypography = getLionTypography(AntonFontFamily, OneUiSansFontFamily)

// Custom text styles for specific use cases
object LionTextStyles {
    val TopBarTitle = TextStyle(
        fontFamily = AntonFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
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
    
    val NavLabel = TextStyle(
        fontFamily = LionFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.sp
    )
    
    fun getStatValue(fontFamily: FontFamily) = StatValue.copy(
        fontFamily = fontFamily,
        letterSpacing = if (fontFamily == AntonFontFamily) 1.sp else 0.sp
    )
}
