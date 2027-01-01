package com.schwarckstudio.lionfitness.wear.ui

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.PulseZone
import com.schwarckstudio.lionfitness.wear.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

// Las piezas del reloj. Las medidas son las del diseño, en una esfera de 480 puntos: [px] las lleva al tamaño de cada reloj.

private const val Design = 480f

/** Lo que mide de lado esta esfera. */
internal val LocalSide = compositionLocalOf { 226.dp }

@Composable
fun px(design: Number): Dp = LocalSide.current * (design.toFloat() / Design)

/** La letra crece con la del sistema, pero solo un poco: aquí no hay sitio para más. */
@Composable
private fun type(design: Number): TextUnit {
    val asked = LocalDensity.current.fontScale
    return (px(design).value * asked.coerceIn(0.9f, 1.12f) / asked).sp
}

/** Todo sale de un color: el de la rutina o, si la persona lo fuerza, su acento. */
@Immutable
class Look(val accent: Color) {
    val deep = lerp(Night, accent, 0.2f)
    val middle = lerp(Night, accent, 0.44f)
    val pale = lerp(Color.White, accent, 0.26f)
    val card = lerp(Color(0xFF0A0C14), accent, 0.2f)
    val skin = lerp(Color.Black, accent, 0.72f)
    val muscle = lerp(Color.Black, accent, 0.54f)

    /** El color, casi apagado: [much] de cuánto queda. */
    fun shade(much: Float) = lerp(Night, accent, much)
}

internal val Night = Color(0xFF02040A)
val Veil = Color.White.copy(alpha = 0.14f)
val StrongVeil = Color.White.copy(alpha = 0.22f)
val Good = Color(0xFF24833F)
val GoodText = Color(0xFF7FE39A)
val Stop = Color(0xFF8E1D2B)
val StopFull = Color(0xFFD62F43)
val Beat = Color(0xFFFF8FA8)
val Gold = Color(0xFFF5B301)
val Coal = Color(0xFF101114)
val Slate = Color(0xFF26272C)
val DefaultAccent = Color(0xFF2468F2)

val LocalLook = compositionLocalOf { Look(DefaultAccent) }

internal val Anton = FontFamily(Font(R.font.anton_regular))

internal val Quicksand = FontFamily(
    Font(R.font.quicksand_variable, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.quicksand_variable, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

/** Una cifra o un nombre en grande. La letra pide de alto una vez y media su tamaño; aquí ocupa lo que se ve, para que lo de debajo quede cerca. */
@Composable
fun Big(text: String, size: Number, modifier: Modifier = Modifier, color: Color = Color.White, align: TextAlign = TextAlign.Center) {
    val tall = with(LocalDensity.current) { type(size.toFloat() * 1.14f).roundToPx() }
    BasicText(
        text, modifier.layout { measurable, limits ->
            val placed = measurable.measure(limits.copy(minHeight = 0, maxHeight = Constraints.Infinity))
            layout(placed.width, tall) { placed.place(0, (tall - placed.height) / 2) }
        }, TextStyle(color, type(size), fontFamily = Anton, textAlign = align), maxLines = 1, softWrap = false
    )
}

@Composable
fun Say(text: String, size: Number = 27, modifier: Modifier = Modifier, color: Color = Color.White, lines: Int = 1, align: TextAlign = TextAlign.Center) =
    BasicText(text, modifier, TextStyle(color, type(size), FontWeight.Bold, fontFamily = Quicksand, textAlign = align, lineHeight = type(size.toFloat() * 1.22f)), maxLines = lines, overflow = TextOverflow.Ellipsis)

/** El ahorro de batería: todo fondo es negro, y su color se queda en el cuerpo y en los bordes. */
val LocalSaver = staticCompositionLocalOf { false }

/** El color de un fondo o, ahorrando, negro. */
@Composable
fun Color.asGround(): Color = if (LocalSaver.current) Color.Black else this

/** Una píldora, una tarjeta o un círculo de su [color]. Ahorrando, negro con el borde de ese color; lo blanco, que es lo que se toca, se queda. */
@Composable
fun Modifier.plate(color: Color, shape: Shape, tone: Color = color): Modifier = clip(shape).then(
    if (!LocalSaver.current || color.luminance() > 0.6f) Modifier.background(color) else Modifier.background(Color.Black).border(px(3), if (tone == color && color.isDim) StrongVeil else tone, shape)
)

/** Un gris o un velo: sobre negro no se ve dónde acaba. */
private val Color.isDim: Boolean get() = alpha < 1f || luminance() < 0.05f

/** La esfera entera, con su color de fondo. */
@Composable
fun Dial(look: Look, background: Color, content: @Composable BoxScope.() -> Unit) = BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black), Alignment.Center) {
    val side = minOf(maxWidth, maxHeight)
    CompositionLocalProvider(LocalSide provides side, LocalLook provides look) {
        Box(Modifier.size(side).clip(CircleShape).background(background.asGround()), content = content)
    }
}

/** El nombre de un ejercicio, entero: si es largo, más pequeño y en dos líneas. */
@Composable
fun Name(text: String, size: Number, fits: Int, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start, color: Color = Color.White) =
    if (text.length <= fits) Say(text, size, modifier, color, align = align) else Say(text, size.toFloat() * if (text.length <= fits * 1.2f) 0.86f else 0.78f, modifier, color, lines = if (text.length <= fits * 1.2f) 1 else 2, align = align)

/** El pulso de ahora y el máximo de la persona, mientras se entrena: va junto a la hora en todas las pantallas. */
class Pulse(val beats: Int, val top: Int) {
    val zone: PulseZone? = PulseZone.of(beats, top)
}

val LocalPulse = compositionLocalOf<Pulse?> { null }

/** Un color por zona, de tranquilo a fuerte. Siempre va con su número o su nombre al lado. */
val PulseZone?.color: Color
    get() = when (this) {
        null -> Color(0xFFD5D7DE)
        PulseZone.Warm -> Color(0xFF7DB7FF)
        PulseZone.Easy -> Color(0xFF55D3C0)
        PulseZone.Steady -> Color(0xFF7FDB6A)
        PulseZone.Hard -> Gold
        PulseZone.Peak -> Color(0xFFFF7A80)
    }

/** La hora, arriba del todo, como en las apps de Samsung, y al entrenar el pulso a su lado. Con una lista debajo, se va con ella al bajar. */
@Composable
fun BoxScope.Clock(instead: String? = null, top: Number = 26, with: LazyListState? = null) {
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(60_000 - value % 60_000)
        }
    }
    val pulse = LocalPulse.current
    Row(Modifier.align(Alignment.TopCenter).graphicsLayer {
        val gone = with?.let { if (it.firstVisibleItemIndex > 0) 1f else it.firstVisibleItemScrollOffset / (size.height * 2f) } ?: 0f
        alpha = (1f - gone).coerceIn(0f, 1f)
        translationY = -gone.coerceIn(0f, 1f) * size.height
    }.padding(top = px(top)), Arrangement.spacedBy(px(10)), Alignment.CenterVertically) {
        Say(instead ?: hourOf(now), 26)
        if (pulse != null && instead == null) {
            val said = stringResource(R.string.pulse_said, pulse.beats)
            Row(Modifier.semantics(mergeDescendants = true) { contentDescription = said }, Arrangement.spacedBy(px(4)), Alignment.CenterVertically) {
                Beating(pulse, 22)
                Say("${pulse.beats}", 26, Modifier.clearAndSetSemantics { }, pulse.zone.color)
            }
        }
    }
}

/** El corazón late a su ritmo, sin exagerar. */
@Composable
fun Beating(pulse: Pulse, size: Number) {
    val grown = remember { Animatable(1f) }
    val every by rememberUpdatedState(60_000L / pulse.beats.coerceIn(40, 220))
    LaunchedEffect(Unit) {
        while (true) {
            grown.animateTo(1.16f, tween(90))
            grown.animateTo(1f, tween(170))
            delay((every - 260).coerceAtLeast(60))
        }
    }
    Glyph(UiIcons.HeartFilled, size, pulse.zone.color, Modifier.graphicsLayer { scaleX = grown.value; scaleY = grown.value })
}

/** «7:45», sin «a. m.»: en la esfera no cabe y no hace falta. */
@Composable
fun hourOf(moment: Long): String {
    val context = LocalContext.current
    return remember(moment / 60_000) { hourIn(context, moment) }
}

fun hourIn(context: Context, moment: Long): String = SimpleDateFormat(if (DateFormat.is24HourFormat(context)) "H:mm" else "h:mm", Locale.getDefault()).format(Date(moment))

@Composable
fun Glyph(icon: ImageVector, size: Number, color: Color = Color.White, modifier: Modifier = Modifier) {
    val painter = rememberVectorPainter(icon)
    Canvas(modifier.size(px(size))) { with(painter) { draw(this@Canvas.size, colorFilter = ColorFilter.tint(color)) } }
}

/** La figura de un ejercicio, por el nombre que le da el teléfono. */
@Composable
fun Figure(name: String, size: Number, color: Color = Color.White, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val id = remember(name) { figureResource(name).let { context.resources.getIdentifier(it, "drawable", context.packageName) }.takeIf { it != 0 } ?: R.drawable.fig_press_flat_bb }
    val painter = painterResource(id)
    Canvas(modifier.size(px(size))) { with(painter) { draw(this@Canvas.size, colorFilter = ColorFilter.tint(color)) } }
}

/** «PressFlatBb» es el dibujo `fig_press_flat_bb`, y «RowTBar», `fig_row_tbar`. */
internal fun figureResource(name: String): String = "fig_" + name.replace(Regex("(?<=[a-z0-9])(?=[A-Z])"), "_").lowercase()

/** Un botón redondo. Se hunde un poco al tocarlo y responde con un toque en la muñeca. */
@Composable
fun Round(size: Number, color: Color, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, touch: (Feel) -> Unit = Feel::tap, content: @Composable BoxScope.() -> Unit) {
    val finger = remember { MutableInteractionSource() }
    val pressed by finger.collectIsPressedAsState()
    val sunk by animateFloatAsState(if (pressed) 0.92f else 1f, label = "sunk")
    val feel = LocalFeel.current
    Box(
        modifier.size(px(size)).graphicsLayer { scaleX = sunk; scaleY = sunk }.clip(CircleShape).background(color)
            .then(if (LocalSaver.current && color.isDim) Modifier.border(px(2), StrongVeil, CircleShape) else Modifier)
            .clickable(finger, null, role = Role.Button) { feel?.let(touch); onClick() }
            .semantics { contentDescription = label },
        Alignment.Center, content = content
    )
}

@Composable
fun Round(size: Number, color: Color, label: String, icon: ImageVector, iconSize: Number, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = Color.White, touch: (Feel) -> Unit = Feel::tap) =
    Round(size, color, label, onClick, modifier, touch) { Glyph(icon, iconSize, tint) }

/** Un arco por el borde. Los grados van desde arriba y en el sentido del reloj; [radius] y [width], en puntos del diseño. */
fun DrawScope.edge(from: Float, to: Float, color: Color, width: Float = 12f, radius: Float = 228f) {
    if (to <= from) return
    val unit = size.minDimension / Design
    val reach = radius * unit
    drawArc(color, from - 90, to - from, false, Offset(center.x - reach, center.y - reach), Size(reach * 2, reach * 2), style = Stroke(width * unit, cap = StrokeCap.Round))
}

/** Un tramo del borde por cada serie: las hechas, enteras; la de ahora, a medias; las que faltan, apagadas. */
@Composable
fun SetsRing(sets: Int, done: Int, modifier: Modifier = Modifier) = Canvas(modifier.fillMaxSize().clearAndSetSemantics { }) {
    if (sets <= 0) return@Canvas
    val part = 360f / sets
    val gap = if (sets == 1) 0f else minOf(5f, part * 0.18f)
    repeat(sets) { edge(it * part + gap, (it + 1) * part - gap, Color.White.copy(alpha = if (it < done) 1f else if (it == done) 0.55f else 0.2f), 11f) }
}
