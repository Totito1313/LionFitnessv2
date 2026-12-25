package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Al volver del enlace del correo: la contraseña nueva, encima de lo que haya. Cerrarla deja la de antes. */
@Composable
fun NewPassword(viewModel: NewPasswordViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val badLinks by viewModel.badLinks.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    val expired = stringResource(R.string.auth_link_expired)
    LaunchedEffect(badLinks) { if (badLinks > 0) toasts.show(expired, LionTone.Warning) }
    if (!state.isOpen) return
    var password by remember { mutableStateOf("") }
    val focus = LocalFocusManager.current
    LionSheet(viewModel::close, title = stringResource(R.string.auth_new_password), subtitle = stringResource(R.string.auth_new_password_note)) {
        PasswordField(password, { password = it }, stringResource(R.string.auth_new_password), stringResource(R.string.auth_password_rule)) { focus.clearFocus(); viewModel.save(password) }
        state.error?.let {
            Text(stringResource(it), Modifier.padding(start = LionSpace.x4, top = LionSpace.x8).semantics { liveRegion = LiveRegionMode.Polite }, LionTheme.colors.NegativeText, style = LionType.secondary)
        }
        LionButton(stringResource(R.string.common_save), { focus.clearFocus(); viewModel.save(password) }, Modifier.fillMaxWidth().padding(top = LionSpace.x16), enabled = password.length >= MIN_PASSWORD, loading = state.isSaving)
    }
}
