package com.schwarckstudio.lionfitness.ui.screens.challenges

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.BadgeKind
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.components.challenges.BadgeMark
import com.schwarckstudio.lionfitness.ui.components.challenges.BadgePill
import com.schwarckstudio.lionfitness.ui.components.challenges.ChallengeLine
import com.schwarckstudio.lionfitness.ui.components.challenges.NearestBadge
import com.schwarckstudio.lionfitness.ui.components.challenges.amount
import com.schwarckstudio.lionfitness.ui.components.challenges.how
import com.schwarckstudio.lionfitness.ui.components.challenges.label
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionSegments
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.community.TellSheet
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate
import java.time.YearMonth

/** Lo que está más cerca, los retos del mes, las insignias y cómo fueron los meses anteriores. Todo sale de los entrenos guardados. */
@Composable
fun ChallengesScreen(viewModel: ChallengesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val today = remember(state) { LocalDate.now() }
    var opened by rememberSaveable { mutableStateOf<BadgeKind?>(null) }
    ConfigureTopBar(stringResource(R.string.widget_challenges), onBackClick = { navigator.back() }, actions = listOf(TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { navigator.navigate(Screen.Share(ShareTopic.Month)) }))
    var telling by remember { mutableStateOf<Badge?>(null) }
    telling?.let { TellSheet(badge = it) { telling = null } }
    state.badges.find { it.kind == opened }?.let { BadgeSheet(it, { opened = null; telling = it }) { opened = null } }
    if (state.isLoading) return
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        state.badges.filter { it.next != null }.maxByOrNull { it.progress }?.let { NearestBadge(it) { opened = it.kind } }
        LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            val left = today.lengthOfMonth() - today.dayOfMonth
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.widget_challenges_of, today.text("LLLL", appLocale)), Modifier.weight(1f).semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
                Text(if (left > 0) pluralStringResource(R.plurals.widget_days_left, left, left) else stringResource(R.string.challenges_last_day), style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextSecondary)
            }
            state.month.forEach { ChallengeLine(it) }
            Text(stringResource(R.string.challenges_note), style = LionType.caption, color = LionTheme.colors.TextSecondary)
        }
        ListLabel(stringResource(R.string.challenges_badges), Modifier.padding(top = LionSpace.x10))
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) { state.badges.forEach { badge -> BadgePill(badge) { opened = badge.kind } } }
        if (state.past.isNotEmpty()) {
            ListLabel(stringResource(R.string.challenges_past), Modifier.padding(top = LionSpace.x10))
            LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) { state.past.forEach { (month, challenges) -> PastMonth(month, challenges) } }
        }
    }
}

@Composable
private fun PastMonth(month: YearMonth, challenges: List<Challenge>) {
    val done = challenges.count { it.isDone }
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Text(month.atDay(1).text("MMMMy", appLocale).replaceFirstChar { it.uppercase() }, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
        LionSegments(challenges.sortedByDescending { it.isDone }.map { if (it.isDone) 1f else 0f }, Modifier.width(LionSize.Tile), color = LionTheme.colors.PositiveText)
        Text(stringResource(R.string.challenges_of, done, challenges.size), style = LionType.number, color = LionTheme.colors.TextSecondary)
    }
}

/** Cómo se gana una insignia, qué día se ganó cada nivel y lo que piden los que faltan. */
@Composable
private fun BadgeSheet(badge: Badge, onTell: () -> Unit, onDismiss: () -> Unit) {
    val colors = LionTheme.colors
    LionSheet(onDismiss, title = badge.kind.label, subtitle = badge.kind.how, scrolls = false) {
        Column(Modifier.fillMaxWidth().fadingVerticalScroll(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            BadgeMark(badge, Modifier.padding(top = LionSpace.x12), size = LionSize.Tile * 1.6f)
            Text(stringResource(R.string.badge_so_far, badge.kind.amount(badge.value)), style = LionType.title, color = colors.TextPrimary)
            if (badge.level > 0 && Module.Community.isOn) LionButton(stringResource(R.string.feed_tell), onTell, icon = UiIcons.Community, style = LionButtonStyle.Secondary)
            badge.kind.goals.forEachIndexed { index, goal ->
                Hairline()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    val day = badge.earned.getOrNull(index)
                    Text(badge.kind.amount(goal), Modifier.weight(1f), style = LionType.body, color = if (day != null) colors.TextPrimary else colors.TextSecondary)
                    Text(
                        day?.text("dMMMy", appLocale) ?: if (index == badge.level) stringResource(R.string.badge_next, (goal - badge.value).coerceAtLeast(1)) else "—",
                        style = LionType.secondary, color = if (day != null) colors.PositiveText else colors.TextSecondary
                    )
                }
            }
        }
    }
}
