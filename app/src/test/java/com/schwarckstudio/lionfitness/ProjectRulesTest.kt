package com.schwarckstudio.lionfitness

import com.schwarckstudio.lionfitness.data.local.DatabaseMigrations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Las reglas de AGENTS.md que se pueden comprobar solas. Si una falla, se arregla el código, no la prueba. */
class ProjectRulesTest {

    private val sources = File("src/main/java").walk().filter { it.extension == "kt" }.toList()
    private val ui = sources.filter { "/ui/" in it.invariantSeparatorsPath && "/ui/theme/" !in it.invariantSeparatorsPath }

    @Test
    fun `every text exists in Spanish and English with the same placeholders`() {
        val spanish = texts("values")
        val english = texts("values-en")
        val neutral = notTranslatable("values")

        assertEquals("Falta en inglés", emptySet<String>(), spanish.keys - english.keys - neutral)
        assertEquals("Falta en español", emptySet<String>(), english.keys - spanish.keys)
        english.forEach { (key, text) -> assertEquals(key, placeholders(spanish.getValue(key)), placeholders(text)) }
    }

    @Test
    fun `colours come from the theme`() =
        // La única excepción es la máscara de los desvanecidos: ahí el color no se ve, solo tapa
        assertNoMatches(ui, Regex("""\bColor\(0x|colorScheme\.|(?<!internal val Mask = )\bColor\.(White|Black|Gray|Red|Green|Blue|Yellow|Cyan|Magenta)\b"""))

    @Test
    fun `text sizes come from LionType`() = assertNoMatches(ui, Regex("""\b[1-9][\d.]*\.sp\b|\b0\.\d+\.sp\b|MaterialTheme\.typography|FontFamily\("""))

    @Test
    fun `rounded corners come from LionShapes`() = assertNoMatches(ui, Regex("""RoundedCornerShape\(\d{2,}"""))

    @Test
    fun `spacing comes from LionSpace`() =
        assertNoMatches(ui, Regex("""\b(padding|spacedBy|PaddingValues|Spacer)\([^)]*(?<![\w.])([2-9]|[1-9]\d+)(\.\d+)?\.dp"""))

    @Test
    fun `whatever scrolls fades at its edges`() {
        assertNoMatches(ui, Regex("""\bLazyRow\((?!.*fadingEdges)|\.horizontalScroll\((?!state\)$)"""))
        // Una hoja se desplaza sola; la que lo apaga tiene que traer su propio desplazamiento, con su sombra
        val bare = ui.filter { "LionSheet(" in it.readText() }.filter { file ->
            val code = file.readLines().filterNot { it.startsWith("import ") }
            code.count { "scrolls = false" in it } > code.count { "fadingVerticalScroll()" in it || "fadingEdges(" in it }
        }
        assertEquals("Hojas sin sombra al desplazar", emptyList<String>(), bare.map { it.name })
    }

    @Test
    fun `the database is never wiped and every version can be reached`() {
        assertNoMatches(sources, Regex("""fallbackToDestructiveMigration\(\)"""))
        val steps = DatabaseMigrations.ALL_MIGRATIONS.map { it.startVersion to it.endVersion }
        steps.zipWithNext().forEach { (one, next) -> assertEquals("Falta una migración", one.second, next.first) }
        val latestSchema = File("schemas").walk().filter { it.extension == "json" }.maxOf { it.nameWithoutExtension.toInt() }
        assertEquals("El último esquema exportado no es el de la última migración", latestSchema, steps.last().second)
    }

    private fun assertNoMatches(files: List<File>, rule: Regex) {
        assertTrue("No hay archivos que mirar", files.isNotEmpty())
        val broken = files.flatMap { file -> file.readLines().mapIndexedNotNull { index, line -> "${file.name}:${index + 1}  ${line.trim()}".takeIf { rule.containsMatchIn(line) } } }
        assertTrue(broken.joinToString("\n", prefix = "\n"), broken.isEmpty())
    }

    private fun elements(folder: String): List<org.w3c.dom.Element> {
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/$folder/strings.xml")).documentElement
        return (0 until root.childNodes.length).mapNotNull { root.childNodes.item(it) as? org.w3c.dom.Element }
    }

    private fun texts(folder: String): Map<String, String> = elements(folder).associate { it.getAttribute("name") to it.textContent }
    private fun notTranslatable(folder: String): Set<String> = elements(folder).filter { it.getAttribute("translatable") == "false" }.map { it.getAttribute("name") }.toSet()

    /** Los plurales repiten el hueco en cada forma: solo importa cuáles hay. */
    private fun placeholders(text: String): Set<String> = Regex("""%(\d+\$)?[sd]""").findAll(text).map { it.value }.toSet()
}
