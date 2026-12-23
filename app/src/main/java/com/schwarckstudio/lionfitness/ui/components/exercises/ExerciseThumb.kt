package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.ui.theme.LionSize

/**
 * Miniatura de un ejercicio: la foto que le puso la persona o, si no hay, lo que trabaja dibujado en el cuerpo ([work], parte
 * a parte; sin él, el músculo [target]). El GIF se ve en su ficha: en una lista, todos los muñecos se parecen.
 */
@Composable
fun ExerciseThumb(gifUrl: String?, localMediaPath: String?, target: String?, modifier: Modifier = Modifier, size: Dp = LionSize.Thumb, work: BodyWork? = null) {
    val photo = remember(gifUrl, localMediaPath) { listOf(localMediaPath, gifUrl).firstOrNull { !it.isNullOrBlank() && !it.endsWith(".gif") } }
    ExerciseImage(photo, null, contentDescription = null, target = target, work = work, modifier = modifier.size(size).clip(RoundedCornerShape(size * 0.3f)))
}
