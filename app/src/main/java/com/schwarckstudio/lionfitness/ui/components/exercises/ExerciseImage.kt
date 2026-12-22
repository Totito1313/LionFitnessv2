package com.schwarckstudio.lionfitness.ui.components.exercises

import java.io.File
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import coil3.gif.AnimatedImageDecoder
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup

@Composable
fun ExerciseImage(
    gifUrl: String?,
    localMediaPath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    playGif: Boolean = false,
    contentScale: ContentScale = ContentScale.Crop,
    target: String? = null,
    onError: () -> Unit = {}
) {
    val context = LocalContext.current
    // La foto propia manda sobre la del catálogo
    val model: Any? = localMediaPath?.takeIf { it.isNotBlank() }?.let(::File) ?: gifUrl?.takeIf { it.isNotBlank() }
    if (model == null) {
        ExercisePlaceholder(target, modifier)
        return
    }
    // El cargador normal enseña solo el primer cuadro, que en una lista es lo que se quiere
    val loader = remember(context, playGif) {
        if (playGif) ImageLoader.Builder(context).components { add(AnimatedImageDecoder.Factory()) }.build() else context.imageLoader
    }
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context).data(model).crossfade(true).build(),
        imageLoader = loader,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    ) {
        val state by painter.state.collectAsState()
        LaunchedEffect(state) { if (state is AsyncImagePainter.State.Error) onError() }
        // Mientras carga, o si no hay red, se ve el músculo y no un hueco blanco
        if (state is AsyncImagePainter.State.Success) SubcomposeAsyncImageContent() else ExercisePlaceholder(target, Modifier.fillMaxSize())
    }
}

/** Un ejercicio sin imagen: el músculo que trabaja, de cerca. Si no se sabe cuál es, un icono. */
@Composable
fun ExercisePlaceholder(target: String?, modifier: Modifier = Modifier) {
    val muscles = remember(target) { Muscle.allIn(target) }
    Box(modifier.background(LionTheme.colors.CardBackground).background(LionTheme.colors.Cell), contentAlignment = Alignment.Center) {
        if (muscles.isNotEmpty()) {
            MuscleCloseUp(muscles, Modifier.fillMaxSize())
        } else {
            Icon(
                imageVector = if (MuscleGroup.parse(target) == MuscleGroup.CARDIO) UiIcons.Heart else UiIcons.Barbell,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.fillMaxSize(0.5f).sizeIn(maxWidth = 48.dp, maxHeight = 48.dp)
            )
        }
    }
}
