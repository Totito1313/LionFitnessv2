package com.schwarckstudio.lionfitness.ui.screens.photos

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PhotoPose
import com.schwarckstudio.lionfitness.domain.logic.seenFrom
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCalendar
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.photos.PhotoRatio
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.photoDay
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate
import kotlinx.coroutines.launch

private const val MostNote = 300

/** Hacer o elegir una foto y decir de qué es. [muscle] y [pose], lo que se estaba mirando; [onDay], el entreno al que acompaña o hoy. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddPhotoSheet(muscle: Muscle?, pose: PhotoPose?, viewModel: PhotosViewModel, onDay: LocalDate = LocalDate.now(), onDismiss: () -> Unit) {
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val failed = stringResource(R.string.photos_failed)
    val noCamera = stringResource(R.string.photos_no_camera)
    var photo by rememberSaveable { mutableStateOf<Uri?>(null) }
    var shot by rememberSaveable { mutableStateOf<Uri?>(null) }
    var day by rememberSaveable { mutableLongStateOf(onDay.toEpochDay()) }
    var from by rememberSaveable { mutableStateOf(pose ?: muscle?.seenFrom ?: PhotoPose.FRONT) }
    var of by rememberSaveable { mutableStateOf(muscle) }
    var note by rememberSaveable { mutableStateOf("") }
    var pickingDay by rememberSaveable { mutableStateOf(false) }
    var pickingMuscle by rememberSaveable { mutableStateOf(false) }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    val camera = rememberLauncherForActivityResult(TakePicture()) { taken -> if (taken) { photo = shot; day = onDay.toEpochDay() } }
    val gallery = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> if (uri != null) photo = uri }
    // Una foto de hace meses va en su día, no en el de hoy
    LaunchedEffect(photo) { photo?.takeIf { it != shot }?.let { context.photoDay(it) }?.let { day = it.toEpochDay() } }

    LionSheet(onDismiss, title = stringResource(R.string.photos_add), subtitle = stringResource(R.string.photos_add_note), scrolls = false) {
        val chosen = photo
        if (chosen == null) {
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                Text(stringResource(R.string.photos_tips), style = LionType.body, color = LionTheme.colors.TextPrimary)
                LionButton(
                    stringResource(R.string.photos_camera),
                    { runCatching { viewModel.forCamera().also { shot = it; camera.launch(it) } }.onFailure { toasts.show(noCamera, LionTone.Danger) } }, Modifier.fillMaxWidth(), icon = UiIcons.Camera
                )
                LionButton(
                    stringResource(R.string.photos_gallery), { gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary
                )
            }
            return@LionSheet
        }
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
                AsyncImage(
                    chosen, stringResource(R.string.photos_chosen), Modifier.weight(1f).aspectRatio(PhotoRatio).clip(LionShapes.Tile).background(LionTheme.colors.Cell), contentScale = ContentScale.Crop
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    PhotoPose.entries.forEach { one -> LionChip(one.label, one == from, { from = one }) }
                }
            }
            LionRow(
                stringResource(R.string.photos_day), icon = UiIcons.Calendar, value = LocalDate.ofEpochDay(day).text("dMMMy", appLocale), onClick = { pickingDay = !pickingDay }
            )
            if (pickingDay) LionCalendar(LocalDate.ofEpochDay(day), { day = it.toEpochDay(); pickingDay = false }, LocalDate.now(), to = LocalDate.now())
            LionRow(
                stringResource(R.string.photos_muscle), icon = UiIcons.Target, value = of?.label ?: stringResource(R.string.photos_whole), onClick = { pickingMuscle = !pickingMuscle }
            )
            if (pickingMuscle) FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                LionChip(stringResource(R.string.photos_whole), of == null, { of = null; pickingMuscle = false })
                Muscle.entries.forEach { one -> LionChip(one.label, one == of, { of = one; pickingMuscle = false }) }
            }
            LionTextField(note, { note = it.take(MostNote) }, label = stringResource(R.string.feeling_note), placeholder = stringResource(R.string.photos_note_hint), singleLine = false)
        }
        LionButton(
            stringResource(R.string.common_save),
            {
                isSaving = true
                viewModel.add(chosen, LocalDate.ofEpochDay(day), from, of, note) { saved -> isSaving = false; if (saved) onDismiss() else toasts.show(failed, LionTone.Danger) }
            },
            Modifier.fillMaxWidth().padding(top = LionSpace.x16), loading = isSaving
        )
    }
}
