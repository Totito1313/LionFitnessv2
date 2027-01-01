package com.schwarckstudio.lionfitness.ui.components.share

import com.schwarckstudio.lionfitness.domain.logic.StoryAlign
import androidx.compose.ui.util.lerp
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.ShareSize
import com.schwarckstudio.lionfitness.domain.logic.StoryFont
import com.schwarckstudio.lionfitness.domain.logic.StoryItem
import com.schwarckstudio.lionfitness.domain.logic.StoryLayout
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalLionColors
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import kotlin.math.roundToInt

/**
 * El lienzo entero, de 360 dp de ancho: lo de detrás, lo que se ha puesto y de dónde sale. [own] es el color de lo que se cuenta.
 * [onMeasured] dice lo que mide cada cosa antes de ponerle su tamaño, para saber qué se toca.
 */
@Composable
internal fun StoryPage(
    look: ShareLook, items: List<StoryItem>, data: ShareData, photo: ImageBitmap?, own: Color, modifier: Modifier = Modifier, pull: StoryPull? = null, onMeasured: (id: Int, size: IntSize) -> Unit = { _, _ -> }
) {
    val ink = rememberShareInk(look, own)
    val words = shareWords(data)
    val spoken = words.plain()
    // Lo que se comparte sale igual se ahorre batería o no
    CompositionLocalProvider(LocalLionColors provides ink.colors, LocalAppearance provides LocalAppearance.current.copy(saver = false)) {
        Layout(
            content = {
                items.forEach { item -> key(item.id) { Box { StoryThing(item, data, look, words, ink.panel) } } }
                if (!look.size.fits) Brand()
            },
            modifier = modifier.fillMaxWidth().height(StoryLayout.heightOf(look.size).dp).clipToBounds().shareBack(look.back, ink, photo).clearAndSetSemantics { contentDescription = spoken }
        ) { measurables, constraints ->
            val placed = measurables.map { it.measure(Constraints()) }
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            items.forEachIndexed { index, item -> placed[index].let { onMeasured(item.id, IntSize(it.width, it.height)) } }
            layout(width, height) {
                items.forEachIndexed { index, item ->
                    val it = placed[index]
                    val x = (item.x * width).roundToInt()
                    val y = (item.y * height).roundToInt()
                    it.placeWithLayer(if (item.pinned) x else x - it.width / 2, if (item.pinned) y else y - it.height / 2) {
                        val amount = if (pull?.id == item.id) pull.amount() else 0f
                        val fits = if (amount == 0f || pull == null) 1f else minOf(1f, pull.size / (maxOf(it.width, it.height) * item.scale))
                        val drawn = item.scale * lerp(1f, fits, amount)
                        scaleX = drawn
                        scaleY = drawn
                        rotationZ = item.turn * (1f - amount)
                        if (pull != null && amount > 0f) {
                            translationX = (pull.at.x - x) * amount
                            translationY = (pull.at.y - y) * amount
                        }
                        transformOrigin = if (item.pinned) TransformOrigin(0f, 0f) else TransformOrigin.Center
                    }
                }
                placed.getOrNull(items.size)?.let { it.place(BrandMargin.roundToPx(), height - brandBottom(look.size).roundToPx() - it.height) }
            }
        }
    }
}

/** Algo a lo que tira la papelera: se encoge hasta [size] y se va a [at], en píxeles de la imagen, según [amount], de 0 a 1. */
internal class StoryPull(val id: Int, val at: Offset, val size: Float, val amount: () -> Float)

private val BrandMargin = 24.dp

/** En una historia y en un reel, más arriba: abajo van los botones de la app donde se ponga. */
private fun brandBottom(size: ShareSize) = maxOf(StoryLayout.heightOf(size) * size.bottom * 0.4f, 20f).dp

/** De dónde sale: siempre está, abajo. */
@Composable
private fun Brand() = Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
    Icon(painterResource(R.drawable.ic_launcher_logo), null, Modifier.size(LionIcon.Large), tint = LionTheme.colors.TextPrimary)
    Text(stringResource(R.string.app_name), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary)
}

@Composable
private fun StoryThing(item: StoryItem, data: ShareData, look: ShareLook, words: ShareWords, panel: Color) {
    val ink = item.ink?.let(::parseHexColor) ?: LionTheme.colors.TextPrimary
    when {
        item.piece != null -> StoryPiece(item.piece, data, look, words, panel)
        item.text != null -> StoryText(item.text, item.font, ink, item.boxed, item.align)
        item.sticker != null -> LionIcons.getDrawableResId(item.sticker)?.let { Icon(painterResource(it), null, Modifier.size(StickerSize), tint = ink) }
        item.photo != null -> {
            val context = LocalContext.current
            val image by produceState<ImageBitmap?>(null, item.photo) { value = context.readPhoto(android.net.Uri.parse(item.photo)) }
            image?.let { Image(it, null, Modifier.width(PhotoSize).clip(LionShapes.Card), contentScale = ContentScale.FillWidth) } ?: Box(Modifier.size(PhotoSize).clip(LionShapes.Card).background(panel))
        }
    }
}

private val StickerSize = 104.dp
private val PhotoSize = 180.dp

/** La letra de un texto suelto. */
@Composable
internal fun StoryFont.style(): TextStyle = when (this) {
    StoryFont.Poster -> LionType.hero
    StoryFont.Round -> LionType.question.copy(fontWeight = FontWeight.Bold)
    StoryFont.Thin -> LionType.question.copy(fontWeight = FontWeight.Medium)
}

@Composable
private fun StoryText(text: String, font: StoryFont, ink: Color, boxed: Boolean, align: StoryAlign) {
    val colors = LionTheme.colors
    val modifier = Modifier.widthIn(max = StoryWide)
    if (!boxed) Text(text, modifier, ink, style = font.style(), textAlign = align.text)
    else Box(modifier.clip(LionShapes.Tile).background(ink).padding(horizontal = LionSpace.x14, vertical = LionSpace.x6)) {
        Text(text, style = font.style(), color = if (ink.luminance() > 0.4f) colors.Ink else colors.OnDark, textAlign = align.text)
    }
}

internal val StoryAlign.text: TextAlign get() = when (this) { StoryAlign.Center -> TextAlign.Center; StoryAlign.Start -> TextAlign.Start; StoryAlign.End -> TextAlign.End }

/** [content] a su tamaño y encogido hasta caber entero, para enseñarlo en pequeño. Con [asPage], a lo ancho del lienzo. */
@Composable
internal fun Shrunk(modifier: Modifier = Modifier, asPage: Boolean = false, content: @Composable () -> Unit) {
    Layout({ Box { content() } }, modifier.clipToBounds().clearAndSetSemantics { }) { measurables, constraints ->
        val placed = measurables.single().measure(if (asPage) Constraints.fixedWidth(StoryLayout.WIDTH.dp.roundToPx()) else Constraints())
        val fits = minOf(constraints.maxWidth / placed.width.coerceAtLeast(1).toFloat(), constraints.maxHeight / placed.height.coerceAtLeast(1).toFloat(), 1f)
        layout(constraints.maxWidth, constraints.maxHeight) {
            placed.placeWithLayer((constraints.maxWidth - placed.width) / 2, (constraints.maxHeight - placed.height) / 2) {
                scaleX = fits
                scaleY = fits
            }
        }
    }
}
