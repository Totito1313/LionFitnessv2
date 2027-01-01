package com.schwarckstudio.lionfitness.ui.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.DropMotion
import com.schwarckstudio.lionfitness.util.inLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** El color con el que se pinta lo que se elige y lo que se enciende. En oscuro va más claro para que se lea. */
enum class Accent(private val es: String, private val en: String, val light: Color, val dark: Color) {
    Cyan("Cian", "Cyan", Color(0xFF00B8D4), Color(0xFF00E5FF)),
    Blue("Azul", "Blue", Color(0xFF387AFF), Color(0xFF387AFF)),
    Purple("Púrpura", "Purple", Color(0xFF9C27B0), Color(0xFFBA68C8)),
    Green("Verde", "Green", Color(0xFF4CAF50), Color(0xFF66BB6A)),
    Orange("Naranja", "Orange", Color(0xFFFF9800), Color(0xFFFFCA28)),
    Red("Rojo", "Red", Color(0xFFF44336), Color(0xFFEF5350)),
    Pink("Rosa", "Pink", Color(0xFFEC407A), Color(0xFFF48FB1)),
    Yellow("Amarillo", "Yellow", Color(0xFFFFCB0C), Color(0xFFFFD54F));

    val label: String get() = inLanguage(es, en)
    fun color(dark: Boolean): Color = if (dark) this.dark else light

    companion object {
        fun from(name: String?): Accent = entries.find { it.name == name } ?: Cyan
    }
}

/** Hasta dónde llega el acento. */
enum class AccentReach(private val es: String, private val en: String, private val esNote: String, private val enNote: String) {
    /** Lo que se elige, los botones, los enlaces, la isla y los fondos; gráficas, calendario y degradados llevan sus colores. */
    Selection(
        "Solo donde hay que tocar", "Only where you tap",
        "Botones, enlaces, fondos y lo que está elegido", "Buttons, links, backdrops and what is chosen"
    ),

    /** También esos: [withAccentEverywhere]. */
    Everywhere(
        "En todo", "Everywhere",
        "Rutinas, widgets, gráficas, cuerpo y fondo, en tonos suyos. Récords, avisos y discos no cambian",
        "Routines, widgets, charts, the body and the backdrop, in its shades. Records, warnings and plates do not change"
    );

    val label: String get() = inLanguage(es, en)
    val note: String get() = inLanguage(esNote, enNote)

    companion object {
        fun from(name: String?): AccentReach = entries.find { it.name == name } ?: Selection
    }
}

/** El fondo de las pantallas: un resplandor arriba, teñido con el acento. */
enum class Backdrop(private val es: String, private val en: String, val fullScreen: Boolean = false) {
    Aura("Aura", "Aura"),
    Tide("Marea", "Tide"),
    Brushstroke("Pincelada", "Brushstroke"),
    Breeze("Brisa", "Breeze"),
    Clean("Limpio", "Clean"),

    // De arriba abajo, y responden al dedo y al desplazamiento
    Aurora("Aurora", "Aurora", fullScreen = true),
    Nebula("Nebulosa", "Nebula", fullScreen = true),
    Mesh("Malla", "Mesh", fullScreen = true),
    Relief("Relieve", "Relief", fullScreen = true),
    Ripples("Ondas", "Ripples", fullScreen = true);

    val label: String get() = inLanguage(es, en)

    companion object {
        fun from(name: String?): Backdrop = entries.find { it.name == name } ?: Tide
    }
}

/** Qué pasa en el borde de una zona que se desplaza, donde queda contenido sin ver. */
enum class EdgeStyle(private val es: String, private val en: String, private val esNote: String, private val enNote: String) {
    /** Sin un color conocido detrás ([LocalEdgeColor]) se ve como [Fade]: otro color dibujaría una banda. */
    Shadow("Sombra de color", "Colour shadow", "El color del fondo tapa el contenido en el borde", "The background colour covers the content at the edge"),
    Fade("Desvanecido", "Fade", "El contenido se vuelve transparente en el borde", "The content turns transparent at the edge"),
    Blur("Desenfoque progresivo", "Progressive blur", "El contenido se desenfoca al llegar al borde", "The content blurs as it reaches the edge");

    val label: String get() = inLanguage(es, en)
    val note: String get() = inLanguage(esNote, enNote)

    companion object {
        fun from(name: String?): EdgeStyle = entries.find { it.name == name } ?: Shadow
    }
}

/** Cómo llega una cifra grande a su sitio. */
enum class FigureDrop(private val es: String, private val en: String, private val esNote: String, private val enNote: String, val motion: DropMotion?) {
    Iron("Hierro", "Iron", "Caen a plomo y cada golpe sacude a las demás", "They drop dead weight and each hit shakes the rest", DropMotion.Iron),
    Tilted("Ladeada", "Tilted", "Llegan torcidas y se asientan al tocar", "They come in tilted and settle as they land", DropMotion.Tilted),
    None("Sin animación", "No animation", "El número está ahí desde el principio", "The number is there from the start", null);

    val label: String get() = inLanguage(es, en)
    val note: String get() = inLanguage(esNote, enNote)

    companion object {
        fun from(name: String?): FigureDrop = entries.find { it.name == name } ?: Iron
    }
}

/** Lo que se elige en Ajustes › Apariencia, además del tema. */
data class Appearance(
    val accent: Accent = Accent.Cyan,
    val backdrop: Backdrop = Backdrop.Tide,
    val backdropMoves: Boolean = true,
    /** Hojas, menús y controles dejan ver, desenfocado, lo que tienen detrás. Apagado, son lisos. */
    val frost: Boolean = true,
    val edges: EdgeStyle = EdgeStyle.Shadow,
    val titleFont: TitleFont = TitleFont.Anton,
    val bodyFont: BodyFont = BodyFont.Quicksand,
    /** Un color cualquiera en vez de uno de los ocho. */
    val ownAccent: Color? = null,
    val accentReach: AccentReach = AccentReach.Selection,
    /** El fondo acompaña al entrenamiento en curso. */
    val backdropTrains: Boolean = true,
    /** Nada rebota, entra ni ondea: lo mismo que quitar las animaciones del teléfono, solo en la app. */
    val lessMotion: Boolean = false,
    val figures: FigureDrop = FigureDrop.Iron,
    /** Ahorro de batería: todo el fondo en negro ([onBlack]). Manda sobre el tema, el fondo y el Frost sin cambiar lo elegido: al apagarlo, vuelve. */
    val saver: Boolean = false
) {
    /** Lo que de verdad se ve: ahorrando, sin resplandor, sin nada que se mueva detrás y sin desenfocar. */
    val inEffect: Appearance get() = if (!saver) this else copy(backdrop = Backdrop.Clean, backdropMoves = false, backdropTrains = false, frost = false)

    val accentLabel: String get() = if (ownAccent == null) accent.label else inLanguage("Propio", "Your own")

    /** El acento del modo. El propio se aclara o se oscurece lo justo: elegido a ojo en un tema, en el otro podría no verse. */
    fun accentColor(dark: Boolean): Color = ownAccent?.visibleAsAccent(dark) ?: accent.color(dark)
}

fun Color.visibleAsAccent(dark: Boolean): Color =
    if (dark) readableOn(DarkLionColors.CardBackground, 3f) else readableOn(LightLionColors.CardBackground, 1.5f)

/** Lo elegido, junto y en vivo. */
val SettingsRepository.appearance: Flow<Appearance>
    get() = combine(accent, backdrop, backdropMoves, frost) { accent, backdrop, moves, frost ->
        Appearance(Accent.from(accent), Backdrop.from(backdrop), moves, frost)
    }.combine(combine(edgeStyle, titleFont, bodyFont, ::Triple)) { look, (edges, title, body) ->
        look.copy(edges = EdgeStyle.from(edges), titleFont = TitleFont.from(title), bodyFont = BodyFont.from(body))
    }.combine(combine(ownAccent, accentReach, backdropTrains, ::Triple)) { look, (own, reach, trains) ->
        look.copy(ownAccent = own?.let(::parseHexColor), accentReach = AccentReach.from(reach), backdropTrains = trains)
    }.combine(combine(lessMotion, figureDrop, batterySaver, ::Triple)) { look, (less, figures, saver) -> look.copy(lessMotion = less, figures = FigureDrop.from(figures), saver = saver) }

val LocalAppearance = compositionLocalOf { Appearance() }

/** El color de lo que hay detrás de una zona que se desplaza: la hoja, el menú o la pantalla ponen el suyo si es liso. */
val LocalEdgeColor = compositionLocalOf { Color.Unspecified }

/** Falso si en el teléfono se quitaron las animaciones: nada rebota, entra ni gira. */
val LocalMotionEnabled = compositionLocalOf { true }

@Composable
internal fun systemAllowsMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f }
}
