package com.schwarckstudio.lionfitness.ui.screens.pack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Pack
import com.schwarckstudio.lionfitness.domain.manager.PackState
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.QrCard
import com.schwarckstudio.lionfitness.ui.components.kit.rememberCodeScanner
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlinx.coroutines.delay

/** Entrenar con otros: abrir una sala, entrar en la de alguien o, ya dentro, su código y quién está. [invite]: la sala de un enlace que se tocó; no se entra sin preguntar. */
@Composable
fun PackSheet(onDismiss: () -> Unit, invite: String? = null, viewModel: PackViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.isLoading) return
    val pack = state.pack
    val isInside = pack.isActive && (invite == null || invite == pack.room)
    LionSheet(onDismiss, title = stringResource(R.string.pack_title), subtitle = stringResource(if (isInside) R.string.pack_inside else R.string.pack_how)) {
        if (isInside) Inside(state, viewModel, onDismiss) else Outside(state, invite, viewModel)
    }
}

@Composable
private fun Outside(state: PackUiState, invite: String?, viewModel: PackViewModel) = Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
    var name by rememberSaveable { mutableStateOf(state.name) }
    var code by rememberSaveable { mutableStateOf("") }
    val toasts = LocalToasts.current
    val notOurs = stringResource(R.string.pack_bad_code)
    val hasName = name.isNotBlank()
    val scan = rememberCodeScanner { read -> Pack.roomOf(read)?.let { viewModel.join(it, name) } ?: toasts.show(notOurs, LionTone.Warning) }
    LionTextField(name, { name = it.take(Pack.LONGEST_NAME) }, label = stringResource(R.string.pack_name), placeholder = stringResource(R.string.pack_name_hint), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
    if (invite != null) {
        LionButton(stringResource(R.string.pack_enter_room, spokenRoom(invite)), { viewModel.join(invite, name) }, Modifier.fillMaxWidth(), enabled = hasName)
        return@Column
    }
    LionButton(stringResource(R.string.pack_open), { viewModel.create(name) }, Modifier.fillMaxWidth(), icon = UiIcons.Users, enabled = hasName)
    LionButton(stringResource(R.string.pack_scan), scan, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Scan, enabled = hasName)
    LionTextField(
        code, { code = it.uppercase().take(LongestCode) }, label = stringResource(R.string.pack_code), placeholder = "ABCD-2345",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false)
    )
    Pack.roomOf(code)?.let { room -> LionButton(stringResource(R.string.pack_enter), { viewModel.join(room, name) }, Modifier.fillMaxWidth(), enabled = hasName) }
}

@Composable
private fun Inside(state: PackUiState, viewModel: PackViewModel, onDismiss: () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
    val pack = state.pack
    val room = pack.room ?: return@Column
    val navigator = LocalNavigator.current
    QrCard(Pack.LINK + room, spokenRoom(room), stringResource(R.string.pack_qr), draw = viewModel::qrOf)
    Offline(pack)
    val now = rememberClock(pack.mates)
    pack.mates.forEach { mate ->
        LionPill { PillHeader(mate.shownName(), listOfNotNull(mate.told(now, full = true), Pack.markOf(mate.status)?.told()).joinToString(". ")) { Initial(mate, LionTheme.colors.TextPrimary, LionTheme.colors.CardBackground) } }
    }
    val plan = pack.plan
    if (plan != null && !state.isSame) LionPill(onClick = { viewModel.doSame(plan) { onDismiss(); navigator.navigate(Screen.ActiveWorkout(it)) } }) {
        PillHeader(stringResource(R.string.pack_same), plan.routine.name) { SameIcon() }
    }
    LionSwitchRow(stringResource(R.string.pack_weight), state.showsWeight, viewModel::showWeight, subtitle = stringResource(R.string.pack_weight_note))
    Text(stringResource(R.string.pack_own), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary)
    LionButton(stringResource(R.string.pack_leave), { viewModel.leave(); onDismiss() }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary)
}

/** Entrar tarda un instante: solo si se alarga se dice que no hay conexión. */
@Composable
private fun Offline(pack: PackState) {
    var isSlow by remember { mutableStateOf(false) }
    LaunchedEffect(pack.isJoined) {
        isSlow = false
        if (!pack.isJoined) {
            delay(PATIENCE)
            isSlow = true
        }
    }
    if (isSlow) LionAlert(stringResource(R.string.pack_offline), tone = LionTone.Warning)
}

private const val PATIENCE = 6_000L
private const val LongestCode = 12

/** En dos trozos se dicta y se copia mejor. */
internal fun spokenRoom(room: String): String = room.chunked(4).joinToString("-")
