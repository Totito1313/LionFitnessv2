package com.schwarckstudio.lionfitness.ui.screens.supplements

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.SupplementPlanEntity
import com.schwarckstudio.lionfitness.domain.logic.EVERY_DAY
import com.schwarckstudio.lionfitness.domain.logic.minutes
import com.schwarckstudio.lionfitness.domain.model.DoseUnit
import com.schwarckstudio.lionfitness.domain.model.Substance
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTimeWheel
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.screens.settings.hourText
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.UUID

/** Cuánto se toma, a qué horas y qué días. La cantidad la escribe siempre la persona: lo estudiado se enseña al lado, sin ponerlo por ella. */
@Composable
internal fun PlanSheet(plan: SupplementPlanEntity?, substance: Substance?, onSave: (SupplementPlanEntity) -> Unit, onDelete: (SupplementPlanEntity) -> Unit, onDismiss: () -> Unit) {
    val locale = appLocale
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf(plan?.name ?: substance?.words?.name.orEmpty()) }
    var amount by rememberSaveable { mutableStateOf(plan?.amount?.toLocalText(locale).orEmpty()) }
    var unit by rememberSaveable { mutableStateOf(DoseUnit.of(plan?.unit) ?: substance?.unit ?: DoseUnit.Gram) }
    var times by rememberSaveable { mutableStateOf(plan?.minutes?.ifEmpty { null } ?: listOf(MORNING)) }
    var turning by rememberSaveable { mutableIntStateOf(0) }
    var days by rememberSaveable { mutableIntStateOf(plan?.days ?: EVERY_DAY) }
    var remind by rememberSaveable { mutableStateOf(plan?.remind ?: false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { remind = it }
    val isMedicine = substance != null && !substance.group.isSupplement
    val typed = amount.toDecimalOrNull()?.takeIf { it > 0 && it <= MOST }
    LionSheet(onDismiss, title = substance?.words?.name ?: stringResource(if (plan == null) R.string.supp_add_own else R.string.supp_change), subtitle = stringResource(R.string.supp_plan_note)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
            if (isMedicine) LionAlert(stringResource(R.string.supp_only_prescribed), text = stringResource(R.string.supp_only_prescribed_note), tone = LionTone.Danger)
            if (substance == null) LionTextField(
                name, { name = it.take(LONGEST) }, label = stringResource(R.string.supp_name), placeholder = stringResource(R.string.supp_name_hint), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            LionTextField(
                amount, { amount = it.take(8) }, label = stringResource(R.string.supp_how_much), placeholder = "0", suffix = unitText(unit),
                help = substance?.words?.amount?.let { stringResource(R.string.supp_studied, it) }, error = if (amount.isNotBlank() && typed == null) stringResource(R.string.supp_wrong_amount) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Chips { DoseUnit.entries.forEach { LionChip(unitText(it), unit == it, { unit = it }) } }
            Asked(stringResource(R.string.supp_when)) {
                Chips {
                    times.forEachIndexed { index, minute -> LionChip(hourText(minute), turning == index, { turning = index }) }
                    if (times.size < MOST_TIMES) LionChip(stringResource(R.string.supp_another_time), false, { times = times + ((times.last() + BETWEEN) % DAY); turning = times.lastIndex }, icon = UiIcons.Plus)
                }
                val turned = turning.coerceIn(times.indices)
                LionTimeWheel(LocalTime.of(times[turned] / 60, times[turned] % 60), { time -> times = times.toMutableList().also { it[turned] = time.hour * 60 + time.minute } })
                if (times.size > 1) LionButton(stringResource(R.string.supp_remove_time), { times = times.filterIndexed { index, _ -> index != turned }; turning = 0 }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
            }
            Asked(stringResource(R.string.supp_which_days)) {
                Chips { DayOfWeek.entries.forEach { day -> (1 shl (day.value - 1)).let { bit -> LionChip(day.getDisplayName(TextStyle.SHORT, locale), days and bit != 0, { days = days xor bit }) } } }
            }
            LionSwitchRow(stringResource(R.string.supp_remind), remind, { on ->
                if (on && Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) ask.launch(Manifest.permission.POST_NOTIFICATIONS) else remind = on
            }, icon = UiIcons.Bell, subtitle = stringResource(R.string.supp_remind_note))
            LionButton(stringResource(R.string.common_save), {
                onSave(
                    SupplementPlanEntity(
                        plan?.id ?: UUID.randomUUID().toString(), plan?.substanceId ?: substance?.id, name.trim(), typed!!, unit.key, times.distinct().sorted().joinToString(","), days, remind,
                        plan?.startedOn ?: LocalDate.now().toEpochDay()
                    )
                )
                onDismiss()
            }, Modifier.fillMaxWidth(), enabled = typed != null && name.isNotBlank() && days != 0)
            if (plan != null) LionButton(stringResource(R.string.supp_stop), { onDelete(plan); onDismiss() }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
        }
    }
}

private const val MORNING = 9 * 60
private const val BETWEEN = 4 * 60
private const val DAY = 24 * 60
private const val MOST_TIMES = 6
private const val MOST = 100_000.0
private const val LONGEST = 60

@Composable
private fun Asked(title: String, content: @Composable () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    Text(title, style = LionType.title, color = LionTheme.colors.TextPrimary)
    content()
}

@Composable
private fun Chips(content: @Composable () -> Unit) = FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) { content() }

/** «Todos los días», o cuáles. */
@Composable
internal fun daysText(days: Int): String {
    if (days == EVERY_DAY) return stringResource(R.string.supp_every_day)
    val locale = appLocale
    return remember(days, locale) { DayOfWeek.entries.filter { days and (1 shl (it.value - 1)) != 0 }.joinToString { it.getDisplayName(TextStyle.SHORT, locale) } }
}
