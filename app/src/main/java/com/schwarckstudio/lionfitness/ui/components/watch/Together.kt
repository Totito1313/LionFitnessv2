package com.schwarckstudio.lionfitness.ui.components.watch

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.watch.SetLook

private const val Goal = 10
private const val RestTotal = 90
private const val Loop = 9_000

/** Un momento de la historia: el reloj cuenta la serie, se la manda al teléfono y los dos descansan a la vez. */
private data class Scene(val reps: Int, val isDone: Boolean, val hasArrived: Boolean, val beats: Int, val rest: Int)

private const val Counted = 0.55f
private const val Sends = 0.6f
private const val Arrives = 0.72f

private fun sceneAt(at: Float): Scene {
    val reps = (at / Counted * Goal).toInt().coerceIn(0, Goal)
    val rested = ((at - Arrives) * Loop / 1000).toInt().coerceAtLeast(0)
    return Scene(reps, at >= Counted + 0.03f, at >= Arrives, if (at < Arrives) 112 + reps * 3 else 142 - rested * 2, RestTotal - rested)
}

/** El teléfono y el reloj entrenando a la vez. Quieto, si la persona no quiere movimiento. */
@Composable
fun TogetherArt(modifier: Modifier = Modifier) {
    val said = stringResource(R.string.watch_art_said)
    val at: State<Float> = if (LocalMotionEnabled.current) rememberInfiniteTransition(label = "together").animateFloat(0f, 1f, infiniteRepeatable(tween(Loop, easing = LinearEasing)), label = "togetherAt") else remember { mutableFloatStateOf(0.8f) }
    val scene by remember(at) { derivedStateOf { sceneAt(at.value) } }
    val link = LionTheme.colors.Primary
    BoxWithConstraints(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = said }) {
        val wide = maxWidth
        val phone = wide * 0.43f
        val watch = wide * 0.42f
        Box(Modifier.fillMaxWidth().height(phoneHeight(phone) * 1.03f)) {
            PhoneMock(phone, Modifier.align(Alignment.CenterStart).offset(x = wide * 0.06f).graphicsLayer { rotationZ = -5f; shadowElevation = 0f }) { TrainingFace(if (scene.hasArrived) 2 else 1, scene.beats, scene.rest.takeIf { scene.hasArrived }, it) }
            WatchMock(watch, Modifier.align(Alignment.BottomEnd).offset(x = -wide * 0.02f, y = watch * 0.06f).graphicsLayer { rotationZ = 6f }) { glass ->
                if (scene.hasArrived) RestFace(scene.rest, RestTotal, scene.beats, glass) else SetFace(SetLook.Body, scene.reps, Goal, scene.beats, glass, scene.isDone)
            }
            // Lo que va de uno a otro
            Canvas(Modifier.matchParentSize()) {
                val from = Offset(size.width * 0.75f, size.height * 0.26f)
                val to = Offset(size.width * 0.5f, size.height * 0.15f)
                val path = Path().apply { moveTo(from.x, from.y); quadraticTo(size.width * 0.74f, size.height * 0.05f, to.x, to.y) }
                val line = size.width * 0.012f
                drawPath(path, link.copy(alpha = 0.34f), style = Stroke(line, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(line * 0.1f, line * 2.6f))))
                val gone = (at.value - Sends) / (Arrives - Sends)
                if (gone in 0f..1f) {
                    val measure = PathMeasure().apply { setPath(path, false) }
                    repeat(3) { tail ->
                        val where = (gone * 1.2f - tail * 0.09f)
                        if (where in 0f..1f) drawCircle(link, line * (1.5f - tail * 0.35f), measure.getPosition(measure.length * where), alpha = 1f - tail * 0.28f)
                    }
                }
            }
        }
    }
}
