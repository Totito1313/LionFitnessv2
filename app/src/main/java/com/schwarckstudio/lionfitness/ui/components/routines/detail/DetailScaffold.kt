package com.schwarckstudio.lionfitness.ui.components.routines.detail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.ui.components.dialogs.QrCodeDialog
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.routines.ShareState
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo que se puede hacer con una rutina, un plan semanal o un programa desde su menú. */
class DetailActions(
    val onEdit: () -> Unit,
    val onDuplicate: () -> Unit,
    val onShare: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onDelete: () -> Unit,
    /** Dejar de seguir el plan, con el motivo si se escribe. Null si no está en uso. */
    val onStop: ((reason: String?) -> Unit)? = null,
    /** Dejarlo para seguir luego por donde iba. Null si no se puede. */
    val onPause: (() -> Unit)? = null,
    /** Qué más pasa al dejarlo, si pasa algo más. */
    val stopNote: String? = null
)

/** Aire entre las piezas de un detalle. */
val DetailSpacing = 12.dp

/** La estructura que comparten los detalles de rutina, plan semanal y programa. */
@Composable
fun DetailScaffold(
    kindName: String,
    isLoading: Boolean,
    error: String?,
    isFavorite: Boolean,
    actions: DetailActions,
    /** Los planes que lo incluyen: se avisa antes de borrarlo. */
    usedIn: List<String>,
    shareState: ShareState?,
    onShareDismiss: () -> Unit,
    onBack: () -> Unit,
    bottomButton: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var stopping by rememberSaveable { mutableStateOf(false) }
    ConfigureTopBar(
        title = kindName,
        onBackClick = onBack,
        menuItems = listOfNotNull(
            TopBarMenuItem(stringResource(R.string.common_edit), actions.onEdit, UiIcons.Edit),
            TopBarMenuItem(stringResource(R.string.detail_duplicate), actions.onDuplicate, UiIcons.Copy),
            TopBarMenuItem(
                stringResource(if (isFavorite) R.string.detail_remove_favorite else R.string.detail_add_favorite),
                actions.onToggleFavorite,
                if (isFavorite) UiIcons.HeartFilled else UiIcons.Heart
            ),
            TopBarMenuItem(stringResource(R.string.common_share), actions.onShare, UiIcons.Share),
            actions.onPause?.let { TopBarMenuItem(stringResource(R.string.program_pause), it, UiIcons.Pause) },
            actions.onStop?.let { TopBarMenuItem(stringResource(R.string.detail_stop), { stopping = true }, UiIcons.Close) },
            TopBarMenuItem(stringResource(R.string.common_delete), { confirmDelete = true }, UiIcons.Trash, LionTheme.colors.NegativeText)
        )
    )
    ShareResult(shareState, onShareDismiss)
    if (confirmDelete) {
        LionConfirmSheet(
            title = stringResource(R.string.detail_delete_title),
            message = if (usedIn.isEmpty()) stringResource(R.string.detail_delete_message)
            else stringResource(R.string.detail_delete_used_message, usedIn.joinToString(", ")),
            confirmText = stringResource(R.string.common_delete),
            onConfirm = { confirmDelete = false; actions.onDelete() },
            onDismissRequest = { confirmDelete = false },
            icon = UiIcons.Trash,
            destructive = true
        )
    }

    if (stopping) StopSheet(actions.stopNote, { stopping = false }, { stopping = false; actions.onStop?.invoke(it) })

    Box(Modifier.fillMaxSize()) {
        when {
            error != null -> LionEmpty(
                icon = UiIcons.Search,
                title = stringResource(R.string.detail_missing_title),
                message = error,
                hero = true,
                modifier = Modifier.align(Alignment.Center)
            ) { LionButton(stringResource(R.string.train_go_back), onBack) }

            isLoading -> LionSpinner(Modifier.align(Alignment.Center), size = LionSize.Loader)

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .statusBarsPadding()
                        .padding(horizontal = LionSpace.x16),
                    verticalArrangement = Arrangement.spacedBy(DetailSpacing)
                ) {
                    Spacer(Modifier.height(LionTheme.tokens.topBar.height.dp)) // La barra superior flota encima
                    content()
                    Spacer(Modifier.navigationBarsPadding().height(LionSpace.action))
                }
                BottomAction(Modifier.align(Alignment.BottomCenter), bottomButton)
            }
        }
    }
}

@Composable
private fun StopSheet(note: String?, onDismiss: () -> Unit, onStop: (String?) -> Unit) {
    var reason by rememberSaveable { mutableStateOf("") }
    LionSheet(onDismiss, title = stringResource(R.string.detail_stop_title), subtitle = note ?: stringResource(R.string.detail_stop_message)) {
        LionTextField(
            reason, { reason = it.take(200) }, placeholder = stringResource(R.string.detail_stop_hint),
            singleLine = false, minLines = 2
        )
        Spacer(Modifier.height(LionSpace.x16))
        LionButton(stringResource(R.string.detail_stop), { onStop(reason.trim().ifBlank { null }) }, Modifier.fillMaxWidth(), LionButtonStyle.Danger)
    }
}

/** El botón principal, fijo abajo; el contenido se desvanece detrás. */
@Composable
fun BottomAction(modifier: Modifier = Modifier, button: @Composable () -> Unit) {
    val background = LionTheme.colors.Background
    Box(
        modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(0f to background.copy(alpha = 0f), 0.45f to background.copy(alpha = 0.92f), 1f to background))
            .padding(start = LionSpace.x16, end = LionSpace.x16, top = LionSpace.x32, bottom = LionSpace.x16)
            .navigationBarsPadding()
    ) { button() }
}

@Composable
private fun ShareResult(state: ShareState?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    when (state) {
        ShareState.Creating, is ShareState.Ready -> QrCodeDialog((state as? ShareState.Ready)?.qr, onDismiss)
        ShareState.NeedsAccount -> LionConfirmSheet(
            title = stringResource(R.string.share_account_title),
            message = stringResource(R.string.share_account_message),
            confirmText = stringResource(R.string.settings_sign_in),
            onConfirm = { onDismiss(); navigator.navigate(Screen.Login) },
            onDismissRequest = onDismiss,
            icon = UiIcons.Share
        )
        ShareState.Failed -> {
            val message = stringResource(R.string.detail_share_error)
            LaunchedEffect(Unit) {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                onDismiss()
            }
        }
        null -> Unit
    }
}

class DetailStat(val label: String, val value: String, val unit: String? = null, val icon: ImageVector? = null)

@Composable
fun DetailStats(vararg stats: DetailStat) {
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        stats.forEach {
            StatCell(it.label, it.value, Modifier.weight(1f), it.unit, it.icon, color = LionTheme.colors.CardBackground)
        }
    }
}

/** Junta los músculos por su grupo en español: "quads" y "glutes" son "Piernas". */
fun groupMuscles(muscles: Map<String, Float>): Map<String, Float> =
    muscles.entries.groupBy(
        { (name, _) -> MuscleGroup.labelOf(name) },
        { it.value }
    ).mapValues { it.value.sum() }
