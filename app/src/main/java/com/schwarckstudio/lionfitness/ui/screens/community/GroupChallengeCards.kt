package com.schwarckstudio.lionfitness.ui.screens.community

import android.icu.text.ListFormatter
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ChallengePhase
import com.schwarckstudio.lionfitness.domain.logic.ChallengeSpan
import com.schwarckstudio.lionfitness.domain.logic.daysLeft
import com.schwarckstudio.lionfitness.domain.logic.leader
import com.schwarckstudio.lionfitness.domain.logic.leaders
import com.schwarckstudio.lionfitness.domain.logic.phase
import com.schwarckstudio.lionfitness.domain.logic.placeOf
import com.schwarckstudio.lionfitness.domain.model.ChallengePerson
import com.schwarckstudio.lionfitness.domain.model.GroupChallenge
import com.schwarckstudio.lionfitness.domain.model.GroupMetric
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.Person
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.markOf
import com.schwarckstudio.lionfitness.ui.theme.personal
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightNumber
import java.time.LocalDate
import kotlin.math.roundToInt

/** Alguien y lo que lleva, en una barra de su color. La usan la semana entre amigos y los retos. */
@Composable
internal fun PersonBar(person: Person, isMe: Boolean, told: String, share: Float, place: Int? = null) = Row(
    Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
) {
    if (place != null) Text(place.toString(), Modifier.widthIn(min = LionSpace.x10), color = LionTheme.colors.TextSecondary, style = LionType.number.copy(fontWeight = FontWeight.Bold))
    Avatar(person, LionSize.Medium)
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(if (isMe) stringResource(R.string.feed_you) else person.name, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(told, color = LionTheme.colors.TextSecondary, style = LionType.secondary)
        }
        LionProgressBar(share, color = LionTheme.colors.personal(person.color)?.let { LionTheme.colors.markOf(it) } ?: LionTheme.colors.Chart, height = LionSpace.x6)
    }
}

/** Un reto con otros: quién va por delante o cuánto se ha juntado. Tocarlo enseña a todos. */
@Composable
internal fun GroupChallengeCard(challenge: GroupChallenge, isWorking: Boolean, onJoin: () -> Unit, modifier: Modifier = Modifier, onOpen: () -> Unit) {
    val metric = challenge.measures ?: return
    val today = LocalDate.now()
    val phase = challenge.phase(today)
    LionCard(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12), onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            IconCircle(metric.icon, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = metric.color)
            Column(Modifier.weight(1f)) {
                Text(challenge.title, color = LionTheme.colors.TextPrimary, style = LionType.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(challenge.rule(), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            }
            LionTag(challenge.timeText(today), color = if (phase == ChallengePhase.On) LionTheme.colors.InfoText else LionTheme.colors.TextSecondary)
        }
        if (challenge.goal != null) Together(challenge, metric)
        else if (phase == ChallengePhase.Over) Text(challenge.outcome(), color = LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Bold))
        if (challenge.goal == null && challenge.leader() != null) Ranking(challenge, metric, ShownInCard)
        // Recién lanzado no hay a quién poner: se dice quién está y que aún no ha empezado nadie
        else if (challenge.goal == null && challenge.joined && phase == ChallengePhase.On) Text(
            listOf(pluralStringResource(R.plurals.challenge_people, challenge.people, challenge.people), stringResource(R.string.challenge_nobody_yet)).joinToString(". "), color = LionTheme.colors.TextSecondary, style = LionType.secondary
        )
        if (!challenge.joined && phase != ChallengePhase.Over) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            LionButton(stringResource(R.string.event_go), onJoin, icon = UiIcons.Plus, enabled = !isWorking)
            Text(pluralStringResource(R.plurals.challenge_people, challenge.people, challenge.people), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
        }
    }
}

/** Lo que se lleva juntado. */
@Composable
private fun Together(challenge: GroupChallenge, metric: GroupMetric) {
    val goal = challenge.goal ?: return
    val isDone = challenge.total >= goal
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Row {
            Text(stringResource(R.string.challenge_so_far, metric.bare(challenge.total), metric.told(goal.toLong())), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Bold))
            if (isDone) Text(stringResource(R.string.challenge_reached), color = LionTheme.colors.PositiveText, style = LionType.secondary.copy(fontWeight = FontWeight.Bold))
        }
        LionProgressBar((challenge.total.toFloat() / goal).coerceIn(0f, 1f), color = if (isDone) LionTheme.colors.PositiveText else metric.color.readableOn(LionTheme.colors.CardBackground, 3f))
    }
}

/** Los primeros y, si no está entre ellos, uno mismo con su puesto. */
@Composable
private fun Ranking(challenge: GroupChallenge, metric: GroupMetric, most: Int) {
    val first = challenge.top.sortedBy { it.place }.take(most)
    val shown = first + listOfNotNull(challenge.me?.takeIf { me -> first.none { it.mine } })
    val best = (challenge.leader()?.value ?: 0).coerceAtLeast(1)
    // Con todos a cero no hay primero ni segundo
    val hasStarted = challenge.leader() != null
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        shown.forEach { one: ChallengePerson -> PersonBar(one.person, one.mine, metric.told(one.value.toLong()), one.value.toFloat() / best, challenge.placeOf(one).takeIf { hasStarted }) }
    }
}

/** El reto entero, con todos, y lo que se puede hacer con él. */
@Composable
internal fun GroupChallengeSheet(challenge: GroupChallenge, isWorking: Boolean, viewModel: CommunityViewModel, onDismiss: () -> Unit) {
    var reporting by remember { mutableStateOf(false) }
    if (reporting) return ReportSheet(isWorking, { viewModel.reportChallenge(challenge.id, it, onDismiss) }, onDismiss = onDismiss)
    val metric = challenge.measures ?: return
    val today = LocalDate.now()
    val isOver = challenge.phase(today) == ChallengePhase.Over
    LionSheet(onDismiss, title = challenge.title, subtitle = listOf(challenge.rule(), challenge.timeText(today)).joinToString(" · ")) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            if (isOver) Text(challenge.outcome(), color = LionTheme.colors.TextPrimary, style = LionType.section)
            Together(challenge, metric)
            Ranking(challenge, metric, Int.MAX_VALUE)
            Text(
                listOfNotNull(challenge.gym?.name ?: challenge.author?.takeIf { !challenge.mine }?.let { stringResource(R.string.challenge_by, it.name) }, stringResource(R.string.challenge_note)).joinToString(". "),
                color = LionTheme.colors.TextSecondary, style = LionType.secondary
            )
            if (!isOver) LionButton(
                stringResource(if (challenge.joined) R.string.challenge_leave else R.string.event_go), { viewModel.joinChallenge(challenge.id, !challenge.joined); if (challenge.joined) onDismiss() }, Modifier.fillMaxWidth(),
                if (challenge.joined) LionButtonStyle.Secondary else LionButtonStyle.Primary, loading = isWorking
            )
            if (challenge.removable) LionRow(stringResource(R.string.challenge_delete), icon = UiIcons.Trash, subtitle = stringResource(R.string.challenge_delete_note), color = LionTheme.colors.NegativeText, onClick = { viewModel.deleteChallenge(challenge.id, onDismiss) })
            if (!challenge.mine) LionRow(stringResource(R.string.feed_report), icon = UiIcons.Warning, subtitle = stringResource(R.string.feed_report_note), onClick = { reporting = true })
        }
    }
}

/** Un reto nuevo: qué se mide, si se compite o se junta, hasta cuándo y para quién. */
@Composable
internal fun NewChallengeSheet(gyms: List<MyGym>, isWorking: Boolean, viewModel: CommunityViewModel, onDismiss: () -> Unit) {
    val mine = gyms.filter { it.staff != null }
    var title by rememberSaveable { mutableStateOf("") }
    var metric by rememberSaveable { mutableStateOf(GroupMetric.Days) }
    var together by rememberSaveable { mutableStateOf(false) }
    var span by rememberSaveable { mutableStateOf(ChallengeSpan.Seven) }
    var steps by rememberSaveable { mutableIntStateOf(UsualSteps) }
    var to by rememberSaveable { mutableIntStateOf(0) }
    val suggested = stringResource(if (together) R.string.challenge_title_together else metric.question)
    val goal = metric.goal(steps)
    val ends = span.end(LocalDate.now())
    LionSheet(onDismiss, title = stringResource(R.string.challenge_new)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            LionTabs(listOf(stringResource(R.string.challenge_versus), stringResource(R.string.challenge_together)), if (together) 1 else 0, { together = it == 1 })
            LionTextField(title, { title = it.take(LongestTitle) }, label = stringResource(R.string.challenge_name), placeholder = suggested, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                GroupMetric.entries.forEach { one -> LionChip(stringResource(one.label), one == metric, { metric = one }, icon = one.icon) }
            }
            if (together) LionStepper(steps, { steps = it }, 1..MostSteps, stringResource(R.string.challenge_goal), Modifier.fillMaxWidth(), valueText = metric.told(goal.toLong()))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                ChallengeSpan.entries.forEach { one -> LionChip(stringResource(one.label), one == span, { span = one }) }
            }
            if (mine.isNotEmpty()) LionTabs(listOf(stringResource(R.string.friends_title)) + mine.take(MostGyms).map { it.gym.name }, to, { to = it })
            Text(
                stringResource(R.string.challenge_until, ends.text("EEEEdMMMM", appLocale)) + ". " + stringResource(R.string.challenge_note), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary
            )
            LionButton(
                stringResource(R.string.challenge_go), { viewModel.createChallenge(title.trim().ifEmpty { suggested }, metric, goal.takeIf { together }, ends, mine.getOrNull(to - 1)?.gym?.id, onDismiss) }, Modifier.fillMaxWidth(),
                enabled = title.isBlank() || title.trim().length >= ShortestTitle, loading = isWorking
            )
        }
    }
}

private val GroupMetric.icon: ImageVector get() = when (this) { GroupMetric.Days -> UiIcons.Calendar; GroupMetric.Kilos -> UiIcons.Weight; GroupMetric.Minutes -> UiIcons.ClockFilled }

private val GroupMetric.color: Color @Composable get() = when (this) { GroupMetric.Days -> LionTheme.colors.RoutinePush; GroupMetric.Kilos -> LionTheme.colors.RoutineLegs; GroupMetric.Minutes -> LionTheme.colors.RoutinePull }

@get:StringRes
private val GroupMetric.label: Int get() = when (this) { GroupMetric.Days -> R.string.challenge_days; GroupMetric.Kilos -> R.string.challenge_kilos; GroupMetric.Minutes -> R.string.challenge_minutes }

@get:StringRes
private val GroupMetric.question: Int get() = when (this) { GroupMetric.Days -> R.string.challenge_who_days; GroupMetric.Kilos -> R.string.challenge_who_kilos; GroupMetric.Minutes -> R.string.challenge_who_minutes }

/** «3 días», «8.450 kg», «2 h 10 min». */
@Composable
private fun GroupMetric.told(value: Long): String = when (this) {
    GroupMetric.Days -> pluralStringResource(R.plurals.challenge_day_count, value.toInt(), value.toInt())
    GroupMetric.Kilos -> value.toDouble().weighed(0)
    GroupMetric.Minutes -> durationText(value * 60)
}

/** Lo juntado, delante de la meta: «72 de 100 días» y no «72 días de 100 días». */
@Composable
private fun GroupMetric.bare(value: Long): String = when (this) {
    GroupMetric.Days -> value.toString()
    GroupMetric.Kilos -> value.toDouble().weightNumber(appLocale, 0, grouping = true)
    GroupMetric.Minutes -> told(value)
}

/** La meta se mueve a saltos redondos en lo que ve la persona, sean kilos o libras. */
private fun GroupMetric.goal(steps: Int): Int = when (this) { GroupMetric.Days -> steps * 5; GroupMetric.Kilos -> (steps * 10_000 * Units.kilos).roundToInt(); GroupMetric.Minutes -> steps * 5 * 60 }

@get:StringRes
private val ChallengeSpan.label: Int get() = when (this) { ChallengeSpan.Week -> R.string.challenge_week; ChallengeSpan.Seven -> R.string.challenge_seven; ChallengeSpan.Thirty -> R.string.challenge_thirty; ChallengeSpan.Month -> R.string.challenge_month }

@Composable
private fun GroupChallenge.rule(): String = when {
    goal != null -> stringResource(R.string.challenge_rule_together)
    measures == GroupMetric.Days -> stringResource(R.string.challenge_rule_days)
    measures == GroupMetric.Kilos -> stringResource(R.string.challenge_rule_kilos)
    else -> stringResource(R.string.challenge_rule_minutes)
}

@Composable
private fun GroupChallenge.timeText(today: LocalDate): String = when (phase(today)) {
    ChallengePhase.Ahead -> stringResource(R.string.challenge_from, first.text("dMMM", appLocale))
    ChallengePhase.Over -> stringResource(R.string.challenge_over)
    ChallengePhase.On -> daysLeft(today).let { if (it == 1) stringResource(R.string.challenge_last_day) else pluralStringResource(R.plurals.challenge_left, it, it) }
}

@Composable
private fun GroupChallenge.outcome(): String = when {
    goal != null -> stringResource(if (total >= goal) R.string.challenge_reached else R.string.challenge_missed)
    leader() == null -> stringResource(R.string.challenge_nobody)
    leaders().size > 1 -> leaders().let { tied ->
        val names = ListFormatter.getInstance(appLocale).format(tied.filterNot { it.mine }.take(MostNames).map { it.name })
        stringResource(if (tied.any { it.mine }) R.string.challenge_tied_me else R.string.challenge_tied, names)
    }
    leader()?.mine == true -> stringResource(R.string.challenge_won_me)
    else -> stringResource(R.string.challenge_won, leader()?.name.orEmpty())
}

private const val ShownInCard = 3
private const val MostNames = 3
private const val UsualSteps = 4
private const val MostSteps = 100
private const val MostGyms = 2
private const val LongestTitle = 60
private const val ShortestTitle = 2
