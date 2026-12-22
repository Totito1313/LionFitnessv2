package com.schwarckstudio.lionfitness.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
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
                .widthIn(max = 480.dp).padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painterResource(R.drawable.ic_launcher_logo), stringResource(R.string.app_logo_desc),
                Modifier.size(148.dp), tint = LionTheme.colors.TextPrimary
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(if (state.isSignUp) R.string.auth_join_movement else R.string.auth_title),
                style = LionType.display(34.sp, 42.sp), color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center
            )
            Text(
                stringResource(if (state.isSignUp) R.string.auth_subtitle_signup else R.string.auth_subtitle_login),
                style = LionType.body, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            LionTabs(
                listOf(stringResource(R.string.auth_login_tab), stringResource(R.string.auth_create_account_button)), if (state.isSignUp) 1 else 0,
                { tab -> viewModel.edit { copy(isSignUp = tab == 1) } }
            )
            Spacer(Modifier.height(16.dp))
            Form(state, viewModel::edit, viewModel::submit)
            Spacer(Modifier.height(16.dp))
            LionButton(
                stringResource(if (state.isSignUp) R.string.auth_create_account_button else R.string.auth_enter_button), viewModel::submit,
                Modifier.fillMaxWidth(), enabled = state.canSubmit, loading = state.isLoading
            )
            Row(Modifier.padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Hairline(Modifier.weight(1f))
                Text(stringResource(R.string.auth_or), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                Hairline(Modifier.weight(1f))
            }
            GoogleButton(viewModel::signInWithGoogle)
            Spacer(Modifier.height(8.dp))
            LionButton(stringResource(R.string.auth_guest), { viewModel.continueAsGuest(onDone) }, Modifier.fillMaxWidth(), style = LionButtonStyle.Ghost)
            Text(
                stringResource(R.string.auth_guest_note), style = LionType.caption, color = LionTheme.colors.TextSecondary,
                textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 300.dp)
            )
        }
    }
}

@Composable
private fun Form(state: AuthState, edit: (AuthState.() -> AuthState) -> Unit, onSubmit: () -> Unit) {
    var showPassword by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
        LionTextField(
            state.password, { edit { copy(password = it) } }, placeholder = stringResource(R.string.auth_password_hint), icon = UiIcons.Lock,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions { focus.clearFocus(); onSubmit() }
        ) {
            LionIconButton(
                if (showPassword) UiIcons.EyeOff else UiIcons.Eye, stringResource(if (showPassword) R.string.auth_hide_password else R.string.auth_show_password),
                { showPassword = !showPassword }, size = 36.dp, iconSize = 18.dp
            )
        }
        val note = state.message ?: R.string.auth_password_rule.takeIf { state.isSignUp }
        if (note != null) Text(
            stringResource(note), style = LionType.secondary,
            color = if (state.message != null && state.isError) LionTheme.colors.NegativeText else LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp).semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Composable
private fun GoogleButton(onClick: () -> Unit) {
    LionCard(
        Modifier.fillMaxWidth().height(54.dp), shape = LionShapes.Pill, contentPadding = PaddingValues(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally, onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(R.drawable.ic_google_logo), null, Modifier.size(20.dp))
            Text(stringResource(R.string.auth_continue_google), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
        }
    }
}
