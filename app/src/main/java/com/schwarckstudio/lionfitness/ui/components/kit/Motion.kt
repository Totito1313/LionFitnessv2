package com.schwarckstudio.lionfitness.ui.components.kit

import android.os.Build
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.schwarckstudio.lionfitness.domain.logic.ROAR_STEP
import com.schwarckstudio.lionfitness.domain.logic.roarWave
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalHapticFeedbackEnabled
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Un dibujo con muchos trazos que casi nunca cambia: se traza una vez y al desplazar o al animar lo de alrededor solo se mueve. No es para lo
 * que se anima por dentro.
 */
fun Modifier.drawnOnce(): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }

/** La curva de la app: sale rápido y frena suave. */
val LionEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * De 0 a 1 la primera vez que algo aparece, para que una gráfica se dibuje sola. Solo esa vez: al volver a la pantalla o al bajar por
 * una lista ya está hecha. Sin animaciones, entera desde el principio.
 */
@Composable
fun rememberReveal(): State<Float> {
    val moves = LocalMotionEnabled.current
    var isShown by rememberSaveable { mutableStateOf(!moves) }
    LaunchedEffect(Unit) { isShown = true }
    return animateFloatAsState(if (isShown) 1f else 0f, tween(if (moves) LionTheme.tokens.motion.roll else 0, easing = LionEasing), label = "reveal")
}

/** Cada vibración tiene el nombre de lo que cuenta, no el de cómo suena. Con la vibración apagada en Ajustes, ninguna. */
class LionHaptics internal constructor(private val view: View, private val enabled: Boolean) {
    /** Cambiar de pestaña, elegir en una lista. */
    fun tick() = play(HapticFeedbackConstants.CLOCK_TICK)

    /** Un botón. */
    fun tap() = play(HapticFeedbackConstants.VIRTUAL_KEY)

    /** Un paso de un deslizador o de un contador. */
    fun step() = play(HapticFeedbackConstants.CLOCK_TICK, since34 = HapticFeedbackConstants.SEGMENT_TICK)

    /** Una cifra que toca el suelo, más sorda cuanto más pesa. */
    fun lands(weight: Float) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !effect(VibrationEffect.Composition.PRIMITIVE_THUD to (0.2f + 0.5f * weight).coerceIn(0f, 1f))) roll()
    }

    /** Muchos seguidos y suaves: una rueda que pasa números, un dígito que cambia. */
    fun roll() = play(HapticFeedbackConstants.CLOCK_TICK, since34 = HapticFeedbackConstants.SEGMENT_FREQUENT_TICK)

    fun toggle(on: Boolean) = play(
        HapticFeedbackConstants.VIRTUAL_KEY, since34 = if (on) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.TOGGLE_OFF
    )

    /** Cruzar el punto desde el que soltar confirma. */
    fun threshold() = play(HapticFeedbackConstants.GESTURE_START, since34 = HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE)

    /** Algo quedó hecho: una serie, un entrenamiento. */
    fun confirm() = play(HapticFeedbackConstants.CONFIRM)

    /** Una serie hecha: dos golpes secos, que se notan con la mano cansada. */
    fun setDone() {
        if (enabled && !effect(VibrationEffect.Composition.PRIMITIVE_CLICK to 0.9f, VibrationEffect.Composition.PRIMITIVE_TICK to 0.7f)) confirm()
    }

    /** El ejercicio entero: tres que suben. */
    fun exerciseDone() {
        if (!enabled) return
        val done = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && effect(
            VibrationEffect.Composition.PRIMITIVE_TICK to 0.5f, VibrationEffect.Composition.PRIMITIVE_CLICK to 0.8f, VibrationEffect.Composition.PRIMITIVE_THUD to 1f
        )
        if (!done) waves(longArrayOf(0, 25, 60, 35, 60, 60), intArrayOf(0, 90, 0, 160, 0, 255))
    }

    /** El entreno terminado: toma carrera, golpea y se apaga. */
    fun workoutDone() {
        if (!enabled) return
        val done = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && effect(
            VibrationEffect.Composition.PRIMITIVE_QUICK_RISE to 0.8f, VibrationEffect.Composition.PRIMITIVE_THUD to 1f, VibrationEffect.Composition.PRIMITIVE_CLICK to 0.7f, VibrationEffect.Composition.PRIMITIVE_TICK to 0.4f
        )
        if (!done) waves(longArrayOf(0, 70, 30, 90, 80, 40, 80, 25), intArrayOf(0, 120, 0, 255, 0, 150, 0, 80))
    }

    /** Un récord: ruge. Es la única vibración larga de la app. */
    fun roar() {
        if (!enabled) return
        val wave = roarWave()
        if (vibrator?.hasAmplitudeControl() == true) vibrate(VibrationEffect.createWaveform(LongArray(wave.size) { ROAR_STEP }, wave, -1))
        else waves(longArrayOf(0, 60, 40, 90, 30, 260, 50, 120), intArrayOf(0, 255, 0, 255, 0, 255, 0, 255))
    }

    /** Algo no se pudo: falta un dato. */
    fun reject() = play(HapticFeedbackConstants.REJECT)

    /** Mantener pulsado: va subiendo con [strength], de 0 a 1. */
    fun fill(strength: Float) {
        if (enabled && !effect(VibrationEffect.Composition.PRIMITIVE_TICK to (0.2f + 0.8f * strength).coerceIn(0f, 1f))) step()
    }

    /** Algo se borró: un golpe sordo que se apaga. No se confunde con [confirm]. */
    fun delete() {
        if (!enabled) return
        val done = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && effect(
            VibrationEffect.Composition.PRIMITIVE_THUD to 1f, VibrationEffect.Composition.PRIMITIVE_QUICK_FALL to 0.9f, VibrationEffect.Composition.PRIMITIVE_LOW_TICK to 0.6f
        )
        if (done) return
        val vibrator = vibrator ?: return reject()
        vibrate(
            if (vibrator.hasAmplitudeControl()) VibrationEffect.createWaveform(longArrayOf(0, 45, 55, 70, 40, 30), intArrayOf(0, 255, 0, 170, 0, 80), -1)
            else VibrationEffect.createWaveform(longArrayOf(0, 60, 60, 90), -1)
        )
    }

    /** Golpes con su fuerza, para los teléfonos que no conocen los de fábrica. Sin control de fuerza, al menos el ritmo. */
    private fun waves(timings: LongArray, strengths: IntArray) {
        val vibrator = vibrator ?: return confirm()
        vibrate(if (vibrator.hasAmplitudeControl()) VibrationEffect.createWaveform(timings, strengths, -1) else VibrationEffect.createWaveform(timings, -1))
    }

    private val vibrator by lazy { view.context.getSystemService(Vibrator::class.java)?.takeIf { it.hasVibrator() } }

    /** Los golpes de [steps] seguidos, cada uno con su fuerza. `false` si el teléfono no sabe hacerlos. */
    private fun effect(vararg steps: Pair<Int, Float>): Boolean {
        val vibrator = vibrator ?: return false
        if (!vibrator.areAllPrimitivesSupported(*steps.map { it.first }.toIntArray())) return false
        val composition = VibrationEffect.startComposition()
        steps.forEachIndexed { index, (primitive, strength) -> composition.addPrimitive(primitive, strength, if (index == 0) 0 else 40) }
        vibrate(composition.compose())
        return true
    }

    /** Como respuesta al dedo: con las vibraciones táctiles del teléfono apagadas, no suena. */
    private fun vibrate(effect: VibrationEffect) {
        if (Build.VERSION.SDK_INT >= 33) vibrator?.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
        else vibrator?.vibrate(effect)
    }

    private fun play(constant: Int, since34: Int = constant) {
        if (enabled) view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 34) since34 else constant)
    }
}

@Composable
fun rememberLionHaptics(): LionHaptics {
    val view = LocalView.current
    val enabled = LocalHapticFeedbackEnabled.current
    return remember(view, enabled) { LionHaptics(view, enabled) }
}

/** La respuesta al dedo. A una pieza grande le basta un [scale] más cercano a 1. */
@Composable
fun Modifier.pressBounce(source: InteractionSource, scale: Float = LionTheme.tokens.motion.pressScale): Modifier {
    if (!LocalMotionEnabled.current) return this
    val pressed by source.collectIsPressedAsState()
    val current by animateFloatAsState(if (pressed) scale else 1f, spring(LionTheme.tokens.motion.pressDamping, Spring.StiffnessMedium), label = "press")
    return graphicsLayer {
        scaleX = current
        scaleY = current
    }
}

/** Lo que se toca: rebota y vibra; con [onLongClick], también responde al mantenerlo pulsado. La onda de Material ([indication]) solo la llevan los íconos de la barra. */
@Composable
fun Modifier.pressable(
    onClick: () -> Unit,
    enabled: Boolean = true,
    scaleDown: Float = LionTheme.tokens.motion.pressScale,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    source: MutableInteractionSource = remember { MutableInteractionSource() },
    indication: Indication? = null,
    haptic: (LionHaptics.() -> Unit)? = { tick() },
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null
): Modifier {
    val haptics = rememberLionHaptics()
    val click = {
        haptic?.invoke(haptics)
        onClick()
    }
    val bounce = pressBounce(source, scaleDown)
    return if (onLongClick == null) bounce.clickable(source, indication, enabled = enabled, role = role, onClickLabel = onClickLabel, onClick = click)
    else bounce.combinedClickable(
        source, indication, enabled = enabled, role = role, onClickLabel = onClickLabel, onLongClickLabel = onLongClickLabel, onLongClick = onLongClick, onClick = click
    )
}

/** Lo que hace un ícono al tocar el botón que lo lleva; [dx] y [dy], hacia dónde se asoma. */
enum class IconGesture(internal val dx: Float = 0f, internal val dy: Float = 0f, internal val millis: Int = 360) {
    Spin(millis = 560), Shake(millis = 460), Pulse, Right(dx = 1f), Left(dx = -1f), Up(dy = -1f), Down(dy = 1f)
}

/** Un reloj se sacude, una flecha se asoma hacia donde apunta; sin nada mejor, late. */
fun gestureFor(icon: ImageVector): IconGesture = when (icon) {
    UiIcons.Repeat, UiIcons.Undo, UiIcons.History -> IconGesture.Spin
    UiIcons.Trash, UiIcons.Bell, UiIcons.Lock, UiIcons.Timer -> IconGesture.Shake
    UiIcons.Play, UiIcons.Skip, UiIcons.ChevronRight -> IconGesture.Right
    UiIcons.Back -> IconGesture.Left
    UiIcons.Share -> IconGesture.Up
    UiIcons.Save, UiIcons.ChevronDown -> IconGesture.Down
    else -> IconGesture.Pulse
}

/** Mueve el ícono con cada toque del botón que lo contiene, que comparte su [source]. */
@Composable
fun Modifier.iconGesture(source: InteractionSource, icon: ImageVector): Modifier {
    if (!LocalMotionEnabled.current || !LionTheme.tokens.motion.iconGestures) return this
    val gesture = gestureFor(icon)
    val progress = remember { Animatable(1f) }
    LaunchedEffect(source, gesture) {
        var running: Job? = null
        source.interactions.collect {
            if (it !is PressInteraction.Press) return@collect
            running?.cancel()
            running = launch {
                progress.snapTo(0f)
                progress.animateTo(1f, tween(gesture.millis, easing = LinearEasing))
            }
        }
    }
    return graphicsLayer {
        val p = progress.value
        if (p >= 1f) return@graphicsLayer
        val wave = sin(p * PI.toFloat())
        when (gesture) {
            IconGesture.Spin -> rotationZ = 360f * LionEasing.transform(p)
            IconGesture.Shake -> rotationZ = sin(p * 4f * PI.toFloat()) * 16f * (1f - p)
            IconGesture.Pulse -> {
                val s = 1f + 0.24f * wave * (1f - 0.35f * p)
                scaleX = s
                scaleY = s
            }
            else -> {
                translationX = gesture.dx * 4.dp.toPx() * wave
                translationY = gesture.dy * 4.dp.toPx() * wave
            }
        }
    }
}

/** Lo que solo se anima la primera vez que se ve con la app abierta. */
internal object MotionSession {
    private val seen = mutableSetOf<String>()
    fun firstTime(key: String): Boolean = seen.add(key)
}

/**
 * El reparto de turnos de una cascada. Solo da turno en el primer instante: una fila que sale al desplazar la lista no
 * se anima. Sus campos no son `State` a propósito, para que pedir turno no recomponga a las demás.
 */
@Stable
class Stagger internal constructor(private val active: Boolean, private val stepMillis: Int) {
    private var startedAt = SystemClock.uptimeMillis()
    private var claimed = 0
    internal var round = 0
        private set

    internal fun claim(): Int = if (active && elapsed() < 900) claimed++.coerceAtMost(12) else -1
    private var isSeen = false

    /**
     * Espera el turno [order], contado desde que la pantalla ya se ha pintado: montarla puede costar más que la propia cascada, y
     * contando desde antes se descubriría ya terminada.
     */
    internal suspend fun awaitTurn(order: Int) {
        repeat(2) { withFrameNanos { } }
        if (!isSeen) {
            isSeen = true
            startedAt = SystemClock.uptimeMillis()
        }
        delay((order * stepMillis - elapsed()).coerceAtLeast(0))
    }

    internal fun restart() {
        isSeen = false
        startedAt = SystemClock.uptimeMillis()
        claimed = 0
        round++
    }

    private fun elapsed() = SystemClock.uptimeMillis() - startedAt
}

/** Vuelve a empezar cuando cambia [key]: otro filtro, otra búsqueda. */
@Composable
fun rememberStagger(key: Any? = null, active: Boolean = true, stepMillis: Int = LionTheme.tokens.motion.stagger): Stagger {
    val stagger = remember { Stagger(active, stepMillis) }
    val last = remember { arrayOf(key) }
    if (last[0] != key) {
        last[0] = key
        stagger.restart()
    }
    return stagger
}

/**
 * Le da a lo que contiene [room] más por cada lado sin ocupar más sitio; lo de dentro lleva ese mismo margen. Una capa con transparencia
 * recorta a su tamaño: sin este aire, lo que se sale de su hueco (una sombra, una fila hasta el borde) se vería cortado mientras aparece.
 */
fun Modifier.airy(room: Dp): Modifier = layout { measurable, constraints ->
    val extra = room.roundToPx()
    val placed = measurable.measure(constraints.offset(extra * 2, extra * 2))
    layout((placed.width - extra * 2).coerceAtLeast(0), (placed.height - extra * 2).coerceAtLeast(0)) { placed.place(-extra, -extra) }
}

/** La pieza aparece mientras llega a su sitio desde [offsetY]: las filas de una lista caen; las tarjetas de Inicio suben. */
@Composable
fun Modifier.staggerIn(stagger: Stagger, offsetY: Dp = (-15).dp): Modifier {
    if (!LocalMotionEnabled.current) return this
    val enter = LionTheme.tokens.motion.enter
    val round = stagger.round
    val order = remember(stagger, round) { stagger.claim() }
    val progress = remember(stagger, round) { Animatable(if (order < 0) 1f else 0f) }
    if (order >= 0) LaunchedEffect(progress) {
        stagger.awaitTurn(order)
        progress.animateTo(1f, tween(enter, easing = LionEasing))
    }
    return airy(LionSpace.x24).graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * offsetY.toPx()
    }.padding(LionSpace.x24)
}

/** Hasta que dos fotogramas seguidos lleguen a tiempo o pasen [most] milisegundos. */
suspend fun awaitCalm(most: Int) {
    val start = withFrameNanos { it }
    var last = start
    var calm = 0
    while (calm < CalmFrames && last - start < most * 1_000_000L) {
        val now = withFrameNanos { it }
        calm = if (now - last < LateFrame) calm + 1 else 0
        last = now
    }
}

private const val CalmFrames = 2

/** Más que esto entre dos fotogramas es que uno no llegó, también a 60 Hz. */
private const val LateFrame = 18_000_000L
