package com.schwarckstudio.lionfitness.ui.screens.settings

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.LiveDoor
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.domain.logic.LiveMoment
import com.schwarckstudio.lionfitness.domain.logic.liveDoor
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadio
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

@get:StringRes
internal val LiveLook.label: Int
    get() = when (this) { LiveLook.Clock -> R.string.live_clock; LiveLook.Sets -> R.string.live_sets; LiveLook.Filling -> R.string.live_filling; LiveLook.Figures -> R.string.live_figures; LiveLook.Muscle -> R.string.live_muscle }

@get:StringRes
private val LiveLook.note: Int
    get() = when (this) { LiveLook.Clock -> R.string.live_clock_note; LiveLook.Sets -> R.string.live_sets_note; LiveLook.Filling -> R.string.live_filling_note; LiveLook.Figures -> R.string.live_figures_note; LiveLook.Muscle -> R.string.live_muscle_note }

@get:StringRes
private val LiveMoment.label: Int
    get() = when (this) { LiveMoment.Working -> R.string.live_working; LiveMoment.Resting -> R.string.live_resting }

/** Las formas que sabe enseñar este teléfono en ese momento. */
internal fun liveLooks(moment: LiveMoment, sdk: Int = Build.VERSION.SDK_INT): List<LiveLook> = when {
    sdk >= Build.VERSION_CODES.CINNAMON_BUN -> moment.looks
    sdk >= Build.VERSION_CODES.BAKLAVA -> moment.looks - LiveLook.Figures
    else -> listOf(LiveLook.Clock)
}

/** Elegir la notificación en vivo viéndola: una forma para la serie y otra para el descanso, y cada una se lanza de verdad en la barra. */
@Composable
internal fun LiveLookSheet(viewModel: SettingsViewModel, onClose: () -> Unit) {
    val plan by viewModel.livePlan.collectAsStateWithLifecycle()
    val playing by viewModel.playing.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var moment by rememberSaveable { mutableStateOf(LiveMoment.Working) }
    LionSheet({ viewModel.tryLook(null); onClose() }, title = stringResource(R.string.settings_live), subtitle = stringResource(R.string.live_how)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            // Lo primero, que abajo no se veía
            var door by remember { mutableStateOf(context.liveDoor()) }
            LifecycleResumeEffect(Unit) { door = context.liveDoor(); onPauseOrDispose { } }
            if (door != LiveDoor.Open) LionCell(Modifier.fillMaxWidth(), shape = LionShapes.Card) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    IconCircle(UiIcons.Bell, color = LionTheme.colors.WarningText)
                    Text(stringResource(door.note), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.secondary)
                    LionButton(stringResource(R.string.live_allow), { context.open(door) }, size = LionButtonSize.Small)
                }
            }
            LionTabs(LiveMoment.entries.map { stringResource(it.label) }, moment.ordinal, { moment = LiveMoment.entries[it] })
            liveLooks(moment).forEach { look ->
                val isPlaying = playing == moment to look
                LionPill(onClick = { viewModel.setLiveLook(moment, look) }) {
                    LionRadio(look == plan[moment], Modifier.padding(start = LionSpace.x4))
                    Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                        Text(stringResource(look.label), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary)
                        Text(stringResource(look.note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                    }
                    LionButton(
                        stringResource(if (isPlaying) R.string.live_stop else R.string.live_try), { viewModel.tryLook((moment to look).takeIf { !isPlaying }) }, style = if (isPlaying) LionButtonStyle.Primary else LionButtonStyle.Secondary, size = LionButtonSize.Small
                    )
                }
            }
        }
    }
}

private fun Context.liveDoor(): LiveDoor {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return LiveDoor.Open
    return liveDoor(
        // No está documentado: si no existe, no es un Samsung o ya no se llama así, y manda el permiso de Android
        forAllApps = runCatching { Settings.Secure.getInt(contentResolver, "enable_notification_nowbar_test") }.getOrNull(),
        hasDeveloperOptions = Settings.Global.getInt(contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1,
        canPromote = getSystemService(NotificationManager::class.java).canPostPromotedNotifications()
    )
}

@get:StringRes
private val LiveDoor.note: Int
    get() = when (this) { LiveDoor.SamsungSwitch -> R.string.live_samsung; LiveDoor.SamsungHidden -> R.string.live_samsung_hidden; else -> R.string.live_blocked }

/** No todos los teléfonos tienen esas páginas: si falta la primera, la siguiente. */
private fun Context.open(door: LiveDoor) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return
    val pages = when (door) {
        LiveDoor.SamsungSwitch -> listOf(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, Settings.ACTION_SETTINGS)
        LiveDoor.SamsungHidden -> listOf(Settings.ACTION_DEVICE_INFO_SETTINGS, Settings.ACTION_SETTINGS)
        else -> listOf(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS, Settings.ACTION_APP_NOTIFICATION_SETTINGS)
    }
    pages.firstOrNull { page ->
        runCatching { startActivity(Intent(page).apply { if (door == LiveDoor.Permission) putExtra(Settings.EXTRA_APP_PACKAGE, packageName) }) }.isSuccess
    }
}
