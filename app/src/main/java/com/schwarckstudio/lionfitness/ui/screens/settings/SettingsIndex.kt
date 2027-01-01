package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.foundIn
import com.schwarckstudio.lionfitness.domain.logic.matching
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.SettingsSection
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn

@get:StringRes
internal val SettingsSection.title: Int
    get() = when (this) {
        SettingsSection.Look -> R.string.settings_look
        SettingsSection.Training -> R.string.settings_when_training
        SettingsSection.Watch -> R.string.watch_title
        SettingsSection.Layout -> R.string.settings_layout
        SettingsSection.Modules -> R.string.settings_modules
        SettingsSection.Community -> R.string.nav_community
        SettingsSection.Alerts -> R.string.settings_alerts
        SettingsSection.Data -> R.string.settings_your_data
    }

internal val SettingsSection.icon: ImageVector
    get() = when (this) {
        SettingsSection.Look -> UiIcons.Palette
        SettingsSection.Training -> UiIcons.Barbell
        SettingsSection.Watch -> UiIcons.Watch
        SettingsSection.Layout -> UiIcons.Widgets
        SettingsSection.Modules -> UiIcons.Layers
        SettingsSection.Community -> UiIcons.Community
        SettingsSection.Alerts -> UiIcons.Bell
        SettingsSection.Data -> UiIcons.Save
    }

@get:StringRes
internal val BlockPage.title: Int
    get() = when (this) {
        BlockPage.Home -> R.string.nav_home
        BlockPage.Progress -> R.string.nav_statistics_short
        BlockPage.Body -> R.string.nav_body_composition
        BlockPage.Muscles -> R.string.nav_measurements_short
    }

/** Las hojas que se abren desde la primera página, sin entrar en ninguna. */
internal enum class GymSheet { Plates, Gear }

/** Todo lo que se puede cambiar, para encontrarlo sin saber en qué página está. [words]: de qué otras maneras lo llama la gente. */
internal enum class Setting(@StringRes val title: Int, @StringRes val words: Int, val section: SettingsSection? = null, val screen: Screen? = null, val sheet: GymSheet? = null) {
    Theme(R.string.settings_theme, R.string.find_theme, SettingsSection.Look),
    Saver(R.string.settings_saver, R.string.find_saver, SettingsSection.Look),
    AccentColor(R.string.settings_accent, R.string.find_accent, SettingsSection.Look),
    AccentPlace(R.string.settings_accent_reach, R.string.find_accent, SettingsSection.Look),
    BackdropKind(R.string.settings_backdrop, R.string.find_backdrop, SettingsSection.Look),
    BackdropMoves(R.string.settings_backdrop_moves, R.string.find_motion, SettingsSection.Look),
    Language(R.string.settings_language, R.string.find_language, SettingsSection.Look),
    Units(R.string.settings_units, R.string.find_units, SettingsSection.Look),
    Fonts(R.string.settings_font, R.string.find_font, SettingsSection.Look),
    Body(R.string.settings_body_form, R.string.find_body, SettingsSection.Look),
    Figures(R.string.settings_figures, R.string.find_figures, SettingsSection.Look),
    Edges(R.string.settings_edges, R.string.find_edges, SettingsSection.Look),
    Frost(R.string.settings_frost, R.string.find_frost, SettingsSection.Look),
    Motion(R.string.settings_less_motion, R.string.find_motion, SettingsSection.Look),
    Opening(R.string.settings_opening, R.string.find_opening, SettingsSection.Look),
    Haptics(R.string.settings_haptics, R.string.find_haptics, SettingsSection.Look),
    Rest(R.string.settings_rest, R.string.find_rest, SettingsSection.Training),
    RestAdapts(R.string.settings_rest_adapts, R.string.find_rest, SettingsSection.Training),
    BigClock(R.string.settings_big_clock, R.string.find_rest, SettingsSection.Training),
    Warmup(R.string.settings_warmup, R.string.find_warmup, SettingsSection.Training),
    Effort(R.string.settings_rir, R.string.find_effort, SettingsSection.Training),
    LastTime(R.string.settings_previous, R.string.find_previous, SettingsSection.Training),
    KeepAwake(R.string.settings_keep_screen, R.string.find_screen, SettingsSection.Training),
    Company(R.string.settings_backdrop_trains, R.string.find_backdrop, SettingsSection.Training),
    WatchLook(R.string.watch_set, R.string.find_watch, SettingsSection.Watch),
    WatchSaver(R.string.settings_saver, R.string.find_saver, SettingsSection.Watch),
    WatchShelf(R.string.watch_shelf, R.string.find_watch, SettingsSection.Watch),
    WatchCounts(R.string.watch_counts, R.string.find_watch, SettingsSection.Watch),
    WatchPulse(R.string.watch_pulse, R.string.find_watch, SettingsSection.Watch),
    HomeBlocks(R.string.blocks_customize_home, R.string.find_blocks, screen = Screen.Customize(BlockPage.Home)),
    ProgressBlocks(R.string.blocks_customize_progress, R.string.find_blocks, screen = Screen.Customize(BlockPage.Progress)),
    Bar(R.string.island_title, R.string.find_bar, screen = Screen.Island),
    YearInHome(R.string.year_cover, R.string.find_year, SettingsSection.Layout),
    Modules(R.string.settings_modules, R.string.find_modules, SettingsSection.Modules),
    MyLook(R.string.feed_look, R.string.find_community, SettingsSection.Community),
    RunGym(R.string.gym_open, R.string.find_gym, SettingsSection.Community),
    PhoneWidgets(R.string.phone_widgets, R.string.find_phone, SettingsSection.Layout),
    Sound(R.string.settings_sound, R.string.find_sound, SettingsSection.Alerts),
    RestVibration(R.string.settings_rest_vibration, R.string.find_rest_vibration, SettingsSection.Alerts),
    Reminder(R.string.reminder_title, R.string.find_reminder, SettingsSection.Alerts),
    Backup(R.string.backup_title, R.string.find_backup, SettingsSection.Data),
    Health(R.string.health_title, R.string.find_health, SettingsSection.Data),
    Images(R.string.settings_download, R.string.find_images, SettingsSection.Data),
    Trainer(R.string.trainer_title, R.string.find_ai, screen = Screen.Trainer),
    Ai(R.string.settings_ai, R.string.find_ai, screen = Screen.AiExport),
    Plates(R.string.gym_plates, R.string.find_plates, sheet = GymSheet.Plates),
    Equipment(R.string.recommend_gear, R.string.find_gear, sheet = GymSheet.Gear),
    Trash(R.string.trash_title, R.string.find_trash, screen = Screen.TrashBin),
    Account(R.string.profile_account, R.string.find_account, screen = Screen.Profile),
    News(R.string.nav_news, R.string.find_news, screen = Screen.News),
    About(R.string.settings_about_app, R.string.find_about, screen = Screen.License)
}

/** Lo encontrado, con lo que se escribió marcado y la página en la que está. */
@Composable
internal fun FoundSettings(query: String, onOpen: (Setting) -> Unit) {
    val names = Setting.entries.associateWith { stringResource(it.title) }
    val words = Setting.entries.associateWith { stringResource(it.words) }
    // Lo apagado en Funciones, y lo que esta versión no enseña, tampoco se encuentra
    val hasWatch = Module.Watch.isOn
    val found = remember(query, names, hasWatch) { matching(Setting.entries.filter { (hasWatch || it.section != SettingsSection.Watch) && (BuildConfig.AI_TRAINER || it != Setting.Trainer) }, query, { names.getValue(it) }, { words.getValue(it) }) }
    if (found.isEmpty()) return LionCard(Modifier.fillMaxWidth()) { LionEmpty(UiIcons.Search, stringResource(R.string.settings_not_found, query.trim()), stringResource(R.string.settings_not_found_note)) }
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
        found.forEachIndexed { index, setting ->
            key(setting) {
                if (index > 0) RowDivider()
                Row(Modifier.pressable({ onOpen(setting) }, scaleDown = LionTheme.tokens.motion.pressWide).fillMaxWidth().heightIn(min = LionSize.Row).padding(vertical = LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
                    IconCircle(setting.section?.icon ?: UiIcons.Settings, Modifier.padding(end = LionSpace.x12), color = LionTheme.colors.TextPrimary, size = LionSize.Medium)
                    Column(Modifier.weight(1f)) {
                        Text(marked(names.getValue(setting), query), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
                        setting.section?.let { Text(stringResource(it.title), style = LionType.secondary, color = LionTheme.colors.TextSecondary) }
                    }
                    Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
                }
            }
        }
    }
}

@Composable
private fun marked(title: String, query: String): AnnotatedString {
    val at = foundIn(title, query) ?: return AnnotatedString(title)
    val style = SpanStyle(color = LionTheme.colors.AccentText, fontWeight = FontWeight.Bold)
    return buildAnnotatedString { append(title); addStyle(style, at.first, at.last + 1) }
}
