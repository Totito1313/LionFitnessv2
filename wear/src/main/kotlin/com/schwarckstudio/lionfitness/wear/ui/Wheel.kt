package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.wear.R
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Una rueda de números. Lo que se ve ([travel]) corre sin saltos y el número cambia al pasar de una casilla a otra, con su toque.
 * Con el dedo manda lo que se ve y el número lo sigue; con el bisel manda el número y la rueda lo alcanza.
 */
@Stable
class WheelState(private val scope: CoroutineScope, private val onTick: () -> Unit, private val onEnd: () -> Unit, private val stiffness: Float = Spring.StiffnessMedium, private val clock: () -> Long = System::currentTimeMillis) {
    /** Casillas recorridas desde que se abrió, con decimales. */
    var travel by mutableFloatStateOf(0f)
        private set
    /** Las que ya se han pedido. */
    private var asked = 0
    private var askedAt = 0L
    private var origin: Int? = null
    private var least = Int.MIN_VALUE
    private var most = Int.MAX_VALUE
    private var moving: Job? = null
    private var isAtEnd = false
    internal var onTurn: (Int) -> Unit = {}
    /** Mientras corre, un toque la para; quieta, un toque es un toque. */
    internal var isMoving by mutableStateOf(false)
        private set

    /** Cuánto le falta a la casilla [position] para estar en el centro. */
    fun slip(position: Int): Float = position - (origin ?: position) - travel

    /** Dice en qué número está de verdad. Si lo cambió otro, como el contador de repeticiones, la rueda va hasta él. */
    internal suspend fun place(position: Int, lowest: Int, highest: Int = Int.MAX_VALUE) {
        val from = origin ?: position.also { origin = it }
        least = lowest - from
        most = if (highest == Int.MAX_VALUE) highest else highest - from
        if (position - from == asked) return
        // Lo recién pedido tarda un instante en llegar: no es que lo haya cambiado otro
        delay((askedAt + Arrives - clock()).coerceAtLeast(0))
        asked = position - from
        glide(asked.toFloat())
    }

    /** Las muescas del bisel. */
    fun turn(steps: Int) {
        val to = (asked + steps).coerceIn(least, most)
        if (to == asked) return end()
        ask(to)
        // Girando deprisa la rueda no se queda atrás más de una casilla
        travel = travel.coerceIn(to - 1.2f, to + 1.2f)
        glide(to.toFloat())
    }

    internal fun hold() {
        moving?.cancel()
        isMoving = false
        isAtEnd = false
    }

    internal fun drag(rows: Float) {
        // Pasado el final cede un poco y tira hacia atrás
        val to = travel + rows
        travel = if (to < least) (travel + rows * 0.3f).coerceAtLeast(least - 0.45f) else if (to > most) (travel + rows * 0.3f).coerceAtMost(most + 0.45f) else to
        follow()
    }

    internal fun release(rowsPerSecond: Float) {
        val to = (travel + (rowsPerSecond * Throw).coerceIn(-Farthest, Farthest)).roundToInt().coerceIn(least, most)
        glide(to.toFloat(), rowsPerSecond, leads = true)
    }

    private fun glide(to: Float, speed: Float = 0f, leads: Boolean = false) {
        moving?.cancel()
        isMoving = true
        moving = scope.launch {
            animate(travel, to, speed, spring(Spring.DampingRatioNoBouncy, if (abs(to - travel) > 1.5f) Spring.StiffnessLow else stiffness, 0.005f)) { value, _ ->
                travel = value
                if (leads) follow()
            }
            isMoving = false
        }
    }

    private fun follow() {
        ask(travel.roundToInt().coerceIn(least, most))
        if (travel < least - 0.1f || travel > most + 0.1f) end()
    }

    private fun ask(to: Int) {
        if (to == asked) return
        val steps = to - asked
        asked = to
        askedAt = clock()
        isAtEnd = false
        onTick()
        onTurn(steps)
    }

    private fun end() {
        if (isAtEnd) return
        isAtEnd = true
        onEnd()
    }

    private companion object {
        /** Cuánto sigue al soltarla, en segundos de la velocidad que llevaba. */
        const val Throw = 0.16f
        const val Farthest = 14f
        const val Arrives = 400L
    }
}

@Composable
fun rememberWheel(vararg keys: Any?, stiffness: Float = Spring.StiffnessMedium): WheelState {
    val scope = rememberCoroutineScope()
    val feel = LocalFeel.current
    return remember(*keys) { WheelState(scope, { feel?.tick() }, { feel?.limit() }, stiffness) }
}

private const val RowTall = 67

/** [label] da el texto de la casilla que está a tantas de la de ahora. La que va en color es la que mueve el bisel; tocarla la elige, y tocar un vecino va a él. */
@Composable
fun Wheel(
    state: WheelState, position: Int, lowest: Int, label: (Int) -> String, unit: String, name: String, isDialled: Boolean, look: Look, width: Int, onDial: () -> Unit, isCounted: Boolean = false, onTurn: (Int) -> Unit
) {
    val feel = LocalFeel.current
    val row = with(LocalDensity.current) { px(RowTall).toPx() }
    val dial by rememberUpdatedState(onDial)
    val turn by rememberUpdatedState(onTurn)
    val said = "$name, ${label(0)} $unit" + if (isCounted) ", ${stringResource(R.string.counted)}" else ""
    val beside = remember { mutableFloatStateOf(0f) }
    state.onTurn = { turn(it) }
    LaunchedEffect(state, position, lowest) { state.place(position, lowest) }
    Box(
        Modifier.width(px(width)).height(px(172)).draggable(
            rememberDraggableState { state.drag(-it / row) }, Orientation.Vertical, startDragImmediately = state.isMoving,
            onDragStarted = { dial(); state.hold() }, onDragStopped = { state.release(-it / row) }
        ).pointerInput(state) {
            detectTapGestures { at ->
                dial()
                if (at.y < size.height * 0.23f) state.turn(-1) else if (at.y > size.height * 0.77f) state.turn(1) else feel?.tap()
            }
        }.semantics(mergeDescendants = true) {
            contentDescription = said
            // Con TalkBack se cambia deslizando arriba y abajo
            progressBarRangeInfo = ProgressBarRangeInfo(0.5f, 0f..1f, 0)
            setProgress { target -> state.turn(if (target > 0.5f) 1 else -1); true }
        }, Alignment.Center
    ) {
        Box(Modifier.fillMaxWidth().height(px(98)).background(if (isDialled) look.accent else StrongVeil.compositeOver(look.deep), CircleShape))
        for (away in -2..2) {
            if (position + away < lowest) continue
            val text = label(away)
            Row(
                Modifier.clearAndSetSemantics { }.graphicsLayer {
                    val rows = away + state.slip(position)
                    val far = min(abs(rows), 1f)
                    val size = 1f - 0.57f * far - 0.2f * (abs(rows) - 1f).coerceIn(0f, 1f)
                    scaleX = size
                    scaleY = size
                    translationY = rows * row
                    // Lejos del centro no se ve la unidad: el número se corre a su sitio
                    translationX = beside.floatValue / 2 * far * size
                    alpha = if (abs(rows) >= 1.75f) 0f else (1f - 0.42f * far) * (1f - (abs(rows) - 1f).coerceAtLeast(0f) / 0.75f)
                }, Arrangement.spacedBy(px(7), Alignment.CenterHorizontally), Alignment.CenterVertically
            ) {
                Big(text, if (text.length > 5) 58 else 74)
                val gap = with(LocalDensity.current) { px(7).toPx() }
                Box(Modifier.onSizeChanged { beside.floatValue = it.width + gap }.graphicsLayer { alpha = (1f - abs(away + state.slip(position)) * 2.5f).coerceIn(0f, 1f) }) {
                    if (isCounted) Glyph(UiIcons.Watch, 34) else if (unit.isNotEmpty()) Say(unit, 23, Modifier.padding(top = px(26)))
                }
            }
        }
    }
}

/**
 * Un número en grande que rueda sin enseñar los vecinos hasta que se mueve: para cuando manda él solo. [size] es la letra, y [tall] lo que mide su casilla, en puntos del diseño. Lo mueve el
 * bisel; el dedo es de la página, que así se puede bajar desde cualquier sitio. Tocarlo hace [onTap]. [unitShown] apaga la unidad, para cuando el número se encoge.
 */
@Composable
fun BigWheel(
    state: WheelState, position: Int, lowest: Int, label: (Int) -> String, unit: String, name: String, size: Int, tall: Int, modifier: Modifier = Modifier, isCounted: Boolean = false, align: Alignment = Alignment.CenterStart,
    unitShown: () -> Float = { 1f }, onTap: () -> Unit = {}, onTurn: (Int) -> Unit
) {
    val row = with(LocalDensity.current) { px(tall).toPx() }
    val turn by rememberUpdatedState(onTurn)
    val tap by rememberUpdatedState(onTap)
    val said = "$name, ${label(0)} $unit" + if (isCounted) ", ${stringResource(R.string.counted)}" else ""
    val beside = remember { mutableFloatStateOf(0f) }
    val isCentered = align == Alignment.Center
    val gap = with(LocalDensity.current) { px(8).toPx() }
    state.onTurn = { turn(it) }
    LaunchedEffect(state, position, lowest) { state.place(position, lowest) }
    Box(
        modifier.height(px(tall)).pointerInput(state) { detectTapGestures { tap() } }.semantics(mergeDescendants = true) {
            contentDescription = said
            progressBarRangeInfo = ProgressBarRangeInfo(0.5f, 0f..1f, 0)
            setProgress { target -> state.turn(if (target > 0.5f) 1 else -1); true }
            onClick { tap(); true }
        }, align
    ) {
        for (away in -1..1) {
            if (position + away < lowest) continue
            val text = label(away)
            Row(
                Modifier.clearAndSetSemantics { }.graphicsLayer {
                    val rows = away + state.slip(position)
                    translationY = rows * row * 0.86f
                    // Sin su unidad, el número se corre al centro
                    translationX = if (isCentered) beside.floatValue / 2 * (1f - unitShown()) else 0f
                    alpha = (1f - abs(rows) * 1.25f).coerceIn(0f, 1f)
                    val shrunk = 1f - 0.16f * min(abs(rows), 1f)
                    scaleX = shrunk
                    scaleY = shrunk
                }, Arrangement.spacedBy(px(8)), Alignment.CenterVertically
            ) {
                Big(text, if (text.length > 5) size * 0.68f else if (text.length > 4) size * 0.8f else size)
                Box(Modifier.padding(top = px(size * 0.42f)).onSizeChanged { beside.floatValue = it.width + gap }.graphicsLayer { alpha = unitShown().coerceIn(0f, 1f) }) {
                    if (isCounted) Glyph(UiIcons.Watch, size * 0.24f) else if (unit.isNotEmpty()) Say(unit, maxOf(size * 0.2f, 26f))
                }
            }
        }
    }
}
