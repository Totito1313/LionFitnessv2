package com.schwarckstudio.lionfitness.ui.screens.trainer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.AiProvider
import com.schwarckstudio.lionfitness.domain.logic.AiSetup
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Con qué IA se habla, la clave de la persona y qué se le cuenta. La clave no se vuelve a enseñar: solo se dice que está. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TrainerSetupSheet(state: TrainerUiState, viewModel: TrainerViewModel, onDismiss: () -> Unit) {
    var setup by remember { mutableStateOf(state.setup ?: AiSetup()) }
    var key by remember { mutableStateOf("") }
    var hasKey by remember { mutableStateOf(false) }
    val uris = LocalUriHandler.current
    LaunchedEffect(setup.provider) { hasKey = viewModel.hasKeyFor(setup) }
    LionSheet(onDismiss, title = stringResource(R.string.trainer_setup), subtitle = stringResource(R.string.trainer_setup_note)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Chips {
                AiProvider.entries.forEach { one ->
                    LionChip(if (one == AiProvider.Other) stringResource(R.string.trainer_other) else one.label, one == setup.provider, { if (one != setup.provider) { setup = setup.copy(provider = one, model = ""); key = "" } })
                }
            }
            if (setup.provider == AiProvider.Other) LionTextField(
                setup.base, { setup = setup.copy(base = it.trim().take(MostUrl)) }, label = stringResource(R.string.trainer_url), placeholder = "https://", help = stringResource(R.string.trainer_url_note),
                error = if (setup.base.isNotEmpty() && !setup.isSafe && setup.base.length > HTTPS) stringResource(R.string.trainer_url_unsafe) else null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, autoCorrectEnabled = false)
            )
            LionTextField(
                key, { key = it.trim().take(MostUrl) }, label = stringResource(R.string.trainer_key), placeholder = stringResource(if (hasKey) R.string.trainer_key_kept else R.string.trainer_key_hint), help = stringResource(R.string.trainer_key_note),
                error = state.keyProblem?.let { stringResource(it.text) }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
            )
            if (setup.provider.keys.isNotEmpty() && !hasKey && key.isEmpty()) LionButton(stringResource(R.string.trainer_get_key, setup.provider.label), { uris.openUri(setup.provider.keys) }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary)
            val canCheck = setup.isSafe && (hasKey || key.isNotBlank())
            Title(stringResource(R.string.trainer_model))
            val chosen = setup.model.ifEmpty { setup.provider.model }
            LionTextField(
                chosen, { setup = setup.copy(model = it.trim().take(MostUrl)) }, placeholder = stringResource(R.string.trainer_model_hint), keyboardOptions = KeyboardOptions(autoCorrectEnabled = false)
            )
            if (state.models.isNotEmpty()) Chips { state.models.take(MostModels).forEach { model -> LionChip(model, model == chosen, { setup = setup.copy(model = model) }) } }
            else LionButton(stringResource(R.string.trainer_check), { viewModel.check(setup, key) }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, enabled = canCheck, loading = state.isChecking)
            Title(stringResource(R.string.trainer_told))
            Chips { state.possible.forEach { part -> LionChip(part.label, part in setup.parts, { setup = setup.copy(parts = if (part in setup.parts) setup.parts - part else setup.parts + part) }) } }
            Text(stringResource(R.string.trainer_privacy), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            LionButton(stringResource(R.string.common_save), { viewModel.save(setup, key, onDismiss) }, Modifier.fillMaxWidth(), enabled = canCheck && chosen.isNotEmpty())
            if (state.isReady) LionButton(stringResource(R.string.trainer_forget), { viewModel.forget(onDismiss) }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
        }
    }
}

@Composable
private fun Title(text: String) = Text(text, Modifier.padding(top = LionSpace.x4), LionTheme.colors.TextPrimary, style = LionType.title)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chips(content: @Composable () -> Unit) = FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) { content() }

private const val MostUrl = 300
private const val HTTPS = 8
private const val MostModels = 24
