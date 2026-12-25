package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R

/**
 * Una fuente variable no cambia de peso por pedirlo en `Font`: hay que fijar también su eje `wght`, o todo sale
 * en 400.
 */
@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight): Font =
    Font(resId, weight, FontStyle.Normal, variationSettings = FontVariation.Settings(weight, FontStyle.Normal))

private val Quicksand = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { variableFont(R.font.quicksand_variable, it) }
)

/**
 * La letra de los títulos y las cifras grandes. [label] es su nombre propio y también lo que se guarda en Ajustes.
 * [weight] es el único peso que trae, o el que mejor le queda; [spacing], el aire que necesita entre letras.
 */
enum class TitleFont(val label: String, val family: FontFamily, val weight: FontWeight, val spacing: TextUnit = 0.sp) {
    Anton("Anton", FontFamily(Font(R.font.anton_regular)), FontWeight.Normal, 0.01.em),
    BebasNeue("Bebas Neue", FontFamily(Font(R.font.bebas_neue_regular)), FontWeight.Normal),
    Barlow("Barlow", FontFamily(Font(R.font.barlow_bold, FontWeight.Bold)), FontWeight.Bold),
    Quicksand("Quicksand", com.schwarckstudio.lionfitness.ui.theme.Quicksand, FontWeight.Bold);

    companion object {
        fun from(name: String?): TitleFont = entries.find { it.label == name } ?: Anton
    }
}

/** La letra de todo lo demás. */
enum class BodyFont(val label: String, val family: FontFamily) {
    /** La que traiga el teléfono o la que haya elegido la persona en sus ajustes: en un Samsung, la suya. */
    Phone("Phone", FontFamily.Default),
    Quicksand("Quicksand", com.schwarckstudio.lionfitness.ui.theme.Quicksand);

    companion object {
        /** «One UI Sans» venía con la app antes: quien la eligió sigue con la de su teléfono. */
        fun from(name: String?): BodyFont = if (name == "One UI Sans") Phone else entries.find { it.label == name } ?: Quicksand
    }
}

/** Su nombre propio o, si es la del teléfono, dicho en el idioma de la app. */
val BodyFont.shown: String
    @Composable get() = if (this == BodyFont.Phone) stringResource(R.string.font_phone) else label

/**
 * Escala de texto de las pantallas. Cada texto usa un rol; las pantallas no escriben tamaños sueltos. Cuánto mide cada
 * rol lo dice [TypeTokens].
 *
 * - [hero], [figure] y [section]: cifras y títulos grandes, en la letra de títulos.
 * - [title], [body], [secondary], [caption]: el cuerpo, de mayor a menor.
 * - [label]: en mayúsculas, rótulos de campos y cifras. Nada que haya que leer baja de ahí.
 * - [number]: cifras tabulares, para que no bailen al cambiar.
 */
object LionType {
    private val sizes: TypeTokens
        @Composable @ReadOnlyComposable get() = LocalDesignTokens.current.type

    /** Lo que queda de descanso, para leerlo desde el banco, y los kilos de un entreno. */
    val clock: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.clock.sp, sizes.clock.sp * 1.08f)
    /** La cifra de un entrenamiento terminado. */
    val celebration: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.celebration.sp, sizes.celebration.sp * 1.08f)
    val hero: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.hero.sp, sizes.hero.sp * 1.08f)
    val display: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.display.sp, sizes.display.sp * 1.18f)
    val headline: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.headline.sp, sizes.headline.sp * 1.19f)
    val figure: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.figure.sp, sizes.figure.sp * 1.19f)
    val tile: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.tile.sp, sizes.tile.sp * 1.2f)
    val section: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.section.sp, sizes.section.sp * 1.25f)
    val stat: TextStyle
        @Composable @ReadOnlyComposable get() = display(sizes.stat.sp, sizes.stat.sp * 1.24f)
    /** La pregunta de una hoja de confirmar. */
    val question: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.question.sp, 1.3f, FontWeight.Bold)
    val title: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.title.sp, 1.29f, FontWeight.SemiBold)
    val body: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.body.sp, 1.4f, FontWeight.Normal)
    /** El texto de un botón grande. */
    val button: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.button.sp, 1.38f, FontWeight.Medium)
    /** El de los demás controles: botones medianos y pequeños, chips y pestañas. */
    val control: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.control.sp, 1.43f, FontWeight.Medium)
    /** El de los chips y las etiquetas, con las letras un poco más separadas. */
    val chip: TextStyle
        @Composable @ReadOnlyComposable get() = control.copy(letterSpacing = 0.01.em)
    val tag: TextStyle
        @Composable @ReadOnlyComposable get() = caption.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.0125.em)
    val secondary: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.secondary.sp, 1.38f, FontWeight.Normal)
    val caption: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.caption.sp, 1.33f, FontWeight.Normal)
    val label: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.label.sp, 1.27f, FontWeight.SemiBold).copy(letterSpacing = 0.08.em)
    /** Bajo un ícono de la isla. */
    val nav: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.nav.sp, 1.2f, FontWeight.Medium)
    /** Solo para cifras dentro de un dibujo, como el peso de un disco. */
    val micro: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.micro.sp, 1.2f, FontWeight.Bold)
    val number: TextStyle
        @Composable @ReadOnlyComposable get() = text(sizes.body.sp, 1.4f, FontWeight.SemiBold)
            .copy(fontFeatureSettings = "tnum", letterSpacing = (-0.01).em)

    /** Una cifra o un título en la letra de títulos, con el tamaño dado. */
    @Composable
    @ReadOnlyComposable
    fun display(size: TextUnit, lineHeight: TextUnit = size * 1.12f): TextStyle {
        val font = LocalAppearance.current.titleFont
        return TextStyle(
            fontFamily = font.family,
            fontWeight = font.weight,
            fontSynthesis = FontSynthesis.None,
            fontSize = size,
            lineHeight = lineHeight,
            letterSpacing = font.spacing,
            // Un título de dos líneas las reparte: sin esto, «Press militar con» deja «barra» sola
            lineBreak = LineBreak.Heading
        )
    }

    @Composable
    @ReadOnlyComposable
    private fun text(size: TextUnit, lineHeight: Float, weight: FontWeight) = TextStyle(
        fontFamily = LocalAppearance.current.bodyFont.family,
        fontWeight = weight,
        fontSize = size,
        lineHeight = size * lineHeight
    )
}

/** Los estilos de Material con los roles de [LionType]: lo que dibuje Material lleva la misma letra. */
@Composable
@ReadOnlyComposable
internal fun materialTypography() = Typography(
    displayLarge = LionType.hero, displayMedium = LionType.hero, displaySmall = LionType.figure,
    headlineLarge = LionType.figure, headlineMedium = LionType.section, headlineSmall = LionType.section,
    titleLarge = LionType.question, titleMedium = LionType.title, titleSmall = LionType.control,
    bodyLarge = LionType.button.copy(fontWeight = FontWeight.Normal), bodyMedium = LionType.control.copy(fontWeight = FontWeight.Normal), bodySmall = LionType.caption,
    labelLarge = LionType.control, labelMedium = LionType.caption, labelSmall = LionType.caption
)
