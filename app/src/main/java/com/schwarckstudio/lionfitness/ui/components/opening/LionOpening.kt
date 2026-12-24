package com.schwarckstudio.lionfitness.ui.components.opening

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Opening
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.LION_HEIGHT
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.LION_WIDTH
import com.schwarckstudio.lionfitness.ui.components.kit.awaitCalm
import com.schwarckstudio.lionfitness.ui.components.navigation.LightStatusIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import kotlin.math.hypot
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** La pantalla de carga de Android pinta el ícono en este tamaño, y el león ocupa de él esta parte y queda así de bajo. */
private val SplashIcon = 288.dp
private const val SplashLion = 0.5746f
private const val SplashDrop = 0.0023f

/** El lienzo en que se pensó la apertura: lo que mide de ancho y lo que ocupan de alto el león y el nombre. Se agranda hasta [Largest]. */
private const val StageWidth = 360f
private const val StageHeight = 560f
private val Largest = 1.5.dp
private const val LionTall = 292f

/** Desde el centro: lo que sube el león para dejar sitio al nombre, y entre qué alturas y sobre qué línea va este. */
private const val Lift = -52f
private const val WordTop = 116f
private const val WordBottom = 186f
private const val WordLine = 168f
private const val WordRise = 34f

private const val Tremble = 2.6f
private const val WaveFrom = 12f
private const val WaveReach = 330f
private const val WaveWidth = 7f
private const val WaveInk = 0.75f
private const val EdgeWidth = 3f

/** Un fotograma que se retrasa mueve la apertura, como mucho, esto: va más lenta, pero no se salta nada. */
private const val LongestStep = 34f

/** A cuánto va lo que falta para el rugido cuando se toca la pantalla. */
private const val Hurry = 5f

/**
 * La apertura: el león de la pantalla de carga crece, ruge y desde su boca se descubre la app, que ya está montada debajo. Hasta que
 * [begins], quieto y en el mismo sitio en que Android lo tenía. Tocar la pantalla lo apura, y lo que se va viendo ya se puede usar.
 */
@Composable
fun LionOpening(opening: Opening?, begins: Boolean, onDone: () -> Unit) {
    val plan = if (opening == Opening.Long) OpeningPlan.Long else OpeningPlan.Short
    val motion = LionTheme.tokens.motion
    val clock = remember(plan) { mutableFloatStateOf(0f) }
    var hurried by remember(plan) { mutableStateOf(false) }
    val covers by remember(plan) { derivedStateOf { clock.floatValue < plan.wipeFrom } }
    val done by rememberUpdatedState(onDone)
    LaunchedEffect(plan, begins) {
        if (!begins) return@LaunchedEffect
        awaitCalm(motion.openingSettle)
        var last = withFrameNanos { it }
        while (clock.floatValue < plan.end) withFrameNanos { now ->
            val pace = motion.openingPace * if (hurried && covers) Hurry else 1f
            clock.floatValue += ((now - last) / 1_000_000f).coerceAtMost(LongestStep) * pace
            last = now
        }
        done()
    }
    LightStatusIcons(covers)

    val ground = colorResource(R.color.ic_launcher_background)
    val ink = LionTheme.colors.OnDark
    // El ojo se enciende con el acento, el de fondo oscuro también en claro: detrás hay siempre el mismo color
    val glow = LocalAppearance.current.accentColor(dark = true)
    val art = ImageVector.vectorResource(R.drawable.ic_launcher_logo)
    val lion = remember(art, ground, ink) { LionArt(art, ground, ink, glow) }
    val density = LocalDensity.current.density
    val window = LocalWindowInfo.current.containerSize
    LaunchedEffect(lion, window) { withContext(Dispatchers.Default) { lion.prepare(LionTall * unitIn(window.toSize(), density)) } }
    val measurer = rememberTextMeasurer()
    val name = stringResource(R.string.brand)
    val style = LionType.display
    // Es parte del dibujo: no crece con la letra del teléfono
    val word = remember(measurer, name, style, density) { measurer.measure(name, style, softWrap = false, maxLines = 1, density = Density(density)) }
    val hole = remember { Path() }
    Spacer(
        Modifier.fillMaxSize().then(if (covers) Modifier.pointerInput(plan) { detectTapGestures { hurried = true } } else Modifier).clearAndSetSemantics {}.drawBehind {
            val t = clock.floatValue
            val unit = unitIn(size, density)
            val grown = plan.grown(t)
            val scale = lerp(SplashIcon.toPx() * SplashLion, LionTall * unit, grown) / LION_HEIGHT * plan.size(t)
            val middle = Offset(center.x, center.y + lerp(SplashIcon.toPx() * SplashDrop, if (plan.name == null) 0f else Lift * unit, grown))
            lion.pose(plan, t)
            val mouth = middle + (lion.mouth - Offset(LION_WIDTH / 2, LION_HEIGHT / 2)) * scale
            val open = plan.reach(t)
            val radius = open * farthest(mouth, size)
            val scene = {
                drawRect(ground)
                translate(plan.shake(t) * Tremble * unit) {
                    withTransform({
                        translate(middle.x, middle.y)
                        scale(scale, scale, Offset.Zero)
                        translate(-LION_WIDTH / 2, -LION_HEIGHT / 2)
                    }) { with(lion) { draw() } }
                    repeat(plan.waves) { index ->
                        val along = plan.wave(index, t)
                        if (along > 0f && along < 1f) drawCircle(ink, (WaveFrom + WaveReach * along) * unit, mouth, WaveInk * (1 - along), Stroke(WaveWidth * (1 - along) * unit))
                    }
                    if (plan.name != null) word(word, plan, t, unit, ink)
                }
            }
            if (radius <= 0f) scene() else {
                hole.rewind()
                hole.addOval(Rect(mouth, radius))
                clipPath(hole, ClipOp.Difference) { scene() }
                drawCircle(glow, radius, mouth, 1 - open, Stroke(EdgeWidth * unit))
            }
        }
    )
}

/** Lo que mide en píxeles una unidad del lienzo en una pantalla de [size]. */
private fun unitIn(size: Size, density: Float): Float = min(size.width / StageWidth, size.height / StageHeight).coerceAtMost(Largest.value * density)

/** Hasta la esquina que más lejos queda de [from]. */
private fun farthest(from: Offset, size: Size): Float = hypot(maxOf(from.x, size.width - from.x), maxOf(from.y, size.height - from.y))

/** El nombre sube de detrás de una línea, letra a letra. */
private fun DrawScope.word(word: TextLayoutResult, plan: OpeningPlan, t: Float, unit: Float, ink: Color) {
    val letters = word.layoutInput.text.length
    if (plan.letter(0, t) <= 0f) return
    val zoom = unit / density
    val line = center.y + (WordLine + WordRise * plan.drop(t)) * unit
    clipRect(top = center.y + WordTop * unit, bottom = center.y + WordBottom * unit) {
        withTransform({
            translate(center.x - word.size.width * zoom / 2, line - word.firstBaseline * zoom)
            scale(zoom, zoom, Offset.Zero)
        }) {
            if (plan.letter(letters - 1, t) >= 1f) drawText(word, ink) else repeat(letters) { index ->
                val shown = plan.letter(index, t)
                val box = word.getBoundingBox(index)
                if (shown > 0f) clipRect(box.left, box.top, box.right, box.bottom) { drawText(word, ink, alpha = shown) }
            }
        }
    }
}
