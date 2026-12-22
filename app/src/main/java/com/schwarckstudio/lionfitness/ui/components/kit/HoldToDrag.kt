package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.positionChange
import sh.calvin.reorderable.DragGestureDetector

/**
 * Mantener pulsado levanta la pieza y desde ahí se arrastra; soltarla sin moverla llama a [onHeld]. Lo que hay dentro
 * sigue respondiendo a un toque: solo deja de hacerlo cuando la pieza ya está levantada.
 */
class HoldToDrag(private val onHeld: () -> Unit) : DragGestureDetector {
    override suspend fun PointerInputScope.detect(
        onDragStart: (Offset) -> Unit,
        onDragEnd: () -> Unit,
        onDragCancel: () -> Unit,
        onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit
    ) = awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        // Null es que se acabó el tiempo con el dedo quieto. Otro gesto que se lo quede (desplazar, una gráfica) lo corta
        val broken = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Final)
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null || !change.pressed || event.changes.size > 1) break
                // El toque inicial lo consume cualquier botón de dentro, y eso no es quedarse el gesto
                if (change.previousPressed && change.isConsumed) break
                if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) break
            }
            true
        }
        if (broken != null) return@awaitEachGesture

        onDragStart(down.position)
        // La pieza va con el dedo: lo recorrido se suma, porque su posición dentro de ella casi no cambia
        var travelled = Offset.Zero
        var moved = false
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
            if (change == null) {
                onDragCancel()
                break
            }
            val amount = change.positionChange()
            // Se consume antes de que llegue a lo de dentro: soltar no debe tocarlo
            change.consume()
            if (!change.pressed) {
                onDragEnd()
                if (!moved) onHeld()
                break
            }
            travelled += amount
            if (travelled.getDistance() > viewConfiguration.touchSlop) moved = true
            if (amount != Offset.Zero) onDrag(change, amount)
        }
    }
}
