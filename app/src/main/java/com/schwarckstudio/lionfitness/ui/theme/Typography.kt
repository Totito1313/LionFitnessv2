package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R

/**
 * LionFitness Design System - Typography
 * Based on One UI Sans APP VF with Roboto fallback
 */

/**
 * Un peso de una fuente variable, con el eje `wght` fijado. Sin `variationSettings`,
 * `Font(resId, weight)` carga la instancia por defecto (400) para todos los pesos y ningún
 * título ni cifra salía en negrita.
 */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight): Font =
    Font(resId, weight, FontStyle.Normal, variationSettings = FontVariation.Settings(weight, FontStyle.Normal))

val OneUiSansFontFamily = FontFamily(
    variableFont(R.font.variable_one_ui_sans, FontWeight.Normal),
    variableFont(R.font.variable_one_ui_sans, FontWeight.Medium),
    variableFont(R.font.variable_one_ui_sans, FontWeight.SemiBold),
    variableFont(R.font.variable_one_ui_sans, FontWeight.Bold),
    variableFont(R.font.variable_one_ui_sans, FontWeight.ExtraBold)
)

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

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val QuicksandFontFamily = FontFamily(
    variableFont(R.font.quicksand_variable, FontWeight.Normal),
    variableFont(R.font.quicksand_variable, FontWeight.Medium),
    variableFont(R.font.quicksand_variable, FontWeight.SemiBold),
    variableFont(R.font.quicksand_variable, FontWeight.Bold)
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
            fontSynthesis = FontSynthesis.None,
            fontWeight = FontWeight.Normal,
            fontSize = 57.sp,
            lineHeight = 64.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        displayMedium = TextStyle(
            fontFamily = titleFontFamily,
            fontSynthesis = FontSynthesis.None,
            fontWeight = FontWeight.Normal,
            fontSize = 45.sp,
            lineHeight = 52.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        displaySmall = TextStyle(
            fontFamily = titleFontFamily,
            fontSynthesis = FontSynthesis.None,
            fontWeight = FontWeight.Normal,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = titleFontFamily,
            fontSynthesis = FontSynthesis.None,
            fontWeight = FontWeight.Normal, // Aton is naturally bold
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = titleFontFamily,
            fontSynthesis = FontSynthesis.None,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = if (titleFontFamily == AntonFontFamily) 1.sp else 0.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = titleFontFamily,
            fontSynthesis = FontSynthesis.None,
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
        fontSynthesis = FontSynthesis.None,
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

/**
 * Escala de texto de las pantallas. Cada texto usa un rol; las pantallas no escriben tamaños sueltos.
 *
 * - [hero] y [figure]: cifras y títulos grandes, en la letra de títulos (Anton o la que elija el usuario).
 * - [title] 17, [body] 15, [secondary] 13, [caption] 12: el cuerpo.
 * - [label] 11 en mayúsculas: rótulos de campos y cifras. Nada baja de 11 sp.
 * - [number]: cifras tabulares, para que no bailen al cambiar.
 */
object LionType {
    val hero: TextStyle
        @Composable @ReadOnlyComposable get() = display(48.sp, 52.sp)
    val figure: TextStyle
        @Composable @ReadOnlyComposable get() = display(32.sp, 38.sp)
    val section: TextStyle
        @Composable @ReadOnlyComposable get() = display(24.sp, 30.sp)
    /** La pregunta de una hoja de confirmar. */
    val question: TextStyle
        @Composable @ReadOnlyComposable get() = text(20.sp, 26.sp, FontWeight.Bold)
    val title: TextStyle
        @Composable @ReadOnlyComposable get() = text(17.sp, 22.sp, FontWeight.SemiBold)
    val body: TextStyle
        @Composable @ReadOnlyComposable get() = text(15.sp, 21.sp, FontWeight.Normal)
    /** El texto de un botón grande. */
    val button: TextStyle
        @Composable @ReadOnlyComposable get() = text(16.sp, 22.sp, FontWeight.Medium)
    /** El de los demás controles: botones medianos y pequeños, chips y pestañas. */
    val control: TextStyle
        @Composable @ReadOnlyComposable get() = text(14.sp, 20.sp, FontWeight.Medium)
    val secondary: TextStyle
        @Composable @ReadOnlyComposable get() = text(13.sp, 18.sp, FontWeight.Normal)
    val caption: TextStyle
        @Composable @ReadOnlyComposable get() = text(12.sp, 16.sp, FontWeight.Normal)
    /** Solo para cifras dentro de un dibujo, como el peso de un disco. */
    val micro: TextStyle
        @Composable @ReadOnlyComposable get() = text(10.sp, 12.sp, FontWeight.Bold)
    val label: TextStyle
        @Composable @ReadOnlyComposable get() = text(11.sp, 14.sp, FontWeight.SemiBold).copy(letterSpacing = 0.08.em)
    val number: TextStyle
        @Composable @ReadOnlyComposable get() = text(15.sp, 21.sp, FontWeight.SemiBold)
            .copy(fontFeatureSettings = "tnum", letterSpacing = (-0.01).em)

    /** Una cifra o un título en la letra de títulos, con el tamaño dado. */
    @Composable
    @ReadOnlyComposable
    fun display(size: TextUnit, lineHeight: TextUnit = size * 1.12f): TextStyle {
        val family = LocalTitleFontFamily.current
        return TextStyle(
            fontFamily = family,
            fontWeight = if (family == AntonFontFamily || family == BebasNeueFontFamily) FontWeight.Normal else FontWeight.Bold,
            fontSynthesis = FontSynthesis.None,
            fontSize = size,
            lineHeight = lineHeight,
            letterSpacing = if (family == AntonFontFamily) 0.01.em else 0.sp
        )
    }

    @Composable
    @ReadOnlyComposable
    private fun text(size: TextUnit, lineHeight: TextUnit, weight: FontWeight) = TextStyle(
        fontFamily = LocalBodyFontFamily.current,
        fontWeight = weight,
        fontSize = size,
        lineHeight = lineHeight
    )
}
