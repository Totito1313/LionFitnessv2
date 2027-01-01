package com.schwarckstudio.lionfitness.ui.components.challenges

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.BadgeKind
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.ChallengeKind
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionBadge
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.markOf
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import com.schwarckstudio.lionfitness.util.localText

/** El color de cada reto, para rellenos con blanco encima. */
val ChallengeKind.color: Color
    @Composable @ReadOnlyComposable get() = with(LionTheme.colors) {
        when (this@color) { ChallengeKind.Days -> RoutinePush; ChallengeKind.Kilos -> RoutineCore; ChallengeKind.Records -> RoutineOchre; ChallengeKind.WholeBody -> RoutinePull }
    }

val BadgeKind.color: Color
    @Composable @ReadOnlyComposable get() = with(LionTheme.colors) {
        when (this@color) {
            BadgeKind.Workouts -> RoutinePush
            BadgeKind.Streak -> RoutineLegs
            BadgeKind.Tonnes -> RoutinePull
            BadgeKind.Records -> RoutineOchre
            BadgeKind.Exercises -> RoutineFull
            BadgeKind.WholeBody -> RoutineOther
            BadgeKind.Hours -> RoutineCore
        }
    }

/** Un reto en una línea: qué es, cuánto va y cuánto falta. */
@Composable
fun ChallengeLine(challenge: Challenge, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    val color = challenge.kind.color
    Row(modifier.fillMaxWidth().semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        IconCircle(challenge.kind.icon, color = colors.OnDark, background = color)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
                Text(challenge.kind.label, Modifier.weight(1f), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(if (challenge.isDone) stringResource(R.string.challenge_done) else challenge.countText(), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (challenge.isDone) colors.PositiveText else colors.TextSecondary, maxLines = 1)
            }
            LionProgressBar(challenge.progress, color = if (challenge.isDone) colors.PositiveText else colors.markOf(color), height = 7.dp)
        }
    }
}

/** El círculo de un reto, con lo que lleva alrededor. */
@Composable
fun ChallengeRing(challenge: Challenge, modifier: Modifier = Modifier) {
    val color = if (challenge.isDone) LionTheme.colors.PositiveText else LionTheme.colors.markOf(challenge.kind.color)
    ProgressRing(challenge.progress, color, modifier.size(RingSize)) { IconCircle(challenge.kind.icon, color = LionTheme.colors.OnDark, size = LionSize.Large, background = challenge.kind.color) }
}

private val RingSize = 56.dp

@Composable
private fun ProgressRing(progress: Float, color: Color, modifier: Modifier, content: @Composable () -> Unit) {
    val track = LionTheme.colors.Track
    Box(
        modifier.drawBehind {
            val stroke = Stroke(4.dp.toPx(), cap = StrokeCap.Round)
            val inset = stroke.width / 2
            val area = Size(size.width - inset * 2, size.height - inset * 2)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), area, style = stroke)
            if (progress > 0f) drawArc(color, -90f, 360f * progress, false, Offset(inset, inset), area, style = stroke)
        }, contentAlignment = Alignment.Center
    ) { content() }
}

/** El círculo de una insignia, con el nivel que se lleva. Sin ganar todavía, sin color. */
@Composable
fun BadgeMark(badge: Badge, modifier: Modifier = Modifier, size: Dp = LionSize.Thumb) {
    val colors = LionTheme.colors
    val isWon = badge.level > 0
    // En un círculo grande la esquina del cuadrado queda lejos del borde: se mete hacia dentro
    val inset = (size - LionSize.Thumb).coerceAtLeast(0.dp) * 0.15f
    Box(modifier, contentAlignment = Alignment.Center) {
        IconCircle(badge.kind.icon, color = if (isWon) colors.OnDark else colors.TextSecondary, size = size, background = if (isWon) badge.kind.color else colors.Cell)
        LionBadge(badge.level.takeIf { isWon }?.toString(), color = colors.Gold) { Spacer(Modifier.size(size - inset * 2)) }
    }
}

/** Una insignia en su píldora: qué nivel es, cuánto falta para el siguiente y lo que pide. */
@Composable
fun BadgePill(badge: Badge, modifier: Modifier = Modifier, onClick: () -> Unit) = LionPill(modifier, onClick = onClick) {
    val colors = LionTheme.colors
    BadgeMark(badge)
    Column(Modifier.weight(1f).padding(start = LionSpace.x14, end = LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PillTitle(badge.kind.label, Modifier.weight(1f))
            Text(badge.next?.toDouble()?.localText(0) ?: stringResource(R.string.badge_all), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.TextSecondary)
        }
        LionProgressBar(badge.progress, color = colors.markOf(badge.kind.color), height = 7.dp)
        Text(badge.kind.amount(badge.value), style = LionType.control, color = colors.TextSecondary, maxLines = 1)
    }
}

/** La insignia que está a punto de subir, en cartel. */
@Composable
fun NearestBadge(badge: Badge, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val ink = LionTheme.colors.OnDark
    val next = badge.next ?: return
    Box(modifier.fillMaxWidth().pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).poster(badge.kind.color, LionShapes.Card).semantics(mergeDescendants = true) {}) {
        Icon(badge.kind.icon, null, Modifier.align(Alignment.CenterEnd).offset(x = GhostOut).size(GhostSize), ink.copy(alpha = 0.26f))
        Column(Modifier.padding(horizontal = LionSpace.x20, vertical = LionSpace.x18).fillMaxWidth(0.76f)) {
            Text(stringResource(R.string.badge_nearest), style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = ink)
            Text(stringResource(R.string.badge_missing, badge.kind.amount((next - badge.value).coerceAtLeast(1))), Modifier.padding(vertical = LionSpace.x4), ink, style = LionType.display, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(stringResource(R.string.badge_goes_up, badge.kind.label, badge.level + 1), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = ink)
        }
    }
}

private val GhostSize = 170.dp
private val GhostOut = 26.dp

/** Una insignia recién ganada, al terminar el entreno que la dio. */
@Composable
fun NewBadgeCard(badge: Badge, modifier: Modifier = Modifier, onClick: () -> Unit) = LionPill(modifier, onClick = onClick) {
    BadgeMark(badge)
    Column(Modifier.weight(1f).padding(start = LionSpace.x14)) {
        Text(stringResource(R.string.badge_new), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        PillTitle(badge.kind.amount(badge.kind.goals[badge.level - 1]))
        Text(stringResource(R.string.badge_level_of, badge.kind.label, badge.level), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}
