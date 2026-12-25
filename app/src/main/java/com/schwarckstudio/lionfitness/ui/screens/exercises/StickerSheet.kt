package com.schwarckstudio.lionfitness.ui.screens.exercises

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.isSteadyTag
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.nfc.NfcReader
import com.schwarckstudio.lionfitness.ui.components.nfc.NfcState
import com.schwarckstudio.lionfitness.ui.components.nfc.nfcState
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Cómo va la grabación. [Linked]: la etiqueta ya traía lo de otro, así que no se borra: se recuerda su número. */
private enum class Recording { Waiting, Written, Linked, Failed, Unusable }

/** Grabar [link] en una pegatina, para pegarla en una máquina o en la puerta. */
@Composable
internal fun StickerSheet(link: String, name: String, onLink: (tag: String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val haptics = rememberLionHaptics()
    var nfc by remember { mutableStateOf(nfcState(context)) }
    var step by remember { mutableStateOf(Recording.Waiting) }
    LifecycleResumeEffect(Unit) {
        nfc = nfcState(context)
        onPauseOrDispose { }
    }
    if (nfc == NfcState.On) NfcReader { tag ->
        step = when {
            tag.isFree -> if (tag.write(link)) Recording.Written else Recording.Failed
            isSteadyTag(tag.uid) -> { onLink(tag.number); Recording.Linked }
            else -> Recording.Unusable
        }
    }
    LaunchedEffect(step) { if (step == Recording.Written || step == Recording.Linked) haptics.confirm() else if (step != Recording.Waiting) haptics.tick() }
    LionSheet(onDismiss, title = stringResource(R.string.sticker_title), subtitle = name.replaceFirstChar { it.uppercase() }) {
        val isDone = step == Recording.Written || step == Recording.Linked
        AnimatedContent(if (nfc == NfcState.On) step else null, Modifier.fillMaxWidth(), label = "sticker") { shown ->
            Column(Modifier.fillMaxWidth().padding(vertical = LionSpace.x14), Arrangement.spacedBy(LionSpace.x14), Alignment.CenterHorizontally) {
                val (icon, color, text) = when (shown) {
                    null -> Triple(UiIcons.Warning, LionTheme.colors.WarningText, R.string.sticker_off)
                    Recording.Waiting -> Triple(UiIcons.Sticker, LionTheme.colors.InfoText, R.string.sticker_wait)
                    Recording.Written -> Triple(UiIcons.Check, LionTheme.colors.PositiveText, R.string.sticker_written)
                    Recording.Linked -> Triple(UiIcons.Check, LionTheme.colors.PositiveText, R.string.sticker_linked)
                    Recording.Failed -> Triple(UiIcons.Warning, LionTheme.colors.WarningText, R.string.sticker_failed)
                    Recording.Unusable -> Triple(UiIcons.Warning, LionTheme.colors.WarningText, R.string.sticker_unusable)
                }
                IconCircle(icon, color = color, size = LionSize.Tile)
                Text(stringResource(text), color = LionTheme.colors.TextPrimary, style = LionType.body, textAlign = TextAlign.Center)
            }
        }
        if (nfc == NfcState.Off) LionButton(stringResource(R.string.sticker_turn_on), { context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS)) }, Modifier.fillMaxWidth())
        else LionButton(stringResource(if (isDone) R.string.kit_done else R.string.kit_cancel), onDismiss, Modifier.fillMaxWidth(), if (isDone) LionButtonStyle.Primary else LionButtonStyle.Secondary)
    }
}
