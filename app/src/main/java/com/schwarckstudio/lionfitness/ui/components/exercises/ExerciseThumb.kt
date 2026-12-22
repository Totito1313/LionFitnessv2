package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Miniatura de un ejercicio. Sin imagen queda la barra, no un hueco. */
@Composable
fun ExerciseThumb(gifUrl: String?, localMediaPath: String?, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val hasMedia = !gifUrl.isNullOrBlank() || !localMediaPath.isNullOrBlank()
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            // Los GIF del catálogo tienen fondo blanco
            .background(if (hasMedia) Color.White else LionTheme.colors.Cell),
        contentAlignment = Alignment.Center
    ) {
        if (hasMedia) {
            ExerciseImage(gifUrl, localMediaPath, contentDescription = null, modifier = Modifier.fillMaxSize())
        } else {
            Icon(UiIcons.Barbell, null, tint = LionTheme.colors.TextSecondary, modifier = Modifier.size(size * 0.5f))
        }
    }
}
