package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LegalNote
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Entrar, crear la cuenta o seguir sin ella. [onDone] decide a dónde se va después. */
@Composable
fun LoginScreen(onDone: () -> Unit, viewModel: AuthViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.isAuthenticated.collect { if (it) onDone() } }

    Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding()
                .widthIn(max = 480.dp).padding(horizontal = LionSpace.x20, vertical = LionSpace.x24),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painterResource(R.drawable.ic_launcher_logo), stringResource(R.string.app_logo_desc),
                Modifier.size(148.dp), tint = LionTheme.colors.TextPrimary
            )
            Spacer(Modifier.height(LionSpace.x16))
            Text(
                stringResource(if (state.isSignUp) R.string.auth_join_movement else R.string.auth_title),
                style = LionType.headline, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center
            )
            Text(
                stringResource(if (state.isSignUp) R.string.auth_subtitle_signup else R.string.auth_subtitle_login),
                style = LionType.body, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(LionSpace.x24))
            LionTabs(
                listOf(stringResource(R.string.auth_login_tab), stringResource(R.string.auth_create_account_button)), if (state.isSignUp) 1 else 0,
                { tab -> viewModel.edit { copy(isSignUp = tab == 1) } }
            )
            Spacer(Modifier.height(LionSpace.x16))
            Form(state, viewModel::edit, viewModel::submit)
            Spacer(Modifier.height(LionSpace.x16))
            LionButton(
                stringResource(if (state.isSignUp) R.string.auth_create_account_button else R.string.auth_enter_button), viewModel::submit,
                Modifier.fillMaxWidth(), enabled = state.canSubmit, loading = state.isLoading
            )
            if (!state.isSignUp) LionButton(stringResource(R.string.auth_forgot), viewModel::recover, Modifier.padding(top = LionSpace.x4), LionButtonStyle.Ghost, LionButtonSize.Small, enabled = !state.isLoading)
            Row(Modifier.padding(vertical = LionSpace.x18), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                Hairline(Modifier.weight(1f))
                Text(stringResource(R.string.auth_or), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                Hairline(Modifier.weight(1f))
            }
            LionButton(
                stringResource(R.string.auth_continue_google), viewModel::signInWithGoogle, Modifier.fillMaxWidth(),
                style = LionButtonStyle.Secondary, image = painterResource(R.drawable.ic_google_logo)
            )
            Spacer(Modifier.height(LionSpace.x8))
            LionButton(stringResource(R.string.auth_guest), { viewModel.continueAsGuest(onDone) }, Modifier.fillMaxWidth(), style = LionButtonStyle.Ghost)
            Text(
                stringResource(R.string.auth_guest_note), style = LionType.caption, color = LionTheme.colors.TextSecondary,
                textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 300.dp)
            )
            LegalNote(R.string.legal_accept_account, Modifier.padding(top = LionSpace.x18), align = TextAlign.Center)
        }
    }
}

@Composable
internal fun PasswordField(value: String, onChange: (String) -> Unit, placeholder: String, help: String?, onDone: () -> Unit) {
    var isShown by remember { mutableStateOf(false) }
    LionTextField(
        value, onChange, placeholder = placeholder, icon = UiIcons.Lock, help = help, visualTransformation = if (isShown) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done), keyboardActions = KeyboardActions { onDone() }
    ) {
        LionIconButton(
            if (isShown) UiIcons.EyeOff else UiIcons.Eye, stringResource(if (isShown) R.string.auth_hide_password else R.string.auth_show_password), { isShown = !isShown }, size = LionSize.Small
        )
    }
}

@Composable
private fun Form(state: AuthState, edit: (AuthState.() -> AuthState) -> Unit, onSubmit: () -> Unit) {
    val focus = LocalFocusManager.current
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        AnimatedVisibility(state.isSignUp) {
            LionTextField(
                state.name, { edit { copy(name = it) } }, placeholder = stringResource(R.string.auth_full_name), icon = UiIcons.User,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )
        }
        LionTextField(
            state.email, { edit { copy(email = it.trim()) } }, placeholder = stringResource(R.string.auth_email_hint), icon = UiIcons.Mail,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        PasswordField(state.password, { edit { copy(password = it) } }, stringResource(R.string.auth_password_hint), if (state.isSignUp) stringResource(R.string.auth_password_rule) else null) { focus.clearFocus(); onSubmit() }
        val note = state.message
        if (note != null) Text(
            stringResource(note), style = LionType.secondary,
            color = if (state.isError) LionTheme.colors.NegativeText else LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(horizontal = LionSpace.x4).semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}
