package com.schwarckstudio.lionfitness.ui.screens.share

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Qué compartir: primero lo de la pantalla desde la que se abre ([own]) y luego lo que vale desde cualquiera. */
@Composable
fun ShareMenu(own: List<ShareSubject>, onDismiss: () -> Unit) {
    val navigator = LocalNavigator.current
    val always = listOf(ShareTopic.Month, ShareTopic.Gym, ShareTopic.Ranks).filter { topic -> own.none { it.topic == topic } }.map { ShareSubject(it) }
    LionSheet(onDismiss, title = stringResource(R.string.common_share), subtitle = stringResource(R.string.share_menu_hint), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll()) {
            (own + always).forEachIndexed { index, subject ->
                if (index > 0) Hairline()
                LionRow(stringResource(subject.topic.title), icon = subject.topic.icon, subtitle = stringResource(subject.topic.note), onClick = {
                    onDismiss()
                    navigator.navigate(Screen.Share(subject.topic, subject.id))
                })
            }
            Hairline()
            LionRow(stringResource(R.string.ai_title), icon = UiIcons.Sparkle, subtitle = stringResource(R.string.ai_menu_note), onClick = {
                onDismiss()
                navigator.navigate(Screen.AiExport)
            })
        }
    }
}

private val ShareTopic.icon: ImageVector
    get() = when (this) {
        ShareTopic.Workout, ShareTopic.Exercise -> UiIcons.Barbell
        ShareTopic.Month -> UiIcons.Calendar
        ShareTopic.Progress -> UiIcons.Trend
        ShareTopic.Muscles -> UiIcons.User
        ShareTopic.Ranks -> UiIcons.Trophy
        ShareTopic.Gym -> UiIcons.Layers
    }

private val ShareTopic.title: Int
    get() = when (this) {
        ShareTopic.Workout -> R.string.report_title
        ShareTopic.Exercise -> R.string.exercise_title
        ShareTopic.Month -> R.string.share_topic_month
        ShareTopic.Progress -> R.string.share_title_progress
        ShareTopic.Muscles -> R.string.share_title_muscles
        ShareTopic.Ranks -> R.string.share_title_ranks
        ShareTopic.Gym -> R.string.share_title_gym
    }

private val ShareTopic.note: Int
    get() = when (this) {
        ShareTopic.Workout, ShareTopic.Exercise, ShareTopic.Progress -> R.string.share_note_progress
        ShareTopic.Month -> R.string.share_note_month
        ShareTopic.Muscles -> R.string.share_note_muscles
        ShareTopic.Ranks -> R.string.share_note_ranks
        ShareTopic.Gym -> R.string.share_note_gym
    }
