package com.schwarckstudio.lionfitness.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.model.Gender
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.components.ProfilePhoto
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.onboarding.OnboardingUiState
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.toLocalText

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var editing by rememberSaveable { mutableStateOf(false) }
    ConfigureTopBar(
        stringResource(R.string.profile_title), onBackClick = { navigator.back() },
        actions = listOfNotNull(
            if (state.workouts > 0) TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { navigator.navigate(Screen.Share(ShareTopic.Gym)) } else null,
            TopBarAction(stringResource(R.string.profile_edit), UiIcons.Edit) { editing = true }
        )
    )
    val profile = state.profile ?: return
    if (editing) EditSheet(profile, { editing = false }) { name, fields -> viewModel.save(name, fields); editing = false }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)),
        verticalArrangement = Arrangement.spacedBy(LionSpace.x22)
    ) {
        Column(Modifier.fillMaxWidth().padding(top = LionSpace.x8), horizontalAlignment = Alignment.CenterHorizontally) {
            ProfilePhoto(profile.displayName, profile.photoUrl, 104.dp)
            Spacer(Modifier.height(LionSpace.x14))
            Text(
                profile.displayName ?: stringResource(R.string.profile_no_name), style = LionType.figure,
                color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center
            )
            Text(profile.email.ifBlank { stringResource(R.string.profile_guest) }, style = LionType.body, color = LionTheme.colors.TextSecondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            val card = LionTheme.colors.CardBackground
            StatCell(stringResource(R.string.profile_workouts), state.workouts.toString(), Modifier.weight(1f), color = card)
            StatCell(stringResource(R.string.profile_time), state.hours.localText(if (state.hours < 10) 1 else 0), Modifier.weight(1f), "h", color = card)
            StatCell(stringResource(R.string.profile_streak), state.streakWeeks.toString(), Modifier.weight(1f), stringResource(R.string.profile_streak_unit), color = card)
        }
        LionRowGroup(stringResource(R.string.profile_data)) {
            val add = stringResource(R.string.body_add)
            val edit = { editing = true }
            LionRow(stringResource(R.string.profile_goal), icon = UiIcons.Target, value = Goal.from(profile.goal)?.let { stringResource(it.label) } ?: add, onClick = edit)
            Hairline()
            LionRow(stringResource(R.string.body_height), icon = UiIcons.Ruler, value = profile.height?.let { "${it.localText(0)} cm" } ?: add, onClick = edit)
            Hairline()
            LionRow(stringResource(R.string.profile_age), icon = UiIcons.Calendar, value = profile.age?.let { stringResource(R.string.profile_years, it) } ?: add, onClick = edit)
            Hairline()
            LionRow(stringResource(R.string.profile_gender), icon = UiIcons.User, value = Gender.from(profile.gender)?.let { stringResource(it.label) } ?: add, onClick = edit)
        }
        LionRowGroup(null) {
            LionRow(stringResource(R.string.challenges_title), icon = UiIcons.Trophy, subtitle = stringResource(R.string.challenges_profile_note), onClick = { navigator.navigate(Screen.Challenges) })
            Hairline()
            LionRow(stringResource(R.string.journal_title), icon = UiIcons.Note, subtitle = stringResource(R.string.journal_row_note), onClick = { navigator.navigate(Screen.Journal) })
            Hairline()
            LionRow(stringResource(R.string.tools_title), icon = UiIcons.Plates, subtitle = stringResource(R.string.tools_row_note), onClick = { navigator.navigate(Screen.Tools()) })
            Hairline()
            LionRow(
                stringResource(R.string.profile_body), icon = UiIcons.Scale, subtitle = stringResource(R.string.profile_body_note),
                onClick = { navigator.replaceAll(Screen.BodyMeasurements) }
            )
        }
    }
}

@Composable
private fun EditSheet(profile: UserEntity, onDismiss: () -> Unit, onSave: (String, OnboardingUiState) -> Unit) {
    val locale = appLocale
    var name by remember { mutableStateOf(profile.displayName.orEmpty()) }
    var fields by remember {
        mutableStateOf(
            OnboardingUiState(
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
            ProfileFields(fields, { change -> fields = fields.change() }, asksWeight = false)
        }
        Spacer(Modifier.height(LionSpace.x16))
        LionButton(stringResource(R.string.common_save), { onSave(name, fields) }, Modifier.fillMaxWidth(), enabled = fields.isValid)
    }
}

/** Género, edad, altura y peso. Se usa la primera vez y al editar el perfil; después el peso se lleva en Cuerpo. */
@Composable
internal fun ProfileFields(state: OnboardingUiState, edit: (OnboardingUiState.() -> OnboardingUiState) -> Unit, asksWeight: Boolean = true) {
    val invalid = stringResource(R.string.body_invalid)
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
        Options(stringResource(R.string.profile_gender), Gender.entries, state.gender, { stringResource(it.label) }) { edit { copy(gender = it) } }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            NumberField(
                stringResource(R.string.profile_age), stringResource(R.string.profile_years_unit), state.age, "25",
                invalid.takeIf { state.age.isNotBlank() && state.ageValue == null }, Modifier.weight(1f)
            ) { edit { copy(age = it) } }
            NumberField(
                stringResource(R.string.body_height), "cm", state.height, "170",
                invalid.takeIf { state.height.isNotBlank() && state.heightValue == null }, Modifier.weight(1f)
            ) { edit { copy(height = it) } }
        }
        if (asksWeight) NumberField(
            stringResource(R.string.body_weight), "kg", state.weight, "70",
            invalid.takeIf { state.weight.isNotBlank() && state.weightValue == null }, Modifier.fillMaxWidth()
        ) { edit { copy(weight = it) } }
    }
}

@Composable
private fun NumberField(label: String, unit: String, value: String, hint: String, error: String?, modifier: Modifier, onChange: (String) -> Unit) {
    LionTextField(
        value, { text -> onChange(text.filter { it.isDigit() || it == ',' || it == '.' }.take(5)) }, modifier, label = label, placeholder = hint, suffix = unit, error = error,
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
