package com.schwarckstudio.lionfitness.ui.components.share

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import kotlin.math.roundToInt
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout

/** La imagen mide 1080 px de ancho en cualquier teléfono y con cualquier tamaño de letra. */
internal const val ShareWidthPx = 1080
private const val ShareDensity = 3f
internal val ShareWidth = (ShareWidthPx / ShareDensity).dp

/** Para pedir la imagen de un [ShareCanvas] a tamaño real. */
@Stable
class ShareCapture {
    internal var request by mutableStateOf<CompletableDeferred<ImageBitmap>?>(null)

    /** Se pinta en el siguiente fotograma, sobre un mapa de bits corriente. Falla si el lienzo no está a la vista. */
    suspend fun image(): ImageBitmap {
        val pending = CompletableDeferred<ImageBitmap>()
        request = pending
        return try {
            withTimeout(Patience) { pending.await() }
        } finally {
            if (request === pending) request = null
        }
    }

    private companion object {
        const val Patience = 5_000L
    }
}

/** Lo que se ve aquí es la imagen que da [capture], al tamaño que tenga en la pantalla. */
@Composable
fun Modifier.capturedBy(capture: ShareCapture): Modifier = drawWithContent {
    // Leer la petición aquí hace que pedir la imagen repinte el lienzo
    val pending = capture.request
    if (pending != null && !pending.isCompleted && size.width >= 1f && size.height >= 1f) {
        val image = ImageBitmap(size.width.roundToInt(), size.height.roundToInt(), ImageBitmapConfig.Argb8888)
        draw(this, layoutDirection, Canvas(image), size) { this@drawWithContent.drawContent() }
        pending.complete(image)
    }
    drawContent()
}

/** Compone [content] a tamaño real y lo enseña entero, tan grande como quepa en el sitio que tenga. Lo que se captura es el original. */
@Composable
fun ShareCanvas(capture: ShareCapture, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val density = remember { Density(ShareDensity, fontScale = 1f) }
    Layout(
        content = {
            // Nada se mueve: la imagen se puede pedir en cualquier momento
            CompositionLocalProvider(LocalDensity provides density, LocalMotionEnabled provides false) {
                Box(
                    Modifier.capturedBy(capture)
                ) { content() }
            }
        },
        modifier = modifier
    ) { measurables, constraints ->
        val placeable = measurables.single().measure(Constraints.fixedWidth(ShareWidthPx))
        // También se amplía: en un teléfono con más puntos que la imagen se quedaría pequeña y arrinconada
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth / placeable.width.toFloat() else Float.MAX_VALUE
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight / placeable.height.toFloat() else Float.MAX_VALUE
        val scale = minOf(width, height).takeIf { it < Float.MAX_VALUE } ?: 1f
        layout((placeable.width * scale).roundToInt(), (placeable.height * scale).roundToInt()) {
            placeable.placeWithLayer(0, 0) {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0f)
            }
        }
    }
}
