package com.schwarckstudio.lionfitness.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.health.connect.client.PermissionController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.health.HealthStatus
import com.schwarckstudio.lionfitness.data.health.HealthStore
import com.schwarckstudio.lionfitness.data.health.HealthSync
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.HealthPart
import com.schwarckstudio.lionfitness.domain.logic.LegalPage
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.rememberPageOpener
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [on]: lo que está encendido y además tiene permiso, que se puede quitar desde Android sin que la app se entere. */
data class HealthUiState(val status: HealthStatus = HealthStatus.Unsupported, val on: Set<HealthPart> = emptySet())

@HiltViewModel
class HealthViewModel @Inject constructor(private val store: HealthStore, private val sync: HealthSync, private val settings: SettingsRepository) : ViewModel() {
    private val allowed = MutableStateFlow(HealthStatus.Unsupported to emptySet<HealthPart>())

    val state: StateFlow<HealthUiState> = combine(settings.healthParts, allowed) { parts, (status, allowed) -> HealthUiState(status, parts intersect allowed) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HealthUiState())

    fun look() {
        viewModelScope.launch { allowed.value = store.status to HealthPart.entries.filter { store.allows(it) }.toSet() }
    }

    fun permissionsFor(part: HealthPart) = store.permissionsFor(part)

    /** Tras pedir los permisos: se enciende solo si los dieron. [onDenied]: dijeron que no. */
    fun turnOn(part: HealthPart, onDenied: () -> Unit) {
        viewModelScope.launch {
            val isAllowed = store.allows(part)
            look()
            if (!isAllowed) return@launch onDenied()
            settings.setHealthPart(part, true)
            sync.sync()
        }
    }

    fun turnOff(part: HealthPart) {
        viewModelScope.launch { settings.setHealthPart(part, false) }
    }
}

private enum class HealthRow(val part: HealthPart, @StringRes val title: Int, @StringRes val note: Int) {
    Workouts(HealthPart.Workouts, R.string.health_workouts, R.string.health_workouts_note),
    Body(HealthPart.Body, R.string.health_body, R.string.health_body_note),
    Pulse(HealthPart.Pulse, R.string.health_pulse, R.string.health_pulse_note),
    Rest(HealthPart.Rest, R.string.health_rest, R.string.health_rest_note)
}

/** Lo que se cruza con el reloj, la báscula y las demás apps de salud. Cada cosa pide su permiso al encenderla. */
@Composable
fun HealthSection(viewModel: HealthViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toasts = LocalToasts.current
    LifecycleResumeEffect(Unit) {
        viewModel.look()
        onPauseOrDispose { }
    }
    var asking by rememberSaveable { mutableStateOf<HealthPart?>(null) }
    var refused by rememberSaveable { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) {
        asking?.let { part -> viewModel.turnOn(part) { refused = true } }
        asking = null
    }
    val denied = stringResource(R.string.health_denied)
    LaunchedEffect(refused) {
        if (refused) toasts.show(denied, LionTone.Warning)
        refused = false
    }
    if (state.status == HealthStatus.Unsupported) return
    LionGroup(stringResource(R.string.health_title)) {
        if (state.status == HealthStatus.Missing) {
            val noStore = stringResource(R.string.health_no_store)
            LionRow(stringResource(R.string.health_install), icon = UiIcons.HeartFilled, subtitle = stringResource(R.string.health_install_note), onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=com.google.android.apps.healthdata".toUri()))
                } catch (e: ActivityNotFoundException) {
                    toasts.show(noStore, LionTone.Warning)
                }
            })
            return@LionGroup
        }
        HealthRow.entries.forEachIndexed { index, row ->
            if (index > 0) RowDivider()
            LionSwitchRow(
                stringResource(row.title), row.part in state.on, { on ->
                    if (on) {
                        asking = row.part
                        ask.launch(viewModel.permissionsFor(row.part))
                    } else viewModel.turnOff(row.part)
                }, subtitle = stringResource(row.note)
            )
        }
    }
}

/** Para qué se usa cada dato de salud. Lo pide Android, y se abre desde la pantalla de permisos de Health Connect. */
@Composable
fun HealthPrivacySheet(onDismiss: () -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.health_privacy), subtitle = stringResource(R.string.health_title)) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        listOf(R.string.health_privacy_workouts, R.string.health_privacy_body, R.string.health_privacy_pulse, R.string.health_privacy_rest, R.string.health_privacy_where).forEach {
            Text(stringResource(it), color = LionTheme.colors.TextPrimary, style = LionType.body)
        }
        val open = rememberPageOpener()
        LionButton(stringResource(R.string.legal_privacy), { open(LegalPage.Privacy.url) }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary)
    }
}
