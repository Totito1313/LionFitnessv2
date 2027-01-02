package com.schwarckstudio.lionfitness.ui.screens.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.FRIEND_LINK
import com.schwarckstudio.lionfitness.domain.logic.spokenCode
import com.schwarckstudio.lionfitness.domain.model.CommunityMe
import com.schwarckstudio.lionfitness.domain.model.FeedItem
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.Person
import com.schwarckstudio.lionfitness.domain.model.PostComment
import com.schwarckstudio.lionfitness.domain.model.PostedBadge
import com.schwarckstudio.lionfitness.domain.model.ReportReason
import com.schwarckstudio.lionfitness.ui.components.kit.LegalNote
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.QrCard
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberCodeScanner
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlinx.coroutines.launch

/** Cómo le ven a uno: un nombre y un color. Es también la puerta: aquí se dice qué se ve y qué no antes de entrar. */
@Composable
internal fun EnterSheet(state: CommunityUiState, viewModel: CommunityViewModel, onDismiss: () -> Unit, onEntered: () -> Unit = onDismiss) {
    val me = state.me
    var name by rememberSaveable { mutableStateOf(me?.name ?: state.ownName) }
    val choices = colorChoices()
    // Con uno ya puesto: si no, toda la gente que no elige sale del mismo color
    var color by rememberSaveable { mutableStateOf(me?.color ?: choices[(name.hashCode() and Int.MAX_VALUE) % choices.size].first) }
    LionSheet(onDismiss, title = stringResource(if (me == null) R.string.feed_enter else R.string.feed_look), subtitle = stringResource(R.string.feed_look_note)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                Avatar(Person("", name.ifBlank { "?" }, color), LionSize.Thumb)
                LionTextField(name, { name = it.take(LongestName) }, Modifier.weight(1f), label = stringResource(R.string.gym_name), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            }
            GymColors(color) { color = it }
            if (me == null) {
                Text(stringResource(R.string.feed_rules), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
                LegalNote(R.string.legal_accept_community, style = LionType.secondary)
            }
            LionButton(stringResource(if (me == null) R.string.feed_enter_go else R.string.common_save), { viewModel.enter(name, color, onEntered) }, Modifier.fillMaxWidth(), enabled = name.trim().length >= 2, loading = state.isWorking)
        }
    }
}

private const val LongestName = 40

/** Contar algo: un texto, y si se quiere el último entreno, un récord o una rutina. [first]: lo que ya viene puesto, al llegar desde un entreno o una rutina. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WriteSheet(gyms: List<MyGym>, viewModel: CommunityViewModel, first: Attachment? = null, onPosted: () -> Unit = {}, onDismiss: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toTell by viewModel.toTell.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    var attached by remember { mutableStateOf(first) }
    var picking by remember { mutableStateOf(false) }
    var to by rememberSaveable { mutableIntStateOf(if (state.me?.friends.isNullOrEmpty() && gyms.isNotEmpty()) 1 else 0) }
    val scope = rememberCoroutineScope()
    val toasts = LocalToasts.current
    val done = stringResource(R.string.feed_posted)
    LionSheet(onDismiss, title = stringResource(R.string.feed_write)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            LionTextField(
                text, { text = it.take(LongestPost) }, placeholder = stringResource(R.string.feed_write_hint), singleLine = false, minLines = 3, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            when (val one = attached) {
                is Attachment.Workout -> WorkoutPoster(one.post)
                is Attachment.Record -> RecordPoster(one.post)
                is Attachment.Routine -> RoutinePoster(one.post, onKeep = null)
                is Attachment.Badge -> BadgePoster(one.post)
                null -> FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    if (picking) toTell.routines.forEach { (id, name) -> LionChip(name, false, { scope.launch { attached = viewModel.routineToTell(id); picking = false } }) }
                    else {
                        toTell.workout?.let { LionChip(stringResource(R.string.feed_add_workout), false, { attached = Attachment.Workout(it) }, icon = UiIcons.Barbell) }
                        toTell.records.forEach { record -> LionChip(record.exercise, false, { attached = Attachment.Record(record) }, icon = UiIcons.Trophy) }
                        if (toTell.routines.isNotEmpty()) LionChip(stringResource(R.string.feed_add_routine), false, { picking = true }, icon = UiIcons.Plus)
                    }
                }
            }
            if (attached != null) LionButton(stringResource(R.string.feed_detach), { attached = null }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
            // A quién. Con un solo sitio posible se dice, y no se pregunta
            if (gyms.isNotEmpty()) LionTabs(listOf(stringResource(R.string.friends_title)) + gyms.take(MostTabs).map { it.gym.name }, to, { to = it })
            Text(
                if (to == 0) stringResource(R.string.feed_to_friends, state.me?.friends?.size ?: 0) else stringResource(R.string.feed_to_gym, gyms.getOrNull(to - 1)?.gym?.name.orEmpty()),
                Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary
            )
            LionButton(
                stringResource(R.string.gym_post_go), { viewModel.publish(text, attached, gyms.getOrNull(to - 1)?.gym?.id) { toasts.show(done, LionTone.Success); onPosted(); onDismiss() } }, Modifier.fillMaxWidth(), enabled = text.isNotBlank() || attached != null,
                loading = state.isWorking
            )
        }
    }
}

private const val LongestPost = 600
private const val MostTabs = 2

/** Contar un entreno o una rutina desde su pantalla. Sin haber entrado en Comunidad, primero se entra. */
@Composable
fun TellSheet(workoutId: String? = null, routineId: String? = null, badge: Badge? = null, viewModel: CommunityViewModel = hiltViewModel(), gyms: GymViewModel = hiltViewModel(), onDismiss: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gym by gyms.state.collectAsStateWithLifecycle()
    var attached by remember { mutableStateOf<Attachment?>(null) }
    LaunchedEffect(workoutId, routineId, badge) { attached = workoutId?.let { viewModel.workoutToTell(it) } ?: routineId?.let { viewModel.routineToTell(it) } ?: badge?.let { Attachment.Badge(PostedBadge(it.kind.name, it.level, it.value)) } }
    LaunchedEffect(state.hasAccount) { viewModel.refresh() }
    ProblemToast(state.problem, viewModel::problemShown)
    val first = attached
    when {
        state.isLoading || gym.isLoading || first == null -> Unit
        !state.hasAccount -> LionSheet(onDismiss, title = stringResource(R.string.feed_enter_title), subtitle = stringResource(R.string.gym_needs_account)) { LionButton(stringResource(R.string.kit_done), onDismiss, Modifier.fillMaxWidth()) }
        state.me == null -> EnterSheet(state, viewModel, onDismiss, onEntered = {})
        else -> WriteSheet(gym.gyms, viewModel, first, onDismiss = onDismiss)
    }
}

/** Lo que se ha contestado, y donde contestar. */
@Composable
internal fun CommentsSheet(item: FeedItem, state: CommunityUiState, viewModel: CommunityViewModel, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    var reporting by remember { mutableStateOf<PostComment?>(null) }
    // Borrar pide dos toques: el primero pregunta
    var dropping by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(item.id) { viewModel.openComments(item.id) }
    reporting?.let { ReportSheet(state.isWorking, { reason -> viewModel.report(item.id, it.id, reason) { reporting = null; viewModel.openComments(item.id) } }) { reporting = null } }
    LionSheet(onDismiss, title = stringResource(R.string.feed_comments), subtitle = item.author?.name, scrolls = false) {
        val comments = state.comments
        val list = rememberLazyListState()
        LazyColumn(Modifier.weight(1f, fill = false).fadingEdges(list), list, verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            if (comments != null && comments.isEmpty()) item { Text(stringResource(R.string.feed_no_comments), color = LionTheme.colors.TextSecondary, style = LionType.body) }
            items(comments.orEmpty(), key = { it.id }) { comment ->
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    Avatar(comment.author, LionSize.Medium)
                    Column(Modifier.weight(1f)) {
                        Text(listOfNotNull(comment.author.name, comment.time?.let { ago(it) }).joinToString(" · "), color = LionTheme.colors.TextSecondary, style = LionType.caption)
                        Text(comment.body, color = LionTheme.colors.TextPrimary, style = LionType.body)
                    }
                    val isMineToDrop = comment.removable
                    Text(
                        stringResource(if (!isMineToDrop) R.string.feed_report else if (dropping == comment.id) R.string.feed_delete_sure else R.string.common_delete),
                        Modifier.pressable({ if (!isMineToDrop) reporting = comment else if (dropping == comment.id) viewModel.deleteComment(item.id, comment.id) else dropping = comment.id }).padding(LionSpace.x6),
                        if (dropping == comment.id) LionTheme.colors.NegativeText else LionTheme.colors.TextTertiary, style = LionType.caption.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
        if (state.me != null) Row(Modifier.padding(top = LionSpace.x14), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            LionTextField(text, { text = it.take(LongestComment) }, Modifier.weight(1f), placeholder = stringResource(R.string.feed_comment_hint), singleLine = false, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
            LionIconButton(UiIcons.ArrowUp, stringResource(R.string.trainer_send), { viewModel.comment(item.id, text) { text = "" } }, background = LionTheme.colors.Cta, tint = LionTheme.colors.OnCta, enabled = text.isNotBlank() && !state.isWorking)
        }
    }
}

private const val LongestComment = 400

/** Quitar lo propio; de lo de otro, denunciarlo o dejar de ver a quien lo escribió. */
@Composable
internal fun PostMenuSheet(item: FeedItem, isWorking: Boolean, viewModel: CommunityViewModel, onDismiss: () -> Unit) {
    var reporting by remember { mutableStateOf(false) }
    if (reporting) return ReportSheet(isWorking, { viewModel.report(item.id, null, it, onDismiss) }, onDismiss = onDismiss)
    val author = item.author ?: return
    LionSheet(onDismiss, title = author.name) {
        if (item.removable) LionRow(stringResource(R.string.common_delete), icon = UiIcons.Trash, subtitle = stringResource(R.string.feed_delete_note), color = LionTheme.colors.NegativeText, onClick = { viewModel.delete(item.id, onDismiss) })
        if (!item.mine) {
            if (item.removable) RowDivider()
            LionRow(stringResource(R.string.feed_report), icon = UiIcons.Warning, subtitle = stringResource(R.string.feed_report_note), onClick = { reporting = true })
            RowDivider()
            LionRow(stringResource(R.string.feed_block, author.name), icon = UiIcons.EyeOff, subtitle = stringResource(R.string.feed_block_note), onClick = { viewModel.removeFriend(author.id, true, onDismiss) })
        }
    }
}

@Composable
internal fun ReportSheet(isWorking: Boolean, onReport: (ReportReason) -> Unit, note: String? = null, onDismiss: () -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.feed_report), subtitle = note ?: stringResource(R.string.feed_report_why)) {
    ReportReason.entries.forEachIndexed { index, reason ->
        if (index > 0) RowDivider()
        LionRow(
            stringResource(
                when (reason) {
                    ReportReason.Spam -> R.string.report_spam
                    ReportReason.Abuse -> R.string.report_abuse
                    ReportReason.Nudity -> R.string.report_nudity
                    ReportReason.Danger -> R.string.report_danger
                    ReportReason.Other -> R.string.report_other
                }
            ), onClick = { if (!isWorking) onReport(reason) }
        )
    }
}

/** Mi código para que me añadan, el de otra persona, y quién está ya. */
@Composable
internal fun FriendsSheet(me: CommunityMe, isWorking: Boolean, viewModel: CommunityViewModel, onDismiss: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    var leaving by remember { mutableStateOf<Person?>(null) }
    val toasts = LocalToasts.current
    val notOurs = stringResource(R.string.feed_problem_code)
    val added = stringResource(R.string.friends_added, "%s")
    val add = { text: String -> viewModel.addFriend(text) { name -> code = ""; toasts.show(added.replace("%s", name), LionTone.Success) } }
    val scan = rememberCodeScanner { read -> if (read.startsWith(FRIEND_LINK)) add(read.removePrefix(FRIEND_LINK)) else toasts.show(notOurs, LionTone.Warning) }
    // Quien enseña su código se entera de que alguien lo leyó
    LaunchedEffect(Unit) { viewModel.watchFriends { name -> toasts.show(added.replace("%s", name), LionTone.Success) } }
    leaving?.let { person ->
        LionSheet({ leaving = null }, title = person.name) {
            LionRow(stringResource(R.string.friends_remove), icon = UiIcons.Close, subtitle = stringResource(R.string.friends_remove_note), onClick = { viewModel.removeFriend(person.id, false) { leaving = null } })
            RowDivider()
            LionRow(stringResource(R.string.feed_block, person.name), icon = UiIcons.EyeOff, subtitle = stringResource(R.string.feed_block_note), onClick = { viewModel.removeFriend(person.id, true) { leaving = null } })
        }
    }
    LionSheet(onDismiss, title = stringResource(R.string.friends_title), subtitle = stringResource(R.string.friends_note)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            QrCard(FRIEND_LINK + me.code, spokenCode(me.code), stringResource(R.string.friends_qr), draw = viewModel::qrOf)
            LionButton(stringResource(R.string.friends_scan), scan, Modifier.fillMaxWidth(), icon = UiIcons.Scan, enabled = !isWorking)
            LionTextField(
                code, { code = it.uppercase().take(LongestCode) }, label = stringResource(R.string.pack_code), placeholder = "ABCDE-FGHJK",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false)
            )
            if (code.count { it.isLetterOrDigit() } == CodeLetters) LionButton(stringResource(R.string.friends_add), { add(code) }, Modifier.fillMaxWidth(), loading = isWorking)
            me.friends.forEach { person -> LionPill(onClick = { leaving = person }) { PillHeader(person.name, null) { Avatar(person) } } }
        }
    }
}

private const val CodeLetters = 10
private const val LongestCode = 14

/** El enlace de alguien que se tocó fuera de la app: no se añade a nadie sin preguntar. */
@Composable
fun FriendInvite(code: String, viewModel: CommunityViewModel = hiltViewModel(), onDismiss: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    val added = stringResource(R.string.friends_added, "%s")
    LaunchedEffect(state.hasAccount) { viewModel.refresh() }
    ProblemToast(state.problem, viewModel::problemShown)
    if (state.isLoading) return
    if (state.hasAccount && state.me == null) return EnterSheet(state, viewModel, onDismiss, onEntered = {})
    LionSheet(onDismiss, title = stringResource(R.string.friends_invite), subtitle = stringResource(if (state.hasAccount) R.string.friends_invite_note else R.string.gym_needs_account)) {
        if (state.hasAccount) LionButton(stringResource(R.string.friends_add), { viewModel.addFriend(code) { name -> toasts.show(added.replace("%s", name), LionTone.Success); onDismiss() } }, Modifier.fillMaxWidth(), loading = state.isWorking)
        else LionButton(stringResource(R.string.kit_done), onDismiss, Modifier.fillMaxWidth())
    }
}
