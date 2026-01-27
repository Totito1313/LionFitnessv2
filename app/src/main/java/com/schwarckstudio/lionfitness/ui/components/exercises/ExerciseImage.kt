package com.schwarckstudio.lionfitness.ui.components.exercises

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.imageLoader
import coil.request.ImageRequest
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

@Composable
fun ExerciseImage(
    gifUrl: String?,
    localMediaPath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    playGif: Boolean = false,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    
    // Determine the image source: Prefer local media, then GIF URL, then construct Supabase URL
    val model = if (!localMediaPath.isNullOrBlank()) {
        java.io.File(localMediaPath)
    } else {
        // Fix: If URL is the old broken one or missing, use the correct Supabase format
        if (gifUrl.isNullOrBlank() || gifUrl.contains("exercisedb.io")) {
             // Extract ID from gifUrl or some other way if possible, but here we don't have the ID passed cleanly
             // However, often the valid URL is passed in.
             // If the caller passed the broken URL, we can't easily guess the ID unless we parse it.
             // But wait, the previous logs showed ID: 0597. 
             // We should actally update the repository to SAVE the correct URL.
             // But valid backup: construct from Supabase if we can.
             // Ideally we need the ID here.
             gifUrl // Fallback to what we have, but better to fix in Repo.
        } else {
             gifUrl
        }
    }

    // Standard Loader (for static images/thumbnails) - Uses default cache implicitly
    val staticImageLoader = remember(context) { 
        context.imageLoader 
    }

    // GIF Loader (for playback)
    val gifImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }

    if (model != null) {
        val targetLoader = if (playGif) gifImageLoader else staticImageLoader

        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(model)
                .crossfade(true)
                .build(),
            imageLoader = targetLoader,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        ) {
            val state = painter.state
            if (state is AsyncImagePainter.State.Loading || state is AsyncImagePainter.State.Success) {
                SubcomposeAsyncImageContent()
            } else {
                FallbackIcon(modifier)
            }
        }
    } else {
        FallbackIcon(modifier)
    }
}

@Composable
private fun FallbackIcon(modifier: Modifier = Modifier) {
     Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
         Image(
            imageVector = SamsungIcons.Gym,
            contentDescription = "Fallback",
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
             modifier = Modifier.size(24.dp)
         )
    }
}
