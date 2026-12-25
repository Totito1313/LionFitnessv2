package com.schwarckstudio.lionfitness.ui.screens.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.GYM_LINK
import com.schwarckstudio.lionfitness.domain.model.Membership
import com.schwarckstudio.lionfitness.domain.model.MembershipState
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.rememberCodeScanner
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.pack.PackSheet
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

/** Lo que se hace con otros: el gimnasio de cada quien y pasarse las rutinas. */
@Composable
fun CommunityScreen(viewModel: GymViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var joining by rememberSaveable { mutableStateOf(false) }
    var opening by rememberSaveable { mutableStateOf(false) }
    var training by rememberSaveable { mutableStateOf(false) }
    // Al volver aquí tras entrar con la cuenta, o un rato después
    LaunchedEffect(state.hasAccount) { viewModel.refresh() }
    ProblemToast(state.problem, viewModel::problemShown)
    ConfigureTopBar(stringResource(R.string.nav_community), onBackClick = { navigator.back() })
    val withAccount = { action: () -> Unit -> { if (state.hasAccount) action() else navigator.navigate(Screen.Login) } }
    if (joining) JoinSheet(state.isWorking, { code -> viewModel.join(code) { joining = false; navigator.navigate(Screen.Gym(it)) } }) { joining = false }
    if (opening) NewGymSheet(state.isWorking, { name, city -> viewModel.create(name, city) { opening = false; navigator.navigate(Screen.GymAdmin(it)) } }) { opening = false }
    if (training) PackSheet({ training = false })
    if (state.isLoading) return
    Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(barsPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        ListLabel(stringResource(R.string.gym_mine))
        state.gyms.forEach { GymPill(it) { navigator.navigate(Screen.Gym(it.gym.id)) } }
        Doorway(
            UiIcons.Scan, LionTheme.colors.RoutineCore, stringResource(R.string.gym_join), stringResource(if (state.hasAccount) R.string.gym_join_note else R.string.gym_needs_account), withAccount { joining = true }
        )
        Doorway(UiIcons.Settings, LionTheme.colors.RoutinePull, stringResource(R.string.gym_open), stringResource(R.string.gym_open_note), withAccount { opening = true })
        ListLabel(stringResource(R.string.community_people), Modifier.padding(top = LionSpace.x14))
        Doorway(UiIcons.Users, LionTheme.colors.RoutineCyan, stringResource(R.string.pack_title), stringResource(R.string.pack_door)) { training = true }
        Doorway(UiIcons.Share, LionTheme.colors.RoutineLegs, stringResource(R.string.community_share), stringResource(R.string.community_share_note)) { navigator.replaceAll(Screen.Routines) }
    }
}

/** El color que eligió el gimnasio o, sin él, uno de la app. */
@Composable
internal fun MyGym.color(): Color = gym.color?.let(::parseHexColor) ?: LionTheme.colors.RoutinePush

@Composable
private fun GymPill(mine: MyGym, onClick: () -> Unit) = LionPill(onClick = onClick) {
    PillHeader(
        mine.gym.name, mine.membership?.told() ?: mine.staff?.label ?: mine.gym.city, trailing = { Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Row), LionTheme.colors.TextTertiary) }
    ) { IconCircle(UiIcons.Barbell, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = mine.color()) }
}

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
private fun Doorway(icon: ImageVector, color: Color, title: String, note: String, onClick: () -> Unit) = LionPill(onClick = onClick) {
    PillHeader(title, note, trailing = { Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Row), LionTheme.colors.TextTertiary) }) { IconCircle(icon, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = color) }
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
private fun NewGymSheet(isWorking: Boolean, onCreate: (name: String, city: String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    LionSheet(onDismiss, title = stringResource(R.string.gym_open), subtitle = stringResource(R.string.gym_open_how)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            LionTextField(name, { name = it.take(60) }, label = stringResource(R.string.gym_name), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            LionTextField(city, { city = it.take(60) }, label = stringResource(R.string.gym_city), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            Text(stringResource(R.string.gym_open_check), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary)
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
        onConfirm = { if (state.hasAccount) viewModel.join(code) { onDismiss(); navigator.navigate(Screen.Gym(it)) } else { onDismiss(); navigator.navigate(Screen.Login) } }, onDismissRequest = onDismiss, icon = UiIcons.Barbell
    )
}
