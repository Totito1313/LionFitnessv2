package com.schwarckstudio.lionfitness.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.model.Gender
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.components.ProfilePhoto
import com.schwarckstudio.lionfitness.ui.components.challenges.BadgeMark
import com.schwarckstudio.lionfitness.ui.components.challenges.label
import com.schwarckstudio.lionfitness.ui.components.exercises.BothSides
import com.schwarckstudio.lionfitness.ui.components.journal.moodName
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.heightText
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Quién eres aquí: lo que has entrenado esta semana, lo que llevas ganado y dónde está cada cosa tuya. */
@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var editing by rememberSaveable { mutableStateOf(false) }
    var leaving by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    ConfigureTopBar(
        stringResource(R.string.profile_title), onBackClick = { navigator.back() },
        actions = listOfNotNull(
            TopBarAction(stringResource(R.string.profile_edit), UiIcons.Edit) { editing = true },
            if (state.workouts > 0) TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { navigator.navigate(Screen.Share(ShareTopic.Gym)) } else null
        )
    )
    val profile = state.profile ?: return
    val goToLogin = { viewModel.leave { navigator.replaceAll(Screen.Login) } }
    if (editing) EditSheet(profile, { editing = false }) { name, fields -> viewModel.save(name, fields); editing = false }
    if (deleting) DeleteAccountSheet({ deleting = false }) { onFailed -> viewModel.deleteAccount({ deleting = false }, onFailed) }
    if (leaving) LionConfirmSheet(
        title = stringResource(R.string.settings_logout_title), message = stringResource(R.string.settings_logout_message), confirmText = stringResource(R.string.settings_logout),
        onConfirm = { leaving = false; goToLogin() }, onDismissRequest = { leaving = false }, icon = UiIcons.User, destructive = true
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
        Hero(state, profile, viewModel) { editing = true }
        if (state.badges.isNotEmpty()) Badges(state.badges) { navigator.navigate(Screen.Challenges) }
        Yours(state) { navigator.navigate(it) }
        LionGroup(stringResource(R.string.profile_account)) {
            if (state.isGuest) LionRow(stringResource(R.string.profile_create_account), icon = UiIcons.User, subtitle = stringResource(R.string.settings_sign_in_note), onClick = goToLogin)
            else {
                CloudRows(viewModel)
                LionRow(stringResource(R.string.settings_logout), icon = UiIcons.User, subtitle = profile.email.ifBlank { null }, color = LionTheme.colors.NegativeText, onClick = { leaving = true })
                RowDivider()
                LionRow(stringResource(R.string.account_delete), icon = UiIcons.Trash, subtitle = stringResource(R.string.account_delete_note), color = LionTheme.colors.NegativeText, onClick = { deleting = true })
            }
        }
    }
}

/** El cartel de arriba: la persona y, al lado, su cuerpo con lo de esta semana. */
@Composable
private fun Hero(state: ProfileUiState, profile: UserEntity, viewModel: ProfileViewModel, onEdit: () -> Unit) {
    val colors = LionTheme.colors
    val navigator = LocalNavigator.current
    val facts = listOfNotNull(profile.age?.let { stringResource(R.string.profile_years, it) }, profile.height?.let { heightText(it) }, state.weight?.let { it.weighed(1) })
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = LionSpace.x16)) {
        Row(Modifier.padding(start = LionSpace.x18, end = LionSpace.x12), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Avatar(profile, state.hasOwnPhoto, viewModel)
                BasicText(
                    profile.displayName ?: stringResource(R.string.profile_no_name), Modifier.padding(top = LionSpace.x10).semantics { heading() }, LionType.headline.copy(color = colors.TextPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    autoSize = TextAutoSize.StepBased(LionType.section.fontSize, LionType.headline.fontSize)
                )
                // Sin nada contado todavía, lo que hay es la manera de contarlo
                if (facts.isEmpty()) LionButton(stringResource(R.string.profile_tell), onEdit, style = LionButtonStyle.Link, size = LionButtonSize.Small)
                else Text(facts.joinToString(", "), style = LionType.body, color = colors.TextSecondary)
                Goal.from(profile.goal)?.let { Text(stringResource(R.string.profile_wants, stringResource(it.label).replaceFirstChar { first -> first.lowercase() }), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary) }
            }
            val seen = stringResource(R.string.profile_week_body)
            BothSides(state.week, null, Modifier.pressable({ navigator.replaceAll(Screen.Muscles) }).height(BodiesHeight).semantics { contentDescription = seen })
        }
        val list = rememberLazyListState()
        LazyRow(Modifier.padding(top = LionSpace.x14).fadingEdges(list, vertical = false), list, PaddingValues(horizontal = LionSpace.x14), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            item { Fact(UiIcons.Barbell, colors.Chart, pluralStringResource(R.plurals.share_total_workouts_short, state.workouts, state.workouts)) { navigator.replaceAll(Screen.Workouts) } }
            item { Fact(UiIcons.Flame, colors.WarningText, pluralStringResource(R.plurals.detail_weeks, state.streakWeeks, state.streakWeeks)) { navigator.navigate(Screen.Challenges) } }
            item { Fact(UiIcons.Trophy, colors.GoldText, pluralStringResource(R.plurals.profile_records, state.records, state.records)) { navigator.replaceAll(Screen.Statistics) } }
        }
    }
}

private val BodiesHeight = 196.dp
private val AvatarSize = 78.dp

/** La foto, que se cambia tocándola. Con una puesta, primero pregunta si otra o ninguna. */
@Composable
private fun Avatar(profile: UserEntity, hasOwn: Boolean, viewModel: ProfileViewModel) {
    val toasts = LocalToasts.current
    val failed = stringResource(R.string.profile_photo_failed)
    val motion = LionTheme.tokens.motion
    var asking by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let { viewModel.setPhoto(it) { toasts.show(failed, LionTone.Warning) } } }
    val pick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val change = stringResource(R.string.profile_photo_change)
    Box {
        Box(Modifier.pressable({ if (hasOwn) asking = true else pick() }).semantics(mergeDescendants = true) { contentDescription = change }) {
            // Al poner otra, la nueva crece desde dentro de la que había
            AnimatedContent(profile.photoUrl, transitionSpec = { (scaleIn(spring(motion.popDamping, motion.popStiffness), 0.6f) + fadeIn(tween(motion.short))) togetherWith fadeOut(tween(motion.medium)) }, label = "avatar") { ProfilePhoto(profile.displayName, it, AvatarSize) }
            Box(Modifier.align(Alignment.BottomEnd).offset(x = LionSpace.x4, y = LionSpace.x4).background(LionTheme.colors.CardBackground, CircleShape).padding(LionSpace.x2)) {
                IconCircle(UiIcons.Camera, color = LionTheme.colors.OnCta, size = LionSpace.x28, background = LionTheme.colors.Cta)
            }
        }
        LionDropDownMenu(asking, { asking = false }) {
            LionDropdownMenuItem(stringResource(R.string.profile_photo_other), { asking = false; pick() }, icon = UiIcons.Image)
            LionDropdownMenuItem(stringResource(R.string.profile_photo_remove), { asking = false; viewModel.removePhoto() }, icon = UiIcons.Trash, textColor = LionTheme.colors.NegativeText, iconColor = LionTheme.colors.NegativeText)
        }
    }
}

/** Una cifra suya en una pastilla, que lleva a donde se ve entera. */
@Composable
private fun Fact(icon: ImageVector, color: Color, text: String, onClick: () -> Unit) = Row(
    Modifier.pressable(onClick).height(LionSize.Medium).clip(LionShapes.Pill).background(LionTheme.colors.Cell).padding(start = LionSpace.x10, end = LionSpace.x12).semantics(mergeDescendants = true) {},
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
) {
    Icon(icon, null, tint = color, modifier = Modifier.size(LionIcon.Medium))
    Text(text, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
}

@Composable
private fun Badges(badges: List<Badge>, onOpen: () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    ListLabel(stringResource(R.string.challenges_badges), note = stringResource(R.string.home_see_all), onNote = onOpen)
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x8, vertical = LionSpace.x14), onClick = onOpen) {
        Row(Modifier.fillMaxWidth()) {
            badges.forEach { badge ->
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    BadgeMark(badge)
                    Text(badge.kind.label, style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Lo suyo, cada cosa con lo último que pasó en ella. Lo que ya está a un toque en el menú de la barra no se repite; lo que se quitó de él, sí. */
@Composable
private fun Yours(state: ProfileUiState, onOpen: (Screen) -> Unit) = LionGroup(stringResource(R.string.settings_yours)) {
    val locale = appLocale
    val rows = buildList<Pair<Destination?, @Composable () -> Unit>> {
        add(Destination.Journal to {
            LionRow(
                stringResource(R.string.journal_title), icon = UiIcons.Note, onClick = { onOpen(Screen.Journal) },
                subtitle = state.felt?.let { (day, mood) -> stringResource(R.string.profile_felt, pastDayText(day), stringResource(moodName(mood)).lowercase(locale)) } ?: stringResource(R.string.journal_row_note)
            )
        })
        add(Destination.Challenges to {
            LionRow(
                stringResource(R.string.widget_challenges), icon = UiIcons.Trophy, onClick = { onOpen(Screen.Challenges) },
                subtitle = state.challenges.takeIf { it.isNotEmpty() }?.let { all -> stringResource(R.string.profile_challenges_now, all.count { it.isDone }, all.size) }
            )
        })
        add(Destination.Photos to {
            LionRow(
                stringResource(R.string.photos_title), icon = UiIcons.Camera, onClick = { onOpen(Screen.Photos()) },
                subtitle = state.lastPhoto?.let { stringResource(R.string.profile_last_photo, it.text("dMMMM", locale)) } ?: stringResource(R.string.photos_private)
            )
        })
        add(null to { LionRow(stringResource(R.string.profile_plan_again), icon = UiIcons.Calendar, subtitle = stringResource(R.string.profile_plan_again_note), onClick = { onOpen(Screen.Onboarding) }) })
        add(Destination.Tools to { LionRow(stringResource(R.string.tools_title), icon = UiIcons.Plates, subtitle = stringResource(R.string.tools_row_note), onClick = { onOpen(Screen.Tools()) }) })
    }
    rows.filter { it.first == null || it.first !in state.atHand }.forEach { (_, row) ->
        row()
        RowDivider()
    }
    LionRow(
        stringResource(R.string.nav_body_metrics), icon = UiIcons.Ruler, onClick = { onOpen(Screen.BodyMeasurements) },
        subtitle = state.change?.let { (kilos, since) -> stringResource(R.string.profile_weight_change, "${kilos.signedWeight()} ${Units.weight}", since.text("dMMMM", locale)) } ?: stringResource(R.string.profile_body_note)
    )
}

/** «Hoy», «Ayer», «El lunes» y, más atrás, «El 12 de diciembre». */
@Composable
private fun pastDayText(day: LocalDate): String = when (ChronoUnit.DAYS.between(day, LocalDate.now()).toInt()) {
    0 -> stringResource(R.string.home_today)
    1 -> stringResource(R.string.plans_yesterday)
    in 2..6 -> stringResource(R.string.past_on, day.text("EEEE", appLocale))
    else -> stringResource(R.string.past_on, day.text("dMMMM", appLocale))
}

@Composable
private fun EditSheet(profile: UserEntity, onDismiss: () -> Unit, onSave: (String, ProfileForm) -> Unit) {
    val locale = appLocale
    var name by remember { mutableStateOf(profile.displayName.orEmpty()) }
    var fields by remember {
        mutableStateOf(
            ProfileForm(
                Goal.from(profile.goal), Gender.from(profile.gender), profile.age?.toString().orEmpty(), profile.height?.toLocalText(locale, 1).orEmpty()
            )
        )
    }
    LionSheet(onDismiss, title = stringResource(R.string.profile_edit), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
            LionTextField(
                name, { name = it.take(60) }, label = stringResource(R.string.create_exercise_name),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )
            Options(stringResource(R.string.profile_goal), Goal.entries, fields.goal, { stringResource(it.label) }) { fields = fields.copy(goal = it) }
            ProfileFields(fields) { change -> fields = fields.change() }
        }
        Spacer(Modifier.height(LionSpace.x16))
        LionButton(stringResource(R.string.common_save), { onSave(name, fields) }, Modifier.fillMaxWidth(), enabled = fields.isValid)
    }
}

/** Género, edad y altura. El peso se lleva en Cuerpo. */
@Composable
private fun ProfileFields(state: ProfileForm, edit: (ProfileForm.() -> ProfileForm) -> Unit) {
    val invalid = stringResource(R.string.body_invalid)
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
        Options(stringResource(R.string.profile_gender), Gender.entries, state.gender, { stringResource(it.label) }) { edit { copy(gender = it) } }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            NumberField(
                stringResource(R.string.profile_age), stringResource(R.string.profile_years_unit), state.age, "25",
                invalid.takeIf { state.age.isNotBlank() && state.ageValue == null }, Modifier.weight(1f)
            ) { edit { copy(age = it) } }
            NumberField(
                stringResource(R.string.body_height), if (Units.isImperial) "ft" else "cm", state.height, if (Units.isImperial) "5'7\"" else "170",
                invalid.takeIf { state.height.isNotBlank() && state.heightValue == null }, Modifier.weight(1f)
            ) { edit { copy(height = it) } }
        }
    }
}

@Composable
private fun NumberField(label: String, unit: String, value: String, hint: String, error: String?, modifier: Modifier, onChange: (String) -> Unit) {
    LionTextField(
        value, { text -> onChange(text.filter { it.isDigit() || it in ",.'\"" }.take(5)) }, modifier, label = label, placeholder = hint, suffix = unit, error = error,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Options(label: String, options: List<T>, selected: T?, text: @Composable (T) -> String, onSelect: (T?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Eyebrow(label, Modifier.padding(start = LionSpace.x4))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            options.forEach { option -> LionChip(text(option), option == selected, { onSelect(option.takeIf { it != selected }) }) }
        }
    }
}
