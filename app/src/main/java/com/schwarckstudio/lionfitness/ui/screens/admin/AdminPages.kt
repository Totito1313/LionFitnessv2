package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.compose.ui.graphics.vector.ImageVector
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.changed
import com.schwarckstudio.lionfitness.util.inLanguage

internal enum class AdminSection(private val es: String, private val en: String) {
    Look("Aspecto", "Look"),
    Bars("Barras, isla y gestos", "Bars, island and gestures"),
    Coach("Entrenador", "Coach"),
    Testing("Pruebas y referencia", "Testing and reference"),
    System("Sistema", "System");

    val title: String get() = inLanguage(es, en)
}

/** Las páginas de Administración. Cada valor se ajusta en una sola; lo que elige cualquiera (tema, acento, fondo) sigue en Ajustes. */
internal enum class AdminPage(
    val section: AdminSection,
    private val icons: () -> ImageVector,
    private val es: String,
    private val en: String,
    private val summaryEs: String,
    private val summaryEn: String,
    val groups: List<KnobGroup> = emptyList()
) {
    Colors(
        AdminSection.Look, { UiIcons.Palette }, "Colores", "Colours",
        "Cada color de la app, en claro y en oscuro", "Every colour in the app, in light and dark"
    ),
    Type(
        AdminSection.Look, { UiIcons.Edit }, "Tipografía", "Typography",
        "La letra de los títulos, la del texto y sus tamaños", "Title and text fonts and their sizes",
        listOf(KnobGroups.titleSizes, KnobGroups.textSizes)
    ),
    Cards(
        AdminSection.Look, { UiIcons.Layers }, "Tarjetas y celdas", "Cards and cells",
        "Esquinas, borde, sombra, aire y opacidad", "Corners, border, shadow, spacing and opacity",
        listOf(KnobGroups.card, KnobGroups.cell, KnobGroups.poster, KnobGroups.blocks)
    ),
    Space(
        AdminSection.Look, { UiIcons.Ruler }, "Espacio y tamaños", "Spacing and sizes",
        "El aire de toda la app, los íconos, las miniaturas y las filas", "Air across the app, icons, thumbnails and rows",
        listOf(KnobGroups.space, KnobGroups.icons, KnobGroups.sizes)
    ),
    Controls(
        AdminSection.Look, { UiIcons.Target }, "Botones y campos", "Buttons and fields",
        "Tamaños y esquinas de lo que se toca", "Sizes and corners of what you touch",
        listOf(KnobGroups.button, KnobGroups.actions, KnobGroups.toggle, KnobGroups.check, KnobGroups.field, KnobGroups.picker)
    ),
    Sheets(
        AdminSection.Look, { UiIcons.Note }, "Hojas y menús", "Sheets and menus",
        "Las que suben desde abajo y los desplegables", "The ones from below and the dropdowns",
        listOf(KnobGroups.sheet, KnobGroups.menu)
    ),
    Notices(
        AdminSection.Look, { UiIcons.Bell }, "Avisos y esperas", "Notices and waiting",
        "Los que flotan, los fijos, las insignias y lo que carga", "Floating and fixed ones, badges and what is loading",
        listOf(KnobGroups.toast, KnobGroups.waiting)
    ),
    Data(
        AdminSection.Look, { UiIcons.Calendar }, "Fechas y datos", "Dates and data",
        "Calendario, rueda de horas, dona y cronología", "Calendar, time wheel, donut and timeline",
        listOf(KnobGroups.dates, KnobGroups.lists)
    ),
    Backdrop(
        AdminSection.Look, { UiIcons.Image }, "Fondo de pantalla", "Backdrop",
        "Cuál, con cuánta fuerza, a qué ritmo y cuánto responde", "Which one, how strong, how fast and how it responds",
        listOf(KnobGroups.backdrop)
    ),
    Frost(
        AdminSection.Look, { UiIcons.Sparkle }, "Frost", "Frost",
        "Lo translúcido: cuánto tapa y cuánto desenfoca", "The translucent look: how much it covers and blurs",
        listOf(KnobGroups.frost, KnobGroups.veil)
    ),
    Bars(
        AdminSection.Bars, { UiIcons.Level }, "Barras y encabezados", "Bars and headers",
        "La de arriba, el encabezado que se encoge y el fondo de abajo", "The top one, the shrinking header and the bottom background",
        listOf(
            KnobGroups.barMaterial, KnobGroups.covered, KnobGroups.topBar, KnobGroups.barButtons, KnobGroups.header, KnobGroups.leaving, KnobGroups.swap,
            KnobGroups.bottomMaterial, KnobGroups.bottomFade
        )
    ),
    Edges(
        AdminSection.Bars, { UiIcons.Filter }, "Borde al desplazar", "Scroll edge",
        "Cómo entra y sale lo que se desplaza", "How scrolling content comes and goes",
        listOf(KnobGroups.edges)
    ),
    Island(
        AdminSection.Bars, { UiIcons.More }, "Isla de navegación", "Navigation island",
        "Tipo de barra, tamaño, material y movimiento", "Kind of bar, size, material and motion",
        listOf(KnobGroups.islandKind, KnobGroups.islandSize, KnobGroups.islandMaterial, KnobGroups.islandMotion, KnobGroups.islandRow)
    ),
    Motion(
        AdminSection.Bars, { UiIcons.Repeat }, "Movimiento", "Motion",
        "Rebotes, entradas, tiempos y cifras que giran", "Bounces, entrances, timing and rolling figures",
        listOf(KnobGroups.press, KnobGroups.timing, KnobGroups.entering, KnobGroups.opening)
    ),
    Confirm(
        AdminSection.Bars, { UiIcons.Check }, "Deslizar y mantener pulsado", "Slide and hold",
        "El riel que termina un entrenamiento y el botón que lo descarta", "The rail that finishes a workout and the button that discards it",
        listOf(KnobGroups.slide, KnobGroups.hold, KnobGroups.swipe)
    ),
    Coach(
        AdminSection.Coach, { UiIcons.Sparkle }, "Recomendaciones", "Recommendations",
        "Apagarlas, cambiar sus criterios y ver cómo deciden", "Turn them off, change their criteria and see how they decide"
    ),
    Lab(
        AdminSection.Testing, { UiIcons.Flame }, "Laboratorio", "Lab",
        "Vibraciones, cifras y confeti, para probarlos", "Haptics, figures and confetti, to try them",
        listOf(KnobGroups.confetti)
    ),
    Catalog(
        AdminSection.Testing, { UiIcons.Search }, "Catálogo", "Catalogue",
        "Todos los componentes y los íconos", "Every component and icon"
    ),
    Setup(
        AdminSection.System, { UiIcons.Copy }, "Configuración actual", "Current setup",
        "Todos los valores, para copiarlos, pegarlos o restablecerlos", "Every value, to copy, paste or reset"
    );

    val title: String get() = inLanguage(es, en)
    val summary: String get() = inLanguage(summaryEs, summaryEn)
    val icon: ImageVector get() = icons()

    /** Cuántos valores de la página no son los de fábrica. */
    fun changes(tokens: DesignTokens, look: Appearance): Int {
        val factory = Appearance()
        val chosen = when (this) {
            Colors -> tokens.colors.changed(false).size + tokens.colors.changed(true).size
            Type -> listOf(look.titleFont != factory.titleFont, look.bodyFont != factory.bodyFont).count { it }
            Backdrop -> listOf(look.backdrop != factory.backdrop, look.backdropMoves != factory.backdropMoves, look.backdropTrains != factory.backdropTrains).count { it }
            Frost -> if (look.frost != factory.frost) 1 else 0
            Edges -> if (look.edges != factory.edges) 1 else 0
            Setup -> return entries.filter { it != Setup }.sumOf { it.changes(tokens, look) } + settingsChanges(look)
            else -> 0
        }
        return chosen + groups.sumOf { group -> group.knobs.count { it.changed(tokens) } }
    }

    companion object {
        fun from(name: String?): AdminPage? = entries.firstOrNull { it.name == name }
    }
}

/** Lo que se eligió en Ajustes › Apariencia y no está en ninguna página. */
internal fun settingsChanges(look: Appearance): Int = with(Appearance()) {
    listOf(look.accent != accent || look.ownAccent != ownAccent, look.accentReach != accentReach).count { it }
}

/** «3 cambiados», o nada si todo está como de fábrica. */
internal fun changesText(count: Int): String? = when (count) {
    0 -> null
    1 -> inLanguage("1 cambiado", "1 changed")
    else -> inLanguage("$count cambiados", "$count changed")
}
