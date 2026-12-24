package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.shortName
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.text
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Un récord recién hecho: qué ejercicio y qué marca. */
data class NewRecord(val exercise: String, val mark: Mark)

private const val Lasts = 2_800L

/** Cuántas ondas salen de la boca del león. */
private const val Waves = 3

/** El récord en el momento: baja un león dorado, ruge y se va solo. Tocarlo lo quita antes. */
@Composable
fun BoxScope.RecordRoar(record: NewRecord?, onGone: () -> Unit) {
    val motion = LionTheme.tokens.motion
    val moves = LocalMotionEnabled.current
    val haptics = rememberLionHaptics()
    var last by remember { mutableStateOf(record) }
    if (record != null) last = record
    LaunchedEffect(record) {
        if (record == null) return@LaunchedEffect
        // Detrás de la vibración de la serie, no encima
        delay(motion.roarWait.toLong())
        haptics.roar()
        delay(Lasts)
        onGone()
    }
    AnimatedVisibility(
        record != null, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = LionTheme.tokens.topBar.height.dp),
        enter = slideInVertically(spring(motion.popDamping, motion.popStiffness)) { -it * 2 } + fadeIn(tween(motion.short)), exit = slideOutVertically(tween(motion.medium)) { -it * 2 } + fadeOut(tween(motion.medium))
    ) {
        val shown = last ?: return@AnimatedVisibility
        val colors = LionTheme.colors
        val roar = remember(shown) { Animatable(if (moves) 0f else 1f) }
        LaunchedEffect(shown) { if (moves) { delay(motion.roarWait.toLong()); roar.animateTo(1f, tween(motion.roar, easing = LinearEasing)) } }
        Row(
            Modifier.pressable(onGone, onClickLabel = stringResource(R.string.content_desc_close)).shadow(LionTheme.tokens.sheet.shadow.dp, LionShapes.Pill, clip = false).drawBehind {
                // Las ondas del rugido, desde el león hacia fuera
                val from = Offset(size.height / 2, size.height / 2)
                if (roar.value in 0.01f..0.99f) repeat(Waves) { wave ->
                    val along = ((roar.value * 1.6f) - wave * 0.2f).coerceIn(0f, 1f)
                    if (along > 0f && along < 1f) drawCircle(colors.Gold.copy(alpha = 0.5f * (1 - along)), size.height * (0.5f + along * 1.7f), from, style = Stroke(5.dp.toPx() * (1 - along) + 1f))
                }
            }.clip(LionShapes.Pill).background(colors.Gold).padding(start = LionSpace.x8, end = LionSpace.x22, top = LionSpace.x8, bottom = LionSpace.x8).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
        ) {
            Box(Modifier.size(LionSize.Thumb).clip(CircleShape).background(colors.Ink), contentAlignment = Alignment.Center) {
                // Abre la boca con cada ronquido
                Icon(UiIcons.Lion, null, tint = colors.Gold, modifier = Modifier.size(LionSize.Small).graphicsLayer {
                    val growl = if (roar.value in 0.01f..0.99f) 1f + 0.16f * sin(roar.value * PI * 7).toFloat().absoluteValue * (1 - roar.value) else 1f
                    scaleX = growl
                    scaleY = growl
                })
            }
            Column {
                Text(stringResource(R.string.record_new), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.Ink)
                val said = LionType.title.copy(fontWeight = FontWeight.Bold)
                // Si no caben los dos, se corta el nombre: la marca es la noticia
                Row {
                    Text(shortName(shown.exercise), Modifier.weight(1f, fill = false), colors.Ink, style = said, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(", ${shown.mark.text()}", color = colors.Ink, style = said, maxLines = 1)
                }
            }
        }
    }
}
