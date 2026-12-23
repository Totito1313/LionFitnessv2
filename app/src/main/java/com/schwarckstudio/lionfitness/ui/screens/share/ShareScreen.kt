package com.schwarckstudio.lionfitness.ui.screens.share

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ShareBack
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.share.ShareCanvas
import com.schwarckstudio.lionfitness.ui.components.share.ShareCapture
import com.schwarckstudio.lionfitness.ui.components.share.ShareCard
import com.schwarckstudio.lionfitness.ui.components.share.copyImage
import com.schwarckstudio.lionfitness.ui.components.share.readPhoto
import com.schwarckstudio.lionfitness.ui.components.share.saveToGallery
import com.schwarckstudio.lionfitness.ui.components.share.shareImage
import com.schwarckstudio.lionfitness.ui.components.share.shareText
import com.schwarckstudio.lionfitness.ui.components.share.shareWords
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.YearMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch

/** La tarjeta que se va a compartir, a la vista, y debajo todo lo que se le puede cambiar. */
@Composable
fun ShareScreen(topic: ShareTopic, id: String?, viewModel: ShareViewModel = hiltViewModel()) {
    var month by rememberSaveable { mutableStateOf<String?>(null) }
    val subject = ShareSubject(topic, month ?: id)
    LaunchedEffect(subject) { viewModel.show(subject) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val title = stringResource(R.string.common_share)
    val data = state.data
    // Lo que quede de otra tarjeta no se enseña ni un momento
    if (state.subject?.topic != topic || (topic != ShareTopic.Month && state.subject != subject)) {
        ConfigureTopBar(title, onBackClick = { navigator.back() })
        return
    }
    if (data == null) {
        ConfigureTopBar(title, onBackClick = { navigator.back() })
        Box(Modifier.fillMaxSize().padding(barsPadding()), contentAlignment = Alignment.Center) {
            LionEmpty(UiIcons.Share, stringResource(R.string.share_empty_title), stringResource(R.string.share_empty_message), hero = true)
        }
        return
    }
    Editor(state, data, { viewModel.setLook(topic, it) }) { month = it.toString() }
}

@Composable
private fun Editor(state: ShareUiState, data: ShareData, onLook: (ShareLook?) -> Unit, onMonth: (YearMonth) -> Unit) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val scope = rememberCoroutineScope()
    val capture = remember { ShareCapture() }
    val look = state.look
    var photoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val photo by produceState<ImageBitmap?>(null, photoUri) { value = photoUri?.let { context.readPhoto(it) } }
    val pickPhoto = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            photoUri = uri
            onLook(look.copy(back = ShareBack.Photo))
        }
    }
    // Qué se está haciendo con la imagen, para no pedirla dos veces
    var busy by remember { mutableStateOf(false) }
    val words = shareWords(data)
    val file = "LionFitness ${words.title}".replace(Regex("[^\\p{L}\\p{N} -]"), "").trim()
    val failed = stringResource(R.string.share_failed)
    val saved = stringResource(R.string.share_saved)
    val copied = stringResource(R.string.share_copied)
    fun use(done: String?, action: suspend (ImageBitmap) -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                action(capture.image())
                if (done != null) toasts.show(done, LionTone.Success)
            } catch (stopped: CancellationException) {
                // Pedirla y que no llegue también se cancela así: solo se calla si la pantalla se fue
                if (stopped !is TimeoutCancellationException) throw stopped
                toasts.show(failed, LionTone.Danger)
            } catch (_: Exception) {
                toasts.show(failed, LionTone.Danger)
            } finally {
                busy = false
            }
        }
    }

    ConfigureTopBar(
        stringResource(R.string.common_share), onBackClick = { navigator.back() },
        menuItems = listOfNotNull(
            TopBarMenuItem(stringResource(R.string.share_as_text), { context.shareText(words.plain()) }, UiIcons.Note),
            if (look != ShareLook()) TopBarMenuItem(stringResource(R.string.share_reset), { onLook(null) }, UiIcons.Undo) else null
        )
    )
    Column(Modifier.fillMaxSize().padding(barsPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x12), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            ShareCanvas(capture, Modifier.clip(LionShapes.Tile).then(if (look.back == ShareBack.Clear) Modifier.checkered() else Modifier)) {
                ShareCard(data, look, state.person.takeIf { look.named }, photo)
            }
        }
        ShareControls(
            data, look, state.months, state.person, photo != null, onLook, onMonth
        ) { pickPhoto.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10), verticalAlignment = Alignment.CenterVertically) {
            LionIconButton(UiIcons.Copy, stringResource(R.string.share_copy), { use(copied) { context.copyImage(it, file) } }, enabled = !busy)
            LionIconButton(UiIcons.Save, stringResource(R.string.share_save), { use(saved) { context.saveToGallery(it, file) } }, enabled = !busy)
            LionButton(stringResource(R.string.common_share), { use(null) { context.shareImage(it, file) } }, Modifier.weight(1f), icon = UiIcons.Share, loading = busy)
        }
    }
}

/** El tablero de siempre para lo transparente. No sale en la imagen. */
@Composable
private fun Modifier.checkered(): Modifier {
    val one = LionTheme.colors.Track
    val other = LionTheme.colors.CardBackground
    return drawBehind {
        val cell = CheckSize.toPx()
        drawRect(other)
        for (row in 0..(size.height / cell).toInt()) for (column in (row % 2)..(size.width / cell).toInt() step 2) {
            drawRect(one, Offset(column * cell, row * cell), Size(cell, cell))
        }
    }
}

private val CheckSize = 8.dp
