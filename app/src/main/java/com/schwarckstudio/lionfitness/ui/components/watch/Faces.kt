package com.schwarckstudio.lionfitness.ui.components.watch

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyShapes
import com.schwarckstudio.lionfitness.ui.components.exercises.LocalBodyForm
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.drawBody
import com.schwarckstudio.lionfitness.ui.components.exercises.heat
import com.schwarckstudio.lionfitness.ui.components.exercises.main
import com.schwarckstudio.lionfitness.ui.components.exercises.over
import com.schwarckstudio.lionfitness.ui.components.exercises.posterColorsIn
import com.schwarckstudio.lionfitness.ui.components.exercises.windowOn
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.watch.PulseZone
import com.schwarckstudio.lionfitness.watch.SetLook
import com.schwarckstudio.lionfitness.watch.ShelfLook

/** Un color por zona de pulso, de tranquilo a fuerte. Siempre va con su cifra o su nombre al lado. */
val PulseZone?.color: Color
    @Composable @ReadOnlyComposable get() = with(LionTheme.colors) {
        when (this@color) {
            null -> TextSecondary
            PulseZone.Warm -> InfoText
            PulseZone.Easy -> TealText
            PulseZone.Steady -> PositiveText
            PulseZone.Hard -> GoldText
            PulseZone.Peak -> NegativeText
        }
    }

private val Pressed = BodyWork.ofMuscles(mapOf(Muscle.CHEST to 1f, Muscle.DELTS to 0.5f, Muscle.TRICEPS to 0.5f))
private val Pulled = BodyWork.ofMuscles(mapOf(Muscle.LATS to 1f, Muscle.BICEPS to 0.5f))
private val Legs = BodyWork.ofMuscles(mapOf(Muscle.QUADS to 1f, Muscle.GLUTES to 0.5f))

/** El torso o las piernas, con lo que se trabaja en blanco. Con [tone], el cuerpo trae ese color: detrás no lo hay. */
@Composable
private fun Figure(work: BodyWork, modifier: Modifier = Modifier, tone: Color? = null) {
    val form = LocalBodyForm.current
    // El ahorro del teléfono no le llega al reloj: el suyo lo dice quien lo dibuja
    val colors = posterColorsIn(LionTheme.colors, LionTheme.tokens.poster).let { if (tone != null) it.over(tone) else it }
    val heat = work.heat()
    Canvas(modifier.drawnOnce()) {
        val side = BodyShapes.front(form)
        drawBody(side, side.windowOn(work.main()), colors, fibers = false) { heat[it] ?: 0f }
    }
}

/** El borde de la pantalla, partido en trozos: los hechos, encendidos. */
@Composable
private fun Edge(parts: Int, done: Int, side: Dp, color: Color) = Canvas(Modifier.size(side)) {
    val line = size.width * 0.034f
    val part = 360f / parts
    val gap = minOf(6f, part * 0.24f) + 3f
    repeat(parts) {
        drawArc(
            if (it < done) color else color.copy(alpha = 0.24f), -90f + it * part + gap / 2, part - gap, false, Offset(line, line), Size(size.width - line * 2, size.height - line * 2), style = Stroke(line, cap = StrokeCap.Round)
        )
    }
}

/** La serie en el reloj, en cualquiera de sus dos formas. [beats] a 0: sin pulso. Con [saver], como se ve ahorrando batería. */
@Composable
internal fun BoxScope.SetFace(look: SetLook, reps: Int, goal: Int, beats: Int, side: Dp, isDone: Boolean = false, saver: Boolean = false) {
    val colors = LionTheme.colors
    val tone = RoutineKind.Push.color
    val pale = lerp(tone, colors.OnDark, 0.6f)
    Box(Modifier.matchParentSize().background(if (saver) SolidColor(colors.Ink) else Brush.verticalGradient(listOf(tone, lerp(tone, colors.Ink, 0.55f)))))
    if (look == SetLook.Body) Figure(Pressed, Modifier.align(Alignment.CenterStart).offset(x = side * -0.13f).size(side * 0.78f, side), tone.takeIf { saver })
    Edge(goal, reps, side, pale)
    Row(Modifier.align(Alignment.TopCenter).padding(top = side * 0.09f), Arrangement.spacedBy(side * 0.025f), Alignment.CenterVertically) {
        DrawnText("10:24", side * 0.07f, colors.OnDark)
        if (beats > 0) {
            Icon(UiIcons.HeartFilled, null, Modifier.size(side * 0.062f), pale)
            DrawnText("$beats", side * 0.07f, pale)
        }
    }
    val isBody = look == SetLook.Body
    Column(Modifier.align(if (isBody) Alignment.CenterEnd else Alignment.Center).padding(end = if (isBody) side * 0.14f else side * 0f).padding(top = side * 0.06f), horizontalAlignment = if (isBody) Alignment.End else Alignment.CenterHorizontally) {
        if (isDone) Icon(UiIcons.Check, null, Modifier.size(side * 0.36f), colors.OnDark) else DrawnText("$reps", side * if (isBody) 0.36f else 0.46f, colors.OnDark, isFigure = true)
        DrawnText("24 kg", side * 0.085f, colors.OnDark.copy(alpha = 0.86f), Modifier.padding(end = side * if (isBody) 0.04f else 0f))
    }
}

/** El descanso en el reloj. */
@Composable
internal fun BoxScope.RestFace(left: Int, total: Int, beats: Int, side: Dp) {
    val colors = LionTheme.colors
    val tone = RoutineKind.Push.color
    val pale = lerp(tone, colors.OnDark, 0.6f)
    Box(Modifier.matchParentSize().background(lerp(tone, colors.Ink, 0.62f)))
    Canvas(Modifier.size(side)) {
        val line = size.width * 0.04f
        val at = Offset(line, line)
        val round = Size(size.width - line * 2, size.height - line * 2)
        drawArc(pale.copy(alpha = 0.22f), 0f, 360f, false, at, round, style = Stroke(line))
        drawArc(pale, -90f, 360f * left / total, false, at, round, style = Stroke(line, cap = StrokeCap.Round))
    }
    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
        DrawnText(stringResource(R.string.train_rest), side * 0.085f, pale)
        DrawnText(clockText(left.toLong()), side * 0.29f, colors.OnDark, isFigure = true)
        Row(horizontalArrangement = Arrangement.spacedBy(side * 0.02f), verticalAlignment = Alignment.CenterVertically) {
            Icon(UiIcons.HeartFilled, null, Modifier.size(side * 0.08f), pale)
            DrawnText("$beats", side * 0.095f, colors.OnDark)
        }
    }
}

/** Cómo se eligen las rutinas en el reloj. */
@Composable
internal fun BoxScope.ShelfFace(look: ShelfLook, side: Dp, saver: Boolean = false) {
    val colors = LionTheme.colors
    val line = side * 0.008f
    val kinds = listOf(RoutineKind.Push to Pressed, RoutineKind.Pull to Pulled, RoutineKind.Legs to Legs)
    val names = listOf(R.string.balance_push, R.string.balance_pull, R.string.watch_art_legs).map { stringResource(it) }
    when (look) {
        ShelfLook.Cards -> Column(Modifier.align(Alignment.Center), Arrangement.spacedBy(side * 0.03f), Alignment.CenterHorizontally) {
            kinds.forEachIndexed { index, (kind, work) ->
                Row(
                    Modifier.size(side * if (index == 1) 0.86f else 0.72f, side * if (index == 1) 0.29f else 0.24f).clip(CircleShape).background(if (saver) colors.Ink else kind.color).then(if (saver) Modifier.border(line, kind.color, CircleShape) else Modifier).padding(side * 0.03f), Arrangement.spacedBy(side * 0.04f), Alignment.CenterVertically
                ) {
                    Box(Modifier.size(side * if (index == 1) 0.23f else 0.18f).clip(CircleShape).background(if (saver) colors.Ink else colors.OnDark.copy(alpha = 0.18f))) { Figure(work, Modifier.matchParentSize(), kind.color.takeIf { saver }) }
                    DrawnText(names[index], side * if (index == 1) 0.1f else 0.08f, colors.OnDark)
                }
            }
        }
        ShelfLook.Carousel -> {
            // Las medallas van por un arco: la del centro, grande
            listOf(Triple(-0.36f, 0.16f, 0.24f), Triple(0f, -0.04f, 0.46f), Triple(0.36f, 0.16f, 0.24f)).forEachIndexed { index, (x, y, big) ->
                val (kind, work) = kinds[(index + 2) % 3]
                Box(Modifier.align(Alignment.Center).offset(side * x, side * y).size(side * big).clip(CircleShape).background(if (saver) colors.Ink else kind.color).then(if (saver) Modifier.border(line, kind.color, CircleShape) else Modifier)) { Figure(work, Modifier.matchParentSize(), kind.color.takeIf { saver }) }
            }
            DrawnText(names[0], side * 0.12f, colors.OnDark, Modifier.align(Alignment.BottomCenter).padding(bottom = side * 0.14f))
        }
        ShelfLook.Pages -> {
            val tone = RoutineKind.Push.color
            val low = if (saver) colors.Ink else lerp(tone, colors.Ink, 0.5f)
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(if (saver) colors.Ink else tone, low))))
            Figure(Pressed, Modifier.align(Alignment.TopCenter).size(side), tone.takeIf { saver })
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.45f to Color.Transparent, 0.8f to low)))
            DrawnText(names[0], side * 0.15f, colors.OnDark, Modifier.align(Alignment.BottomCenter).padding(bottom = side * 0.16f), isFigure = true)
        }
    }
}

/** La pantalla de entrenar en el teléfono, en pequeño: el cuerpo, el ejercicio y sus tres series. [done]: cuántas van. [rest]: lo que queda de descanso. */
@Composable
internal fun BoxScope.TrainingFace(done: Int, beats: Int, rest: Int?, side: Dp) {
    val colors = LionTheme.colors
    val tone = RoutineKind.Push.color
    Box(Modifier.matchParentSize().background(tone))
    Figure(Pressed, Modifier.align(Alignment.TopCenter).padding(top = side * 0.12f).size(side * 1.05f))
    Row(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = side * 0.06f).padding(top = side * 0.15f), Arrangement.SpaceBetween) {
        Glass(side) { DrawnText(stringResource(R.string.balance_push), side * 0.058f, colors.OnDark) }
        Glass(side) {
            Icon(UiIcons.Watch, null, Modifier.size(side * 0.075f), colors.OnDark)
            Icon(UiIcons.HeartFilled, null, Modifier.size(side * 0.055f), colors.OnDark)
            DrawnText("$beats", side * 0.058f, colors.OnDark)
        }
    }
    Column(
        Modifier.align(Alignment.BottomCenter).padding(side * 0.035f).fillMaxWidth().clip(RoundedCornerShape(side * 0.09f)).background(colors.CardBackground).padding(side * 0.06f), verticalArrangement = Arrangement.spacedBy(side * 0.035f)
    ) {
        DrawnText(stringResource(R.string.watch_art_exercise), side * 0.075f, colors.TextPrimary)
        repeat(3) { index -> SetRow(index + 1, index < done, index == done, side) }
        Box(Modifier.fillMaxWidth().height(side * 0.17f).clip(CircleShape).background(colors.Cta), Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(side * 0.03f), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (rest != null) UiIcons.Timer else UiIcons.Check, null, Modifier.size(side * 0.075f), colors.OnCta)
                DrawnText(if (rest != null) clockText(rest.toLong()) else stringResource(R.string.watch_art_done), side * 0.065f, colors.OnCta)
            }
        }
    }
}

@Composable
private fun Glass(side: Dp, content: @Composable () -> Unit) = Row(
    Modifier.height(side * 0.12f).clip(CircleShape).background(LionTheme.colors.Ink.copy(alpha = 0.28f)).padding(horizontal = side * 0.04f), Arrangement.spacedBy(side * 0.015f), Alignment.CenterVertically
) { content() }

@Composable
private fun SetRow(number: Int, isDone: Boolean, isNow: Boolean, side: Dp) {
    val colors = LionTheme.colors
    Row(Modifier.fillMaxWidth().height(side * 0.135f).clip(CircleShape).background(if (isNow) colors.Primary.copy(alpha = 0.18f) else colors.Cell).padding(horizontal = side * 0.04f), verticalAlignment = Alignment.CenterVertically) {
        DrawnText("$number", side * 0.055f, colors.TextSecondary, Modifier.width(side * 0.08f))
        DrawnText("24 kg × 10", side * 0.058f, colors.TextPrimary, Modifier.weight(1f))
        Box(Modifier.size(side * 0.085f).clip(CircleShape).background(if (isDone) colors.SuccessFill else colors.Track), Alignment.Center) { if (isDone) Icon(UiIcons.Check, null, Modifier.size(side * 0.055f), colors.OnDark) }
    }
}
