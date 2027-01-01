package com.schwarckstudio.lionfitness.ui.screens.news

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionBadge
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalHints
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.destination
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.SettingsSection
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo nuevo de esta versión, de lo más grande a lo más pequeño. El nombre se guarda para saber qué se ha visto: no se cambia. */
enum class News(@StringRes val title: Int, @StringRes val text: Int, val icon: ImageVector, val kind: RoutineKind, val screen: Screen) {
    Watch(R.string.watch_none_title, R.string.news_watch_text, UiIcons.Watch, RoutineKind.Push, Screen.SettingsPage(SettingsSection.Watch)),
    Goal(R.string.news_goal, R.string.news_goal_text, UiIcons.Goal, RoutineKind.Legs, Screen.Exercises),
    Feed(R.string.news_feed, R.string.news_feed_text, UiIcons.Community, RoutineKind.Push, Screen.Community),
    Figures(R.string.news_figures, R.string.news_figures_text, UiIcons.Barbell, RoutineKind.Legs, Screen.Exercises),
    Challenge(R.string.news_challenge, R.string.news_challenge_text, UiIcons.Trophy, RoutineKind.Full, Screen.Community),
    Pack(R.string.news_pack, R.string.news_pack_text, UiIcons.Users, RoutineKind.Core, Screen.Community),
    Gym(R.string.news_gym, R.string.news_gym_text, UiIcons.Gym, RoutineKind.Pull, Screen.SettingsPage(SettingsSection.Community)),
    Percent(R.string.news_percent, R.string.news_percent_text, UiIcons.Trend, RoutineKind.Legs, Screen.Routines),
    Ai(R.string.trainer_title, R.string.news_ai_text, UiIcons.Bolt, RoutineKind.Full, Screen.Trainer),
    Health(R.string.news_health, R.string.news_health_text, UiIcons.Heart, RoutineKind.Core, Screen.SettingsPage(SettingsSection.Data)),
    Sticker(R.string.news_sticker, R.string.news_sticker_text, UiIcons.Link, RoutineKind.Pull, Screen.Exercises),
    Rivals(R.string.rivals_title, R.string.news_rivals_text, UiIcons.Trophy, RoutineKind.Legs, Screen.Exercises),
    Units(R.string.news_units, R.string.news_units_text, UiIcons.Plates, RoutineKind.Push, Screen.SettingsPage(SettingsSection.Look)),
    Bring(R.string.news_bring, R.string.news_bring_text, UiIcons.Save, RoutineKind.Core, Screen.SettingsPage(SettingsSection.Data)),
    Parts(R.string.news_parts, R.string.news_parts_text, UiIcons.Settings, RoutineKind.Other, Screen.SettingsPage(SettingsSection.Modules)),
    Live(R.string.news_live, R.string.news_live_text, UiIcons.Bell, RoutineKind.Core, Screen.SettingsPage(SettingsSection.Training)),
    Exercise(R.string.news_exercise, R.string.news_exercise_text, UiIcons.Barbell, RoutineKind.Push, Screen.Exercises),
    Menu(R.string.news_menu, R.string.news_menu_text, UiIcons.Menu, RoutineKind.Pull, Screen.Island),
    Year(R.string.news_year, R.string.news_year_text, UiIcons.Trophy, RoutineKind.Core, Screen.Statistics),
    Phone(R.string.news_phone, R.string.news_phone_text, UiIcons.Widgets, RoutineKind.Push, Screen.SettingsPage(SettingsSection.Layout)),
    Training(R.string.news_training, R.string.news_training_text, UiIcons.Barbell, RoutineKind.Legs, Screen.SettingsPage(SettingsSection.Training)),
    Story(R.string.news_story, R.string.news_story_text, UiIcons.Share, RoutineKind.Push, Screen.Share(ShareTopic.Gym)),
    Create(R.string.news_create, R.string.news_create_text, UiIcons.Scale, RoutineKind.Pull, Screen.CreateRoutine()),
    Widgets(R.string.news_widgets, R.string.news_widgets_text, UiIcons.Widgets, RoutineKind.Legs, Screen.Home),
    History(R.string.news_history, R.string.news_history_text, UiIcons.Trend, RoutineKind.Core, Screen.Statistics),
    Heat(R.string.news_heat, R.string.news_heat_text, UiIcons.Calendar, RoutineKind.Full, Screen.Workouts),
    Recommend(R.string.news_recommend, R.string.news_recommend_text, UiIcons.Bolt, RoutineKind.Other, Screen.Recommend());

    val key: String get() = "news_$name"

    companion object {
        /** Las que enseña esta versión. */
        val shown: List<News> = entries.filter { BuildConfig.AI_TRAINER || it != Ai }
    }
}

/** Lo nuevo de esta versión. Cada cosa se abre desde aquí: se entiende antes probándola que leyéndola. */
@Composable
fun NewsScreen() {
    val navigator = LocalNavigator.current
    val hints by rememberUpdatedState(LocalHints.current)
    ConfigureTopBar(stringResource(R.string.nav_news), onBackClick = { navigator.back() })
    // Lo que estaba sin ver al entrar sigue señalado hasta salir
    val fresh = remember { News.shown.filter { it.key !in hints.seen.orEmpty() }.toSet() }
    DisposableEffect(Unit) { onDispose { fresh.forEach { hints.onSeen(it.key) } } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        ListLabel(stringResource(R.string.news_version, BuildConfig.VERSION_NAME))
        News.shown.forEach { news ->
            LionPill(onClick = { if (news.screen.destination == null) navigator.navigate(news.screen) else navigator.replaceAll(news.screen) }) {
                LionBadge(null, dot = news in fresh) { IconCircle(news.icon, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = news.kind.color) }
                Column(Modifier.weight(1f).padding(horizontal = LionSpace.x14)) {
                    PillTitle(stringResource(news.title), lines = 2)
                    Text(stringResource(news.text), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
            }
        }
    }
}
