package com.schwarckstudio.lionfitness.ui.screens.community

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.GymPost
import com.schwarckstudio.lionfitness.domain.model.GymPostKind
import com.schwarckstudio.lionfitness.domain.model.GymShare
import com.schwarckstudio.lionfitness.domain.model.Membership
import com.schwarckstudio.lionfitness.domain.model.MembershipState
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.ReportReason
import com.schwarckstudio.lionfitness.domain.model.localDate
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionRefresh
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** El gimnasio de uno: hasta cuándo se está al día, lo que viene, lo que cuentan y dónde queda. */
@Composable
fun GymScreen(gymId: String, viewModel: GymViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val mine = state.gyms.find { it.gym.id == gymId }
    var leaving by rememberSaveable { mutableStateOf(false) }
    var showing by rememberSaveable { mutableStateOf(false) }
    var reading by remember { mutableStateOf<GymPost?>(null) }
    val isMuted = gymId in state.muted
    LifecycleResumeEffect(gymId) {
        viewModel.refreshIfOld()
        onPauseOrDispose {}
    }
    ProblemToast(state.problem, viewModel::problemShown)
    ConfigureTopBar(
        mine?.gym?.name ?: stringResource(R.string.gym_mine), onBackClick = { navigator.back() },
        menuItems = if (mine == null) emptyList() else listOfNotNull(
            TopBarMenuItem(stringResource(if (isMuted) R.string.gym_unmute else R.string.gym_mute), { viewModel.mute(gymId, !isMuted) }, UiIcons.Bell),
            if (mine.membership != null) TopBarMenuItem(stringResource(R.string.gym_leave), { leaving = true }, UiIcons.Close, LionTheme.colors.NegativeText) else null
        )
    )
    if (state.isLoading) return
    if (mine == null) return Column(Modifier.fillMaxSize().padding(barsPadding())) { LionEmpty(UiIcons.Gym, stringResource(R.string.gym_gone), stringResource(R.string.gym_gone_note), hero = true) }
    if (leaving) LionConfirmSheet(
        title = stringResource(R.string.gym_leave_title, mine.gym.name), message = stringResource(R.string.gym_leave_message), confirmText = stringResource(R.string.gym_leave),
        onConfirm = { leaving = false; viewModel.leave(gymId) { navigator.back() } }, onDismissRequest = { leaving = false }
    )
    if (showing) ShareSheet(mine, state.shares[gymId] ?: GymShare(days = false), state.isWorking, { viewModel.share(gymId, it) }) { showing = false }
    reading?.let { post ->
        val toasts = LocalToasts.current
        val sent = stringResource(R.string.flag_sent)
        // Quien lleva el gimnasio no se denuncia: lo quita
        PostSheet(post, state.isWorking, if (mine.role == null) { reason -> viewModel.flag(post.id, reason) { toasts.show(sent, LionTone.Success); reading = null } } else null) { reading = null }
    }

    val now = remember(mine) { Instant.now() }
    val events = remember(mine) { mine.events(now) }
    LionRefresh(state.isPulled, { viewModel.refresh(isPulled = true) }) { Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(barsPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        mine.membership?.let { MembershipCard(it, mine) }
        if (mine.staff != null) LionPill(onClick = { navigator.navigate(Screen.GymAdmin(gymId)) }) {
            PillHeader(stringResource(R.string.gym_manage), stringResource(R.string.gym_manage_note, mine.staff!!.label.lowercase())) { IconCircle(UiIcons.Settings, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = mine.color()) }
        }
        if (events.isNotEmpty()) ListLabel(stringResource(R.string.gym_events), Modifier.padding(top = LionSpace.x6), events.size.toString())
        events.forEach { EventPill(it, mine.color()) { reading = it } }
        if (mine.news.isNotEmpty()) ListLabel(stringResource(R.string.gym_news), Modifier.padding(top = LionSpace.x6))
        mine.news.forEach { post -> NewsPill(post) { reading = post } }
        if (events.isEmpty() && mine.news.isEmpty()) LionCard(Modifier.fillMaxWidth()) { Text(stringResource(R.string.gym_quiet), color = LionTheme.colors.TextSecondary, style = LionType.body) }
        if (mine.membership != null) LionPill(Modifier.padding(top = LionSpace.x6), { showing = true }) {
            PillHeader(stringResource(R.string.gym_share), state.shares[gymId]?.told() ?: stringResource(R.string.gym_share_nothing)) { IconCircle(UiIcons.Eye, color = LionTheme.colors.InfoText, size = LionSize.Thumb) }
        }
        About(mine)
    } }
}

@Composable
private fun MembershipCard(membership: Membership, mine: MyGym) {
    val today = LocalDate.now()
    val state = membership.state(today)
    val color = mine.color()
    val ink = LionTheme.colors.OnDark
    Box(Modifier.fillMaxWidth().poster(color, LionShapes.Card)) {
        Icon(UiIcons.Gym, null, Modifier.align(Alignment.CenterEnd).offset(x = LionSpace.x24).size(LionSize.Tile * 1.9f), ink.copy(alpha = LionVeil.Light))
        Column(Modifier.fillMaxWidth().padding(LionSpace.x20).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Text(membership.plan ?: stringResource(R.string.gym_membership), color = ink, style = LionType.title)
            val left = membership.daysLeft(today)?.takeIf { state == MembershipState.Active || state == MembershipState.EndsSoon }
            if (left != null) Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Text(left.toString(), Modifier.alignByBaseline(), ink, style = LionType.clock, maxLines = 1)
                Text(pluralStringResource(R.plurals.gym_days_word, left), Modifier.alignByBaseline(), ink, style = LionType.headline)
            } else Text(stringResource(when (state) { MembershipState.Paused -> R.string.gym_state_paused; MembershipState.Ended -> R.string.gym_ended_short; else -> R.string.gym_state_open_short }), color = ink, style = LionType.hero, maxLines = 1)
            Text(membership.told(today, counts = false), color = ink, style = LionType.body.copy(fontWeight = FontWeight.Bold))
            if (state == MembershipState.EndsSoon || state == MembershipState.Ended) Text(stringResource(R.string.gym_renew), color = ink, style = LionType.secondary)
        }
    }
}

@Composable
private fun EventPill(post: GymPost, color: Color, onClick: () -> Unit) = LionPill(onClick = onClick) {
    PillHeader(post.title, post.whenText(appLocale)) { IconCircle(UiIcons.Calendar, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = color) }
}

@Composable
private fun NewsPill(post: GymPost, onClick: () -> Unit) = LionPill(onClick = onClick) {
    val isNotice = post.type == GymPostKind.Notice
    PillHeader(post.title, listOfNotNull(post.created?.localDate()?.text("dMMM", appLocale), post.body?.lineSequence()?.first()).joinToString(". ")) {
        IconCircle(if (isNotice) UiIcons.Bell else UiIcons.News, color = if (isNotice) LionTheme.colors.GoldText else LionTheme.colors.InfoText, size = LionSize.Thumb)
    }
}

/** «Sábado 9 de enero, 18:00». */
internal fun GymPost.whenText(locale: Locale): String? {
    return (starts ?: return null).dayAndTime(locale) + ends?.let { " – ${shortTime(locale).format(it)}" }.orEmpty()
}

internal fun Instant.dayAndTime(locale: Locale): String = "${localDate().text("EEEEdMMMM", locale).replaceFirstChar { it.uppercase() }}, ${shortTime(locale).format(this)}"
private fun shortTime(locale: Locale) = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).withZone(ZoneId.systemDefault())

@Composable
private fun PostSheet(post: GymPost, isWorking: Boolean, onFlag: ((ReportReason) -> Unit)?, onDismiss: () -> Unit) {
    var flagging by remember { mutableStateOf(false) }
    if (flagging && onFlag != null) return ReportSheet(isWorking, onFlag, onDismiss = onDismiss)
    LionSheet(onDismiss, title = post.title, subtitle = post.whenText(appLocale) ?: post.created?.localDate()?.text("EEEEdMMMM", appLocale)?.replaceFirstChar { it.uppercase() }) {
        Text(post.body ?: stringResource(R.string.gym_post_empty), color = LionTheme.colors.TextPrimary, style = LionType.body)
        if (onFlag != null) Text(
            stringResource(R.string.feed_report), Modifier.pressable({ flagging = true }).padding(top = LionSpace.x14), LionTheme.colors.TextTertiary, style = LionType.caption.copy(fontWeight = FontWeight.Bold)
        )
    }
}

/** «Los días que vas y los récords». */
@Composable
private fun GymShare.told(): String = listOfNotNull(
    if (days) stringResource(R.string.gym_share_days) else null, if (volume) stringResource(R.string.gym_share_volume) else null, if (records) stringResource(R.string.gym_share_records) else null
).joinToString(", ").ifEmpty { stringResource(R.string.gym_share_nothing) }

/** Qué se le enseña al gimnasio. Todo empieza apagado y se quita con un toque. */
@Composable
private fun ShareSheet(mine: MyGym, share: GymShare, isWorking: Boolean, onChange: (GymShare) -> Unit, onDismiss: () -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.gym_share), subtitle = mine.gym.name) {
    Text(stringResource(R.string.gym_share_note), Modifier.padding(bottom = LionSpace.x6), LionTheme.colors.TextSecondary, style = LionType.secondary)
    LionSwitchRow(stringResource(R.string.gym_share_days), share.days, { onChange(share.copy(days = it)) }, subtitle = stringResource(R.string.gym_share_days_note), enabled = !isWorking)
    LionSwitchRow(stringResource(R.string.gym_share_volume), share.volume, { onChange(share.copy(volume = it)) }, subtitle = stringResource(R.string.gym_share_volume_note), enabled = !isWorking)
    LionSwitchRow(stringResource(R.string.gym_share_records), share.records, { onChange(share.copy(records = it)) }, subtitle = stringResource(R.string.gym_share_records_note), enabled = !isWorking)
    Text(stringResource(R.string.gym_share_never), Modifier.padding(top = LionSpace.x10), LionTheme.colors.TextSecondary, style = LionType.caption)
    LionButton(stringResource(R.string.kit_done), onDismiss, Modifier.fillMaxWidth().padding(top = LionSpace.x14))
}

/** Dónde queda, a qué hora abre y cómo hablar con ellos. */
@Composable
private fun About(mine: MyGym) {
    val gym = mine.gym
    val context = LocalContext.current
    val rows = listOfNotNull<Triple<ImageVector, String, Intent?>>(
        gym.address?.let { Triple(UiIcons.Target, listOfNotNull(it, gym.city).joinToString(", "), Intent(Intent.ACTION_VIEW, "geo:0,0?q=${android.net.Uri.encode(listOfNotNull(gym.name, it, gym.city).joinToString(", "))}".toUri())) },
        gym.hours?.let { Triple(UiIcons.Clock, it, null) },
        gym.phone?.let { Triple(UiIcons.Bell, it, Intent(Intent.ACTION_DIAL, "tel:${it.filter { char -> char.isDigit() || char == '+' }}".toUri())) },
        gym.website?.takeIf { it.startsWith("https://") }?.let { Triple(UiIcons.Link, it.removePrefix("https://").removeSuffix("/"), Intent(Intent.ACTION_VIEW, it.toUri())) }
    )
    if (gym.about == null && rows.isEmpty()) return
    Text(stringResource(R.string.gym_about), Modifier.padding(start = LionSpace.x4, top = LionSpace.x10).semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.section)
    gym.about?.let { LionCard(Modifier.fillMaxWidth()) { Text(it, color = LionTheme.colors.TextPrimary, style = LionType.body) } }
    if (rows.isNotEmpty()) LionRowGroup(null) {
        rows.forEachIndexed { index, (icon, text, intent) ->
            if (index > 0) RowDivider()
            LionRow(text, icon = icon, onClick = intent?.let { { context.open(it) } })
        }
    }
}

private fun Context.open(intent: Intent) = try {
    startActivity(intent)
} catch (e: ActivityNotFoundException) {
    // Sin una app que lo abra, el dato sigue a la vista
}
