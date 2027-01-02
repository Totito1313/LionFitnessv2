package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.community.CommunityViewModel
import com.schwarckstudio.lionfitness.ui.screens.community.EnterSheet
import com.schwarckstudio.lionfitness.ui.screens.community.FriendsSheet
import com.schwarckstudio.lionfitness.ui.screens.community.GymViewModel
import com.schwarckstudio.lionfitness.ui.screens.community.NewGymSheet
import com.schwarckstudio.lionfitness.ui.screens.community.ProblemToast
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

private enum class CommunitySheet { Look, Friends, Leave, NewGym }

/** Cómo le ven a uno, quién puede verle y, para quien lleva un gimnasio, su administración. */
@Composable
internal fun CommunityPage(viewModel: CommunityViewModel = hiltViewModel(), gyms: GymViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gym by gyms.state.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var sheet by rememberSaveable { mutableStateOf<CommunitySheet?>(null) }
    LaunchedEffect(state.hasAccount) { viewModel.refresh(); gyms.refreshIfOld() }
    ProblemToast(state.problem, viewModel::problemShown)
    ProblemToast(gym.problem, gyms::problemShown)
    if (state.isLoading || gym.isLoading) return
    val me = state.me
    val toasts = LocalToasts.current
    val changed = stringResource(R.string.friends_code_changed)
    val close = { sheet = null }
    when (sheet) {
        CommunitySheet.Look -> EnterSheet(state, viewModel, close)
        CommunitySheet.Friends -> if (me != null) FriendsSheet(me, state.isWorking, viewModel, close)
        CommunitySheet.Leave -> LionConfirmSheet(
            stringResource(R.string.feed_leave_title), stringResource(R.string.feed_leave_note), stringResource(R.string.feed_leave), { viewModel.leave(close) }, close, icon = UiIcons.Community, destructive = true
        )
        CommunitySheet.NewGym -> NewGymSheet(gym.isWorking, { name, city -> gyms.create(name, city) { close(); navigator.navigate(Screen.GymAdmin(it)) } }, close)
        null -> Unit
    }
    val withAccount = { next: CommunitySheet -> { if (state.hasAccount) sheet = next else navigator.navigate(Screen.Login) } }
    LionGroup(stringResource(R.string.community_you)) {
        LionRow(stringResource(R.string.feed_look), icon = UiIcons.User, subtitle = me?.name ?: stringResource(if (state.hasAccount) R.string.feed_not_in else R.string.gym_needs_account), onClick = withAccount(CommunitySheet.Look))
        if (me != null) {
            RowDivider()
            LionRow(stringResource(R.string.friends_title), icon = UiIcons.Users, subtitle = pluralStringResource(R.plurals.friends_count, me.friends.size, me.friends.size), onClick = { sheet = CommunitySheet.Friends })
            RowDivider()
            LionSwitchRow(stringResource(R.string.community_alerts), state.community.alerts, viewModel::setAlerts, icon = UiIcons.Bell, subtitle = stringResource(R.string.community_alerts_note))
            RowDivider()
            LionRow(stringResource(R.string.friends_new_code), icon = UiIcons.Turn, subtitle = stringResource(R.string.friends_new_code_note), onClick = { viewModel.newCode { toasts.show(changed, LionTone.Success); sheet = CommunitySheet.Friends } })
        }
    }
    if (!me?.blocked.isNullOrEmpty()) LionGroup(stringResource(R.string.community_blocked)) {
        me.blocked.forEachIndexed { index, person ->
            if (index > 0) RowDivider()
            LionRow(person.name, icon = UiIcons.EyeOff, subtitle = stringResource(R.string.community_unblock), onClick = { viewModel.unblock(person.id) })
        }
    }
    LionGroup(stringResource(R.string.gym_open)) {
        val run = gym.gyms.filter { it.staff != null }
        run.forEach { mine ->
            LionRow(mine.gym.name, icon = UiIcons.Gym, subtitle = stringResource(R.string.gym_manage_note, mine.staff?.label.orEmpty().lowercase()), onClick = { navigator.navigate(Screen.GymAdmin(mine.gym.id)) })
            RowDivider()
        }
        LionRow(stringResource(R.string.gym_open_new), icon = UiIcons.Plus, subtitle = stringResource(R.string.gym_open_note), onClick = withAccount(CommunitySheet.NewGym))
    }
    if (me != null) LionRowGroup(null) { LionRow(stringResource(R.string.feed_leave), icon = UiIcons.Trash, subtitle = stringResource(R.string.feed_leave_short), color = LionTheme.colors.NegativeText, onClick = { sheet = CommunitySheet.Leave }) }
}
