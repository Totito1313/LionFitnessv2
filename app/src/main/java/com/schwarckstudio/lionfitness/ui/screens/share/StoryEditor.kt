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
import com.schwarckstudio.lionfitness.domain.logic.flipped
import com.schwarckstudio.lionfitness.domain.logic.moved
import com.schwarckstudio.lionfitness.domain.logic.nextId
import com.schwarckstudio.lionfitness.domain.logic.replaced
import com.schwarckstudio.lionfitness.domain.logic.snapped
import com.schwarckstudio.lionfitness.domain.logic.without
import com.schwarckstudio.lionfitness.ui.components.share.ShareWidthPx

/** Lo que se puede hacer con lo que se comparte, sea quien sea el que lo guarde. */
class StoryActions(val onChange: (ShareLook) -> Unit, val onMark: () -> Unit, val onDrag: (ShareLook) -> Unit, val onKeep: () -> Unit)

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

    fun lift(id: Int) {
        val item = items.find { it.id == id } ?: return
        actions.onMark()
        free = centre(item)
        carried = id
        selected = id
        overTrash = false
    }

    /** [pan] va en píxeles de la pantalla. */
    fun carry(pan: Offset, zoom: Float = 1f, turn: Float = 0f, isOverTrash: Boolean) {
        val moved = (free ?: return).moved(pan.x / shown.width, pan.y / shown.height, zoom, turn)
        free = moved
        overTrash = isOverTrash
        actions.onDrag(look.copy(items = items.replaced(moved.snapped())))
    }

    fun drop() {
        if (overTrash) {
            actions.onDrag(look.copy(items = items.without(carried)))
            clear()
        }
        carried = NONE
        free = null
        overTrash = false
        actions.onKeep()
    }

    /** Lo que hay en [at], en píxeles de la pantalla: lo que está más adelante. */
    fun at(at: Offset, least: Float): StoryItem? = items.lastOrNull { boxOf(it)?.holds(at.x * scale, at.y * scale, least * scale) == true }

    /** Lo que ocupa lo que se ha puesto, en píxeles de la imagen: por ahí se recorta una pegatina. */
    fun bounds(): List<Float>? {
        val all = items.mapNotNull { boxOf(it)?.bounds() }.ifEmpty { return null }
        return listOf(all.minOf { it[0] }.coerceAtLeast(0f), all.minOf { it[1] }.coerceAtLeast(0f), all.maxOf { it[2] }.coerceAtMost(ShareWidthPx.toFloat()), all.maxOf { it[3] }.coerceAtMost(pageHeight))
    }

    companion object {
        const val NONE = 0
    }
}

/**
 * Todo lo que se hace con los dedos en el lienzo: tocar elige, arrastrar mueve, y con dos se agranda y se gira. El segundo dedo puede
 * caer fuera de lo que se mueve. [isTrash] dice si un punto está sobre la papelera.
 */
internal suspend fun PointerInputScope.editStory(editor: StoryEditor, least: Float, isTrash: (Offset) -> Boolean, onTap: (StoryItem?) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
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
            editor.carry(step, event.calculateZoom(), event.calculateRotation(), event.changes.size == 1 && isTrash(event.changes.first().position))
            event.changes.forEach { if (it.positionChanged()) it.consume() }
        }
    } while (event.changes.any { it.pressed })
    if (isMoving) editor.drop() else onTap(hit)
}
