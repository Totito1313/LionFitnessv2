package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

/** Miniatura de un ejercicio: su imagen o, si no hay, el músculo que trabaja ([target], como lo nombra el catálogo). */
@Composable
fun ExerciseThumb(gifUrl: String?, localMediaPath: String?, target: String?, modifier: Modifier = Modifier, size: Dp = LionSize.Thumb) {
    ExerciseImage(
        gifUrl, localMediaPath, contentDescription = null, target = target,
        // Los GIF del catálogo tienen fondo blanco
        modifier = modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(LionTheme.colors.Paper)
    )
}
