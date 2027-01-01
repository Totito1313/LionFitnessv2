package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.service.WatchNow
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.watch.SetFace
import com.schwarckstudio.lionfitness.ui.components.watch.ShelfFace
import com.schwarckstudio.lionfitness.ui.components.watch.TogetherArt
import com.schwarckstudio.lionfitness.ui.components.watch.WatchFeatures
import com.schwarckstudio.lionfitness.ui.components.watch.WatchLinkViewModel
import com.schwarckstudio.lionfitness.ui.components.watch.WatchMock
import com.schwarckstudio.lionfitness.ui.components.watch.WatchStatus
import com.schwarckstudio.lionfitness.ui.components.watch.WatchTrainingRows
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.SettingsSection
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.SetLook
import com.schwarckstudio.lionfitness.watch.ShelfLook
import com.schwarckstudio.lionfitness.watch.WatchLooks

/** El reloj: si está, cómo se ve y qué hace. Lo que se cambia aquí cambia allí, y al revés. */
@Composable
internal fun WatchPage(viewModel: WatchLinkViewModel = hiltViewModel()) {
    val watch by viewModel.watch.collectAsStateWithLifecycle()
    val looks by viewModel.looks.collectAsStateWithLifecycle()
    // El dibujo enseña lo último que se tocó
    var showsShelf by rememberSaveable { mutableStateOf(false) }
    if (watch == null) return NoWatch()
    WatchHead(watch, looks, showsShelf, viewModel)
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
        LionSwitchRow(stringResource(R.string.settings_saver), looks.saver, { viewModel.use(looks.copy(saver = it)) }, icon = UiIcons.Battery, subtitle = stringResource(R.string.watch_saver_note))
    }
    LionGroup(stringResource(R.string.watch_set)) {
        LionTabs(listOf(stringResource(R.string.watch_set_body), stringResource(R.string.watch_set_number)), if (looks.set == SetLook.Body) 0 else 1, { showsShelf = false; viewModel.use(looks.copy(set = if (it == 0) SetLook.Body else SetLook.Number)) }, Modifier.padding(vertical = LionSpace.x8))
    }
    LionGroup(stringResource(R.string.watch_shelf)) {
        LionTabs(
            listOf(stringResource(R.string.watch_shelf_cards), stringResource(R.string.watch_shelf_carousel), stringResource(R.string.watch_shelf_pages)), looks.shelf.ordinal, { showsShelf = true; viewModel.use(looks.copy(shelf = ShelfLook.entries[it])) },
            Modifier.padding(vertical = LionSpace.x8)
        )
    }
    LionGroup(stringResource(R.string.settings_when_training)) {
        WatchTrainingRows(looks, viewModel::use)
        RowDivider()
        LionSwitchRow(stringResource(R.string.watch_stays_on), looks.staysOn, { viewModel.use(looks.copy(staysOn = it)) }, icon = UiIcons.Eye, subtitle = stringResource(R.string.watch_stays_on_note))
    }
    LionGroup(stringResource(R.string.watch_feel)) {
        LionSwitchRow(stringResource(R.string.watch_touch), looks.touch, { viewModel.use(looks.copy(touch = it)) }, icon = UiIcons.Watch, subtitle = stringResource(R.string.watch_touch_note))
        RowDivider()
        LionSwitchRow(stringResource(R.string.watch_sounds), looks.sounds, { viewModel.use(looks.copy(sounds = it)) }, icon = UiIcons.Bell, subtitle = stringResource(R.string.watch_sounds_note))
    }
    val navigator = LocalNavigator.current
    var bodies by rememberSaveable { mutableStateOf(false) }
    if (bodies) BodyFromWatch({ bodies = false }) { bodies = false; navigator.navigate(Screen.SettingsPage(SettingsSection.Data)) }
    LionGroup(stringResource(R.string.watch_your_body)) { LionRow(stringResource(R.string.watch_body), icon = UiIcons.Scale, subtitle = stringResource(R.string.watch_body_note), onClick = { bodies = true }) }
    Text(stringResource(R.string.watch_paired_note), Modifier.padding(horizontal = LionSpace.x12), LionTheme.colors.TextSecondary, style = LionType.secondary)
}

@Composable
private fun WatchHead(watch: WatchNow?, looks: WatchLooks, showsShelf: Boolean, viewModel: WatchLinkViewModel) = LionCard(Modifier.fillMaxWidth()) {
    val toasts = LocalToasts.current
    val byHand = stringResource(R.string.watch_install_by_hand)
    val away = stringResource(R.string.watch_not_answering)
    val sent = stringResource(R.string.watch_look_there)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
        WatchMock(HeadWatch) { glass ->
            Crossfade(if (showsShelf) looks.shelf else looks.set, Modifier.matchParentSize(), tween(LionTheme.tokens.motion.short), label = "face") { face ->
                Box(Modifier.fillMaxSize()) { if (face is ShelfLook) ShelfFace(face, glass, looks.saver) else SetFace(face as SetLook, 7, 10, 128, glass, saver = looks.saver) }
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Text(watch?.name.orEmpty(), style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 2)
            WatchStatus(watch)
            when {
                watch == null || !watch.isNear -> Unit
                !watch.hasApp -> LionButton(stringResource(R.string.watch_install), { viewModel.install { toasts.show(if (it) sent else byHand, if (it) LionTone.Success else LionTone.Warning) } }, Modifier.padding(top = LionSpace.x10), size = LionButtonSize.Medium)
                else -> LionButton(stringResource(R.string.watch_open), { viewModel.open { if (!it) toasts.show(away, LionTone.Warning) } }, Modifier.padding(top = LionSpace.x10), LionButtonStyle.Secondary, LionButtonSize.Medium)
            }
        }
    }
}

private val HeadWatch = 118.dp

/** Sin ningún reloj: qué haría con uno y cómo se pone. */
@Composable
private fun NoWatch() {
    var asks by rememberSaveable { mutableStateOf(false) }
    if (asks) HowToPair { asks = false }
    TogetherArt()
    Text(stringResource(R.string.watch_none_title), style = LionType.headline, color = LionTheme.colors.TextPrimary)
    WatchFeatures()
    LionGroup(stringResource(R.string.watch_yours)) { LionRow(stringResource(R.string.watch_how), icon = UiIcons.Watch, subtitle = stringResource(R.string.watch_how_note), onClick = { asks = true }) }
}

/** Los pasos para vincular un reloj, que los da Android y no esta app. */
@Composable
internal fun HowToPair(onDismiss: () -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.watch_how), subtitle = stringResource(R.string.watch_how_needs)) {
    Steps(listOf(R.string.watch_step_1, R.string.watch_step_2, R.string.watch_step_3)) { LionButton(stringResource(R.string.watch_got_it), onDismiss, Modifier.fillMaxWidth(), LionButtonStyle.Secondary) }
}

/** Cómo llegan el peso y la grasa que mide el reloj. Medir la composición desde otra app pide un acuerdo con Samsung; pasarla por Health Connect, no. */
@Composable
fun BodyFromWatch(onDismiss: () -> Unit, onHealth: () -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.watch_body), subtitle = stringResource(R.string.watch_body_needs)) {
    Steps(listOf(R.string.watch_body_1, R.string.watch_body_2, R.string.watch_body_3)) { LionButton(stringResource(R.string.watch_body_go), onHealth, Modifier.fillMaxWidth(), icon = UiIcons.HeartFilled) }
}

@Composable
private fun Steps(steps: List<Int>, button: @Composable () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
    steps.forEachIndexed { index, step ->
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Text("${index + 1}", style = LionType.section, color = LionTheme.colors.AccentText)
            Text(stringResource(step), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body)
        }
    }
    button()
}
