package com.schwarckstudio.lionfitness.ui.components.photos

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import coil3.compose.AsyncImage
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import java.io.File
import java.time.LocalDate

/** Las fotos de cuerpo se hacen de pie. */
const val PhotoRatio = 0.75f

@Composable
fun ProgressPhotoEntity.dayText(): String = LocalDate.ofEpochDay(day).text("dMMMy", appLocale)

/** Una foto con su fecha encima. */
@Composable
fun ProgressPhoto(photo: ProgressPhotoEntity, file: File, modifier: Modifier = Modifier, label: String? = photo.dayText(), labelAt: Alignment = Alignment.BottomStart) {
    Box(modifier.clip(LionShapes.Tile).background(LionTheme.colors.Cell)) {
        AsyncImage(file, stringResource(R.string.photos_of, photo.pose.label, photo.dayText()), Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        if (label != null) DayTag(label, Modifier.align(labelAt))
    }
}

@Composable
private fun DayTag(text: String, modifier: Modifier) {
    Text(
        text, modifier.padding(LionSpace.x8).background(LionTheme.colors.Sheet.copy(alpha = 0.72f), LionShapes.Pill).padding(horizontal = LionSpace.x8, vertical = LionSpace.x4),
        style = LionType.caption, color = LionTheme.colors.TextPrimary, maxLines = 1
    )
}

/** Dos fotos en el mismo sitio con una cortina en medio: al arrastrarla se ve una u otra. */
@Composable
fun PhotoCurtain(before: ProgressPhotoEntity, after: ProgressPhotoEntity, fileOf: (ProgressPhotoEntity) -> File, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableFloatStateOf(0.5f) }
    val description = stringResource(R.string.photos_curtain, before.dayText(), after.dayText())
    BoxWithConstraints(
        modifier.fillMaxWidth().aspectRatio(PhotoRatio).clip(LionShapes.Card).background(LionTheme.colors.Cell)
            .pointerInput(Unit) { detectHorizontalDragGestures { change, _ -> change.consume(); open = (change.position.x / size.width).coerceIn(0f, 1f) } }
            .progressSemantics(open).semantics { contentDescription = description; setProgress { open = it.coerceIn(0f, 1f); true } }
    ) {
        AsyncImage(fileOf(after), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        AsyncImage(fileOf(before), null, Modifier.fillMaxSize().drawWithContent { clipRect(right = size.width * open) { this@drawWithContent.drawContent() } }, contentScale = ContentScale.Crop)
        DayTag(before.dayText(), Modifier.align(Alignment.BottomStart))
        DayTag(after.dayText(), Modifier.align(Alignment.BottomEnd))
        val at = maxWidth * open
        Box(Modifier.offset(x = at - LionSpace.x2 / 2).width(LionSpace.x2).fillMaxHeight().background(LionTheme.colors.Paper))
        Row(
            Modifier.offset(x = at - LionSize.Medium / 2).align(Alignment.CenterStart).size(LionSize.Medium).background(LionTheme.colors.Paper, LionShapes.Pill),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Small).rotate(180f), LionTheme.colors.Ink)
            Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Small), LionTheme.colors.Ink)
        }
    }
}
