package com.schwarckstudio.lionfitness.ui.screens.admin

import com.schwarckstudio.lionfitness.data.repository.SettingsSnapshot
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.ui.theme.Accent
import com.schwarckstudio.lionfitness.ui.theme.AccentReach
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.BodyFont
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.FigureDrop
import com.schwarckstudio.lionfitness.ui.theme.TitleFont
import com.schwarckstudio.lionfitness.ui.theme.changed
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.util.inLanguage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Cómo está puesta la app en una pieza: lo de Administración y todos los ajustes. No lleva datos de la persona. */
@Serializable
internal data class AdminSetup(
    val design: DesignTokens = DesignTokens(),
    val accent: String = Accent.Cyan.name,
    val backdrop: String = Appearance().backdrop.name,
    val backdropMoves: Boolean = true,
    val frost: Boolean = true,
    val edges: String = Appearance().edges.name,
    val figures: String = Appearance().figures.name,
    val titleFont: String = TitleFont.Anton.label,
    val bodyFont: String = BodyFont.Quicksand.label,
    val island: String = IslandLayout.write(IslandLayout.default),
    val ownAccent: String? = null,
    val accentReach: String = Appearance().accentReach.name,
    val backdropTrains: Boolean = true,
    val coach: CoachRules = CoachRules(),
    /** Todos los ajustes por su nombre, también los de arriba. Falta en lo que se copió antes de que viajaran. */
    val settings: SettingsSnapshot? = null
) {
    val appearance: Appearance
        get() = Appearance(
            Accent.from(accent), Backdrop.from(backdrop), backdropMoves, frost, EdgeStyle.from(edges), TitleFont.from(titleFont), BodyFont.from(bodyFont),
            ownAccent?.let(::parseHexColor), AccentReach.from(accentReach), backdropTrains, figures = FigureDrop.from(figures)
        )

    companion object {
        fun of(design: DesignTokens, look: Appearance, island: List<Destination>, coach: CoachRules = CoachRules(), settings: SettingsSnapshot? = null) = AdminSetup(
            design, look.accent.name, look.backdrop.name, look.backdropMoves, look.frost, look.edges.name, look.figures.name, look.titleFont.label, look.bodyFont.label,
            IslandLayout.write(island), look.ownAccent?.toHex(), look.accentReach.name, look.backdropTrains, coach, settings
        )
    }
}

private val SetupJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

private const val DATA = "DATOS "

private class Line(val name: String, val value: String, val factory: String) {
    val changed get() = value != factory
}

private fun yesNo(on: Boolean) = if (on) inLanguage("sí", "yes") else inLanguage("no", "no")

private fun lookLines(look: Appearance): List<Line> {
    fun values(from: Appearance) = listOf(
        inLanguage("Acento", "Accent") to (from.ownAccent?.let { "#${it.toHex()}" } ?: from.accent.label),
        inLanguage("Alcance del acento", "Accent reach") to from.accentReach.label,
        inLanguage("Fondo", "Backdrop") to from.backdrop.label,
        inLanguage("Fondo en movimiento", "Moving backdrop") to yesNo(from.backdropMoves),
        inLanguage("El fondo acompaña el entreno", "Backdrop follows the workout") to yesNo(from.backdropTrains),
        "Frost" to yesNo(from.frost),
        inLanguage("Borde al desplazar", "Scroll edge") to from.edges.label,
        inLanguage("Cómo caen las cifras", "How figures drop") to from.figures.label,
        inLanguage("Letra de los títulos", "Title font") to from.titleFont.label,
        inLanguage("Letra del texto", "Text font") to from.bodyFont.label
    )
    return values(look).zip(values(Appearance())) { (name, value), (_, factory) -> Line(name, value, factory) }
}

private fun coachLines(rules: CoachRules): List<Line> {
    fun switches(from: CoachRules) = listOf(
        inLanguage("Recomendaciones", "Recommendations") to from.enabled, inLanguage("Rutinas recomendadas", "Recommended routines") to from.routines, inLanguage("Qué peso probar", "Which weight to try") to from.loads,
        inLanguage("Descanso, parones y molestias", "Rest, breaks and pain") to from.rests, inLanguage("Consejos", "Tips") to from.tips
    )
    return switches(rules).zip(switches(CoachRules())) { (name, on), (_, factory) -> Line(name, yesNo(on), yesNo(factory)) } +
        Line(inLanguage("Consejos apagados", "Tips turned off"), rules.tip.off.joinToString(", ") { it.name }.ifEmpty { "—" }, "—") +
        CoachKnobGroups.flatMap { it.knobs }.map { Line(it.label, it.text(rules), it.text(CoachRules())) }
}

private fun colorLines(tokens: DesignTokens): List<Line> = listOf(false, true).flatMap { dark ->
    val theme = if (dark) inLanguage("oscuro", "dark") else inLanguage("claro", "light")
    tokens.colors.changed(dark).map { (token, hex) -> Line("${token.label} ($theme)", hex, inLanguage("de fábrica", "factory")) }
}

private fun islandLine(island: List<Destination>): Line {
    fun text(items: List<Destination>) = items.joinToString(", ") { AdminTexts.destination(it) }
    return Line(AdminTexts.islandContents, text(island), text(IslandLayout.default))
}

/** Los ajustes que no salen ya en otra parte del texto, por su nombre en la app. Lo que no esté aquí sale con el suyo del código: que se vea que falta. */
private val SettingNames: Map<String, Pair<String, String>> = mapOf(
    "theme_mode" to ("Tema" to "Theme"), "less_motion" to ("Menos movimiento" to "Less motion"), "shows_opening" to ("Animación al abrir" to "Opening animation"), "keep_screen_on" to ("Pantalla encendida al entrenar" to "Screen on while training"),
    "haptic_feedback" to ("Vibración" to "Haptics"), "sound_effects" to ("Sonidos" to "Sounds"), "notifications_enabled" to ("Avisos" to "Notifications"),
    "rest_timer_duration" to ("Descanso entre series" to "Rest between sets"), "rest_adapts" to ("Descanso a tu medida" to "Rest that adapts"), "big_clock" to ("Reloj grande en el banco" to "Big clock on the bench"),
    "offers_warmup" to ("Ofrecer calentamiento" to "Offer warm-up"), "effort_as_rir" to ("Esfuerzo en RIR" to "Effort as RIR"), "previous_same_routine" to ("Lo anterior, de la misma rutina" to "Previous from the same routine"),
    "bar_weight" to ("Barra" to "Bar"), "plates" to ("Discos" to "Plates"), "live_plan" to ("Notificación en vivo" to "Live notification"), "year_shown" to ("«Tu año»" to "“Your year”"),
    "menu" to ("Menú de la barra" to "Bar menu"), "home_top" to ("Lo de arriba en Inicio" to "Top of Home"), "heat_by" to ("El calendario cuenta" to "The calendar counts")
)

/** Ya están arriba, en Apariencia, Isla, Entrenador o los tokens. */
private val ToldElsewhere = setOf("accent", "own_accent", "accent_reach", "backdrop", "backdrop_moves", "backdrop_trains", "frost", "edge_style", "title_font", "body_font", "design", "island", "coach_rules")

private fun settingLines(settings: SettingsSnapshot): List<Line> {
    val all = settings.booleans.mapValues { yesNo(it.value) } + settings.ints.mapValues { "${it.value}" } + settings.doubles.mapValues { "${it.value}" } + settings.strings + settings.sets.mapValues { it.value.sorted().joinToString(", ") }
    return (all - ToldElsewhere).toSortedMap().map { (key, value) ->
        val name = SettingNames[key]?.let { (es, en) -> inLanguage(es, en) } ?: key.removePrefix("blocks_").takeIf { it != key }?.let { inLanguage("Widgets de $it", "Widgets on $it") }
            ?: key.removePrefix("share_").takeIf { it != key }?.let { inLanguage("Imagen de $it", "Picture of $it") } ?: key
        Line(name, value, inLanguage("de fábrica", "factory"))
    }
}

/**
 * El aspecto en texto, para leerlo o mandarlo. «*» es lo que no es de fábrica, y entre corchetes va lo de fábrica. La
 * última línea lleva lo mismo para la app: con ella, [setupFrom] lo vuelve a poner.
 */
internal fun setupText(
    tokens: DesignTokens, look: Appearance, version: String, onlyChanged: Boolean, island: List<Destination> = IslandLayout.default, coach: CoachRules = CoachRules(),
    settings: SettingsSnapshot? = null
): String = buildString {
    val sections = buildList {
        add(inLanguage("Apariencia", "Appearance") to lookLines(look))
        add(inLanguage("Ajustes", "Settings") to settingLines(settings ?: SettingsSnapshot()))
        add(AdminPage.Colors.title to colorLines(tokens))
        add(AdminPage.Island.title to listOf(islandLine(island)))
        add(AdminPage.Coach.title to coachLines(coach))
        AdminPage.entries.forEach { page ->
            page.groups.forEach { group -> add("${page.title} › ${group.title}" to group.knobs.map { Line(it.label, it.text(tokens), it.factory) }) }
        }
    }
    val all = sections.sumOf { it.second.size }
    val changed = sections.sumOf { (_, lines) -> lines.count { it.changed } }
    appendLine("LIONFITNESS $version")
    appendLine(inLanguage("Cambiados: $changed de $all", "Changed: $changed of $all"))
    sections.forEach { (title, lines) ->
        val shown = lines.filter { !onlyChanged || it.changed }.ifEmpty { return@forEach }
        appendLine()
        appendLine(title.uppercase())
        shown.forEach { appendLine(if (it.changed) "* ${it.name}: ${it.value} [${it.factory}]" else "  ${it.name}: ${it.value}") }
    }
    appendLine()
    append(DATA + SetupJson.encodeToString(AdminSetup.serializer(), AdminSetup.of(tokens, look, island, coach, settings)))
}

/** Lo que dejó [setupText], o nada si el texto no lo trae o llegó cortado. */
internal fun setupFrom(text: String): AdminSetup? {
    val data = text.lineSequence().lastOrNull { it.trim().startsWith(DATA) }?.trim()?.removePrefix(DATA) ?: return null
    return runCatching { SetupJson.decodeFromString(AdminSetup.serializer(), data) }.getOrNull()
}
