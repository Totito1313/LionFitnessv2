package com.schwarckstudio.lionfitness.ui.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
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

/** El fondo de las pantallas: un resplandor arriba, teñido con el acento. */
enum class Backdrop(private val es: String, private val en: String) {
    Aura("Aura", "Aura"),
    Tide("Marea", "Tide"),
    Brushstroke("Pincelada", "Brushstroke"),
    Breeze("Brisa", "Breeze"),
    Clean("Limpio", "Clean");

    val label: String get() = inLanguage(es, en)

    companion object {
        fun from(name: String?): Backdrop = entries.find { it.name == name } ?: Aura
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

/** Lo que se elige en Ajustes › Apariencia, además del tema. */
data class Appearance(
    val accent: Accent = Accent.Cyan,
    val backdrop: Backdrop = Backdrop.Aura,
    val backdropMoves: Boolean = true,
    /** Hojas, menús y controles dejan ver, desenfocado, lo que tienen detrás. Apagado, son lisos. */
    val frost: Boolean = true,
    val edges: EdgeStyle = EdgeStyle.Shadow,
    val titleFont: TitleFont = TitleFont.Anton,
    val bodyFont: BodyFont = BodyFont.Quicksand
)

/** Lo elegido, junto y en vivo. */
val SettingsRepository.appearance: Flow<Appearance>
    get() = combine(accent, backdrop, backdropMoves, frost) { accent, backdrop, moves, frost ->
        Appearance(Accent.from(accent), Backdrop.from(backdrop), moves, frost)
    }.combine(combine(edgeStyle, titleFont, bodyFont, ::Triple)) { look, (edges, title, body) ->
        look.copy(edges = EdgeStyle.from(edges), titleFont = TitleFont.from(title), bodyFont = BodyFont.from(body))
    }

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
