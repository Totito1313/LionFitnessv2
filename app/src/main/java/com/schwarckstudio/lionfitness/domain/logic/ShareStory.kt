package com.schwarckstudio.lionfitness.domain.logic

import kotlin.math.hypot
import kotlin.math.atan2
import com.schwarckstudio.lionfitness.util.inLanguage
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.serialization.Serializable

/** Con qué letra va un texto suelto. */
enum class StoryFont(private val es: String, private val en: String) {
    Poster("Cartel", "Poster"), Round("Redonda", "Rounded"), Thin("Fina", "Thin");

    val label: String get() = inLanguage(es, en)
}

enum class StoryAlign { Center, Start, End }

/**
 * Algo puesto en el lienzo: una pieza con datos, un texto, una figura o una foto. Todo va en partes del lienzo, así vale para cualquier
 * formato. [x] y [y] son su centro o, si está [pinned], su esquina de arriba a la izquierda: lo que se alinea a la izquierda no se mueve
 * al cambiar lo que dice.
 */
@Serializable
data class StoryItem(
    val id: Int,
    val piece: SharePiece? = null,
    val text: String? = null,
    /** El nombre de una de las figuras de la app. */
    val sticker: String? = null,
    /** La dirección de una foto del teléfono. */
    val photo: String? = null,
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val scale: Float = 1f,
    /** En grados. */
    val turn: Float = 0f,
    val pinned: Boolean = false,
    /** En hexadecimal; null, el que mejor se lee sobre el fondo. */
    val ink: String? = null,
    val font: StoryFont = StoryFont.Poster,
    /** El texto, sobre una caja de su color. */
    val boxed: Boolean = false,
    /** Hacia dónde se arrima un texto de varias líneas. */
    val align: StoryAlign = StoryAlign.Center
) {
    fun isIn(data: ShareData): Boolean = piece?.isIn(data) ?: (text != null || sticker != null || photo != null)
}

/** Dónde queda algo en un lienzo, ya medido: su centro, lo que mide con su tamaño puesto y cuánto está girado. */
data class StoryBox(val x: Float, val y: Float, val width: Float, val height: Float, val turn: Float) {
    /** Si [px], [py] cae dentro. Lo pequeño se agranda hasta [least], que un dedo no acierta en menos. */
    fun holds(px: Float, py: Float, least: Float): Boolean {
        val angle = Math.toRadians(-turn.toDouble())
        val dx = px - x
        val dy = py - y
        val across = dx * cos(angle) - dy * sin(angle)
        val along = dx * sin(angle) + dy * cos(angle)
        return abs(across) <= maxOf(width, least) / 2 && abs(along) <= maxOf(height, least) / 2
    }

    /** El rectángulo derecho que lo contiene: izquierda, arriba, derecha y abajo. */
    fun bounds(): List<Float> {
        val angle = Math.toRadians(turn.toDouble())
        val halfWidth = ((abs(width * cos(angle)) + abs(height * sin(angle))) / 2).toFloat()
        val halfHeight = ((abs(width * sin(angle)) + abs(height * cos(angle))) / 2).toFloat()
        return listOf(x - halfWidth, y - halfHeight, x + halfWidth, y + halfHeight)
    }
}

/** Dónde queda en un lienzo de [pageWidth] × [pageHeight] algo que mide [width] × [height] antes de ponerle su tamaño. */
fun StoryItem.boxOn(pageWidth: Float, pageHeight: Float, width: Float, height: Float): StoryBox {
    val across = width * scale
    val along = height * scale
    val left = x * pageWidth
    val top = y * pageHeight
    return if (pinned) StoryBox(left + across / 2, top + along / 2, across, along, turn) else StoryBox(left, top, across, along, turn)
}

/** Lo mismo, puesto por su centro: así se puede agrandar y girar sin que se vaya de sitio. */
fun StoryItem.centred(pageWidth: Float, pageHeight: Float, width: Float, height: Float): StoryItem =
    if (!pinned) this else boxOn(pageWidth, pageHeight, width, height).let { copy(x = it.x / pageWidth, y = it.y / pageHeight, pinned = false) }

/** Lo que un dedo le hace a algo al tirar de su esquina de [from] a [to]: crecer o menguar y girar, sin moverse de su centro. Va en los píxeles del lienzo. */
fun StoryBox.pulled(fromX: Float, fromY: Float, toX: Float, toY: Float): Pair<Float, Float> {
    val before = hypot(fromX - x, fromY - y)
    val after = hypot(toX - x, toY - y)
    if (before < 1f || after < 1f) return 1f to 0f
    val turned = Math.toDegrees((atan2(toY - y, toX - x) - atan2(fromY - y, fromX - x)).toDouble()).toFloat()
    return after / before to turned.wrapped()
}

/** La esquina de abajo a la derecha, ya girada: de ahí se tira. */
fun StoryBox.corner(): Pair<Float, Float> {
    val angle = Math.toRadians(turn.toDouble())
    return (x + width / 2 * cos(angle) - height / 2 * sin(angle)).toFloat() to (y + width / 2 * sin(angle) + height / 2 * cos(angle)).toFloat()
}

/** Lo acerca lo justo para que se vea al menos [least] de él por cada lado: soltado en un borde se podría volver a coger, pero no se sabría qué es. */
fun StoryItem.keptIn(pageWidth: Float, pageHeight: Float, width: Float, height: Float, least: Float): StoryItem {
    val (left, top, right, bottom) = boxOn(pageWidth, pageHeight, width, height).bounds()
    fun push(low: Float, high: Float, page: Float): Float {
        val need = minOf(least, high - low)
        return if (high < need) need - high else if (low > page - need) page - need - low else 0f
    }
    return copy(x = x + push(left, right, pageWidth) / pageWidth, y = y + push(top, bottom, pageHeight) / pageHeight)
}

private const val SMALLEST = 0.25f
private const val BIGGEST = 4f

/** Cerca del centro o de un ángulo recto, se queda en él. */
private const val NEAR = 0.014f
private const val NEAR_TURN = 4f

/** Movido, agrandado y girado, sin que el centro se salga del lienzo: lo que no se ve no se puede volver a coger. */
fun StoryItem.moved(dx: Float, dy: Float, zoom: Float = 1f, turn: Float = 0f): StoryItem =
    copy(x = (x + dx).coerceIn(0f, 1f), y = (y + dy).coerceIn(0f, 1f), scale = (scale * zoom).coerceIn(SMALLEST, BIGGEST), turn = (this.turn + turn).wrapped())

private fun Float.wrapped(): Float = ((this % 360f) + 540f) % 360f - 180f

/** Lo que se enseña mientras se arrastra: pegado a los centros y a los ángulos rectos cuando pasa cerca. */
fun StoryItem.snapped(): StoryItem {
    val right = (turn / 90f).roundToInt() * 90f
    return copy(x = if (abs(x - 0.5f) < NEAR) 0.5f else x, y = if (abs(y - 0.5f) < NEAR) 0.5f else y, turn = (if (abs(turn - right) < NEAR_TURN) right else turn).wrapped())
}

// Lo que se le puede hacer a lo que hay en el lienzo. La lista va de atrás adelante.

fun List<StoryItem>.nextId(): Int = (maxOfOrNull { it.id } ?: 0) + 1

fun List<StoryItem>.replaced(item: StoryItem): List<StoryItem> = map { if (it.id == item.id) item else it }

fun List<StoryItem>.without(id: Int): List<StoryItem> = filter { it.id != id }

/** Delante de todo o, si ya lo está, detrás. */
fun List<StoryItem>.flipped(id: Int): List<StoryItem> {
    val item = find { it.id == id } ?: return this
    return if (last().id == id) listOf(item) + without(id) else without(id) + item
}

/** Otro igual, un poco más abajo, y delante. */
fun List<StoryItem>.copied(id: Int): List<StoryItem> {
    val item = find { it.id == id } ?: return this
    return this + item.copy(id = nextId()).moved(COPY_STEP, COPY_STEP)
}

private const val COPY_STEP = 0.05f

/** Lo mismo en un lienzo de otro tamaño. Lo que se colocó solo se vuelve a colocar; lo que alguien movió se queda en su sitio. */
fun ShareLook.resized(size: ShareSize, data: ShareData): ShareLook {
    val layout = items?.let { placed -> StoryLayout.entries.find { it.arrange(data, this.size) == placed } }
    return copy(
        size = size, items = layout?.arrange(data, size) ?: items,
        // Una pegatina no lleva fondo, y al dejar de serlo lo recupera
        back = if (size.fits) ShareBack.Clear else if (this.size.fits && back == ShareBack.Clear) ShareBack.Accent else back
    )
}

/** Cómo se colocan solas las piezas. */
enum class StoryLayout(private val es: String, private val en: String) {
    Poster("Póster", "Poster"), Sheet("Lámina", "Print"), Figures("Cifras", "Figures");

    val label: String get() = inLanguage(es, en)

    /** Lo que mejor cuenta [data] en un lienzo de [size], cada cosa en su sitio. Las medidas son de un lienzo de [WIDTH] de ancho. */
    fun arrange(data: ShareData, size: ShareSize): List<StoryItem> {
        val height = heightOf(size)
        // En una publicación o en un cuadrado no cabe todo: menos cosas, y algo más pequeñas
        val isShort = height < SHORT
        val fit = if (isShort) 0.78f else 1f
        val top = if (isShort) MARGIN * 0.8f else maxOf(size.top * height * 0.8f, MARGIN)
        val end = height - maxOf(size.bottom * height * 0.4f, 20f) - BRAND
        val placed = mutableListOf<StoryItem>()
        fun put(piece: SharePiece, x: Float, y: Float, scale: Float = fit, pinned: Boolean = true) {
            if (piece.isIn(data) && placed.none { it.piece == piece }) placed += StoryItem(placed.nextId(), piece, x = x / WIDTH, y = y / height, scale = scale, pinned = pinned)
        }
        fun putLast(piece: SharePiece, x: Float = MARGIN) = put(piece, x, end - piece.tall * fit)
        val main = when (data.topic) {
            ShareTopic.Month -> SharePiece.Calendar
            ShareTopic.Exercise -> SharePiece.Strength
            ShareTopic.Muscles -> SharePiece.Sets
            ShareTopic.Ranks -> SharePiece.Ranking
            else -> SharePiece.Volume
        }
        val isRanks = data.topic == ShareTopic.Ranks
        val body = height * 0.86f / BODY
        when {
            this == Figures -> {
                put(SharePiece.Title, MARGIN, top)
                put(SharePiece.Figures, MARGIN, top + TITLE * fit, fit * 0.94f)
                if (!isShort) put(if (SharePiece.Exercises.isIn(data)) SharePiece.Exercises else main, MARGIN, top + (TITLE + 200f) * fit, fit * 0.94f)
            }
            // Los rangos se ven por los dos lados: van en medio y el resto se aparta
            isRanks -> {
                put(SharePiece.BodyRanks, if (isShort) WIDTH * 0.66f else WIDTH / 2, if (isShort) height * 0.52f else top + TITLE + 122f, 0.78f, pinned = false)
                put(SharePiece.Title, MARGIN, top)
                if (!isShort) putLast(SharePiece.Ranking) else putLast(SharePiece.Streak)
            }
            this == Poster || isShort -> {
                put(SharePiece.Body, WIDTH * 0.82f, height * (if (isShort) 0.72f else 0.69f), if (isShort) body * 1.2f else body, pinned = false)
                put(SharePiece.Title, MARGIN, top)
                put(SharePiece.Total, MARGIN, top + TITLE * fit)
                // En un cuadrado, debajo de la cifra solo cabe algo bajo
                if (!isShort) putLast(main) else if (this == Sheet || main == SharePiece.Sets) putLast(SharePiece.Sets) else if (height > WIDTH) putLast(main)
            }
            else -> {
                put(SharePiece.Body, WIDTH / 2, height * 0.5f, height * 0.58f / BODY, pinned = false)
                put(SharePiece.Title, MARGIN, top)
                put(SharePiece.Sets, WIDTH / 2, end - SharePiece.Sets.tall / 2, fit, pinned = false)
            }
        }
        // Un día de solo aeróbico no tiene cuerpo que enseñar ni kilos que comparar: que no quede medio lienzo vacío
        if (placed.none { it.piece == SharePiece.Body || it.piece == SharePiece.BodyRanks || it.piece == SharePiece.Figures }) {
            put(SharePiece.Total, MARGIN, top + TITLE * fit)
            put(SharePiece.Figures, MARGIN, top + (TITLE + 150f) * fit, fit * 0.94f)
        }
        return placed
    }

    /** Lo que ocupa de alto lo que se apoya abajo. */
    private val SharePiece.tall: Float
        get() = when (this) {
            SharePiece.Calendar -> 214f
            SharePiece.Ranking -> 208f
            SharePiece.Strength -> 164f
            SharePiece.Sets -> 92f
            SharePiece.Streak -> 80f
            else -> 122f
        }

    companion object {
        const val WIDTH = 360f

        /** Lo que mide el cuerpo de la cabeza a los pies a su tamaño. */
        const val BODY = 520f
        private const val MARGIN = 24f

        /** Por debajo de esto, un lienzo es corto. */
        private const val SHORT = 500f

        /** Lo que ocupan el título y la fecha. */
        private const val TITLE = 90f

        /** El sitio del nombre de la app, abajo. */
        private const val BRAND = 34f

        /** Una pegatina se arma en un lienzo de historia y luego se recorta. */
        fun heightOf(size: ShareSize): Float = if (size.fits) WIDTH * 16 / 9 else WIDTH * size.height / size.width
    }
}
