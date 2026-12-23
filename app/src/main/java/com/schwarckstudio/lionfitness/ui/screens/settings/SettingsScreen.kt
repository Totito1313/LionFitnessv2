package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.ui.components.ProfilePhoto
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.BodyFont
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.TitleFont
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText

/** Lo que se elige de una lista en una hoja. */
private enum class Choice { Accent, Backdrop, Edges, Language, TitleFont, BodyFont, BodyForm }

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var choosing by rememberSaveable { mutableStateOf<Choice?>(null) }
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    ConfigureTopBar(stringResource(R.string.settings_title), onBackClick = { navigator.back() })

    val goToLogin = { viewModel.leave { navigator.replaceAll(Screen.Login) } }
    if (confirmLeave) {
        LionConfirmSheet(
            title = stringResource(R.string.settings_logout_title), message = stringResource(R.string.settings_logout_message),
            confirmText = stringResource(R.string.settings_logout), onConfirm = { confirmLeave = false; goToLogin() },
            onDismissRequest = { confirmLeave = false }, icon = UiIcons.User, destructive = true
        )
    }
    when (choosing) {
        Choice.Accent -> AccentSheet(state.appearance, viewModel::setOwnAccent) { choosing = null }
        Choice.Backdrop -> BackdropSheet(state.appearance, viewModel::setBackdrop, viewModel::setBackdropMoves, viewModel::setBackdropTrains, { choosing = null })
        Choice.Language -> ChoiceSheet(stringResource(R.string.settings_language), LANGUAGES.keys.toList(), state.language, { LANGUAGES.getValue(it) }, { choosing = null }, viewModel::setLanguage)
        Choice.Edges -> EdgeSheet(state.appearance.edges, viewModel::setEdges) { choosing = null }
        Choice.TitleFont -> ChoiceSheet(
            stringResource(R.string.settings_font_title), TitleFont.entries, state.appearance.titleFont, { it.label }, { choosing = null }, viewModel::setTitleFont
        )
        Choice.BodyFont -> ChoiceSheet(
            stringResource(R.string.settings_font_body), BodyFont.entries, state.appearance.bodyFont, { it.label }, { choosing = null }, viewModel::setBodyFont
        )
        Choice.BodyForm -> ChoiceSheet(
            stringResource(R.string.settings_body_form), listOf(null) + BodyForm.entries, state.bodyForm, { bodyFormText(it) }, { choosing = null }, viewModel::setBodyForm
        )
        null -> Unit
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)),
        verticalArrangement = Arrangement.spacedBy(LionSpace.x22)
    ) {
        AccountCard(state) { navigator.navigate(Screen.Profile) }

        LionRowGroup(stringResource(R.string.settings_yours)) {
            LionRow(stringResource(R.string.journal_title), icon = UiIcons.Note, subtitle = stringResource(R.string.journal_row_note), onClick = { navigator.navigate(Screen.Journal) })
            Hairline()
            LionRow(stringResource(R.string.challenges_title), icon = UiIcons.Trophy, onClick = { navigator.navigate(Screen.Challenges) })
            Hairline()
            LionRow(stringResource(R.string.tools_title), icon = UiIcons.Plates, subtitle = stringResource(R.string.tools_row_note), onClick = { navigator.navigate(Screen.Tools()) })
            Hairline()
            LionRow(stringResource(R.string.photos_title), icon = UiIcons.Camera, subtitle = stringResource(R.string.photos_private), onClick = { navigator.navigate(Screen.Photos()) })
        }

        LionRowGroup(stringResource(R.string.settings_appearance)) {
            LionTabs(
                listOf(R.string.settings_theme_system, R.string.settings_theme_light, R.string.settings_theme_dark).map { stringResource(it) },
                state.themeMode.ordinal, { viewModel.setTheme(ThemeMode.entries[it]) }, Modifier.padding(vertical = LionSpace.x10)
            )
            AccentPicker(state.appearance, viewModel::setAccent, { choosing = Choice.Accent }, viewModel::setAccentReach)
            Hairline()
            LionRow(stringResource(R.string.settings_backdrop), value = state.appearance.backdrop.label, onClick = { choosing = Choice.Backdrop })
            Hairline()
            LionSwitchRow(
                stringResource(R.string.settings_frost), state.appearance.frost, viewModel::setFrost,
                subtitle = stringResource(R.string.settings_frost_note)
            )
            Hairline()
            LionRow(stringResource(R.string.settings_edges), value = state.appearance.edges.label, onClick = { choosing = Choice.Edges })
            Hairline()
            LionRow(stringResource(R.string.island_title), subtitle = stringResource(R.string.island_row_note), onClick = { navigator.navigate(Screen.Island) })
            Hairline()
            LionRow(stringResource(R.string.settings_language), value = LANGUAGES[state.language], onClick = { choosing = Choice.Language })
            Hairline()
            LionRow(stringResource(R.string.settings_font_title), value = state.appearance.titleFont.label, onClick = { choosing = Choice.TitleFont })
            Hairline()
            LionRow(stringResource(R.string.settings_font_body), value = state.appearance.bodyFont.label, onClick = { choosing = Choice.BodyFont })
            Hairline()
            LionRow(
                stringResource(R.string.settings_body_form), subtitle = stringResource(R.string.settings_body_form_note), value = bodyFormText(state.bodyForm),
                onClick = { choosing = Choice.BodyForm }
            )
        }

        LionRowGroup(stringResource(R.string.settings_training)) {
            RestRow(state.restSeconds, viewModel::setRest)
            Hairline()
            LionSwitchRow(
                stringResource(R.string.settings_sound), state.sounds, viewModel::setSounds,
                icon = UiIcons.Bell, subtitle = stringResource(R.string.settings_sound_note)
            )
            Hairline()
            LionSwitchRow(
                stringResource(R.string.settings_previous), state.previousFromSameRoutine, viewModel::setPreviousFromSameRoutine,
                icon = UiIcons.History, subtitle = stringResource(R.string.settings_previous_note)
            )
            Hairline()
            LionSwitchRow(
                stringResource(R.string.settings_rir), state.effortAsRir, viewModel::setEffortAsRir,
                icon = UiIcons.Level, subtitle = stringResource(R.string.settings_rir_note)
            )
            Hairline()
            LionSwitchRow(
                stringResource(R.string.settings_keep_screen), state.keepScreenOn, viewModel::setKeepScreenOn,
                icon = UiIcons.Eye, subtitle = stringResource(R.string.settings_keep_screen_note)
            )
            Hairline()
            LionSwitchRow(stringResource(R.string.settings_haptics), state.haptics, viewModel::setHaptics, icon = UiIcons.Sparkle)
        }

        BackupSection()

        LionRowGroup(stringResource(R.string.settings_data)) {
            DownloadRow(state.download, viewModel::downloadImages)
            Hairline()
            LionRow(stringResource(R.string.trash_title), icon = UiIcons.Trash, onClick = { navigator.navigate(Screen.TrashBin) })
        }

        LionRowGroup(stringResource(R.string.settings_more)) {
            LionRow(
                stringResource(R.string.settings_about_app), icon = UiIcons.Info, onClick = { navigator.navigate(Screen.License) },
                onLongClickLabel = stringResource(R.string.settings_admin), onLongClick = { navigator.navigate(Screen.Admin()) }
            )
            Hairline()
            if (state.isGuest) LionRow(stringResource(R.string.settings_sign_in), icon = UiIcons.User, subtitle = stringResource(R.string.settings_sign_in_note), onClick = goToLogin)
            else LionRow(stringResource(R.string.settings_logout), icon = UiIcons.User, color = LionTheme.colors.NegativeText, onClick = { confirmLeave = true })
        }
    }
}

@Composable
private fun AccountCard(state: SettingsUiState, onClick: () -> Unit) {
    val profile = state.profile
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfilePhoto(profile?.displayName, profile?.photoUrl, LionSize.Tile)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x14)) {
                Text(
                    profile?.displayName ?: stringResource(R.string.profile_no_name), style = LionType.section, color = LionTheme.colors.TextPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    profile?.email?.ifBlank { null } ?: stringResource(R.string.profile_guest), style = LionType.secondary, color = LionTheme.colors.TextSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
        }
    }
}

/** El descanso entre series, de 15 en 15 segundos. */
@Composable
private fun RestRow(seconds: Int, onChange: (Int) -> Unit) {
    val label = stringResource(R.string.settings_rest)
    LionRow(label, icon = UiIcons.Timer, subtitle = stringResource(R.string.settings_rest_note)) {
        Text(clockText(seconds.toLong()), style = LionType.number, color = LionTheme.colors.TextPrimary)
    }
    LionSlider(seconds, onChange, REST_SECONDS, label, step = 15, valueText = clockText(seconds.toLong()))
    Spacer(Modifier.height(LionSpace.x8))
}

@Composable
private fun DownloadRow(download: Download?, onStart: () -> Unit) {
    val running = download != null && !download.isFinished
    val note = when {
        download == null -> stringResource(R.string.settings_download_note)
        download.total == 0 && running -> stringResource(R.string.settings_download_checking)
        download.isFinished && download.done >= download.total -> stringResource(R.string.settings_download_done)
        download.isFinished -> stringResource(R.string.settings_download_partial, download.done, download.total)
        else -> stringResource(R.string.settings_download_progress, download.done, download.total)
    }
    LionRow(stringResource(R.string.settings_download), icon = UiIcons.Camera, subtitle = note, onClick = onStart.takeIf { !running })
    if (running && download.total > 0) LionProgressBar(download.done / download.total.toFloat(), Modifier.fillMaxWidth().padding(bottom = LionSpace.x12))
}

@Composable
private fun bodyFormText(form: BodyForm?): String = stringResource(form?.label ?: R.string.settings_body_form_profile)

@Composable
private fun <T> ChoiceSheet(title: String, options: List<T>, selected: T, label: @Composable (T) -> String, onDismiss: () -> Unit, onSelect: (T) -> Unit) {
    LionSheet(onDismiss, title = title) {
        options.forEachIndexed { index, option ->
            if (index > 0) Hairline()
            LionRow(label(option), onClick = { onSelect(option); onDismiss() }) {
                if (option == selected) Icon(UiIcons.Check, stringResource(R.string.common_selected), tint = LionTheme.colors.AccentText, modifier = Modifier.size(LionIcon.Row))
            }
        }
    }
}
