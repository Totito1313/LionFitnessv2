package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.ui.components.ProfilePhoto
import com.schwarckstudio.lionfitness.ui.components.coach.GearSheet
import com.schwarckstudio.lionfitness.ui.components.coach.gearText
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalHints
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.SettingsSection
import com.schwarckstudio.lionfitness.ui.screens.news.News
import com.schwarckstudio.lionfitness.ui.screens.training.components.GymPlatesSheet
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalHasWatch
import com.schwarckstudio.lionfitness.ui.theme.LocalModulesOff
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Ajustes: quién eres, un buscador y cada cosa en su página. Cada fila dice cómo está, para no tener que entrar a mirarlo. */
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val motion = LionTheme.tokens.motion
    val toasts = LocalToasts.current
    val toursBack = stringResource(R.string.tour_again_done)
    var query by rememberSaveable { mutableStateOf("") }
    var sheet by rememberSaveable { mutableStateOf<GymSheet?>(null) }
    ConfigureTopBar(stringResource(R.string.settings_title), onBackClick = { navigator.back() })
    // Atrás sale primero de la búsqueda
    BackHandler(query.isNotEmpty()) { query = "" }
    when (sheet) {
        GymSheet.Plates -> GymPlatesSheet(state.bar, state.plates, viewModel::setBar, viewModel::setPlates) { sheet = null }
        GymSheet.Gear -> GearSheet(state.gear, viewModel::setGear) { sheet = null }
        null -> Unit
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        LionPill(onClick = { navigator.navigate(Screen.Profile) }) {
            ProfilePhoto(state.profile?.displayName, state.profile?.photoUrl, LionSize.Tile)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x14)) {
                PillTitle(state.profile?.displayName ?: stringResource(R.string.profile_no_name))
                Text(stringResource(R.string.settings_profile_note), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
        }
        LionTextField(query, { query = it.take(40) }, placeholder = stringResource(R.string.settings_search), icon = UiIcons.Search)
        AnimatedContent(query.isBlank(), transitionSpec = { fadeIn(tween(motion.short)) togetherWith fadeOut(tween(motion.quick)) }, label = "settings") { isIdle ->
            if (isIdle) Sections(state, { navigator.navigate(it) }, { viewModel.showToursAgain(); toasts.show(toursBack, LionTone.Success) }) { sheet = it }
            else FoundSettings(query) { found ->
                found.sheet?.let { sheet = it }
                (found.screen ?: found.section?.let { Screen.SettingsPage(it) })?.let { navigator.navigate(it) }
            }
        }
    }
}

@Composable
private fun Sections(state: SettingsUiState, onOpen: (Screen) -> Unit, onTours: () -> Unit, onSheet: (GymSheet) -> Unit) {
    val unseen = LocalHints.current.seen?.let { seen -> News.entries.count { it.key !in seen } } ?: 0
    Column(Modifier.padding(top = LionSpace.x10), verticalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
        LionGroup(stringResource(R.string.settings_title)) {
            val shown = SettingsSection.entries.filter { it != SettingsSection.Watch || Module.Watch.isOn }
            shown.forEachIndexed { index, section ->
                if (index > 0) RowDivider()
                LionRow(stringResource(section.title), icon = section.icon, subtitle = section.now(state), onClick = { onOpen(Screen.SettingsPage(section)) })
            }
        }
        LionGroup(stringResource(R.string.settings_your_gym)) {
            LionRow(
                stringResource(R.string.gym_plates), icon = UiIcons.Plates, subtitle = stringResource(R.string.gym_plates_now, state.bar.weighed(1), (state.plates.maxOrNull() ?: 0.0).weighed(2)), onClick = { onSheet(GymSheet.Plates) }
            )
            RowDivider()
            LionRow(stringResource(R.string.recommend_gear), icon = UiIcons.Level, subtitle = gearText(state.gear), onClick = { onSheet(GymSheet.Gear) })
            RowDivider()
            LionRow(
                stringResource(R.string.trash_title), icon = UiIcons.Trash, onClick = { onOpen(Screen.TrashBin) },
                subtitle = if (state.inTrash == 0) stringResource(R.string.trash_is_empty) else pluralStringResource(R.plurals.trash_count, state.inTrash, state.inTrash)
            )
        }
        LionGroup(stringResource(R.string.settings_about)) {
            LionRow(stringResource(R.string.nav_news), icon = UiIcons.News, subtitle = stringResource(R.string.news_note), onClick = { onOpen(Screen.News) }, trailing = { CountDot(unseen) })
            RowDivider()
            LionRow(stringResource(R.string.tour_again), icon = UiIcons.Tip, subtitle = stringResource(R.string.tour_again_note), onClick = onTours)
            RowDivider()
            LionRow(
                stringResource(R.string.settings_version), icon = UiIcons.Info, subtitle = BuildConfig.VERSION_NAME, onClick = { onOpen(Screen.License) },
                onLongClickLabel = stringResource(R.string.settings_admin), onLongClick = { onOpen(Screen.Admin()) }
            )
        }
    }
}

/** Cuántas cosas hay sin ver; sin ninguna, la flecha de siempre. */
@Composable
private fun CountDot(count: Int) {
    if (count == 0) return Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
    Box(Modifier.heightIn(min = LionSpace.x22).widthIn(min = LionSpace.x22).clip(CircleShape).background(LionTheme.colors.Gold), contentAlignment = Alignment.Center) {
        Text(count.toString(), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.Ink)
    }
}

/** Cómo está cada página ahora mismo, en una línea. */
@Composable
private fun SettingsSection.now(state: SettingsUiState): String = when (this) {
    SettingsSection.Look -> listOf(stringResource(state.themeMode.label), state.appearance.accentLabel.lowercase(appLocale), state.appearance.backdrop.label).joinToString(", ")
    SettingsSection.Training -> stringResource(R.string.settings_training_now, clockText(state.restSeconds.toLong()), if (state.effortAsRir) "RIR" else "RPE")
    SettingsSection.Watch -> stringResource(if (LocalHasWatch.current) R.string.watch_row_note else R.string.watch_row_invite)
    SettingsSection.Layout -> {
        val blocks = state.blocks[BlockPage.Home] ?: 0
        listOf(pluralStringResource(R.plurals.layout_widgets, blocks, blocks), pluralStringResource(R.plurals.layout_sections, state.sections, state.sections)).joinToString(", ")
    }
    SettingsSection.Modules -> LocalModulesOff.current.size.let { off -> if (off == 0) stringResource(R.string.modules_all) else pluralStringResource(R.plurals.modules_off, off, off) }
    SettingsSection.Community -> stringResource(R.string.settings_community_note)
    SettingsSection.Alerts -> listOfNotNull(if (state.sounds || state.restVibration) stringResource(R.string.alerts_rest) else null, state.reminder?.let { stringResource(R.string.alerts_days, hourText(it)) })
        .joinToString(", ").replaceFirstChar { it.uppercase() }.ifEmpty { stringResource(R.string.alerts_none) }
    SettingsSection.Data -> state.lastBackup?.let { stringResource(R.string.backup_last, dayText(it, appLocale)) } ?: stringResource(R.string.backup_never)
}

@get:StringRes
internal val ThemeMode.label: Int get() = when (this) { ThemeMode.SYSTEM -> R.string.settings_theme_system; ThemeMode.LIGHT -> R.string.settings_theme_light; ThemeMode.DARK -> R.string.settings_theme_dark }

/** «18:00» o «6:00 p. m.», como lo escriba el teléfono. */
@Composable
internal fun hourText(minutes: Int): String = LocalTime.of(minutes / 60, minutes % 60).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(appLocale))
