package com.schwarckstudio.lionfitness.ui.screens.share

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.AiLink
import com.schwarckstudio.lionfitness.data.repository.AiLinkRepository
import com.schwarckstudio.lionfitness.data.repository.ServerException
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.share.copyText
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.agoText
import com.schwarckstudio.lionfitness.util.appLocale
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [url]: solo recién creado; al cerrar la hoja ya no se puede volver a ver. */
data class AiLinkUiState(val isWorking: Boolean = true, val link: AiLink? = null, val url: String? = null, val failed: Boolean = false)

@HiltViewModel
class AiLinkViewModel @Inject constructor(private val links: AiLinkRepository) : ViewModel() {
    private val _state = MutableStateFlow(AiLinkUiState())
    val state = _state.asStateFlow()

    init {
        act { AiLinkUiState(link = links.current()) }
    }

    fun create() = act { AiLinkUiState(url = links.create()) }

    fun drop() = act { links.drop(); AiLinkUiState() }

    private fun act(call: suspend () -> AiLinkUiState) {
        _state.update { it.copy(isWorking = true, failed = false) }
        viewModelScope.launch {
            try {
                _state.value = call().copy(isWorking = false)
            } catch (e: ServerException) {
                Log.i("AiLink", "No salió: ${if (e.said == null) "sin conexión" else "el servidor dijo que no"}")
                _state.update { it.copy(isWorking = false, failed = true) }
            }
        }
    }
}

/** Un enlace para pegarlo en otra IA. Se dice qué puede ver, y se retira cuando se quiera. */
@Composable
fun AiLinkSheet(viewModel: AiLinkViewModel = hiltViewModel(), onDismiss: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val copied = stringResource(R.string.ai_link_copied)
    val failed = stringResource(R.string.gym_problem_offline)
    LaunchedEffect(state.failed) { if (state.failed) toasts.show(failed, LionTone.Warning) }
    LionSheet(onDismiss, title = stringResource(R.string.ai_link_title)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Text(stringResource(R.string.ai_link_text), color = LionTheme.colors.TextSecondary, style = LionType.body)
            val url = state.url
            val link = state.link
            if (url != null) {
                Text(
                    url, Modifier.fillMaxWidth().clip(LionShapes.Cell).background(LionTheme.colors.Cell).padding(LionSpace.x14), LionTheme.colors.TextPrimary, style = LionType.secondary, maxLines = 3, overflow = TextOverflow.Ellipsis
                )
                Text(stringResource(R.string.ai_link_care), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
                LionButton(stringResource(R.string.ai_link_copy), { context.copyText(url); toasts.show(copied, LionTone.Success) }, Modifier.fillMaxWidth())
            } else if (link != null) {
                val locale = appLocale
                Text(
                    link.usedAt?.let { stringResource(R.string.ai_link_used, it.agoText(locale).lowercase(locale)) } ?: stringResource(R.string.ai_link_unused, link.madeAt.agoText(locale).lowercase(locale)),
                    color = LionTheme.colors.TextPrimary, style = LionType.body
                )
                LionButton(stringResource(R.string.ai_link_other), viewModel::create, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, loading = state.isWorking)
            } else LionButton(stringResource(R.string.ai_link_create), viewModel::create, Modifier.fillMaxWidth(), loading = state.isWorking)
            if (url != null || link != null) LionButton(stringResource(R.string.ai_link_drop), viewModel::drop, Modifier.fillMaxWidth(), LionButtonStyle.Danger, enabled = !state.isWorking)
        }
    }
}
