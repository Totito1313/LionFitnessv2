package com.schwarckstudio.lionfitness.ui.screens.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.CloudOutcome
import com.schwarckstudio.lionfitness.data.repository.CloudStatus
import com.schwarckstudio.lionfitness.ui.components.kit.LionHoldToConfirm
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate

/** Cómo va la copia en la nube. Solo sale a quien la tiene. */
@Composable
internal fun CloudRows(viewModel: ProfileViewModel) {
    val cloud by viewModel.cloudStatus.collectAsStateWithLifecycle()
    var joining by rememberSaveable { mutableStateOf(false) }
    if (!cloud.isActive) return
    val isMixed = cloud.outcome == CloudOutcome.OtherPerson
    LionRow(stringResource(R.string.cloud_title), icon = UiIcons.Share, subtitle = cloud.text(), onClick = { if (isMixed) joining = true else viewModel.syncNow() })
    RowDivider()
    if (joining) LionConfirmSheet(
        title = stringResource(R.string.cloud_join_title), message = stringResource(R.string.cloud_join_message), confirmText = stringResource(R.string.cloud_join),
        onConfirm = { joining = false; viewModel.adoptPhone() }, onDismissRequest = { joining = false }, icon = UiIcons.User
    )
}

@Composable
private fun CloudStatus.text(): String = when {
    isWorking -> stringResource(R.string.cloud_working)
    outcome == CloudOutcome.OtherPerson -> stringResource(R.string.cloud_mixed)
    outcome == CloudOutcome.AppIsOld -> stringResource(R.string.cloud_old_app)
    pending > 0 && outcome == CloudOutcome.Offline -> pluralStringResource(R.plurals.cloud_offline, pending, pending)
    pending > 0 -> pluralStringResource(R.plurals.cloud_pending, pending, pending)
    lastSync != null -> lastSync.toLocalDate().let { if (it == LocalDate.now()) stringResource(R.string.cloud_done_today) else stringResource(R.string.cloud_done, it.text("dMMMM", appLocale)) }
    else -> stringResource(R.string.cloud_waiting)
}

/** Borrar la cuenta no se puede deshacer: hay que mantener pulsado. Dice qué se va y qué se queda. */
@Composable
internal fun DeleteAccountSheet(onDismiss: () -> Unit, onDelete: (onFailed: () -> Unit) -> Unit) {
    val toasts = LocalToasts.current
    val failed = stringResource(R.string.account_delete_failed)
    var working by remember { mutableStateOf(false) }
    LionSheet(onDismiss, title = stringResource(R.string.account_delete)) {
        Text(stringResource(R.string.account_delete_message), Modifier.padding(bottom = LionSpace.x18), LionTheme.colors.TextPrimary, style = LionType.body)
        LionHoldToConfirm(stringResource(R.string.account_delete_hold), { working = true; onDelete { working = false; toasts.show(failed, LionTone.Warning) } }, Modifier.fillMaxWidth(), enabled = !working)
        Text(stringResource(R.string.account_delete_undo), Modifier.fillMaxWidth().padding(top = LionSpace.x12), LionTheme.colors.TextSecondary, style = LionType.secondary, textAlign = TextAlign.Center)
    }
}
