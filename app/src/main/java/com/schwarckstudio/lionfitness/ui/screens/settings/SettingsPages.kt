package com.schwarckstudio.lionfitness.ui.screens.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.LiveMoment
import com.schwarckstudio.lionfitness.domain.logic.YearShown
import com.schwarckstudio.lionfitness.service.NextWorkoutWidget
import com.schwarckstudio.lionfitness.service.PhonePiece
import com.schwarckstudio.lionfitness.service.PhoneSurfaces
import com.schwarckstudio.lionfitness.ui.components.kit.FallingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTimeWheel
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.SettingsSection
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay

/** Una página de Ajustes: lo de un solo tema, sin nada más alrededor. */
@Composable
fun SettingsPageScreen(section: SettingsSection, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    ConfigureTopBar(stringResource(section.title), onBackClick = { navigator.back() })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
        when (section) {
            SettingsSection.Look -> LookPage(state, viewModel)
            SettingsSection.Training -> TrainingPage(state, viewModel)
            SettingsSection.Watch -> WatchPage()
            SettingsSection.Layout -> LayoutPage(state, viewModel)
            SettingsSection.Modules -> ModulesPage(viewModel::setModulesOff)
            SettingsSection.Community -> CommunityPage()
            SettingsSection.Alerts -> AlertsPage(state, viewModel)
            SettingsSection.Data -> DataPage(state, viewModel)
        }
    }
}

@Composable
private fun TrainingPage(state: SettingsUiState, viewModel: SettingsViewModel) {
    LionGroup(stringResource(R.string.training_between_sets)) {
        RestRow(state.restSeconds, viewModel::setRest)
        RowDivider()
        LionSwitchRow(stringResource(R.string.settings_rest_adapts), state.restAdapts, viewModel::setRestAdapts, icon = UiIcons.Level, subtitle = stringResource(R.string.settings_rest_adapts_note))
        RowDivider()
        LionSwitchRow(stringResource(R.string.settings_big_clock), state.bigClock, viewModel::setBigClock, icon = UiIcons.Expand, subtitle = stringResource(R.string.settings_big_clock_note))
        // En uno que solo sabe enseñar la de siempre no hay nada que elegir
        if (liveLooks(LiveMoment.Working).size > 1) {
            var choosing by rememberSaveable { mutableStateOf(false) }
            val plan by viewModel.livePlan.collectAsStateWithLifecycle()
            RowDivider()
            LionRow(stringResource(R.string.settings_live), icon = UiIcons.Bell, subtitle = stringResource(R.string.live_both, stringResource(plan.working.label), stringResource(plan.resting.label)), onClick = { choosing = true })
            if (choosing) LiveLookSheet(viewModel) { choosing = false }
        }
    }
    LionGroup(stringResource(R.string.training_your_sets)) {
        LionSwitchRow(stringResource(R.string.settings_warmup), state.offersWarmup, viewModel::setOffersWarmup, icon = UiIcons.Flame, subtitle = stringResource(R.string.settings_warmup_note))
        RowDivider()
        LionSwitchRow(stringResource(R.string.settings_rir), state.effortAsRir, viewModel::setEffortAsRir, icon = UiIcons.Bolt, subtitle = stringResource(R.string.settings_rir_note))
        RowDivider()
        LionSwitchRow(stringResource(R.string.settings_previous), state.previousFromSameRoutine, viewModel::setPreviousFromSameRoutine, icon = UiIcons.History, subtitle = stringResource(R.string.settings_previous_note))
    }
    LionGroup(stringResource(R.string.training_screen)) {
        LionSwitchRow(stringResource(R.string.settings_keep_screen), state.keepScreenOn, viewModel::setKeepScreenOn, icon = UiIcons.Eye, subtitle = stringResource(R.string.settings_keep_screen_note))
        RowDivider()
        LionSwitchRow(
            stringResource(R.string.settings_backdrop_trains), state.appearance.inEffect.backdropTrains, viewModel::setBackdropTrains, icon = UiIcons.Layers, subtitle = stringResource(R.string.settings_backdrop_trains_note),
            enabled = state.appearance.inEffect.backdrop != Backdrop.Clean
        )
    }
}

/** El descanso entre series, de 15 en 15 segundos. */
@Composable
private fun RestRow(seconds: Int, onChange: (Int) -> Unit) {
    val label = stringResource(R.string.settings_rest)
    LionRow(label, icon = UiIcons.Timer, subtitle = stringResource(R.string.settings_rest_note)) {
        FallingFigure(clockText(seconds.toLong()), LionType.tile)
    }
    LionSlider(seconds, onChange, REST_SECONDS, label, step = 15, valueText = clockText(seconds.toLong()))
    Spacer(Modifier.height(LionSpace.x8))
}

@Composable
private fun LayoutPage(state: SettingsUiState, viewModel: SettingsViewModel) {
    val navigator = LocalNavigator.current
    LionGroup(stringResource(R.string.layout_pages)) {
        BlockPage.entries.forEachIndexed { index, page ->
            if (index > 0) RowDivider()
            val count = state.blocks[page] ?: 0
            LionRow(
                stringResource(page.title), icon = when (page) { BlockPage.Home -> UiIcons.Widgets; BlockPage.Progress -> UiIcons.Trend; BlockPage.Body -> UiIcons.Ruler; BlockPage.Muscles -> UiIcons.Scale },
                subtitle = if (page == BlockPage.Home || page == BlockPage.Progress) pluralStringResource(R.plurals.layout_widgets, count, count) else pluralStringResource(R.plurals.layout_blocks, count, count),
                onClick = { navigator.navigate(Screen.Customize(page)) }
            )
        }
    }
    LionGroup(stringResource(R.string.island_title)) {
        LionRow(
            stringResource(R.string.island_row_note), icon = UiIcons.Menu, subtitle = pluralStringResource(R.plurals.layout_sections, state.sections, state.sections), onClick = { navigator.navigate(Screen.Island) }
        )
    }
    LionGroup(stringResource(R.string.year_cover)) {
        val shown by viewModel.yearShown.collectAsStateWithLifecycle()
        val label = stringResource(R.string.year_when)
        LionRow(label, icon = UiIcons.Trophy, subtitle = stringResource(when (shown) { YearShown.Never -> R.string.year_never_note; YearShown.Season -> R.string.year_season_note; YearShown.Always -> R.string.year_always_note }))
        LionTabs(listOf(stringResource(R.string.year_never), stringResource(R.string.year_season), stringResource(R.string.year_always)), shown.ordinal, { viewModel.setYearShown(YearShown.entries[it]) }, Modifier.padding(bottom = LionSpace.x12))
        RowDivider()
        LionRow(stringResource(R.string.year_see_now), icon = UiIcons.Play, subtitle = stringResource(R.string.year_note), onClick = { navigator.navigate(Screen.Year(LocalDate.now().year)) })
    }
    val context = LocalContext.current
    // Hay lanzadores que no dejan: entonces se ponen a mano, y aquí un botón que no hace nada sobra
    if (remember { PhoneSurfaces.canPlace(context) }) LionGroup(stringResource(R.string.phone_widgets)) {
        LionRow(stringResource(R.string.phone_next), icon = UiIcons.Play, subtitle = stringResource(R.string.phone_next_note), onClick = { PhoneSurfaces.place(context, NextWorkoutWidget::class.java) })
        PhonePiece.entries.forEach { piece ->
            RowDivider()
            LionRow(stringResource(piece.title), icon = piece.icon, subtitle = stringResource(piece.note), onClick = { PhoneSurfaces.place(context, piece.widget) })
        }
    }
}

/** Lo que avisa. El de los días de entreno pide permiso al encenderlo, que es cuando se entiende para qué es. */
@Composable
private fun AlertsPage(state: SettingsUiState, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val denied = stringResource(R.string.reminder_denied)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.setReminder(USUAL_HOUR) else toasts.show(denied, LionTone.Warning)
    }
    fun turn(on: Boolean) {
        val isAllowed = Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!on) viewModel.setReminder(null) else if (isAllowed) viewModel.setReminder(USUAL_HOUR) else launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    LionGroup(stringResource(R.string.alerts_when_training)) {
        LionSwitchRow(stringResource(R.string.settings_rest_vibration), state.restVibration, viewModel::setRestVibration, icon = UiIcons.Timer, subtitle = stringResource(R.string.settings_rest_vibration_note))
        LionSwitchRow(stringResource(R.string.settings_sound), state.sounds, viewModel::setSounds, icon = UiIcons.Bell, subtitle = stringResource(R.string.settings_sound_note))
    }
    LionGroup(stringResource(R.string.alerts_training_days)) {
        LionSwitchRow(stringResource(R.string.reminder_title), state.reminder != null, ::turn, icon = UiIcons.Calendar, subtitle = stringResource(R.string.reminder_note))
        AnimatedVisibility(state.reminder != null) {
            var time by remember { mutableStateOf((state.reminder ?: USUAL_HOUR).let { LocalTime.of(it / 60, it % 60) }) }
            // Mientras gira solo cambia aquí: se guarda al parar, que es cuando se pone la alarma
            LaunchedEffect(time) {
                delay(SETTLED)
                (time.hour * 60 + time.minute).let { if (state.reminder != null && it != state.reminder) viewModel.setReminder(it) }
            }
            LionTimeWheel(time, { time = it }, Modifier.padding(vertical = LionSpace.x8), minuteStep = 15)
        }
    }
}

private const val USUAL_HOUR = 18 * 60
private const val SETTLED = 700L

@Composable
private fun DataPage(state: SettingsUiState, viewModel: SettingsViewModel) {
    val navigator = LocalNavigator.current
    BackupSection()
    HealthSection()
    LionGroup(stringResource(R.string.data_more)) {
        if (BuildConfig.EXERCISE_GIFS) {
            DownloadRow(state.download, viewModel::downloadImages)
            RowDivider()
        }
        if (BuildConfig.AI_TRAINER) {
            LionRow(stringResource(R.string.trainer_title), icon = UiIcons.Bolt, subtitle = stringResource(R.string.trainer_note), onClick = { navigator.navigate(Screen.Trainer) })
            RowDivider()
        }
        LionRow(stringResource(R.string.settings_ai), icon = UiIcons.Sparkle, subtitle = stringResource(R.string.settings_ai_note), onClick = { navigator.navigate(Screen.AiExport) })
    }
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
    LionRow(stringResource(R.string.settings_download), icon = UiIcons.Image, subtitle = note, onClick = onStart.takeIf { !running })
    if (running && download.total > 0) LionProgressBar(download.done / download.total.toFloat(), Modifier.fillMaxWidth().padding(bottom = LionSpace.x12))
}
