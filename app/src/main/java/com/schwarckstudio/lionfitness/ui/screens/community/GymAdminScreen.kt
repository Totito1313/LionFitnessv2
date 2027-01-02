package com.schwarckstudio.lionfitness.ui.screens.community

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.GYM_LINK
import com.schwarckstudio.lionfitness.domain.logic.spokenCode
import com.schwarckstudio.lionfitness.domain.model.Gym
import com.schwarckstudio.lionfitness.domain.model.GymPost
import com.schwarckstudio.lionfitness.domain.model.GymPostKind
import com.schwarckstudio.lionfitness.domain.model.GymRole
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.Membership
import com.schwarckstudio.lionfitness.domain.model.MembershipState
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.SharedTraining
import com.schwarckstudio.lionfitness.domain.model.localDate
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCalendar
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionMiniBars
import com.schwarckstudio.lionfitness.ui.components.kit.LionPickerField
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionRefresh
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTimeWheel
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.QrCard
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weightWords
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

private enum class AdminTab(@StringRes val label: Int, val isFor: (GymRole) -> Boolean) {
    Members(R.string.gym_tab_members, GymRole::runsIt), Posts(R.string.gym_tab_posts, GymRole::runsIt), Training(R.string.gym_tab_training, GymRole::seesTraining), Page(R.string.gym_tab_page, { it == GymRole.Owner })
}

/** Lo que ve quien lleva el gimnasio. Que salga no es lo que lo protege: en cada llamada lo comprueba el servidor. */
@Composable
fun GymAdminScreen(gymId: String, viewModel: GymAdminViewModel = hiltViewModel()) {
    LaunchedEffect(gymId) { viewModel.open(gymId) }
    LifecycleResumeEffect(gymId) {
        viewModel.reloadIfOld()
        onPauseOrDispose {}
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    ProblemToast(state.problem, viewModel::problemShown)
    ConfigureTopBar(stringResource(R.string.gym_manage), onBackClick = { navigator.back() })
    val mine = state.mine ?: return
    val role = mine.staff ?: return
    val tabs = AdminTab.entries.filter { it.isFor(role) }
    var at by rememberSaveable { mutableIntStateOf(0) }
    val tab = tabs[at.coerceAtMost(tabs.lastIndex)]
    Column(Modifier.fillMaxSize().padding(top = barsPadding().calculateTopPadding())) {
        if (tabs.size > 1) LionTabs(tabs.map { stringResource(it.label) }, tabs.indexOf(tab), { at = it }, Modifier.padding(horizontal = LionSpace.x16).padding(bottom = LionSpace.x10))
        if (state.isOffline) LionAlert(stringResource(R.string.gym_problem_offline), Modifier.padding(horizontal = LionSpace.x16).padding(bottom = LionSpace.x10), tone = LionTone.Warning, action = stringResource(R.string.exercises_retry), onAction = { viewModel.reload() })
        LionRefresh(state.isPulled, { viewModel.reload(isPulled = true) }, below = false) { when (tab) {
            AdminTab.Members -> MembersTab(state, role, viewModel)
            AdminTab.Posts -> PostsTab(mine, state.goers, state.isWorking, viewModel)
            AdminTab.Training -> TrainingTab(state.training, state.names)
            AdminTab.Page -> PageTab(mine.gym, state.isWorking, viewModel)
        } }
    }
}

@Composable
private fun listPadding() = barsPadding().let { PaddingValues(start = LionSpace.x16, end = LionSpace.x16, bottom = it.calculateBottomPadding()) }

// Socios

private enum class MemberFilter(@StringRes val label: Int, val accepts: (MembershipState) -> Boolean) {
    All(R.string.gym_filter_all, { true }), Soon(R.string.gym_filter_soon, { it == MembershipState.EndsSoon }), Ended(R.string.gym_filter_ended, { it == MembershipState.Ended }), Paused(R.string.gym_filter_paused, { it == MembershipState.Paused })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MembersTab(state: GymAdminUiState, role: GymRole, viewModel: GymAdminViewModel) {
    var filter by rememberSaveable { mutableStateOf(MemberFilter.All) }
    var search by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<Membership?>(null) }
    var showing by remember { mutableStateOf<Membership?>(null) }
    val today = LocalDate.now()
    editing?.let { member -> MemberSheet(member, state.isWorking, { viewModel.saveMember(it) { new -> editing = null; showing = new } }, { viewModel.deleteMember(member.id) { editing = null } }) { editing = null } }
    // La ficha puede haber cambiado mientras se mira: el papel, el código ya leído
    showing?.let { shown -> state.members?.find { it.id == shown.id }?.let { member -> MemberCard(member, member.userId?.let(state.roles::get), role == GymRole.Owner, state.isWorking, viewModel, { showing = null; editing = member }) { showing = null } } }
    val members = state.members
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        item(key = "add") { LionButton(stringResource(R.string.gym_member_new), { editing = Membership(expiresOn = today.plusMonths(1).toString()) }, Modifier.fillMaxWidth(), icon = UiIcons.Plus) }
        if (members == null) {
            if (!state.isOffline) item(key = "loading") { Box(Modifier.fillMaxWidth().padding(LionSpace.x24), Alignment.Center) { LionSpinner(size = LionSize.Loader) } }
            return@LazyColumn
        }
        if (members.isEmpty()) {
            item(key = "empty") { LionEmpty(UiIcons.Users, stringResource(R.string.gym_members_none), stringResource(R.string.gym_members_none_note)) }
            return@LazyColumn
        }
        item(key = "filters") {
            Column(Modifier.padding(vertical = LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                val states = members.map { it.state(today) }.distinct()
                // Con todos en lo mismo no hay nada que separar
                if (states.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    MemberFilter.entries.forEach { one ->
                        val count = members.count { one.accepts(it.state(today)) }
                        if (one == MemberFilter.All || count > 0) LionChip("${stringResource(one.label)} · $count", one == filter, { filter = one })
                    }
                }
                if (members.size > ManyMembers) LionTextField(search, { search = it }, placeholder = stringResource(R.string.gym_member_search), icon = UiIcons.Search)
            }
        }
        items(members.filter { filter.accepts(it.state(today)) && (search.isBlank() || search.trim().lowercase() in it.name.lowercase()) }, key = { it.id }) { member ->
            val standing = member.state(today)
            LionPill(onClick = { showing = member }) {
                PillHeader(member.name, listOfNotNull(member.plan, member.told(today)).joinToString(". ")) {
                    IconCircle(
                        if (member.userId != null) UiIcons.User else UiIcons.Mail, size = LionSize.Thumb,
                        color = when (standing) { MembershipState.Ended -> LionTheme.colors.NegativeText; MembershipState.EndsSoon -> LionTheme.colors.WarningText; MembershipState.Paused -> LionTheme.colors.TextSecondary; MembershipState.Active -> LionTheme.colors.PositiveText }
                    )
                }
            }
        }
    }
}

private const val ManyMembers = 8

/** Los meses que se suelen vender de una vez. */
private val Renewals = listOf(1, 3, 6, 12)

/** La ficha de alguien: renovar es lo que más se hace, y va primero. Mientras no una su cuenta, su código. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberCard(member: Membership, role: GymRole?, isOwner: Boolean, isWorking: Boolean, viewModel: GymAdminViewModel, onEdit: () -> Unit, onDismiss: () -> Unit) = LionSheet(onDismiss, title = member.name, subtitle = listOfNotNull(member.plan, member.told()).joinToString(". ")) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Text(stringResource(R.string.gym_renew_for), color = LionTheme.colors.TextPrimary, style = LionType.title)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            // Quien renueva antes no pierde días; quien ya venció empieza hoy
            val from = maxOf(member.ends ?: LocalDate.now(), LocalDate.now())
            Renewals.forEach { months -> LionChip(pluralStringResource(R.plurals.gym_months, months, months), false, { if (!isWorking) viewModel.saveMember(member.copy(expiresOn = from.plusMonths(months.toLong()).toString(), paused = false)) {} }, icon = UiIcons.Plus) }
        }
        val code = member.joinCode
        if (member.userId == null && code != null) {
            val toasts = LocalToasts.current
            val joined = stringResource(R.string.gym_member_joined, member.name)
            LaunchedEffect(member.id) { viewModel.watchCode(member.id) { toasts.show(joined, LionTone.Success) } }
            Text(stringResource(R.string.gym_member_code), color = LionTheme.colors.TextPrimary, style = LionType.title)
            QrCard(GYM_LINK + code, spokenCode(code), stringResource(R.string.gym_member_qr), draw = viewModel::qrOf)
            Text(stringResource(R.string.gym_member_code_note), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
        }
        if (isOwner && member.userId != null && role != GymRole.Owner) {
            Text(stringResource(R.string.gym_role), color = LionTheme.colors.TextPrimary, style = LionType.title)
            LionTabs(
                listOf(stringResource(R.string.gym_role_none), GymRole.Desk.label, GymRole.Coach.label), when (role) { GymRole.Desk -> 1; GymRole.Coach -> 2; else -> 0 },
                { viewModel.setRole(member.id, listOf(null, GymRole.Desk, GymRole.Coach)[it]) }
            )
        }
        LionButton(stringResource(R.string.common_edit), onEdit, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Edit)
    }
}

@Composable
private fun MemberSheet(member: Membership, isWorking: Boolean, onSave: (Membership) -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    var draft by remember(member.id) { mutableStateOf(member) }
    var picking by remember { mutableStateOf(false) }
    LionSheet(onDismiss, title = stringResource(if (member.id.isEmpty()) R.string.gym_member_new else R.string.common_edit), subtitle = member.name.ifEmpty { null }) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            LionTextField(draft.name, { draft = draft.copy(name = it.take(80)) }, label = stringResource(R.string.gym_member_name), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            LionTextField(draft.plan.orEmpty(), { draft = draft.copy(plan = it.take(60)) }, label = stringResource(R.string.gym_member_plan), placeholder = stringResource(R.string.gym_member_plan_hint), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
            LionPickerField(stringResource(R.string.gym_member_until), draft.ends?.text("dMMMMy", appLocale), stringResource(R.string.gym_state_open), { picking = !picking }, icon = UiIcons.Calendar)
            if (picking) LionCalendar(draft.ends, { draft = draft.copy(expiresOn = it.toString()); picking = false }, LocalDate.now())
            LionSwitchRow(stringResource(R.string.gym_member_paused), draft.paused, { draft = draft.copy(paused = it) }, subtitle = stringResource(R.string.gym_member_paused_note))
            LionButton(stringResource(R.string.common_save), { onSave(draft) }, Modifier.fillMaxWidth(), enabled = draft.name.isNotBlank(), loading = isWorking)
            if (member.id.isNotEmpty()) LionButton(stringResource(R.string.gym_member_delete), onDelete, Modifier.fillMaxWidth(), LionButtonStyle.Danger, enabled = !isWorking)
        }
    }
}

// Lo que publica

@Composable
private fun PostsTab(mine: MyGym, goers: Map<String, Int>, isWorking: Boolean, viewModel: GymAdminViewModel) {
    var editing by remember { mutableStateOf<GymPost?>(null) }
    editing?.let { post -> PostEditor(post, isWorking, { viewModel.savePost(it) { editing = null } }, { viewModel.deletePost(post.id) { editing = null } }) { editing = null } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        item(key = "add") { LionButton(stringResource(R.string.gym_post_new), { editing = GymPost("", title = "") }, Modifier.fillMaxWidth(), icon = UiIcons.Plus) }
        if (mine.posts.isEmpty()) item(key = "empty") { LionEmpty(UiIcons.News, stringResource(R.string.gym_posts_none), stringResource(R.string.gym_posts_none_note)) }
        items(mine.posts, key = { it.id }) { post ->
            LionPill(onClick = { editing = post }) {
                val going = goers[post.id]?.takeIf { it > 0 && post.type == GymPostKind.Event }?.let { pluralStringResource(R.plurals.event_people, it, it) }
                PillHeader(post.title, post.whenText(appLocale)?.let { listOfNotNull(it, going).joinToString(" · ") } ?: listOfNotNull(stringResource(post.type.label), post.created?.localDate()?.text("dMMM", appLocale)).joinToString(". ")) {
                    IconCircle(when (post.type) { GymPostKind.Event -> UiIcons.Calendar; GymPostKind.News -> UiIcons.News; GymPostKind.Notice -> UiIcons.Bell }, color = LionTheme.colors.InfoText, size = LionSize.Thumb)
                }
            }
        }
    }
}

@get:StringRes
private val GymPostKind.label: Int get() = when (this) { GymPostKind.Event -> R.string.gym_kind_event; GymPostKind.News -> R.string.gym_kind_news; GymPostKind.Notice -> R.string.gym_kind_notice }

@get:StringRes
private val GymPostKind.note: Int get() = when (this) { GymPostKind.Event -> R.string.gym_kind_event_note; GymPostKind.News -> R.string.gym_kind_news_note; GymPostKind.Notice -> R.string.gym_kind_notice_note }

@Composable
private fun PostEditor(post: GymPost, isWorking: Boolean, onSave: (GymPost) -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val zone = ZoneId.systemDefault()
    var draft by remember(post.id) { mutableStateOf(post) }
    val start = draft.starts?.atZone(zone)
    var day by remember(post.id) { mutableStateOf(start?.toLocalDate() ?: LocalDate.now().plusDays(1)) }
    var time by remember(post.id) { mutableStateOf(start?.toLocalTime() ?: LocalTime.of(18, 0)) }
    var picking by remember { mutableStateOf(false) }
    val done = {
        // Al mover un evento con final, el final se mueve con él
        val starts = day.atTime(time).atZone(zone).toInstant()
        val ends = if (draft.starts != null && draft.ends != null) starts.plusSeconds(draft.ends!!.epochSecond - draft.starts!!.epochSecond) else null
        onSave(if (draft.type == GymPostKind.Event) draft.copy(startsAt = starts.atOffset(ZoneOffset.UTC).toString(), endsAt = ends?.atOffset(ZoneOffset.UTC)?.toString()) else draft.copy(startsAt = null, endsAt = null))
    }
    LionSheet(onDismiss, title = stringResource(if (post.id.isEmpty()) R.string.gym_post_new else R.string.common_edit)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            LionTabs(GymPostKind.entries.map { stringResource(it.label) }, draft.type.ordinal, { draft = draft.copy(kind = GymPostKind.entries[it].key) })
            Text(stringResource(draft.type.note), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary)
            LionTextField(draft.title, { draft = draft.copy(title = it.take(80)) }, label = stringResource(R.string.gym_post_title), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
            LionTextField(draft.body.orEmpty(), { draft = draft.copy(body = it.take(2000)) }, label = stringResource(R.string.gym_post_body), singleLine = false, minLines = 3, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
            if (draft.type == GymPostKind.Event) {
                LionPickerField(stringResource(R.string.gym_post_day), day.text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() }, "", { picking = !picking }, icon = UiIcons.Calendar)
                if (picking) LionCalendar(day, { day = it; picking = false }, LocalDate.now(), from = LocalDate.now())
                LionTimeWheel(time, { time = it })
            }
            LionSwitchRow(stringResource(R.string.gym_post_members), draft.membersOnly, { draft = draft.copy(membersOnly = it) }, subtitle = stringResource(R.string.gym_post_members_note))
            LionButton(stringResource(if (post.id.isEmpty()) R.string.gym_post_go else R.string.common_save), done, Modifier.fillMaxWidth(), enabled = draft.title.isNotBlank(), loading = isWorking)
            if (post.id.isNotEmpty()) LionButton(stringResource(R.string.common_delete), onDelete, Modifier.fillMaxWidth(), LionButtonStyle.Danger, enabled = !isWorking)
        }
    }
}

// Lo que los socios quieren enseñar

@Composable
private fun TrainingTab(training: List<SharedTraining>?, names: Map<String, String>) = LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    if (training == null) return@LazyColumn
    if (training.isEmpty()) item(key = "empty") { LionEmpty(UiIcons.Eye, stringResource(R.string.gym_training_none), stringResource(R.string.gym_training_none_note)) }
    items(training, key = { it.userId }) { TrainingCard(it, names) }
}

@Composable
private fun TrainingCard(one: SharedTraining, names: Map<String, String>) = LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    val summary = one.summary
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(one.name, color = LionTheme.colors.TextPrimary, style = LionType.title)
            val last = summary.lastDay?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            if (last != null) Text(stringResource(R.string.gym_training_last, last.text("EEEEdMMM", appLocale)), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
        }
        summary.days?.let { days ->
            val week = days.lastOrNull() ?: 0
            val told = pluralStringResource(R.plurals.gym_training_week, week, week)
            Column(horizontalAlignment = Alignment.End) {
                LionMiniBars(days.map { it.toDouble() }, told, Modifier.padding(bottom = LionSpace.x4).width(LionSize.Tile * 2).aspectRatio(2.4f), LionTheme.colors.Chart)
                Text(told, color = LionTheme.colors.TextSecondary, style = LionType.caption)
            }
        }
    }
    summary.volume?.lastOrNull()?.let { Text(stringResource(R.string.gym_training_volume, it.toDouble().weightWords()), color = LionTheme.colors.TextPrimary, style = LionType.body) }
    summary.records?.take(3)?.forEach { record ->
        Row {
            Text(record.exerciseId?.let(names::get) ?: record.exercise, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body)
            Text(Mark(record.kilos, record.reps).text(), color = LionTheme.colors.GoldText, style = LionType.number.copy(fontWeight = FontWeight.Bold))
        }
    }
}

// La ficha

@Composable
private fun PageTab(gym: Gym, isWorking: Boolean, viewModel: GymAdminViewModel) {
    var draft by remember(gym) { mutableStateOf(gym) }
    val words = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
    Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(listPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        if (!gym.verified) LionAlert(stringResource(R.string.gym_unverified), text = stringResource(R.string.gym_unverified_note), tone = LionTone.Neutral)
        LionTextField(draft.name, { draft = draft.copy(name = it.take(60)) }, label = stringResource(R.string.gym_name), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
        LionTextField(draft.city.orEmpty(), { draft = draft.copy(city = it.take(60)) }, label = stringResource(R.string.gym_city), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
        LionTextField(draft.about.orEmpty(), { draft = draft.copy(about = it.take(1000)) }, label = stringResource(R.string.gym_page_about), singleLine = false, minLines = 3, keyboardOptions = words)
        LionTextField(draft.address.orEmpty(), { draft = draft.copy(address = it.take(160)) }, label = stringResource(R.string.gym_page_address), keyboardOptions = words)
        LionTextField(draft.hours.orEmpty(), { draft = draft.copy(hours = it.take(400)) }, label = stringResource(R.string.gym_page_hours), placeholder = stringResource(R.string.gym_page_hours_hint), singleLine = false, minLines = 2, keyboardOptions = words)
        LionTextField(draft.phone.orEmpty(), { draft = draft.copy(phone = it.take(30)) }, label = stringResource(R.string.gym_page_phone), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        LionTextField(draft.website.orEmpty(), { draft = draft.copy(website = it.trim().take(190)) }, label = stringResource(R.string.gym_page_website), placeholder = "ejemplo.com", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
        Text(stringResource(R.string.gym_page_color), Modifier.padding(start = LionSpace.x4), LionTheme.colors.TextPrimary, style = LionType.title)
        GymColors(draft.color) { draft = draft.copy(color = it) }
        LionButton(stringResource(R.string.common_save), { viewModel.saveGym(draft) {} }, Modifier.fillMaxWidth().padding(vertical = LionSpace.x10), enabled = draft != gym && draft.name.trim().length >= 2, loading = isWorking)
    }
}

/** Los colores de las rutinas valen también aquí: sobre todos se lee el blanco. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GymColors(chosen: String?, onChoose: (String) -> Unit) {
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        colorChoices().forEach { (hex, color, name) ->
            val isChosen = hex.equals(chosen, ignoreCase = true)
            val label = stringResource(name)
            Box(
                Modifier.size(LionSize.Large).pressable({ onChoose(hex) }, role = Role.RadioButton).semantics { contentDescription = label; selected = isChosen }.background(color, CircleShape), Alignment.Center
            ) { if (isChosen) Icon(UiIcons.Check, null, Modifier.size(LionIcon.Large), LionTheme.colors.OnDark) }
        }
    }
}

/** Cada color con el que se ve a alguien o a un gimnasio: cómo se guarda, cómo se pinta y su nombre. Lo ven los demás: es el de verdad, aunque aquí el acento vaya en todo. */
@Composable
internal fun colorChoices(): List<Triple<String, Color, Int>> = with(LionTheme.colors) {
    listOf(
        RoutinePush to R.string.share_blue, RoutinePull to R.string.share_purple, RoutineLegs to R.string.share_orange, RoutineCore to R.string.share_green, RoutineFull to R.string.share_pink, RoutineRed to R.string.color_red,
        RoutineOchre to R.string.color_ochre, RoutineOlive to R.string.color_olive, RoutineCyan to R.string.color_cyan, RoutineIndigo to R.string.color_indigo, RoutineGraphite to R.string.color_graphite
    ).map { (shown, name) -> (tones?.behind(shown) ?: shown).let { Triple(it.toHex(), it, name) } }
}
