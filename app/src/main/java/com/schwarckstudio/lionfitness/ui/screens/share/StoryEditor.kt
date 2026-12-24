package com.schwarckstudio.lionfitness.ui.screens.share

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.unit.IntSize
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.StoryBox
import com.schwarckstudio.lionfitness.domain.logic.StoryItem
import com.schwarckstudio.lionfitness.domain.logic.StoryLayout
import com.schwarckstudio.lionfitness.domain.logic.boxOn
import com.schwarckstudio.lionfitness.domain.logic.centred
import com.schwarckstudio.lionfitness.domain.logic.copied
import com.schwarckstudio.lionfitness.domain.logic.corner
import com.schwarckstudio.lionfitness.domain.logic.flipped
import com.schwarckstudio.lionfitness.domain.logic.keptIn
import com.schwarckstudio.lionfitness.domain.logic.moved
import com.schwarckstudio.lionfitness.domain.logic.nextId
import com.schwarckstudio.lionfitness.domain.logic.pulled
import com.schwarckstudio.lionfitness.domain.logic.replaced
import com.schwarckstudio.lionfitness.domain.logic.snapped
import com.schwarckstudio.lionfitness.domain.logic.without
import com.schwarckstudio.lionfitness.ui.components.share.ShareWidthPx

/** Lo que se puede hacer con lo que se comparte, sea quien sea el que lo guarde. */
class StoryActions(val onChange: (ShareLook) -> Unit, val onMark: () -> Unit, val onDrag: (ShareLook) -> Unit, val onKeep: () -> Unit)

/** Lo que se nota en el dedo: coger algo, que se pegue al centro, entrar o salir de la papelera y quitarlo. */
enum class StoryFeel { Lift, Snap, OnBin, OffBin, Gone }

/**
 * El lienzo mientras se arma: qué hay elegido, qué se está moviendo y lo que mide cada cosa. Las medidas van en los píxeles de la
 * imagen, que tiene [ShareWidthPx] de ancho; [shown] es lo que ocupa en la pantalla.
 */
@Stable
class StoryEditor(private val actions: StoryActions) {
    var look by mutableStateOf(ShareLook())
        private set
    var items by mutableStateOf(emptyList<StoryItem>())
        private set

    var shown by mutableStateOf(IntSize.Zero)
    var selected by mutableIntStateOf(NONE)
        private set

    /** Lo que se lleva con el dedo, y si está sobre la papelera. */
    var carried by mutableIntStateOf(NONE)
        private set
    var overTrash by mutableStateOf(false)
        private set

    /** Cuántas cosas se han tirado: cada una hace que la papelera trague. */
    var thrown by mutableIntStateOf(0)
        private set

    /** Lo que se está girando y agrandando desde su esquina. */
    var isPulling by mutableStateOf(false)
        private set
    var onFeel: (StoryFeel) -> Unit = {}

    /** Acaba de salir de la hoja de abajo. */
    private var isNew = false

    /** La papelera solo cuenta si se va a ella: lo que ya estaba encima al cogerlo, o al soltar uno de los dos dedos, no se tira. */
    private var isArmed = false

    private val sizes = mutableStateMapOf<Int, IntSize>()
    private var free: StoryItem? = null

    val chosen: StoryItem? get() = items.find { it.id == selected }
    val isCarrying: Boolean get() = carried != NONE

    /** Cuántos píxeles de la imagen son uno de la pantalla. */
    val scale: Float get() = if (shown.width > 0) ShareWidthPx / shown.width.toFloat() else 1f
    private val pageHeight: Float get() = ShareWidthPx * StoryLayout.heightOf(look.size) / StoryLayout.WIDTH

    fun show(look: ShareLook, data: ShareData) {
        this.look = look
        items = look.itemsOf(data)
        if (items.none { it.id == selected }) selected = NONE
    }

    fun measured(id: Int, size: IntSize) {
        if (sizes[id] != size) sizes[id] = size
    }

    /** Dónde queda en la imagen. Null si aún no se ha medido. */
    fun boxOf(item: StoryItem): StoryBox? = sizes[item.id]?.let { item.boxOn(ShareWidthPx.toFloat(), pageHeight, it.width.toFloat(), it.height.toFloat()) }

    fun select(id: Int) {
        selected = id
    }

    fun clear() = select(NONE)

    private fun save(items: List<StoryItem>) = actions.onChange(look.copy(items = items))

    /** Lo pone en el centro o, si se dice, donde se suelta. */
    fun add(item: StoryItem, x: Float = 0.5f, y: Float = 0.45f): Int {
        val id = items.nextId()
        save(items + item.copy(id = id, x = x, y = y))
        selected = id
        return id
    }

    fun change(id: Int, change: (StoryItem) -> StoryItem) {
        val item = items.find { it.id == id } ?: return
        save(items.replaced(change(item)))
    }

    fun zoom(by: Float) = change(selected) { centre(it).moved(0f, 0f, zoom = by) }
    fun flip() = save(items.flipped(selected))
    fun copy() = save(items.copied(selected).also { selected = it.last().id })

    fun remove(id: Int = selected) {
        save(items.without(id))
        clear()
    }

    private fun centre(item: StoryItem): StoryItem = sizes[item.id]?.let { item.centred(ShareWidthPx.toFloat(), pageHeight, it.width.toFloat(), it.height.toFloat()) } ?: item

    // Llevar algo con el dedo

    /** Con [isNew], acaba de salir de la hoja: ponerlo y llevarlo se deshacen de una vez. */
    fun lift(id: Int, isNew: Boolean = false) {
        val item = items.find { it.id == id } ?: return
        if (!isNew) actions.onMark()
        this.isNew = isNew
        isArmed = false
        free = centre(item)
        carried = id
        selected = id
        overTrash = false
        onFeel(StoryFeel.Lift)
    }

    /** [pan] va en píxeles de la pantalla. Con dos dedos se agranda y se gira: ahí no se tira nada. */
    fun carry(pan: Offset, zoom: Float = 1f, turn: Float = 0f, isOverTrash: Boolean, fingers: Int = 1) {
        val before = free ?: return
        val moved = before.moved(pan.x / shown.width, pan.y / shown.height, zoom, turn)
        free = moved
        if (fingers > 1) isArmed = false else if (!isOverTrash) isArmed = true
        if (!isOverTrash) isNew = false
        val isOver = isOverTrash && isArmed
        if (isOver != overTrash) onFeel(if (isOver) StoryFeel.OnBin else StoryFeel.OffBin)
        overTrash = isOver
        val snapped = moved.snapped()
        if (!isOver && snapped.sticks(moved) && !before.snapped().sticks(before)) onFeel(StoryFeel.Snap)
        actions.onDrag(look.copy(items = items.replaced(snapped)))
    }

    /** Si se ha pegado a algo: al centro o a un ángulo recto. */
    private fun StoryItem.sticks(loose: StoryItem) = x != loose.x || y != loose.y || turn != loose.turn

    fun drop() {
        val item = items.find { it.id == carried }
        if (overTrash) {
            actions.onDrag(look.copy(items = items.without(carried)))
            clear()
            thrown++
            onFeel(StoryFeel.Gone)
        } else if (item != null) {
            // Soltarlo sin haberlo sacado de abajo es como tocarlo: va a un sitio donde se vea
            val kept = if (isNew) item.copy(x = 0.5f, y = 0.45f) else kept(item)
            if (kept != item) actions.onDrag(look.copy(items = items.replaced(kept)))
        }
        end()
    }

    private fun kept(item: StoryItem): StoryItem = sizes[item.id]?.let { item.keptIn(ShareWidthPx.toFloat(), pageHeight, it.width.toFloat(), it.height.toFloat(), LEAST_SEEN) } ?: item

    private fun end() {
        carried = NONE
        free = null
        overTrash = false
        isNew = false
        isPulling = false
        actions.onKeep()
    }

    // Girar y agrandar con un solo dedo, desde la esquina

    /** De dónde se tira de lo elegido, en píxeles de la pantalla. Nunca queda fuera del lienzo, aunque su esquina sí. */
    fun handle(inset: Float): Offset? {
        if (isCarrying) return null
        val (x, y) = chosen?.let(::boxOf)?.corner() ?: return null
        return Offset((x / scale).coerceIn(inset, shown.width - inset), (y / scale).coerceIn(inset, shown.height - inset))
    }

    fun grabCorner() {
        actions.onMark()
        free = chosen?.let(::centre)
        isPulling = true
        onFeel(StoryFeel.Lift)
    }

    fun pullCorner(from: Offset, to: Offset) {
        val item = free ?: return
        val box = boxOf(item) ?: return
        val (zoom, turn) = box.pulled(from.x * scale, from.y * scale, to.x * scale, to.y * scale)
        val pulled = item.moved(0f, 0f, zoom, turn)
        free = pulled
        actions.onDrag(look.copy(items = items.replaced(pulled.snapped())))
    }

    fun dropCorner() = end()

    /** Lo que hay en [at], en píxeles de la pantalla: lo que está más adelante. */
    fun at(at: Offset, least: Float): StoryItem? = items.lastOrNull { boxOf(it)?.holds(at.x * scale, at.y * scale, least * scale) == true }

    /** Lo que ocupa lo que se ha puesto, en píxeles de la imagen: por ahí se recorta una pegatina. */
    fun bounds(): List<Float>? {
        val all = items.mapNotNull { boxOf(it)?.bounds() }.ifEmpty { return null }
        return listOf(all.minOf { it[0] }.coerceAtLeast(0f), all.minOf { it[1] }.coerceAtLeast(0f), all.maxOf { it[2] }.coerceAtMost(ShareWidthPx.toFloat()), all.maxOf { it[3] }.coerceAtMost(pageHeight))
    }

    companion object {
        const val NONE = 0

        /** Lo que se tiene que ver de algo para saber qué es, en píxeles de la imagen. */
        private const val LEAST_SEEN = 200f
    }
}

/**
 * Todo lo que se hace con los dedos en el lienzo: tocar elige, arrastrar mueve, y con dos, o con uno desde la esquina de lo elegido, se
 * agranda y se gira. El segundo dedo puede caer fuera de lo que se mueve. [isTrash] dice si un punto está sobre la papelera.
 */
internal suspend fun PointerInputScope.editStory(editor: StoryEditor, least: Float, isTrash: (Offset) -> Boolean, onTap: (StoryItem?) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
    val corner = editor.handle(least / 2)
    if (corner != null && (down.position - corner).getDistance() < least * 0.7f) {
        var at = down.position
        var isPulling = false
        do {
            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
            if (!isPulling && (change.position - down.position).getDistance() > viewConfiguration.touchSlop / 2) {
                editor.grabCorner()
                isPulling = true
            }
            if (isPulling) editor.pullCorner(at, change.position)
            if (isPulling) at = change.position
            change.consume()
        } while (change.pressed)
        if (isPulling) editor.dropCorner()
        return@awaitEachGesture
    }
    val hit = editor.at(down.position, least)
    var pan = Offset.Zero
    var isMoving = false
    do {
        val event = awaitPointerEvent()
        if (event.changes.any { it.isConsumed }) break
        val step = event.calculatePan()
        pan += step
        if (!isMoving && (pan.getDistance() > viewConfiguration.touchSlop || event.changes.size > 1)) {
            // Con dos dedos sobre el vacío se mueve lo que ya estaba elegido
            val target = hit?.id ?: editor.selected.takeIf { event.changes.size > 1 } ?: StoryEditor.NONE
            if (target != StoryEditor.NONE) {
                editor.lift(target)
                isMoving = true
            } else if (event.changes.size == 1) return@awaitEachGesture
        }
        if (isMoving) {
            editor.carry(step, event.calculateZoom(), event.calculateRotation(), event.changes.size == 1 && isTrash(event.changes.first().position), event.changes.size)
            event.changes.forEach { if (it.positionChanged()) it.consume() }
        }
    } while (event.changes.any { it.pressed })
    if (isMoving) editor.drop() else onTap(hit)
}
