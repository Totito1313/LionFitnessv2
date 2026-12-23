package com.schwarckstudio.lionfitness.ui.components.challenges

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Los retos de un mes: cuánto va de cada uno y cuántos días quedan. */
@Composable
fun ChallengesCard(challenges: List<Challenge>, today: LocalDate, modifier: Modifier = Modifier, badges: List<Badge> = emptyList(), onClick: (() -> Unit)? = null) {
    val colors = LionTheme.colors
    LionCard(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14), onClick = onClick) {
        challenges.forEach { ChallengeRow(it) }
        val left = challenges.firstOrNull()?.month?.let { ChronoUnit.DAYS.between(today, it.atEndOfMonth()).toInt() } ?: 0
        val done = challenges.count { it.isDone }
        Text(
            pluralStringResource(R.plurals.challenges_done, done, done, challenges.size) + " · " +
                if (left > 0) pluralStringResource(R.plurals.challenges_left, left, left) else stringResource(R.string.challenges_last_day),
            style = LionType.secondary, color = if (done == challenges.size) colors.PositiveText else colors.TextSecondary
        )
        if (badges.isNotEmpty()) {
            Hairline()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) { badges.forEach { BadgeCell(it, Modifier.weight(1f)) } }
        }
    }
}

@Composable
private fun ChallengeRow(challenge: Challenge) {
    val colors = LionTheme.colors
    val color = if (challenge.isDone) colors.PositiveText else colors.Chart
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        IconCircle(if (challenge.isDone) UiIcons.Check else challenge.kind.icon, color = color)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
                Text(challenge.kind.label, Modifier.weight(1f), style = LionType.body, color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(challenge.countText(), style = LionType.number, color = colors.TextSecondary)
            }
            LionProgressBar(challenge.progress, color = color)
        }
    }
}

/** Una insignia con su nombre y lo que lleva. */
@Composable
fun BadgeCell(badge: Badge, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    Column(modifier.semantics(mergeDescendants = true) { }, horizontalAlignment = Alignment.CenterHorizontally) {
        BadgeMedal(badge)
        Text(
            badge.kind.label, Modifier.padding(top = LionSpace.x6), style = LionType.caption, color = if (badge.level > 0) colors.TextPrimary else colors.TextSecondary,
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(
            if (badge.level > 0) stringResource(R.string.badge_level, badge.level) else stringResource(R.string.badge_none), style = LionType.caption, color = colors.TextSecondary, maxLines = 1
        )
    }
}

/** Una insignia recién ganada, al terminar el entreno que la dio. */
@Composable
fun NewBadgeCard(badge: Badge, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = LionTheme.colors
    LionCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            BadgeMedal(badge)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.badge_new), style = LionType.secondary, color = colors.TextSecondary)
                Text(badge.kind.amount(badge.kind.goals[badge.level - 1]), style = LionType.title, color = colors.TextPrimary)
                Text(stringResource(R.string.badge_level_of, badge.kind.label, badge.level), style = LionType.secondary, color = colors.TextSecondary)
            }
        }
    }
}
