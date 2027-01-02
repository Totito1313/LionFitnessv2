package com.schwarckstudio.lionfitness.ui.screens.community

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.FeedFilter
import com.schwarckstudio.lionfitness.domain.logic.GYM_LINK
import com.schwarckstudio.lionfitness.domain.logic.from
import com.schwarckstudio.lionfitness.domain.model.Membership
import com.schwarckstudio.lionfitness.domain.model.MembershipState
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.Person
import com.schwarckstudio.lionfitness.ui.components.kit.EmptyPoster
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LegalNote
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionRefresh
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.PosterArt
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.frostControl
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberCodeScanner
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.SettingsSection
import com.schwarckstudio.lionfitness.ui.screens.pack.PackSheet
import com.schwarckstudio.lionfitness.ui.screens.training.components.PosterPill
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate
import kotlinx.coroutines.launch

/** Lo que cuenta la gente de uno: amigos y gimnasio. Arriba, lo que se hace con otros, en widgets. */
@Composable
fun CommunityScreen(viewModel: CommunityViewModel = hiltViewModel(), gyms: GymViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gym by gyms.state.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    // La publicación con la que se está haciendo algo, por su id
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    // Lo que se iba a hacer antes de tener que entrar: se sigue por ahí
    var after by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(state.hasAccount) {
        gyms.refreshIfOld()
        viewModel.refresh()?.join()
        if (state.hasAccount && sheet == null) after?.let { next ->
            val isReady = next == JOIN_GYM || viewModel.isIn()
            sheet = if (isReady) next.takeIf { it != ENTER } else ENTER
            if (isReady) after = null
        }
    }
    // Al volver a la app, lo que haya pasado mientras tanto
    LifecycleResumeEffect(Unit) {
        viewModel.refreshIfOld()
        onPauseOrDispose {}
    }
    ProblemToast(state.problem, viewModel::problemShown)
    ProblemToast(gym.problem, gyms::problemShown)
    ConfigureTopBar(
        stringResource(R.string.nav_community), onBackClick = { navigator.back() },
        actions = if (state.me != null) listOf(TopBarAction(stringResource(R.string.feed_write), UiIcons.Plus) { sheet = WRITE }) else emptyList(),
        menuItems = listOf(TopBarMenuItem(stringResource(R.string.feed_settings), { navigator.navigate(Screen.SettingsPage(SettingsSection.Community)) }, UiIcons.Settings))
    )
    if (state.isLoading || gym.isLoading) return
    val close = { sheet = null; open = null; after = null }
    var filter by rememberSaveable { mutableStateOf(FeedFilter.All) }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val item = state.community.feed.find { it.id == open }
    when (sheet) {
        JOIN_GYM -> JoinSheet(gym.isWorking, { code -> gyms.join(code) { close(); viewModel.refresh(); navigator.navigate(Screen.Gym(it)) } }, close)
        PACK -> PackSheet(close)
        ENTER -> EnterSheet(state, viewModel, close, onEntered = { sheet = after?.takeIf { it != ENTER }; open = null; after = null })
        FRIENDS -> state.me?.let { FriendsSheet(it, state.isWorking, viewModel, close) }
        WRITE -> WriteSheet(gym.gyms, viewModel, onPosted = { scope.launch { list.animateScrollToItem(0) } }, onDismiss = close)
        COMMENTS -> if (item != null) CommentsSheet(item, state, viewModel, close)
        CHALLENGE -> NewChallengeSheet(gym.gyms, state.isWorking, viewModel, close)
        CHALLENGE_OPEN -> state.community.challenges.find { it.id == open }?.let { GroupChallengeSheet(it, state.isWorking, viewModel, close) }
        MENU -> if (item != null) PostMenuSheet(item, state.isWorking, viewModel, close)
    }
    val saved = stringResource(R.string.feed_kept)
    val toasts = LocalToasts.current
    val actions = FeedActions(
        onRoar = { if (state.me == null) sheet = ENTER else viewModel.roar(it.id, !it.roared) }, onComments = { open = it.id; sheet = COMMENTS }, onMenu = { open = it.id; sheet = MENU },
        onKeep = { post -> viewModel.keepRoutine(post) { toasts.show(saved, LionTone.Success); navigator.navigate(Screen.RoutineDetail(it)) } }, onGym = { navigator.navigate(Screen.Gym(it)) }, onGo = { viewModel.go(it.id, !it.goes) },
        nameOf = { id, told -> state.names[id] ?: told }
    )
    val withAccount = { next: String ->
        val isReady = state.hasAccount && (state.me != null || next == JOIN_GYM)
        if (isReady) sheet = next else after = next
        if (!state.hasAccount) navigator.navigate(Screen.Login) else if (!isReady) sheet = ENTER
    }
    val hasGym = state.community.feed.any { it.gym != null }
    val hasFriends = !state.me?.friends.isNullOrEmpty()
    val shown = remember(state.community.feed, filter) { state.community.feed.from(filter) }
    LionRefresh(state.isPulled, { viewModel.refresh(isPulled = true) }) { LazyColumn(Modifier.fillMaxSize(), list, contentPadding = barsPadding(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        item(key = "tiles") {
            CommunityTiles(gym.gyms, state.me?.friends?.size, onGym = { navigator.navigate(Screen.Gym(it)) }, onJoinGym = { withAccount(JOIN_GYM) }, onPack = { sheet = PACK }, onFriends = { withAccount(FRIENDS) }, onChallenge = { withAccount(CHALLENGE) }) { navigator.replaceAll(Screen.Routines) }
        }
        val me = state.me
        if (me != null) item(key = "write") { WritePill(me.person) { sheet = WRITE } }
        else item(key = "enter") {
            EmptyPoster(stringResource(R.string.feed_enter_title), stringResource(R.string.feed_enter_note), LionTheme.colors.RoutineCyan, button = {
                PosterPill({ if (state.hasAccount) sheet = ENTER else { after = ENTER; navigator.navigate(Screen.Login) } }, filled = true) { ink ->
                    Text(stringResource(if (state.hasAccount) R.string.feed_enter else R.string.gym_sign_in), color = ink, style = LionType.body.copy(fontWeight = FontWeight.Bold))
                }
            }) { PosterArt(UiIcons.Community) }
        }
        if (state.community.week.size > 1) item(key = "week") { WeekCard(state.community.week) }
        items(state.community.challenges, key = { "challenge-" + it.id }) { one -> GroupChallengeCard(one, state.isWorking, { viewModel.joinChallenge(one.id, true) }, Modifier.animateItem()) { open = one.id; sheet = CHALLENGE_OPEN } }
        // Con gente de los dos lados, se puede mirar solo uno
        if (hasGym && hasFriends) item(key = "filter") {
            LionTabs(listOf(R.string.feed_all, R.string.friends_title, R.string.feed_gym).map { stringResource(it) }, filter.ordinal, { filter = FeedFilter.entries[it] })
        }
        items(shown, key = { it.id }) { FeedCard(it, actions, Modifier.animateItem()) }
        if (shown.isEmpty() && state.community.feed.isNotEmpty()) item(key = "none") { LionEmpty(UiIcons.Community, stringResource(R.string.feed_none_title), stringResource(R.string.feed_none_note)) }
        if (me != null && state.community.feed.isEmpty() && !state.isRefreshing) item(key = "empty") {
            LionEmpty(UiIcons.Community, stringResource(R.string.feed_empty_title), stringResource(R.string.feed_empty_note)) { LionButton(stringResource(R.string.friends_add), { sheet = FRIENDS }, icon = UiIcons.Plus) }
        }
        if (state.community.hasMore) item(key = "more") { LionButton(stringResource(R.string.feed_more), viewModel::more, Modifier.fillMaxWidth(), LionButtonStyle.Ghost, loading = state.isRefreshing) }
    } }
}

private const val JOIN_GYM = "gym"
private const val PACK = "pack"
private const val ENTER = "enter"
private const val FRIENDS = "friends"
private const val WRITE = "write"
private const val COMMENTS = "comments"
private const val MENU = "menu"
private const val CHALLENGE = "challenge"
private const val CHALLENGE_OPEN = "challenge-open"

/** Lo que se hace con otros, en widgets de una celda que se deslizan. El del gimnasio lleva su color y lo que queda de membresía. */
@Composable
private fun CommunityTiles(gyms: List<MyGym>, friends: Int?, onGym: (id: String) -> Unit, onJoinGym: () -> Unit, onPack: () -> Unit, onFriends: () -> Unit, onChallenge: () -> Unit, onRoutines: () -> Unit) {
    val list = rememberLazyListState()
    val side = LionTheme.tokens.topBar.side.dp
    LazyRow(Modifier.bleed(side).fadingEdges(list, vertical = false), list, PaddingValues(horizontal = side), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        items(gyms, key = { it.gym.id }) { mine ->
            val left = mine.membership?.daysLeft(LocalDate.now())?.takeIf { it >= 0 && !mine.membership.paused }
            CommunityTile(UiIcons.Gym, mine.gym.name, left?.let { pluralStringResource(R.plurals.feed_days_left, it, it) } ?: mine.membership?.told() ?: mine.staff?.label.orEmpty(), mine.color()) { onGym(mine.gym.id) }
        }
        if (gyms.isEmpty()) item(key = "join") { CommunityTile(UiIcons.Gym, stringResource(R.string.gym_mine), stringResource(R.string.feed_tile_join), null, onJoinGym) }
        item(key = "pack") { CommunityTile(UiIcons.Users, stringResource(R.string.feed_tile_pack), stringResource(R.string.feed_tile_pack_note), null, onPack) }
        item(key = "challenge") { CommunityTile(UiIcons.Trophy, stringResource(R.string.challenge_tile), stringResource(R.string.challenge_tile_note), null, onChallenge) }
        item(key = "friends") {
            CommunityTile(UiIcons.User, stringResource(R.string.friends_title), if (friends == null || friends == 0) stringResource(R.string.friends_add) else pluralStringResource(R.plurals.friends_count, friends, friends), null, onFriends)
        }
        item(key = "routine") { CommunityTile(UiIcons.Share, stringResource(R.string.community_share), stringResource(R.string.feed_tile_share_note), null, onRoutines) }
    }
}

@Composable
private fun CommunityTile(icon: ImageVector, title: String, note: String, color: Color?, onClick: () -> Unit) {
    val colors = LionTheme.colors
    val ink = if (color != null) colors.OnDark else colors.TextPrimary
    val shape = LionShapes.Card
    // Crece con la letra del teléfono: con la grande, la nota no cabía
    val side = TileWidth * LocalDensity.current.fontScale.coerceIn(1f, 1.35f)
    Column(
        Modifier.width(side).height(side * 0.86f).pressable(onClick).then(if (color != null) Modifier.poster(color, shape) else Modifier.frostControl(shape, colors.CardBackground)).padding(LionSpace.x14)
            .semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, null, Modifier.size(LionIcon.Large), if (color != null) ink else colors.AccentText)
        Column {
            // Hay sitio para tres renglones entre los dos
            var used by remember(title) { mutableIntStateOf(1) }
            Text(title, color = ink, style = LionType.body.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis, onTextLayout = { used = it.lineCount })
            Text(note, color = if (color != null) ink else colors.TextSecondary, style = LionType.caption, maxLines = 3 - used, overflow = TextOverflow.Ellipsis)
        }
    }
}

private val TileWidth = 138.dp

/** La invitación a contar algo, con la cara de uno. */
@Composable
private fun WritePill(me: Person, onClick: () -> Unit) = LionPill(onClick = onClick) {
    Avatar(me)
    Text(stringResource(R.string.feed_write_hint), Modifier.weight(1f).padding(horizontal = LionSpace.x12), LionTheme.colors.TextSecondary, style = LionType.body)
    Icon(UiIcons.Edit, null, Modifier.size(LionIcon.Row), LionTheme.colors.TextTertiary)
}

/** El color que eligió el gimnasio o, sin él, uno de la app. */
@Composable
internal fun MyGym.color(): Color = gym.color?.let(::parseHexColor) ?: LionTheme.colors.RoutinePush

/** «Hasta el 3 de enero», «Se acaba en 4 días», «Venció el 3 de enero». */
@Composable
internal fun Membership.told(today: LocalDate = LocalDate.now(), counts: Boolean = true): String {
    val ends = ends ?: return stringResource(if (paused) R.string.gym_state_paused else R.string.gym_state_open)
    val day = ends.text(if (ends.year == today.year) "dMMMM" else "dMMMMy", appLocale)
    return when (state(today)) {
        MembershipState.Paused -> stringResource(R.string.gym_state_paused)
        MembershipState.Ended -> stringResource(R.string.gym_state_ended, day)
        MembershipState.EndsSoon -> if (!counts) stringResource(R.string.gym_state_until, day) else if (ends == today) stringResource(R.string.gym_ends_today) else pluralStringResource(R.plurals.gym_ends_in, daysLeft(today) ?: 0, daysLeft(today) ?: 0)
        MembershipState.Active -> stringResource(R.string.gym_state_until, day)
    }
}

@Composable
internal fun ProblemToast(problem: Int?, onShown: () -> Unit) {
    val toasts = LocalToasts.current
    val text = problem?.let { stringResource(it) }
    LaunchedEffect(text) {
        if (text != null) {
            toasts.show(text, LionTone.Warning)
            onShown()
        }
    }
}

/** El código que da el gimnasio: se lee con la cámara o se escribe. */
@Composable
private fun JoinSheet(isWorking: Boolean, onJoin: (String) -> Unit, onDismiss: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    val toasts = LocalToasts.current
    val notOurs = stringResource(R.string.gym_problem_code)
    val scan = rememberCodeScanner { read -> if (read.startsWith(GYM_LINK)) onJoin(read.removePrefix(GYM_LINK)) else toasts.show(notOurs, LionTone.Warning) }
    LionSheet(onDismiss, title = stringResource(R.string.gym_join), subtitle = stringResource(R.string.gym_join_how)) {
        LionButton(stringResource(R.string.gym_scan), scan, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Scan, enabled = !isWorking)
        LionTextField(
            code, { code = it.uppercase().take(LongestCode) }, Modifier.padding(top = LionSpace.x14), label = stringResource(R.string.gym_code), placeholder = "ABCDE-FGHJK",
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false)
        )
        LionButton(stringResource(R.string.gym_enter), { onJoin(code) }, Modifier.fillMaxWidth().padding(top = LionSpace.x14), enabled = code.count { it.isLetterOrDigit() } == CodeLetters, loading = isWorking)
    }
}

private const val CodeLetters = 10
private const val LongestCode = 14

@Composable
internal fun NewGymSheet(isWorking: Boolean, onCreate: (name: String, city: String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    LionSheet(onDismiss, title = stringResource(R.string.gym_open), subtitle = stringResource(R.string.gym_open_how)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            LionTextField(name, { name = it.take(60) }, label = stringResource(R.string.gym_name), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            LionTextField(city, { city = it.take(60) }, label = stringResource(R.string.gym_city), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            Text(stringResource(R.string.gym_open_check), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary)
            LegalNote(R.string.legal_accept_gym, Modifier.padding(horizontal = LionSpace.x4), LionType.secondary)
            LionButton(stringResource(R.string.gym_open_go), { onCreate(name, city) }, Modifier.fillMaxWidth(), enabled = name.trim().length >= 2, loading = isWorking)
        }
    }
}

/** El código de un enlace que se tocó: no se entra en un gimnasio sin preguntar. */
@Composable
fun GymInvite(code: String, onDismiss: () -> Unit, viewModel: GymViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    ProblemToast(state.problem, viewModel::problemShown)
    if (!state.isLoading) LionConfirmSheet(
        stringResource(R.string.gym_join), stringResource(if (state.hasAccount) R.string.gym_invite else R.string.gym_needs_account), stringResource(if (state.hasAccount) R.string.gym_enter else R.string.gym_sign_in),
        onConfirm = { if (state.hasAccount) viewModel.join(code) { onDismiss(); navigator.navigate(Screen.Gym(it)) } else { onDismiss(); navigator.navigate(Screen.Login) } }, onDismissRequest = onDismiss, icon = UiIcons.Gym
    )
}
