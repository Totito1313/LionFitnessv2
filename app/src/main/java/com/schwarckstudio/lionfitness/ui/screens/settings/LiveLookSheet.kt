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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadio
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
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

/** Las formas que sabe enseñar este teléfono. */
internal fun liveLooks(sdk: Int = Build.VERSION.SDK_INT): List<LiveLook> = when {
    sdk >= Build.VERSION_CODES.CINNAMON_BUN -> LiveLook.entries
    sdk >= Build.VERSION_CODES.BAKLAVA -> LiveLook.entries - LiveLook.Figures
    else -> listOf(LiveLook.Clock)
}

/** Elegir la notificación en vivo viéndola: cada una se lanza de verdad en la barra, con una serie y un descanso de muestra. */
@Composable
internal fun LiveLookSheet(viewModel: SettingsViewModel, onClose: () -> Unit) {
    val chosen by viewModel.liveLook.collectAsStateWithLifecycle()
    val playing by viewModel.playing.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LionSheet({ viewModel.tryLook(null); onClose() }, title = stringResource(R.string.settings_live), subtitle = stringResource(R.string.live_how)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            // Lo primero, que abajo no se veía. Se dice como posibilidad: hay teléfonos que contestan que no y aun así la enseñan
            var allowed by remember { mutableStateOf(context.canPromote()) }
            LifecycleResumeEffect(Unit) { allowed = context.canPromote(); onPauseOrDispose { } }
            if (!allowed) LionCell(Modifier.fillMaxWidth(), shape = LionShapes.Card) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    IconCircle(UiIcons.Bell, color = LionTheme.colors.WarningText)
                    Text(stringResource(R.string.live_blocked), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.secondary)
                    LionButton(stringResource(R.string.live_allow), { context.openPromotion() }, size = LionButtonSize.Small)
                }
            }
            liveLooks().forEach { look ->
                LionPill(onClick = { viewModel.setLiveLook(look) }) {
                    LionRadio(look == chosen, Modifier.padding(start = LionSpace.x4))
                    Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                        Text(stringResource(look.label), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary)
                        Text(stringResource(look.note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                    }
                    LionButton(
                        stringResource(if (playing == look) R.string.live_stop else R.string.live_try), { viewModel.tryLook(look.takeIf { playing != look }) }, style = if (playing == look) LionButtonStyle.Primary else LionButtonStyle.Secondary, size = LionButtonSize.Small
                    )
                }
            }
        }
    }
}

/** Si el teléfono deja ponerla arriba y en la pantalla de bloqueo. Donde no se puede preguntar, tampoco hay nada que arreglar. */
private fun Context.canPromote(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA || getSystemService(NotificationManager::class.java).canPostPromotedNotifications()

/** No todos los teléfonos tienen esa página: si no está, la de las notificaciones de la app. */
private fun Context.openPromotion() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return
    listOf(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS, Settings.ACTION_APP_NOTIFICATION_SETTINGS).firstOrNull { action ->
        runCatching { startActivity(Intent(action).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)) }.isSuccess
    }
}
