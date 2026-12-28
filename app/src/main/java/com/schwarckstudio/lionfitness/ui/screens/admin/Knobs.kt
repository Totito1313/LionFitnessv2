package com.schwarckstudio.lionfitness.ui.screens.admin

import com.schwarckstudio.lionfitness.domain.logic.OpeningStyle
import com.schwarckstudio.lionfitness.ui.theme.ActionPlace
import com.schwarckstudio.lionfitness.ui.theme.BarMaterial
import com.schwarckstudio.lionfitness.ui.theme.CardShadow
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.IslandStyle
import com.schwarckstudio.lionfitness.ui.theme.IslandTokens
import com.schwarckstudio.lionfitness.ui.theme.TypeTokens
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.percent
import java.util.Locale
import kotlin.math.roundToInt

/** Contra lo que se compara y a lo que se vuelve. Lo cambia el `preset` que traiga el APK, si trae uno. */
internal var Factory = DesignTokens()

/**
 * Un valor de [DesignTokens] que se puede cambiar: cómo se llama, cómo se lee y cómo se escribe. De esta lista salen
 * los controles, el aviso de cuántos se cambiaron, el texto para copiar y la prueba de que ninguno se quedó fuera.
 */
internal sealed class Knob(private val es: String, private val en: String) {
    val label: String get() = inLanguage(es, en)

    /** El valor como se lee en pantalla. */
    abstract fun text(tokens: DesignTokens): String
    abstract fun reset(tokens: DesignTokens): DesignTokens
    fun changed(tokens: DesignTokens): Boolean = reset(tokens) != tokens
    val factory: String get() = text(Factory)
}

internal enum class KnobUnit(val shown: (Float) -> String) {
    Dp({ "${number(it)} dp" }),
    Sp({ "${number(it)} sp" }),
    Percent({ "${(it * 100).roundToInt()}".percent() }),
    Millis({ "${it.roundToInt()} ms" }),
    Times({ "×${number(it)}" }),
    Plain({ number(it) })
}

private fun number(value: Float): String =
    if (value == value.roundToInt().toFloat()) value.roundToInt().toString() else String.format(Locale.getDefault(), "%.2f", value).trimEnd('0')

/** Un número entre [from] y [to], que se mueve de [step] en [step]. */
internal class NumberKnob(
    es: String, en: String,
    val from: Float, val to: Float, val step: Float,
    private val unit: KnobUnit,
    val read: (DesignTokens) -> Float,
    val write: (DesignTokens, Float) -> DesignTokens
) : Knob(es, en) {
    val steps: Int get() = ((to - from) / step).roundToInt()
    fun position(tokens: DesignTokens): Int = ((read(tokens) - from) / step).roundToInt().coerceIn(0, steps)

    /** El valor de fábrica puede no caer en un paso exacto: el deslizador lo respeta mientras no se mueva. */
    fun at(position: Int): Float {
        val value = from + position * step
        val factory = read(Factory)
        return if (position == position(Factory)) factory else (value * 1000).roundToInt() / 1000f
    }

    override fun text(tokens: DesignTokens) = unit.shown(read(tokens))
    override fun reset(tokens: DesignTokens) = write(tokens, read(Factory))
}

internal class SwitchKnob(
    es: String, en: String, private val noteEs: String?, private val noteEn: String?,
    val read: (DesignTokens) -> Boolean, val write: (DesignTokens, Boolean) -> DesignTokens
) : Knob(es, en) {
    val note: String? get() = if (noteEs == null || noteEn == null) null else inLanguage(noteEs, noteEn)
    override fun text(tokens: DesignTokens) = if (read(tokens)) inLanguage("sí", "yes") else inLanguage("no", "no")
    override fun reset(tokens: DesignTokens) = write(tokens, read(Factory))
}

/** Una de unas pocas opciones, por su lugar en la lista. */
internal class ChoiceKnob(
    es: String, en: String, private val options: List<Pair<String, String>>,
    val read: (DesignTokens) -> Int, val write: (DesignTokens, Int) -> DesignTokens
) : Knob(es, en) {
    val labels: List<String> get() = options.map { (es, en) -> inLanguage(es, en) }
    override fun text(tokens: DesignTokens) = labels[read(tokens)]
    override fun reset(tokens: DesignTokens) = write(tokens, read(Factory))
}

/** Los mandos de una pieza, con su rótulo. */
internal class KnobGroup(private val es: String, private val en: String, val knobs: List<Knob>) {
    val title: String get() = inLanguage(es, en)
}

/** Una parte de los tokens: leerla, y poner otra en su lugar. */
private class Part<T>(val get: (DesignTokens) -> T, val set: (DesignTokens, T) -> DesignTokens) {
    fun <R> then(read: (T) -> R, write: (T, R) -> T) = Part({ read(get(it)) }, { tokens, value -> set(tokens, write(get(tokens), value)) })
}

private class Knobs<T>(private val part: Part<T>) {
    val all = mutableListOf<Knob>()

    fun number(es: String, en: String, range: ClosedFloatingPointRange<Float>, step: Float, unit: KnobUnit, read: T.() -> Float, write: T.(Float) -> T) {
        all += NumberKnob(es, en, range.start, range.endInclusive, step, unit, { part.get(it).read() }, { t, v -> part.set(t, part.get(t).write(v)) })
    }

    fun dp(es: String, en: String, range: ClosedFloatingPointRange<Float>, step: Float = 1f, read: T.() -> Float, write: T.(Float) -> T) =
        number(es, en, range, step, KnobUnit.Dp, read, write)

    fun percent(es: String, en: String, range: ClosedFloatingPointRange<Float> = 0f..1f, step: Float = 0.01f, read: T.() -> Float, write: T.(Float) -> T) =
        number(es, en, range, step, KnobUnit.Percent, read, write)

    fun millis(es: String, en: String, range: ClosedFloatingPointRange<Float>, step: Float = 20f, read: T.() -> Int, write: T.(Int) -> T) =
        number(es, en, range, step, KnobUnit.Millis, { read().toFloat() }, { write(it.roundToInt()) })

    fun switch(es: String, en: String, noteEs: String? = null, noteEn: String? = null, read: T.() -> Boolean, write: T.(Boolean) -> T) {
        all += SwitchKnob(es, en, noteEs, noteEn, { part.get(it).read() }, { t, v -> part.set(t, part.get(t).write(v)) })
    }

    fun <E> choice(es: String, en: String, values: List<Triple<E, String, String>>, read: T.() -> E, write: T.(E) -> T) {
        all += ChoiceKnob(
            es, en, values.map { it.second to it.third },
            { tokens -> values.indexOfFirst { it.first == part.get(tokens).read() }.coerceAtLeast(0) },
            { t, v -> part.set(t, part.get(t).write(values[v].first)) }
        )
    }
}

private fun <T> group(es: String, en: String, part: Part<T>, build: Knobs<T>.() -> Unit) = KnobGroup(es, en, Knobs(part).apply(build).all)

// Los mandos de la isla que también están en Ajustes
private fun Knobs<IslandTokens>.height() = dp("Alto", "Height", 48f..80f, read = { height }, write = { copy(height = it) })
private fun Knobs<IslandTokens>.side() = dp("Margen a los lados", "Side margin", 0f..48f, read = { side }, write = { copy(side = it) })
private fun Knobs<IslandTokens>.bottom() = dp("Separación de abajo", "Space below", 0f..32f, read = { bottom }, write = { copy(bottom = it) })
private fun Knobs<IslandTokens>.names() = switch("Nombres bajo los íconos", "Names under the icons", read = { labels }, write = { copy(labels = it) })
private fun Knobs<IslandTokens>.shrinks() = switch("Se encoge al bajar", "Shrinks on scroll", read = { shrinks }, write = { copy(shrinks = it) })

private fun Knobs<BarMaterial>.material() {
    switch("Vidrio", "Glass", "Desenfoca lo que pasa por debajo; apagado, el color del fondo", "Blurs what passes underneath; off, the background colour", { glass }, { copy(glass = it) })
    switch("Desenfoque progresivo", "Progressive blur", "Se enfoca poco a poco hacia el contenido", "Comes into focus towards the content", { progressive }, { copy(progressive = it) })
    dp("Desenfoque", "Blur", 0f..60f, read = { blur }, write = { copy(blur = it) })
    percent("Tinte", "Tint", read = { tint }, write = { copy(tint = it) })
    percent("Grano", "Grain", 0f..0.2f, read = { grain }, write = { copy(grain = it) })
    dp("Desvanecido", "Fade", 0f..200f, 4f, { fade }, { copy(fade = it) })
}

private val TopBar = Part({ it.topBar }, { t, v -> t.copy(topBar = v) })
private val BottomFade = Part({ it.bottomFade }, { t, v -> t.copy(bottomFade = v) })
private val Island = Part({ it.island }, { t, v -> t.copy(island = v) })
private val Motion = Part({ it.motion }, { t, v -> t.copy(motion = v) })
private val Card = Part({ it.card }, { t, v -> t.copy(card = v) })

internal object KnobGroups {
    val barMaterial = group("Fondo", "Background", TopBar.then({ it.material }, { bar, v -> bar.copy(material = v) })) { material() }

    val covered = group("Fondo con algo debajo", "Background with content below", TopBar) {
        percent("Tinte", "Tint", read = { coveredTint }, write = { copy(coveredTint = it) })
        dp("Desenfoque", "Blur", 0f..60f, read = { coveredBlur }, write = { copy(coveredBlur = it) })
        dp("Cuánto se alarga", "How much longer", 0f..80f, 2f, { coveredExtension }, { copy(coveredExtension = it) })
    }

    val topBar = group("Medidas", "Sizes", TopBar) {
        dp("Alto", "Height", 48f..80f, read = { height }, write = { copy(height = it) })
        dp("Margen a los lados", "Side margin", 8f..28f, read = { side }, write = { copy(side = it) })
        dp("Aire con el contenido", "Space to content", 0f..32f, read = { gap }, write = { copy(gap = it) })
        number("Título", "Title", 18f..36f, 1f, KnobUnit.Sp, { titleSize }, { copy(titleSize = it) })
        switch("Subtítulo", "Subtitle", read = { subtitle }, write = { copy(subtitle = it) })
        switch("Línea fina debajo", "Hairline below", read = { hairline }, write = { copy(hairline = it) })
        millis("Cambio del fondo de la barra", "Change of the bar background", 0f..600f, read = { transition }, write = { copy(transition = it) })
    }

    val barButtons = group("Botones de la barra", "Bar buttons", TopBar) {
        dp("Tamaño", "Size", 40f..56f, read = { buttonSize }, write = { copy(buttonSize = it) })
        dp("Ícono", "Icon", 16f..32f, read = { buttonIcon }, write = { copy(buttonIcon = it) })
        switch("Con Frost", "With Frost", read = { buttonGlass }, write = { copy(buttonGlass = it) })
        percent("Borde", "Border", 0f..0.5f, read = { buttonBorder }, write = { copy(buttonBorder = it) })
        percent("Sombra", "Shadow", 0f..0.6f, read = { buttonShadow }, write = { copy(buttonShadow = it) })
        dp("Difuminado de la sombra", "Shadow blur", 0f..40f, read = { buttonShadowBlur }, write = { copy(buttonShadowBlur = it) })
    }

    val header = group("Encabezado que se encoge", "Shrinking header", Part({ it.header }, { t, v -> t.copy(header = v) })) {
        number("Cifra", "Figure", 36f..80f, 1f, KnobUnit.Sp, { figure }, { copy(figure = it) })
        percent("Cifra encogida", "Shrunken figure", 0.3f..0.8f, read = { figureScale }, write = { copy(figureScale = it) })
        percent("Rótulo encogido", "Shrunken label", 0.6f..1f, read = { labelScale }, write = { copy(labelScale = it) })
        number("Rebote al asentarse", "Bounce when settling", 0.4f..1f, 0.05f, KnobUnit.Plain, { damping }, { copy(damping = it) })
        number("Fuerza al asentarse", "Strength when settling", 100f..1000f, 50f, KnobUnit.Plain, { stiffness }, { copy(stiffness = it) })
    }

    val swap = group("Relevo entre pantallas", "Handover between screens", Part({ it.swap }, { t, v -> t.copy(swap = v) })) {
        millis("Salida de lo viejo", "Old one leaving", 0f..600f, read = { exit }, write = { copy(exit = it) })
        millis("Espera de lo nuevo", "Wait of the new one", 0f..300f, 10f, read = { wait }, write = { copy(wait = it) })
        millis("Entrada de lo nuevo", "New one arriving", 0f..800f, read = { enter }, write = { copy(enter = it) })
        millis("Espera entre piezas", "Wait between pieces", 0f..120f, 10f, read = { step }, write = { copy(step = it) })
        dp("Recorrido", "Travel", 0f..48f, read = { shift }, write = { copy(shift = it) })
        dp("Desenfoque de los textos", "Blur of the text", 0f..20f, read = { blur }, write = { copy(blur = it) })
    }

    val leaving = group("Título y botones al desplazar", "Title and buttons on scroll", TopBar) {
        dp("Recorrido hasta irse", "Distance until gone", 20f..200f, 4f, { leaveOver }, { copy(leaveOver = it) })
        dp("Recorrido del subtítulo", "Subtitle distance", 4f..80f, 2f, { subtitleLeaveOver }, { copy(subtitleLeaveOver = it) })
        percent("Velocidad al subir", "Upward speed", 0f..1f, 0.05f, { leaveSpeed }, { copy(leaveSpeed = it) })
    }

    val bottomMaterial = group("Fondo detrás de la isla", "Background behind the island", BottomFade.then({ it.material }, { f, v -> f.copy(material = v) })) { material() }
    val bottomFade = group("Dónde llega", "Reach", BottomFade) {
        switch("Mostrarlo", "Show it", read = { enabled }, write = { copy(enabled = it) })
        dp("Cuánto asoma sobre la isla", "How far above the island", 0f..80f, 2f, { overhang }, { copy(overhang = it) })
    }

    val edges = group("Borde de listas, filas y hojas", "Edge of lists, rows and sheets", Part({ it.edges }, { t, v -> t.copy(edges = v) })) {
        dp("Largo", "Length", 0f..64f, 2f, { length }, { copy(length = it) })
        dp("Desenfoque", "Blur", 0f..40f, read = { blur }, write = { copy(blur = it) })
        number("Largo del desenfoque", "Blur length", 1f..3f, 0.1f, KnobUnit.Times, { blurReach }, { copy(blurReach = it) })
    }

    val islandKind = group("Caras de una sección", "Faces of a section", Island) {
        choice(
            "Dónde se alternan", "Where they switch",
            listOf(Triple(IslandStyle.Above, "Encima", "Above"), Triple(IslandStyle.Nested, "Dentro", "Inside"), Triple(IslandStyle.Mitosis, "Mitosis", "Mitosis")),
            { style }, { copy(style = it) }
        )
        choice(
            "Botón de la acción", "Action button",
            listOf(Triple(ActionPlace.Start, "Izquierda", "Left"), Triple(ActionPlace.End, "Derecha", "Right"), Triple(ActionPlace.Round, "Redondo", "Round")),
            { action }, { copy(action = it) }
        )
        switch("Píldora ancha", "Wide pill", "La de dentro de la isla; apagado, la delgada", "The one inside the island; off, the slim one", { nestedWide }, { copy(nestedWide = it) })
        dp("Ancho de la ancha", "Width of the wide one", 90f..130f, read = { nestedWidth }, write = { copy(nestedWidth = it) })
        dp("Ancho de la delgada", "Width of the slim one", 80f..110f, read = { nestedSlimWidth }, write = { copy(nestedSlimWidth = it) })
        dp("Separación de la mitosis", "Mitosis spacing", 2f..20f, read = { splitGap }, write = { copy(splitGap = it) })
        percent("Cuánto aguanta el cuello", "How long the neck holds", 0.3f..0.8f, read = { splitHold }, write = { copy(splitHold = it) })
        number("Rebote al abrirse", "Bounce when opening", 0.4f..1f, 0.05f, KnobUnit.Plain, { morphDamping }, { copy(morphDamping = it) })
        number("Fuerza al abrirse", "Strength when opening", 80f..800f, 20f, KnobUnit.Plain, { morphStiffness }, { copy(morphStiffness = it) })
    }

    val islandSize = group("Tamaño y posición", "Size and position", Island) {
        height()
        dp("Ancho máximo", "Maximum width", 260f..480f, 10f, { maxWidth }, { copy(maxWidth = it) })
        side()
        bottom()
        dp("Corrida a un lado", "Shift sideways", -30f..30f, read = { offsetX }, write = { copy(offsetX = it) })
        percent("Redondez", "Roundness", 0f..1f, 0.05f, { roundness }, { copy(roundness = it) })
        dp("Aire por dentro", "Inner space", 0f..12f, read = { padding }, write = { copy(padding = it) })
        dp("Ícono", "Icon", 16f..32f, read = { icon }, write = { copy(icon = it) })
        names()
        dp("Aire con el contenido", "Space to content", 0f..64f, 2f, { clearance }, { copy(clearance = it) })
    }

    /** Lo que más se toca, para la página de la isla en Ajustes. */
    val islandEssentials = group("Cómo se ve", "How it looks", Island) {
        names()
        shrinks()
        height()
        side()
        bottom()
    }

    val islandMaterial = group("Material y sombra", "Material and shadow", Island) {
        dp("Desenfoque", "Blur", 0f..60f, read = { blur }, write = { copy(blur = it) })
        percent("Tinte", "Tint", 0.2f..1f, read = { tint }, write = { copy(tint = it) })
        dp("Borde", "Border", 0f..3f, 0.5f, { border }, { copy(border = it) })
        percent("Sombra en oscuro", "Shadow in dark", read = { shadowDark }, write = { copy(shadowDark = it) })
        percent("Sombra en claro", "Shadow in light", read = { shadowLight }, write = { copy(shadowLight = it) })
        dp("Difuminado de la sombra", "Shadow blur", 0f..40f, read = { shadowBlur }, write = { copy(shadowBlur = it) })
        dp("Caída de la sombra", "Shadow drop", 0f..20f, read = { shadowY }, write = { copy(shadowY = it) })
    }

    val islandMotion = group("Indicador y movimiento", "Indicator and motion", Island) {
        percent("Indicador", "Indicator", 0f..0.5f, read = { indicator }, write = { copy(indicator = it) })
        percent("Estirón al cambiar", "Stretch on change", 0f..0.5f, read = { stretch }, write = { copy(stretch = it) })
        number("Rebote", "Bounce", 0.4f..1f, 0.05f, KnobUnit.Plain, { damping }, { copy(damping = it) })
        number("Fuerza", "Strength", 100f..1200f, 50f, KnobUnit.Plain, { stiffness }, { copy(stiffness = it) })
        shrinks()
        percent("Cuánto se encoge", "How much it shrinks", 0f..0.3f, read = { shrink }, write = { copy(shrink = it) })
    }

    val islandRow = group("Fila de encima", "Row above", Island) {
        dp("Alto", "Height", 44f..72f, read = { rowHeight }, write = { copy(rowHeight = it) })
        dp("Separación", "Spacing", 0f..24f, read = { rowGap }, write = { copy(rowGap = it) })
        dp("Ancho de cada opción", "Width of each option", 40f..80f, read = { pillItem }, write = { copy(pillItem = it) })
    }

    val frost = group("Material", "Material", Part({ it.frost }, { t, v -> t.copy(frost = v) })) {
        percent("Tinte", "Tint", read = { tint }, write = { copy(tint = it) })
        dp("Desenfoque", "Blur", 0f..60f, read = { blur }, write = { copy(blur = it) })
        percent("Grano", "Grain", 0f..0.2f, read = { grain }, write = { copy(grain = it) })
        percent("Borde", "Border", 0f..0.5f, read = { border }, write = { copy(border = it) })
    }

    val veil = group("Velos", "Veils", Part({ it.veil }, { t, v -> t.copy(veil = v) })) {
        percent("Apenas", "Faint", read = { faint }, write = { copy(faint = it) })
        percent("Suave", "Soft", read = { soft }, write = { copy(soft = it) })
        percent("Ligero", "Light", read = { light }, write = { copy(light = it) })
        percent("Medio", "Medium", read = { medium }, write = { copy(medium = it) })
        percent("A la mitad", "Half", read = { half }, write = { copy(half = it) })
        percent("Fuerte", "Strong", read = { strong }, write = { copy(strong = it) })
        percent("Casi liso", "Nearly solid", read = { dense }, write = { copy(dense = it) })
    }

    val card = group("Tarjeta", "Card", Card) {
        dp("Esquinas", "Corners", 0f..40f, read = { radius }, write = { copy(radius = it) })
        dp("Borde", "Border", 0f..3f, 0.5f, { border }, { copy(border = it) })
        percent("Opacidad del borde", "Border opacity", 0f..0.5f, read = { borderOpacity }, write = { copy(borderOpacity = it) })
        choice(
            "Sombra", "Shadow",
            listOf(Triple(CardShadow.None, "Ninguna", "None"), Triple(CardShadow.Soft, "Suave", "Soft"), Triple(CardShadow.Medium, "Media", "Medium")),
            { shadow }, { copy(shadow = it) }
        )
        dp("Aire por dentro", "Inner space", 8f..28f, read = { padding }, write = { copy(padding = it) })
        dp("Separación entre tarjetas", "Space between cards", 4f..28f, read = { gap }, write = { copy(gap = it) })
    }

    val cell = group("Celdas y miniaturas", "Cells and thumbnails", Card) {
        dp("Esquinas de la celda", "Cell corners", 0f..40f, read = { cellRadius }, write = { copy(cellRadius = it) })
        dp("Aire por dentro", "Inner space", 4f..24f, read = { cellPadding }, write = { copy(cellPadding = it) })
        dp("Esquinas de la miniatura", "Thumbnail corners", 0f..32f, read = { tileRadius }, write = { copy(tileRadius = it) })
        dp("Esquinas de la píldora", "Pill corners", 12f..40f, read = { pillRadius }, write = { copy(pillRadius = it) })
    }

    val poster = group("Cartel", "Poster", Part({ it.poster }, { t, v -> t.copy(poster = v) })) {
        dp("Esquinas del panel", "Panel corners", 0f..56f, read = { radius }, write = { copy(radius = it) })
        percent("Silueta", "Silhouette", 0f..0.8f, read = { silhouette }, write = { copy(silhouette = it) })
        percent("Músculos sin trabajar", "Muscles at rest", 0f..0.6f, read = { muscle }, write = { copy(muscle = it) })
        percent("Músculos que acompañan", "Helping muscles", 0.2f..1f, read = { helper }, write = { copy(helper = it) })
        percent("Velo de los botones", "Button veil", 0.05f..0.5f, read = { button }, write = { copy(button = it) })
        dp("Alto del cuerpo en el detalle", "Body height in details", 360f..900f, 20f, { body }, { copy(body = it) })
        dp("Alto del cuerpo al entrenar", "Body height while training", 600f..1600f, 20f, { trainingBody }, { copy(trainingBody = it) })
        dp("Alto de la franja de una rutina", "Routine strip height", 96f..220f, 4f, { strip }, { copy(strip = it) })
    }

    val space = group("Espacio", "Spacing", Part({ it.space }, { t, v -> t.copy(space = v) })) {
        percent("Densidad", "Density", 0.7f..1.3f, 0.05f, { density }, { copy(density = it) })
        dp("Alto mínimo de lo que se toca", "Minimum height of what you touch", 40f..64f, read = { touch }, write = { copy(touch = it) })
        dp("Sitio para el botón fijo de abajo", "Room for the fixed bottom button", 72f..160f, 2f, { action }, { copy(action = it) })
    }

    val icons = group("Íconos", "Icons", Part({ it.icon }, { t, v -> t.copy(icon = v) })) {
        dp("Mínimo", "Tiny", 10f..20f, read = { tiny }, write = { copy(tiny = it) })
        dp("Pequeño", "Small", 12f..24f, read = { small }, write = { copy(small = it) })
        dp("Mediano", "Medium", 14f..26f, read = { medium }, write = { copy(medium = it) })
        dp("De una fila", "In a row", 14f..28f, read = { row }, write = { copy(row = it) })
        dp("Grande", "Large", 18f..36f, read = { large }, write = { copy(large = it) })
    }

    val sizes = group("Círculos, miniaturas y filas", "Circles, thumbnails and rows", Part({ it.size }, { t, v -> t.copy(size = v) })) {
        dp("Mínimo", "Tiny", 20f..36f, read = { dot }, write = { copy(dot = it) })
        dp("Pequeño", "Small", 28f..48f, read = { small }, write = { copy(small = it) })
        dp("Mediano", "Medium", 32f..56f, read = { medium }, write = { copy(medium = it) })
        dp("Grande", "Large", 36f..60f, read = { large }, write = { copy(large = it) })
        dp("Miniatura", "Thumbnail", 36f..64f, read = { thumb }, write = { copy(thumb = it) })
        dp("Miniatura grande", "Large thumbnail", 44f..80f, read = { tile }, write = { copy(tile = it) })
        dp("Alto mínimo de una fila", "Minimum row height", 48f..80f, read = { row }, write = { copy(row = it) })
        dp("Al cargar", "While loading", 20f..56f, read = { loader }, write = { copy(loader = it) })
    }

    val blocks = group("Bloques", "Blocks", Part({ it.blocks }, { t, v -> t.copy(blocks = v) })) {
        dp("Alto mínimo en media fila", "Minimum height in half a row", 96f..200f, 2f, { tile }, { copy(tile = it) })
        dp("Gráfica pequeña", "Small chart", 24f..80f, read = { chart }, write = { copy(chart = it) })
        dp("Acción rápida", "Quick action", 44f..72f, read = { action }, write = { copy(action = it) })
        dp("Mapa de músculos", "Muscle map", 120f..260f, 4f, { bodyMap }, { copy(bodyMap = it) })
        dp("Cuerpo de la pantalla de músculos", "Body on the muscles screen", 300f..600f, 10f, { atlas }, { copy(atlas = it) })
        dp("Cuerpo con la cinta", "Body with the tape", 300f..560f, 10f, { tape }, { copy(tape = it) })
        dp("Un músculo de cerca", "A muscle up close", 80f..160f, 4f, { closeUp }, { copy(closeUp = it) })
    }

    val button = group("Botones, chips y pestañas", "Buttons, chips and tabs", Part({ it.button }, { t, v -> t.copy(button = v) })) {
        dp("Botón grande", "Large button", 36f..64f, read = { large }, write = { copy(large = it) })
        dp("Botón mediano", "Medium button", 32f..56f, read = { medium }, write = { copy(medium = it) })
        dp("Botón pequeño", "Small button", 28f..48f, read = { small }, write = { copy(small = it) })
        dp("Esquinas", "Corners", 0f..32f, read = { radius }, write = { copy(radius = it) })
        dp("Chip", "Chip", 24f..48f, read = { chip }, write = { copy(chip = it) })
        dp("Pestaña", "Tab", 28f..56f, read = { tab }, write = { copy(tab = it) })
        dp("Etiqueta", "Tag", 18f..36f, read = { tag }, write = { copy(tag = it) })
        dp("Completar serie", "Complete set", 44f..72f, read = { complete }, write = { copy(complete = it) })
    }

    val toggle = group("Interruptor y deslizador", "Switch and slider", Part({ it.toggle }, { t, v -> t.copy(toggle = v) })) {
        dp("Ancho del interruptor", "Switch width", 40f..64f, read = { switchWidth }, write = { copy(switchWidth = it) })
        dp("Alto del interruptor", "Switch height", 18f..32f, read = { switchHeight }, write = { copy(switchHeight = it) })
        dp("Pista del deslizador", "Slider track", 12f..32f, read = { track }, write = { copy(track = it) })
        dp("Perilla del deslizador", "Slider thumb", 20f..44f, read = { thumb }, write = { copy(thumb = it) })
    }

    val field = group("Campos", "Fields", Part({ it.field }, { t, v -> t.copy(field = v) })) {
        dp("Alto", "Height", 40f..72f, read = { height }, write = { copy(height = it) })
        dp("Esquinas", "Corners", 0f..36f, read = { radius }, write = { copy(radius = it) })
    }

    val backdrop = group("Fondo de pantalla", "Backdrop", Part({ it.backdrop }, { t, v -> t.copy(backdrop = v) })) {
        percent("Intensidad", "Intensity", 0.2f..2f, 0.05f, read = { intensity }, write = { copy(intensity = it) })
        percent("Velocidad", "Speed", 0f..3f, 0.1f, read = { speed }, write = { copy(speed = it) })
        percent("Distancia entre sus tonos", "Distance between its tones", 0f..2f, 0.05f, read = { tones }, write = { copy(tones = it) })
        percent("Respuesta al dedo y al desplazar", "Response to touch and scroll", 0f..2f, 0.05f, read = { reaction }, write = { copy(reaction = it) })
        percent("Cuánto se nota el entrenamiento", "How much the workout shows", 0f..1.6f, 0.05f, read = { training }, write = { copy(training = it) })
    }

    val picker = group("Selector de color", "Colour picker", Part({ it.picker }, { t, v -> t.copy(picker = v) })) {
        dp("Alto del cuadro", "Square height", 120f..280f, 4f, { square }, { copy(square = it) })
        dp("Alto de las barras", "Bar height", 16f..44f, read = { bar }, write = { copy(bar = it) })
        dp("Círculo que se arrastra", "Circle you drag", 16f..44f, read = { thumb }, write = { copy(thumb = it) })
    }

    val sheet = group("Hojas", "Sheets", Part({ it.sheet }, { t, v -> t.copy(sheet = v) })) {
        dp("Esquinas", "Corners", 0f..48f, read = { radius }, write = { copy(radius = it) })
        dp("Margen con la pantalla", "Margin to the screen", 0f..28f, read = { margin }, write = { copy(margin = it) })
        dp("Aire por dentro", "Inner space", 8f..32f, read = { padding }, write = { copy(padding = it) })
        percent("Alto máximo", "Maximum height", 0.5f..1f, read = { maxHeight }, write = { copy(maxHeight = it) })
        dp("Ancho del asa", "Handle width", 0f..64f, 2f, { handleWidth }, { copy(handleWidth = it) })
        dp("Grosor del asa", "Handle thickness", 2f..8f, read = { handleHeight }, write = { copy(handleHeight = it) })
        dp("Sombra", "Shadow", 0f..32f, read = { shadow }, write = { copy(shadow = it) })
        number("Rebote al subir", "Bounce when rising", 0.4f..1f, 0.02f, KnobUnit.Plain, { damping }, { copy(damping = it) })
        number("Fuerza al subir", "Strength when rising", 100f..1000f, 20f, KnobUnit.Plain, { stiffness }, { copy(stiffness = it) })
        percent("Tamaño del que parte", "Starting size", 0.7f..1f, read = { scale }, write = { copy(scale = it) })
        millis("Cierre", "Closing", 0f..600f, read = { exit }, write = { copy(exit = it) })
    }

    val menu = group("Menús", "Menus", Part({ it.menu }, { t, v -> t.copy(menu = v) })) {
        dp("Esquinas", "Corners", 0f..40f, read = { radius }, write = { copy(radius = it) })
        dp("Ancho", "Width", 160f..320f, 10f, { width }, { copy(width = it) })
        dp("Alto máximo", "Maximum height", 200f..640f, 20f, { maxHeight }, { copy(maxHeight = it) })
        dp("Sombra", "Shadow", 0f..32f, read = { shadow }, write = { copy(shadow = it) })
        dp("Filo", "Edge", 0f..3f, 0.5f, { border }, { copy(border = it) })
        number("Rebote al abrirse", "Bounce when opening", 0.4f..1f, 0.02f, KnobUnit.Plain, { damping }, { copy(damping = it) })
        number("Fuerza al abrirse", "Strength when opening", 100f..1000f, 20f, KnobUnit.Plain, { stiffness }, { copy(stiffness = it) })
        percent("Tamaño del que parte", "Starting size", 0.5f..1f, read = { scale }, write = { copy(scale = it) })
        percent("Alto del que parte", "Starting height", 0f..1f, 0.05f, { reveal }, { copy(reveal = it) })
        millis("Cierre", "Closing", 0f..600f, read = { exit }, write = { copy(exit = it) })
    }

    val swipe = group("Deslizar entre pestañas", "Swiping between tabs", Part({ it.swipe }, { t, v -> t.copy(swipe = v) })) {
        dp("Recorrido para cambiar", "Distance to change", 24f..160f, 4f, { distance }, { copy(distance = it) })
        dp("Velocidad para cambiar", "Speed to change", 100f..1200f, 20f, { velocity }, { copy(velocity = it) })
        percent("Lo que sigue al dedo", "How much it follows the finger", 0f..1f, read = { follow }, write = { copy(follow = it) })
    }

    val slide = group("Riel", "Rail", Part({ it.slide }, { t, v -> t.copy(slide = v) })) {
        dp("Alto", "Height", 48f..76f, read = { height }, write = { copy(height = it) })
        dp("Margen del botón", "Thumb margin", 0f..12f, read = { inset }, write = { copy(inset = it) })
        percent("Desde dónde confirma", "Where it confirms", 0.5f..1f, read = { threshold }, write = { copy(threshold = it) })
        switch("Brillo en el texto", "Shimmer on the text", read = { shimmer }, write = { copy(shimmer = it) })
    }

    val hold = group("Mantener pulsado", "Press and hold", Part({ it.hold }, { t, v -> t.copy(hold = v) })) {
        millis("Cuánto hay que mantenerlo", "How long to hold", 400f..2500f, 50f, { millis }, { copy(millis = it) })
        millis("Vaciarse al soltar", "Emptying on release", 0f..800f, read = { back }, write = { copy(back = it) })
        percent("Cuánto se encoge", "How much it shrinks", 0.9f..1f, 0.01f, { shrink }, { copy(shrink = it) })
        number("Temblor del ícono", "Icon shake", 0f..40f, 1f, KnobUnit.Plain, { shake }, { copy(shake = it) })
    }

    val check = group("Casillas y opciones", "Checkboxes and options", Part({ it.check }, { t, v -> t.copy(check = v) })) {
        dp("Tamaño", "Size", 16f..32f, read = { size }, write = { copy(size = it) })
        dp("Esquinas de la casilla", "Checkbox corners", 0f..16f, read = { radius }, write = { copy(radius = it) })
        dp("Trazo", "Stroke", 1f..4f, 0.5f, { stroke }, { copy(stroke = it) })
        percent("De dónde salta la marca", "Where the mark pops from", read = { from }, write = { copy(from = it) })
    }

    val actions = group("Botones pegados y menú de acciones", "Joined buttons and action menu", Part({ it.actions }, { t, v -> t.copy(actions = v) })) {
        percent("Alto de la línea que separa", "Divider height", read = { divider }, write = { copy(divider = it) })
        percent("Cuánto se nota la línea", "Divider opacity", read = { dividerOpacity }, write = { copy(dividerOpacity = it) })
        percent("Acento del que está pulsado", "Accent on the active one", read = { active }, write = { copy(active = it) })
        percent("Al presionar", "While pressed", 0f..0.5f, read = { pressed }, write = { copy(pressed = it) })
        dp("Ancho del menú de acciones", "Action menu width", 200f..360f, 4f, { menuWidth }, { copy(menuWidth = it) })
        dp("Íconos del menú", "Menu icons", 28f..56f, read = { menuIcon }, write = { copy(menuIcon = it) })
    }

    val toast = group("Avisos", "Notices", Part({ it.notice }, { t, v -> t.copy(notice = v) })) {
        millis("Cuánto dura uno flotante", "How long a floating one stays", 1000f..8000f, 250f, { toastMillis }, { copy(toastMillis = it) })
        switch("Flotan arriba", "Floating ones at the top", read = { toastTop }, write = { copy(toastTop = it) })
        dp("Separación del borde", "Distance from the edge", 0f..160f, 2f, { toastLift }, { copy(toastLift = it) })
        dp("Ancho máximo", "Maximum width", 240f..600f, 10f, { toastWidth }, { copy(toastWidth = it) })
        percent("Color de fondo", "Background colour", 0f..0.5f, read = { tint }, write = { copy(tint = it) })
        dp("Ancho de los globos", "Bubble width", 160f..340f, 4f, { bubble }, { copy(bubble = it) })
    }

    val waiting = group("Insignias y esperas", "Badges and waiting", Part({ it.notice }, { t, v -> t.copy(notice = v) })) {
        dp("Insignia con número", "Badge with a number", 14f..28f, read = { badge }, write = { copy(badge = it) })
        dp("Insignia sin número", "Badge without a number", 6f..16f, read = { badgeDot }, write = { copy(badgeDot = it) })
        millis("Brillo al cargar: vuelta", "Loading shimmer: round", 600f..3000f, 50f, { skeletonMillis }, { copy(skeletonMillis = it) })
        percent("Brillo al cargar: fuerza", "Loading shimmer: strength", 0f..0.4f, read = { skeletonShine }, write = { copy(skeletonShine = it) })
    }

    val dates = group("Fechas y horas", "Dates and times", Part({ it.data }, { t, v -> t.copy(data = v) })) {
        dp("Día del calendario", "Calendar day", 32f..52f, read = { day }, write = { copy(day = it) })
        dp("Fila de la rueda", "Wheel row", 32f..60f, read = { wheelRow }, write = { copy(wheelRow = it) })
        number("Filas a la vista", "Rows in view", 3f..7f, 2f, KnobUnit.Plain, { wheelRows.toFloat() }, { copy(wheelRows = it.roundToInt()) })
    }

    val lists = group("Dona, cronología y páginas", "Donut, timeline and pages", Part({ it.data }, { t, v -> t.copy(data = v) })) {
        dp("Dona", "Donut", 80f..220f, 2f, { donut }, { copy(donut = it) })
        dp("Grosor de la dona", "Donut thickness", 6f..40f, read = { donutStroke }, write = { copy(donutStroke = it) })
        dp("Separación entre partes", "Gap between parts", 0f..10f, read = { donutGap }, write = { copy(donutGap = it) })
        dp("Punto de la cronología", "Timeline dot", 6f..24f, read = { timelineDot }, write = { copy(timelineDot = it) })
        dp("Línea de la cronología", "Timeline line", 1f..6f, 0.5f, { timelineLine }, { copy(timelineLine = it) })
        dp("Punto de las páginas", "Page dot", 4f..16f, read = { pageDot }, write = { copy(pageDot = it) })
    }

    val confetti = group("Confeti", "Confetti", Part({ it.confetti }, { t, v -> t.copy(confetti = v) })) {
        number("Papeles", "Pieces", 20f..300f, 10f, KnobUnit.Plain, { pieces.toFloat() }, { copy(pieces = it.roundToInt()) })
        dp("Tamaño", "Size", 4f..20f, read = { size }, write = { copy(size = it) })
        number("Segundos", "Seconds", 2f..8f, 0.2f, KnobUnit.Plain, { seconds }, { copy(seconds = it) })
        percent("Velocidad", "Speed", 0.4f..2f, 0.05f, { speed }, { copy(speed = it) })
    }

    val press = group("Al tocar", "On touch", Motion) {
        percent("Encogido al presionar", "Shrink on press", 0.8f..1f, read = { pressScale }, write = { copy(pressScale = it) })
        percent("Lo mismo en filas enteras", "The same in full rows", 0.9f..1f, read = { pressWide }, write = { copy(pressWide = it) })
        number("Rebote al soltar", "Bounce on release", 0.2f..1f, 0.05f, KnobUnit.Plain, { pressDamping }, { copy(pressDamping = it) })
        switch("Los íconos se mueven", "Icons move", read = { iconGestures }, write = { copy(iconGestures = it) })
    }

    val timing = group("Tiempos", "Timing", Motion) {
        millis("Cambio de color al presionar", "Colour change on press", 0f..400f, read = { quick }, write = { copy(quick = it) })
        millis("Cambio de elegido", "Selection change", 0f..600f, read = { short }, write = { copy(short = it) })
        millis("Cambio de tamaño", "Size change", 0f..800f, read = { medium }, write = { copy(medium = it) })
        millis("Llenado de barras y anillos", "Bars and rings filling", 0f..1500f, 50f, { long }, { copy(long = it) })
        number("Rebote de interruptores y pestañas", "Bounce of switches and tabs", 0.4f..1f, 0.05f, KnobUnit.Plain, { slideDamping }, { copy(slideDamping = it) })
        number("Fuerza de interruptores y pestañas", "Strength of switches and tabs", 100f..1200f, 50f, KnobUnit.Plain, { slideStiffness }, { copy(slideStiffness = it) })
        number("Rebote de lo que salta", "Bounce of what pops", 0.3f..1f, 0.05f, KnobUnit.Plain, { popDamping }, { copy(popDamping = it) })
        number("Fuerza de lo que salta", "Strength of what pops", 100f..1200f, 50f, KnobUnit.Plain, { popStiffness }, { copy(popStiffness = it) })
        number("Cuánto se corre una página para pasarla", "How far a page is pulled to turn it", 0.05f..0.5f, 0.01f, KnobUnit.Percent, { pagePull }, { copy(pagePull = it) })
        number("Fuerza con la que se posa una página", "Strength with which a page settles", 100f..1200f, 50f, KnobUnit.Plain, { pageStiffness }, { copy(pageStiffness = it) })
    }

    val entering = group("Entradas y cifras", "Entrances and figures", Motion) {
        millis("Espera entre filas", "Wait between rows", 0f..160f, 10f, { stagger }, { copy(stagger = it) })
        millis("Entrada de cada fila", "Entrance of each row", 0f..1000f, read = { enter }, write = { copy(enter = it) })
        millis("Dibujo de las gráficas", "Charts drawing themselves", 0f..1500f, 50f, { roll }, { copy(roll = it) })
        percent("Caída de las cifras (más, más lenta)", "Falling figures (more is slower)", 0.3f..3f, 0.05f, read = { dropPace }, write = { copy(dropPace = it) })
        millis("Entrada de una pantalla", "Screen entrance", 0f..600f, read = { screenEnter }, write = { copy(screenEnter = it) })
        millis("Espera a que esté montada", "Wait until it is built", 0f..400f, read = { screenSettle }, write = { copy(screenSettle = it) })
        millis("Salida de una pantalla", "Screen exit", 0f..600f, read = { screenExit }, write = { copy(screenExit = it) })
        dp("Recorrido de una pantalla", "Screen travel", 0f..80f, 2f, { screenShift }, { copy(screenShift = it) })
        millis("Espera del segundo deslizamiento", "Wait for the second swipe", 1000f..5000f, 100f, { leaveWait }, { copy(leaveWait = it) })
        dp("Recorrido que cuenta como deslizamiento", "Travel that counts as a swipe", 20f..80f, 2f, { leavePull }, { copy(leavePull = it) })
        dp("Lo que cede mientras tanto", "How much it gives meanwhile", 0f..40f, read = { leaveShift }, write = { copy(leaveShift = it) })
        millis("Vuelta de la rueda de espera", "Turn of the waiting wheel", 400f..2000f, 50f, { spinner }, { copy(spinner = it) })
        millis("Paso del brillo del deslizador", "Sweep of the slider’s shine", 600f..4000f, 100f, { shimmer }, { copy(shimmer = it) })
        millis("Espera entre brillos", "Wait between shines", 0f..2000f, 100f, { shimmerRest }, { copy(shimmerRest = it) })
        millis("Espera antes de celebrar un récord", "Wait before celebrating a record", 0f..1000f, 20f, { roarWait }, { copy(roarWait = it) })
        millis("Duración del rugido", "Length of the roar", 400f..3000f, 100f, { roar }, { copy(roar = it) })
    }

    val opening = group("Al abrir la app", "When the app opens", Motion) {
        choice(
            "El león", "The lion",
            listOf(Triple(OpeningStyle.Daily, "A diario", "Daily"), Triple(OpeningStyle.Short, "Corto", "Short"), Triple(OpeningStyle.Long, "Entero", "Whole")),
            { opening }, { copy(opening = it) }
        )
        percent("Paso", "Pace", 0.5f..2f, 0.05f, { openingPace }, { copy(openingPace = it) })
        millis("Espera a que Inicio esté montado", "Wait until Home is built", 0f..1000f, read = { openingSettle }, write = { copy(openingSettle = it) })
    }

    val titleSizes = group("Tamaños de títulos y cifras", "Title and figure sizes", Part({ it.type }, { t, v -> t.copy(type = v) })) {
        fun size(es: String, en: String, range: ClosedFloatingPointRange<Float>, read: TypeTokens.() -> Float, write: TypeTokens.(Float) -> TypeTokens) =
            number(es, en, range, 1f, KnobUnit.Sp, read, write)
        size("Reloj del descanso", "Rest clock", 72f..160f, { clock }, { copy(clock = it) })
        size("Celebración", "Celebration", 40f..96f, { celebration }, { copy(celebration = it) })
        size("Héroe", "Hero", 32f..72f, { hero }, { copy(hero = it) })
        size("Grande", "Display", 28f..60f, { display }, { copy(display = it) })
        size("Portada", "Headline", 24f..52f, { headline }, { copy(headline = it) })
        size("Cifra", "Figure", 22f..48f, { figure }, { copy(figure = it) })
        size("Cifra de tarjeta", "Card figure", 18f..40f, { tile }, { copy(tile = it) })
        size("Sección", "Section", 16f..36f, { section }, { copy(section = it) })
        size("Dato", "Stat", 14f..32f, { stat }, { copy(stat = it) })
    }

    val textSizes = group("Tamaños del texto", "Text sizes", Part({ it.type }, { t, v -> t.copy(type = v) })) {
        fun size(es: String, en: String, range: ClosedFloatingPointRange<Float>, read: TypeTokens.() -> Float, write: TypeTokens.(Float) -> TypeTokens) =
            number(es, en, range, 0.5f, KnobUnit.Sp, read, write)
        size("Pregunta", "Question", 14f..28f, { question }, { copy(question = it) })
        size("Título", "Title", 12f..24f, { title }, { copy(title = it) })
        size("Botón", "Button", 12f..22f, { button }, { copy(button = it) })
        size("Cuerpo", "Body", 11f..22f, { body }, { copy(body = it) })
        size("Control", "Control", 10f..20f, { control }, { copy(control = it) })
        size("Secundario", "Secondary", 10f..18f, { secondary }, { copy(secondary = it) })
        size("Pie", "Caption", 9f..18f, { caption }, { copy(caption = it) })
        size("Rótulo", "Label", 8f..16f, { label }, { copy(label = it) })
        size("Isla", "Island", 8f..14f, { nav }, { copy(nav = it) })
        size("Dentro de un dibujo", "Inside a drawing", 8f..14f, { micro }, { copy(micro = it) })
    }
}
