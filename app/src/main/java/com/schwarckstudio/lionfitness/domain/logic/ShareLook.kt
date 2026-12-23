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

/** Cómo se colocan las piezas. */
enum class ShareStyle(private val es: String, private val en: String) {
    Cards("Tarjetas", "Cards"), Poster("Póster", "Poster"), Centered("Centrado", "Centred");

    val label: String get() = inLanguage(es, en)
}

/** Lo que hay detrás. */
enum class ShareBack(private val es: String, private val en: String) {
    Night("Noche", "Night"), Paper("Papel", "Paper"), Accent("Color", "Colour"), Gradient("Degradado", "Gradient"), Photo("Foto", "Photo"), Clear("Sin fondo", "None");

    val label: String get() = inLanguage(es, en)
}

/** Lo más grande que se escribe; si no cabe, encoge. */
enum class ShareScale(private val es: String, private val en: String, val most: Float) {
    Small("Pequeño", "Small", 0.9f), Medium("Mediano", "Medium", 1.25f), Large("Grande", "Large", 1.6f);

    val label: String get() = inLanguage(es, en)
}

/** Cómo quiere cada quien sus tarjetas de un tema. Lo que falte o ya no exista vuelve a lo de fábrica. */
@Serializable
data class ShareLook(
    val size: ShareSize = ShareSize.Story,
    val style: ShareStyle = ShareStyle.Cards,
    val back: ShareBack = ShareBack.Night,
    /** En hexadecimal; null, el acento de la app. */
    val accent: String? = null,
    val scale: ShareScale = ShareScale.Medium,
    /** Sobre una foto o sin fondo, la letra oscura en vez de clara. */
    val darkInk: Boolean = false,
    /** Las piezas en su orden; null, las del tema. */
    private val pieces: List<String>? = null,
    /** Con el nombre de quien la comparte. */
    val named: Boolean = false,
    /** Con qué se compara el volumen; null, con lo que mejor lo diga. */
    val thing: HeavyThing? = null
) {
    fun piecesOf(topic: ShareTopic): List<SharePiece> =
        pieces?.mapNotNull { name -> SharePiece.entries.find { it.name == name } }?.distinct() ?: topic.pieces

    fun with(pieces: List<SharePiece>): ShareLook = copy(pieces = pieces.map { it.name })

    fun write(): String = Format.encodeToString(this)

    companion object {
        private val Format = Json { ignoreUnknownKeys = true; coerceInputValues = true }

        fun read(saved: String?): ShareLook = saved?.let { runCatching { Format.decodeFromString<ShareLook>(it) }.getOrNull() } ?: ShareLook()
    }
}
