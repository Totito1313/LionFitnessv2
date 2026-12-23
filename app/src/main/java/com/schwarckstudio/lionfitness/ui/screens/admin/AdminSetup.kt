package com.schwarckstudio.lionfitness.ui.screens.admin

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
import com.schwarckstudio.lionfitness.ui.theme.TitleFont
import com.schwarckstudio.lionfitness.ui.theme.changed
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.util.inLanguage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Todo el aspecto de la app en una pieza: lo de Administración y lo de Ajustes › Apariencia. No lleva datos de la persona. */
@Serializable
internal data class AdminSetup(
    val design: DesignTokens = DesignTokens(),
    val accent: String = Accent.Cyan.name,
    val backdrop: String = Appearance().backdrop.name,
    val backdropMoves: Boolean = true,
    val frost: Boolean = true,
    val edges: String = Appearance().edges.name,
    val titleFont: String = TitleFont.Anton.label,
    val bodyFont: String = BodyFont.Quicksand.label,
    val island: String = IslandLayout.write(IslandLayout.default),
    val ownAccent: String? = null,
    val accentReach: String = Appearance().accentReach.name,
    val backdropTrains: Boolean = true,
    val coach: CoachRules = CoachRules()
) {
    val appearance: Appearance
        get() = Appearance(
            Accent.from(accent), Backdrop.from(backdrop), backdropMoves, frost, EdgeStyle.from(edges), TitleFont.from(titleFont), BodyFont.from(bodyFont),
            ownAccent?.let(::parseHexColor), AccentReach.from(accentReach), backdropTrains
        )

    companion object {
        fun of(design: DesignTokens, look: Appearance, island: List<Destination>, coach: CoachRules = CoachRules()) = AdminSetup(
            design, look.accent.name, look.backdrop.name, look.backdropMoves, look.frost, look.edges.name, look.titleFont.label, look.bodyFont.label,
            IslandLayout.write(island), look.ownAccent?.toHex(), look.accentReach.name, look.backdropTrains, coach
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

/**
 * El aspecto en texto, para leerlo o mandarlo. «*» es lo que no es de fábrica, y entre corchetes va lo de fábrica. La
 * última línea lleva lo mismo para la app: con ella, [setupFrom] lo vuelve a poner.
 */
internal fun setupText(
    tokens: DesignTokens, look: Appearance, version: String, onlyChanged: Boolean, island: List<Destination> = IslandLayout.default, coach: CoachRules = CoachRules()
): String = buildString {
    val sections = buildList {
        add(inLanguage("Apariencia", "Appearance") to lookLines(look))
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
    append(DATA + SetupJson.encodeToString(AdminSetup.serializer(), AdminSetup.of(tokens, look, island, coach)))
}

/** Lo que dejó [setupText], o nada si el texto no lo trae o llegó cortado. */
internal fun setupFrom(text: String): AdminSetup? {
    val data = text.lineSequence().lastOrNull { it.trim().startsWith(DATA) }?.trim()?.removePrefix(DATA) ?: return null
    return runCatching { SetupJson.decodeFromString(AdminSetup.serializer(), data) }.getOrNull()
}
