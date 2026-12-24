package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Dónde va a acabar la imagen. [width] y [height] son su proporción; una pegatina mide lo que ocupe. Los márgenes, en partes del alto. */
enum class ShareSize(private val es: String, private val en: String, val width: Int, val height: Int, val top: Float = 0f, val bottom: Float = 0f) {
    // Arriba y abajo, las apps ponen su barra y sus botones encima
    Story("Historia", "Story", 9, 16, top = 0.13f, bottom = 0.13f),
    Reel("Reel", "Reel", 9, 16, top = 0.14f, bottom = 0.32f),
    Post("Publicación", "Post", 4, 5),
    Square("Cuadrado", "Square", 1, 1),
    Sticker("Pegatina", "Sticker", 1, 0);

    val label: String get() = inLanguage(es, en)
    val fits: Boolean get() = height == 0
}

/** Lo que hay detrás. */
enum class ShareBack(private val es: String, private val en: String) {
    Night("Noche", "Night"), Paper("Papel", "Paper"), Accent("Color", "Colour"), Gradient("Degradado", "Gradient"), Photo("Foto", "Photo"), Clear("Sin fondo", "None");

    val label: String get() = inLanguage(es, en)
}

/**
 * Cómo quiere cada quien lo que comparte de un tema. Lo que falte o ya no exista vuelve a lo de fábrica. Los textos y las fotos que se
 * ponen un día no se guardan para el siguiente: [kept].
 */
@Serializable
data class ShareLook(
    val size: ShareSize = ShareSize.Story,
    val back: ShareBack = ShareBack.Accent,
    /** En hexadecimal; null, el color de lo que se cuenta: el de la rutina. */
    val accent: String? = null,
    /** Sobre una foto o sin fondo, la letra oscura en vez de clara. */
    val darkInk: Boolean = false,
    /** Con qué se compara el volumen; null, con lo que mejor lo diga. */
    val thing: HeavyThing? = null,
    /** Qué kilos se comparan. */
    val span: CompareSpan = CompareSpan.This,
    /** Lo que hay en el lienzo, de atrás adelante; null, el cartel de fábrica. */
    val items: List<StoryItem>? = null
) {
    /** Lo que hay puesto y se puede enseñar con estos datos. */
    fun itemsOf(data: ShareData): List<StoryItem> = (items ?: StoryLayout.Poster.arrange(data, size)).filter { it.isIn(data) }

    /** Lo que vale para la próxima vez. */
    fun kept(): ShareLook = copy(items = items?.filter { it.piece != null || it.sticker != null }, back = if (back == ShareBack.Photo) ShareBack.Accent else back)

    fun write(): String = Format.encodeToString(this)

    companion object {
        private val Format = Json { ignoreUnknownKeys = true; coerceInputValues = true }

        fun read(saved: String?): ShareLook = saved?.let { runCatching { Format.decodeFromString<ShareLook>(it) }.getOrNull() } ?: ShareLook()
    }
}
